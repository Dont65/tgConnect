package dont65.tgconnect.gui;

import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.lang.Text;
import dont65.tgconnect.media.MediaStore;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Открывает окно просмотра по команде /tg p. @author Dont65 */
public class ViewerOpener {
    private final MediaStore media;
    private boolean pending;
    private int viewId; // какой снимок открыть, 0 — самый новый

    public ViewerOpener(MediaStore media) {
        this.media = media;
    }

    public void register() {
        // окно открываем на следующем тике, иначе его закроет чат
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!pending) return;
            pending = false;
            mc.gui.setScreen(new PhotoScreen(media, viewId));
        });
    }

    public int open(int id) {
        if (media.history().isEmpty()) ChatOutput.say(Text.NO_PHOTOS);
        else if (id != 0 && media.find(id) == null) ChatOutput.say(Text.PHOTO_GONE);
        else {
            viewId = id;
            pending = true;
        }
        return 1;
    }
}
