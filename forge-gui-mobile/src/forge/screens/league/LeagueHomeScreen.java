/*
 * Native Forge adaptation of NeoForge's LeagueHomeScreen and NeoAppLeague (GPL-3.0).
 * Reference: https://github.com/AdrianLopez98/NeoForge/tree/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo
 */
package forge.screens.league;

import forge.Forge;
import forge.deck.FDeckViewer;
import forge.gamemodes.league.*;
import forge.gamemodes.league.LeagueSeason.Fixture;
import forge.toolbox.FButton;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

final class LeagueHomeScreen extends LeaguePage {
    private final League league;
    private int shown;
    private final LeaguePacksScreen packs;

    LeagueHomeScreen(League league) {
        super(t("league.header", LeagueText.division(league.division())));
        this.league = league;
        shown = league.division();
        packs = new LeaguePacksScreen(league);
    }

    @Override protected void build() {
        setHeaderCaption(t("league.header", LeagueText.division(league.division())));
        heading(t("league.season", league.seasonNumber()) + " · " + LeagueText.when(league));
        text(LeagueText.prize(LeagueMission.Prize.PACKS, league.packs()) + " · "
                + LeagueText.prize(LeagueMission.Prize.CREDITS, league.credits()) + " · "
                + LeagueText.prize(LeagueMission.Prize.DUST, league.dust()));
        buttons(btn(t("league.shop"), () -> Forge.openScreen(packs)),
                btn(t("league.deck"), () -> Forge.openScreen(new LeagueDecksScreen(league))),
                btn(t("league.craft"), () -> Forge.openScreen(new LeagueCraftScreen(league))));
        button(t("common.settings"), () -> Forge.openScreen(new LeagueSettingsScreen()));
        String wrong = league.deck() == null ? t("league.deck.none") : league.deckProblem();
        if (league.step() == League.Step.MATCH) {
            FButton play = button(t("league.play", league.opponent().name()), this::play);
            play.setEnabled(wrong == null);
            if (wrong != null) text(wrong);
        } else if (league.step() == League.Step.DAY_OVER) {
            button(t("league.closeDay"), () -> work(t("league.closeDay"), league::closeDay, done -> {
                refresh();
                if (league.step() == League.Step.SEASON_OVER) Forge.openScreen(new LeagueSeasonScreen(league, this));
                celebrate(done);
            }));
            text(t("league.closeDay.note"));
        } else {
            button(t("league.seasonEnd"), () -> Forge.openScreen(new LeagueSeasonScreen(league, this)));
        }

        heading(LeagueText.day(league.shownDay()));
        if (league.shownDay() >= LeagueSeason.DAYS) text(t("league.playoffs.note"));
        Fixture mine = league.myMatch();
        if (mine == null) text(LeagueText.fate(league)); else fixture(mine);
        for (Fixture f : league.season().day(league.division(), league.shownDay())) {
            if (!f.has(LeagueSeason.YOU)) fixture(f);
        }

        heading(t("league.header", LeagueText.division(shown)));
        button(LeagueText.division(shown), () -> pick(t("league.table.name"),
                IntStream.range(0, LeagueSeason.DIVISIONS).boxed().collect(Collectors.toList()), LeagueText::division,
                d -> { shown = d; refresh(); }));
        table(league, shown, this::rival);
        heading(t("league.missions"));
        for (LeagueMission m : league.openMissions()) mission(m, league.canSwap());
        if (league.seasonMission() != null) {
            heading(t("league.missions.season"));
            mission(league.seasonMission(), false);
        }
        heading(t("league.news.title"));
        if (league.news().isEmpty()) text(t("league.news.none"));
        else league.news().forEach(n -> text(LeagueText.news(league, n)));
        heading(t("league.record"));
        text(t("league.record.line", league.wins(), league.losses(), league.bestStreak()));
        career(league.career());
    }

    void resetDivision() { shown = league.division(); refresh(); top(); }

    private void table(League l, int division, java.util.function.IntConsumer onRival) {
        columns(t("league.table.name"), null, t("league.table.played"), t("league.table.won"), t("league.table.drawn"),
                t("league.table.lost"), t("league.table.diff"), t("league.table.points"));
        int rank = 0;
        for (LeagueSeason.Row r : l.season().table(division)) {
            int position = ++rank;
            columns(position + ". " + l.nameOf(r.id), r.id == LeagueSeason.YOU ? null : () -> onRival.accept(r.id),
                    "" + r.played, "" + r.won, "" + r.drawn, "" + r.lost, "" + r.difference(), "" + r.points());
            LeagueSeason.Zone zone = l.season().zoneOf(division, position, r.id);
            String key = switch (zone.name()) {
                case "UP" -> "league.zone.up";
                case "DOWN" -> "league.zone.down";
                case "CHAMPION" -> "league.zone.champion";
                case "PLAY_UP" -> "league.zone.playUp";
                case "PLAY_DOWN" -> "league.zone.playDown";
                default -> null;
            };
            if (key != null) text(t(key));
        }
    }

    private void fixture(Fixture f) {
        if (f.playoff()) text(LeagueText.stake(f));
        FButton home = btn(league.nameOf(f.home()), () -> rival(f.home()));
        FButton away = btn(league.nameOf(f.away()), () -> rival(f.away()));
        if (f.home() == LeagueSeason.YOU) home.setEnabled(false);
        if (f.away() == LeagueSeason.YOU) away.setEnabled(false);
        buttons(home, label(f.played() ? f.homeGames() + " - " + f.awayGames() : t("league.vs"), com.badlogic.gdx.utils.Align.center, null), away);
        if (f.has(LeagueSeason.YOU)) {
            LeagueRival r = league.rival(f.other(LeagueSeason.YOU));
            text(LeagueText.style(r) + " · " + (r.beatYou() + r.lostToYou() == 0 ? t("league.past.none") : t("league.past", r.lostToYou(), r.beatYou())));
        } else if (!f.played() && league.day() == f.day()) {
            int odds = league.odds(f);
            text(t("league.favourite", league.nameOf(odds >= 50 ? f.home() : f.away()), Math.max(odds, 100 - odds)));
            buttons(btn(t("league.simulate"), () -> work(t("league.simulate"), () -> { league.simulate(f); return true; }, done -> refresh())),
                    btn(t("league.watch"), () -> watch(f)));
        }
    }

    private void mission(LeagueMission m, boolean swap) {
        text(LeagueText.mission(m) + " · " + (m.done() ? t("league.missions.done") : Math.min(m.progress(), m.goal()) + "/" + m.goal())
                + " · " + LeagueText.prize(m));
        if (swap) button(t("league.missions.swap"), () -> work(t("league.missions"), () -> { league.swap(m); return true; }, done -> refresh()));
    }

    private void career(List<LeagueRival.Finish> history) {
        for (int i = Math.max(0, history.size() - 12); i < history.size(); i++) {
            LeagueRival.Finish f = history.get(i);
            text(t("league.season", i + 1) + " · " + LeagueText.division(f.division()) + " · " + t("league.place", f.position()));
        }
    }

    private void rival(int id) {
        if (id == LeagueSeason.YOU) return;
        LeagueRival r = league.rival(id);
        if (r != null) Forge.openScreen(new LeaguePage(r.name()) {
            @Override protected void build() {
                heading(r.name());
                text(LeagueText.style(r) + " — " + t("league.style." + r.style().name() + ".desc"));
                int d = league.season().divisionOf(id);
                text(LeagueText.division(d) + " · " + t("league.position.other", league.season().positionOf(id, LeagueSeason.DAYS)));
                text(t("league.past", r.lostToYou(), r.beatYou()));
                if (r.commander() != null && !r.commander().isEmpty()) text(t("league.rival.commander", r.commander()));
                text(t("league.rival.titles", r.titles()));
                button(t("league.rival.deck"), () -> work(t("league.rival.deck"), () -> league.deckOf(r), dck -> {
                    if (dck != null) FDeckViewer.show(dck, true);
                }));
                heading(t("league.rival.career"));
                careerRows();
                heading(LeagueText.when(league));
                for (Fixture f : league.season().calendarOf(id))
                    text(LeagueText.day(f.day()) + " · " + league.nameOf(f.home()) + " " + (f.played() ? f.homeGames() + "-" + f.awayGames() : t("league.vs")) + " " + league.nameOf(f.away()));
            }
            private void careerRows() {
                List<LeagueRival.Finish> history = r.career();
                for (int i = Math.max(0, history.size() - 12); i < history.size(); i++) {
                    LeagueRival.Finish f = history.get(i);
                    text(t("league.season", i + 1) + " · " + LeagueText.division(f.division()) + " · " + t("league.place", f.position()));
                }
            }
        });
    }

    private void play() {
        String opponent = league.opponent().name();
        work(t("app.preparingDuel"), () -> LeagueMatchSession.preparePlayer(league), session ->
                session.start(result -> returned(result, opponent)));
    }
    private void watch(Fixture f) {
        work(t("app.preparingDuel"), () -> LeagueMatchSession.prepareSpectator(league, f), session ->
                session.start(result -> returned(result, null)));
    }
    private void returned(LeagueMatchSession.Result result, String opponent) {
        if (Forge.getCurrentScreen() != this) Forge.openScreen(this);
        refresh();
        if (result == null || result.status() == LeagueMatchSession.Status.FAILED || result.status() == LeagueMatchSession.Status.STALE) {
            message(t("menu.league"), t("conquest.broken"));
            return;
        }
        if (result.payout() != null && result.match() != null) {
            LeagueMatch m = result.match();
            String summary = t("league.result.score", opponent, m.yourGames, m.theirGames) + "\n" + LeagueText.payout(result.payout());
            if (!result.missions().isEmpty()) summary += "\n" + missions(result.missions());
            message(t(m.won ? "league.result.won" : m.drawn ? "league.result.drawn" : "league.result.lost"), summary);
        } else celebrate(result.missions());
    }
}
