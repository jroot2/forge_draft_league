package forge.screens.league;

import forge.Forge;
import forge.card.CardEdition;
import forge.gamemodes.league.*;
import java.util.*;
import java.util.stream.Collectors;

final class LeagueSeasonScreen extends LeaguePage {
    private final League league;
    private final LeagueHomeScreen home;
    private Set<String> retire;

    LeagueSeasonScreen(League league, LeagueHomeScreen home) {
        super(t("league.seasonEnd.title", league.seasonNumber()));
        this.league = league;
        this.home = home;
        retire = new LinkedHashSet<>(league.suggestedRotation());
    }

    @Override protected void build() {
        League.SeasonEnd end = league.lastEnd();
        if (end == null || league.step() != League.Step.SEASON_OVER) return;
        heading(t("league.seasonEnd.place", end.position(), LeagueText.division(end.division())));
        String verdict = end.newDivision() > end.division() ? "up" : end.newDivision() < end.division() ? "down"
                : end.division() == LeagueSeason.DIVISIONS - 1 && end.position() == 1 ? "champion" : "stay";
        heading(t("league.seasonEnd." + verdict, LeagueText.division(end.newDivision())));
        text(t("league.seasonEnd.prize") + ": " + LeagueText.payout(end.prize()));
        heading(t("league.seasonEnd.table"));
        columns(t("league.table.name"), null, t("league.table.played"), t("league.table.won"), t("league.table.drawn"),
                t("league.table.lost"), t("league.table.diff"), t("league.table.points"));
        int rank = 0;
        for (LeagueSeason.Row row : league.season().table(end.division())) {
            columns(++rank + ". " + league.nameOf(row.id), null, "" + row.played, "" + row.won,
                    "" + row.drawn, "" + row.lost, "" + row.difference(), "" + row.points());
        }
        for (int day = LeagueSeason.DAYS; day < LeagueSeason.ROUNDS; day++) {
            for (LeagueSeason.Fixture f : league.season().day(end.division(), day)) {
                text(LeagueText.stake(f) + " · " + league.nameOf(f.home()) + " " + f.homeGames() + "-" + f.awayGames() + " " + league.nameOf(f.away()));
            }
        }
        List<CardEdition> additions = league.newSets();
        if (!additions.isEmpty()) {
            heading(t("league.newSet"));
            text(t("league.newSet.note"));
            CardEdition next = league.nextSet();
            button(next == null ? t("league.newSet.pick") : t("league.newSet.chosen", next.getName()), () ->
                    pick(t("league.newSet.pick"), additions, LeaguePage::edition, e -> {
                        league.setNextSet(e);
                        refresh();
                    }));
            if (next != null) button(t("league.newSet.none"), () -> { league.setNextSet(null); refresh(); });
        }
        List<LeagueSetRotation.Option> options = league.rotation();
        retire.retainAll(options.stream().map(o -> o.edition().getCode()).collect(Collectors.toList()));
        if (!options.isEmpty()) {
            heading(t("rotation.title"));
            text(t("rotation.league", t("rotation.marked")));
            text(t("rotation.now", league.pool().codes().size(), league.retired().size()));
            button(t("rotation.go", retire.size()), () -> Forge.openScreen(
                    new LeagueSetPickerScreen(t("rotation.title"), options.stream().map(LeagueSetRotation.Option::edition).collect(Collectors.toList()),
                            retire, picked -> { retire = new LinkedHashSet<>(picked); refresh(); })));
            for (LeagueSetRotation.Option o : options) {
                if (retire.contains(o.edition().getCode())) text(edition(o.edition()) + " · " + t("rotation.owned", o.owned()));
            }
            String problem = league.rotationProblem(retire);
            if (problem != null) text(issue(problem));
            int lost = league.rotationLoss(retire);
            if (lost > 0) text(t("rotation.lost", lost));
            button(t("rotation.keep"), () -> advance(Set.of()));
            forge.toolbox.FButton selected = button(t("league.next") + " · " + t("rotation.go", retire.size()), () ->
                    confirm(t("rotation.title"), t("rotation.league", ""), () -> advance(Set.copyOf(retire))));
            selected.setEnabled(problem == null && !retire.isEmpty());
        } else button(t("league.next"), () -> advance(Set.of()));
    }

    private void advance(Set<String> selected) {
        work(t("league.next"), () -> {
            String problem = league.rotationProblem(selected);
            if (problem != null) return problem;
            league.nextSeason(selected);
            return null;
        }, problem -> {
            if (problem != null) message(t("rotation.title"), issue(problem));
            else { Forge.back(); home.resetDivision(); }
        });
    }
}
