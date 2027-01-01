package forge.screens.match.winlose;

import forge.game.GameView;
import forge.gamemodes.league.LeagueMatchSession;

/** League fixtures cannot restart or bypass settlement through the ordinary quit action. */
final class LeagueWinLose extends ControlWinLose {
    private final LeagueMatchSession session;

    LeagueWinLose(final ViewWinLose view, final GameView game, final LeagueMatchSession session) {
        super(view, game);
        this.session = session;
    }

    @Override public void actionOnRestart() { }

    @Override public void actionOnQuit() {
        saveOptions();
        getView().hide();
        session.requestReturn();
    }
}
