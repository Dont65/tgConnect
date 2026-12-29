package dont65.tgconnect.telegram;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.config.Config;
import dont65.tgconnect.lang.Text;
import dont65.tgconnect.media.MediaLoader;
import dont65.tgconnect.media.MediaStore;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Разбор входящих сообщений. @author Dont65 */
public class MessageHandler {
    private final Config config;
    private final ChatSession session;
    private final MediaStore media;
    private final MediaLoader loader;

    public MessageHandler(Config config, ChatSession session, MediaStore media, MediaLoader loader) {
        this.config = config;
        this.session = session;
        this.media = media;
        this.loader = loader;
    }

    void handle(JsonObject m) {
        if (m.has("sender_business_bot")) return; // наш же ответ из игры
        JsonObject chat = m.getAsJsonObject("chat");
        long id = chat.get("id").getAsLong();
        String conn = m.get("business_connection_id").getAsString();
        String name = chat.has("first_name")
            ? MessageFormat.clean(chat.get("first_name").getAsString()) : Text.PARTNER.get();
        session.remember(id, conn);
        if (config.chatId == 0) {
            ChatOutput.offerChat(name, id);
            return;
        }
        if (id != config.chatId || !conn.equals(config.connectionId)) return;

        boolean mine = m.getAsJsonObject("from").get("id").getAsLong() != id;
        String who = mine ? Text.YOU.get() : name;
        String text = MessageFormat.text(m);
        String fileId = null, kind = "";
        if (m.has("photo")) {
            JsonArray sizes = m.getAsJsonArray("photo");
            fileId = sizes.get(sizes.size() - 1).getAsJsonObject().get("file_id").getAsString();
            kind = Text.TAG_PHOTO.get() + " ";
        }
        for (String k : new String[]{"video", "video_note", "animation"}) {
            if (!m.has(k)) continue;
            kind = (k.equals("animation") ? Text.TAG_GIF : Text.TAG_VIDEO).get() + " ";
            JsonObject v = m.getAsJsonObject(k);
            if (v.has("thumbnail")) fileId = v.getAsJsonObject("thumbnail").get("file_id").getAsString();
        }
        if (m.has("sticker")) {
            JsonObject st = m.getAsJsonObject("sticker");
            kind = Text.TAG_STICKER_EMOJI.get(st.has("emoji") ? st.get("emoji").getAsString() : "") + " ";
            boolean moving = st.get("is_animated").getAsBoolean() || st.get("is_video").getAsBoolean();
            if (!moving) fileId = st.get("file_id").getAsString();
            else if (st.has("thumbnail")) fileId = st.getAsJsonObject("thumbnail").get("file_id").getAsString();
        }
        String gifId = m.has("animation")
            ? m.getAsJsonObject("animation").get("file_id").getAsString() : null;
        if (text.isEmpty() && kind.isEmpty()) kind = Text.TAG_OTHER.get();
        session.setLast(m);
        String answer = m.has("reply_to_message")
            ? Text.IN_REPLY_TO.get(MessageFormat.preview(m.getAsJsonObject("reply_to_message"))) : "";
        if (fileId == null && gifId == null) {
            ChatOutput.say(who + answer + ": " + kind + MessageFormat.clean(text));
            return;
        }
        // строка появляется сразу, картинка в подсказке — когда загрузится
        int picture = media.nextId();
        ChatOutput.line(Component.literal(ChatOutput.PREFIX + who + answer + ": ")
            .append(ChatOutput.tag(kind.strip(), picture, "/tg p " + picture))
            .append(Component.literal(" " + MessageFormat.clean(text))));
        String title = who + "  •  " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        if (gifId == null || !loader.playGif(gifId, title, picture)) {
            if (fileId != null) loader.show(fileId, title, picture);
        }
    }
}
