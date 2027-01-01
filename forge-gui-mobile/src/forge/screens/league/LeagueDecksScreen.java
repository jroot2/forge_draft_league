package forge.screens.league;

import forge.Forge;
import forge.deck.Deck;
import forge.deck.FDeckViewer;
import forge.gamemodes.league.League;

final class LeagueDecksScreen extends LeaguePage {
    private final League league;
    LeagueDecksScreen(League league) { super(t("league.decks")); this.league = league; }

    @Override protected void build() {
        Deck active = league.deck();
        if (active == null) text(t("league.decks.none"));
        for (Deck d : league.decks()) {
            heading(d.getName());
            text(t("league.decks.count", d.getMain().countAll()) + (active != null && active.getName().equals(d.getName()) ? " · " + t("league.decks.active") : ""));
            buttons(btn(t("league.decks.use"), () -> { league.setDeck(d.getName()); Forge.back(); }),
                    btn(loc("lblEdit", "Edit"), () -> Forge.openScreen(new LeagueDeckEditor(league, d))));
            buttons(btn(t("deck.visual"), () -> FDeckViewer.show(d, true)),
                    btn(t("league.delete"), () -> confirm(t("league.delete"), d.getName(), () -> {
                        league.decks().delete(d.getName());
                        refresh();
                    })));
        }
        button(t("league.decks.new"), () -> {
            String base = t("deck.myDeck"), name = base;
            for (int i = 2; league.decks().contains(name); i++) name = base + " " + i;
            Forge.openScreen(new LeagueDeckEditor(league, new Deck(name)));
        });
        autoButton(active);
        button(loc("lblCollection", "Collection"), () -> {
            Deck collection = new Deck(loc("lblCollection", "Collection"));
            collection.getMain().addAll(league.cards());
            FDeckViewer.show(collection, true);
        });
    }

    private void autoButton(Deck active) {
        Runnable auto = () -> work(t("league.decks.auto"), league::autoDeck, ok -> {
            refresh();
            if (!Boolean.TRUE.equals(ok)) message(t("league.decks.auto"), t("league.decks.auto.failed"));
        });
        button(t("league.decks.auto"), () -> {
            if (active == null) auto.run();
            else confirm(t("league.decks.auto"), t("deck.autoBuild.confirm.body", active.getMain().countAll(), league.isCommander() ? 100 : 60), auto);
        });
    }
}
