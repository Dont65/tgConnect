package dont65.tgconnect.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dont65.tgconnect.chat.ChatOutput;
import dont65.tgconnect.config.Config;
import dont65.tgconnect.config.ConfigStore;
import dont65.tgconnect.gui.ViewerOpener;
import dont65.tgconnect.lang.Language;
import dont65.tgconnect.lang.Text;
import dont65.tgconnect.media.MediaStore;
import dont65.tgconnect.media.TestPicture;
import dont65.tgconnect.telegram.ChatSession;
import dont65.tgconnect.telegram.MessageSender;
import dont65.tgconnect.telegram.ScreenshotSender;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

/** Команда /tg и все её подкоманды. @author Dont65 */
public class TgCommands {
    private final Config config;
    private final ConfigStore store;
    private final ChatSession session;
    private final MessageSender sender;
    private final ScreenshotSender screenshots;
    private final MediaStore media;
    private final ViewerOpener viewer;

    public TgCommands(Config config, ConfigStore store, ChatSession session, MessageSender sender,
                      ScreenshotSender screenshots, MediaStore media, ViewerOpener viewer) {
        this.config = config;
        this.store = store;
        this.session = session;
        this.sender = sender;
        this.screenshots = screenshots;
        this.media = media;
        this.viewer = viewer;
    }

    public void register() {
        ClientCommandRegistrationCallback.EVENT.register((d, access) -> {
            var tg = ClientCommands.literal("tg").executes(c -> {
                help();
                return 1;
            });
            for (String name : new String[]{"message", "m"}) {
                tg.then(ClientCommands.literal(name)
                    .then(ClientCommands.argument("text", StringArgumentType.greedyString()).executes(c -> {
                        sender.send(StringArgumentType.getString(c, "text"));
                        return 1;
                    })));
            }
            for (String name : new String[]{"reply", "replay", "r"}) {
                tg.then(ClientCommands.literal(name)
                    .then(ClientCommands.argument("text", StringArgumentType.greedyString()).executes(c ->
                        sender.reply(StringArgumentType.getString(c, "text")))));
            }
            for (String name : new String[]{"photo", "p"}) {
                tg.then(ClientCommands.literal(name)
                    .executes(c -> viewer.open(0))
                    .then(ClientCommands.argument("number", IntegerArgumentType.integer(1))
                        .executes(c -> viewer.open(IntegerArgumentType.getInteger(c, "number")))));
            }
            for (String name : new String[]{"screenshot", "s"}) {
                tg.then(ClientCommands.literal(name).executes(c -> {
                    screenshots.request();
                    return 1;
                }));
            }
            for (String name : new String[]{"language", "l"}) {
                var node = ClientCommands.literal(name).executes(c -> {
                    ChatOutput.say(Text.LANGUAGE_CURRENT);
                    return 1;
                });
                for (Language language : Language.values()) {
                    node.then(ClientCommands.literal(language.code).executes(c -> {
                        setLanguage(language);
                        return 1;
                    }));
                }
                tg.then(node);
            }
            tg.then(ClientCommands.literal("set")
                .then(ClientCommands.argument("id", LongArgumentType.longArg()).executes(c ->
                    session.selectChat(LongArgumentType.getLong(c, "id")))));
            tg.then(ClientCommands.literal("token")
                .then(ClientCommands.argument("token", StringArgumentType.greedyString()).executes(c -> {
                    session.setToken(StringArgumentType.getString(c, "token").trim());
                    return 1;
                })));
            tg.then(ClientCommands.literal("test").executes(c -> {
                TestPicture.show(media);
                return 1;
            }));
            d.register(tg);
        });
    }

    private void setLanguage(Language language) {
        config.language = language.code;
        Text.setLanguage(language);
        store.save();
        ChatOutput.say(Text.LANGUAGE_CHANGED);
    }

    private void help() {
        for (Text line : new Text[]{Text.HELP_MESSAGE, Text.HELP_REPLY, Text.HELP_PHOTO, Text.HELP_SCREENSHOT,
            Text.HELP_SET, Text.HELP_TOKEN, Text.HELP_LANGUAGE}) {
            ChatOutput.say(line);
        }
    }
}
