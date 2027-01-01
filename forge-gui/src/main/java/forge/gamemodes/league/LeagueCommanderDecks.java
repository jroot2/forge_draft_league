/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/quest/NeoCommanderDuels.java
 * Modified for Forge Draft League: extract the original League-used starter and rival deck algorithms, not Quest duel selection.
 */
package forge.gamemodes.league;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import forge.card.CardRarity;
import forge.card.ColorSet;
import forge.deck.CardPool;
import forge.deck.Deck;
import forge.deck.DeckFormat;
import forge.deck.DeckSection;
import forge.deck.DeckgenUtil;
import forge.gamemodes.limited.CardThemedCommanderDeckBuilder;
import forge.gamemodes.quest.QuestEventDifficulty;
import forge.item.PaperCard;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.model.FModel;
import forge.util.MyRandom;

final class LeagueCommanderDecks {
    private LeagueCommanderDecks() { }

    /** Cuantas cartas del pozo del comandante se consideran como mucho. */
    private static final int OWN_POOL = 220;

    /** Y cuantas en total, contando los staples de relleno. */
    private static final int CANDIDATES = 320;

    /** Con menos candidatos que esto del pozo propio, entra tambien su tema. */
    private static final int THIN_POOL = 90;

    /** Cuantas incoloras pueden salir de la tanda de staples (Sol Ring, Signet... y poco mas). */
    private static final int STAPLE_COLOURLESS = 14;

    /** Cuantas del tema de un comandante sin matriz entran primero (ver CommanderTheme). */
    private static final int THEME = 40;

    public static Deck deckFor(final PaperCard cmd, final QuestEventDifficulty tier) {
        try {
            if (tier == QuestEventDifficulty.EXPERT) {
                // Lo que Forge queria dar y no daba: su generador bueno, con
                // el bracket maximo de las preferencias.
                try {
                    final Deck d = DeckgenUtil.generateRandomCommanderDeck(
                            cmd, DeckFormat.Commander, true, true);
                    if (d != null && d.getMain().countAll() >= 90) {
                        // Sin Gleemox: ver LeagueGenerationRules.
                        LeagueGenerationRules.fixCopyLimits(d, DeckFormat.Commander);
                        return d;
                    }
                } catch (final RuntimeException e) {
                    System.out.println("[quest] el generador experto ha fallado con "
                            + cmd.getName() + ": " + e);
                }
                return build(cmd, CardRarity.MythicRare,
                        FModel.getPreferences().getPrefInt(FPref.DECKGEN_MAXIMUM_COMMANDER_BRACKET));
            }
            switch (tier) {
                case HARD:
                    return build(cmd, CardRarity.MythicRare, 3);
                case MEDIUM:
                    return build(cmd, CardRarity.Rare, 2);
                default:
                    return build(cmd, CardRarity.Uncommon, 2);
            }
        } catch (final RuntimeException e) {
            System.out.println("[quest] no se ha podido montar el mazo de "
                    + cmd.getName() + ": " + e);
            return null;
        }
    }

    /** Cuantas infrecuentes puede llevar como mucho el mazo de salida. */
    static final int STARTER_UNCOMMONS = 12;

    /** Y cuantas raras. Ninguna mitica. */
    static final int STARTER_RARES = 3;

    /**
     * El mazo <b>de salida</b> de una Quest que empieza eligiendo comandante en
     * vez de preconstruido (pedido el 25-09-2026).
     *
     * <p>Flojo a proposito, igual que la semilla de Ascenso: la Quest consiste
     * en mejorarlo con lo que salga de los sobres, y un mazo bueno de entrada se
     * carga eso. Pero <b>coherente</b>: sale de la misma matriz que los rivales,
     * o sea de lo que la gente juega con ese comandante. Casi todo comunes, como
     * mucho {@value #STARTER_UNCOMMONS} infrecuentes y {@value #STARTER_RARES}
     * raras, y bracket 2.
     *
     * <p>Con un comandante que la matriz no conoce sale de los staples de su
     * color — flojo igual, pero sin tema. Se deja elegir de todos modos: es lo
     * mismo que hace Ascenso.
     *
     * @return el mazo, con el nombre del comandante, o {@code null} si no ha salido
     */
    public static Deck starter(final PaperCard cmd) {
        if (cmd == null) {
            return null;
        }
        try {
            final Map<CardRarity, Integer> quota = new EnumMap<>(CardRarity.class);
            quota.put(CardRarity.Uncommon, STARTER_UNCOMMONS);
            quota.put(CardRarity.Rare, STARTER_RARES);
            final Deck deck = build(cmd, CardRarity.Rare, 2, quota);
            enforceStarterRarity(deck, cmd);
            deck.setName(cmd.getName());
            return deck;
        } catch (final RuntimeException e) {
            System.out.println("[quest] no se ha podido montar el mazo de salida de "
                    + cmd.getName() + ": " + e);
            return null;
        }
    }

    /**
     * Los cupos, sobre el mazo YA montado.
     *
     * <p>Los de {@link #build} son sobre los candidatos, y casi siempre bastan.
     * Pero si con los candidatos no le llega, el montador de Forge rellena con
     * cartas AL AZAR de toda la base ({@code CardThemedDeckBuilder.addRandomCards}),
     * sin mirar rareza. Lo que se pase se cambia por basicas de su identidad:
     * un mazo algo mas flojo es justo lo que se pide aqui; una mitica colada no.
     */
    static void enforceStarterRarity(final Deck deck, final PaperCard cmd) {
        final Map<CardRarity, Integer> left = new EnumMap<>(CardRarity.class);
        left.put(CardRarity.Uncommon, STARTER_UNCOMMONS);
        left.put(CardRarity.Rare, STARTER_RARES);
        left.put(CardRarity.MythicRare, 0);
        final List<PaperCard> out = new ArrayList<>();
        for (final PaperCard c : deck.getMain().toFlatList()) {
            if (c.getRules().getType().isBasicLand()) {
                continue;
            }
            final CardRarity r = lowestRarity(c);
            final Integer n = left.get(r);
            if (n == null) {
                continue;
            }
            if (n <= 0) {
                out.add(c);
            } else {
                left.put(r, n - 1);
            }
        }
        if (out.isEmpty()) {
            return;
        }
        final List<PaperCard> basics = basicsFor(cmd.getRules().getColorIdentity());
        for (int i = 0; i < out.size(); i++) {
            deck.getMain().remove(out.get(i));
            deck.getMain().add(basics.get(i % basics.size()));
        }
        System.out.println("[quest] mazo de salida de " + cmd.getName() + ": "
                + out.size() + " carta(s) por encima del cupo cambiadas por basicas");
    }

    private static List<PaperCard> basicsFor(final ColorSet identity) {
        final String[][] byColour = {
                {"W", "Plains"}, {"U", "Island"}, {"B", "Swamp"}, {"R", "Mountain"}, {"G", "Forest"}};
        final List<PaperCard> out = new ArrayList<>();
        for (final String[] b : byColour) {
            if (identity.hasAnyColor(forge.card.MagicColor.fromName(b[0].charAt(0)))) {
                final PaperCard pc = FModel.getMagicDb().getCommonCards().getCard(b[1]);
                if (pc != null) {
                    out.add(pc);
                }
            }
        }
        if (out.isEmpty()) {
            out.add(FModel.getMagicDb().getCommonCards().getCard("Wastes"));
        }
        return out;
    }

    /**
     * Monta el mazo con el montador de Forge, pasandole solo cartas de la
     * matriz: primero las de su comandante, despues los staples de su color.
     * Las dos tandas se ordenan al azar <b>con peso</b> (lo que mas se juega sale
     * antes, sin ser siempre lo mismo), que es como lo hace el propio Forge
     * ({@code prepareWeightedRandomizedCardPool}).
     */
    static Deck build(final PaperCard cmd, final CardRarity maxRarity, final int maxBracket) {
        return build(cmd, maxRarity, maxBracket, null);
    }

    /**
     * Y con <b>cupos por rareza</b>: cuantas cartas de cada una pueden entrar
     * como mucho en el pozo del que monta el mazo. Lo que no sale en el mapa no
     * tiene tope. Es un techo sobre los CANDIDATOS: el montador elige de ahi, y
     * solo si no le llega rellena al azar sin mirar rareza — por eso el mazo de
     * salida lo vuelve a comprobar despues ({@link #enforceStarterRarity}).
     */
    static Deck build(final PaperCard cmd, final CardRarity maxRarity, final int maxBracket,
                      final Map<CardRarity, Integer> quota) {
        final DeckFormat format = DeckFormat.Commander;
        final ColorSet identity = cmd.getRules().getColorIdentity();
        final Set<String> seen = new HashSet<>();
        seen.add(cmd.getName());

        final List<PaperCard> candidates = new ArrayList<>();
        // Un comandante que la matriz no conoce (uno recien salido, casi
        // siempre): su tema, leido de su propia carta. Ver LeagueCommanderTheme.
        if (!LeagueSynergy.knows(cmd)) {
            addWeighted(candidates, seen, LeagueCommanderTheme.poolOf(cmd), THEME,
                    format, identity, maxRarity, quota, Integer.MAX_VALUE);
        }
        addWeighted(candidates, seen, LeagueSynergy.poolOf(cmd), OWN_POOL,
                format, identity, maxRarity, quota, Integer.MAX_VALUE);
        // UN POZO PROPIO QUE SE QUEDA CORTO (Discord, 04-11-2026: Giada salia
        // con 20-30 artefactos incoloros - Myr, Ornithopter, piedras, un
        // Desierto - en vez de angeles). Lo que se juega con ella es casi todo
        // raro o mitico, el techo de rareza lo deja en nada, y el hueco lo
        // llenaban los staples, que son incoloros casi todos. Antes que ellos,
        // su tema (el tipo que nombra: Angel), aunque la matriz la conozca.
        if (candidates.size() < THIN_POOL) {
            addWeighted(candidates, seen, LeagueCommanderTheme.poolOf(cmd),
                    candidates.size() + THEME,
                    format, identity, maxRarity, quota, Integer.MAX_VALUE);
        }
        // Y los staples, con tope de incoloros: sin el, de "lo que se juega en
        // cualquier mazo" salen sobre todo artefactos, que caben en todos.
        // Sin ese tope si el comandante ES incoloro (Kozilek): sus staples son
        // todos incoloros, y con 14 se quedaba sin candidatas.
        addWeighted(candidates, seen, LeagueSynergy.popularity(), CANDIDATES,
                format, identity, maxRarity, quota,
                identity.isColorless() ? Integer.MAX_VALUE : STAPLE_COLOURLESS);
        // Y SI AUN ASI NO LLEGAN, de todo lo de sus colores (17-12-2026). Es lo
        // que haria el montador (addRandomCards), pero el suyo baraja con un azar
        // SIN SEMILLA: el mismo codigo de Ascenso daba otro mazo cada vez. Aqui,
        // con MyRandom y mirando la rareza.
        final int missing = LeagueGenerationRules.ENOUGH_SPELLS - LeagueGenerationRules.spells(candidates, identity);
        if (missing > 0) {
            addWeighted(candidates, seen, catalogue(), candidates.size() + missing,
                    format, identity, maxRarity, quota, Integer.MAX_VALUE);
        }

        final List<PaperCard> pool = LeagueGenerationRules.limitToBracket(candidates, cmd, null, maxBracket);
        final CardThemedCommanderDeckBuilder gen =
                new CardThemedCommanderDeckBuilder(cmd, null, pool, true, format);
        gen.setSingleton(true);
        gen.setUseArtifacts(!FModel.getPreferences().getPrefBoolean(FPref.DECKGEN_ARTIFACTS));
        final CardPool cards = gen.getDeck(format.getMainRange().getMaximum(), true);

        final Deck deck = new Deck("Generated Commander deck (" + cmd.getName() + ")");
        deck.setDirectory("generated/commander");
        deck.getMain().addAll(cards);
        deck.getOrCreate(DeckSection.Commander).add(cmd);
        // Sin Gleemox: si los candidatos no llegan, el montador rellena al
        // azar de toda la base (addRandomCards) y no mira su DeckLimit:0.
        // Ver LeagueGenerationRules. Antes que enforceStarterRarity, que es rara.
        LeagueGenerationRules.fixCopyLimits(deck, format);
        return deck;
    }

    /** Todas las cartas que no son tierra, con el mismo peso y por nombre (el orden no puede ser el de carga). */
    private static List<Map.Entry<PaperCard, Integer>> catalogue() {
        final List<Map.Entry<PaperCard, Integer>> out = new ArrayList<>();
        for (final PaperCard c : FModel.getMagicDb().getCommonCards().getUniqueCards()) {
            if (!c.getRules().getType().isLand()) {
                out.add(Map.entry(c, 1));
            }
        }
        out.sort(java.util.Comparator.comparing(e -> e.getKey().getName()));
        return out;
    }

    /**
     * Anyade del pozo lo que pasa los filtros, en orden al azar con peso, hasta
     * {@code upTo}, y como mucho {@code maxColourless} cartas incoloras (sin
     * contar basicas) de esta tanda.
     */
    private static void addWeighted(final List<PaperCard> out, final Set<String> seen,
            final List<Map.Entry<PaperCard, Integer>> source, final int upTo,
            final DeckFormat format, final ColorSet identity, final CardRarity maxRarity,
            final Map<CardRarity, Integer> quota, final int maxColourless) {
        int colourless = 0;
        final List<Map.Entry<PaperCard, Integer>> shuffled = new ArrayList<>(source);
        final Map<Map.Entry<PaperCard, Integer>, Double> key = new IdentityHashMap<>();
        for (final Map.Entry<PaperCard, Integer> e : shuffled) {
            key.put(e, Math.log(MyRandom.getRandom().nextDouble()) / Math.max(1, e.getValue()));
        }
        shuffled.sort((a, b) -> Double.compare(key.get(b), key.get(a)));
        for (final Map.Entry<PaperCard, Integer> e : shuffled) {
            if (out.size() >= upTo) {
                return;
            }
            final PaperCard c = e.getKey();
            if (seen.contains(c.getName())
                    || LeagueGenerationRules.notForDecks(c)
                    || !format.isLegalCard(c)
                    || !c.getRules().getColorIdentity().hasNoColorsExcept(identity)
                    || c.getRules().getAiHints().getRemAIDecks()
                    || lowestRarity(c).ordinal() > maxRarity.ordinal()) {
                continue;
            }
            final boolean noColour = c.getRules().getColorIdentity().isColorless()
                    && !c.getRules().getType().isBasicLand();
            if (noColour && colourless >= maxColourless) {
                continue;
            }
            if (quota != null) {
                final Integer left = quota.get(lowestRarity(c));
                if (left != null) {
                    if (left <= 0) {
                        continue;
                    }
                    quota.put(lowestRarity(c), left - 1);
                }
            }
            seen.add(c.getName());
            out.add(c);
            if (noColour) {
                colourless++;
            }
        }
    }

    /**
     * La rareza mas baja con la que se ha impreso la carta. Las impresiones
     * "especiales" (Secret Lair, promos) no cuentan; si solo tiene de esas,
     * cuenta como rara. Una basica cuenta como comun.
     */
    static CardRarity lowestRarity(final PaperCard card) {
        return RARITY.computeIfAbsent(card.getName(), name -> {
            CardRarity best = null;
            for (final PaperCard p : FModel.getMagicDb().getCommonCards().getAllCards(name)) {
                CardRarity r = p.getRarity();
                if (r == CardRarity.BasicLand) {
                    r = CardRarity.Common;
                }
                if (r == null || r.ordinal() > CardRarity.MythicRare.ordinal()) {
                    continue;
                }
                if (best == null || r.ordinal() < best.ordinal()) {
                    best = r;
                }
            }
            return best == null ? CardRarity.Rare : best;
        });
    }

    private static final Map<String, CardRarity> RARITY = new ConcurrentHashMap<>();
}
