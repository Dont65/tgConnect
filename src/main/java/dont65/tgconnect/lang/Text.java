package dont65.tgconnect.lang;

/**
 * Все надписи мода на двух языках. Свой переключатель, а не язык игры,
 * чтобы /tg language работал независимо от настроек Minecraft.
 *
 * @author Dont65
 */
public enum Text {
    HELP_MESSAGE("/tg m <текст> — написать", "/tg m <text> — send a message"),
    HELP_REPLY("/tg r <текст> — ответить на последнее сообщение", "/tg r <text> — reply to the last message"),
    HELP_PHOTO("/tg p — фото (или наведите на метку в чате)", "/tg p — photos (or hover over the tag in chat)"),
    HELP_SCREENSHOT("/tg s — отправить последний скриншот (ввести дважды)", "/tg s — send the latest screenshot (type twice)"),
    HELP_SET("/tg set <id> — выбрать чат (0 — искать заново)", "/tg set <id> — choose a chat (0 — search again)"),
    HELP_TOKEN("/tg token <токен>, /tg test", "/tg token <token>, /tg test"),
    HELP_LANGUAGE("/tg language en|ru (или /tg l) — язык", "/tg language en|ru (or /tg l) — language"),
    LANGUAGE_CURRENT("Язык: русский. Сменить: /tg l en", "Language: English. Change: /tg l ru"),
    LANGUAGE_CHANGED("Язык переключён на русский.", "Language switched to English."),

    NOTHING_TO_REPLY("Пока не на что отвечать.", "There is nothing to reply to yet."),
    NO_PHOTOS("Фото ещё не было.", "No photos yet."),
    PHOTO_GONE("Этого снимка уже нет в истории.", "That picture is no longer in the history."),
    WAITING("Жду сообщений. Напишите мне из нужного чата.", "Waiting for messages. Write to me from the chat you want."),
    CHAT_UNKNOWN("Сначала пусть придёт сообщение из этого чата.", "A message from that chat has to arrive first."),
    CHAT_SELECTED("Чат выбран.", "Chat selected."),
    CHAT_NOT_SELECTED("Чат не выбран: /tg set 0", "No chat selected: /tg set 0"),
    CHAT_OFFER("Сообщение из чата «%s». Выбрать его: ", "Message from the chat “%s”. Select it: "),
    CLICK_TO_INSERT("Нажмите, чтобы вписать в чат", "Click to put it in the chat box"),
    NOT_A_TOKEN("Это не похоже на токен бота.", "That does not look like a bot token."),
    TOKEN_REJECTED("Токен не принят, оставляю старый.", "Token rejected, keeping the old one."),
    TOKEN_SAVED("Токен сохранён. Напишите мне из нужного чата.", "Token saved. Write to me from the chat you want."),

    YOU("Вы", "You"),
    PARTNER("Собеседник", "Contact"),
    SENT("Вы: %s", "You: %s"),
    SENT_REPLY("Вы в ответ на \"%s\": %s", "You, replying to \"%s\": %s"),
    IN_REPLY_TO(" в ответ на \"%s\"", " replying to \"%s\""),
    NOT_SENT("Не отправлено: %s", "Not sent: %s"),
    ERROR("ошибка", "error"),

    TAG_PHOTO("[фото]", "[photo]"),
    TAG_STICKER("[стикер]", "[sticker]"),
    TAG_STICKER_EMOJI("[стикер %s]", "[sticker %s]"),
    TAG_VOICE("[голосовое]", "[voice]"),
    TAG_GIF("[гифка]", "[GIF]"),
    TAG_VIDEO("[видео]", "[video]"),
    TAG_ATTACHMENT("[вложение]", "[attachment]"),
    TAG_OTHER("[другое вложение]", "[other attachment]"),

    TEST("Проверка", "Test"),
    SCREENSHOT("Скриншот", "Screenshot"),
    NO_SCREENSHOTS("Скриншотов пока нет.", "No screenshots yet."),
    AGE_NOW("меньше минуты", "less than a minute"),
    AGE_MINUTES("%d мин", "%d min"),
    AGE_HOURS("%d ч", "%d h"),
    AGE_DAYS("%d дн", "%d d"),
    TAKEN_AGO(" (сделан %s назад)", " (taken %s ago)"),
    CONFIRM_SCREENSHOT("§eВы уверены? Для подтверждения повторите команду /tg s в течение 10 секунд.",
        "§eAre you sure? Repeat /tg s within 10 seconds to confirm."),
    SENDING_SCREENSHOT("Отправляю скриншот...", "Sending the screenshot..."),
    SCREENSHOT_SENT("Скриншот отправлен.", "Screenshot sent."),
    PREVIEW_FAILED("Не удалось показать превью: %s", "Could not show the preview: %s"),
    LOAD_FAILED("Не удалось загрузить картинку: %s", "Could not load the picture: %s"),
    RENDER_FAILED("Ошибка отрисовки: %s", "Rendering error: %s"),
    PICTURE_FAILED("Ошибка картинки: %s", "Picture error: %s"),

    VIEWER_TITLE("Фото из Telegram", "Photos from Telegram"),
    VIEWER_HINT("← → или колесо — листать  •  двойной Shift — закрыть", "← → or wheel — browse  •  double Shift — close");

    private static volatile Language language = Language.RU;

    private final String ru, en;

    Text(String ru, String en) {
        this.ru = ru;
        this.en = en;
    }

    public static void setLanguage(Language value) {
        language = value;
    }

    public String get(Object... args) {
        String s = language == Language.EN ? en : ru;
        return args.length == 0 ? s : String.format(s, args);
    }
}
