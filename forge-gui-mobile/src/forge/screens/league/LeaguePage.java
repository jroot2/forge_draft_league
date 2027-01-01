package forge.screens.league;

import com.badlogic.gdx.utils.Align;
import forge.Forge;
import forge.assets.FSkinFont;
import forge.gamemodes.league.LeagueMessages;
import forge.gamemodes.league.LeagueMission;
import forge.gamemodes.league.LeagueText;
import forge.gui.FThreads;
import forge.menu.FPopupMenu;
import forge.screens.FScreen;
import forge.screens.LoadingOverlay;
import forge.toolbox.*;
import forge.util.Utils;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Native Forge widgets shared by the League pages. No game state is stored in the widgets. */
abstract class LeaguePage extends FScreen {
    static final float GAP = Utils.scale(5);
    static final float ROW = Utils.AVG_FINGER_HEIGHT;
    private final FScrollPane body = add(new FScrollPane() {
        @Override protected ScrollBounds layoutAndGetScrollBounds(float width, float height) {
            float y = GAP;
            float w = Math.max(1, width - GAP * 2);
            for (FDisplayObject child : getChildren()) {
                if (!child.isVisible()) continue;
                float h = child instanceof FTextArea t ? Math.max(t.getPreferredHeight(w), Utils.scale(22)) : ROW;
                child.setBounds(GAP, y, w, h);
                y += h + GAP;
            }
            return new ScrollBounds(width, Math.max(height, y));
        }
    });
    private boolean busy;

    LeaguePage(String title) { super(title); }
    LeaguePage(String title, FPopupMenu menu) { super(title, menu); }

    static String t(String key, Object... args) { return LeagueMessages.get(key, args); }
    static String loc(String key, String fallback) { return Forge.getLocalizer().getMessageorUseDefault(key, fallback); }
    static String edition(forge.card.CardEdition e) { return e.getName() + " (" + e.getCode() + ")"; }
    static String issue(String key) {
        return key == null ? "" : key.endsWith(".few") ? t("league.problem.few") : t(key);
    }

    @Override public void onActivate() { super.onActivate(); refresh(); }
    @Override protected void doLayout(float startY, float width, float height) {
        body.setBounds(0, startY, width, Math.max(0, height - startY));
    }

    abstract void build();
    final void refresh() {
        float old = body.getScrollTop();
        body.clear();
        build();
        body.revalidate();
        body.setScrollTop(Math.min(old, body.getMaxScrollTop()));
        revalidate();
    }
    final void top() { body.scrollToTop(); }
    final <T extends FDisplayObject> T addRow(T row) { return body.add(row); }
    final void heading(String value) {
        FTextArea a = new FTextArea(false, value);
        a.setFont(FSkinFont.get(16));
        addRow(a);
    }
    final void text(String value) {
        if (value == null || value.isEmpty()) return;
        FTextArea a = new FTextArea(false, value);
        a.setFont(FSkinFont.get(13));
        addRow(a);
    }
    static FButton btn(String label, Runnable command) {
        FButton b = new FButton(label, e -> command.run());
        b.setFont(FSkinFont.get(13));
        return b;
    }
    final FButton button(String value, Runnable command) { return addRow(btn(value, command)); }
    final void buttons(FDisplayObject... values) {
        addRow(new FContainer() {
            { for (FDisplayObject v : values) add(v); }
            @Override protected void doLayout(float width, float height) {
                float w = (width - (values.length - 1) * GAP) / values.length;
                for (int i = 0; i < values.length; i++) values[i].setBounds(i * (w + GAP), 0, w, height);
            }
        });
    }
    static FLabel label(String value, int align, Runnable action) {
        FLabel.Builder b = new FLabel.Builder().text(value).align(align).font(FSkinFont.get(12));
        if (action != null) b.command(e -> action.run());
        return b.build();
    }
    final void columns(String name, Runnable action, String... values) {
        addRow(new FContainer() {
            final FLabel player = add(label(name, Align.left, action));
            final FLabel[] stats = new FLabel[values.length];
            { for (int i = 0; i < values.length; i++) stats[i] = add(label(values[i], Align.center, null)); }
            @Override protected void doLayout(float width, float height) {
                float nameWidth = width * .46f;
                player.setBounds(0, 0, nameWidth, height);
                float statWidth = (width - nameWidth) / stats.length;
                for (int i = 0; i < stats.length; i++) stats[i].setBounds(nameWidth + i * statWidth, 0, statWidth, height);
            }
        });
    }
    static <T> void pick(String title, Collection<T> items, Function<T, String> display, Consumer<T> selected) {
        if (items.isEmpty()) return;
        new ListChooser<T>(title, 0, 1, items, display, values -> {
            if (!values.isEmpty()) selected.accept(values.get(0));
        }).show();
    }
    static void confirm(String title, String message, Runnable yes) {
        FOptionPane.showConfirmDialog(message, title, false, accepted -> { if (accepted) yes.run(); });
    }
    static void message(String title, String message) { FOptionPane.showMessageDialog(message, title); }
    static String missions(List<LeagueMission> missions) {
        return String.join("\n", missions.stream().map(m -> LeagueText.mission(m) + " — " + LeagueText.prize(m)).collect(Collectors.toList()));
    }
    static void celebrate(List<LeagueMission> done) {
        if (done != null && !done.isEmpty()) message(t("league.missions.done.title"), missions(done));
    }

    /** Serialize every expensive or mutating action on this page and block leaving until it returns. */
    final <T> void work(String caption, Callable<T> job, Consumer<T> then) {
        if (busy) return;
        busy = true;
        LoadingOverlay.runBackgroundTask(caption, true, loader -> {
            T result = null;
            Exception failure = null;
            try { result = job.call(); }
            catch (Exception ex) { failure = ex; ex.printStackTrace(); }
            T completed = result;
            Exception error = failure;
            FThreads.invokeInEdtLater(() -> {
                loader.hide();
                busy = false;
                if (Forge.getCurrentScreen() != this) return;
                if (error == null) then.accept(completed);
                else FOptionPane.showErrorDialog(error.getMessage() == null ? error.toString() : error.getMessage(), t("menu.league"));
            });
        });
    }
    @Override public void onClose(Consumer<Boolean> cb) { if (cb != null) cb.accept(!busy); }
    @Override public void onSwitchAway(Consumer<Boolean> cb) { cb.accept(!busy); }
}
