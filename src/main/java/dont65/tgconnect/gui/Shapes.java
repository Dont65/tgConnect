package dont65.tgconnect.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Рисование фигур. @author Dont65 */
final class Shapes {
    private Shapes() {}

    // прямоугольник со скруглёнными углами, рисуется в пикселях экрана, чтобы края были гладкими
    static void round(GuiGraphicsExtractor g, float x, float y, float w, float h, float r, int color) {
        float s = (float) Minecraft.getInstance().getWindow().getGuiScale();
        int px = Math.round(x * s), py = Math.round(y * s);
        int pw = Math.round(w * s), ph = Math.round(h * s);
        if (pw <= 0 || ph <= 0) return;
        float pr = Math.min(r * s, Math.min(pw, ph) / 2f);
        int rows = (int) pr;
        int alpha = color >>> 24, rgb = color & 0xFFFFFF;

        g.pose().pushMatrix();
        g.pose().scale(1f / s);
        g.fill(px, py + rows, px + pw, py + ph - rows, color);
        for (int i = 0; i < rows; i++) {
            float dy = pr - i - 0.5f;
            float inset = pr - (float) Math.sqrt(pr * pr - dy * dy);
            int n = (int) inset;
            int edge = ((int) (alpha * (1 - (inset - n))) << 24) | rgb; // сглаженный пиксель
            for (int row : new int[]{py + i, py + ph - 1 - i}) {
                if (pw - 2 * n >= 2) {
                    g.fill(px + n, row, px + n + 1, row + 1, edge);
                    g.fill(px + pw - n - 1, row, px + pw - n, row + 1, edge);
                    g.fill(px + n + 1, row, px + pw - n - 1, row + 1, color);
                }
            }
        }
        g.pose().popMatrix();
    }
}
