package forge.gamemodes.league;

import forge.card.CardEdition;
import forge.card.CardMockTestCase;
import forge.deck.Deck;
import forge.item.PaperCard;
import forge.itemmanager.ColumnDef;
import forge.itemmanager.ItemManagerConfig;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import java.io.File;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Use the real Forge card database, with a temporary save directory. */
public class LeagueCampaignTest extends CardMockTestCase {
    @Test
    public void createOpenBuyPlayAndReload() throws Exception {
        File root = Files.createTempDirectory("league-campaign").toFile();
        League l = null;
        try {
            FModel.getPreferences().setPref(FPref.PLAYER_NAME, "League Test Player");
            FModel.getPreferences().setPref(FPref.LEAGUE_CUSTOM_PACKS, false);
            FModel.getPreferences().setPref(FPref.LEAGUE_REMEMBER_ART, false);
            FModel.getPreferences().setPref(FPref.UI_LANGUAGE, "en-US");
            LeaguePool pool = LeaguePool.sets(List.of("M10", "ISD"));
            Assert.assertNull(League.problem(pool, false));
            l = League.create(root, pool, false, null);
            Assert.assertNotNull(l);
            Assert.assertEquals(l.division(), 0);
            Assert.assertEquals(l.packs(), League.START_PACKS);
            Assert.assertEquals(l.credits(), League.PACK_PRICE);
            Assert.assertNull(l.deck());
            Assert.assertEquals(l.openMissions().size(), League.MISSIONS);
            Assert.assertNotNull(l.seasonMission());
            Set<String> names = new HashSet<>();
            for (int id = 0; id < 48; id++) names.add(l.nameOf(id));
            Assert.assertEquals(names.size(), 48);
            Assert.assertFalse(l.buyPacks(2));
            Assert.assertTrue(l.buyPacks(1));
            Assert.assertEquals(l.credits(), 0);
            Assert.assertEquals(l.packs(), League.START_PACKS + 1);
            CardEdition out = FModel.getMagicDb().getEditions().get("KTK");
            Assert.assertTrue(l.open(out, 1).cards().isEmpty());
            Assert.assertEquals(l.packs(), League.START_PACKS + 1);
            CardEdition m10 = FModel.getMagicDb().getEditions().get("M10");
            List<LeaguePackContents.Pull> preview = LeaguePackContents.of(m10);
            Assert.assertFalse(preview.isEmpty());
            Assert.assertTrue(preview.stream().allMatch(p -> p.getCard() != null && p.getPerPack() > 0));
            Assert.assertTrue(preview.stream().anyMatch(p -> p.getCard().getName().equals("Lightning Bolt")));
            Assert.assertEquals(l.packs(), League.START_PACKS + 1);
            Assert.assertEquals(l.credits(), 0);
            Assert.assertEquals(l.cards().countAll(), 0);
            Assert.assertSame(LeaguePackContents.of(m10), preview);
            League.Opened opened = l.open(m10, 6);
            Assert.assertFalse(opened.cards().isEmpty());
            Assert.assertEquals(l.cards().countAll(), opened.cards().size());
            Assert.assertTrue(opened.cards().stream().noneMatch(LeagueCardRules::isFreeBasic));
            League.Opened rest = l.open(FModel.getMagicDb().getEditions().get("ISD"), 99);
            Assert.assertEquals(l.cards().countAll(), opened.cards().size() + rest.cards().size());

            // A reloaded campaign keeps the same collection, missions and opponent.
            League again = League.byId(root, l.id());
            Assert.assertNotNull(again);
            Assert.assertEquals(again.cards().countAll(), l.cards().countAll());
            Assert.assertEquals(again.openMissions().stream().map(LeagueMission::write).toList(),
                    l.openMissions().stream().map(LeagueMission::write).toList());
            Assert.assertEquals(again.opponent().name(), l.opponent().name());
            Assert.assertEquals(League.all(root).size(), 1);
            Assert.assertNull(League.byId(root, "../"));

            // Check owned printings and documented protection for cards in decks.
            PaperCard card = opened.cards().get(0);
            Deck protectedDeck = new Deck("Protected card test");
            protectedDeck.getMain().add(card, again.cards().count(card));
            again.decks().add(protectedDeck);
            Assert.assertEquals(LeagueCraft.spare(again, card), 0);
            Assert.assertEquals(LeagueCraft.breakUp(again, card, 1), 0);
            again.decks().delete(protectedDeck.getName());
            Assert.assertTrue(LeagueCraft.spare(again, card) > 0);
            Assert.assertTrue(new LeagueDeckContext(again).printingsOf(card).contains(card));

            // The original dust exchange uses one quarter of crafting cost.
            PaperCard disposable = again.cards().toFlatList().stream()
                    .filter(c -> LeagueCraft.gain(c.getRarity()) >= 40)
                    .findFirst().orElseThrow();
            int dustBefore = again.dust(), countBefore = again.cards().count(disposable);
            LeagueMarks marks = new LeagueMarks();
            marks.set(disposable, 1, LeagueCraft.spare(again, disposable));
            int gain = marks.dust();
            Assert.assertTrue(gain >= 40);
            Assert.assertFalse(marks.detail().isEmpty());
            Assert.assertEquals(marks.breakAll(again)[0], 1);
            Assert.assertEquals(again.cards().count(disposable), countBefore - 1);
            Assert.assertEquals(again.dust(), dustBefore + gain);
            PaperCard bolt = FModel.getMagicDb().getCommonCards().getCard("Lightning Bolt", "M10");
            Assert.assertNotNull(bolt);
            int beforeCraft = again.cards().count(bolt);
            List<LeagueMission> rewards = LeagueCraft.craft(again, bolt);
            Assert.assertNotNull(rewards);
            Assert.assertEquals(again.cards().count(bolt), beforeCraft + 1);
            long acquired = new LeagueDeckContext(again).acquiredAt(bolt);
            Assert.assertTrue(acquired > 0);
            League reloaded = League.byId(root, again.id());
            Assert.assertNotNull(reloaded);
            Assert.assertEquals(new LeagueDeckContext(reloaded).acquiredAt(bolt), acquired);
            Assert.assertTrue(again.autoDeck());
            Assert.assertNull(again.deckProblem());

            // AI simulation is seeded and recording the result twice does not pay twice.
            LeagueSeason.Fixture other = again.season().day(0, 0).stream()
                    .filter(f -> !f.has(LeagueSeason.YOU)).findFirst().orElseThrow();
            Assert.assertTrue(java.util.Arrays.equals(again.simulated(other), l.simulated(other)));
            // The session cannot pay twice, retry a failed engine result, or settle a later day's fixture.
            LeagueFixtureSettlement stale = new LeagueFixtureSettlement(again, again.myMatch(), again.deck());
            LeagueFixtureSettlement failure = new LeagueFixtureSettlement(again, again.myMatch(), again.deck());
            Assert.assertEquals(failure.failed().status(), LeagueMatchSession.Status.FAILED);
            Assert.assertSame(failure.played(new LeagueMatch(1, 0)), failure.result());
            Assert.assertFalse(again.myMatch().played());
            LeagueFixtureSettlement watch = new LeagueFixtureSettlement(again, other, null);
            int[] predicted = again.simulated(other);
            Assert.assertEquals(watch.simulate().status(), LeagueMatchSession.Status.SIMULATED);
            LeagueSeason.Fixture recorded = again.season().day(0, 0).get(other.game());
            Assert.assertEquals(recorded.homeGames(), predicted[0]);
            Assert.assertEquals(recorded.awayGames(), predicted[1]);
            Assert.assertSame(watch.watched(0, 1), watch.result());
            LeagueSeason.Fixture watchedFixture = again.season().day(0, 0).stream()
                    .filter(f -> !f.played() && !f.has(LeagueSeason.YOU)).findFirst().orElseThrow();
            LeagueFixtureSettlement actualWatch = new LeagueFixtureSettlement(again, watchedFixture, null);
            Assert.assertEquals(actualWatch.watched(1, 0).status(), LeagueMatchSession.Status.WATCHED);
            Assert.assertSame(actualWatch.simulate(), actualWatch.result());
            LeagueFixtureSettlement player = new LeagueFixtureSettlement(again, again.myMatch(), again.deck());
            LeagueMatchSession.Result winResult = player.played(new LeagueMatch(1, 0));
            Assert.assertEquals(winResult.status(), LeagueMatchSession.Status.PLAYED);
            League.Payout win = winResult.payout();
            Assert.assertNotNull(win);
            Assert.assertEquals(win.credits(), 60);
            Assert.assertEquals(win.packs(), 1);
            int credits = again.credits(), packs = again.packs();
            Assert.assertNull(again.finish(new LeagueMatch(1, 0), null));
            Assert.assertEquals(again.credits(), credits);
            Assert.assertEquals(again.packs(), packs);
            Assert.assertSame(player.played(LeagueMatch.lost(0, false)), winResult);
            Assert.assertEquals(stale.played(new LeagueMatch(1, 0)).status(), LeagueMatchSession.Status.STALE);
            Assert.assertEquals(again.credits(), credits);
            Assert.assertEquals(again.packs(), packs);
            int days = 0;
            while (again.step() != League.Step.SEASON_OVER && days++ < 15) {
                if (again.step() == League.Step.MATCH) {
                    again.finish(new LeagueMatch(again.bestOfThree(again.myMatch()) ? 2 : 1, 0), again.deck());
                } else {
                    again.closeDay();
                }
            }
            Assert.assertEquals(again.step(), League.Step.SEASON_OVER);
            Assert.assertEquals(again.lastEnd().position(), 1);
            Assert.assertEquals(again.lastEnd().newDivision(), 1);
            Assert.assertEquals(again.career().size(), 1);
            Assert.assertTrue(again.rotationProblem(pool.codes()) != null);
            CardEdition ktk = FModel.getMagicDb().getEditions().get("KTK");
            Assert.assertTrue(again.newSets().contains(ktk));
            again.setNextSet(ktk);
            League saved = League.byId(root, l.id());
            Assert.assertEquals(saved.nextSet(), ktk);
            again.nextSeason();
            Assert.assertEquals(again.division(), 1);
            Assert.assertEquals(again.seasonNumber(), 2);
            Assert.assertTrue(again.boosterSets().contains(ktk));
            Assert.assertEquals(again.day(), 0);
            Assert.assertEquals(League.byId(root, l.id()).seasonNumber(), 2);
        } finally {
            if (l != null) l.delete();
            try (var paths = Files.walk(root.toPath())) {
                for (var path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }

    @Test
    public void leagueInventoryConfigurationIsIndependentOfQuestAndCatalog() {
        var cols = ItemManagerConfig.LEAGUE_EDITOR_POOL.getCols();
        Assert.assertTrue(cols.containsKey(ColumnDef.NEW));
        Assert.assertTrue(cols.containsKey(ColumnDef.QUANTITY));
        Assert.assertNotSame(cols, ItemManagerConfig.QUEST_EDITOR_POOL.getCols());
        Assert.assertNotSame(cols, ItemManagerConfig.CARD_CATALOG.getCols());
    }

    @Test
    public void localizedLeagueMessagesFollowForgePreference() {
        FModel.getPreferences().setPref(FPref.UI_LANGUAGE, "en-US");
        Assert.assertEquals(LeagueMessages.get("league.deck.first"), "My first deck");
        Assert.assertEquals(LeagueMessages.get("league.deck.missing", "Wak'dern"), "You don't own enough copies of Wak'dern");
        FModel.getPreferences().setPref(FPref.UI_LANGUAGE, "es-ES");
        Assert.assertNotEquals(LeagueMessages.get("league.deck.first"), "My first deck");
        FModel.getPreferences().setPref(FPref.UI_LANGUAGE, "xx-XX");
        Assert.assertEquals(LeagueMessages.get("league.deck.first"), "My first deck");
    }
}
