/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/quest/PackContents.java
 * Retain the reference weighted pack-sheet preview for ordinary League packs only.
 */
package forge.gamemodes.league;

import java.util.*;
import org.apache.commons.lang3.tuple.Pair;
import forge.StaticData;
import forge.card.CardEdition;
import forge.card.PrintSheet;
import forge.item.BoosterSlot;
import forge.item.PaperCard;
import forge.item.SealedTemplate;
import forge.item.SealedTemplateWithSlots;
import forge.item.generation.BoosterGenerator;
import forge.util.TextUtil;

/** Read-only pack preview; never opens or spends a pack. Odds are approximate as in NeoForge. */
public final class LeaguePackContents {
    private LeaguePackContents() {}

    public static final class Pull {
        private final PaperCard card;
        private final double perPack;

        Pull(final PaperCard card, final double perPack) {
            this.card = card;
            this.perPack = perPack;
        }

        /** La impresion que sale (la de la hoja, sin foil). */
        public PaperCard getCard() {
            return card;
        }

        /** Cuantas salen de media por sobre (casi siempre, la probabilidad de que salga). */
        public double getPerPack() {
            return perPack;
        }

        /** "Una de cada N sobres": 1 si sale en todos (o casi). */
        public int getOneIn() {
            return perPack >= 0.95 ? 1 : (int) Math.max(1, Math.round(1.0 / Math.max(perPack, 1e-9)));
        }
    }

    private static final Map<String, List<Pull>> CACHE = new HashMap<>();
    private static final Map<String, PrintSheet> SHEETS = new HashMap<>();
    private static Map<String, List<PaperCard>> bySet;

    public static synchronized List<Pull> of(final CardEdition edition) {
        if (edition == null) return List.of();
        final List<Pull> cached = CACHE.get(edition.getCode());
        if (cached != null) return cached;
        final List<SealedTemplate> kinds = new ArrayList<>();
        for (String kind : edition.getAvailableBoosterTypes()) {
            SealedTemplate template = edition.getBoosterTemplate(kind);
            if (template != null) kinds.add(template);
        }
        List<Pull> result = average(edition, kinds);
        CACHE.put(edition.getCode(), result);
        return result;
    }

    private static List<Pull> average(final CardEdition edition, final List<SealedTemplate> kinds) {
        final Map<PaperCard, Double> sum = new LinkedHashMap<>();
        for (final SealedTemplate t : kinds) {
            final Map<PaperCard, Double> one = new LinkedHashMap<>();
            try {
                walk(edition, t, one);
            } catch (final RuntimeException e) {
                System.err.println("[sobre] no se ha podido leer un sobre de " + edition.getCode() + ": " + e);
            }
            for (final Map.Entry<PaperCard, Double> e : one.entrySet()) {
                sum.merge(e.getKey(), e.getValue() / kinds.size(), Double::sum);
            }
        }
        final List<Pull> out = new ArrayList<>();
        for (final Map.Entry<PaperCard, Double> e : sum.entrySet()) {
            out.add(new Pull(e.getKey(), e.getValue()));
        }
        out.sort(Comparator.comparingDouble((Pull p) -> -p.getPerPack())
                .thenComparing(p -> p.getCard().getName()));
        return Collections.unmodifiableList(out);
    }

    /**
     * Recorre una plantilla como {@code BoosterGenerator.getBoosterPack} y
     * apunta en {@code out} cuantas salen de media de cada carta.
     */
    private static void walk(final CardEdition edition, final SealedTemplate t, final Map<PaperCard, Double> out) {
        final String setCode = t.getEdition();
        if (t instanceof SealedTemplateWithSlots slots) {
            // Cada hueco: su base y sus reemplazos, cada uno con su probabilidad.
            for (final Pair<String, Integer> slot : slots.getSlots()) {
                final String name = stripFoil(slot.getLeft().trim());
                final BoosterSlot bs = slots.getNamedSlots().get(name);
                if (bs == null) {
                    continue;
                }
                for (final Map.Entry<String, Double> e : sheetsOf(bs).entrySet()) {
                    final PrintSheet ps = namedSheet(stripFoil(e.getKey()), setCode);
                    add(out, ps, slot.getRight() * e.getValue());
                }
            }
            return;
        }
        // La plantilla de siempre ("10 Common, 3 Uncommon, 1 RareMythic").
        for (final Pair<String, Integer> slot : t.getSlots()) {
            final String slotType = stripFoil(slot.getLeft());
            final String[] parts = TextUtil.splitWithParenthesis(slotType, ' ');
            final String code = parts.length == 1 && setCode != null ? setCode : null;
            final String key = code != null && StaticData.instance().getEditions().contains(code)
                    ? slotType.trim() + " " + code : slotType.trim();
            final PrintSheet ps = sheet(key);
            if (ps == null) {
                continue;
            }
            if (key.startsWith("wholeSheet")) {
                // La hoja entera, en cada sobre.
                for (final PaperCard c : ps.toFlatList()) {
                    out.merge(unfoil(c), 1.0, Double::sum);
                }
                continue;
            }
            if (slot.getRight() > 0) {
                add(out, ps, slot.getRight());
            } else if (edition != null && edition.getFoilType() != CardEdition.FoilType.NOT_SUPPORTED) {
                // Un hueco de 0 cartas ("0 Special" en Vintage Masters) da carta
                // por el FOIL: el generador lo elige de vez en cuando como hueco
                // del foil (las Power 9 de VMA, los Time Spiral especiales, las
                // de dos caras). Pocas veces: aproximado, pero que esten.
                add(out, ps, edition.getFoilChanceInBooster() * 0.02);
            }
        }
        if (edition == null || setCode == null || !setCode.equals(edition.getCode())) {
            return;
        }
        // Lo que la expansion anyade por su cuenta. Las probabilidades son
        // aproximadas (el generador decide en mitad del sobre); lo que importa
        // es que esas cartas ESTEN.
        final double foil = edition.getFoilType() == CardEdition.FoilType.NOT_SUPPORTED
                ? 0 : edition.getFoilChanceInBooster();
        addExtra(out, edition.getAdditionalSheetForFoils(), setCode, foil);
        addExtra(out, edition.getSlotReplaceCommonWith(), setCode, edition.getChanceReplaceCommonWith());
        addExtra(out, edition.getBoosterReplaceSlotFromPrintSheet(), null, 1.0);
        addReplace(out, edition.getSheetReplaceCardFromSheet());
        addReplace(out, edition.getSheetReplaceCardFromSheet2());
    }

    /** Una hoja extra de la expansion, con esa probabilidad de que salga una carta suya. */
    private static void addExtra(final Map<PaperCard, Double> out, final String sheetKey,
                                 final String setCode, final double chance) {
        if (sheetKey == null || sheetKey.trim().isEmpty() || chance <= 0) {
            return;
        }
        PrintSheet ps = null;
        if (setCode != null) {
            ps = sheet(sheetKey.trim() + " " + setCode);
        }
        if (ps == null) {
            ps = staticSheet(sheetKey.trim());
        }
        if (ps == null) {
            ps = sheet(sheetKey.trim());
        }
        add(out, ps, Math.min(1.0, chance));
    }

    /** {@code "A_B"}: una carta de la hoja A se cambia por una de la B. */
    private static void addReplace(final Map<PaperCard, Double> out, final String spec) {
        if (spec == null || spec.trim().isEmpty() || !spec.contains("_")) {
            return;
        }
        final String[] split = spec.split("_");
        if (split.length < 2) {
            return;
        }
        PrintSheet ps = staticSheet(split[1]);
        if (ps == null) {
            ps = sheet(split[1]);
        }
        add(out, ps, 1.0);
    }

    /** Las cartas de una hoja, repartiendo {@code draws} tiradas segun su peso. */
    private static void add(final Map<PaperCard, Double> out, final PrintSheet ps, final double draws) {
        if (ps == null || draws <= 0) {
            return;
        }
        final List<PaperCard> flat = ps.toFlatList();
        if (flat.isEmpty()) {
            return;
        }
        final double each = draws / flat.size();
        for (final PaperCard c : flat) {
            out.merge(unfoil(c), each, Double::sum);
        }
    }

    private static PrintSheet namedSheet(final String key, final String setCode) {
        PrintSheet ps = setCode == null ? null : sheet(key + " " + setCode);
        if (ps == null) {
            ps = sheet(key);
        }
        return ps;
    }

    /**
     * Una hoja por su clave: {@code BoosterGenerator.makeSheet}, el mismo que
     * usa el generador, pero dandole solo las cartas de las expansiones de la
     * clave (el resultado es el mismo: la clave filtra por expansion) para no
     * recorrer las 95.000 impresiones en cada una. {@code null} si no existe.
     */
    private static PrintSheet sheet(final String key) {
        synchronized (LeaguePackContents.class) {
            if (SHEETS.containsKey(key)) {
                return SHEETS.get(key);
            }
        }
        PrintSheet ps;
        try {
            ps = BoosterGenerator.makeSheet(key, sourceFor(key));
        } catch (final RuntimeException e) {
            ps = null;
        }
        synchronized (LeaguePackContents.class) {
            SHEETS.put(key, ps);
        }
        return ps;
    }

    /** Una hoja fija de las del motor ({@code res/blockdata/printsheets.txt} o una seccion de edicion). */
    private static PrintSheet staticSheet(final String name) {
        try {
            return BoosterGenerator.tryGetStaticSheet(name);
        } catch (final RuntimeException e) {
            return StaticData.instance().getPrintSheets().get(name);
        }
    }

    /** Las cartas que necesita {@code makeSheet} para esa clave. */
    private static Iterable<PaperCard> sourceFor(final String key) {
        final String[] parts = TextUtil.splitWithParenthesis(key, ' ', 2);
        if (parts.length < 2) {
            return StaticData.instance().getCommonCards().getAllCards();
        }
        final Map<String, List<PaperCard>> index = bySet();
        final List<PaperCard> src = new ArrayList<>();
        for (final String code : parts[1].split(" ")) {
            final List<PaperCard> cards = index.get(code.toUpperCase(Locale.ROOT));
            if (cards != null) {
                src.addAll(cards);
            }
        }
        return src;
    }

    private static synchronized Map<String, List<PaperCard>> bySet() {
        if (bySet == null) {
            final Map<String, List<PaperCard>> m = new HashMap<>();
            for (final PaperCard c : StaticData.instance().getCommonCards().getAllCards()) {
                m.computeIfAbsent(c.getEdition().toUpperCase(Locale.ROOT), k -> new ArrayList<>()).add(c);
            }
            bySet = m;
        }
        return bySet;
    }

    static Map<String, Double> sheetsOf(BoosterSlot slot) {
        final Map<String, Double> out = new LinkedHashMap<>();
        float last = 0f;
        for (Map.Entry<Float, String> e : slot.getReplacementThresholds().entrySet()) {
            out.merge(e.getValue(), (double) (e.getKey() - last), Double::sum);
            last = e.getKey();
        }
        String base = slot.getBaseRarity();
        if (base != null && last < 1f) out.merge(base, (double) (1f - last), Double::sum);
        return out;
    }

    private static String stripFoil(final String s) {
        return s.endsWith("+") ? s.substring(0, s.length() - 1) : s;
    }

    private static PaperCard unfoil(final PaperCard c) {
        return c.isFoil() ? c.getUnFoiled() : c;
    }
}
