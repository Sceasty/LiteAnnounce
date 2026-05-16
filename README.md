# LiteAnnounce

Advanced open-source announcement plugin for Paper servers.

## Developer

- sceasty

## Features

- Automatic scheduled announcements
- Sequential, random, and weighted random announcement modes
- Chat, title, actionbar, bossbar, and sound support
- Animated bossbar progress
- MiniMessage, legacy color, and hex color support
- Hover and click actions for chat announcements
- Permission, world, online count, day, date, exact time, and time range targeting
- PlaceholderAPI soft support
- Player announcement toggle
- Manager GUI with pagination
- Announcement statistics and broadcast logs
- Public API and cancellable announcement event
- Config versioning and basic auto-update support

## Commands

- `/liteannounce help`
- `/liteannounce reload`
- `/liteannounce gui`
- `/liteannounce list`
- `/liteannounce info <id>`
- `/liteannounce preview <id>`
- `/liteannounce announce <id>`
- `/liteannounce toggle <id>`
- `/liteannounce settings toggle`
- `/liteannounce broadcast <chat/title/actionbar/bossbar> <message>`
- `/liteannounce scheduler <start/stop>`

Alias: `/la`

## Build

```bash
mvn clean package
```

The compiled jar will be generated in `target/LiteAnnounce-1.0.0.jar`.
