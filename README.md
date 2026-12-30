# Create: Balanced Flight

Powered creative flight around the Flight Anchor, a Create machine that needs a lot of rotational force.

- **Flight Anchor**: lets everyone nearby fly, one block further for each RPM. By default it only works in the
  Overworld. On a Create Aeronautics ship it follows the ship.

Off by default, for those who want them:

- **Ascended Flight Ring**: creative flight anywhere, worn with Curios or Accessories. Without either of them it stays
  disabled.
- **Gliding**: jump in the air to glide, hold sprint and forward for free rockets, Ctrl + C to take off from the ground.
  Each has its own option, for the ring and for the anchor. Normal elytras are not changed.

Everything can be changed in `config/balanced_flight.toml`. In multiplayer the server's settings count.

Built from one source tree for NeoForge and Forge with [Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loader | Create |
|---|---|---|
| 1.21.1 | NeoForge | 6.0.10 or newer |
| 1.20.1 | Forge | 6.0.8 or newer |

GeckoLib is required. Curios, Accessories and Sable are optional.

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :1.21.1-neoforge:runClient
```

## Credits

The Create 6, 1.21.1 and Sable work in the
[Flight Fix & Extensions](https://www.curseforge.com/minecraft/mc-mods/create-balance-flight-fix-extensions) fork and in
jreynolds72's 1.21.1 port were a big help for this version.
