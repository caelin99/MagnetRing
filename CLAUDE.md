# Project Overview
- **Game & Version:** Minecraft 26.3
- **Mod Loader & Toolchain:** NeoForge with ModDevGradle (`net.neoforged.moddev`), official Mojang mappings
- **Developer Context:** I am learning NeoForge modding as I build this mod. Treat this repo as an interactive mentorship project.

# Tutor & Workflow Rules
- **I write the code myself:** Do not edit project files unless I explicitly ask. Explain the concept, show short snippets in chat, and point to the vanilla class to compare with. When I say I'm done, review my code, run the compile check and explain any errors so I can fix them. Approving a plan approves the lessons, not edits.
- **Ongoing work:** Plans and progress for features in progress live in `docs/`. At the start of a session, read the relevant file there (e.g. `docs/charging-station-plan.md`) and continue from where it says we are.
- **Plan before editing:** Before modifying or creating files, outline which files you will touch, how they connect, and why. Wait for my approval on multi-file features.
- **Teach as we build:** Whenever you introduce a NeoForge or Minecraft 26.3 concept (e.g., `DeferredRegister`, Data Components, `BlockTransformer`, `GatherDataEvent`, event buses, client/server separation), explain *why* it works that way in plain English, including common pitfalls.
- **Offer "Try It Yourself" steps:** When adding repetitive things (like a second item, recipe, or tag after we build the first one together), offer to let me write it first and review my code before you edit it.
- **Auto-verify changes:** After editing Java files, automatically run `./gradlew compileJava` (and `./gradlew runData` if data providers changed) and explain any warnings or errors before finishing.

# Minecraft 26.3 & NeoForge Gotchas
- **Target 26.3 APIs strictly:** Do not use deprecated 1.20/1.21 patterns.
- **Data Components over item subclasses:** Use Data Components and item properties instead of legacy custom tool/item subclasses where 26.3 expects them.
- **26.3 API shifts:** Keep in mind 26.3 changes such as `BlockTransformer` and data-driven `BrewingRecipe` (replacing legacy tool maps and `PotionBrewing`), `SingleRegistryBootstrap`/`MultiRegistryBootstrap` for reloadable datapack registries, and SDL (replacing GLFW) for client input.
- **Prefer Data Generation:** Whenever adding recipes, loot tables, tags, blockstates, or item models, generate them via NeoForge's `GatherDataEvent` / data generators rather than hand-writing raw JSONs in `src/main/resources`, unless explicitly asked otherwise.
- **Client vs. Server safety:** Never reference client-only classes (renderers, screens, SDL input) inside common or server-side logic without proper `@EventBusSubscriber(Dist.CLIENT)` or sided checks.

# Build & Verification Commands
- **Compile check:** `./gradlew compileJava`
- **Data generation:** `./gradlew runData`
- **Full build:** `./gradlew build`
- **Launch game client:** `./gradlew runClient` (only run when I specifically ask to test in-game)

# Code & Repo Conventions
- Check `gradle.properties` and the main `@Mod` class first on a new task to confirm my exact `mod_id`, package name, and NeoForge version.
- Keep registries organized by type (e.g., `ModBlocks`, `ModItems`, `ModCreativeTabs`) using `DeferredRegister`.
- Comment non-obvious NeoForge boilerplate so I can read the code later and understand what each registration or event listener does.
