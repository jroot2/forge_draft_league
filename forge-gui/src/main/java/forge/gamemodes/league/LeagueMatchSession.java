/*
 * Native Forge adapter for NeoForge's League play/watch/return flow.
 * Reference: Adrian Lopez and contributors (GPL-3.0),
 * https://github.com/AdrianLopez98/NeoForge/tree/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo
 */
package forge.gamemodes.league;

import forge.deck.Deck;
import forge.game.Game;
import forge.game.GameRules;
import forge.game.GameView;
import forge.game.Match;
import forge.game.player.Player;
import forge.game.player.PlayerView;
import forge.game.player.RegisteredPlayer;
import forge.gamemodes.match.HostedMatch;
import forge.gui.FThreads;
import forge.gui.GuiBase;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import forge.player.GamePlayerUtil;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/** Owns one real League fixture, across all of its native Forge games. */
public final class LeagueMatchSession {
    public enum Status { PLAYED, WATCHED, SIMULATED, FAILED, STALE }
    public record Result(Status status, LeagueMatch match, League.Payout payout, List<LeagueMission> missions) {}

    private static final Map<Match, WeakReference<LeagueMatchSession>> SESSIONS = new WeakHashMap<>();
    private final LeagueFixtureSettlement settlement;
    private final LeagueSeating seating;
    private final GameRules rules;
    private final RegisteredPlayer first, second;
    private final boolean watching, three;
    private HostedMatch host;
    private Consumer<Result> onReturn;
    private Match match;
    private volatile boolean engineFinished, returning, continueRequested;
    private boolean returned;

    private LeagueMatchSession(League league, LeagueSeason.Fixture fixture, Deck original, LeagueSeating seating,
            RegisteredPlayer first, RegisteredPlayer second, boolean watching) {
        this.settlement = new LeagueFixtureSettlement(league, fixture, original);
        this.seating = seating;
        this.first = first;
        this.second = second;
        this.watching = watching;
        this.three = league.bestOfThree(fixture);
        rules = new GameRules(league.format().getGameType());
        rules.setGamesPerMatch(three ? 3 : 1);
        rules.setWarnAboutAICards(seating.warnsAboutAICards());
        rules.setAllowCheatShuffle(FModel.getPreferences().getPrefBoolean(FPref.UI_ENABLE_AI_CHEATS));
        rules.setPlayForAnte(FModel.getPreferences().getPrefBoolean(FPref.UI_ANTE));
        rules.setMatchAnteRarity(FModel.getPreferences().getPrefBoolean(FPref.UI_ANTE_MATCH_RARITY));
        rules.setAnteIncludeBasicLands(FModel.getPreferences().getPrefBoolean(FPref.UI_ANTE_INCLUDE_BASIC_LANDS));
    }

    /** Rival deck generation can be expensive; prepare on a worker, start on the UI thread. */
    public static LeagueMatchSession preparePlayer(League league) {
        synchronized (league) {
            LeagueSeason.Fixture f = league.myMatch();
            if (league.step() != League.Step.MATCH || league.deckProblem() != null) {
                throw new IllegalStateException("No playable League fixture");
            }
            Deck original = copy(league.deck());
            LeagueRival rival = league.opponent();
            LeagueSeating seating = new LeagueSeating(league, rival);
            RegisteredPlayer you = seating.human(copy(original), 2);
            you.setPlayer(GamePlayerUtil.getGuiPlayer());
            RegisteredPlayer other = seating.opponent(0, copy(league.deckOf(rival)), 2);
            other.setPlayer(seating.player(0, null));
            return new LeagueMatchSession(league, f, original, seating, you, other, false);
        }
    }

    /** Home and away remain in their fixture order, independently of the player's division. */
    public static LeagueMatchSession prepareSpectator(League league, LeagueSeason.Fixture f) {
        synchronized (league) {
            if (f == null || f.has(LeagueSeason.YOU) || !new LeagueFixtureSettlement(league, f, null).current()) {
                throw new IllegalStateException("No unplayed rival fixture");
            }
            LeagueRival home = league.rival(f.home()), away = league.rival(f.away());
            LeagueSeating seating = new LeagueSeating(league, home, away);
            RegisteredPlayer first = seating.opponent(0, copy(league.deckOf(home)), 2);
            first.setPlayer(seating.player(0, null));
            RegisteredPlayer second = seating.opponent(1, copy(league.deckOf(away)), 2);
            second.setPlayer(seating.player(1, null));
            return new LeagueMatchSession(league, f, null, seating, first, second, true);
        }
    }

    private static Deck copy(Deck deck) {
        if (deck == null || deck.getMain().isEmpty()) throw new IllegalStateException("League deck unavailable");
        return new Deck(deck, deck.getName());
    }

    /** Launch the native match UI. The callback runs once after it closes. */
    public void start(Consumer<Result> callback) {
        FThreads.invokeInEdtNowOrLater(() -> {
            if (host != null || returned) throw new IllegalStateException("League session already started");
            onReturn = callback;
            if (!settlement.current()) {
                settlement.stale();
                returnToLeague();
                return;
            }
            try {
                host = GuiBase.getInterface().hostMatch();
                host.setLeagueSession(this);
                host.startMatch(rules, seating.variants(), List.of(first, second),
                        watching ? null : first, watching ? null : GuiBase.getInterface().getNewGuiGame());
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                engineFailed();
                if (host != null) host.finishLeagueMatch();
                else returnToLeague();
            }
        });
    }

    public void gameCreated(Game game) {
        match = game.getMatch();
        synchronized (SESSIONS) { SESSIONS.put(match, new WeakReference<>(this)); }
        engineFinished = false;
        continueRequested = false;
        if (!watching) LeagueGameStats.attach(game);
    }

    public static LeagueMatchSession forGame(GameView view) {
        if (view == null || view.getMatch() == null) return null;
        synchronized (SESSIONS) {
            WeakReference<LeagueMatchSession> entry = SESSIONS.get(view.getMatch());
            return entry == null ? null : entry.get();
        }
    }

    public Result result() { return settlement.result(); }
    public boolean isReturning() { return returning; }
    public boolean isEngineFinished() { return engineFinished; }
    public void deferContinue() { continueRequested = true; }
    public boolean takeContinue() {
        boolean requested = continueRequested;
        continueRequested = false;
        return requested;
    }

    private LeagueMatch read(Game game) {
        PlayerView view = null;
        for (Player p : game.getPlayers()) {
            if (p.getRegisteredPlayer() == first) { view = p.getView(); break; }
        }
        return LeagueMatch.read(game.getMatch(), first, second, view, game.getView().getTurn(), three);
    }

    /** Only final native outcomes settle a match; intermediate games do not pay. */
    public synchronized void gameFinished(Game game) {
        if (result() == null && game.getMatch().isMatchOver()) {
            if (watching) {
                int home = match.getGamesWonBy(first.getPlayer());
                int away = match.getGamesWonBy(second.getPlayer());
                if (match.getWinner() != null) settlement.watched(home, away);
                else settlement.simulate();
            } else {
                settlement.played(read(game));
            }
        }
        engineFinished = true;
        if (returning && result() == null) quit(game);
    }

    /** User quit is not an engine failure: a player's match is lost, a rival match is simulated. */
    public synchronized void quit(Game game) {
        returning = true;
        if (result() != null) return;
        // The completion hook reads the final native outcome after the game thread finishes.
        // Do not mark the engine finished just because the UI has already shown its last screen.
        if (game != null && game.isGameOver() && !engineFinished) return;
        if (watching) {
            settlement.simulate();
        } else {
            // Keep completed game wins, but do not grant an unfinished match's victory or draw payout.
            LeagueMatch score = game != null && game.isGameOver() ? read(game) : null;
            if (score == null) {
                int wins = game == null ? 0 : game.getMatch().getGamesWonBy(first.getPlayer());
                score = LeagueMatch.lost(Math.min(wins, three ? 1 : 0), three);
            }
            settlement.played(score);
        }
    }

    public synchronized void engineFailed() {
        settlement.failed();
        returning = true;
        engineFinished = true;
    }

    public void requestReturn() {
        FThreads.invokeInEdtNowOrLater(() -> { if (host != null && !returned) host.quitLeagueMatch(); });
    }

    public void returnToLeague() {
        if (returned) return;
        returned = true;
        synchronized (SESSIONS) { if (match != null) SESSIONS.remove(match); }
        if (onReturn != null) onReturn.accept(result());
    }
}
