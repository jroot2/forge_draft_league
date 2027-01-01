/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/ascent/AscentSeedDeck.java
 * Modified for Forge Draft League: extract commander list, pool printing and legality only.
 */
package forge.gamemodes.league;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import forge.item.PaperCard;
import forge.model.FModel;

final class LeagueCommanderPool {
    private LeagueCommanderPool() { }

    public static List<PaperCard> commanderPool(final LeaguePool pool) {
        final List<PaperCard> all = allCommanders();
        if (pool == null || pool.isAll()) {
            return all;
        }
        final List<PaperCard> out = new ArrayList<>();
        for (final PaperCard c : all) {
            if (pool.allows(c)) {
                out.add(pool.printing(c));
            }
        }
        return out;
    }

    public static boolean seriousAndLegal(final PaperCard pc) {
        final forge.game.GameFormat cmd = FModel.getFormats().get("Commander");
        if (cmd != null && cmd.getFilterRules() != null && !cmd.getFilterRules().test(pc)) {
            return false;
        }
        for (final PaperCard p : FModel.getMagicDb().getCommonCards().getAllCards(pc.getName())) {
            final forge.card.CardEdition ed = FModel.getMagicDb().getEditions().get(p.getEdition());
            if (ed == null || ed.getType() != forge.card.CardEdition.Type.FUNNY) {
                return true;
            }
        }
        return false;
    }

    private static List<PaperCard> allCommanders() {
        // ⚠️ UNA CARTA POR NOMBRE. FModel.getCommanderPool() se construye con
        // getAllCards(), o sea TODAS LAS IMPRESIONES: el mismo legendario
        // aparecia cuatro u ocho veces seguidas en la rejilla. Reportado
        // jugando el 22-09-2026 ("the duplicates fill too much room and made it
        // hard to choose"), con 11.054 entradas para ~10.800 comandantes.
        //
        // Y explica el segundo sintoma del mismo reporte — "muestra todo el
        // rato el mismo arte" —, que no era un fallo aparte: cuando la
        // impresion exacta no esta en la cache, CardImages cae en OfflineArt,
        // que resuelve el fichero POR NOMBRE. Asi que las ocho impresiones
        // acababan pintando la misma ilustracion. A quien las tiene bajadas no
        // le pasa, que es justo por lo que no se veia desde aqui.
        //
        // Se queda la impresion canonica, la misma que ensenya el resto de la
        // aplicacion (getUniqueByName); si el motor no la da, la primera que
        // llegue, que es mejor que dejar fuera al comandante.
        final forge.card.CardDb db = FModel.getMagicDb().getCommonCards();
        final Map<String, PaperCard> byName = new java.util.LinkedHashMap<>();
        for (final Map.Entry<PaperCard, Integer> e : FModel.getCommanderPool()) {
            final PaperCard c = e.getKey();
            if (c.isRebalanced() || c.getName().startsWith("A-")) {
                continue;
            }
            byName.computeIfAbsent(c.getName(), n -> {
                final PaperCard best = db.getUniqueByName(n);
                return best != null && n.equals(best.getName()) ? best : c;
            });
        }
        final List<PaperCard> pool = new ArrayList<>(byName.values());
        pool.sort(Comparator.comparing(PaperCard::getName));
        return pool;
    }
}
