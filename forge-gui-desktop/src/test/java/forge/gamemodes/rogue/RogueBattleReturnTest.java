package forge.gamemodes.rogue;

import forge.ai.AITest;
import forge.game.ability.AbilityKey;
import forge.game.phase.PhaseType;
import forge.game.zone.ZoneType;
import org.testng.annotations.Test;
import static org.testng.Assert.assertEquals;

public class RogueBattleReturnTest extends AITest {
    @Test
    public void countsEachReturnInOneBattle() {
        var game = initAndCreateGame();
        var player = game.getPlayers().get(0);
        game.getPhaseHandler().devModeSet(PhaseType.MAIN1, player);
        var action = game.getAction();
        action.moveToPlay(addCardToZone("Swamp", player, ZoneType.Graveyard), null, AbilityKey.newMap());
        var bear = action.moveToPlay(addCardToZone("Runeclaw Bear", player, ZoneType.Hand), null, AbilityKey.newMap());
        assertEquals(player.getAchievementTracker().creaturesReturnedFromGraveyard, 0);
        for (int i = 1; i <= 5; i++) {
            bear = action.moveToPlay(action.moveToGraveyard(bear, null), null, AbilityKey.newMap());
            assertEquals(player.getAchievementTracker().creaturesReturnedFromGraveyard, i);
        }
        assertEquals(game.getPlayers().get(1).getAchievementTracker().creaturesReturnedFromGraveyard, 0);
        assertEquals(initAndCreateGame().getPlayers().get(0).getAchievementTracker().creaturesReturnedFromGraveyard, 0);
    }
}
