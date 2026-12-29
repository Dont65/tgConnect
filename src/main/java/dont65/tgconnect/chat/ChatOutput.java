package dont65.tgconnect.chat;

import dont65.tgconnect.lang.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/** Всё, что мод пишет в игровой чат. @author Dont65 */
public final class ChatOutput {
    public static final String PREFIX = "§b[TG]§r ";
    public static final String PICTURE_KEY = "tgconnect_picture";

    private ChatOutput() {}

    public static void line(Component line) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.gui.hud.getChat().addClientSystemMessage(line));
    }

    public static void say(String text) {
        line(Component.literal(PREFIX + text));
    }

    public static void say(Text text, Object... args) {
        say(text.get(args));
    }

    // метка, при наведении на которую всплывает картинка
    public static Component tag(String label, int id, String command) {
        ItemStack carrier = new ItemStack(Items.PAPER);
        carrier.set(DataComponents.ITEM_NAME, Component.literal(label));
        CompoundTag data = new CompoundTag();
        data.putInt(PICTURE_KEY, id);
        carrier.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return Component.literal(label).withStyle(style -> {
            var styled = style.withColor(0x55FFFF).withUnderlined(true)
                .withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(carrier)));
            return command == null ? styled : styled.withClickEvent(new ClickEvent.SuggestCommand(command));
        });
    }

    // по клику команда вписывается в строку чата
    public static void offerChat(String name, long id) {
        String command = "/tg set " + id;
        line(Component.literal(PREFIX + Text.CHAT_OFFER.get(name))
            .append(Component.literal("[" + command + "]").withStyle(style -> style
                .withColor(0x55FF55)
                .withUnderlined(true)
                .withClickEvent(new ClickEvent.SuggestCommand(command))
                .withHoverEvent(new HoverEvent.ShowText(Component.literal(Text.CLICK_TO_INSERT.get()))))));
    }
}
