/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/ascent/AscentTheme.java
 * Modified for Forge Draft League: extract only tribal theme discovery from Ascent, not the campaign or deck modification rules.
 */
package forge.gamemodes.league;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;
import forge.card.CardType;
import forge.item.PaperCard;

final class LeagueTribes {
    private static final Set<String> GENERIC = Set.of(
            "Human", "Warrior", "Wizard", "Soldier", "Cleric", "Rogue", "Shaman", "Knight",
            "Advisor", "Noble", "Artificer", "Druid", "Monk", "Scout", "Peasant", "Citizen",
            "Berserker", "Assassin", "Archer", "Mercenary", "Warlock", "Bard", "Ranger",
            "Detective", "Performer", "Coward", "Spellshaper", "Mystic", "Nomad", "Rebel",
            "Survivor", "Employee", "Pilot", "Avatar", "Child", "Hero", "Villain", "Time Lord");

    private LeagueTribes() { }

    public static Set<String> themeOf(final PaperCard commander, final PaperCard partner) {
        return themeOf(commander, partner, true);
    }

    public static Set<String> themeOf(final PaperCard commander, final PaperCard partner, final boolean own) {
        final Set<String> out = new LinkedHashSet<>();
        for (final PaperCard c : new PaperCard[] {commander, partner}) {
            if (c == null) {
                continue;
            }
            // Los que nombra: "Ally", "Vampires", "Elves"...
            final String text = c.getRules().getOracleText();
            if (text != null && !text.isEmpty()) {
                for (final String t : CardType.getAllCreatureTypes()) {
                    if (mentions(text, t)) {
                        out.add(t);
                    }
                }
            }
            // Los suyos, si son tribu. Un cambiaformas los tiene todos: esos no.
            final CardType type = c.getRules().getType();
            if (own && !type.hasAllCreatureTypes()) {
                for (final String t : type.getCreatureTypes()) {
                    if (!GENERIC.contains(t)) {
                        out.add(t);
                    }
                }
            }
        }
        return out;
    }

    static boolean mentions(final String text, final String type) {
        final String plural = CardType.getPluralType(type);
        final String regex = "\\b(" + Pattern.quote(type) + "|" + Pattern.quote(type) + "s"
                + (plural.equals(type) ? "" : "|" + Pattern.quote(plural)) + ")\\b";
        return Pattern.compile(regex).matcher(text).find();
    }
}
