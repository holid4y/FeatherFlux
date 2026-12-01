![FeatherFlux](https://i.postimg.cc/T3C8mNhm/Glowing-Golden-Feather-on-Grid.png)

# FeatherFlux

These are the plugins I made for FeatherFlux, a small Minecraft server I run for my friends.
I'm putting them in one place so it's easier to keep track of them, and in case they're useful
to someone else.

They're built for Paper 26.2 and Java 25. Most in-game text is in Portuguese, since that's what we
speak on the server.

| Folder | What it is |
|---|---|
| [`fluxorigins`](fluxorigins) | Origins as a plain Paper plugin. 21 creatures with their own powers, weaknesses and levels, no client mod needed. |
| [`featherdiscos`](featherdiscos) | Players make their own music discs from a link or an audio file, with a weekly limit. |
| [`universalblock`](universalblock) | Lets each player choose what they want to hide about someone else: chat, voice, visibility, TPA and so on. |
| [`expendable-backpacks`](expendable-backpacks) | My fork of Expendable Backpacks, with a personal backpack that grows with your origin level. |
| [`website`](website) | The server site and wiki (Astro). Addresses are placeholders, change `src/data/site.ts` to use it for your own server. |

More details are in the [wiki](../../wiki).

## Building

Each plugin builds on its own:

```bash
cd fluxorigins
./gradlew build
```

The jar ends up in `build/libs/`. For the site, run `npm ci && npm run build` inside `website`.

## Credits

- The idea of origins comes from the [Origins](https://github.com/apace100/origins-fabric) mod by Apace100. FluxOrigins doesn't use any of its code, it's a separate take on the idea for Paper.
- Expendable Backpacks was made by [Shweit](https://github.com/Shweit/Expendable-Backpacks). My changes sit on top of it and the folder keeps its GPL-3.0 license.
- FeatherDiscos depends on [Jukebox Extended Reborn](https://modrinth.com/plugin/jukebox-extended-reborn) and [packetevents](https://github.com/retrooper/packetevents), and talks to [Geyser](https://geysermc.org) for Bedrock players.
- UniversalBlock hooks into a bunch of plugins when they're installed, like ProtocolLib, Simple Voice Chat, TAB, GSit and GriefPrevention.

## License

GPL-3.0, see [LICENSE](LICENSE).
