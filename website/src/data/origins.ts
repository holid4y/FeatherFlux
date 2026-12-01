/**
 * The 21 origins. Each entry feeds both the wiki cards and its own page (`/origins/[slug]`).
 * `accent` is the card's highlight color and `group` shows on the card and in search.
 */

export type OriginGroup =
  | 'Versatile'
  | 'Aerial'
  | 'Stealth'
  | 'Combat'
  | 'Mobility'
  | 'Aquatic'
  | 'Tank';

export type Diet = 'Carnivore' | 'Herbivore' | 'Omnivore';

export interface ProgressionUnlock {
  /** Level the bonus unlocks at (1 to 10). */
  level: number;
  name: string;
  description: string;
}

export interface Progression {
  /** What gives XP for this origin. Each origin has its own. */
  objectives: string[];
  /** Permanent bonuses at fixed levels, on top of the base kit (level 1). */
  unlocks: ProgressionUnlock[];
}

export interface Origin {
  slug: string;
  name: string;
  emoji: string;
  /** Accent color, picked to look good on the dark background. */
  accent: string;
  category: string;
  group: OriginGroup;
  /** 1 to 5, higher means harder. */
  difficulty: 1 | 2 | 3 | 4 | 5;
  playstyle: string;
  diet: Diet;
  /** One-liner for the cards. */
  tagline: string;
  /** Flavor text for the origin page. */
  lore: string;
  pros: string[];
  cons: string[];
  progression: Progression;
}

export const origins: Origin[] = [
  {
    slug: 'human',
    name: 'Human',
    emoji: '🧑',
    accent: '#9aa4b8',
    category: 'Versatile',
    group: 'Versatile',
    difficulty: 1,
    playstyle: 'Free / Beginner',
    diet: 'Omnivore',
    tagline: 'No powers, no weaknesses. Plain old Minecraft.',
    lore: 'No special abilities, but no weak spots either. The most neutral and flexible pick.',
    pros: ['No specific advantage', 'Completely versatile'],
    cons: ['No special powers', 'No mobility abilities'],
    progression: {
      objectives: ['Kill monsters', 'Hunt animals', 'Explore the world'],
      unlocks: [
        { level: 5, name: 'Vitality', description: '+1 heart.' },
        { level: 10, name: 'Resilience', description: '+1 heart (+2 total).' },
      ],
    },
  },
  {
    slug: 'otter',
    name: 'Otter',
    emoji: '🦦',
    accent: '#38bdf8',
    category: 'Water Explorer',
    group: 'Aquatic',
    difficulty: 2,
    playstyle: 'Water exploration',
    diet: 'Omnivore',
    tagline: 'Quick underwater. Can\'t stay out of the water for too long.',
    lore: 'Swims faster, breathes underwater and gets around rivers and the ocean floor with ease. It has to go back to the water every now and then or it gets weak and slow.',
    pros: [
      'Amphibious: breathes in water and on land',
      'Mines at full speed underwater',
      'Clear vision and fast swimming in water',
      'Better agility in water',
      'No cooldowns on movement underwater',
      'Temporary speed boost on land',
    ],
    cons: [
      'Dries out away from water: Slowness and Weakness after 10 minutes on dry land',
      'Body 20% smaller',
    ],
    progression: {
      objectives: ['Swim long distances', 'Mine underwater', 'Kill monsters in water'],
      unlocks: [
        { level: 3, name: 'Diver', description: 'Faster mining underwater.' },
        { level: 6, name: 'Deep Breath', description: 'Gets Conduit Power while underwater.' },
        { level: 10, name: 'Current', description: 'Much faster swimming.' },
      ],
    },
  },
  {
    slug: 'deer',
    name: 'Deer',
    emoji: '🦌',
    accent: '#84cc16',
    category: 'Forest Runner',
    group: 'Mobility',
    difficulty: 2,
    playstyle: 'Land mobility',
    diet: 'Herbivore',
    tagline: 'Runs fast and jumps high. Great at getting away.',
    lore: 'Made for running: quick and quiet as long as it\'s in the woods.',
    pros: [
      'Wild agility: faster in forests, savannas and swamps',
      'Soft landing: takes half fall damage',
      'Nimble steps: walks up small ledges without jumping',
      'Natural jump boost',
    ],
    cons: ['Less health: 1 heart less'],
    progression: {
      objectives: ['Run long distances', 'Survive big falls', 'Kill monsters'],
      unlocks: [
        { level: 3, name: 'Long Stride', description: 'Higher jumps.' },
        { level: 6, name: 'Swift Deer', description: 'Faster running.' },
        { level: 10, name: 'Flight Instinct', description: 'Fall damage almost gone.' },
      ],
    },
  },
  {
    slug: 'bat',
    name: 'Bat',
    emoji: '🦇',
    accent: '#8b5cf6',
    category: 'Night Flyer',
    group: 'Stealth',
    difficulty: 4,
    playstyle: 'Night stealth',
    diet: 'Carnivore',
    tagline: 'Strong at night, weak during the day.',
    lore: 'Glides through caves and sees in the dark. When the sun comes up it gets weak and becomes easy prey.',
    pros: [
      'Permanent night vision: sees perfectly in the dark',
      'Slow fall: glides through the air to avoid damage',
      'Cave master: speed and mining bonus deep underground',
    ],
    cons: [
      'Hates the sun: Weakness and Slowness in daylight',
      'Very fragile: 2 hearts less',
      'Body 30% smaller',
    ],
    progression: {
      objectives: ['Glide through the air', 'Mine in the dark', 'Kill monsters at night'],
      unlocks: [
        { level: 3, name: 'Tough Membrane', description: '+1 heart.' },
        { level: 6, name: 'Cave Sense', description: 'More speed and mining speed deep underground.' },
        { level: 10, name: 'Lord of the Night', description: 'Extra speed at night.' },
      ],
    },
  },
  {
    slug: 'rat',
    name: 'Rat',
    emoji: '🐀',
    accent: '#a8a29e',
    category: 'Sneaky Survivor',
    group: 'Stealth',
    difficulty: 3,
    playstyle: 'Stealth / Survival',
    diet: 'Omnivore',
    tagline: 'Small, fast and hard to corner.',
    lore: 'Small and quick, it dodges attacks and squeezes through tight spots.',
    pros: [
      'Natural evasion: 30% chance to dodge arrows and projectiles',
      'Scurry: a burst of speed (sneak + F)',
      'Faster movement all the time',
      'Silent steps',
    ],
    cons: [
      'Body 30% smaller',
      'Very fragile: 2 hearts less',
      'Short arms: less reach',
    ],
    progression: {
      objectives: ['Kill monsters', 'Mine and gather', 'Dodge projectiles'],
      unlocks: [
        { level: 3, name: 'Reflexes', description: 'Evasion: 30% → 38%.' },
        { level: 6, name: 'Rat Stamina', description: 'Scurry cooldown −30%.' },
        { level: 10, name: 'Untouchable', description: 'Evasion: 38% → 45%.' },
      ],
    },
  },
  {
    slug: 'demon',
    name: 'Demon',
    emoji: '😈',
    accent: '#ff5964',
    category: 'Hellish Fighter',
    group: 'Combat',
    difficulty: 4,
    playstyle: 'PvP / Nether',
    diet: 'Carnivore',
    tagline: 'Immune to fire and lava, but weak in rain and daylight.',
    lore: 'Gets Weakness in direct sunlight and takes double damage from potions and magic. In exchange it\'s immune to flames, lava and hot blocks, and has permanent night vision.',
    pros: [
      'Child of Hell: immune to fire, lava and hot blocks',
      'Brute strength: more melee damage (+1 heart)',
      'Permanent night vision',
      'Dark Pact: temporary Strength for a fight (sneak + F)',
    ],
    cons: [
      'Burns out: Weakness in direct sunlight',
      'Hunger and Weakness right after using Dark Pact',
      'Holy weakness: double damage from potions and magic',
    ],
    progression: {
      objectives: ['Kill monsters', 'Kill in the Nether', 'Kill at night'],
      unlocks: [
        { level: 3, name: 'Ember', description: '+0.5 heart of melee damage.' },
        { level: 6, name: 'Ash Skin', description: 'Slowly heals near fire or lava.' },
        { level: 10, name: 'Hellish Fury', description: 'Kills give Strength I for a few seconds.' },
      ],
    },
  },
  {
    slug: 'wolf',
    name: 'Wolf',
    emoji: '🐺',
    accent: '#60a5fa',
    category: 'Pack Hunter',
    group: 'Combat',
    difficulty: 3,
    playstyle: 'Pack combat',
    diet: 'Carnivore',
    tagline: 'Hunts by scent and gets stronger at night and around friends.',
    lore: 'Hunts in packs and gets stronger at night. Its sharp nose picks up enemies nearby. A night predator.',
    pros: [
      'Canine eyes: sees perfectly in the dark',
      'Night Hunter: extra speed at night and agility during the day',
      'Meat lover: eating meat heals extra',
      'Deadlier hits at night (+1 damage)',
      'Keen nose: highlights nearby creatures',
      'Alpha\'s Howl: howl for temporary extra health (sneak + F)',
      'Rending Strike (level 5): a hit while sneaking makes the target bleed, ignoring armor',
    ],
    cons: ['Fast metabolism: gets hungry faster at night'],
    progression: {
      objectives: ['Kill monsters', 'Kill at night (bonus XP)', 'Beat a boss'],
      unlocks: [
        { level: 3, name: 'Sharp Fangs', description: '+1 damage at night.' },
        {
          level: 5,
          name: 'Rending Strike',
          description:
            'Land a hit while sneaking and the target bleeds: half a heart per second for 5s, ignoring armor. 12s cooldown.',
        },
        { level: 6, name: 'Leader', description: 'Shorter Alpha\'s Howl cooldown.' },
        {
          level: 10,
          name: 'Pack',
          description: 'Permanent Strength I at night. The howl also buffs nearby allies.',
        },
      ],
    },
  },
  {
    slug: 'fox',
    name: 'Fox',
    emoji: '🦊',
    accent: '#fb923c',
    category: 'Sly Trickster',
    group: 'Stealth',
    difficulty: 3,
    playstyle: 'Stealth / Agile',
    diet: 'Omnivore',
    tagline: 'Moves quietly, jumps far and has a knack for finding good loot.',
    lore: 'Sneaky and quick, it creeps up and strikes by surprise. Gets extra luck on drops and can make long leaps.',
    pros: [
      'Pounce: a long leap that hits everything around where it lands (sneak + F)',
      'Relentless: hitting the same target keeps raising your damage',
      'Acrobat: faster, jumps higher and takes no fall damage (during Pounce)',
      'Thick fur: immune to freezing',
      'Berry lover: sweet berries fill twice the hunger',
    ],
    cons: [
      'Very weak to flames and fire damage',
      'Small and fragile: 2 hearts less',
      'Picky eater: only meat and some fruits',
      'Shy: hits get weak when low on health',
      'Too frail to hold a shield',
      'Slightly smaller body',
    ],
    progression: {
      objectives: ['Hunt animals', 'Kill monsters', 'Eat fruit'],
      unlocks: [
        { level: 3, name: 'Bouncy', description: 'Higher jumps.' },
        { level: 6, name: 'Lucky Nose', description: 'Better chance at rare drops.' },
        { level: 10, name: 'Deadly Pounce', description: 'More Pounce damage (mid-air and on landing).' },
      ],
    },
  },
  {
    slug: 'bear',
    name: 'Bear',
    emoji: '🐻',
    accent: '#d97706',
    category: 'Living Wall',
    group: 'Tank',
    difficulty: 2,
    playstyle: 'Tank / Front line',
    diet: 'Omnivore',
    tagline: 'Slow, but really hard to take down.',
    lore: 'Big, strong and tough. It\'s slow, but it soaks up a lot of damage and knocks enemies back.',
    pros: [
      'Heavy paws: bare-handed hits deal big damage and knockback',
      'Thick hide: passive armor and full cold resistance',
      'Unshakable: permanent Resistance',
      'Wild appetite: raw meat fills a lot more',
      'Hibernation Fury: a big strength and defense boost (sneak + F)',
      'Huge build: long arms give extra reach',
    ],
    cons: [
      'Clumsy claws: can\'t use swords or axes',
      'Slower movement and attack speed',
      'Territorial: loses its brute strength away from forests',
      'Too wide for Diamond or Netherite chestplates',
      'Huge metabolism: gets hungry faster',
      'Massive and easy to hit',
    ],
    progression: {
      objectives: ['Kill monsters', 'Hunt animals', 'Eat raw meat'],
      unlocks: [
        { level: 3, name: 'Brutal Paws', description: '+1 damage bare-handed.' },
        { level: 6, name: 'Thick Hide', description: 'More armor toughness.' },
        { level: 10, name: 'Bear Vigor', description: '+2 hearts.' },
      ],
    },
  },
  {
    slug: 'rabbit',
    name: 'Rabbit',
    emoji: '🐇',
    accent: '#f472b6',
    category: 'Speedy Jumper',
    group: 'Mobility',
    difficulty: 3,
    playstyle: 'Extreme mobility',
    diet: 'Herbivore',
    tagline: 'Jumps high, runs fast and lands without a scratch.',
    lore: 'Jumps high, runs fast and always lands safely. Quick on its feet and good at getting out of trouble.',
    pros: [
      'Permanent night vision',
      'Fast prey: runs faster',
      'Hop Dash: a quick leap forward (sneak + F, 7s cooldown)',
      'Spring legs: permanent Jump Boost',
      'Light landing: no damage from falls up to 5 blocks',
      'Carrot fan: carrots fill 50% more',
      'Predator Scent: senses wolves, foxes and cats nearby',
    ],
    cons: [
      'Picky eater: can only eat carrots',
      'Fragile prey: less max health',
      'Body 20% smaller',
    ],
    progression: {
      objectives: ['Harvest crops', 'Eat carrots', 'Hop around the world'],
      unlocks: [
        { level: 3, name: 'High Jump', description: 'Higher jumps.' },
        { level: 6, name: 'Swift Hare', description: 'Faster running.' },
        { level: 10, name: 'Determination', description: '+1 heart.' },
      ],
    },
  },
  {
    slug: 'goat',
    name: 'Goat',
    emoji: '🐐',
    accent: '#2dd4bf',
    category: 'Mountain Ram',
    group: 'Combat',
    difficulty: 3,
    playstyle: 'Mountains / Headbutt',
    diet: 'Omnivore',
    tagline: 'Headbutt first, ask questions later.',
    lore: 'Rams enemies and obstacles, jumps high and always lands safely. Handles the cold and can eat ALMOST anything.',
    pros: [
      'Headbutt: charges in a straight line, blasts the area when it hits an enemy and launches whoever is nearby (sneak + F)',
      'Sure-footed: no fall damage at all',
      'Mountain leap: jumps 2 blocks high',
      'Doesn\'t mind powder snow',
      'Iron stomach: besides normal food, it can nibble ALMOST any item to fill up (sneak, right click the air looking ahead). Tools, weapons, armor and usable items are left alone',
    ],
    cons: ['Less vitality: 2 hearts less'],
    progression: {
      objectives: ['Kill monsters', 'Hunt animals', 'Land Headbutts'],
      unlocks: [
        { level: 3, name: 'Hard Head', description: 'More Headbutt damage.' },
        { level: 6, name: 'Impact', description: 'Headbutt launches targets further.' },
        { level: 10, name: 'Avalanche', description: 'Bigger Headbutt blast.' },
      ],
    },
  },
  {
    slug: 'feline',
    name: 'Feline',
    emoji: '🐱',
    accent: '#fbbf24',
    category: 'Silent Predator',
    group: 'Stealth',
    difficulty: 3,
    playstyle: 'Agile / Stealth',
    diet: 'Carnivore',
    tagline: 'Always lands on its feet and loves a surprise attack.',
    lore: 'A sneaky, playful predator that creeps around quietly and stalks its prey.',
    pros: [
      'Perfect landing: completely immune to fall damage',
      'Springy muscles: a small jump boost',
      'Cat paws: walks silently',
      'Feared: Creepers are scared of you',
      'Cat eyes: sees perfectly at night',
      'Feline agility: faster and nimbler',
    ],
    cons: [
      'Less vitality: 1 heart less',
      'Slightly smaller body',
    ],
    progression: {
      objectives: ['Kill monsters', 'Hunt animals', 'Chase prey while sprinting'],
      unlocks: [
        { level: 3, name: 'Agile Hunter', description: 'Faster while chasing a target.' },
        { level: 6, name: 'Feline Reflexes', description: 'Faster attack speed.' },
        { level: 10, name: 'Feline Pounce', description: 'Hits have an extra crit chance.' },
      ],
    },
  },
  {
    slug: 'owl',
    name: 'Owl',
    emoji: '🦉',
    accent: '#818cf8',
    category: 'Night Watch',
    group: 'Aerial',
    difficulty: 4,
    playstyle: 'Night scouting',
    diet: 'Carnivore',
    tagline: 'Glides silently and sees everything at night, but struggles during the day.',
    lore: 'Glides in silence and sees everything at night. During the day the bright light gets in the way and it becomes vulnerable.',
    pros: [
      'Owl wings: free, natural flight that comes back on its own',
      'Ghost flight: monsters have a hard time noticing you while gliding',
      'Night Lady: speed, vision and strength in the dark',
      'Echolocation: reveals nearby creatures (sneak + F)',
      'Graceful landing with no fall damage',
    ],
    cons: [
      'Meat only',
      'Day blindness: sunlight causes Weakness and exhaustion',
      'Too light for heavy armor',
      'Slightly smaller body',
    ],
    progression: {
      objectives: ['Glide long distances', 'Hunt at night', 'Dive attack'],
      unlocks: [
        { level: 3, name: 'Night Gaze', description: 'More bonus damage at night.' },
        { level: 6, name: 'Sharp Sonar', description: 'Shorter Echolocation cooldown.' },
        { level: 10, name: 'Aerial Predator', description: 'Dive attacks hit harder.' },
      ],
    },
  },
  {
    slug: 'gryphon',
    name: 'Gryphon',
    emoji: '🦅',
    accent: '#e3b94f',
    category: 'Aerial Fighter',
    group: 'Combat',
    difficulty: 4,
    playstyle: 'Aerial combat',
    diet: 'Carnivore',
    tagline: 'Half eagle, half lion. Lives in the sky.',
    lore: 'Lives in the skies and attacks from dives. It\'s strong, but it can\'t handle heavy armor.',
    pros: [
      'Sky majesty: born with wings',
      'Explosive takeoff: launch into the air any time (sneak + F)',
    ],
    cons: [
      'Meat only',
      'Sky noble: sleeping at low altitude leaves you groggy',
      'Weight limit: can\'t handle heavy armor',
      'Big and easier to hit',
    ],
    progression: {
      objectives: ['Fly long distances', 'Dive attack', 'Kill monsters'],
      unlocks: [
        { level: 3, name: 'North Wind', description: 'Stronger takeoff.' },
        { level: 6, name: 'Dive Hunter', description: 'More dive damage.' },
        { level: 10, name: 'Lord of the Skies', description: 'Shorter takeoff cooldown.' },
      ],
    },
  },
  {
    slug: 'dragon',
    name: 'Dragon',
    emoji: '🐉',
    accent: '#34d399',
    category: 'Aerial Fighter',
    group: 'Combat',
    difficulty: 4,
    playstyle: 'PvP / Exploration',
    diet: 'Carnivore',
    tagline: 'Flies, breathes fire and heals in The End.',
    lore: 'Flies, breathes fire on enemies and heals in the End. Its weak spot is the Nether, where it gets frailer.',
    pros: [
      'Born with dragon wings',
      'Dragon\'s Breath: sets everything in front of you on fire (sneak + F)',
      'Void affinity: regenerates health in the End',
      'Deadly claws: more melee damage (+1 heart)',
    ],
    cons: [
      'Frail in hell: less max health in the Nether',
      'Meat only',
      'Hard scales: can\'t wear any chestplate',
      'Huge and easier to hit',
    ],
    progression: {
      objectives: ['Burn targets with Dragon\'s Breath', 'Fly long distances', 'Kill monsters in the End'],
      unlocks: [
        { level: 3, name: 'Long Flame', description: 'Longer breath range.' },
        { level: 6, name: 'Eternal Ember', description: 'Shorter breath cooldown.' },
        { level: 10, name: 'Cataclysm', description: 'Targets burn for longer.' },
      ],
    },
  },
  {
    slug: 'moth',
    name: 'Moth',
    emoji: '🦋',
    accent: '#c4b5fd',
    category: 'Light Spirit',
    group: 'Aerial',
    difficulty: 4,
    playstyle: 'Mystic support',
    diet: 'Herbivore',
    tagline: 'Fragile but powerful. Heals in the light and helps friends.',
    lore: 'A mystic creature that lives on flowers and glowing fruit.',
    pros: [
      'Fluttering wings: falls really slowly',
      'Graceful flight: no fall damage while gliding',
      'Pollinator: while sneaking, plants under you grow faster',
      'Drawn to light: heals near artificial light, as long as you\'re hurt and fed (uses hunger)',
      'Glow appetite: glow berries fill twice the hunger and give extra saturation',
      'Swarm sisters: bees never attack you',
    ],
    cons: [
      'Panics in the dark: heavy Slowness in total darkness',
      'Delicate: much less max health',
      'Body 20% smaller',
      'Sensitive wings: can\'t wear heavy armor (Diamond or Netherite)',
    ],
    progression: {
      objectives: ['Fly near flowers', 'Pollinate crops', 'Eat fruit and plants'],
      unlocks: [
        { level: 3, name: 'Fertile Pollen', description: 'Pollination area grows to 3x3.' },
        { level: 6, name: 'Resilient Body', description: '+1 heart.' },
        {
          level: 10,
          name: 'Aura of Life',
          description: 'Pollinating gives Saturation to nearby players.',
        },
      ],
    },
  },
  {
    slug: 'red-panda',
    name: 'Red Panda',
    emoji: '🐼',
    accent: '#fb7185',
    category: 'Treetop Acrobat',
    group: 'Mobility',
    difficulty: 2,
    playstyle: 'Forest mobility',
    diet: 'Omnivore',
    tagline: 'The laziest climber in the game... and the cutest little thing in the world.',
    lore: 'A tiny acrobat. It can climb up to 4 blocks high, but its diet holds it back.',
    pros: [
      'Climber: climbs up to 4 blocks high, like a spider',
      'Fluffy Tail: area Regeneration for 5 seconds (sneak + F, 25s cooldown)',
      'Forager: can eat bamboo and eggs while sneaking. Sweet berries and glow berries fill twice the hunger',
      'Warm fur: immune to powder snow freezing',
    ],
    cons: [
      'Fragile: 1 heart less',
      'Shy: hits get weak when low on health',
      'Light body: Diamond or Netherite chestplates turn off climbing',
      'Body 15% smaller',
    ],
    progression: {
      objectives: ['Roam forests and treetops', 'Climb trunks and bamboo', 'Eat berries and eggs'],
      unlocks: [
        { level: 3, name: 'Fluffy Vitality', description: '-1 fall damage overall.' },
        { level: 6, name: 'Quick Tail', description: 'Fluffy Tail cooldown −30%.' },
        { level: 10, name: 'Master Acrobat', description: 'Climbs up to 5 blocks high without falling.' },
      ],
    },
  },
  {
    slug: 'shark',
    name: 'Shark',
    emoji: '🦈',
    accent: '#22d3ee',
    category: 'Sea Predator',
    group: 'Aquatic',
    difficulty: 3,
    playstyle: 'Water combat',
    diet: 'Carnivore',
    tagline: 'King of the seas, smells its prey from far away.',
    lore: 'In the water it\'s at the top of the food chain: it swims faster than anyone, its bites make prey bleed and it can sense hurt prey from far away.',
    pros: [
      'Water breathing: breathes underwater forever',
      'Top swimmer: fastest swimmer of all the origins (like Dolphin\'s Grace)',
      'Predator bite: +1 heart of melee damage in water',
      'Blood Sense: while wet, senses hurt creatures within 16 blocks and they glow for you',
      'Feeding Rush: an underwater lunge with a bite that keeps the target bleeding (sneak + F in water, 30s cooldown)',
    ],
    cons: [
      'Dry skin: 3 minutes away from water or rain gives Weakness, at 5 minutes Slowness too',
      'Clumsy on land: 8% slower out of water',
      'Meat only',
      'Body 10% bigger',
    ],
    progression: {
      objectives: ['Swim long distances', 'Attack prey in water', 'Hunt in water'],
      unlocks: [
        { level: 3, name: 'Fierce Jaw', description: '+0.5 heart of bite damage in water.' },
        { level: 6, name: 'Frenzy', description: 'Feeding Rush cooldown −30%.' },
        { level: 10, name: 'Terror of the Seas', description: 'Stronger rush and longer Blood Sense range.' },
      ],
    },
  },
  {
    slug: 'raccoon',
    name: 'Raccoon',
    emoji: '🦝',
    accent: '#94a3b8',
    category: 'Night Scavenger',
    group: 'Stealth',
    difficulty: 2,
    playstyle: 'Utility / Stealth',
    diet: 'Omnivore',
    tagline: 'Quick and opportunistic, with an iron stomach and surprising stealth.',
    lore: 'Quick paws: a night animal that can eat sketchy food without getting sick.',
    pros: [
      'Night scavenger: sees in the dark and at night',
      'Trash gourmet: rotten flesh, spider eyes and poisonous potatoes don\'t poison it and fill more hunger',
      'Little thief: chance of getting a villager trade for free',
      'Sneaky paws: while sneaking, monsters only notice you up close',
      'Sneak Away: Speed II and a moment of invisibility to shake people off (sneak + F, 20s cooldown)',
    ],
    cons: [
      'Fragile: 1 heart less',
      'Body 15% smaller',
      'Heavy armor ruins the stealth: Diamond or Netherite chestplates turn off Sneaky Paws and the invisibility',
      'Attacking during Sneak Away ends the invisibility right away',
    ],
    progression: {
      objectives: ['Rummage around the world (extra finds)', 'Eat sketchy food', 'Kill monsters at night'],
      unlocks: [
        { level: 3, name: 'Skilled Hands', description: 'Better chance of extra finds.' },
        { level: 6, name: 'Light Feet', description: 'Sneak Away cooldown −30%.' },
        { level: 10, name: 'Master Trickster', description: 'Sneak Away invisibility lasts 3x longer.' },
      ],
    },
  },
  {
    slug: 'horse',
    name: 'Horse',
    emoji: '🐴',
    accent: '#d9a066',
    category: 'Field Runner',
    group: 'Mobility',
    difficulty: 2,
    playstyle: 'Travel / Open fields',
    diet: 'Herbivore',
    tagline: 'A born runner that gallops across fields and hops like a real horse.',
    lore: 'Made for the road and open fields. Fast on flat ground, but weak in water and tight spaces.',
    pros: [
      'Gallop: speed boost while sprinting, after 6s of running in the open it reaches Speed II',
      'Rear Kick: knocks back enemies behind you (sneak + F, 25s cooldown)',
      'Strong legs: permanent Jump Boost',
      'Trail runner: moves better on grass, dirt, paths and hay',
    ],
    cons: [
      'Herbivore: no meat or fish',
      'Bad swimmer: 15% slower in water',
      'Clumsy in tight spaces: slow under really low ceilings',
      'Armor weight: Diamond or Netherite chestplates stop the Gallop',
    ],
    progression: {
      objectives: ['Gallop long distances', 'Land Rear Kicks', 'Eat vegetables and bread'],
      unlocks: [
        { level: 3, name: 'Quick Start', description: 'Gallop kicks in faster.' },
        { level: 6, name: 'Firm Kick', description: 'Rear Kick cooldown −30%.' },
        { level: 10, name: 'Thoroughbred', description: 'Speed III at full gallop.' },
      ],
    },
  },
  {
    slug: 'skunk',
    name: 'Skunk',
    emoji: '🦨',
    accent: '#a3e635',
    category: 'Smelly Defender',
    group: 'Stealth',
    difficulty: 2,
    playstyle: 'Control / Escape',
    diet: 'Omnivore',
    tagline: 'Super cute, but nobody wants to get close.',
    lore: 'Not prey and not a predator: it just likes to keep its distance. Its stink spray scares enemies off, weakening and confusing them.',
    pros: [
      'Stink Spray: a damage-free spray that gives Slowness, Weakness and Nausea to anyone close (sneak + F, 35s cooldown)',
      'Warning stripes: while sneaking, monsters only notice you up close',
      'Scavenger diet: sketchy food doesn\'t poison it and fills more hunger',
      'Night wanderer: 8% faster at night or in low light',
    ],
    cons: [
      'Fragile: 1 heart less',
      'Bad swimmer: 12% slower in water',
      'Body 10% smaller',
      'Heavy armor: Diamond or Netherite chestplates turn off Warning Stripes and the night bonus',
    ],
    progression: {
      objectives: ['Hit targets with the Spray', 'Wander at night', 'Eat sketchy food'],
      unlocks: [
        { level: 3, name: 'Striped Vitality', description: '+1 heart.' },
        { level: 6, name: 'Quick Glands', description: 'Spray cooldown −30%.' },
        { level: 10, name: 'Plague Cloud', description: 'The Spray reaches further.' },
      ],
    },
  },
];

/** Stable reference code: FF-ORG-001 … FF-ORG-021. */
export function originCode(o: Origin): string {
  return `FF-ORG-${String(origins.indexOf(o) + 1).padStart(3, '0')}`;
}

export function getOrigin(slug: string): Origin | undefined {
  return origins.find((o) => o.slug === slug);
}

/** Previous and next origin (wrapping around), for the page navigation. */
export function getAdjacentOrigins(slug: string): { prev: Origin; next: Origin } {
  const i = origins.findIndex((o) => o.slug === slug);
  const prev = origins[(i - 1 + origins.length) % origins.length];
  const next = origins[(i + 1) % origins.length];
  return { prev, next };
}
