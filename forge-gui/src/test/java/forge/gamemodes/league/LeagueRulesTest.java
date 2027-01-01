package forge.gamemodes.league;

import forge.card.CardRarity;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Regression cases taken from the pinned NeoForge LeagueCheck, without a running GUI. */
public class LeagueRulesTest {
    @Test
    public void matchResultsFollowReferenceRules() {
        check(true, true, 2, 1, 3, true, 2, 1);
        check(true, true, 1, 0, 1, false, 1, 0);
        check(true, false, 1, 1, 3, true, 1, 2);
        check(true, null, 0, 1, 1, true, 0, 2);
        check(true, null, 0, 0, 1, true, 0, 2);
        check(true, null, 0, 0, 1, false, 0, 0);
        check(true, null, 1, 1, 3, true, 1, 1);
        Assert.assertNull(LeagueMatch.score(false, null, 0, 0, 1, false));
        LeagueMatch result = new LeagueMatch(2, 1).table(13, 9, new LeagueGameStats.Totals(31, 14, 5, 6, 2));
        Assert.assertEquals(result.turns, 7);
        Assert.assertEquals(result.life, 9);
        Assert.assertEquals(result.damage, 31);
        Assert.assertEquals(result.spells, 14);
        Assert.assertEquals(result.kills, 5);
        Assert.assertEquals(result.lifeGained, 6);
        Assert.assertEquals(result.countered, 2);
    }

    private static void check(boolean completed, Boolean won, int mine, int theirs, int games,
                              boolean bo3, int expectedMine, int expectedTheirs) {
        LeagueMatch result = LeagueMatch.score(completed, won, mine, theirs, games, bo3);
        Assert.assertNotNull(result);
        Assert.assertEquals(result.yourGames, expectedMine);
        Assert.assertEquals(result.theirGames, expectedTheirs);
        Assert.assertEquals(result.won, expectedMine > expectedTheirs);
        Assert.assertEquals(result.drawn, expectedMine == expectedTheirs);
    }

    @Test
    public void everyMissionCanCompleteAndRoundTrip() {
        for (LeagueMission.Kind k : LeagueMission.Kind.values()) {
            String arg = k == LeagueMission.Kind.COLOUR ? "R" : k == LeagueMission.Kind.SET ? "M10" : "";
            LeagueMission q = new LeagueMission(k, k.min, arg, LeagueMission.Prize.PACKS, 1, 0);
            for (int i = 1; i <= 10 && !q.done(); i++) {
                LeagueMatch m = new LeagueMatch(2, 0);
                m.turns = k == LeagueMission.Kind.LONG ? 20 : 5;
                m.life = k == LeagueMission.Kind.CLOSE ? 2 : 40;
                m.damage = m.spells = m.kills = m.lifeGained = m.countered = 9;
                m.colours = "R";
                m.creatures = k == LeagueMission.Kind.FEW_CREATURES ? 5 : 30;
                m.sets.put("M10", 20);
                m.craftedInDeck = m.rivalAbove = m.rivalLeads = m.owed = true;
                q.match(null, m, i);
                q.happened(k, k.season() || k == LeagueMission.Kind.OPEN || k == LeagueMission.Kind.CRAFT
                        || k == LeagueMission.Kind.WATCH || k == LeagueMission.Kind.TOP_TWO ? 1 : 0);
                Assert.assertEquals(LeagueMission.read(q.write()).write(), q.write(), k.name());
            }
            Assert.assertTrue(q.done(), k.name());
            LeagueMission untouched = new LeagueMission(k, k.min, "R", LeagueMission.Prize.PACKS, 1, 0);
            LeagueMatch lost = new LeagueMatch(0, 2);
            lost.life = -3;
            lost.turns = 5;
            Assert.assertFalse(untouched.match(null, lost, 0), k.name());
        }
    }

    @Test
    public void economyAndSimulationConstants() {
        Assert.assertEquals(LeagueCraft.cost(CardRarity.Common), 40);
        Assert.assertEquals(LeagueCraft.cost(CardRarity.Uncommon), 120);
        Assert.assertEquals(LeagueCraft.cost(CardRarity.Rare), 600);
        Assert.assertEquals(LeagueCraft.cost(CardRarity.MythicRare), 1600);
        Assert.assertEquals(LeagueCraft.gain(CardRarity.MythicRare), 400);
        Assert.assertEquals(League.chance(50, 50, false), 0.5);
        Assert.assertEquals(League.chance(1000, 0, false), 0.88, 0.00001);
        Assert.assertEquals(League.chance(0, 1000, false), 0.12, 0.00001);
        Assert.assertTrue(League.chance(90, 45, false) > League.chance(90, 45, true));
    }
}
