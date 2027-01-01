/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/draft/NeoSealed.java
 * Modified for Forge Draft League: extract edition selection and fresh booster opening; use the native custom card adapter if enabled.
 */
package forge.gamemodes.league;

import java.util.ArrayList;
import java.util.List;
import forge.card.CardEdition;
import forge.item.BoosterPack;
import forge.item.PaperCard;
import forge.model.FModel;

final class LeagueBoosters {
    private LeagueBoosters() { }

    public static List<CardEdition> editions() {
        final List<CardEdition> out = new ArrayList<>();
        for (final CardEdition e : FModel.getMagicDb().getEditions()) {
            if (e != null && e.hasBoosterTemplate()) {
                out.add(e);
            }
        }
        out.sort(java.util.Comparator.comparing(CardEdition::getDate).reversed());
        return out;
    }

    public static List<PaperCard> openBoosters(final CardEdition edition, final int howMany) {
        final List<PaperCard> out = new ArrayList<>();
        if (edition == null) {
            return out;
        }
        for (int i = 0; i < Math.max(1, howMany); i++) {
            try {
                final BoosterPack pack = BoosterPack.fromSet(edition);
                if (pack != null) {
                    final List<PaperCard> cards = new ArrayList<>(pack.getCards());
                    // Las cartas creadas, si el jugador ha pedido que salgan (apagado de fabrica).
                    LeagueCustomPacks.intoPack(cards);
                    out.addAll(cards);
                }
            } catch (final RuntimeException e) {
                System.err.println("[sellado] no se ha podido abrir un sobre de "
                        + edition.getCode() + ": " + e);
            }
        }
        return out;
    }
}
