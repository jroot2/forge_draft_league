package forge.screens.match;

import forge.game.GameView;
import forge.gamemodes.league.LeagueMatchSession;
import forge.gui.SOverlayUtils;

/** League fixtures cannot restart or bypass settlement through the ordinary quit action. */
final class LeagueWinLose extends ControlWinLose {
    private final LeagueMatchSession session;

    LeagueWinLose(final ViewWinLose view, final GameView game, final CMatchUI matchUI,
            final LeagueMatchSession session) {
        super(view, game, matchUI);
        this.session = session;
    }

    @Override public void actionOnRestart() { }

    @Override public void actionOnQuit() {
        SOverlayUtils.hideOverlay();
        saveOptions();
        session.requestReturn();
    }
}
