package dont65.tgconnect;

import dont65.tgconnect.command.TgCommands;
import dont65.tgconnect.config.Config;
import dont65.tgconnect.config.ConfigStore;
import dont65.tgconnect.gui.PictureTooltip;
import dont65.tgconnect.gui.ViewerOpener;
import dont65.tgconnect.media.MediaLoader;
import dont65.tgconnect.media.MediaStore;
import dont65.tgconnect.telegram.ChatSession;
import dont65.tgconnect.telegram.MessageHandler;
import dont65.tgconnect.telegram.MessageSender;
import dont65.tgconnect.telegram.ScreenshotSender;
import dont65.tgconnect.telegram.TelegramApi;
import dont65.tgconnect.telegram.UpdatePoller;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Точка входа мода: создаёт части и связывает их между собой.
 *
 * @author Dont65
 */
public class TgConnect implements ClientModInitializer {
    public static final String MOD_ID = "tgconnect";

    private static MediaStore media;

    @Override
    public void onInitializeClient() {
        ConfigStore store = new ConfigStore();
        Config config = store.load();

        media = new MediaStore();
        TelegramApi api = new TelegramApi(config);
        ChatSession session = new ChatSession(config, store, api);
        ScreenshotSender screenshots = new ScreenshotSender(config, api, session, media);
        session.onReset(() -> {
            screenshots.cancel();
            media.clear(); // старые фото больше не показываем
        });
        MessageSender sender = new MessageSender(config, api, session);
        ViewerOpener viewer = new ViewerOpener(media);

        PictureTooltip.register();
        viewer.register();
        new TgCommands(config, store, session, sender, screenshots, media, viewer).register();

        MessageHandler handler = new MessageHandler(config, session, media, new MediaLoader(api, media));
        new UpdatePoller(config, api, handler).start();
    }

    // вызывается из миксина: картинка для нашего «предмета» в чате
    public static Optional<TooltipComponent> pictureTooltip(ItemStack stack) {
        return media == null ? Optional.empty() : PictureTooltip.of(stack, media);
    }
}
