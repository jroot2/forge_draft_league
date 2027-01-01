package forge.screens.league;

import forge.Forge;
import forge.card.CardEdition;
import forge.toolbox.FCheckBox;
import forge.toolbox.FTextField;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Persistent multi-selection: filtering does not discard checked sets. */
final class LeagueSetPickerScreen extends LeaguePage {
    private final List<CardEdition> editions;
    private final Set<String> selected;
    private final Consumer<Set<String>> callback;
    private String query = "";

    LeagueSetPickerScreen(String title, List<CardEdition> editions, Collection<String> selected, Consumer<Set<String>> callback) {
        super(title);
        this.editions = List.copyOf(editions);
        this.selected = new LinkedHashSet<>(selected);
        this.callback = callback;
    }

    @Override protected void build() {
        // The text box is committed explicitly so replacing the list never ends a live keyboard edit.
        FTextField field = addRow(new FTextField());
        field.setGhostText(t("ascent.pool.search"));
        field.setText(query);
        button(loc("lblSearch", "Search"), () -> { query = field.getText(); refresh(); top(); });
        List<CardEdition> visible = editions.stream().filter(e -> {
            String name = edition(e) + " " + (e.getDate() == null ? "" : new java.text.SimpleDateFormat("yyyy").format(e.getDate()));
            return name.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
        }).collect(Collectors.toList());
        buttons(btn(t("ascent.pool.selectAll"), () -> { visible.forEach(e -> selected.add(e.getCode())); refresh(); }),
                btn(t("ascent.pool.selectNone"), () -> { selected.clear(); refresh(); }));
        button(loc("lblOK", "OK"), () -> {
            Set<String> answer = Set.copyOf(selected);
            Forge.back();
            callback.accept(answer);
        });
        FButtonCount count = new FButtonCount();
        for (CardEdition e : visible) {
            FCheckBox check = addRow(new FCheckBox(edition(e), selected.contains(e.getCode())));
            check.setCommand(ev -> {
                if (check.isSelected()) selected.add(e.getCode()); else selected.remove(e.getCode());
                count.update();
            });
        }
    }

    private final class FButtonCount {
        private final forge.toolbox.FLabel label = addRow(LeaguePage.label("", com.badlogic.gdx.utils.Align.left, null));
        FButtonCount() { update(); }
        void update() { label.setText(t("ascent.pool.picked", selected.size())); }
    }
}
