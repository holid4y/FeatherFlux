/**
 * What works with the server on the client side, for people who want to put together their own
 * modpack. Client-only mods just work; a few are supported on purpose with a server-side plugin.
 */

export interface CompatCategory {
  key: string;
  label: string;
  color: string;
}

export const compatCategories: CompatCategory[] = [
  { key: 'supported', label: 'Mods the server supports', color: '#6ee787' },
  { key: 'access', label: 'Editions and versions', color: '#7bb0ff' },
  { key: 'general', label: 'Other mods and the resource pack', color: '#c9a0ff' },
];

/** Color of the status badge. */
export type CompatTone = 'ok' | 'rec' | 'info';

export interface CompatItem {
  slug: string;
  name: string;
  category: string;
  /** Short badge: "Supported", "Recommended", "No mod"... */
  status: string;
  tone: CompatTone;
  desc: string;
  /** Short note (plugin, detail). */
  note?: string;
  /** Related tutorial, if there is one. */
  tutorial?: string;
}

export const compatItems: CompatItem[] = [
  {
    slug: 'cpm',
    name: 'Customizable Player Models (CPM)',
    category: 'supported',
    status: 'Supported',
    tone: 'ok',
    desc: 'Custom player models that the server knows about, so other players see them too.',
    note: 'Plugin: CustomPlayerModels (Paper).',
  },
  {
    slug: 'veinminer-client',
    name: 'VeinMiner keybind addon (optional)',
    category: 'supported',
    status: 'Optional',
    tone: 'info',
    desc: 'VeinMiner runs on the server and works for everyone without installing anything. The keybind addon is just an extra on your side: it previews the vein before you break it, and with it vein mining works on any block, not only ores.',
    note: 'Optional, Java only, on Fabric, NeoForge or Quilt. Without it you still vein mine ores normally, Bedrock included.',
    tutorial: 'gathering',
  },
  {
    slug: 'voxy',
    name: 'Voxy',
    category: 'supported',
    status: 'Supported',
    tone: 'ok',
    desc: 'Pushes render distance way out with LODs. The server sends Voxy the data it needs.',
    note: 'Plugin: Voxy Server Side.',
  },
  {
    slug: 'voicechat',
    name: 'Simple Voice Chat',
    category: 'supported',
    status: 'Recommended',
    tone: 'rec',
    desc: 'Proximity voice chat and private groups.',
    note: 'Voice on Bedrock is handled separately.',
    tutorial: 'voice',
  },

  {
    slug: 'bedrock',
    name: 'Bedrock (phone and console)',
    category: 'access',
    status: 'No mod',
    tone: 'info',
    desc: 'Bedrock players join the same world through Geyser, no mod needed.',
    note: 'Geyser + Floodgate.',
    tutorial: 'joining',
  },
  {
    slug: 'versions',
    name: 'Older Minecraft versions',
    category: 'access',
    status: 'Works',
    tone: 'ok',
    desc: 'The server runs 26.2, which is the version I recommend. Older Java versions can join too, but newer blocks and mobs show up as something similar.',
    note: 'ViaVersion + ViaBackwards.',
  },

  {
    slug: 'performance',
    name: 'Performance and visual mods',
    category: 'general',
    status: 'Works',
    tone: 'ok',
    desc: 'Sodium, Iris, Lithium, minimaps, shaders and other client side mods work fine.',
    note: 'Mods that change server logic won\'t do anything.',
  },
  {
    slug: 'resourcepack',
    name: 'Server resource pack',
    category: 'general',
    status: 'Required',
    tone: 'info',
    desc: 'Has the sounds and textures for the discs players make. You get it when you join and it updates by itself when someone makes a new disc.',
    tutorial: 'joining',
  },
];

export const compatCount = compatItems.length;

/** Stable reference code: FF-CMP-001 … */
export function compatCode(i: CompatItem): string {
  return `FF-CMP-${String(compatItems.indexOf(i) + 1).padStart(3, '0')}`;
}
