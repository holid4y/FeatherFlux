/**
 * Server features that aren't origins or enchantments: commands and small plugin features
 * (homes, teleports, discs, maps...). The plugin name is just for reference.
 */

import { site } from './site';

export interface FeatureCategory {
  key: string;
  label: string;
  color: string;
}

export const featureCategories: FeatureCategory[] = [
  { key: 'travel', label: 'Homes and travel', color: '#e3b94f' },
  { key: 'protection', label: 'Claims and protection', color: '#f28c5e' },
  { key: 'social', label: 'Comfort and social', color: '#5fd3e0' },
  { key: 'world', label: 'World and gathering', color: '#6ee787' },
  { key: 'creative', label: 'Building and media', color: '#c9a0ff' },
];

export interface Feature {
  slug: string;
  name: string;
  category: string;
  /** Main command(s), if any. */
  command?: string;
  desc: string;
  /** Short note (permission, detail). */
  note?: string;
  /** Plugin it comes from. */
  plugin?: string;
  /** Related tutorial, if there is one. */
  tutorial?: string;
  /** External link (Discord, for example). */
  link?: { label: string; url: string };
}

export const features: Feature[] = [
  {
    slug: 'home',
    name: 'Set and use homes',
    category: 'travel',
    command: '/sethome · /home',
    desc: 'Your own return points for bases, builds and anywhere else you care about.',
    plugin: 'EssentialsX',
    tutorial: 'homes',
  },
  {
    slug: 'tpa',
    name: 'TPA with other players',
    category: 'travel',
    command: '/tpa <nick> · /tpaccept',
    desc: 'Teleport requests with confirmation, to go to someone or bring them to you.',
    plugin: 'EssentialsX',
    tutorial: 'teleport',
  },
  {
    slug: 'waystones',
    name: 'Travel faster across the map',
    category: 'travel',
    desc: 'Make a waystone with a lodestone on smooth stone, then use a compass to travel between the ones you found.',
    note: 'Up to 3 waystones per player. Free travel, 5 second warmup and 30 second cooldown.',
    plugin: 'WaystoneWarps',
    tutorial: 'waystones',
  },

  {
    slug: 'claims',
    name: 'Protect your builds with claims',
    category: 'protection',
    command: '/trust · /untrust · /trustlist · /abandonclaim',
    desc: 'Claims stop anyone without permission from changing things, and you can trust people you know.',
    note: 'Inspect with a stick, create claims with a golden shovel.',
    plugin: 'GriefPrevention',
    tutorial: 'claims',
  },
  {
    slug: 'antigrief',
    name: 'Grief logging and rollback',
    category: 'protection',
    desc: 'History of blocks, containers, explosions and other changes, so griefs can be looked into and undone.',
    note: 'Staff take reports on Discord.',
    link: { label: 'Server Discord', url: site.discord },
    plugin: 'CoreProtect',
    tutorial: 'grief',
  },

  {
    slug: 'sit',
    name: 'Sit, lay down and chill',
    category: 'social',
    command: '/sit · /lay · /spin',
    desc: 'Poses for sitting, laying down, spinning and crawling pretty much anywhere.',
    plugin: 'GSit',
    tutorial: 'poses',
  },
  {
    slug: 'voicechat',
    name: 'Simple Voice Chat',
    category: 'social',
    desc: 'Proximity voice and private groups through Simple Voice Chat.',
    note: 'Needs the Simple Voice Chat mod on Java.',
    plugin: 'Simple Voice Chat',
    tutorial: 'voice',
  },

  {
    slug: 'graves',
    name: 'Get your items back from graves',
    category: 'world',
    desc: 'AxGraves makes a grave with your items and XP where you died. It doesn\'t despawn, it stays there until you come get it.',
    plugin: 'AxGraves',
    tutorial: 'graves',
  },
  {
    slug: 'treefeller',
    name: 'Chop whole trees',
    category: 'world',
    desc: 'Breaks the trunk and every connected log of a tree in one go.',
    plugin: 'TreeFeller',
    tutorial: 'gathering',
  },
  {
    slug: 'veinminer',
    name: 'Mine whole veins',
    category: 'world',
    desc: 'Mines every connected ore in a vein with the right tool. With the keybind addon on your client it works on any block: stone, dirt, sand, wood and whatever else is connected.',
    note: 'Without the addon it only works on ores. Up to 100 blocks per vein, sneaking, with the right tool.',
    plugin: 'VeinMiner',
    tutorial: 'gathering',
  },
  {
    slug: 'sleeper',
    name: 'Skip the night without waiting for everyone',
    category: 'world',
    desc: 'Night turns into day once 25% of the online players are sleeping.',
    plugin: 'Sleeper',
  },

  {
    slug: 'imageframe',
    name: 'Put images from the internet on maps',
    category: 'creative',
    command: '/imageframe create <name> <link>',
    desc: 'Turns images from the internet into maps you can show in item frames.',
    note: 'Creating them needs a permission.',
    plugin: 'ImageFrame',
    tutorial: 'images',
  },
  {
    slug: 'customdiscs',
    name: 'Custom music discs',
    category: 'creative',
    command: '/disco <link> · /disco enviar · /disco meus · /disco pegar <nº>',
    desc: 'Anyone can make discs from YouTube, Spotify, SoundCloud or an audio file. They play in any jukebox and everyone hears them, since the sound comes in the server resource pack.',
    note: 'Up to 5 discs a week per player. You can get another copy of the discs you made.',
    plugin: 'FeatherDiscos',
    tutorial: 'discs',
  },
  {
    slug: 'mochila',
    name: 'Backpack in the last slot',
    category: 'world',
    command: '/mochila · /mochila arvore',
    desc: 'Everyone has a backpack locked in hotbar slot 9. It doesn\'t drop when you die and it grows as you level up in any origin (from 9 up to 54 slots).',
    note: 'Sneak + right click opens the upgrade tree: Coletor, Reabastecer, Bolso de Pesca, Saqueador, Adega and Toca-discos.',
    plugin: 'Expendable Backpacks (FeatherFlux)',
    tutorial: 'backpack',
  },
  {
    slug: 'pesca',
    name: 'Fishing with rare fish and contests',
    category: 'world',
    command: '/emf · /emf shop · /emf journal · /emf top',
    desc: 'Over 70 fish in five rarities, baits you find while fishing and a journal with everything you caught. There\'s a fishing contest every week with XP and diamonds as prizes.',
    note: 'Contests: Mon to Fri at 2pm and 8pm (biggest fish), Saturday and Sunday at 4pm and 9pm. Needs at least 2 people online.',
    plugin: 'EvenMoreFish',
    tutorial: 'fishing',
  },
  {
    slug: 'loot',
    name: 'Loot chests for every player',
    category: 'world',
    desc: 'Chests, barrels and minecarts in structures (dungeons, temples, ships, taverns) keep separate loot for each player. Got there late? Your loot is still there.',
    note: 'Loot chests can\'t be broken. Sneak-clicking opens the normal chest, which is empty, so you can still place blocks against it.',
    plugin: 'Lootin',
    tutorial: 'loot',
  },
  {
    slug: 'cervejaria',
    name: 'Brewery',
    category: 'creative',
    desc: 'Beer, wine, mead, cider, vodka and more, brewed in a cauldron, distilled and aged in barrels. The better you make it, the better the drink. Drink too much and you get dizzy.',
    note: 'Regular Minecraft barrels work for aging (up to 6 drinks per barrel).',
    plugin: 'BreweryX',
    tutorial: 'brewing',
  },
  {
    slug: 'dynamiclight',
    name: 'Dynamic lights',
    category: 'creative',
    desc: 'Light-emitting items (torches, lanterns, glowstone...) light up the area around you when you hold them.',
    plugin: 'DynamicLight',
  },

  // Kept last so the existing feature codes don't shift.
  {
    slug: 'blocker',
    name: 'Block players and choose what you see',
    category: 'social',
    command: '/block · /unblock <player>',
    desc: 'Per-player control over chat, voice, TPA, visibility, sounds, particles and other interactions.',
    note: 'Changes apply right away and stay saved.',
    plugin: 'UniversalBlock',
    tutorial: 'blocking',
  },
];

export const featureCount = features.length;

/** Stable reference code: FF-FTR-001 … */
export function featureCode(f: Feature): string {
  return `FF-FTR-${String(features.indexOf(f) + 1).padStart(3, '0')}`;
}
