package dont65.tgconnect.media;

import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.lang.Text;
import net.minecraft.network.chat.Component;

import java.awt.image.BufferedImage;
import java.util.List;

/** Проверочная картинка для /tg test. @author Dont65 */
public final class TestPicture {
    private TestPicture() {}

    public static void show(MediaStore store) {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        var gr = img.createGraphics();
        gr.setColor(java.awt.Color.ORANGE);
        gr.fillRect(0, 0, 128, 128);
        gr.setColor(java.awt.Color.BLUE);
        gr.fillOval(24, 24, 80, 80);
        gr.dispose();
        int id = store.nextId();
        ChatOutput.line(Component.literal(ChatOutput.PREFIX + Text.TEST.get() + ": ")
            .append(ChatOutput.tag(Text.TAG_PHOTO.get(), id, "/tg p " + id)));
        store.display(List.of(img), 100, Text.TEST.get(), id);
    }
}
