package forge.deck;

import com.google.common.base.Suppliers;
import forge.StaticData;
import forge.card.CardEdition;
import forge.deck.io.DeckSerializer;
import forge.game.GameType;
import forge.localinstance.properties.ForgeConstants;
import forge.util.FileUtil;
import forge.gamemodes.quest.QuestController;
import forge.item.PaperCard;
import forge.model.FModel;

import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Shared catalogue for the Constructed choosers. Never edit a stored Commander deck. */
public final class PreconArchive {
    public enum Category { Standard, Commander, Other }

    public record Entry(DeckProxy proxy, String product, LocalDate date) {}

    private record Release(LocalDate date, String code, String product, String file, Category category) {}

    private static final File DIRECTORY = new File(ForgeConstants.RES_DIR, "precon-archive");
    private static final Map<String, Release> RELEASES = loadReleases();

    private static Map<String, Release> loadReleases() {
        Map<String, Release> index = new LinkedHashMap<>();
        readManifest(index, "standard.tsv", Category.Standard);
        readManifest(index, "other.tsv", Category.Other);
        return index;
    }

    private static void readManifest(Map<String, Release> index, String filename, Category category) {
        File manifest = new File(DIRECTORY, filename);
        if (!manifest.isFile()) return;
        for (String line : FileUtil.readFile(manifest)) {
            String[] fields = line.split("\t");
            if (fields.length >= 5) {
                index.put(fields[3], new Release(LocalDate.parse(fields[0]), fields[1], fields[2], fields[4], category));
            }
        }
    }

    private static List<DeckProxy> paperDecks() {
        Map<String, DeckProxy> decks = new LinkedHashMap<>();
        for (var proxy : DeckProxy.getAllPreconstructedDecks(QuestController.getPrecons())) {
            decks.put(proxy.getName(), proxy);
        }
        RELEASES.forEach((name, release) -> {
            if ("-".equals(release.file())) return;
            File file = new File(DIRECTORY, release.file());
            if (!file.isFile()) return;
            Deck deck = DeckSerializer.fromFile(file);
            deck.setReleaseDate(release.date());
            decks.put(name, new DeckProxy(deck, "Precon", GameType.Constructed, null));
        });
        return new ArrayList<>(decks.values());
    }

    private final Map<Category, Map<String, List<Entry>>> groups = new EnumMap<>(Category.class);
    private final Map<String, String> blocks = new HashMap<>();

    public PreconArchive() {
        for (Category category : Category.values()) groups.put(category, new HashMap<>());
        for (var block : FModel.getBlocks()) {
            if (block.getSets().size() > 1) {
                for (CardEdition set : block.getSets()) {
                    blocks.putIfAbsent(set.getCode(), block.getName());
                }
            }
        }
        for (DeckProxy proxy : paperDecks()) {
            Release release = RELEASES.get(proxy.getName());
            if (release != null) {
                add(release, proxy);
            } else {
                addEdition(proxy, QuestController.getPrecons().get(proxy.getName()).getEdition(), false);
            }
        }
        for (DeckProxy proxy : DeckProxy.getAllCommanderPreconDecks()) {
            addEdition(proxy, proxy.getDeck().getReleaseSet(), true);
        }
        groups.replaceAll((category, map) -> chronological(map));
    }

    private void addEdition(DeckProxy proxy, String code, boolean commander) {
        CardEdition set = code == null ? null : StaticData.instance().getEditions().get(code);
        boolean standard = set != null && (set.getType() == CardEdition.Type.CORE
                || set.getType() == CardEdition.Type.EXPANSION);
        LocalDate date = set == null ? LocalDate.MAX : set.getDate().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        Category category = commander ? Category.Commander : standard ? Category.Standard : Category.Other;
        add(new Release(date, code, set == null ? "Miscellaneous" : set.getName(), "-", category), proxy);
    }

    private void add(Release release, DeckProxy proxy) {
        Category category = release.category();
        String group = category == Category.Standard
                ? blocks.getOrDefault(release.code(), release.product()) : release.product();
        String product = dated(release.product(), release.date(), release.date());
        groups.get(category).computeIfAbsent(group, k -> new ArrayList<>())
                .add(new Entry(proxy, product, release.date()));
    }

    private static String dated(String title, LocalDate first, LocalDate last) {
        if (LocalDate.MAX.equals(first)) return title + " (undated)";
        int year = first.getYear();
        return title + " (" + year + (last.getYear() == year ? "" : "–" + last.getYear()) + ")";
    }

    private static Map<String, List<Entry>> chronological(Map<String, List<Entry>> source) {
        for (var entries : source.values()) {
            entries.sort(Comparator.comparing(Entry::date).thenComparing(Entry::product)
                    .thenComparing(e -> e.proxy().getName()));
        }
        Map<String, List<Entry>> sorted = new LinkedHashMap<>();
        source.keySet().stream().sorted(Comparator.comparing((String key) -> source.get(key).get(0).date())
                .thenComparing(String.CASE_INSENSITIVE_ORDER)).forEach(key -> {
            var entries = source.get(key);
            sorted.put(dated(key, entries.get(0).date(), entries.get(entries.size() - 1).date()), entries);
        });
        return sorted;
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
        List<DeckProxy> decks = paperDecks();
        for (DeckProxy source : DeckProxy.getAllCommanderPreconDecks()) {
            Deck deck = source.getDeck();
            var copy = Suppliers.memoize(() -> forConstructed(deck));
            decks.add(new DeckProxy(deck, "Commander Precon",
                    ignored -> copy.get(), GameType.Constructed, null));
        }
        return decks;
    }

    public static String summary(Entry entry) {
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
        return themes.isEmpty() ? "Creature combat" : themes;
    }

    private static final List<String> MECHANICS = List.of("flying", "trample", "sacrifice",
            "graveyard", "token", "+1/+1 counter", "lifelink", "vigilance", "discard",
            "mill ", "zombie", "vampire", "dragon", "dinosaur", "merfolk", "knight", "sliver", "elf", "artifact", "enchantment", "equipment", "goad", "landfall", "cycling",
            "proliferate", "flashback", "haste", "deathtouch", "first strike", "investigate",
            "draw a card", "from exile", "energy", "vehicle", "crew", "morph", "face down", "suspend", "treasure", "food", "mutate", "populate",
            "surveil", "scry", "instant or sorcery", "double strike", "menace", "cascade");
}
