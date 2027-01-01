package forge.gamemodes.league;

import org.testng.annotations.Test;

public class LeagueAcquiredBookTest {
    @Test
    public void chronologySurvivesSavingAndLoading() throws Exception {
        LeagueAcquiredBookChecks.run();
    }
}
