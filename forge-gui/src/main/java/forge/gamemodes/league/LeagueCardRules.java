/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/deck/DeckEditor.java
 * Modified for Forge Draft League: extract exact free-basic-land distinction (snow basics are owned cards).
 */
package forge.gamemodes.league;

import forge.item.PaperCard;

final class LeagueCardRules {
    private LeagueCardRules() { }

    public static boolean isFreeBasic(final PaperCard card) {
        return card != null && card.getRules() != null
                && card.getRules().getType().isBasicLand() && !card.getRules().getType().isSnow();
    }
}
