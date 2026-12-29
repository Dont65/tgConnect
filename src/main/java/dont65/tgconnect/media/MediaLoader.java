package dont65.tgconnect.media;

import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.lang.Text;
import dont65.tgconnect.telegram.TelegramApi;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Скачивает вложения из Telegram и кладёт их в историю. @author Dont65 */
public class MediaLoader {
    private final TelegramApi api;
    private final MediaStore store;

    public MediaLoader(TelegramApi api, MediaStore store) {
        this.api = api;
        this.store = store;
    }

    public void show(String fileId, String title, int id) {
        try {
            byte[] data = api.download(fileId);
            BufferedImage img = data.length > 12 && new String(data, 8, 4).equals("WEBP")
                ? Images.readWebp(data) : ImageIO.read(new ByteArrayInputStream(data));
            store.display(List.of(Images.limit(img, 1280)), 100, title, id);
        } catch (Throwable e) {
            e.printStackTrace();
            ChatOutput.say(Text.LOAD_FAILED, e.getClass().getSimpleName());
        }
    }

    // гифки в Telegram это MP4 без звука
    public boolean playGif(String fileId, String title, int id) {
        Path tmp = null;
        try {
            tmp = Files.createTempFile("tgconnect", ".mp4");
            Files.write(tmp, api.download(fileId));
            GifDecoder.Animation gif = GifDecoder.decode(tmp);
            if (gif == null) return false;
            store.display(gif.frames(), gif.frameMs(), title, id);
            return true;
        } catch (Throwable e) {
            e.printStackTrace();
            return false; // покажем превью
        } finally {
            if (tmp != null) tmp.toFile().delete();
        }
    }
}
