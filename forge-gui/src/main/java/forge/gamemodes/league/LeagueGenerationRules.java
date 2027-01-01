/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/deck/GeneratedDecks.java
 * Modified for Forge Draft League: extract only deck-generation rules required by the original League Commander builder.
 */
package forge.gamemodes.league;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import forge.card.ColorSet;
import forge.deck.CardPool;
import forge.deck.CommanderBracketCalculator;
import forge.deck.Deck;
import forge.deck.DeckFormat;
import forge.item.PaperCard;
import forge.model.FModel;

final class LeagueGenerationRules {
    private LeagueGenerationRules() { }
    private static final String FALLBACK_BASIC = "Wastes";
    static final int ENOUGH_SPELLS = 85;

    public static int spells(final List<PaperCard> cards, final ColorSet identity) {
        int n = 0;
        for (final PaperCard c : cards) {
            if (!c.getRules().getType().isLand()
                    && c.getRules().getColorIdentity().hasNoColorsExcept(identity)) {
                n++;
            }
        }
        return n;
    }

    public static List<PaperCard> limitToBracket(final List<PaperCard> cards, final PaperCard commander,
                                                 final PaperCard partner, final int maxBracket) {
        if (maxBracket < 1 || maxBracket >= 4) {
            return cards;
        }
        final List<PaperCard> out = new ArrayList<>();
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.addAll(CommanderBracketCalculator.getCardNames(commander));
        names.addAll(CommanderBracketCalculator.getCardNames(partner));
        if (CommanderBracketCalculator.calculate(names).bracket() > maxBracket) {
            names.clear();
        }
        for (final PaperCard c : cards) {
            final Set<String> next = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            next.addAll(names);
            next.addAll(CommanderBracketCalculator.getCardNames(c));
            if (CommanderBracketCalculator.calculate(next).bracket() <= maxBracket) {
                out.add(c);
                names = next;
            }
        }
        return out;
    }

    public static int fixCopyLimits(final Deck deck, final DeckFormat format) {
        return fixCopyLimits(deck, format, new CardPool());
    }

    public static int fixCopyLimits(final Deck deck, final DeckFormat format, final CardPool outsideMain) {
        final CardPool main = deck.getMain();
        final Map<String, Integer> outside = countByNormalizedName(outsideMain);
        final Set<String> seen = new HashSet<>();
        final List<String> removed = new ArrayList<>();
        final boolean colourless = colourlessCommander(deck, outsideMain);
        int total = 0;
        for (final Map.Entry<PaperCard, Integer> e : entries(main)) {
            final String name = e.getKey().getName();
            if (!seen.add(name)) {
                continue;
            }
            final int inMain = main.countByName(name);
            final int alsoOutside = DeckFormat.canHaveSpecificNumberInDeck(e.getKey()) == null
                    ? outside.getOrDefault(normalized(name), 0) : 0;
            final int max = notForDecks(e.getKey()) || colourless && deadWithoutColours(e.getKey())
                    ? 0 : format.getMaxCardCopies(e.getKey());
            final int excess = Math.min(inMain, inMain + alsoOutside - max);
            if (excess <= 0) {
                continue;
            }
            removeByName(main, name, excess);
            total += excess;
            removed.add(excess > 1 ? name + " x" + excess : name);
        }
        refill(deck, format, total, removed);
        return total;
    }

    public static boolean deadWithoutColours(final PaperCard card) {
        if (card == null || card.getRules() == null) {
            return false;
        }
        boolean identityMana = false;
        for (final String a : card.getRules().getMainPart().getAbilities()) {
            if (!a.contains("AB$ Mana")) {
                continue;
            }
            if (!a.contains("Produced$ Combo ColorIdentity")) {
                return false;
            }
            identityMana = true;
        }
        return identityMana;
    }

    private static boolean colourlessCommander(final Deck deck, final CardPool outsideMain) {
        java.util.List<PaperCard> cmds = deck.getCommanders();
        if (cmds.isEmpty() && outsideMain != null) {
            cmds = new ArrayList<>();
            for (final Map.Entry<PaperCard, Integer> e : outsideMain) {
                if (e.getKey().getRules() != null && e.getKey().getRules().canBeCommander()) {
                    cmds.add(e.getKey());
                }
            }
        }
        if (cmds.isEmpty()) {
            return false;
        }
        for (final PaperCard c : cmds) {
            if (c.getRules() == null || !c.getRules().getColorIdentity().isColorless()) {
                return false;
            }
        }
        return true;
    }

    public static boolean notForDecks(final PaperCard card) {
        return card != null && card.getRules() != null
                && (card.getRules().isCustom() || uncastable(card.getRules()));
    }

    static boolean uncastable(final forge.card.CardRules rules) {
        final forge.card.mana.ManaCost cost = rules.getManaCost();
        if (cost == null || !cost.isNoCost() || rules.getType().isLand()) {
            return false;
        }
        for (final String k : rules.getMainPart().getKeywords()) {
            if (k.startsWith("Suspend") || k.startsWith("Splice")) {
                return false;
            }
        }
        return true;
    }

    private static void refill(final Deck deck, final DeckFormat format, final int total,
                               final List<String> removed) {
        if (total == 0) {
            return;
        }
        final CardPool main = deck.getMain();
        final PaperCard basic = mostCommonBasic(main, format);
        if (basic != null) {
            main.add(basic, total);
        }
        System.out.println("[neo] mazo generado (" + deck.getName() + "): fuera " + removed
                + (basic != null ? ", en su lugar " + total + " " + basic.getName()
                        : ", y sin basica con que rellenar"));
    }

    private static Map<String, Integer> countByNormalizedName(final CardPool pool) {
        final Map<String, Integer> out = new HashMap<>();
        for (final Map.Entry<PaperCard, Integer> e : pool) {
            out.merge(normalized(e.getKey().getName()), e.getValue(), Integer::sum);
        }
        return out;
    }

    private static String normalized(final String name) {
        return FModel.getMagicDb().getCommonCards().getNormalizedName(name);
    }

    private static List<Map.Entry<PaperCard, Integer>> entries(final CardPool pool) {
        final List<Map.Entry<PaperCard, Integer>> out = new ArrayList<>();
        for (final Map.Entry<PaperCard, Integer> e : pool) {
            out.add(Map.entry(e.getKey(), e.getValue()));
        }
        return out;
    }

    private static void removeByName(final CardPool pool, final String name, final int amount) {
        int left = amount;
        for (final Map.Entry<PaperCard, Integer> e : entries(pool)) {
            if (left == 0) {
                break;
            }
            if (e.getKey().getName().equals(name)) {
                final int n = Math.min(left, e.getValue());
                pool.remove(e.getKey(), n);
                left -= n;
            }
        }
    }

    private static PaperCard mostCommonBasic(final CardPool pool, final DeckFormat format) {
        // Por NOMBRE, y a igualdad el primero por orden alfabetico: el mazo
        // reparte las basicas entre varios artes y se recorre en un orden que
        // depende de la impresion, asi que contando impresiones el mismo codigo
        // de Ascenso rellenaba con otra basica segun el arte preferido
        // (17-12-2026, ver ascent.StablePrint).
        final Map<String, Integer> copies = new java.util.TreeMap<>();
        final Map<String, PaperCard> prints = new HashMap<>();
        for (final Map.Entry<PaperCard, Integer> e : pool) {
            if (e.getKey().getRules().getType().isBasicLand()) {
                copies.merge(e.getKey().getName(), e.getValue(), Integer::sum);
                prints.put(e.getKey().getName(), e.getKey());
            }
        }
        PaperCard best = null;
        int most = 0;
        for (final Map.Entry<String, Integer> e : copies.entrySet()) {
            if (e.getValue() > most) {
                best = prints.get(e.getKey());
                most = e.getValue();
            }
        }
        if (best != null) {
            return best;
        }
        final PaperCard wastes = FModel.getMagicDb().getCommonCards().getCard(FALLBACK_BASIC);
        return wastes != null && format.isLegalCard(wastes) ? wastes : null;
    }
}
