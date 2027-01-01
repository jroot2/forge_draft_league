package forge.gamemodes.league;

import org.testng.annotations.Test;

public class LeagueModelTest {
    @Test
    public void preservesNeoForgeSeasonAndRivalBehaviour() {
        LeagueModelChecks.run();
    }
}
