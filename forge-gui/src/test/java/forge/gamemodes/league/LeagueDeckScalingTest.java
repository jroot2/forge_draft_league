package forge.gamemodes.league;

import org.testng.Assert;
import org.testng.annotations.Test;

public class LeagueDeckScalingTest {
    @Test
    public void originalPowerThresholds() {
        Assert.assertEquals(LeagueDecks.packsFor(0), 8);
        Assert.assertEquals(LeagueDecks.packsFor(100), 83);
        Assert.assertEquals(LeagueDecks.copiesFor(0), 1);
        Assert.assertEquals(LeagueDecks.copiesFor(26), 2);
        Assert.assertEquals(LeagueDecks.copiesFor(52), 3);
        Assert.assertEquals(LeagueDecks.copiesFor(78), 4);
        Assert.assertEquals(LeagueDecks.clumsiness(0), 34.1, 0.00001);
        Assert.assertEquals(LeagueDecks.clumsiness(62), 0.0);
        Assert.assertEquals(LeagueDecks.weakShare(0), 0.7);
        Assert.assertEquals(LeagueDecks.weakShare(44), 0.375);
        Assert.assertEquals(LeagueDecks.weakShare(88), 0.0);
        Assert.assertEquals(LeagueDecks.tierFor(21.99), LeagueDecks.Tier.EASY);
        Assert.assertEquals(LeagueDecks.tierFor(22), LeagueDecks.Tier.MEDIUM);
        Assert.assertEquals(LeagueDecks.tierFor(48), LeagueDecks.Tier.HARD);
        Assert.assertEquals(LeagueDecks.tierFor(78), LeagueDecks.Tier.EXPERT);
    }
}
