package dont65.tgconnect.telegram;

import com.google.gson.JsonObject;
import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.config.Config;
import dont65.tgconnect.lang.Text;

import java.io.IOException;

/** Отправка текста: /tg m и /tg r. @author Dont65 */
public class MessageSender {
    private final Config config;
    private final TelegramApi api;
    private final ChatSession session;

    public MessageSender(Config config, TelegramApi api, ChatSession session) {
        this.config = config;
        this.api = api;
        this.session = session;
    }

    public void send(String text) {
        send(text, 0, "");
    }

    public int reply(String text) {
        if (session.lastMessageId() == 0) {
            ChatOutput.say(Text.NOTHING_TO_REPLY);
            return 0;
        }
        send(text, session.lastMessageId(), session.lastMessageText());
        return 1;
    }

    private void send(String text, long replyTo, String replyText) {
        if (config.chatId == 0) {
            ChatOutput.say(Text.CHAT_NOT_SELECTED);
            return;
        }
        Thread.startVirtualThread(() -> {
            JsonObject b = new JsonObject();
            b.addProperty("business_connection_id", config.connectionId);
            b.addProperty("chat_id", config.chatId);
            b.addProperty("text", text);
            if (replyTo != 0) {
                JsonObject reply = new JsonObject();
                reply.addProperty("message_id", replyTo);
                b.add("reply_parameters", reply);
            }
            try {
                JsonObject sent = api.call("sendMessage", b).getAsJsonObject();
                if (b.get("chat_id").getAsLong() == config.chatId) session.setLast(sent);
                ChatOutput.say(replyTo != 0 ? Text.SENT_REPLY.get(replyText, text) : Text.SENT.get(text));
            } catch (Exception e) {
                ChatOutput.say(Text.NOT_SENT, e instanceof IOException ? e.getMessage() : Text.ERROR.get());
            }
        });
    }
}
