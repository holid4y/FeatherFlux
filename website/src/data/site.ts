import { changelog } from './changelog';

/** Server name, addresses and menu. Change these for your own server. */
export const site = {
  name: 'Feather Flux',
  tagline: 'Origins SMP for Java and Bedrock',
  description:
    'Feather Flux is a vanilla-style Minecraft server for Java and Bedrock. There are 21 origins to pick from, each with its own powers, weaknesses and a small progression.',
  /** Connection addresses shown on the site. */
  connect: {
    java: {
      main: 'play.example.com',
      secondary: 'backup.example.com',
    },
    bedrock: {
      ip: 'bedrock.example.com',
      port: '19132',
    },
  },
  /** Shown in the sidebar index. */
  meta: {
    version: '26.2',
    /** Always the newest changelog entry. */
    build: changelog[0].version,
    status: 'Stable',
  },
  discord: 'https://discord.gg/your-invite',
  nav: [
    { label: 'Home', href: '/' },
    { label: 'Wiki', href: '/wiki' },
    { label: 'Tutorials', href: '/tutorials' },
    { label: 'Changelog', href: '/changelog' },
    { label: 'Play', href: '/#status' },
  ],
};
