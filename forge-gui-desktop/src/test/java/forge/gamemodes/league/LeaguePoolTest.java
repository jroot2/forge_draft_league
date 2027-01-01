package forge.gamemodes.league;

import forge.card.CardMockTestCase;
import forge.item.PaperCard;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LeaguePoolTest extends CardMockTestCase {
    @Test
    public void poolSelectionRoundTrips() {
        Assert.assertTrue(LeaguePool.parse("").isAll());
        LeaguePool empty = LeaguePool.parse("set:");
        Assert.assertFalse(empty.isAll());
        Assert.assertTrue(empty.codes().isEmpty());
        LeaguePool chosen = LeaguePool.sets(List.of("DMU", "LEA", "LEA"));
        Assert.assertEquals(chosen.sets, List.of("LEA", "DMU"));
        Assert.assertEquals(LeaguePool.parse(chosen.serialize()), chosen);
        LeaguePool range = LeaguePool.range("DMU", "LEA", true, true);
        Assert.assertEquals(range.from, "LEA");
        Assert.assertEquals(range.to, "DMU");
        Assert.assertEquals(LeaguePool.parse(range.serialize()), range);
    }

    @Test
    public void restrictedPoolUsesEligiblePrintsAndFreeBasics() {
        FModel.getPreferences().setPref(FPref.LEAGUE_REMEMBER_ART, false);
        LeaguePool pool = LeaguePool.set("LEA");
        PaperCard bolt = FModel.getMagicDb().getCommonCards().getCard("Lightning Bolt", "M11");
        PaperCard sheoldred = FModel.getMagicDb().getCommonCards().getCard("Sheoldred, the Apocalypse", "DMU");
        Assert.assertNotNull(bolt);
        Assert.assertNotNull(sheoldred);
        Assert.assertTrue(pool.allows(bolt));
        Assert.assertEquals(pool.printing(bolt).getEdition(), "LEA");
        Assert.assertFalse(pool.allows(sheoldred));
        Assert.assertTrue(LeagueCardRules.isFreeBasic(FModel.getMagicDb().getCommonCards().getCard("Forest")));
        Assert.assertFalse(LeagueCardRules.isFreeBasic(FModel.getMagicDb().getCommonCards().getCard("Snow-Covered Forest")));
    }
}
