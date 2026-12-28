# [Sable] Better Ragdolls: YSM & Figura

Got blown up and turned back into Steve? With this mod you keep your Yes Steve Model character or Figura avatar while you're ragdolled.

Addon for [Sable: Ragdolls](https://modrinth.com/mod/sable-ragdolls) and [Ragdoll Reactions](https://modrinth.com/mod/ragdoll-reactions), NeoForge 1.21.1.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/sable-better-ragdolls-ysm-figura) | [Modrinth](https://modrinth.com/mod/sable-better-ragdolls)

![Without and with Better Ragdolls](https://cdn.modrinth.com/data/fwsU0E55/images/6ecdaa3796c90fecbe7a1c770f0d10675856112b.png)

## What it does
- Your own character gets thrown, and its head, arms and legs follow the fall
- Works per player, so Yes Steve Model and Figura can be mixed on one server
- Mobs stay in one piece with Fresh Animations and its add-ons, and get up again
- Modded armor stays where it belongs when a mob falls
- Much less lag when a blast throws a big crowd. In a test with 150 zombies and TNT, the lowest FPS went from about 5 to over 60
- You can turn off the domino effect or limit how many mobs ragdoll at once
- Fixes two server crashes: `Body has been removed` with Sable: Ragdolls 0.8.1, and getting blown up while riding a horse

![Yes Steve Model and Figura in the same blast](https://cdn.modrinth.com/data/fwsU0E55/images/8b27cecbe3bc95dbbe1f17fc668b54f265d3fb1a.png)

![A blast in a crowd](https://cdn.modrinth.com/data/fwsU0E55/images/a84d460e8cc64e26a4b81061b5a880c6c8636e7a.png)

## What you need
- [Sable: Ragdolls](https://modrinth.com/mod/sable-ragdolls) 0.6.9 to 0.8.x, and [Sable](https://modrinth.com/mod/sable)
- [Ragdoll Reactions](https://modrinth.com/mod/ragdoll-reactions), otherwise explosions and falls don't ragdoll anyone
- [Yes Steve Model](https://modrinth.com/mod/yes-steve-model) 2.6+ or [Figura](https://modrinth.com/mod/figura) for a custom character
- Fresh Animations still needs [Entity Model Features](https://modrinth.com/mod/entity-model-features) and [Entity Texture Features](https://modrinth.com/mod/entitytexturefeatures), this mod doesn't replace them

Characters and mob looks need it on the client, crowd fixes and getting up need it on the server. Both is best. Friends only see your character if they have this mod and the same model mod.

## Good to know
- Press F5 to see yourself, first person keeps the vanilla body
- Elbows and knees stay straight, and legs can poke through long skirts
- Characters with unusual bone names stay stiff
- Really big avatars, like ones with ship guns on their back, sink into the ground a bit. The ragdoll is still player sized
- Epic Fight with Yes Steve Model needs epicysm, or the game crashes even without this mod. With epicysm your character stays stiff
- Figura players on a server with Yes Steve Model need `/ysm model disable <player> true`
- Mobs lie there in their vanilla shape and go back to Fresh Animations when they get up
- Mobs from other mods aren't covered yet
- With Iris shaders, ragdolls have no shadow by default. Turn on Shader Shadows in the config if you want one for ragdolled players
- Not tested yet on moving ships and contraptions, or over real internet

Settings are in the mod list under Config. On a weak PC, try a limit of 20 mobs.

![The config screen](https://cdn.modrinth.com/data/fwsU0E55/images/27afbb2c68a7e9849c27c760850e702d26435304.png)

Found a bug? [Tell me on GitHub](https://github.com/Reygestywar/Sable-Better-Ragdolls/issues).

## Config
In the game, go to **Mods**, pick **[Sable] Better Ragdolls: YSM & Figura** and click **Config**. Changes work right away, no restart needed. You can also edit the two files with a text editor.

### Characters: `config/ragdollmodelcompat-client.toml`
Every player has their own.

| Option | Default | Range | Effect |
|---|---|---|---|
| `general.enabled` | `true` | true / false | Turns the custom characters and the mob model fixes on or off. The crowd settings have their own file |
| `general.debugLog` | `false` | true / false | Writes to the log which model was found for each player and how mobs fall. Only needed for bug reports |
| `players.yesSteveModel` | `true` | true / false | Show Yes Steve Model characters on ragdolls |
| `players.figura` | `true` | true / false | Show Figura avatars on ragdolls |
| `players.keepVanillaInFirstPerson` | `true` | true / false | In first person your own ragdoll keeps the vanilla body. `false` can put the camera inside the head of your model |
| `players.standingPose` | `true` | true / false | `true`: the model lies straight. `false`: it is drawn in the sitting pose |
| `players.limbPose` | `true` | true / false | `true`: head, arms and legs follow the ragdoll. `false`: the model falls as one stiff piece |
| `players.shaderShadows` | `false` | true / false | Ragdolled players cast a shadow with Iris shaders. Costs some FPS while somebody is ragdolled |
| `players.probeIntervalTicks` | `100` | 20 to 1200 | How often a player is checked for a changed Yes Steve Model character. 20 ticks are 1 second |
| `players.yOffset` | `0.0` | -2.0 to 2.0 | Moves the model up or down, in blocks |
| `players.scale` | `1.0` | 0.1 to 3.0 | Size of the model on the ragdoll |
| `mobs.fixMobModels` | `true` | true / false | Fixes ragdolled mobs with Fresh Animations and other packs that change mob models. Does nothing without Entity Model Features |

### Mob ragdolls: `config/ragdollmodelcompat-common.toml`
The file of the server or LAN host counts. In singleplayer that is your own.

| Option | Default | Range | Effect |
|---|---|---|---|
| `dominoEffect` | `true` | true / false | `true`: thrown mobs and players knock over the mobs they hit. `false`: only the mobs that are hit by the blast, blow or fall itself go down. Ships and contraptions can still knock mobs over |
| `maxRagdolledMobs` | `200` | 0 to 200 | How many mobs can be ragdolls at the same time on the whole server. `200` means no limit, `0` means only players ragdoll |
| `crowds.smoothCrowds` | `true` | true / false | Turns all crowd improvements on or off |
| `crowds.launchMillisPerTick` | `8.0` | 1.0 to 50.0 | Time per tick for creating new ragdolls, in milliseconds. The rest of a big hit follows in the next ticks |
| `crowds.collidingPiecesPerMob` | `4` | 1 to 64 | How many ragdoll pieces a single mob can bump into at once |
| `crowds.collisionMillisPerTick` | `6.0` | 0.0 to 50.0 | Time per tick for mobs bumping into ragdolls, in milliseconds. After that they walk through them until the next tick |
| `crowds.takeTurnsAboveTickMillis` | `45.0` | 5.0 to 1000.0 | Mobs fall one after another while the average server tick takes longer than this. `1000` turns it off |

For more chaos at once, raise `launchMillisPerTick`. On a weak server, try `4` there and `35` for `takeTurnsAboveTickMillis`.

## Tested
Singleplayer, LAN and a local server, mostly with Sable: Ragdolls 0.7.5 and 0.8.1.

| Tested | Result |
|---|---|
| 30+ Yes Steve Model characters and a couple of Figura avatars | Head, arms and legs follow the fall |
| Yes Steve Model and Figura players together | Everyone keeps their own look |
| Common vanilla mobs with Fresh Animations | They fall in one piece and get up again |
| Mobs in armor, also from SuperbWarfare | The armor stays in place |
| Getting blown up on a horse or camel | No freeze, you get up again |
| Teleporting or going to the Nether while ragdolled | You stay visible |
| Big TNT blasts in a crowd | Much smoother than without the mod |
| Domino Effect off and a lower mob limit | Both work |
| Iris with Complementary, BSL and Photon | Works, also with Shader Shadows on |
| Better Combat with Figura | Works |
| Epic Fight with epicysm and Yes Steve Model | No crash, but the character stays stiff |

| Not tested yet | |
|---|---|
| Playing over the internet | Only LAN and a local server so far |
| Moving Sable ships and Create contraptions | |
| Mobs from other mods | Their ragdolls aren't covered yet |
| Entity Model Features versions other than 3.3.12 | |
| Most other shader packs | |
| Every character and avatar out there | If yours looks wrong, tell me which one |

## FAQ
**I'm still Steve. Why?**
Press F5 first, you keep the vanilla body in first person. If that's not it, check that your character shows up when you're standing, and that your model mod is turned on in the config. Still Steve? Turn on **Debug Log**, get blown up once and search `logs/latest.log` for `Better Ragdolls`. `YourName -> YSM` or `YourName -> FIGURA` means your character was found, `NONE` means it wasn't.

**My character shows up but it's stiff.**
Its bones probably have unusual names. With epicysm it's always stiff.

**TNT explodes and nobody falls.**
You need Ragdoll Reactions for that.

**Does the server need it?**
For the crowd fixes, getting up and the crash fixes, yes. For characters and mob looks, everyone who wants to see them needs it. You can also use it on one side only.

**Can we mix Yes Steve Model, Figura and plain skins on one server?**
Yes. Yes Steve Model gives everyone one of its own characters though, so an operator has to run `/ysm model disable <player> true` for players who want Figura or their normal skin. Your friends need the same model mod to see your character.

**What if I use both model mods at once?**
Yes Steve Model wins and your Figura avatar doesn't show.

**Do I still need EMF and ETF for Fresh Animations?**
Yes. This mod only fixes how those mobs look as ragdolls.

**What about Ragdoll Compat: Fresh Animations?**
You don't need both. If it's installed, it takes care of the mob models and this mod leaves that part alone.

**Some mobs never ragdoll.**
Check **Max Ragdolled Mobs** first. Some modded mobs are also too detailed for Sable: Ragdolls and would disconnect you, so they stay on their feet.

**My PC can't handle all those ragdolls.**
Set **Max Ragdolled Mobs** to 20, or 10 if that's still too much. Turning off **Domino Effect** helps when mobs keep knocking each other over. On a server only the server's settings count.

**The server stuttered at the first big blast.**
That can happen once after a start, for about 2 to 3 seconds.

**A mob flew off and fell through the ground.**
Small mobs do that when they're thrown really fast. It's the same without this mod.

**Can I add or remove it in an existing world?**
Yes, it adds no blocks, items or entities.

**Can I use it in a modpack?**
Yes.

## Building from source
The jars of other mods are not in this repository. They are only needed to compile and are never packed into the mod.

1. Install JDK 21.
2. Create a folder `libs/` in the project root with these jars for NeoForge 1.21.1: Sable 2.0.6, its Sable Companion 1.6.0, Sable: Ragdolls 0.8.1 and Figura 0.1.6.
3. Run `./gradlew build` (Windows PowerShell: `.\gradlew build`).
4. The jar is in `build/libs/`.

## Credits
- Sable: Ragdolls and Ragdoll Reactions by Leonardoinc22, Sable by RyanHCode
- Yes Steve Model by YS Group, Figura by its contributors
- epicysm (MIT) showed me how to find the bones of a Yes Steve Model character
- Furina avatar by [NekuroMC](https://sketchfab.com/3d-models/furina-download-e137d275e0f0492d998c45e7f0d83908), skin by [MOLTENONI](https://www.planetminecraft.com/skin/focalors-furina-genshin-impact-moltenoni-commission/)
- Fox characters from Yes Steve Model by [就叫纸板](https://space.bilibili.com/29208164), [星屑海螺](https://space.bilibili.com/14975572), [完美冻结](https://space.bilibili.com/17798027) and [汽水弹珠Pixel](https://space.bilibili.com/504391451), [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/). The icon and the pictures with them are edited screenshots under the same license

The mod itself is MIT. Nothing from the mods above is included.
