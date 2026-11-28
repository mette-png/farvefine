# Gråverden (Fabric, Minecraft 1.21.11)

Verden er grå. Hvid og sort er der fra start. Klar tre udfordringer for at få en farve tilbage.

## Byg modden
1. Installér **Java JDK 25** (fx fra adoptium.net).
2. Pak mappen ud, og åbn en terminal i den.
3. Windows: `gradlew.bat build`  ·  Mac/Linux: `./gradlew build`
4. Første gang henter den Minecraft og Fabric, så det tager nogle minutter.
5. Modden ligger i `build/libs/graaverden-1.0.0.jar` (ikke filen der ender på `-sources`).

Uden Java på computeren: læg mappens indhold (også `.github`) i et GitHub-repository.
Fanen *Actions* bygger så modden, og .jar-filen kan hentes under den færdige kørsel.

## Installér
1. Installér Fabric Loader til Minecraft 1.21.11 (fabricmc.net/use).
2. Læg **Fabric API** (til 1.21.11) og `graaverden-1.0.0.jar` i `mods`-mappen.
3. Start spillet og lav en verden.

## Taster
- **J**: farveoversigt
- **H**: skjul/vis udfordringspanelet

## Testkommandoer (kræver cheats)
- `/graa spring` klarer den aktuelle udfordring (god til at se animationerne)
- `/graa trin 11` hopper til et bestemt trin (0 er starten)
- `/graa nulstil` gør alt gråt igen

## Udfordringer
| Låser op | Udfordring 1 | Udfordring 2 | Udfordring 3 |
|---|---|---|---|
| **Brun** | Giv et får et dask | Lav en stenhakke | Skaf jern |
| **Pink** | Malk en ko | Find et æg | Bag en kage |
| **Lilla** | Spis råddent kød | Besejr 10 zombier | Skaf en enderperle |
| **Orange** | Skaf 5 guldbarrer | Saml 32 redstone | Skaf 3 diamanter |
| **Gul** | Lav et fortryllelsesbord | Rejs til Nether | Skaf 3 blazestave |
| **Rød** | Skaf en ghasttåre | Besejr 5 wither-skeletter | Find strongholdet |
| **Blå** | Rejs til The End | Besejr 15 endermen | Besejr Enderdragen |
| **Grøn** | Skaf 4 ancient debris | Besejr Witheren | Skaf netherite |
| **Regnbue (bonus)** | Find en elytra | Byg et beacon | Tag fuld netherite-rustning på |

Efter regnbuerunden kommer der evige udfordringer, som bliver større og større.

## Godt at vide
- Fremskridtet er fælles for alle i verdenen og gemmes i `graaverden.json` i verdensmappen.
- På en server skal modden ligge både på serveren og hos spillerne.
- Hele billedet farvefiltreres, også inventar og hjerter. De får farve sammen med verden.
- Farverne bestemmes ud fra hver pixels nuance, så mørkt orange i skygge kan tælle som brunt.
- Udfordringerne kan ændres i `Udfordringer.java` (behold tre pr. runde).
