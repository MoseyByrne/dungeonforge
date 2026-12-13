# DungeonForge

CIS-18 semester project — a turn-based dungeon crawler built one design pattern at a time.

Textbook: Freeman & Robson, *Head First Design Patterns*, 2nd ed.

## Status

**Week 15 · Sprint 12 — Playable in JavaFX and the console**

Explore four dungeon levels, fight monsters, and collect enchanted gear. Find the Tyrant’s Key
and unlock the Tyrant’s Hoard in Winterfell to win.

Run `mvn javafx:run` to open the game window. You can play with the keyboard, mouse, or typed
commands, switch map styles, and take control during a replay.

**Week 15 verification** — All 294 tests and 55 acceptance checks passed.
[View the victory screenshot](docs/screenshots/week15/victory.webp) · [Review the lab evidence](docs/evidence.week15.md)

## Run it

```bash
mvn test          # should be green
mvn exec:java     # prints the banner
```

Requires **JDK 21**.

## Project process

| Thing | Where |
|---|---|
| Definition of Done | `docs/definition-of-done.md` *(supplied)* |
| Product backlog | `docs/backlog.md` *(supplied)* and GitHub Issues |
| This week's sprint | `docs/sprint-00-plan.md` *(supplied)* |
| Next week's sprint | `docs/sprint-01-plan.md` *(supplied)* |
| Board | GitHub Projects |
| Retrospectives | `docs/retro/` |
| Backlog seeding | `bash scripts/seed-backlog.sh` |

> Through Week 5 the Agile artifacts are **supplied**, and your job is to run the sprint and
> read them critically. You write your first user stories in Week 6, once you have read
> about fifteen good ones.

### Branch naming

```
week-NN-pattern     pattern work        e.g. week-03-singleton
feature/<name>      a capability
fix/<name>          a defect
chore/<name>        build, CI, tooling
docs/<name>         documentation
```

### Commit messages

[Conventional Commits](https://www.conventionalcommits.org/): `feat:` `fix:` `docs:`
`test:` `refactor:` `chore:`

### The weekly loop

1. Pull the top story off the Sprint Backlog
2. `git switch -c week-NN-pattern`
3. Build it in small commits
4. Open a PR — the template *is* the Definition of Done
5. Wait for CI to go green
6. Self-review, merge, tag
7. Retro

## Pattern map

Follow the class links to see how each pattern works in DungeonForge.

| Week | Pattern | Where it lives | Why it fits |
|---|---|---|---|
| 3 | Singleton | [GameConfig](src/main/java/dungeonforge/config/GameConfig.java), [RandomSource](src/main/java/dungeonforge/config/RandomSource.java) | The game loads one set of settings and shares one seeded random number generator. Repeating the same seed and actions makes a run reproducible. |
| 4 | Factory Method / Abstract Factory | [RoomPopulator](src/main/java/dungeonforge/factory/RoomPopulator.java), [ThemeKit](src/main/java/dungeonforge/factory/ThemeKit.java) | Each room type overrides `createEncounter()` to choose an encounter. A theme kit supplies matching monsters, bosses, loot, and room descriptions. |
| 5 | Strategy / Observer | [CombatStrategy](src/main/java/dungeonforge/behavior/CombatStrategy.java), [EventBus](src/main/java/dungeonforge/events/EventBus.java) | A wounded monster can switch tactics and flee. The combat log and quest tracker can each react to the same event without combat code calling either one. |
| 7 | Command | [Command](src/main/java/dungeonforge/commands/Command.java), [CommandHistory](src/main/java/dungeonforge/commands/CommandHistory.java), [TurnSnapshot](src/main/java/dungeonforge/commands/TurnSnapshot.java) | Each action is an object. The history records commands, and undo restores the turn as it was before the player acted and the monsters responded. |
| 8 | State | [GameState](src/main/java/dungeonforge/states/GameState.java), [MonsterState](src/main/java/dungeonforge/states/MonsterState.java) | The game state decides which commands are available, so movement is blocked during combat. A monster’s state decides whether it can act and which state comes next. |
| 9 | Decorator | [WeaponDecorator](src/main/java/dungeonforge/items/WeaponDecorator.java), [FlamingWeapon](src/main/java/dungeonforge/items/FlamingWeapon.java), [VampiricWeapon](src/main/java/dungeonforge/items/VampiricWeapon.java) | Wrapping a weapon adds effects one at a time. A sword can gain both fire damage and life steal without a separate class for every combination. |
| 10 | Template Method | [LevelGenerator](src/main/java/dungeonforge/generate/LevelGenerator.java), [RingGenerator](src/main/java/dungeonforge/generate/RingGenerator.java) | `generate()` fixes the order of level creation, population, and reachability checks. Each generator defines how to connect rooms, such as closing a ring. |
| 12 | Adapter / Facade | [LegacyBestiaryAdapter](src/main/java/dungeonforge/legacy/LegacyBestiaryAdapter.java), [GameSession](src/main/java/dungeonforge/session/GameSession.java) | The adapter translates legacy records into monster definitions. The facade lets the console and GUI start a game and submit commands without wiring up the world, parser, or event bus. |
| 13 | Composite / Iterator | [Item](src/main/java/dungeonforge/items/Item.java), [Chest](src/main/java/dungeonforge/items/Chest.java), [CompositeIterator](src/main/java/dungeonforge/core/CompositeIterator.java) | A chest and a single item share the `Item` interface. The iterator walks nested contents depth first, so callers can inspect loot without writing their own recursion. |
| 14 | Pipeline / Proxy | [DamagePipeline](src/main/java/dungeonforge/damage/DamagePipeline.java), [LockedChest](src/main/java/dungeonforge/items/LockedChest.java) | Damage passes through state, range, defense, and minimum damage rules in order. A locked chest hides its contents and value until the matching key opens it. |
| 15 | MVC (compound) | [GameSession](src/main/java/dungeonforge/session/GameSession.java), [PlayController](src/main/java/dungeonforge/gui/PlayController.java), [GameViewModel](src/main/java/dungeonforge/gui/GameViewModel.java), [DungeonView](src/main/java/dungeonforge/gui/DungeonView.java) | In play mode, the controller turns Space into `attack`. The session runs the turn, the view model observes events, and the JavaFX view updates through bindings. |
