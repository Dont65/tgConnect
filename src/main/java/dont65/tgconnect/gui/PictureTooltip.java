package dont65.tgconnect.gui;

import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.media.Media;
import dont65.tgconnect.media.MediaStore;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

/** Картинка во всплывающей подсказке над меткой в чате. @author Dont65 */
public record PictureTooltip(Media media) implements TooltipComponent {

    public static void register() {
        ClientTooltipComponentCallback.EVENT.register(data ->
            data instanceof PictureTooltip pic ? new Picture(pic.media()) : null);
    }

    public static Optional<TooltipComponent> of(ItemStack stack, MediaStore store) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return Optional.empty();
        int id = data.copyTag().getIntOr(ChatOutput.PICTURE_KEY, 0);
        if (id == 0) return Optional.empty();
        return Optional.ofNullable(store.find(id)).map(PictureTooltip::new);
    }

    private static final class Picture implements ClientTooltipComponent {
        private final Media m;

        Picture(Media m) {
            this.m = m;
        }

        private float scale() {
            var window = Minecraft.getInstance().getWindow();
            return Math.min(1f, Math.min(Math.min(220f, window.getGuiScaledWidth() / 2f) / m.w,
                Math.min(130f, window.getGuiScaledHeight() / 2f) / m.h));
        }

        private int width() {
            return Math.max(1, (int) (m.w * scale()));
        }

        private int height() {
            return Math.max(1, (int) (m.h * scale()));
        }

        @Override
        public int getHeight(Font font) {
            return height() + 4;
        }

        @Override
        public int getWidth(Font font) {
            return width();
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor g) {
            g.blit(RenderPipelines.GUI_TEXTURED, m.frame(), x, y + 2, 0f, 0f, width(), height(), width(), height());
        }
    }
}
