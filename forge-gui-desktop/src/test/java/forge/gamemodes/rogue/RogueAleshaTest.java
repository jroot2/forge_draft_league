package forge.gamemodes.rogue;

import forge.card.CardMockTestCase;
import forge.deck.PreconArchive;
import forge.item.PaperCard;
import forge.model.FModel;
import java.util.Set;
import java.util.stream.Collectors;
import org.mockito.Mockito;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class RogueAleshaTest extends CardMockTestCase {
    @Test
    public void loadsApprovedCards() {
        var deck = RogueConfig.loadRogueDecks().stream()
                .filter(d -> "Alesha, Who Laughs at Fate".equals(d.getCommanderCardName()))
                .findFirst().orElseThrow();
        assertEquals(deck.getStartDeck().getCommanders().size(), 1);
        var main = deck.getStartDeck().getMain().toFlatList();
        assertEquals(main.size(), 35);
        assertEquals(main.stream().filter(c -> c.getRules().getType().isCreature()).count(), 14L);
        assertEquals(main.stream().filter(c -> c.getRules().getType().isLand()).count(), 14L);
        var pool = deck.getRewardPoolCards();
        assertEquals(pool.size(), 175);
        assertEquals(deck.drawRewardOptions(175, null).size(), 175);
        var run = new RogueRun(deck);
        var available = deck.drawRewardOptions(175, run.getNotAlreadyInDeckPredicate());
        assertTrue(available.stream().anyMatch(card -> card.getName().equals("Shredder's Revenge")));
        assertFalse(available.stream().anyMatch(card -> card.getName().equals("Fanatical Firebrand")));
        Set<String> names = pool.stream().map(PaperCard::getName).collect(Collectors.toSet());
        assertEquals(names.size(), 175);
        assertTrue(names.containsAll(Set.of("Fanatical Firebrand", "Bitterbloom Bearer", "Vampire Gourmand",
                "Burglar Rat", "Perforating Artist", "Shredder's Revenge", "Tweeze", "Burst Lightning",
                "Abrade", "Hero's Downfall", "Swamp", "Mountain", "Bloodfell Caves", "Temple of Malice",
                "Razortrap Gorge", "Blood Crypt")));
        for (PaperCard card : main) assertTrue(names.contains(card.getName()), card.getName());
        for (PaperCard card : pool) {
            assertTrue(card.getRules().getColorIdentity().hasNoColorsExcept(
                    deck.getCommanderCard().getRules().getColorIdentity()), card.getName());
        }
        try (var mocked = Mockito.mockStatic(RogueMetaProgress.class)) {
            var progress = Mockito.mock(RogueMetaProgress.class);
            mocked.when(RogueMetaProgress::getInstance).thenReturn(progress);
            Mockito.when(progress.getProgressionStatValue("LaughAtFate")).thenReturn(4, 5);
            assertFalse(deck.getUnlockCondition().evaluate());
            assertTrue(deck.getUnlockCondition().evaluate());
        }
    }

    @Test
    public void singleBattleMaximumIncludesDefeat() {
        var run = new RogueRun();
        var progress = Mockito.mock(RogueMetaProgress.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doNothing().when(progress).checkForNewUnlocks(RogueStats.LAUGH_AT_FATE);
        run.setLastBattleReturns(3);
        RogueStats.LAUGH_AT_FATE.onMatchCompleted(run, progress, true);
        run.setLastBattleReturns(2);
        RogueStats.LAUGH_AT_FATE.onMatchCompleted(run, progress, true);
        assertEquals(progress.getProgressionStatValue("LaughAtFate"), 3);
        run.setLastBattleReturns(5);
        RogueStats.LAUGH_AT_FATE.onMatchCompleted(run, progress, false);
        assertEquals(progress.getProgressionStatValue("LaughAtFate"), 5);
    }

    @Test
    public void archivePreservesOriginalDecks() {
        fModelMock.when(FModel::getBlocks).thenCallRealMethod();
        fModelMock.when(FModel::getDecks).thenCallRealMethod();
        var archive = new PreconArchive();
        int total = 0;
        for (var category : PreconArchive.Category.values()) {
            assertFalse(archive.groups(category).isEmpty(), category.name());
            for (var group : archive.groups(category).values()) {
                for (var entry : group) {
                    total++;
                    assertFalse(PreconArchive.summary(entry).isBlank());
                    assertNotNull(entry.proxy().getColorIdentity());
                }
            }
        }
        assertEquals(total, PreconArchive.decks().size());
        var original = archive.groups(PreconArchive.Category.Commander).values().iterator().next().get(0).proxy().getDeck();
        int before = original.getMain().countAll();
        var copy = PreconArchive.forConstructed(original);
        assertTrue(copy.getCommanders().isEmpty());
        assertFalse(original.getCommanders().isEmpty());
        assertEquals(original.getMain().countAll(), before);
        assertEquals(copy.getMain().countAll(), before + original.getCommanders().size());
    }
}
