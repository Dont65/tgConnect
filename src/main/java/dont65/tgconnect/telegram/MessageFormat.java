package dont65.tgconnect.telegram;

import com.google.gson.JsonObject;
import dont65.tgconnect.lang.Text;

/** Превращает сообщения Telegram в безопасный короткий текст. @author Dont65 */
final class MessageFormat {
    private MessageFormat() {}

    static String clean(String s) {
        return s.replace("§", "");
    }

    static String text(JsonObject m) {
        return m.has("text") ? m.get("text").getAsString()
            : m.has("caption") ? m.get("caption").getAsString() : "";
    }

    // первые 10 символов сообщения (эмодзи не разрезаются)
    static String preview(JsonObject m) {
        String s = m.has("text") || m.has("caption") ? text(m)
            : m.has("photo") ? Text.TAG_PHOTO.get()
            : m.has("sticker") ? Text.TAG_STICKER.get()
            : m.has("voice") ? Text.TAG_VOICE.get()
            : m.has("animation") ? Text.TAG_GIF.get()
            : m.has("video") || m.has("video_note") ? Text.TAG_VIDEO.get()
            : Text.TAG_ATTACHMENT.get();
        s = clean(s).replace('\n', ' ');
        if (s.codePointCount(0, s.length()) <= 10) return s;
        return s.substring(0, s.offsetByCodePoints(0, 10)) + "...";
    }
}
