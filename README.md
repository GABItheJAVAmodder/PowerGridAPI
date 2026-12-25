# PowerGridAPI

A library that lets NeoForge mods add circuit board components to
[Create: Power Grid](https://github.com/patryk3211/PowerGrid) with little boilerplate.
It adds no gameplay content.

**Version:** 0.7.0 (pre-release). See the [verification status](#verification-status).

## Features
- Component registration and footprint helpers (custom, DIP, SMD row, BGA)
- Resistors, capacitors, inductors, diodes, sources, switches and transformers
- Thermal nodes, heat sinks and overheat callbacks
- Saved properties, lifecycle hooks and electrical readings

PowerGridAPI has **no wire or cable API**. It was removed in 0.4.

## Requirements
| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | built against 21.1.231 |
| Java | 21 |
| Create: Power Grid | 0.6.2 or newer (CurseForge file 8880715) |
| Create | 6.0.10 for compiling |

## Installation
Players: put NeoForge, Create, Power Grid, Power Grid's other dependencies, PowerGridAPI and
your mod in the game.

Developers: PowerGridAPI is not on a public Maven repository. Publish it locally:

```
gradlew.bat publishToMavenLocal
```

Then add to your `build.gradle`:

```groovy
repositories {
    mavenLocal()
    maven { url = 'https://cursemaven.com' }
    maven { url = 'https://maven.createmod.net' }
    maven { url = 'https://mvn.devos.one/snapshots' }
}
dependencies {
    implementation 'io.github.powergridapi:PowerGridAPI:0.7.0'
    implementation 'curse.maven:power-grid-1321420:8880715'
    implementation('com.simibubi.create:create-1.21.1:6.0.10-280:slim') { transitive = false }
}
```

[`example-mod/build.gradle`](example-mod/build.gradle) also lists what is needed to start the game.

## Basic usage
```java
PGComponents components = PGComponents.create("mymod");
components.register("resistor", ComponentDefinition.builder()
        .footprint(Footprints.smdRow(2))
        .circuit(circuit -> circuit.resistor(100f, 5f, circuit.pin(0), circuit.pin(1)))
        .build());
components.register(modBus);
```

To place it in game, add `data/mymod/powergrid/component_items/resistor.json`:

```json
{ "item": "minecraft:brick" }
```

## Documentation
- [Getting started: components, pins, circuits, errors](docs/GETTING_STARTED.md)
- [Thermal API](docs/THERMAL.md)
- [Advanced components](docs/COMPONENTS.md)
- [Migration guide](docs/MIGRATION.md)
- [Example mod](example-mod)
- JavaDoc: run `gradlew.bat javadoc`, then open `build/docs/javadoc/index.html`

## Verification status
Nothing in this release has been verified by a full Gradle build or in Minecraft.

## License
All Rights Reserved, see [LICENSE.txt](LICENSE.txt). Using this code in other projects
needs the copyright holder's written permission.