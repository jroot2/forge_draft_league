/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/league/LeagueMatch.java
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/match/NeoGame.java
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/deck/DeckRecord.java
 * Modified for Forge Draft League: extract native Match read path and original result/concession decisions; engine-statistics and score rules retained. NeoGame wrapper is not needed for native Forge.
 */
package forge.gamemodes.league;

import java.util.HashMap;
import java.util.Map;

import forge.card.CardRarity;
import forge.card.CardType;
import forge.card.MagicColor;
import forge.deck.Deck;
import forge.LobbyPlayer;
import forge.ai.LobbyPlayerAi;
import forge.game.Match;
import forge.game.GameOutcome;
import forge.game.GameEndReason;
import forge.game.player.GameLossReason;
import forge.game.player.PlayerStatistics;
import forge.game.player.RegisteredPlayer;
import forge.item.PaperCard;

/**
 * Lo que se sabe de un partido tuyo al acabar: el resultado, lo que hiciste en la
 * mesa ({@link LeagueGameStats}, que ya lo llevaba apuntado) y con que mazo. De aqui
 * comen las misiones.
 */
public final class LeagueMatch {

    public final boolean won;
    /** Nadie gana: ni tu ni el (el motor lo da por empate). */
    public final boolean drawn;
    public final int yourGames;
    public final int theirGames;

    /** Turnos tuyos de la ultima partida, y con cuanta vida la acabaste. */
    int turns;
    int life;
    int damage;
    int spells;
    int kills;
    int lifeGained;
    int countered;

    // --- el mazo ---
    String colours = "";
    int rares;
    int creatures;
    boolean craftedInDeck;
    final Map<String, Integer> sets = new HashMap<>();

    // --- el rival, segun la clasificacion de antes del partido (lo pone la liga) ---
    boolean rivalAbove;
    boolean rivalLeads;
    boolean owed;

    public LeagueMatch(final int yourGames, final int theirGames) {
        this.yourGames = yourGames;
        this.theirGames = theirGames;
        this.won = yourGames > theirGames;
        this.drawn = yourGames == theirGames;
    }

    /**
     * Lo mismo leido del partido de Forge, para quien no pasa por {@code NeoGame.play}
     * (Android). Null si no llego a acabar ninguna partida: lo ha roto el motor.
     *
     * @param view tu asiento en la vista, o null
     */
    public static LeagueMatch read(final forge.game.Match m, final forge.game.player.RegisteredPlayer you,
            final forge.game.player.RegisteredPlayer rival, final forge.game.player.PlayerView view, final int turns,
            final boolean bestOfThree) {
        final int games = m == null ? 0 : com.google.common.collect.Iterables.size(m.getOutcomes());
        if (games == 0) {
            return null;
        }
        final Boolean won = conceded(m, you) ? Boolean.FALSE
                : outcome(m, you);
        final LeagueMatch out = score(true, won, m.getGamesWonBy(you.getPlayer()), m.getGamesWonBy(rival.getPlayer()),
                games, bestOfThree);
        return out.table(turns, view == null ? -1 : view.getLife(), LeagueGameStats.totalsOf(m, view));
    }

    /**
     * El marcador. Sin ganador hay dos casos que no son lo mismo: un empate de verdad,
     * con todas las partidas jugadas, y <b>haberse ido entre dos partidas</b> de un al
     * mejor de tres, que es perder como irse a mitad de una (si no, perder la primera y
     * salir valia un empate, con sus creditos).
     *
     * @param youWon null si nadie ha ganado el partido
     * @return null si lo ha roto el motor
     */
    static LeagueMatch score(final boolean completed, final Boolean youWon, final int mine, final int theirs,
            final int games, final boolean bestOfThree) {
        final int need = bestOfThree ? 2 : 1;
        if (Boolean.TRUE.equals(youWon)) {
            return new LeagueMatch(need, Math.min(theirs, need - 1));
        }
        if (Boolean.FALSE.equals(youWon)) {
            return lost(Math.min(mine, need - 1), bestOfThree);
        }
        if (!completed) {
            return null;
        }
        if (mine != theirs || bestOfThree && games < 3) {
            return lost(Math.min(mine, need - 1), bestOfThree);
        }
        final int each = Math.min(mine, need - 1);
        return new LeagueMatch(each, each);
    }

    /** Perdido, con las partidas que llevaras ganadas. */
    public static LeagueMatch lost(final int yourGames, final boolean bestOfThree) {
        return new LeagueMatch(yourGames, bestOfThree ? 2 : 1);
    }

    /**
     * Lo de la mesa.
     *
     * @param gameTurns los turnos de la partida, contando los de los dos
     * @param totals lo que hiciste, o null si no se pudo leer
     */
    public LeagueMatch table(final int gameTurns, final int yourLife, final LeagueGameStats.Totals totals) {
        turns = (gameTurns + 1) / 2;
        life = yourLife;
        if (totals != null) {
            damage = totals.damage();
            spells = totals.spells();
            kills = totals.kills();
            lifeGained = totals.lifeGained();
            countered = totals.countered();
        }
        return this;
    }

    LeagueMatch deck(final Deck deck, final java.util.Set<String> crafted) {
        byte mask = 0;
        for (final PaperCard c : LeagueDecks.cardsOf(deck)) {
            final CardType type = c.getRules().getType();
            if (type.isLand()) {
                continue;
            }
            mask |= c.getRules().getColor().getColor();
            rares += c.getRarity() == CardRarity.Rare || c.getRarity() == CardRarity.MythicRare ? 1 : 0;
            creatures += type.isCreature() ? 1 : 0;
            sets.merge(c.getEdition(), 1, Integer::sum);
            craftedInDeck |= !LeagueCardRules.isFreeBasic(c) && crafted.contains(c.getName());
        }
        final StringBuilder sb = new StringBuilder();
        for (final byte k : new byte[] {MagicColor.WHITE, MagicColor.BLUE, MagicColor.BLACK, MagicColor.RED,
                MagicColor.GREEN}) {
            if ((mask & k) != 0) {
                sb.append("WUBRG".charAt(indexOf(k)));
            }
        }
        colours = sb.toString();
        return this;
    }

    private static boolean conceded(final Match m, final RegisteredPlayer seat) {
        if (m == null || seat == null) {
            return false;
        }
        forge.game.GameOutcome last = null;
        for (final forge.game.GameOutcome o : m.getOutcomes()) {
            last = o;
        }
        if (last == null) {
            return false;
        }
        for (final java.util.Map.Entry<RegisteredPlayer, forge.game.player.PlayerStatistics> e : last) {
            if (e.getKey() == seat && e.getValue() != null && e.getValue().getOutcome() != null) {
                return e.getValue().getOutcome().lossState == forge.game.player.GameLossReason.Conceded;
            }
        }
        return false;
    }

    private static Boolean outcome(final Match m, final RegisteredPlayer seat) {
        if (m == null || seat == null) {
            return null;
        }
        int people = 0;
        for (final RegisteredPlayer p : m.getPlayers()) {
            final LobbyPlayer who = p.getPlayer();
            people += who instanceof LobbyPlayerAi ? 0 : 1;
        }
        if (people > 1) {
            return null;
        }
        final int need = Math.max(1, m.getRules().getGamesToWinMatch());
        int wins = 0;
        GameOutcome last = null;
        for (final GameOutcome o : m.getOutcomes()) {
            last = o;
            wins += o.isWinner(seat) ? 1 : 0;
        }
        if (last == null) {
            return null;
        }
        if (wins >= need) {
            return Boolean.TRUE;
        }
        if (m.isMatchOver()) {
            return Boolean.FALSE;
        }
        // Sin ganador del partido: o empate, o te fuiste. Eliminado en una mesa
        // de cuatro y saliendo sin esperar al final tampoco lo hay, y es perder.
        final GameLossReason why = lossOf(last, seat);
        if (why == null || why == GameLossReason.IntentionalDraw || last.getWinCondition() == GameEndReason.Draw) {
            return null;
        }
        return need == 1 || why == GameLossReason.Conceded ? Boolean.FALSE : null;
    }

    private static GameLossReason lossOf(final GameOutcome game, final RegisteredPlayer seat) {
        for (final Map.Entry<RegisteredPlayer, PlayerStatistics> e : game) {
            if (e.getKey() == seat && e.getValue() != null && e.getValue().getOutcome() != null) {
                return e.getValue().getOutcome().lossState;
            }
        }
        return null;
    }

    private static int indexOf(final byte colour) {
        return colour == MagicColor.WHITE ? 0 : colour == MagicColor.BLUE ? 1 : colour == MagicColor.BLACK ? 2
                : colour == MagicColor.RED ? 3 : 4;
    }
}
