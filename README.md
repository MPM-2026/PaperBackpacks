# MPM plugin template

Starting point for plugins on the MPM server (Paper 26.3, Java 25).

## Setup

You need [JDK 25](https://adoptium.net/) and Git. I'd recommend IntelliJ IDEA (the free Community edition is fine), but it's not required. You only need it for hot swap.

1. Click **Use this template → Create a new repository**, set the owner to **MPM-2026**, and name it after your plugin.
2. Clone it and rename the example plugin (on Windows, use Git Bash):

   ```bash
   ./rename.sh CoolPlugin io.github.yourname.coolplugin
   ```

   The name is one CamelCase word. For the package, use something that's yours, like `io.github.<github-name>.<plugin>`.
   Commit and push the result. After that you can delete `rename.sh`.

   To rename by hand instead, change `rootProject.name` in `settings.gradle.kts`, move the package folder under `src/main/java`, rename the main class, and update `main:` in `plugin.yml`.

## Testing

From the project folder:

**macOS / Linux**

```bash
./gradlew runServer
```

**Windows**

```powershell
.\gradlew runServer
```

In IntelliJ you can also double-click **runServer** in the Gradle panel, under Tasks → run paper.

This downloads Paper, builds your plugin, and starts a test server in `run/`. The first time, it stops and asks you to accept the EULA. Read <https://aka.ms/MinecraftEULA>, set `eula=true` in `run/eula.txt`, and run it again.

Then join `localhost` from Minecraft 26.3. Type `op <your-name>` in the server console to give yourself op, and `stop` to shut the server down.

The test server uses the same settings (`dev-server/server.properties`) and plugins (`downloadPlugins` in `build.gradle.kts`) as the real server. The `run/` folder is never committed. To get the shared settings again, delete `run/server.properties`.

### Hot swap (IntelliJ)

Hot swap loads your code changes into the server while it's running, so you don't have to stop it, rebuild, and rejoin every time you change something.

Start runServer with **Debug** instead of Run: right-click it in the Gradle panel. When you change code, build the project (Cmd/Ctrl+F9) and accept "reload changed classes". The server runs on JetBrains Runtime, so you can add methods and fields without restarting.

You still need a restart if you change `plugin.yml`, or code that only runs in `onEnable`, like registering a new command or listener.

## Shipping

Merge into `main` and push. The server pulls `main` and builds it on its own, so don't send jar files around.

GitHub Actions builds every push. If the build fails, fix it before merging to `main`, or your update won't reach the server.

Don't change the jar name (`archiveFileName` in `build.gradle.kts`). The server looks for `build/libs/<PluginName>.jar`. In game, `/version <PluginName>` shows which commit is running.

If you need a library besides Paper and Adventure, ask first, because it has to be bundled into the jar.
