package forge.screens.league;

import forge.Forge;
import forge.card.CardEdition;
import forge.card.CardZoom;
import forge.gamemodes.league.*;
import forge.item.PaperCard;
import forge.toolbox.FButton;
import forge.util.CardTranslation;
import java.util.List;
import java.util.stream.Collectors;

final class LeaguePacksScreen extends LeaguePage {
    private final League league;
    private CardEdition selected;

    LeaguePacksScreen(League league) { super(t("league.shop")); this.league = league; }

    @Override protected void build() {
        List<CardEdition> editions = league.boosterSets();
        if (!editions.contains(selected)) selected = editions.isEmpty() ? null : editions.get(0);
        text(t("league.shop.subtitle"));
        heading(t(league.packs() == 1 ? "league.packs.one" : "league.packs.many", league.packs()));
        text(LeagueText.prize(LeagueMission.Prize.CREDITS, league.credits()));
        if (selected != null) {
            button(edition(selected), () -> pick(t("league.setup.sets"), editions, LeaguePage::edition, e -> { selected = e; refresh(); }));
            button(t("league.packs.peek"), this::preview);
            FButton open = button(t("league.open.one"), () -> open(1));
            open.setEnabled(league.packs() > 0);
            int n = Math.min(10, league.packs());
            if (n > 1) button(t("league.open.many", n), () -> open(n));
        }
        heading(t("league.buy"));
        for (int n : new int[]{1, 5, 10}) {
            FButton buy = button(t(n == 1 ? "league.buy.one" : "league.buy.many", n, n * League.PACK_PRICE), () ->
                    work(t("league.buy"), () -> league.buyPacks(n), ok -> refresh()));
            buy.setEnabled(league.credits() >= n * League.PACK_PRICE);
        }
        text(t("league.buy.note"));
        button(t("league.craft"), () -> Forge.openScreen(new LeagueCraftScreen(league)));
    }

    private void open(int count) {
        CardEdition e = selected;
        work(t("league.open.many", count), () -> league.open(e, count), out -> {
            refresh();
            if (out != null && !out.cards().isEmpty()) Forge.openScreen(new LeaguePage(e.getName()) {
                @Override protected void build() {
                    heading(t("league.opened", out.cards().size(), out.fresh().size()));
                    for (int i = 0; i < out.cards().size(); i++) {
                        int index = i;
                        PaperCard card = out.cards().get(i);
                        button(CardTranslation.getTranslatedName(card.getName()) + (out.fresh().contains(card.getName()) ? " · " + t("shop.new") : ""),
                                () -> CardZoom.show(out.cards(), index, null));
                    }
                    if (!out.missions().isEmpty()) {
                        heading(t("league.missions.done.title"));
                        text(missions(out.missions()));
                    }
                    button(t("common.close"), Forge::back);
                }
            });
        });
    }

    private void preview() {
        CardEdition e = selected;
        work(t("league.packs.peek"), () -> LeaguePackContents.of(e), pulls ->
                Forge.openScreen(new LeaguePage(t("shop.preview.title", e.getName())) {
                    private boolean missing;
                    @Override protected void build() {
                        heading(t("shop.preview.title", e.getName()));
                        forge.toolbox.FCheckBox filter = addRow(new forge.toolbox.FCheckBox(t("league.craft.missing"), missing));
                        filter.setCommand(ev -> { missing = filter.isSelected(); refresh(); });
                        button(loc("lblSearch", "Search"), () -> pick(t("shop.preview.search"), pulls.stream()
                                        .filter(p -> !missing || league.cards().countByName(p.getCard().getName()) == 0).collect(Collectors.toList()),
                                p -> CardTranslation.getTranslatedName(p.getCard().getName()) + " · " + odds(p), p -> CardZoom.show(p.getCard())));
                        for (LeaguePackContents.Pull p : pulls) {
                            int owned = league.cards().countByName(p.getCard().getName());
                            if (missing && owned > 0) continue;
                            button(CardTranslation.getTranslatedName(p.getCard().getName()) + " · " + odds(p) + " · " + t("shop.owned", owned),
                                    () -> CardZoom.show(p.getCard()));
                        }
                    }
                }));
    }

    private static String odds(LeaguePackContents.Pull pull) {
        return pull.getPerPack() > 1.05 ? t("shop.odds.perPack", String.format(java.util.Locale.ROOT, "%.1f", pull.getPerPack()))
                : pull.getOneIn() == 1 ? t("shop.odds.every") : t("shop.odds.oneIn", pull.getOneIn());
    }
}
