# AutoPickup

Paper-Plugin (1.21.x, Java 21). Ein **Nether Star** wird im Shop (z.B. mit **Shopkeepers**) verkauft.
Sobald ein Spieler ihn bekommt, **verschwindet er sofort** und Auto-Pickup ist **dauerhaft** freigeschaltet.
Spieler können es danach nur noch an- und ausschalten (Menü oder `/autopickup toggle`).

## Was Auto-Pickup macht
- Abgebaute Blöcke landen direkt im Inventar
- Drops von getöteten Mobs landen direkt im Inventar
- XP wird direkt gutgeschrieben
- **Generator-Drops:** Items, die im Umkreis (Standard 3 Blöcke) auf dem Boden liegen, werden eingesammelt
  (`pickup.magnet-radius` in der `config.yml`, `0` = aus)
- Ist das Inventar voll, bleibt der Rest als normaler Drop liegen (Warnung über der Hotbar)

## Bauen
Voraussetzung: Java 21 und Maven.

    mvn package

Die fertige Datei liegt danach in `target/AutoPickup.jar`.

**Ohne eigene Installation:** Projekt in ein GitHub-Repository hochladen. Unter "Actions" läuft der Build
automatisch (`.github/workflows/build.yml`), die `AutoPickup.jar` kannst du dort als Artifact herunterladen.

## Installieren
1. `AutoPickup.jar` und **Shopkeepers** in den Ordner `plugins/` legen
2. Server neu starten
3. Optional: Texte und Radius in `plugins/AutoPickup/config.yml` anpassen, dann `/autopickup reload`

## Shop mit Shopkeepers einrichten
Das Item hat einen versteckten Marker. Deshalb muss der Shop **genau dieses** Item verkaufen, nicht irgendeinen Nether Star.

1. Gib dir selbst die Permission `autopickup.noclaim` (sonst löst das Plugin den Stern sofort bei dir selbst ein).
   Beispiel mit LuckPerms: `/lp user DEINNAME permission set autopickup.noclaim true`
2. Hol dir das Item: `/autopickup give DEINNAME`
3. Erstelle mit Shopkeepers einen **Admin-Shop** (unbegrenzter Vorrat) und öffne den Editor.
   Die genauen Befehle stehen in der Shopkeepers-Doku, sie unterscheiden sich je nach Version.
4. Lege den Stern aus deinem Inventar als **Ergebnis-Item** in den Trade und den Preis (z.B. Diamanten) als Kosten.
5. Nimm dir `autopickup.noclaim` wieder weg, damit dir keine Sterne mehr durchrutschen.
6. Kauf zum Test mit einem anderen Account: Der Stern muss sofort verschwinden und `/autopickup` zeigt den Knopf auf AN.

## Befehle
| Befehl | Wirkung | Recht |
|---|---|---|
| `/autopickup` | Toggle-Menü öffnen | `autopickup.use` |
| `/autopickup toggle` | Auto-Pickup direkt an/aus | `autopickup.use` |
| `/autopickup give <Spieler> [Anzahl]` | Item geben | `autopickup.admin` |
| `/autopickup grant <Spieler>` | direkt freischalten | `autopickup.admin` |
| `/autopickup revoke <Spieler>` | wieder entziehen | `autopickup.admin` |
| `/autopickup reload` | Config neu laden | `autopickup.admin` |

Weitere Rechte:
- `autopickup.free`: Auto-Pickup ohne Kauf (z.B. für einen Rang)
- `autopickup.noclaim`: Stern wird nicht automatisch eingelöst (nur zum Einrichten des Shops)

## Hinweise
- Hat ein Spieler Auto-Pickup schon und kauft den Stern nochmal, verschwindet er trotzdem (Meldung: "Du hattest Auto-Pickup schon").
  Den Shop-Eintrag kannst du in Shopkeepers z.B. auf begrenzten Vorrat stellen, wenn du das vermeiden willst.
- Wer Auto-Pickup besitzt, steht in `plugins/AutoPickup/data.yml` (nach UUID).
