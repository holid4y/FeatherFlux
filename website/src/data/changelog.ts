/** Server and plugin changes, newest first. Keep it short: what was added, changed and fixed. */
export interface ChangelogEntry {
  version: string;
  /** ISO date (YYYY-MM-DD). */
  date: string;
  added?: string[];
  changed?: string[];
  fixed?: string[];
  /**
   * Short summary for link previews (Discord cuts long descriptions around 350 characters).
   * Built from the lists above when missing.
   */
  summary?: string;
}

export const changelog: ChangelogEntry[] = [
  {
    version: '2.2',
    date: '2026-10-18',
    summary: [
      'FeatherFlux 2.2 (Oct 18): backpack, fishing, loot and brewery',
      '• Backpack in slot 9 that grows with your origin',
      '• Backpack upgrade tree tied to fishing, loot, drinks and discs',
      '• Rare fish and fishing contests',
      '• Per-player structure loot and a brewery',
    ].join('\n'),
    added: [
      'Backpack: everyone gets one, locked to hotbar slot 9. It doesn\'t drop when you die and grows from 9 to 54 slots based on the highest level you ever reached in any origin.',
      'Backpack upgrade tree (sneak + right click, or /mochila arvore): Coletor, Reabastecer, Bolso de Pesca, Saqueador, Adega and Toca-discos. Each one unlocks with your origin level plus something done in another part of the server (fish, loot chests, drinks, discs).',
      'Fishing: over 70 fish with sizes and rarities, baits, a fishing journal and weekly contests with XP and diamonds as prizes (/emf).',
      'Per-player loot chests: dungeon, temple, ship and tavern loot is separate for everyone.',
      'Brewery: beer, wine, mead, cider, vodka and more, brewed in a cauldron, distilled and aged in barrels.',
    ],
    changed: [
      'The site now shows the server version from the changelog instead of an old origins plugin number.',
      'Discs: the server keeps count of how many discs each player made, for the backpack\'s Toca-discos.',
    ],
  },
  {
    version: '2.1',
    date: '2026-10-17',
    summary: [
      'FeatherFlux 2.1 (Oct 17): balance and discs',
      '• Wolf gets Rending Strike at level 5 (bleed)',
      '• Goat: Charge is gone, Headbutt now launches people',
      '• Discs from YouTube, Spotify and SoundCloud links + /disco pegar',
      '• Night skips with half the players asleep',
    ].join('\n'),
    added: [
      'Wolf: new ability Rending Strike, unlocked at level 5. Land a hit while sneaking and the target bleeds for 5 seconds (half a heart per second, ignoring armor). 12 second cooldown.',
      'Discs: you can make them from YouTube, Spotify and SoundCloud links, with /disco <link> or by pasting the link on the /disco enviar page. Spotify links get looked up on YouTube, since Spotify doesn\'t give out the audio. MP4/WEBM videos work as files too.',
      'Discs: /disco pegar <number> (or the [pegar] button in /disco meus) gives you another copy of a disc you made.',
    ],
    changed: [
      'Goat: Charge (a running hit with extra damage and a huge knockback) was removed. Instead, Headbutt (sneak + F) launches whoever is in the blast, and the target hit head on flies further. At level 6, Impact makes the launch stronger.',
      'Skipping the night now only needs half of the online players asleep (it used to be a quarter).',
      'Automatic chat tips now show every 10 minutes (it was every 5).',
      'Discs: the upload page has a link option, and errors tell you why (album link, video too long, private video).',
    ],
    fixed: [
      'Goat: Goat Stomach works again (sneak, right click the air with the item). Since 26.2 the server was ignoring that click. The power text also said the goat couldn\'t eat food, which wasn\'t true.',
      'Red Panda: eating bamboo and eggs while sneaking works again, same reason.',
      'Fox: the no-shield weakness applies again when raising the shield without aiming at a block.',
      'Site: the Discord link now also shows in the grief tutorial and on the features page.',
    ],
  },
  {
    version: '2.0',
    date: '2026-09-25',
    summary: [
      'FeatherFlux 2.0 (Sep 25): server on 26.2',
      '• Minecraft 26.2: sulfur caves, Sulfur Cube, sulfur and cinnabar blocks',
      '• Every plugin updated, world and progress kept',
      '• Custom discs have sound again',
    ].join('\n'),
    added: [
      'The server now runs Minecraft 26.2. That brings sulfur caves, the Sulfur Cube, sulfur and cinnabar blocks and the "Bounce" disc.',
    ],
    changed: [
      'The world was converted to 26.2 without resetting anything: builds, chests, claims, origins, levels and inventories are all as they were.',
      'Every plugin was updated to its 26.2 version, including Geyser (Bedrock), ViaVersion, CoreProtect, LuckPerms, AxGraves, GSit, Skript and Simple Voice Chat.',
      'Dungeons and Taverns updated to its 26.2 version. Dungeon enchantments and already generated structures didn\'t change.',
      'FluxOrigins updated to 1.4.1 for 26.2: the Demon is still immune to magma blocks and area powers still respect PvP being off.',
      'The recommended version to join is now 26.2. Older Java versions still get in, but they see the new blocks and mobs swapped for similar ones.',
    ],
    fixed: [
      'Custom discs play their music and show the right texture again: the server was sending a resource pack that didn\'t exist anymore.',
      'People using the SeeU mod can see far away players again: the server plugin was out of date and ignored the mod.',
      'Extra hearts from progression are no longer lost when you log out and back in.',
    ],
  },
  {
    version: '1.4.0',
    date: '2026-07-05',
    summary: [
      'v1.4.0 (Jul 5): 5 new origins',
      '• Red Panda, Shark, Raccoon, Horse and Skunk',
      '• All with an active ability (sneak + F) and their own progression',
      '• Area abilities now respect claims, pets and named mobs',
      '• Logging out no longer resets ability cooldowns',
    ].join('\n'),
    added: [
      'Five new origins, all with an active ability (sneak + F), progression from level 1 to 10 and their own wiki page. That makes 21.',
      'Red Panda: forest acrobat. Climbs walls like a spider (up to 4 blocks up), eats bamboo and eggs while sneaking and uses Fluffy Tail to heal itself and nearby allies.',
      'Shark: water predator. Swims faster than any other origin, bites harder in water, senses hurt prey with Blood Sense, and Feeding Rush leaves its prey bleeding.',
      'Raccoon: night scavenger. Eats spoiled food just fine, sometimes gets a villager trade for free, digs up small trinkets around the world and vanishes with Sneak Away.',
      'Horse: open field runner. Builds up speed galloping in a straight line, jumps higher and sends enemies flying with Rear Kick.',
      'Skunk: smelly defender. Stink Spray doesn\'t hurt anyone, but it gives Slowness, Weakness and Nausea to whoever gets close, and while sneaking almost no monster notices you.',
    ],
    changed: [
      'Area abilities and hostile effects (Pounce, Headbutt, Dragon\'s Breath, Echolocation, Alpha\'s Howl and the new origins\' ones) now respect GriefPrevention claims and never hit pets or named mobs. The power still goes off, it just skips protected targets.',
      'Players in worlds with PvP off are immune to other origins\' hostile powers.',
      'The plugin got lighter: each passive power runs at its own pace instead of all of them being checked every second.',
      'For staff: /origin debug shows the plugin state, performance counters and integration status; each origin can be turned off in the config, and the new origins\' balance values are configurable.',
    ],
    fixed: [
      'Logging out and back in no longer resets active ability cooldowns, they\'re saved with your progress now.',
      'Switching origins or reloading the plugin in the middle of an ability no longer leaves effects stuck on you, and origin cleanup stopped removing real potion effects.',
      'Eating sketchy food as a Raccoon or Skunk no longer clears combat debuffs from other players.',
      'Player progress files are now saved atomically, so they can\'t get corrupted if the server goes down mid-save.',
    ],
  },
  {
    version: '1.2.6',
    date: '2026-07-02',
    summary: [
      'v1.2.6 (Jul 2):',
      '• Actions blocked by claims no longer give origin XP',
      '• Origins without an active power swap hands normally again',
      '• Abilities and admin commands are safer',
    ].join('\n'),
    changed: [
      'FluxOrigins was rebuilt from the latest code and tested on Paper 26.1.2 with Java 25.',
    ],
    fixed: [
      'Actions cancelled by claims or other plugins no longer trigger powers or count for progression. No more XP from trying to break protected blocks, for example.',
      'Sneak + F is only taken over when the origin actually has an active power. Passive origins can swap hands normally again.',
      'An internal error while activating a power no longer puts the ability on cooldown without doing anything.',
      '/origin addxp now refuses zero or negative values and handles huge amounts without losing the XP you had.',
    ],
  },
  {
    version: '1.2.5',
    date: '2026-07-01',
    summary: [
      'v1.2.5 (Jul 1): new blocking system',
      '• Per-player control over chat, voice, visibility and interactions',
      '• Its own menu with /block',
      '• Blocks go both ways, apply instantly and stay saved',
      '• Works with the main server features',
    ].join('\n'),
    added: [
      'A full blocking and privacy system. /block opens a menu where you pick any player, online or offline; /unblock <player> removes everything you blocked on them.',
      'Each thing can be set on its own: visibility, public chat, private messages, join and quit messages, death messages, TPA, trades, party invites, voice, TAB, sounds, particles, poses, graves and interactions.',
      'Blocks are personal: the player only disappears or stops interacting for whoever blocked them, nobody else is affected.',
    ],
    changed: [
      'Social channels like chat, private messages, voice, TPA, trades and invites are blocked both ways as soon as either player turns the option on.',
      'Visual privacy also covers the model, armor, name, TAB, scoreboard, sounds, particles, graves, poses and other effects from the blocked player.',
      'Added integrations for EssentialsX, Simple Voice Chat, TAB, GSit, InteractionVisualizer, AxGraves, ProtocolLib, claims and containers.',
      'Every change applies right away, no need to close the menu or reconnect. Settings are saved and keep working after you leave or the server restarts.',
    ],
    fixed: [
      'Fixed Simple Voice Chat blocking in proximity and groups: only the blocked pair stops hearing each other, everyone else still gets the audio.',
      'Privacy is restored more reliably on join, respawn and world change, so other plugins can\'t show a blocked player again.',
      'A bunch of performance, safety, saving and stability fixes in how blocks are handled.',
    ],
  },
  {
    version: '1.2.4',
    date: '2026-06-26',
    summary: [
      'v1.2.4 (Jun 26):',
      '• Site and wiki redesigned, with quick search (Ctrl+K)',
      '• Enchantments show up in the world based on their rarity',
      '• Chests, barrels and vaults refill again, even in explored areas',
    ].join('\n'),
    added: [
      'Site and wiki redone from scratch: new look, a sidebar with the wiki index, global search (Ctrl/⌘K) and every page rebuilt (home, wiki, origins, enchantments, features, compatibility and changelog).',
      'Custom enchantments show up in the world based on their rarity: at the enchanting table, from librarians, in generated chests and as treasure (those only from loot, trades or fishing).',
      'Chests, barrels and vaults refill after a while (1 to 4 days), even in areas that were already explored, so you can find the new enchantments in loot without going further every time.',
    ],
    changed: [
      'On the wiki, enchantments are filtered by Minecraft item (sword, bow, pickaxe...) instead of by category, and each one shows which items it goes on.',
    ],
    fixed: [
      'Fixed the quick search (Ctrl/⌘K) results showing as squashed text with no spacing.',
    ],
  },
  {
    version: '1.2.3',
    date: '2026-06-24',
    summary: [
      'v1.2.3 (Jun 24):',
      '• 80+ new enchantments (table, villagers and chests)',
      '• Tab list with health, rank, ping and TPS',
      '• Anti-grief: everything is logged and can be rolled back',
      '• Voice chat groups for everyone',
      '• Claims removed: the world is open',
      '• PvP toggle removed',
      '• VeinMiner only works while sneaking',
      '• Locator Bar turned off',
    ].join('\n'),
    added: [
      'Over 80 new enchantments, found at the enchanting table, from librarians and in generated chests (including ones that refill).',
      'New tab list: shows each player\'s health in hearts, rank, online/staff count, ping and TPS.',
      'Anti-grief: every change to the world is logged now, and staff can roll griefs back.',
      'Regular players can now make and use voice chat groups.',
    ],
    changed: [
      'Claims were removed: the world is open to build anywhere. In exchange, everything is logged and griefs get rolled back.',
      'The PvP toggle was removed, server PvP rules are back to default.',
      'VeinMiner only mines the whole vein while you\'re sneaking (Shift).',
    ],
    fixed: [
      'Turned off the Locator Bar (the player direction bar that showed above the hotbar).',
    ],
  },
  {
    version: '1.2.2',
    date: '2026-06-22',
    changed: [
      'Rabbit and Goat: Spear hits during dashes and charges (Rabbit\'s Disparada, Goat\'s Headbutt and Charge) now deal at most 8 damage (4 hearts). No more Spear + dash combo taking someone out in one hit. Other weapons are unchanged.',
    ],
  },
  {
    version: '1.2.1',
    date: '2026-06-21',
    fixed: [
      'Moth: the "eat fruit and plants" objective only gives XP for plant foods. Meat and drinks (milk, potions, water bottles) don\'t count anymore, which closes an XP farm.',
    ],
  },
  {
    version: '1.2.0',
    date: '2026-06-21',
    added: [
      'Rabbit: active ability Hop Dash (sneak + F): a directional boost with no damage, 7 second cooldown.',
      'Rabbit: no fall damage from falls up to 5 blocks.',
      'Moth: body is 20% smaller (scale attribute).',
      'Moth: glow berries fill twice the hunger and give extra saturation.',
      'Fox: sweet berries fill twice the hunger.',
      'Origin selection: you can\'t move until you pick an origin (you can still look around).',
      'Progression: the progress boss bar now stays on screen and shows up as soon as you pick an origin.',
    ],
    changed: [
      'Moth: healing from artificial light now needs you to be below max health with 7 or more hunger, and it uses up hunger. No more infinite free healing.',
      'Moth: pollination is centered on your block, starting at 1x1 and growing to 3x3 at level 3. XP per pollination cycle went from 2 to 4.',
      'Moth: the "fly near flowers" objective only gives XP while you\'re in the air near flowers.',
      'Fox: full fall damage immunity is now only during Pounce, the passive 40% reduction stays.',
      'Goat: Goat Stomach takes any item except food, tools, weapons and armor (it used to take only blocks).',
      'Rabbit: slower progression (jumping: 2 XP every 40 blocks; harvesting crops: 6; eating carrots: 5).',
      'Progression: every origin\'s objective text was rewritten to use the game\'s own words.',
    ],
    fixed: [
      '/origin reset now clears progression in memory and removes the boss bar. Before, the old progress got written back on the next pick.',
      'Rat: the "dodge projectiles" objective is back in the progression list (a dodge gives 8 XP).',
      'Wolf: Alpha\'s Howl and Night Fangs read the level safely, no more errors when data isn\'t loaded yet.',
    ],
  },
];
