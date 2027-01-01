package forge.screens.league;

import forge.deck.CardPool;
import forge.deck.Deck;
import forge.deck.DeckSection;
import forge.deck.FDeckEditor;
import forge.gamemodes.league.League;
import forge.gamemodes.league.LeagueDeckContext;
import forge.item.PaperCard;
import forge.itemmanager.ItemManagerConfig;
import java.util.Arrays;

/** The ordinary Forge deck editor, using only the campaign's active owned printings and free basic lands. */
final class LeagueDeckEditor extends FDeckEditor {
    private static final class LeagueFiles extends FileDeckController<Deck> {
        LeagueFiles(League league) { super(league.decks(), Deck::new, null); }
    }

    private static final class Config extends GameTypeDeckEditorConfig {
        private final League league;
        Config(League league) {
            super(league.format().getGameType(), new LeagueFiles(league));
            this.league = league;
            setCatalogConfig(ItemManagerConfig.CARD_CATALOG);
            setPlayerInventorySupplier(() -> {
                CardPool owned = new CardPool();
                for (var entry : league.cards())
                    if (!league.isOut(entry.getKey())) owned.add(entry.getKey(), entry.getValue());
                return owned;
            });
            setBasicLandSetFunction(d -> new LeagueDeckContext(league).basicLandEditions());
        }
        @Override protected DeckEditorPage[] getInitialPages() {
            return Arrays.stream(super.getInitialPages()).filter(p -> !(p instanceof DeckSectionPage section)
                    || section.deckSection != DeckSection.Sideboard || new LeagueDeckContext(league).allowsSideboard())
                    .toArray(DeckEditorPage[]::new);
        }
    }

    LeagueDeckEditor(League league, Deck deck) {
        super(new Config(league), new Deck(deck, deck.getName()));
        setSaveHandler(e -> league.setDeck(getDeck().getName()));
    }

    @Override protected boolean shouldEnforceConformity() { return true; }
    @Override protected PaperCard supplyPrintForImporter(PaperCard missing) {
        if (!missing.getRules().getType().isBasicLand() || missing.getRules().getType().isSnow()) return null;
        return super.supplyPrintForImporter(missing);
    }
    @Override protected void devAddCards(CardPool cards) { /* League cards must come from the campaign. */ }
}
