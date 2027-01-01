/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/league/LeagueText.java
 * Modified for Forge Draft League: use League text table with Forge language preference.
 */
package forge.gamemodes.league;


/**
 * Como se dice cada cosa de la Liga, en tu idioma. Aparte de las pantallas porque
 * las del PC y las de Android dicen lo mismo.
 */
public final class LeagueText {

    private LeagueText() {
    }

    public static String division(final int d) {
        return LeagueMessages.get("league.division." + d);
    }

    /** En que punto de la temporada va: la jornada, la promocion o acabada. */
    public static String when(final League l) {
        return l.step() == League.Step.SEASON_OVER ? LeagueMessages.get("league.over") : day(l.shownDay());
    }

    /** El titulo de una jornada, o de una ronda de la promocion. */
    public static String day(final int day) {
        return day < LeagueSeason.DAYS ? LeagueMessages.get("league.day", day + 1, LeagueSeason.DAYS)
                : LeagueMessages.get(day == LeagueSeason.DAYS ? "league.playoffs" : "league.playoffs.final");
    }

    /** Lo que se juegan en una eliminatoria, o null si es un partido de liga. */
    public static String stake(final LeagueSeason.Fixture f) {
        return !f.playoff() ? null : LeagueMessages.get(f.isFinal() ? "league.tie.final" : f.toStay() ? "league.tie.stay"
                : "league.tie.semi");
    }

    /** En la promocion y sin jugar tu: como te has quedado. */
    public static String fate(final League l) {
        final int d = l.division();
        final LeagueSeason.Fate f = l.season().fate(LeagueSeason.YOU);
        if (d == LeagueSeason.DIVISIONS - 1 && l.position() == 1) {
            return LeagueMessages.get("league.seasonEnd.champion", division(d));
        }
        return f == LeagueSeason.Fate.UP ? LeagueMessages.get("league.seasonEnd.up", division(d + 1))
                : f == LeagueSeason.Fate.DOWN ? LeagueMessages.get("league.seasonEnd.down", division(d - 1))
                : LeagueMessages.get("league.seasonEnd.stay", division(d));
    }

    public static String style(final LeagueRival r) {
        return LeagueMessages.get("league.style." + r.style().name());
    }

    public static String mission(final LeagueMission m) {
        final String arg = m.kind == LeagueMission.Kind.COLOUR ? LeagueMessages.get("league.colour." + m.arg)
                : m.kind == LeagueMission.Kind.SET ? setName(m.arg) : m.arg;
        return LeagueMessages.get("league.mission." + m.kind.name(), m.target, arg);
    }

    private static String setName(final String code) {
        final forge.card.CardEdition e = forge.model.FModel.getMagicDb().getEditions().get(code);
        return e == null ? code : e.getName();
    }

    public static String prize(final LeagueMission m) {
        return prize(m.prize, m.amount);
    }

    public static String prize(final LeagueMission.Prize what, final int howMuch) {
        return LeagueMessages.get("league.prize." + what.name() + (howMuch == 1 ? ".one" : ""), howMuch);
    }

    /** Todo lo que se ha ganado, en una linea. */
    public static String payout(final League.Payout p) {
        final StringBuilder sb = new StringBuilder();
        final LeagueMission.Prize[] kinds = {LeagueMission.Prize.PACKS, LeagueMission.Prize.CREDITS, LeagueMission.Prize.DUST};
        final int[] amounts = {p.packs(), p.credits(), p.dust()};
        for (int i = 0; i < kinds.length; i++) {
            if (amounts[i] > 0) {
                sb.append(sb.length() == 0 ? "" : "   ·   ").append(prize(kinds[i], amounts[i]));
            }
        }
        return sb.toString();
    }

    public static String news(final League l, final LeagueNews n) {
        final boolean you = n.a() == LeagueSeason.YOU;
        final String key = "league.news." + n.kind().name();
        final String b = n.kind() == LeagueNews.Kind.UP || n.kind() == LeagueNews.Kind.DOWN ? division(n.n())
                : n.b() < 0 ? "" : l.nameOf(n.b());
        // "Le gana a tu" no se dice en ningun idioma: si el que pierde eres tu, va su propia frase.
        final boolean lost = n.b() == LeagueSeason.YOU && n.kind() != LeagueNews.Kind.LEADER;
        return LeagueMessages.get(you ? key + ".you" : lost ? key + ".lost" : key, you ? "" : l.nameOf(n.a()), b, n.n());
    }
}
