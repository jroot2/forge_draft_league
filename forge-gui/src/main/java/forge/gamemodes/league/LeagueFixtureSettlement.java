package forge.gamemodes.league;

import forge.deck.Deck;
import java.util.List;

/** A single fixture's settlement, bound to the exact season and day that launched it. */
final class LeagueFixtureSettlement {
    private final League league;
    private final LeagueSeason season;
    private final LeagueSeason.Fixture fixture;
    private final Deck deck;
    private LeagueMatchSession.Result result;

    LeagueFixtureSettlement(League league, LeagueSeason.Fixture fixture, Deck deck) {
        this.league = league;
        this.season = league.season();
        this.fixture = fixture;
        this.deck = deck;
    }

    boolean current() {
        synchronized (league) {
            return fixture != null && !fixture.played() && league.season() == season
                    && league.day() == fixture.day() && season.day(fixture.division(), fixture.day()).contains(fixture)
                    && (!fixture.has(LeagueSeason.YOU) || fixture.equals(league.myMatch()) && league.step() == League.Step.MATCH);
        }
    }

    synchronized LeagueMatchSession.Result played(LeagueMatch match) {
        synchronized (league) {
            if (result != null) return result;
            if (!current()) return finish(LeagueMatchSession.Status.STALE, null, null, List.of());
            if (match == null) return failed();
            if (!fixture.has(LeagueSeason.YOU)) throw new IllegalStateException("Not the player's fixture");
            League.Payout payout = league.finish(match, deck);
            return payout == null ? finish(LeagueMatchSession.Status.STALE, null, null, List.of())
                    : finish(LeagueMatchSession.Status.PLAYED, match, payout, payout.missions());
        }
    }

    synchronized LeagueMatchSession.Result watched(int home, int away) {
        synchronized (league) {
            if (result != null) return result;
            if (!current()) return finish(LeagueMatchSession.Status.STALE, null, null, List.of());
            if (fixture.has(LeagueSeason.YOU)) throw new IllegalStateException("Not a rival fixture");
            return finish(LeagueMatchSession.Status.WATCHED, null, null, league.watched(fixture, home, away));
        }
    }

    synchronized LeagueMatchSession.Result simulate() {
        synchronized (league) {
            if (result != null) return result;
            if (!current()) return finish(LeagueMatchSession.Status.STALE, null, null, List.of());
            if (fixture.has(LeagueSeason.YOU)) throw new IllegalStateException("Not a rival fixture");
            league.simulate(fixture);
            return finish(LeagueMatchSession.Status.SIMULATED, null, null, List.of());
        }
    }

    synchronized LeagueMatchSession.Result stale() {
        return result == null ? finish(LeagueMatchSession.Status.STALE, null, null, List.of()) : result;
    }

    synchronized LeagueMatchSession.Result failed() {
        return result == null ? finish(LeagueMatchSession.Status.FAILED, null, null, List.of()) : result;
    }

    synchronized LeagueMatchSession.Result result() { return result; }

    private LeagueMatchSession.Result finish(LeagueMatchSession.Status status, LeagueMatch match,
            League.Payout payout, List<LeagueMission> missions) {
        result = new LeagueMatchSession.Result(status, match, payout, List.copyOf(missions));
        return result;
    }
}
