# WelcomeMOTD

Sends players a private message in chat when they join a Paper or Folia server. See [Modrinth](https://modrinth.com/plugin/welcomemotd) for setup and [config.yml](src/main/resources/config.yml) for the defaults.

## How it works

The join listener schedules the message on the player. When the delay is up it checks the current config and sends each message the player has permission to see, in file order. `MessageUtils` expands PlaceholderAPI placeholders if it's installed, converts legacy colors and passes the result to MiniMessage.

`/wmotd test` uses the same code without the delay. `/wmotd reload` only replaces the current config if the new one loads successfully.

## Updating from DreiMotd

Remove the old jar before starting the server. If `plugins/WelcomeMOTD/config.yml` doesn't exist, the plugin copies `plugins/DreiMotd/config.yml` and leaves the original alone. The old commands and permissions still work.

## Building

Run `./gradlew build` with JDK 21. The jar in `build/libs` targets Paper 1.21. To check a newer API, run `./gradlew build -Ppaperapi=26.4.1.build.74-alpha` with JDK 25.

## Publishing

Set `version` in `gradle.properties` and add a matching heading to [CHANGELOG.md](CHANGELOG.md). Check the jar and changelog with `./gradlew publishModrinth -PdryRun=true`. Run `./gradlew publishModrinth` to upload it with `MODRINTH_TOKEN` or `modrinthToken` in `~/.gradle/gradle.properties`. Development builds ending in `-dev` always run dry.

## License

[GPL-3.0-only](LICENSE). The [Lucide icon](https://lucide.dev/icons/message-square-text) has its own [license](branding/LICENSE).
