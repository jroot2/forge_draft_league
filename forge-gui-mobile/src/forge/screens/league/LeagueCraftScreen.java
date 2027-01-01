package forge.screens.league;

import forge.Forge;
import forge.card.CardRarity;
import forge.card.CardZoom;
import forge.gamemodes.league.*;
import forge.item.PaperCard;
import forge.toolbox.FCheckBox;
import forge.toolbox.FTextField;
import forge.util.CardTranslation;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

final class LeagueCraftScreen extends LeaguePage {
    private final League league;
    private final LeagueMarks marks = new LeagueMarks();
    private CardRarity rarity;
    private boolean missing, dismantle;
    private String query = "";

    LeagueCraftScreen(League league) { super(t("league.craft")); this.league = league; }

    @Override protected void build() {
        text(t("league.craft.subtitle"));
        heading(LeagueText.prize(LeagueMission.Prize.DUST, league.dust()));
        buttons(btn(t("league.craft.make"), () -> { dismantle = false; refresh(); }),
                btn(t("league.craft.break"), () -> { dismantle = true; refresh(); }));
        FTextField field = addRow(new FTextField());
        field.setGhostText(t("league.craft.search"));
        field.setText(query);
        button(rarity == null ? t("league.rarity.all") : t("league.rarity." + rarity.name()), () -> {
            List<String> choices = List.of("all", "Common", "Uncommon", "Rare", "MythicRare");
            pick(t("league.rarity.all"), choices, s -> t("league.rarity." + s), s -> {
                rarity = "all".equals(s) ? null : CardRarity.valueOf(s);
                query = field.getText();
                refresh();
            });
        });
        if (!dismantle) {
            FCheckBox check = addRow(new FCheckBox(t("league.craft.missing"), missing));
            check.setCommand(e -> { missing = check.isSelected(); query = field.getText(); });
            text(t("league.craft.pick"));
            button(t("league.craft.search"), () -> {
                query = field.getText();
                work(t("league.craft.search"), () -> LeagueCraft.craftable(league, query,
                                c -> matchesRarity(c) && (!missing || league.cards().countByName(c.getName()) == 0)),
                        cards -> pick(t("league.craft.pick"), cards, c -> name(c) + " · " + t("league.craft.costs", LeagueCraft.cost(c.getRarity())),
                                this::choosePrinting));
            });
        } else {
            text(t("league.craft.break.pick"));
            button(t("league.craft.search"), () -> {
                query = field.getText();
                List<PaperCard> available = spare();
                pick(t("league.craft.break.pick"), available,
                        c -> name(c) + " · " + t("league.craft.spare", LeagueCraft.spare(league, c)) + " · " + marks.of(c),
                        this::mark);
            });
            buttons(btn(t("league.craft.all", spare().size()), () -> {
                        if (!query.equals(field.getText())) {
                            query = field.getText();
                            refresh();
                            return;
                        }
                        spare().forEach(c -> marks.set(c, LeagueCraft.spare(league, c), LeagueCraft.spare(league, c)));
                        refresh();
                    }),
                    btn(t("league.craft.none"), () -> { marks.clear(); refresh(); }));
            if (!marks.isEmpty()) {
                text(marks.detail());
                button(t("league.craft.break.do") + " · " + t("league.craft.extras.do", marks.cards(), marks.dust()), () ->
                        confirm(t("league.craft.break.do"), t("league.craft.extras.ask", marks.cards(), marks.dust()) + "\n" + marks.detail(), () -> {
                            LeagueMarks snapshot = marks.copy();
                            work(t("league.craft.break.do"), () -> snapshot.breakAll(league), done -> { marks.clear(); refresh(); });
                        }));
            }
            heading(t("league.craft.extras"));
            text(t(league.isCommander() ? "league.craft.extras.note.commander" : "league.craft.extras.note"));
            int[] extras = LeagueCraft.extras(league);
            forge.toolbox.FButton extra = button(t("league.craft.extras.do", extras[0], extras[1]), () ->
                    confirm(t("league.craft.extras"), t("league.craft.extras.ask", extras[0], extras[1]), () ->
                            work(t("league.craft.break.do"), () -> LeagueCraft.breakExtras(league), done -> { marks.clear(); refresh(); })));
            extra.setEnabled(extras[0] > 0);
        }
    }

    private boolean matchesRarity(PaperCard c) {
        return rarity == null || c.getRarity() == rarity || rarity == CardRarity.Rare && c.getRarity() == CardRarity.Special;
    }
    private static String name(PaperCard c) { return CardTranslation.getTranslatedName(c.getName()) + " (" + c.getEdition() + " #" + c.getCollectorNumber() + ")"; }

    private List<PaperCard> spare() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<PaperCard> cards = new ArrayList<>();
        for (var entry : league.cards()) {
            PaperCard c = entry.getKey();
            if (matchesRarity(c) && (q.isEmpty() || name(c).toLowerCase(Locale.ROOT).contains(q)
                    || c.getName().toLowerCase(Locale.ROOT).contains(q)) && LeagueCraft.spare(league, c) > 0) cards.add(c);
        }
        cards.sort(Comparator.comparing(PaperCard::getName));
        return cards;
    }

    private void mark(PaperCard card) {
        int spare = LeagueCraft.spare(league, card);
        pick(name(card), IntStream.rangeClosed(0, spare).boxed().collect(Collectors.toList()),
                count -> t("league.craft.copies", count, spare) + " · " + t("league.craft.gives", count * LeagueCraft.gain(card.getRarity())),
                count -> { marks.set(card, count, spare); refresh(); });
    }

    private void choosePrinting(PaperCard card) {
        work(t("league.craft.make"), () -> LeagueCraft.printings(league, card), printings -> {
            pick(t("deck.changePrinting"), printings,
                    c -> LeagueCraft.printingLabel(printings, c) + " · " + t("league.craft.costs", LeagueCraft.cost(c.getRarity())),
                    this::craftCard);
        });
    }

    private void craftCard(PaperCard card) {
        Forge.openScreen(new LeaguePage(name(card)) {
            @Override protected void build() {
                heading(name(card));
                button(t("deck.viewCard"), () -> CardZoom.show(card));
                int cost = LeagueCraft.cost(card.getRarity());
                text(t("league.craft.costs", cost) + " · " + t("league.craft.have", league.cards().count(card)));
                if (league.dust() < cost) text(t("league.craft.short", cost - league.dust()));
                forge.toolbox.FButton craft = button(t("league.craft.make.do"), () ->
                        work(t("league.craft.make"), () -> LeagueCraft.craft(league, card), done -> {
                            if (done == null) message(t("league.craft.make"), t("league.craft.short", Math.max(0, cost - league.dust())));
                            refresh();
                            celebrate(done);
                        }));
                craft.setEnabled(league.dust() >= cost && !league.isOut(card));
            }
        });
    }
}
