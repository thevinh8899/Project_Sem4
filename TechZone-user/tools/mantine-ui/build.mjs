/**
 * Generate static Mantine Button markup using the real React components.
 * The existing JSP application still handles native click/submit events.
 * Rebuild from tools/mantine-ui: npm ci && node build.mjs.
 */
import React from 'react';
import {renderToStaticMarkup} from 'react-dom/server';
import {Button, MantineProvider, createTheme} from '@mantine/core';
import * as icons from '@tabler/icons-react';
import {readFileSync, writeFileSync, copyFileSync, mkdirSync} from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
const here=path.dirname(fileURLToPath(import.meta.url));
const out=process.argv[2] || path.resolve(here,'../../TechZone-user-war/web/assets/vendor');
mkdirSync(out,{recursive:true});
const theme=createTheme({primaryColor:'blue',primaryShade:7,defaultRadius:'md',fontFamily:'Arial, sans-serif'});
const types={
 primary:{variant:'filled',color:'blue'},
 secondary:{variant:'light',color:'blue'},
 outline:{variant:'default'},
 danger:{variant:'light',color:'red'},
 nav:{variant:'subtle',color:'gray'},
 navActive:{variant:'light',color:'blue'},
 white:{variant:'white',color:'blue'},
 glass:{variant:'outline',color:'white'},
 icon:{variant:'default'},
};
let themeCss='';
const buttonTemplates={};
for(const [key,props] of Object.entries(types)){
 for(const size of ['xs','sm','md']){
   const html=renderToStaticMarkup(React.createElement(MantineProvider,{theme,forceColorScheme:'light'},React.createElement(Button,{...props,size,radius:'md'},'__LABEL__')));
   const styles=[...html.matchAll(/<style[^>]*>([\s\S]*?)<\/style>/g)].map(x=>x[1]).join('\n');
   themeCss=styles;
   buttonTemplates[key+'-'+size]=html.replace(/<style[^>]*>[\s\S]*?<\/style>/g,'');
 }
}
const iconNames={catalog:'IconDeviceMobile',cart:'IconShoppingCart',orders:'IconPackage',vouchers:'IconTicket',warranty:'IconShieldCheck',statistics:'IconChartBar',feedback:'IconMessageCircle',account:'IconUser',approval:'IconChecklist',moderation:'IconStar',staffFeedback:'IconMessages',kpi:'IconChartLine',bell:'IconBell',logout:'IconLogout',login:'IconLogin',right:'IconChevronRight',left:'IconChevronLeft',arrow:'IconArrowRight',up:'IconArrowUp',pause:'IconPlayerPause',play:'IconPlayerPlay',pin:'IconMapPin',external:'IconExternalLink',map:'IconMap',search:'IconSearch',close:'IconX',menu:'IconMenu2',bolt:'IconBolt'};
const iconMarkup=Object.fromEntries(Object.entries(iconNames).map(([key,name])=>[key,renderToStaticMarkup(React.createElement(icons[name],{size:18,stroke:1.9,'aria-hidden':true,focusable:false}))]));
writeFileSync(path.join(out,'mantine-templates.js'),'/* Generated from real @mantine/core 8.3.2 Button and Tabler Icons. */\nwindow.TechZoneMantineTemplates = '+JSON.stringify({buttons:buttonTemplates,icons:iconMarkup})+';\n');
writeFileSync(path.join(out,'mantine-theme.css'),themeCss);
copyFileSync(path.join(here,'node_modules/@mantine/core/styles.css'),path.join(out,'mantine.css'));
copyFileSync(path.join(here,'node_modules/@tabler/icons-react/LICENSE'),path.join(out,'LICENSE-tabler.txt'));
console.log('Generated '+Object.keys(buttonTemplates).length+' Mantine Button templates and '+Object.keys(iconMarkup).length+' icons.');
