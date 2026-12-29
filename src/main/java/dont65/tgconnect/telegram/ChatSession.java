package dont65.tgconnect.telegram;

import com.google.gson.JsonObject;
import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.config.Config;
import dont65.tgconnect.config.ConfigStore;
import dont65.tgconnect.lang.Text;
import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Выбранный чат, токен и последнее сообщение. @author Dont65 */
public class ChatSession {
    private final Config config;
    private final ConfigStore store;
    private final TelegramApi api;
    // последнее подключение, увиденное для каждого чата
    private final Map<Long, String> seen = new ConcurrentHashMap<>();
    private volatile long lastMessageId; // последнее сообщение в чате, для /tg r
    private volatile String lastMessageText = "";
    private Runnable resetListener = () -> {};

    public ChatSession(Config config, ConfigStore store, TelegramApi api) {
        this.config = config;
        this.store = store;
        this.api = api;
    }

    public void onReset(Runnable listener) {
        resetListener = listener;
    }

    void remember(long chatId, String connectionId) {
        seen.put(chatId, connectionId);
    }

    long lastMessageId() {
        return lastMessageId;
    }

    String lastMessageText() {
        return lastMessageText;
    }

    // номера растут, поэтому опоздавшее старое сообщение не заменит новое
    synchronized void setLast(JsonObject message) {
        long id = message.get("message_id").getAsLong();
        if (id <= lastMessageId) return;
        lastMessageId = id;
        lastMessageText = MessageFormat.preview(message);
    }

    public int selectChat(long id) {
        if (id == 0) {
            reset();
            ChatOutput.say(Text.WAITING);
            return 1;
        }
        String conn = seen.get(id);
        if (conn == null) {
            ChatOutput.say(Text.CHAT_UNKNOWN);
            return 0;
        }
        if (id != config.chatId) lastMessageId = 0;
        config.chatId = id;
        config.connectionId = conn;
        store.save();
        ChatOutput.say(Text.CHAT_SELECTED);
        return 1;
    }

    private void reset() {
        lastMessageId = 0;
        config.chatId = 0;
        config.connectionId = "";
        resetListener.run();
        store.save();
    }

    public void setToken(String token) {
        if (!token.matches("\\d+:[A-Za-z0-9_-]+")) {
            ChatOutput.say(Text.NOT_A_TOKEN);
            return;
        }
        Thread.startVirtualThread(() -> {
            try {
                api.call(token, "getMe", new JsonObject());
            } catch (Exception e) {
                ChatOutput.say(Text.TOKEN_REJECTED);
                return;
            }
            Minecraft.getInstance().execute(() -> {
                config.token = token;
                seen.clear();
                reset();
                ChatOutput.say(Text.TOKEN_SAVED);
            });
        });
    }
}
