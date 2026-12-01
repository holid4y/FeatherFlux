import { site } from './site';

export interface TutorialCategory {
  key: string;
  label: string;
  color: string;
}

export interface Tutorial {
  slug: string;
  title: string;
  category: string;
  summary: string;
  steps: string[];
  commands?: string[];
  note?: string;
  video?: {
    id: string;
    start: number;
    time: string;
    title: string;
    url: string;
  };
  links?: {
    label: string;
    url: string;
    /** Button icon (defaults to download). */
    icon?: string;
  }[];
}

export const tutorialCategories: TutorialCategory[] = [
  { key: 'start', label: 'Getting started', color: '#e3b94f' },
  { key: 'travel', label: 'Homes and travel', color: '#7bb0ff' },
  { key: 'protection', label: 'Protection and privacy', color: '#f28c5e' },
  { key: 'social', label: 'Comfort and social', color: '#5fd3e0' },
  { key: 'world', label: 'World and building', color: '#6ee787' },
];

export const tutorials: Tutorial[] = [
  {
    slug: 'joining',
    title: 'How to join the server',
    category: 'start',
    summary: 'Which address to use on Java or Bedrock.',
    steps: [
      `On Java, open Multiplayer and add ${site.connect.java.main}.`,
      `If that one doesn't answer, try ${site.connect.java.secondary}.`,
      `On Bedrock, add ${site.connect.bedrock.ip} with port ${site.connect.bedrock.port}.`,
      'When the game asks, accept the server resource pack so you get the textures and models.',
    ],
    note: 'Java and Bedrock players share the same world. A few things work a bit differently on each edition.',
  },
  {
    slug: 'origin',
    title: 'Pick and level up your origin',
    category: 'start',
    summary: 'Your origin decides your powers, your weaknesses and your own progression.',
    steps: [
      'The first time you join, the origin menu opens by itself.',
      'Read the powers and weaknesses before picking. You can\'t walk until you choose one.',
      'Play the way your origin likes to earn origin XP.',
      'The bar on screen shows your progress, and the wiki says what each level unlocks.',
      'If your origin has an active power, sneak and press F to use it.',
    ],
    note: 'Origin XP is separate from regular Minecraft XP.',
  },
  {
    slug: 'homes',
    title: 'Set and use homes',
    category: 'travel',
    summary: 'Save your base and other places so you can go back whenever you want.',
    steps: [
      'Go to the place you want to save and use /sethome name.',
      'To go back, use /home name.',
      'Forgot the names? /homes lists them.',
      'To remove one, use /delhome name.',
    ],
    commands: ['/sethome <name>', '/home <name>', '/homes', '/delhome <name>'],
  },
  {
    slug: 'teleport',
    title: 'TPA with other players',
    category: 'travel',
    summary: 'Send a request to go to someone or to bring them to you.',
    steps: [
      'Use /tpa player to go to someone.',
      'They can /tpaccept to accept or /tpdeny to refuse.',
      'To bring someone to you, use /tpahere player.',
      'Wait for them to accept before moving on.',
    ],
    commands: ['/tpa <player>', '/tpahere <player>', '/tpaccept', '/tpdeny'],
  },
  {
    slug: 'waystones',
    title: 'Make and use waystones',
    category: 'travel',
    summary: 'Build travel points with a lodestone and teleport between the ones you found.',
    steps: [
      'To make yours, place a lodestone on top of a smooth stone block and right click it to name it.',
      'The waystone menu lets you rename it, change the icon, move it and choose who can use it: just you, friends or everyone.',
      'Found someone else\'s waystone? Click it to discover it, the particles change color.',
      'To travel, hold a compass and right click: pick where to go and stand still during the 5 second warmup.',
      'After traveling, wait 30 seconds before using another waystone.',
    ],
    note: 'Travel is free and each player can make up to three waystones. A hologram shows each one\'s name.',
  },
  {
    slug: 'claims',
    title: 'Make and manage claims',
    category: 'protection',
    summary: 'Protect your build with a claim and choose who can touch it.',
    steps: [
      'In the overworld, grab a golden shovel.',
      'Right click two opposite corners of the area you want to claim.',
      'Use a stick to see a claim\'s borders and owner.',
      'Inside your claim, /trust player gives access and /untrust player takes it away.',
      '/trustlist shows who has access. To delete the claim, use /abandonclaim.',
    ],
    commands: ['/trust <player>', '/untrust <player>', '/trustlist', '/abandonclaim'],
    note: 'You start with 100 claim blocks and get 200 more for every hour you play.',
    video: {
      id: 'dfI62Dz1S64',
      start: 14,
      time: '0:14',
      title: 'Protecting your land with GriefPrevention',
      url: 'https://youtu.be/dfI62Dz1S64?t=14',
    },
  },
  {
    slug: 'grief',
    title: 'What to do if your build gets griefed',
    category: 'protection',
    summary: 'CoreProtect logs changes to the world so staff can see what happened and restore your build.',
    steps: [
      'Write down the coordinates and, if you know it, roughly when it happened.',
      'Try not to rebuild or remove blocks before it\'s looked at, it keeps the history easier to read.',
      'Send the coordinates and a short explanation on the server Discord (button below).',
      'Wait for staff to get back to you. They check CoreProtect, find the changes and roll back what\'s needed.',
    ],
    note: 'CoreProtect logs broken blocks, opened containers, explosions and other changes to the world.',
    links: [{ label: 'Join the server Discord', url: site.discord, icon: 'discord' }],
  },
  {
    slug: 'blocking',
    title: 'Using the Blocker',
    category: 'protection',
    summary: 'Choose what you want to block from each player without affecting anyone else.',
    steps: [
      'Open the menu with /block.',
      'Pick any player who has ever joined.',
      'Turn on what you want to block: chat, voice, TPA, visibility, sounds, particles and more.',
      'It applies right away and stays saved after you log off.',
      'To clear everything for someone, use /unblock player.',
    ],
    commands: ['/block', '/block <player>', '/unblock <player>'],
    note: 'For the social channels the block goes both ways as soon as either player turns it on.',
  },
  {
    slug: 'voice',
    title: 'Set up Simple Voice Chat',
    category: 'social',
    summary: 'Talk to whoever is nearby or make a private group with your friends.',
    steps: [
      'Install the Simple Voice Chat version that matches your Minecraft.',
      'On the server, press V to open the mod menu.',
      'Pick your microphone, set the volumes and choose your push to talk key.',
      'From the same menu you can make or join a group to talk from any distance.',
    ],
    note: 'Bedrock uses a separate voice setup.',
    video: {
      id: 'WB9ke5rAULs',
      start: 305,
      time: '5:05',
      title: 'Setting up Simple Voice Chat',
      url: 'https://youtu.be/WB9ke5rAULs?t=305',
    },
    links: [
      {
        label: 'Get Simple Voice Chat on Modrinth',
        url: 'https://modrinth.com/plugin/simple-voice-chat/versions',
      },
    ],
  },
  {
    slug: 'poses',
    title: 'GSit poses',
    category: 'social',
    summary: 'Sit, lay down, spin or crawl, for screenshots or just hanging out.',
    steps: [
      'To sit where you are, use /sit.',
      'To lay down, use /lay. To spin, use /spin.',
      '/crawl turns crawling on and off.',
      'To get out of a pose, move or run the command again.',
    ],
    commands: ['/sit', '/lay', '/spin', '/crawl'],
  },
  {
    slug: 'graves',
    title: 'Get your items back with AxGraves',
    category: 'world',
    summary: 'When you die, AxGraves makes a grave with your items and XP.',
    steps: [
      'After you die, the chat tells you where your grave is.',
      'No rush, the grave waits there with no time limit.',
      'Open it normally, or sneak and right click to take everything at once.',
      'Once it\'s empty the grave goes away on its own.',
    ],
    note: 'Graves don\'t expire and they survive server restarts.',
  },
  {
    slug: 'gathering',
    title: 'TreeFeller and VeinMiner',
    category: 'world',
    summary: 'Take down whole trees and ore veins without breaking every block by hand.',
    steps: [
      'For TreeFeller, sneak and break the trunk with an axe.',
      'For VeinMiner, sneak and break an ore with the right tool.',
      'Make sure you have inventory space and enough durability first.',
      'Optional: install the keybind addon on your client to preview the vein and vein mine any block, not only ores.',
    ],
    note: 'Both only kick in while you\'re sneaking. The addon is optional and only exists for Java on Fabric, NeoForge or Quilt. Without it VeinMiner still works on ores, Bedrock included.',
    links: [
      {
        label: 'Get the keybind addon (optional)',
        url: 'https://modrinth.com/mod/veinminer-client',
      },
    ],
  },
  {
    slug: 'discs',
    title: 'Make your own music discs',
    category: 'world',
    summary: 'Turn a song from YouTube, Spotify, SoundCloud or your own file into a disc that plays in any jukebox.',
    steps: [
      'From a link: /disco <link>, optionally with a name after it. Like /disco https://youtu.be/... My song.',
      'From a file (MP3, WAV, OGG, FLAC, M4A or an MP4 video): use /disco enviar and click the link in chat. On that page you can also paste a link and pick the disc color.',
      'Wait for the message in chat, the disc goes straight to your inventory. If it\'s full, make some room and use /disco receber.',
      'Lost the disc or want another copy? /disco meus and click [pegar], or /disco pegar <number>.',
      'Put it in a jukebox. The game\'s background music pauses near it while the disc plays.',
    ],
    commands: ['/disco <link> [name]', '/disco enviar', '/disco meus', '/disco pegar <nº>', '/disco cota'],
    note: 'Everyone can make up to 5 discs a week (resets Monday at midnight). Failed attempts don\'t count. Spotify links get looked up on YouTube since Spotify doesn\'t let you download the audio. Songs up to 8 minutes.',
  },
  {
    slug: 'backpack',
    title: 'The backpack and its upgrade tree',
    category: 'world',
    summary: 'The backpack is locked to the last hotbar slot and grows with your origin.',
    steps: [
      'It\'s already in slot 9 when you join. You can\'t drop it, put it in a chest or lose it: if you die it comes back with everything inside.',
      'Right click with it in your hand to open it, or use /mochila.',
      'Its size comes from the highest level you ever reached in any origin: level 1 has 9 slots, 3 has 18, 5 has 27, 7 has 36, 9 has 45 and 10 has 54. Switching origins never makes it smaller.',
      'Sneak + right click (or /mochila arvore) opens the upgrade tree. Each upgrade shows what\'s missing to unlock it, and you can turn unlocked ones on and off there.',
      'Coletor (origin level 2): when your inventory is full, what you pick up goes into the backpack. Reabastecer (level 4, after Coletor): when a hotbar stack runs out, the backpack refills it.',
      'Bolso de Pesca (level 3 + 15 EvenMoreFish fish): fish go straight into the backpack. Saqueador (level 3 + 10 loot chests): open a loot chest with the backpack in your hand and all the loot goes into it.',
      'Adega (level 5 + 5 brewery drinks): drinks in the backpack slowly age while you play. Toca-discos (level 2 + 1 disc made with /disco): /mochila tocar plays a disc from the backpack and the sound follows you. /mochila parar stops it.',
    ],
    commands: ['/mochila', '/mochila arvore', '/mochila tocar', '/mochila parar'],
    note: 'Shulker boxes don\'t go in the backpack. It works the same on Bedrock.',
  },
  {
    slug: 'fishing',
    title: 'Rare fish and fishing contests',
    category: 'world',
    summary: 'Any rod catches the server\'s fish, each with its own size and rarity.',
    steps: [
      'Fish like normal. You get common, rare, epic and legendary fish, and some junk.',
      '/emf opens the menu. /emf journal shows the fish you caught and /emf top shows the contest ranking.',
      'You also find baits while fishing. Use /emf applybaits with the rod and the baits in your inventory to put them on.',
      'To sell fish, use /emf shop or /emf sellall.',
      'In contests whoever catches the biggest fish, or the most fish, wins. The top 3 get XP and diamonds.',
    ],
    commands: ['/emf', '/emf journal', '/emf top', '/emf shop', '/emf applybaits'],
    note: 'Contests: Monday to Friday at 2pm and 8pm, Saturday and Sunday at 4pm and 9pm, with at least 2 people online. Fishing in the same spot for too long stops giving fish.',
  },
  {
    slug: 'loot',
    title: 'Structure loot chests',
    category: 'world',
    summary: 'Structure loot is separate for each player, so nobody misses out.',
    steps: [
      'Open the chest like normal. The title turns gold ("Baú de loot") and what\'s inside is yours alone.',
      'Whatever you leave in there is still there when you come back.',
      'These chests can\'t be broken and you can\'t put items in them.',
      'If you need to place a block against the chest, sneak: that opens the regular chest, which is empty.',
    ],
    note: 'With the Saqueador upgrade, opening the chest with the backpack in your hand sends all the loot into it.',
  },
  {
    slug: 'brewing',
    title: 'Making drinks in the brewery',
    category: 'world',
    summary: 'Drinks are cooked in a heated cauldron, then distilled or aged.',
    steps: [
      'Put a water cauldron on top of fire, lava or a campfire.',
      'Click the cauldron with the ingredients and wait for the recipe\'s time. A clock on the cauldron shows how long it\'s been cooking.',
      'Take the drink out with glass bottles.',
      'Some drinks get distilled in a brewing stand with glowstone dust, others age in a barrel. A regular Minecraft barrel works (up to 6 drinks) and each year of aging takes 20 minutes.',
      'Easy recipes to start with: wheat beer (3 wheat, 8 minutes, 2 years in a birch barrel), cider (14 apples, 7 minutes, 3 years), mead (6 sugar cane, 3 minutes, 4 years in an oak barrel) and vodka (10 potatoes, 15 minutes, distill 3 times).',
    ],
    note: 'Wrong time or ingredient? The drink comes out worse or ruined, and its name hints at what went wrong. Drinking a lot makes your screen wobbly and your chat slurred.',
  },
  {
    slug: 'images',
    title: 'Images with ImageFrame',
    category: 'world',
    summary: 'Turn an image from the internet into maps and hang it on a wall with item frames.',
    steps: [
      'Get the direct link to the image you want.',
      'Make the maps with /imageframe create name link.',
      'Wait for ImageFrame to finish and hand you the item.',
      'Put item frames on the wall and use the item to place the image.',
    ],
    commands: ['/imageframe create <name> <link>'],
    note: 'Making images needs a permission. Ask staff if the command isn\'t available to you.',
    video: {
      id: 'OHRmLzg7hWA',
      start: 24,
      time: '0:24',
      title: 'Making maps with ImageFrame',
      url: 'https://youtu.be/OHRmLzg7hWA?t=24',
    },
  },
];

export const tutorialCount = tutorials.length;

export function tutorialCode(tutorial: Tutorial): string {
  return `FF-TUT-${String(tutorials.indexOf(tutorial) + 1).padStart(3, '0')}`;
}
