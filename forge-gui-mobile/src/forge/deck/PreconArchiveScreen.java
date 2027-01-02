package forge.deck;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import forge.Forge;
import forge.Graphics;
import forge.assets.FSkinColor;
import forge.assets.FSkinFont;
import forge.card.CardFaceSymbols;
import forge.screens.FScreen;
import forge.toolbox.FButton;
import forge.toolbox.FList;
import forge.util.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class PreconArchiveScreen extends FScreen {
    private record Row(String label, String group, PreconArchive.Entry deck, String detail) {}

    private final PreconArchive archive = new PreconArchive();
    private final List<FButton> tabs = new ArrayList<>();
    private final FList<Row> rows = add(new FList<>());
    private PreconArchive.Category category = PreconArchive.Category.Standard;
    private String expanded;

    PreconArchiveScreen(Consumer<String> select) {
        super("Preconstructed deck archive");
        for (var tab : PreconArchive.Category.values()) {
            FButton button = add(new FButton(tab.name()));
            tabs.add(button);
            button.setCommand(e -> {
                category = tab;
                expanded = null;
                refresh();
                rows.setScrollPosition(0);
            });
        }
        rows.setListItemRenderer(new FList.ListItemRenderer<>() {
            public float getItemHeight() { return Utils.AVG_FINGER_HEIGHT * 1.4f; }

            public boolean tap(Integer index, Row row, float x, float y, int count) {
                if (row.deck() != null) {
                    select.accept(row.deck().proxy().getName());
                    Forge.back();
                } else if (row.group() != null) {
                    float offset = index * getItemHeight() - rows.getScrollPosition();
                    expanded = row.group().equals(expanded) ? null : row.group();
                    refresh();
                    rows.setScrollPosition(rows.extractListData().indexOf(row) * getItemHeight() - offset);
                }
                return true;
            }

            public void drawValue(Graphics g, Integer index, Row row, FSkinFont font, FSkinColor fg,
                                  FSkinColor bg, boolean pressed, float x, float y, float w, float h) {
                if (row.deck() == null) {
                    String prefix = row.group() == null ? "    " : row.group().equals(expanded) ? "-  " : "+  ";
                    g.drawText(prefix + row.label(), font, fg, x, y, w, h, false, Align.left, true);
                    return;
                }
                float size = h * 0.29f;
                var colors = row.deck().proxy().getColorIdentity();
                float space = Math.max(1, colors.countColors()) * size;
                if (colors.isColorless()) {
                    CardFaceSymbols.drawSymbol("C", g, x + w - space, y, size, size);
                } else {
                    CardFaceSymbols.drawColorSet(g, colors, x + w - space, y, size);
                }
                g.drawText(row.label(), font, fg, x, y, w - space - FList.PADDING, h * 0.4f, false, Align.left, true);
                Color accent = fg.getColor().cpy().lerp(Color.SKY, 0.48f);
                g.drawItalicText(row.detail(), font.shrink(), accent, x, y + h * 0.4f, w, h * 0.6f);
            }
        });
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < tabs.size(); i++) tabs.get(i).setEnabled(i != category.ordinal());
        List<Row> data = new ArrayList<>();
        archive.groups(category).forEach((group, decks) -> {
            data.add(new Row(group + " (" + decks.size() + ")", group, null, null));
            if (!group.equals(expanded)) return;
            String product = null;
            boolean showProducts = !group.equals(decks.get(0).product()) || !group.equals(decks.get(decks.size() - 1).product());
            for (var deck : decks) {
                if (showProducts && !deck.product().equals(product)) {
                    product = deck.product();
                    data.add(new Row(product, null, null, null));
                }
                data.add(new Row(deck.proxy().getName(), null, deck, PreconArchive.summary(deck)));
            }
        });
        rows.setListData(data);
    }

    @Override
    protected void doLayout(float startY, float width, float height) {
        float h = Utils.AVG_FINGER_HEIGHT;
        float w = width / tabs.size();
        for (int i = 0; i < tabs.size(); i++) tabs.get(i).setBounds(i * w, startY, w, h);
        rows.setBounds(0, startY + h, width, height - startY - h);
    }
}
