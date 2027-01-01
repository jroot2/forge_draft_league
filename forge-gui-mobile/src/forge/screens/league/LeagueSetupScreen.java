/*
 * Native adaptation of NeoForge's LeagueSetupScreen and SetPoolPicker (GPL-3.0).
 * https://github.com/AdrianLopez98/NeoForge/tree/733046513701537275dcf2f133f7a627fb66bcec/forge-gui-neo
 */
package forge.screens.league;

import forge.Forge;
import forge.card.CardEdition;
import forge.gamemodes.league.League;
import forge.gamemodes.league.LeaguePool;
import forge.item.PaperCard;
import forge.util.CardTranslation;
import forge.util.MyRandom;
import forge.toolbox.FButton;
import forge.toolbox.FCheckBox;
import forge.toolbox.FOptionPane;
import java.util.*;
import java.util.stream.Collectors;

final class LeagueSetupScreen extends LeaguePage {
    private boolean commander, three, alchemy;
    private LeaguePool.Kind kind = LeaguePool.Kind.ALL;
    private String from, to;
    private Set<String> sets = new LinkedHashSet<>();
    private int randomCount = 5;
    private PaperCard chosen;
    private Check validation;

    private record Check(String problem, int count, int commanderCount, List<PaperCard> commanders) {}

    LeagueSetupScreen() { super(t("league.setup.title")); }

    private LeaguePool pool() {
        return switch (kind) {
            case ALL -> LeaguePool.ALL;
            case RANGE -> LeaguePool.range(from, to, false, alchemy);
            case SET -> LeaguePool.sets(sets);
        };
    }

    @Override public void onActivate() {
        super.onActivate();
        if (validation == null) validatePool();
    }

    private void changed() {
        validation = null;
        refresh();
        validatePool();
    }

    private void validatePool() {
        LeaguePool pool = pool();
        boolean cmd = commander;
        work(t("league.setup.title"), () -> {
            String problem = League.problem(pool, cmd);
            return new Check(problem, pool.spellCount(), cmd ? pool.commanderCount() : 0,
                    cmd && problem == null ? League.commanders(pool) : List.of());
        }, check -> {
            validation = check;
            if (chosen != null) chosen = check.commanders().stream()
                    .filter(c -> c.getName().equals(chosen.getName())).findFirst().orElse(null);
            refresh();
        });
    }

    @Override protected void build() {
        text(t("league.setup.subtitle"));
        heading(t("league.setup.format"));
        button(t(commander ? "league.kind.commander" : "league.kind.standard"), () ->
                pick(t("league.setup.format"), List.of(false, true),
                        c -> t(c ? "league.kind.commander" : "league.kind.standard"), c -> { commander = c; changed(); }));
        heading(t("league.setup.games"));
        button(t(three ? "series.games.3" : "series.games.1"), () -> pick(t("league.setup.games"),
                List.of(false, true), c -> t(c ? "series.games.3" : "series.games.1"), c -> { three = c; refresh(); }));
        heading(t("league.setup.sets"));
        text(t("league.setup.sets.note"));
        button(kindName(kind), () -> pick(t("league.setup.sets"), List.of(LeaguePool.Kind.values()),
                LeagueSetupScreen::kindName, k -> {
                    kind = k;
                    if (k == LeaguePool.Kind.RANGE && from == null) {
                        List<CardEdition> available = LeaguePool.editions();
                        if (!available.isEmpty()) { from = available.get(0).getCode(); to = available.get(available.size() - 1).getCode(); }
                    }
                    changed();
                }));
        if (kind == LeaguePool.Kind.RANGE) {
            button(t("ascent.pool.from") + ": " + setName(from), () ->
                    pick(t("ascent.pool.from"), LeaguePool.editions(), LeaguePage::edition, e -> { from = e.getCode(); changed(); }));
            button(t("ascent.pool.to") + ": " + setName(to), () ->
                    pick(t("ascent.pool.to"), LeaguePool.editions(), LeaguePage::edition, e -> { to = e.getCode(); changed(); }));
        } else if (kind == LeaguePool.Kind.SET) {
            button(t("ascent.pool.set") + " · " + t("ascent.pool.picked", sets.size()), () ->
                    Forge.openScreen(new LeagueSetPickerScreen(t("ascent.pool.set"), LeaguePool.editions(false, alchemy), sets,
                            picked -> { sets = new LinkedHashSet<>(picked); changed(); })));
            List<String> names = sets.stream().map(LeagueSetupScreen::setName).collect(Collectors.toList());
            text(String.join(", ", names));
            FButton less = btn("−", () -> { randomCount--; refresh(); });
            FButton more = btn("+", () -> { randomCount++; refresh(); });
            less.setEnabled(randomCount > 1);
            more.setEnabled(randomCount < 30);
            buttons(less, btn(t("ascent.pool.randomMany", randomCount), () -> {
                List<String> draw = LeaguePool.randomSets(randomCount, MyRandom.getRandom());
                if (!draw.isEmpty()) { sets = new LinkedHashSet<>(draw); changed(); }
            }), more);
        }
        if (kind != LeaguePool.Kind.ALL) {
            FCheckBox check = addRow(new FCheckBox(t("questNew.alchemy"), alchemy));
            check.setCommand(e -> {
                alchemy = check.isSelected();
                if (!alchemy) sets.removeIf(LeaguePool::isAlchemy);
                changed();
            });
            text(t("questNew.alchemy.hint"));
        }
        if (validation != null) {
            text(validation.problem() == null
                    ? t(commander ? "league.setup.count.commander" : "league.setup.count", validation.count(), validation.commanderCount())
                    : issue(validation.problem()));
        }
        if (commander) {
            heading(t("league.setup.commander"));
            text(t("league.setup.commander.note"));
            FButton select = button(chosen == null ? t("league.setup.needCommander") : t("league.setup.chosen", translated(chosen)), () -> {
                if (validation != null) pick(t("league.setup.search"), validation.commanders(), LeagueSetupScreen::translated,
                        c -> { chosen = c; refresh(); });
            });
            select.setEnabled(validation != null && !validation.commanders().isEmpty());
        }
        FButton start = button(t("league.setup.start"), () -> {
            LeaguePool requested = pool();
            PaperCard cmd = commander ? chosen : null;
            work(t("league.setup.start"), () -> League.create(requested, three, cmd), l -> {
                if (l == null) FOptionPane.showErrorDialog(t("league.setup.failed"), t("league.setup.title"));
                else Forge.openScreen(new LeagueHomeScreen(l), true);
            });
        });
        start.setEnabled(validation != null && validation.problem() == null && (!commander || chosen != null));
    }

    private static String kindName(LeaguePool.Kind kind) { return t("ascent.pool." + kind.name().toLowerCase(Locale.ROOT)); }
    private static String translated(PaperCard c) { return CardTranslation.getTranslatedName(c.getName()); }
    private static String setName(String code) {
        if (code == null) return "";
        CardEdition e = forge.model.FModel.getMagicDb().getEditions().get(code);
        return e == null ? code : edition(e);
    }
}
