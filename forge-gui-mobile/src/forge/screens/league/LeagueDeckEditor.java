package forge.screens.league;

import forge.deck.CardPool;
import forge.deck.Deck;
import forge.deck.DeckSection;
import forge.deck.FDeckEditor;
import forge.gamemodes.league.League;
import forge.gamemodes.league.LeagueDeckContext;
import forge.item.PaperCard;
import forge.itemmanager.ItemManagerConfig;
import forge.itemmanager.ColumnDef;
import forge.itemmanager.ItemColumn;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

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
            setCatalogConfig(ItemManagerConfig.LEAGUE_EDITOR_POOL);
            setPlayerInventorySupplier(() -> {
                CardPool owned = new CardPool();
                for (var entry : league.cards())
                    if (!league.isOut(entry.getKey())) owned.add(entry.getKey(), entry.getValue());
                return owned;
            });
            setBasicLandSetFunction(d -> new LeagueDeckContext(league).basicLandEditions());
        }
        @Override public DeckSection[] getPrimarySections() {
            return Arrays.stream(super.getPrimarySections()).filter(s -> s != DeckSection.Sideboard
                    || (league.bestOfThree() && !league.isCommander())).toArray(DeckSection[]::new);
        }
        @Override protected DeckEditorPage[] getInitialPages() {
            return Arrays.stream(super.getInitialPages()).filter(p -> !(p instanceof DeckSectionPage section)
                    || section.deckSection != DeckSection.Sideboard || (league.bestOfThree() && !league.isCommander()))
                    .toArray(DeckEditorPage[]::new);
        }
    }

    LeagueDeckEditor(League league, Deck deck) {
        super(new Config(league), new Deck(deck, deck.getName()));
        setSaveHandler(e -> league.setDeck(getDeck().getName()));
    }

    @Override protected Map<ColumnDef, ItemColumn> getColOverrides(ItemManagerConfig config) {
        if (config != ItemManagerConfig.LEAGUE_EDITOR_POOL) return super.getColOverrides(config);
        // FDeckEditor initializes its pages in the superclass constructor; use the already installed config.
        LeagueDeckContext context = new LeagueDeckContext(((Config) getEditorConfig()).league);
        Map<ColumnDef, ItemColumn> columns = new EnumMap<>(ColumnDef.class);
        ItemColumn.addColOverride(config, columns, ColumnDef.NEW,
                e -> context.acquiredAt((PaperCard) e.getKey()), e -> "");
        return columns;
    }

    @Override protected boolean shouldEnforceConformity() { return true; }
    @Override protected PaperCard supplyPrintForImporter(PaperCard missing) {
        if (!missing.getRules().getType().isBasicLand() || missing.getRules().getType().isSnow()) return null;
        return super.supplyPrintForImporter(missing);
    }
    @Override protected void devAddCards(CardPool cards) { /* League cards must come from the campaign. */ }
}
