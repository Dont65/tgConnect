package dont65.tgconnect.telegram;

import com.google.gson.JsonObject;
import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.config.Config;
import dont65.tgconnect.lang.Text;
import dont65.tgconnect.media.MediaStore;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** Отправка последнего скриншота с подтверждением: /tg s. @author Dont65 */
public class ScreenshotSender {
    private static final long CONFIRM_MS = 10_000;

    private final Config config;
    private final TelegramApi api;
    private final ChatSession session;
    private final MediaStore media;
    private Path pending; // скриншот, ждущий подтверждения
    private long pendingChat, pendingUntil;

    public ScreenshotSender(Config config, TelegramApi api, ChatSession session, MediaStore media) {
        this.config = config;
        this.api = api;
        this.session = session;
        this.media = media;
    }

    public void cancel() {
        pending = null;
    }

    // первый вызов только спрашивает, второй в течение 10 секунд отправляет
    public void request() {
        if (config.chatId == 0) {
            ChatOutput.say(Text.CHAT_NOT_SELECTED);
            return;
        }
        long now = System.currentTimeMillis();
        if (pending != null && now <= pendingUntil && pendingChat == config.chatId) {
            Path shot = pending; // уходит именно тот файл, который был назван
            pending = null;
            send(shot, config.chatId, config.connectionId);
            return;
        }
        pending = latest();
        if (pending == null) {
            ChatOutput.say(Text.NO_SCREENSHOTS);
            return;
        }
        pendingChat = config.chatId;
        pendingUntil = now + CONFIRM_MS;
        long minutes = Math.max(0, (now - pending.toFile().lastModified()) / 60_000);
        String age = minutes == 0 ? Text.AGE_NOW.get()
            : minutes < 60 ? Text.AGE_MINUTES.get(minutes)
            : minutes < 1440 ? Text.AGE_HOURS.get(minutes / 60) : Text.AGE_DAYS.get(minutes / 1440);
        int seq = media.nextPreviewId();
        ChatOutput.line(Component.literal(ChatOutput.PREFIX + Text.SCREENSHOT.get() + " ")
            .append(ChatOutput.tag("[" + pending.getFileName() + "]", seq, null))
            .append(Component.literal(Text.TAKEN_AGO.get(age))));
        ChatOutput.say(Text.CONFIRM_SCREENSHOT);
        media.loadPreview(pending, seq);
    }

    private Path latest() {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("screenshots");
        try (var files = Files.list(dir)) {
            return files.filter(f -> Files.isRegularFile(f) && f.toString().toLowerCase().endsWith(".png"))
                .max(Comparator.comparingLong(f -> f.toFile().lastModified()))
                .orElse(null);
        } catch (IOException e) {
            return null; // папки ещё нет
        }
    }

    private void send(Path shot, long chatId, String connectionId) {
        String token = config.token;
        ChatOutput.say(Text.SENDING_SCREENSHOT);
        Thread.startVirtualThread(() -> {
            try {
                JsonObject sent = api.sendPng(token, connectionId, chatId, Files.readAllBytes(shot));
                if (chatId == config.chatId) session.setLast(sent);
                ChatOutput.say(Text.SCREENSHOT_SENT);
            } catch (Exception e) {
                // текст других ошибок не показываем: в нём может оказаться токен
                ChatOutput.say(Text.NOT_SENT,
                    e instanceof IOException && e.getMessage() != null ? e.getMessage() : Text.ERROR.get());
            }
        });
    }
}
