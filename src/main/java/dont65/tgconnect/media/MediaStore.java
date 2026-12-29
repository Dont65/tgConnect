package dont65.tgconnect.media;

import com.mojang.blaze3d.platform.NativeImage;
import dont65.tgconnect.TgConnect;
import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.lang.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** История снимков и их текстуры. @author Dont65 */
public class MediaStore {
    private static final int HISTORY = 15;  // сколько снимков храним
    private static final int ANIMATED = 3;  // у скольких гифок остаётся анимация (экономим память)
    private static final Identifier SHOT_TEXTURE = Identifier.fromNamespaceAndPath(TgConnect.MOD_ID, "screenshot");

    // от старых к новым; меняется только в потоке отрисовки
    private final List<Media> history = new ArrayList<>();
    private final AtomicInteger ids = new AtomicInteger(); // номера снимков и превью
    private int nextTexture;
    private int previewSeq;  // номер последнего запрошенного превью скриншота
    private Media preview;   // меняется только в потоке отрисовки

    public int nextId() {
        return ids.incrementAndGet();
    }

    public int nextPreviewId() {
        return previewSeq = nextId();
    }

    public List<Media> history() {
        return Collections.unmodifiableList(history);
    }

    public Media find(int id) {
        if (preview != null && preview.id == id) return preview;
        for (Media m : history) if (m.id == id) return m;
        return null;
    }

    public void clear() {
        history.forEach(this::release);
        history.clear();
    }

    public void loadPreview(Path path, int seq) {
        Thread.startVirtualThread(() -> {
            try {
                NativeImage image = toNative(Images.limit(ImageIO.read(path.toFile()), 640));
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> {
                    if (seq != previewSeq) { // уже запрошен другой скриншот
                        image.close();
                        return;
                    }
                    register(SHOT_TEXTURE, image);
                    preview = new Media(seq, List.of(SHOT_TEXTURE), 100,
                        image.getWidth(), image.getHeight(), Text.SCREENSHOT.get());
                });
            } catch (Throwable e) {
                e.printStackTrace();
                ChatOutput.say(Text.PREVIEW_FAILED, e.getClass().getSimpleName());
            }
        });
    }

    void display(List<BufferedImage> images, long ms, String title, int number) {
        try {
            List<NativeImage> natives = new ArrayList<>();
            for (BufferedImage source : images) {
                BufferedImage img = Images.limit(source, 1280);
                Images.roundCorners(img);
                natives.add(toNative(img));
            }
            Minecraft.getInstance().execute(() -> {
                try {
                    List<Identifier> textures = new ArrayList<>();
                    for (NativeImage image : natives) {
                        Identifier id = Identifier.fromNamespaceAndPath(TgConnect.MOD_ID, "frame/" + nextTexture++);
                        register(id, image);
                        textures.add(id);
                    }
                    add(new Media(number, textures, ms,
                        natives.getFirst().getWidth(), natives.getFirst().getHeight(), title));
                } catch (Throwable e) {
                    e.printStackTrace();
                    ChatOutput.say(Text.RENDER_FAILED, e.getClass().getSimpleName());
                }
            });
        } catch (Throwable e) {
            e.printStackTrace();
            ChatOutput.say(Text.PICTURE_FAILED, e.getClass().getSimpleName());
        }
    }

    // Minecraft читает только PNG, поэтому всё переводим в него
    private static NativeImage toNative(BufferedImage img) throws IOException {
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(img, "png", png);
        return NativeImage.read(new ByteArrayInputStream(png.toByteArray()));
    }

    private static void register(Identifier id, NativeImage image) {
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "tgconnect", image));
    }

    // добавляем в историю и освобождаем память старых снимков
    private void add(Media media) {
        history.add(media);
        while (history.size() > HISTORY) release(history.removeFirst());
        int animated = 0;
        var textures = Minecraft.getInstance().getTextureManager();
        for (int i = history.size() - 1; i >= 0; i--) {
            Media m = history.get(i);
            if (m.frames.size() == 1 || ++animated <= ANIMATED) continue;
            // старая гифка остаётся в истории первым кадром
            m.frames.subList(1, m.frames.size()).forEach(textures::release);
            m.frames.subList(1, m.frames.size()).clear();
        }
    }

    private void release(Media m) {
        var textures = Minecraft.getInstance().getTextureManager();
        m.frames.forEach(textures::release);
    }
}
