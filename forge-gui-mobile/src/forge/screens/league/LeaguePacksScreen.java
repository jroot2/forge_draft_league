package forge.screens.league;

import forge.Forge;
import forge.card.CardEdition;
import forge.card.CardRarity;
import forge.card.CardZoom;
import forge.gamemodes.league.*;
import forge.item.PaperCard;
import forge.toolbox.FButton;
import forge.util.CardTranslation;
import java.util.List;
import java.util.Locale;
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
                    private int ownership;
                    @Override protected void build() {
                        heading(t("shop.preview.title", e.getName()));
                        int have = (int) pulls.stream().filter(this::owned).count();
                        double perPack = pulls.stream().mapToDouble(LeaguePackContents.Pull::getPerPack).sum();
                        text(t("shop.preview.detail", pulls.size(), "≈ " + decimal(perPack), have));
                        button(filterLabel(ownership, pulls.size(), have), () -> pick(t("shop.preview.title", e.getName()),
                                List.of(0, 1, 2), i -> filterLabel(i, pulls.size(), have), i -> { ownership = i; refresh(); top(); }));
                        List<LeaguePackContents.Pull> visible = pulls.stream().filter(p -> ownership == 0
                                || (ownership == 1 && !owned(p)) || (ownership == 2 && owned(p))).collect(Collectors.toList());
                        button(loc("lblSearch", "Search"), () -> pick(t("shop.preview.search"), visible,
                                this::cardLabel, p -> CardZoom.show(p.getCard())));
                        if (visible.isEmpty()) text(t("shop.preview.none"));
                        for (int i = 0; i < 7; i++) {
                            final int section = i;
                            List<LeaguePackContents.Pull> group = visible.stream().filter(p -> rarityGroup(p.getCard()) == section)
                                    .collect(Collectors.toList());
                            if (group.isEmpty()) continue;
                            heading(t("shop.rarity." + i) + " (" + group.size() + ")");
                            for (LeaguePackContents.Pull p : group)
                                button(cardLabel(p), () -> CardZoom.show(p.getCard()));
                        }
                    }
                    private boolean owned(LeaguePackContents.Pull p) {
                        return league.cards().countByName(p.getCard().getName()) > 0;
                    }
                    private String cardLabel(LeaguePackContents.Pull p) {
                        PaperCard card = p.getCard();
                        return CardTranslation.getTranslatedName(card.getName()) + " (" + card.getEdition() + ") · "
                                + odds(p) + " · " + t("shop.owned", league.cards().countByName(card.getName()));
                    }
                }));
    }

    private static String filterLabel(int i, int total, int owned) {
        return switch (i) {
            case 1 -> t("shop.preview.missing", total - owned);
            case 2 -> t("shop.preview.owned", owned);
            default -> t("shop.preview.all", total);
        };
    }

    private static int rarityGroup(PaperCard card) {
        if (card.getRules().getType().isBasicLand()) return 5;
        CardRarity rarity = card.getRarity();
        if (rarity == CardRarity.MythicRare) return 0;
        if (rarity == CardRarity.Rare) return 1;
        if (rarity == CardRarity.Uncommon) return 2;
        if (rarity == CardRarity.Common) return 3;
        if (rarity == CardRarity.Special) return 4;
        return 6;
    }

    private static String decimal(double number) { return String.format(Locale.ROOT, "%.1f", number); }

    private static String odds(LeaguePackContents.Pull pull) {
        return pull.getPerPack() > 1.05 ? t("shop.odds.perPack", decimal(pull.getPerPack()))
                : pull.getOneIn() == 1 ? t("shop.odds.every") : t("shop.odds.oneIn", pull.getOneIn());
    }
}
