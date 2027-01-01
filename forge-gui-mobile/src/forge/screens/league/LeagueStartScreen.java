/*
 * Native interface for the League start flow by Adrian Lopez and contributors (GPL-3.0).
 * Reference: https://github.com/AdrianLopez98/NeoForge/tree/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo
 */
package forge.screens.league;

import forge.Forge;
import forge.gamemodes.league.League;
import forge.gamemodes.league.LeagueText;
import forge.menu.FPopupMenu;
import forge.screens.home.NewGameMenu;

/** New Game and Load Game both enter the reference League campaign selector. */
public class LeagueStartScreen extends LeaguePage {
    public LeagueStartScreen() { this(NewGameMenu.getMenu()); }
    protected LeagueStartScreen(FPopupMenu menu) { super(t("menu.league"), menu); }

    @Override protected void build() {
        button(t("league.new"), () -> Forge.openScreen(new LeagueSetupScreen()));
        button(t("common.settings"), () -> Forge.openScreen(new LeagueSettingsScreen()));
        heading(t("league.yours"));
        for (League l : League.all()) {
            heading(t("league.name", l.number()) + " · " + LeagueText.division(l.division()));
            text(t(l.isCommander() ? "league.kind.commander" : "league.kind.standard") + " · "
                    + t("league.season", l.seasonNumber()) + " · " + LeagueText.when(l) + " · " + t("league.position", l.position()));
            buttons(btn(t("league.continue"), () -> Forge.openScreen(new LeagueHomeScreen(l))),
                    btn(t("league.delete"), () -> confirm(t("league.delete"), t("league.delete.ask", l.number()), () ->
                            work(t("league.delete"), () -> { l.delete(); return true; }, done -> refresh()))));
        }
        heading(t("league.what.title"));
        for (int i = 1; i <= 4; i++) text(t("league.what." + i));
        heading(t("league.quest.title"));
        for (int i = 1; i <= 4; i++) text(t("league.quest." + i));
    }
}
