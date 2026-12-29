package dont65.tgconnect.telegram;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dont65.tgconnect.config.Config;

/** Фоновый поток: долгий опрос новых сообщений. @author Dont65 */
public class UpdatePoller {
    private final Config config;
    private final TelegramApi api;
    private final MessageHandler handler;

    public UpdatePoller(Config config, TelegramApi api, MessageHandler handler) {
        this.config = config;
        this.api = api;
        this.handler = handler;
    }

    public void start() {
        Thread t = new Thread(this::poll, "tgconnect-poll");
        t.setDaemon(true);
        t.start();
    }

    private void poll() {
        long offset = 0;
        String token = "";
        while (true) {
            try {
                if (!token.equals(config.token)) {
                    token = config.token;
                    offset = 0;
                }
                if (token.isBlank()) {
                    Thread.sleep(1000);
                    continue;
                }
                JsonObject b = new JsonObject();
                b.addProperty("offset", offset);
                b.addProperty("timeout", 30);
                JsonArray types = new JsonArray();
                types.add("business_message");
                b.add("allowed_updates", types);
                for (JsonElement el : api.call(token, "getUpdates", b).getAsJsonArray()) {
                    if (!token.equals(config.token)) break; // токен сменили
                    JsonObject u = el.getAsJsonObject();
                    offset = u.get("update_id").getAsLong() + 1;
                    if (u.has("business_message")) handler.handle(u.getAsJsonObject("business_message"));
                }
            } catch (InterruptedException e) {
                return;
            } catch (Exception e) {
                System.err.println("[tgConnect] connection error: " + e.getClass().getSimpleName());
                try { Thread.sleep(5000); } catch (InterruptedException x) { return; }
            }
        }
    }
}
