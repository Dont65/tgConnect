# tgConnect

Read and answer a Telegram chat without leaving Minecraft. Client-side Fabric mod.

[Русская версия ниже](#по-русски)

## Features

- Incoming messages appear in the game chat
- Send messages and reply to the last one
- Hover over a tag to preview photos, GIFs and static stickers
- Built-in photo viewer
- Send your latest screenshot (with confirmation)
- English and Russian interface

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API
- Java 25

## Setup

1. Create a bot with @BotFather and enable Business Mode for it.
2. Connect the bot to your account in Telegram's business/chat automation settings and allow it to reply.
3. In game: `/tg token <your token>`
4. Get a message in the chat you want, then click the suggested `/tg set <id>` command.

## Commands

| Command | Action |
|---|---|
| `/tg m <text>` | Send a message |
| `/tg r <text>` | Reply to the last message |
| `/tg p` | Open photos (double Shift closes the viewer) |
| `/tg s` | Send the latest screenshot (type twice) |
| `/tg set <id>` | Choose a chat (`0` to search again) |
| `/tg l en\|ru` | Change language |
| `/tg test` | Show a test picture |

## Privacy and security

- The mod connects to `api.telegram.org`. Your messages and the screenshots you choose to send are uploaded to Telegram.
- The bot token and chat ID are stored **unencrypted** in `config/tgconnect.json`. The token may also remain in your command history. Never share these.
- Messages are visible on screen, so be careful when streaming.

## Building

```
./gradlew build
```

On Windows use `gradlew.bat build`. The jar appears in `build/libs/`.

## По-русски

Мод позволяет читать чат Telegram и отвечать в нём прямо из Minecraft.

1. Создайте бота в @BotFather и включите ему Business Mode.
2. Подключите бота к аккаунту в настройках автоматизации чатов Telegram и разрешите отвечать.
3. В игре: `/tg token <токен>`
4. Дождитесь сообщения из нужного чата и нажмите на предложенную команду `/tg set <id>`.

Язык переключается командой `/tg l ru` или `/tg l en`. Токен хранится в `config/tgconnect.json` без шифрования, никому его не показывайте.

## Credits

- Author: Dont65
- Tooltip picture technique from Show & Tell (CC0)
- Bundles [TwelveMonkeys ImageIO](https://github.com/haraldk/TwelveMonkeys) and [JCodec](https://github.com/jcodec/jcodec), see `licenses/`

tgConnect is not affiliated with Telegram.

## AI usage

The original code was written by the author, with AI help in fixing errors. Claude (Anthropic) then split it into separate classes, added the English/Russian localization, renamed the mod and wrote this README.

## License

[GPL-3.0](LICENSE)
