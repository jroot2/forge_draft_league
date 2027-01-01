/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/league/LeagueSeating.java
 * Modified for Forge Draft League: native match/AI seating bridge; remove NeoForge presentation interface.
 */
package forge.gamemodes.league;

import java.util.EnumSet;

import forge.LobbyPlayer;
import forge.deck.Deck;
import forge.game.GameType;
import forge.game.player.RegisteredPlayer;
import forge.player.GamePlayerUtil;

/**
 * Los asientos de un partido de la Liga: cada rival se sienta con SU nombre, SU cara
 * y la IA de su estilo, y no con los de Personalizar. Contra ti hay uno; mirando a
 * otros dos, los dos, y el primero va abajo.
 */
public final class LeagueSeating {

    private final League league;
    private final LeagueRival[] rivals;

    public LeagueSeating(final League league, final LeagueRival... rivals) {
        this.league = league;
        this.rivals = rivals;
    }

    public EnumSet<GameType> variants() {
        return EnumSet.of(league.format().getGameType());
    }

    public boolean plain() {
        return true;
    }

    /** Sus mazos los monta la propia liga: avisar de lo que la IA juega mal no ayuda a nadie. */
    public boolean warnsAboutAICards() {
        return false;
    }

    public RegisteredPlayer human(final Deck deck, final int seats) {
        return league.format().register(deck, seats);
    }

    public RegisteredPlayer opponent(final int i, final Deck deck, final int seats) {
        return league.format().register(deck, seats);
    }

    public LobbyPlayer player(final int i, final String aiProfile) {
        final LeagueRival r = rivals[Math.min(i, rivals.length - 1)];
        return GamePlayerUtil.createAiPlayer(r.name(), r.face(), league.aiProfileOf(r));
    }
}
