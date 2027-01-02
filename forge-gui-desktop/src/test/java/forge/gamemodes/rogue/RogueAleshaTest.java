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
        var standard = new java.util.HashMap<String, PreconArchive.Entry>();
        int total = 0;
        for (var category : PreconArchive.Category.values()) {
            assertFalse(archive.groups(category).isEmpty(), category.name());
            var previous = java.time.LocalDate.MIN;
            for (var pair : archive.groups(category).entrySet()) {
                var group = pair.getValue();
                assertFalse(group.get(0).date().isBefore(previous), pair.getKey());
                previous = group.get(0).date();
                assertTrue(pair.getKey().contains(String.valueOf(previous.getYear())), pair.getKey());
                var lastSet = java.time.LocalDate.MIN;
                for (var entry : group) {
                    total++;
                    assertFalse(entry.date().isBefore(lastSet));
                    lastSet = entry.date();
                    assertTrue(entry.product().contains(String.valueOf(lastSet.getYear())), entry.product());
                    assertFalse(PreconArchive.summary(entry).contains("Themes:"));
                    if (category == PreconArchive.Category.Standard) {
                        assertNull(standard.put(entry.proxy().getName(), entry));
                    }
                    assertFalse(PreconArchive.summary(entry).isBlank());
                    assertNotNull(entry.proxy().getColorIdentity());
                }
            }
        }
        assertEquals(total, PreconArchive.decks().size());
        var foundations = archive.groups(PreconArchive.Category.Standard).get("Foundations (2024)");
        assertEquals(foundations.size(), 10);
        var pairs = new java.util.HashSet<Byte>();
        for (var entry : foundations) {
            assertTrue(entry.proxy().getName().contains("Starter Collection example"));
            assertEquals(entry.proxy().getColorIdentity().countColors(), 2, entry.proxy().getName());
            assertTrue(pairs.add(entry.proxy().getColorIdentity().getColor()));
            for (var card : entry.proxy().getDeck().getMain().toFlatList()) {
                assertEquals(card.getEdition(), "FDN", card.getName());
            }
        }
        assertEquals(archive.groups(PreconArchive.Category.Other).get("Foundations Beginner Box (2024)").size(), 10);
        var index = forge.util.FileUtil.readFile(forge.localinstance.properties.ForgeConstants.RES_DIR
                + "precon-archive/standard.tsv");
        assertTrue(index.size() >= 604);
        var differences = new java.util.ArrayList<String>();
        for (String line : index) {
            var fields = line.split("\t");
            var entry = standard.get(fields[3]);
            assertNotNull(entry, fields[3]);
            var deck = entry.proxy().getDeck();
            int side = deck.has(forge.deck.DeckSection.Sideboard) ? deck.get(forge.deck.DeckSection.Sideboard).countAll() : 0;
            if (deck.getMain().countAll() != Integer.parseInt(fields[5]) || side != Integer.parseInt(fields[6])) {
                differences.add(fields[3] + " " + deck.getMain().countAll() + "/" + side);
            }
        }
        assertTrue(differences.isEmpty(), differences.toString());
        var original = archive.groups(PreconArchive.Category.Commander).values().iterator().next().get(0).proxy().getDeck();
        int before = original.getMain().countAll();
        var copy = PreconArchive.forConstructed(original);
        assertTrue(copy.getCommanders().isEmpty());
        assertFalse(original.getCommanders().isEmpty());
        assertEquals(original.getMain().countAll(), before);
        assertEquals(copy.getMain().countAll(), before + original.getCommanders().size());
    }
}
