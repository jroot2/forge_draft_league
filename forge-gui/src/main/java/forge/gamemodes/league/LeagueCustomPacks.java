/*
 * Derived from NeoForge by Adrian Lopez and contributors (GPL-3.0).
 * Source: https://github.com/AdrianLopez98/NeoForge/blob/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo/src/main/java/forge/neo/custom/CustomEverywhere.java
 * Modified for Forge Draft League: preserve default-off one-in-three booster injection using Forge's native custom-card database; ignore names colliding with official cards.
 */
package forge.gamemodes.league;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import forge.item.PaperCard;
import forge.model.FModel;
import forge.localinstance.properties.ForgePreferences.FPref;
import forge.util.MyRandom;

final class LeagueCustomPacks {
    private LeagueCustomPacks() { }
    private static final int ONE_IN = 3;

    private static boolean isOn() {
        return FModel.getPreferences().getPrefBoolean(FPref.LEAGUE_CUSTOM_PACKS);
    }

    private static boolean isMine(final PaperCard card) {
        return card != null && card.getRules() != null && card.getRules().isCustom();
    }

    private static List<PaperCard> forPacks() {
        final Map<String, PaperCard> custom = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        final Set<String> real = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (final PaperCard c : FModel.getMagicDb().getCommonCards().getAllCards()) {
            if (isMine(c)) {
                custom.putIfAbsent(c.getName(), c);
            } else {
                real.add(c.getName());
            }
        }
        custom.keySet().removeAll(real);
        return new ArrayList<>(custom.values());
    }

    public static void intoPack(final List<PaperCard> pack) {
        if (pack == null || pack.size() < 5 || !isOn()) {
            return;
        }
        final List<PaperCard> mine = forPacks();
        if (mine.isEmpty()) {
            return;
        }
        final Random r = MyRandom.getRandom();
        if (r.nextInt(ONE_IN) != 0) {
            return;
        }
        for (int tries = 0; tries < 20; tries++) {
            final int at = r.nextInt(pack.size());
            final PaperCard old = pack.get(at);
            if (!old.getRules().getType().isBasicLand() && !isMine(old)) {
                pack.set(at, mine.get(r.nextInt(mine.size())));
                return;
            }
        }
    }
}
