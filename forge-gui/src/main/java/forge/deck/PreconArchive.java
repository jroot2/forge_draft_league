package forge.deck;

import com.google.common.base.Suppliers;
import forge.StaticData;
import forge.card.CardEdition;
import forge.game.GameType;
import forge.gamemodes.quest.QuestController;
import forge.item.PaperCard;
import forge.model.FModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Shared catalogue for the Constructed choosers. Never edit a stored Commander deck. */
public final class PreconArchive {
    public enum Category { Standard, Commander, Other }

    public record Entry(DeckProxy proxy, String product, String description) {}

    private final Map<Category, Map<String, List<Entry>>> groups = new EnumMap<>(Category.class);
    private final Map<String, String> blocks = new HashMap<>();

    public PreconArchive() {
        for (Category category : Category.values()) {
            groups.put(category, new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        }
        for (var block : FModel.getBlocks()) {
            if (block.getSets().size() > 1) {
                for (CardEdition set : block.getSets()) {
                    blocks.putIfAbsent(set.getCode(), block.getName());
                }
            }
        }
        var precons = QuestController.getPrecons();
        for (DeckProxy proxy : DeckProxy.getAllPreconstructedDecks(precons)) {
            var precon = precons.get(proxy.getName());
            CardEdition set = StaticData.instance().getEditions().get(precon.getEdition());
            boolean standard = set != null && (set.getType() == CardEdition.Type.CORE
                    || set.getType() == CardEdition.Type.EXPANSION);
            add(standard ? Category.Standard : Category.Other, set, proxy, precon.getDescription());
        }
        for (DeckProxy source : DeckProxy.getAllCommanderPreconDecks()) {
            Deck deck = source.getDeck();
            String code = deck.getReleaseSet();
            CardEdition set = code == null ? null : StaticData.instance().getEditions().get(code);
            add(Category.Commander, set, source, null);
        }
        for (var category : groups.values()) {
            for (var entries : category.values()) {
                entries.sort(Comparator.comparing(Entry::product).thenComparing(e -> e.proxy().getName()));
            }
        }
    }

    private void add(Category category, CardEdition set, DeckProxy proxy, String description) {
        String product = set == null ? "Miscellaneous" : set.getName();
        String group = category == Category.Standard && set != null
                ? blocks.getOrDefault(set.getCode(), product) : product;
        groups.get(category).computeIfAbsent(group, k -> new ArrayList<>())
                .add(new Entry(proxy, product, description));
    }

    public Map<String, List<Entry>> groups(Category category) {
        return groups.get(category);
    }

    public static Deck forConstructed(Deck source) {
        Deck copy = new Deck(source);
        if (copy.has(DeckSection.Commander)) {
            copy.getMain().addAll(copy.get(DeckSection.Commander));
            copy.putSection(DeckSection.Commander, new CardPool());
        }
        return copy;
    }

    public static List<DeckProxy> decks() {
        List<DeckProxy> decks = DeckProxy.getAllPreconstructedDecks(QuestController.getPrecons());
        for (DeckProxy source : DeckProxy.getAllCommanderPreconDecks()) {
            Deck deck = source.getDeck();
            var copy = Suppliers.memoize(() -> forConstructed(deck));
            decks.add(new DeckProxy(deck, "Commander Precon",
                    ignored -> copy.get(), GameType.Constructed, null));
        }
        return decks;
    }

    public static String summary(Entry entry) {
        String text = entry.description();
        if (text != null && !text.isBlank() && text.length() <= 100) {
            return text;
        }
        // Rank recurring rules text, weighting the face commander above support cards.
        Map<String, Integer> scores = new TreeMap<>();
        Deck deck = entry.proxy().getDeck();
        List<PaperCard> cards = deck.getMain().toFlatList();
        List<PaperCard> commanders = deck.getCommanders();
        cards.addAll(commanders);
        for (PaperCard card : cards) {
            if (card.getRules().getType().isLand()) continue;
            String rules = card.getRules().getOracleText().toLowerCase(Locale.ROOT);
            for (String mechanic : MECHANICS) {
                if (rules.contains(mechanic)) {
                    scores.merge(mechanic.trim(), commanders.contains(card) ? 12 : 1, Integer::sum);
                }
            }
        }
        String themes = scores.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(3)
                .map(Map.Entry::getKey).collect(java.util.stream.Collectors.joining(", "));
        return themes.isEmpty() ? "Creature combat" : "Themes: " + themes;
    }

    private static final List<String> MECHANICS = List.of("flying", "trample", "sacrifice",
            "graveyard", "token", "+1/+1 counter", "lifelink", "vigilance", "discard",
            "mill ", "zombie", "vampire", "dragon", "dinosaur", "merfolk", "knight", "sliver", "elf", "artifact", "enchantment", "equipment", "goad", "landfall", "cycling",
            "proliferate", "flashback", "haste", "deathtouch", "first strike", "investigate",
            "draw a card", "from exile", "energy", "vehicle", "crew", "morph", "face down", "suspend", "treasure", "food", "mutate", "populate",
            "surveil", "scry", "instant or sorcery", "double strike", "menace", "cascade");
}
