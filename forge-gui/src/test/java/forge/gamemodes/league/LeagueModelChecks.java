/*
 * Season simulation and standings checks adapted from NeoForge (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/league/LeagueCheck.java
 * Modified for Forge Draft League: standalone model checks
 * and extra serialization coverage for news and rivals.
 */
package forge.gamemodes.league;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import forge.gamemodes.league.LeagueSeason.Fixture;
import forge.gamemodes.league.LeagueSeason.Row;

final class LeagueModelChecks {
    private LeagueModelChecks() {
    }

    public static void main(final String[] args) {
        run();
    }

    static void run() {
        seasons();
        ties();
        rivalPersistence();
        newsPersistence();
        partialSeasonPersistence();
        System.out.println("League model checks passed.");
    }

    private static void check(final boolean ok, final String what) {
        if (!ok) {
            throw new AssertionError(what);
        }
        System.out.println("PASS: " + what);
    }

    private static void seasons() {
        final Random rnd = new Random(7);
        int[][] seats = new int[LeagueSeason.DIVISIONS][LeagueSeason.SEATS];
        for (int i = 0; i < LeagueSeason.DIVISIONS * LeagueSeason.SEATS; i++) {
            seats[i / LeagueSeason.SEATS][i % LeagueSeason.SEATS] = i;
        }
        boolean everyone = true;
        boolean once = true;
        boolean points = true;
        boolean moves = true;
        boolean saved = true;
        boolean sorted = true;
        boolean playoffs = true;
        for (int n = 0; n < 400; n++) {
            final LeagueSeason s = new LeagueSeason(seats, rnd.nextLong());
            for (int d = 0; d < LeagueSeason.DIVISIONS; d++) {
                final Set<String> pairs = new HashSet<>();
                int given = 0;
                for (int day = 0; day < LeagueSeason.DAYS; day++) {
                    final Set<Integer> today = new HashSet<>();
                    for (final Fixture f : s.day(d, day)) {
                        today.add(f.home());
                        today.add(f.away());
                        pairs.add(Math.min(f.home(), f.away()) + "-" + Math.max(f.home(), f.away()));
                        final int r = rnd.nextInt(10);
                        s.record(f, r == 0 ? 1 : r % 2 == 0 ? 2 : rnd.nextInt(2), r == 0 ? 1 : r % 2 == 0 ? rnd.nextInt(2) : 2);
                        given += r == 0 ? 2 : 3;
                    }
                    once &= today.size() == LeagueSeason.SEATS;
                }
                once &= pairs.size() == LeagueSeason.SEATS * LeagueSeason.DAYS / 2;
                final List<Row> t = s.table(d);
                points &= t.stream().mapToInt(Row::points).sum() == given;
                for (int i = 1; i < t.size(); i++) {
                    sorted &= t.get(i - 1).points() >= t.get(i).points();
                }
            }
            playoffs &= !s.complete();
            for (int d = 0; d < LeagueSeason.DIVISIONS; d++) {
                playoffs &= playoff(s, d, rnd);
            }
            final Map<String, String> m = new TreeMap<>();
            s.write(m);
            final Map<String, String> again = new TreeMap<>();
            LeagueSeason.read(m).write(again);
            saved &= m.equals(again) && s.complete();
            final int[][] next = s.nextSeats();
            final Set<Integer> all = new HashSet<>();
            for (int d = 0; d < LeagueSeason.DIVISIONS; d++) {
                everyone &= next[d].length == LeagueSeason.SEATS;
                Arrays.stream(next[d]).forEach(all::add);
                final List<Row> t = s.table(d);
                int up = 0;
                int down = 0;
                for (int i = 0; i < t.size(); i++) {
                    final int id = t.get(i).id;
                    int to = 0;
                    while (Arrays.stream(next[to]).noneMatch(x -> x == id)) {
                        to++;
                    }
                    up += to == d + 1 ? 1 : 0;
                    down += to == d - 1 ? 1 : 0;
                    moves &= Math.abs(to - d) <= 1 && (i > 0 || d == LeagueSeason.DIVISIONS - 1 || to == d + 1)
                            && (i < 7 || d == 0 || to == d - 1) && (i < 5 || to <= d) && (i > 4 || to >= d);
                }
                moves &= up == (d < LeagueSeason.DIVISIONS - 1 ? 2 : 0) && down == (d > 0 ? 2 : 0);
            }
            everyone &= all.size() == LeagueSeason.DIVISIONS * LeagueSeason.SEATS;
            seats = next;
        }
        check(once, "400 temporadas: cada dia juegan los ocho, y todos contra todos una sola vez");
        check(points && sorted, "los puntos repartidos cuadran y la tabla va por puntos");
        check(playoffs, "la promocion: 2 contra 5, 3 contra 4, 6 contra 7 y la final; en empate pasa el de mas arriba");
        check(moves, "suben dos (el primero siempre) y bajan dos (el ultimo siempre); de Bronce no se baja ni de Leyenda se sube");
        check(everyone, "siempre ocho por liga y nadie se pierde");
        check(saved, "guardada y releida es la misma");
    }

    /** Juega la promocion de una liga, con empates, y mira que juegue y pase quien toca. */
    private static boolean playoff(final LeagueSeason s, final int d, final Random rnd) {
        final boolean top = d == LeagueSeason.DIVISIONS - 1;
        final List<Row> t = s.table(d);
        final List<Fixture> first = s.day(d, LeagueSeason.DAYS);
        boolean ok = first.size() == (top || d == 0 ? top ? 1 : 2 : 3) && s.day(d, LeagueSeason.DAYS + 1).isEmpty();
        for (final Fixture f : first) {
            final int a = place(t, f.home());
            final int b = place(t, f.away());
            ok &= f.toStay() ? a == 6 && b == 7 : a + b == 7 && a < b && a > 1;
        }
        final Set<Integer> winners = new HashSet<>();
        for (int round = LeagueSeason.DAYS; round < LeagueSeason.ROUNDS; round++) {
            for (final Fixture f : s.day(d, round)) {
                ok &= f.playoff() && !f.played() && f.through() < 0
                        && s.fate(f.home()) == LeagueSeason.Fate.OPEN && s.fate(f.away()) == LeagueSeason.Fate.OPEN;
                final int r = rnd.nextInt(5);
                ok &= s.record(f, r == 0 ? 1 : r < 3 ? 2 : 1, r == 0 ? 1 : r < 3 ? 0 : 2) && !s.record(f, 2, 0);
                final Fixture done = s.matchOf(f.home(), round);
                final int through = r < 3 ? f.home() : f.away();
                ok &= done.through() == through && s.fate(done.other(through))
                        == (f.toStay() ? LeagueSeason.Fate.DOWN : LeagueSeason.Fate.STAYS);
                if (f.isFinal()) {
                    ok &= winners.contains(f.home()) && winners.contains(f.away()) && place(t, f.home()) < place(t, f.away())
                            && s.fate(through) == LeagueSeason.Fate.UP;
                } else if (!f.toStay()) {
                    winners.add(through);
                }
            }
        }
        // Y la tabla no se entera: es la de las siete jornadas.
        final List<Row> after = s.table(d);
        for (int i = 0; i < t.size(); i++) {
            ok &= t.get(i).id == after.get(i).id && t.get(i).points() == after.get(i).points() && after.get(i).played == 7;
        }
        return ok;
    }

    private static int place(final List<Row> t, final int id) {
        int i = 0;
        while (t.get(i).id != id) {
            i++;
        }
        return i + 1;
    }

    /** A igualdad de puntos manda lo que hicieron entre ellos, no la diferencia. */
    private static void ties() {
        final int[][] seats = new int[LeagueSeason.DIVISIONS][LeagueSeason.SEATS];
        for (int i = 0; i < LeagueSeason.DIVISIONS * LeagueSeason.SEATS; i++) {
            seats[i / LeagueSeason.SEATS][i % LeagueSeason.SEATS] = i;
        }
        boolean ok = true;
        for (int seed = 0; seed < 50; seed++) {
            final LeagueSeason s = new LeagueSeason(seats, seed);
            // El 1 le gana al 2 y pierde con el 3; el 2 gana a todos los demas por mas partidas.
            for (int day = 0; day < LeagueSeason.DAYS; day++) {
                for (final Fixture f : s.day(0, day)) {
                    final int a = Math.min(f.home(), f.away());
                    final int b = Math.max(f.home(), f.away());
                    final int w = a == 1 && b == 2 ? 1 : a == 1 && b == 3 ? 3 : a == 0 && b <= 2 ? b : a == 0 ? 0 : a;
                    final boolean clean = w != 1;
                    final int l = clean ? 0 : 1;
                    s.record(f, f.home() == w ? 2 : l, f.away() == w ? 2 : l);
                }
            }
            final List<Row> t = s.table(0);
            ok &= t.get(0).id == 1 && t.get(1).id == 2 && t.get(0).points() == t.get(1).points()
                    && t.get(0).difference() < t.get(1).difference();
        }
        check(ok, "a igualdad de puntos manda el partido entre ellos");
    }

    private static void rivalPersistence() {
        final LeagueRival r = new LeagueRival(17);
        r.name = "Test rival";
        r.face = 4;
        r.style = LeagueRival.Style.CONTROL;
        r.power = 37.5;
        r.deckPower = 35.5;
        r.commander = "Test commander";
        r.titles = 2;
        r.beatYou = 3;
        r.lostToYou = 4;
        r.career.add(new LeagueRival.Finish(3, 5));
        r.career.add(new LeagueRival.Finish(4, 1));
        final Map<String, String> original = new TreeMap<>();
        r.write(original);
        final LeagueRival restored = LeagueRival.read(r.id, original);
        final Map<String, String> roundTrip = new TreeMap<>();
        restored.write(roundTrip);
        check(original.equals(roundTrip) && restored.bestDivision() == 4, "Rival career and statistics survive round-trip");
        final Random random = new Random(11);
        boolean valid = true;
        for (int d = 0; d < LeagueSeason.DIVISIONS; d++) {
            for (int i = 0; i < 50; i++) {
                final double initial = LeagueRival.firstPower(d, random);
                restored.rest(d, random);
                valid &= initial >= 0 && initial <= 100 && restored.power() >= 0 && restored.power() <= 100;
            }
        }
        check(valid, "Rival power remains in range during season transitions");
    }

    private static void newsPersistence() {
        for (final LeagueNews.Kind kind : LeagueNews.Kind.values()) {
            final LeagueNews news = new LeagueNews(kind, 12, 4, 3);
            check(news.equals(LeagueNews.read(news.write())), "News round-trip: " + kind);
        }
        check(LeagueNews.read("invalid") == null, "Invalid news is ignored");
    }

    private static void partialSeasonPersistence() {
        final int[][] seats = new int[LeagueSeason.DIVISIONS][LeagueSeason.SEATS];
        for (int i = 0; i < LeagueSeason.DIVISIONS * LeagueSeason.SEATS; i++) {
            seats[i / LeagueSeason.SEATS][i % LeagueSeason.SEATS] = i;
        }
        final LeagueSeason season = new LeagueSeason(seats, 27);
        final Fixture fixture = season.matchOf(LeagueSeason.YOU, 0);
        check(season.record(fixture, 2, 1), "First result accepted");
        check(!season.record(fixture, 0, 2), "An already recorded result cannot be replaced");
        final Map<String, String> saved = new TreeMap<>();
        season.write(saved);
        final LeagueSeason restored = LeagueSeason.read(saved);
        check(!restored.complete() && restored.matchOf(LeagueSeason.YOU, 0).equals(season.matchOf(LeagueSeason.YOU, 0))
                && restored.calendarOf(LeagueSeason.YOU).equals(season.calendarOf(LeagueSeason.YOU)),
                "Partial season retains schedule and played result");
    }
}
