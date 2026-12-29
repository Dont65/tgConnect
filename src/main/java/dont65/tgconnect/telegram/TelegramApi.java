package dont65.tgconnect.telegram;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dont65.tgconnect.config.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

/** HTTP-запросы к Telegram Bot API. @author Dont65 */
public class TelegramApi {
    private static final String BASE = "https://api.telegram.org/";

    private final HttpClient http = HttpClient.newHttpClient();
    private final Config config;

    public TelegramApi(Config config) {
        this.config = config;
    }

    public JsonElement call(String method, JsonObject body) throws Exception {
        return call(config.token, method, body);
    }

    public JsonElement call(String token, String method, JsonObject body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + "bot" + token + "/" + method))
            .timeout(Duration.ofSeconds(40))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        return result(req);
    }

    public byte[] download(String fileId) throws Exception {
        String token = config.token;
        JsonObject b = new JsonObject();
        b.addProperty("file_id", fileId);
        String path = call(token, "getFile", b).getAsJsonObject().get("file_path").getAsString();
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + "file/bot" + token + "/" + path))
            .timeout(Duration.ofSeconds(40)).build();
        return http.send(req, HttpResponse.BodyHandlers.ofByteArray()).body();
    }

    public JsonObject sendPng(String token, String connectionId, long chatId, byte[] data) throws Exception {
        // фото в Telegram не больше 10 МБ, крупнее отправляем файлом
        boolean photo = data.length <= 10_000_000;
        String boundary = "tgconnect" + UUID.randomUUID();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        String head = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"business_connection_id\"\r\n\r\n"
            + connectionId + "\r\n--" + boundary + "\r\nContent-Disposition: form-data; name=\"chat_id\"\r\n\r\n"
            + chatId + "\r\n--" + boundary + "\r\nContent-Disposition: form-data; name=\""
            + (photo ? "photo" : "document") + "\"; filename=\"screenshot.png\"\r\nContent-Type: image/png\r\n\r\n";
        body.write(head.getBytes(StandardCharsets.UTF_8));
        body.write(data);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + "bot" + token
                + (photo ? "/sendPhoto" : "/sendDocument")))
            .timeout(Duration.ofSeconds(120))
            .header("Content-Type", "multipart/form-data; boundary=" + boundary)
            .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build();
        return result(req).getAsJsonObject();
    }

    private JsonElement result(HttpRequest req) throws Exception {
        JsonObject res = JsonParser.parseString(http.send(req, HttpResponse.BodyHandlers.ofString()).body()).getAsJsonObject();
        if (!res.get("ok").getAsBoolean()) throw new IOException(res.get("description").getAsString());
        return res.get("result");
    }
}
