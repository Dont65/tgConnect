package dont65.tgconnect.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dont65.tgconnect.lang.Text;
import dont65.tgconnect.media.Media;
import dont65.tgconnect.media.MediaStore;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.List;

import static dont65.tgconnect.gui.Shapes.round;

/** Окно просмотра фотографий. @author Dont65 */
class PhotoScreen extends Screen {
    private static final int CARD = 0xEB17191F, ACCENT = 0xFF2AABEE, MUTED = 0xFF8B93A1;
    private static final long DOUBLE_MS = 400;  // пауза между двумя нажатиями Shift
    private static long lastShift;

    private final List<Media> history;
    private boolean held; // зажатый Shift не считается повторными нажатиями
    private Media current;

    PhotoScreen(MediaStore store, int id) {
        super(Component.literal(Text.VIEWER_TITLE.get()));
        history = store.history();
        if (history.isEmpty()) return;
        Media wanted = store.find(id);
        current = history.contains(wanted) ? wanted : history.getLast();
    }

    private static boolean doubleShift() {
        long now = System.currentTimeMillis();
        boolean twice = now - lastShift <= DOUBLE_MS;
        lastShift = twice ? 0 : now;
        return twice;
    }

    // храним сам снимок, а не номер: приход нового фото не перелистнёт просмотр
    private int index() {
        int i = history.indexOf(current);
        if (i < 0 && !history.isEmpty()) {
            current = history.getFirst();
            i = 0;
        }
        return i;
    }

    private void flip(int step) {
        int i = index();
        if (i >= 0) current = history.get(Math.clamp(i + step, 0, history.size() - 1));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int i = index();
        if (i < 0) return;
        Media m = current;
        float scale = Math.max(0.01f, Math.min((width - 96f) / m.w, (height - 76f) / m.h));
        int w = Math.max(1, (int) (m.w * scale)), h = Math.max(1, (int) (m.h * scale));
        int cardW = Math.max(w + 16, 170), cardH = h + 46;
        int cx = (width - cardW) / 2, cy = Math.max(2, (height - 14 - cardH) / 2);

        round(g, cx, cy, cardW, cardH, 12, CARD);

        String count = (i + 1) + " / " + history.size();
        int pill = font.width(count) + 12;
        g.text(font, font.plainSubstrByWidth(m.title, cardW - pill - 24), cx + 10, cy + 9, 0xFFFFFFFF, false);
        round(g, cx + cardW - pill - 8, cy + 6, pill, 14, 7, 0xFF262B36);
        g.text(font, count, cx + cardW - pill - 2, cy + 9, MUTED, false);

        g.blit(RenderPipelines.GUI_TEXTURED, m.frame(), (width - w) / 2, cy + 26, 0f, 0f, w, h, w, h);

        // точки: по одной на снимок, текущая вытянута
        int dotX = (width - (history.size() * 8 + 6)) / 2;
        for (int d = 0; d < history.size(); d++) {
            int dw = d == i ? 10 : 4;
            round(g, dotX, cy + h + 34, dw, 4, 2, d == i ? ACCENT : 0xFF454C5A);
            dotX += dw + 4;
        }

        arrow(g, "‹", 10, i > 0, mouseX, mouseY);
        arrow(g, "›", width - 34, i < history.size() - 1, mouseX, mouseY);
        g.centeredText(font, Text.VIEWER_HINT.get(),
            width / 2, height - 11, MUTED);
    }

    private boolean over(int x, double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + 24 && Math.abs(mouseY - height / 2.0) <= 12;
    }

    private void arrow(GuiGraphicsExtractor g, String sign, int x, boolean active, int mouseX, int mouseY) {
        boolean hover = active && over(x, mouseX, mouseY);
        round(g, x, height / 2f - 12, 24, 24, 12, hover ? ACCENT : active ? CARD : 0x6017191F);
        g.centeredText(font, sign, x + 12, height / 2 - 4, active ? 0xFFFFFFFF : 0xFF555C69);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            if (over(10, event.x(), event.y())) {
                flip(-1);
                return true;
            }
            if (over(width - 34, event.x(), event.y())) {
                flip(1);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0) flip(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_LEFT) {
            flip(-1);
            return true;
        }
        if (event.key() == InputConstants.KEY_RIGHT) {
            flip(1);
            return true;
        }
        if (!minecraft.options.keyShift.matches(event)) return super.keyPressed(event);
        if (!held && doubleShift()) {
            onClose();
        }
        held = true;
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (minecraft.options.keyShift.matches(event)) held = false;
        return super.keyReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
