# Week 15 Evidence — MVC: Tidy the Debt, Then Put a Window on It

**Rule of the sheet:** every number goes next to the command that produced it. A number without
its command earns half marks. Run everything from the project root after `mvn -q compile`.
Each section says which tree to run it on. If you have already moved past that tree,
`git stash`, check out the commit, measure, and come back.

```bash
J() { jshell --class-path target/classes "scripts/$1" 2>/dev/null; }      # run one .jsh script
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough15.txt 2>/dev/null; }
```

---

## 0. Part 0 — does JavaFX work on your machine? (starter)

```bash
mvn clean test
# Tests run: 225, Failures: 0, Errors: 0, Skipped: 0
# BUILD SUCCESS

mvn javafx:run
# Environment-check window opened successfully (confirmed December 6, 2026).
# BUILD SUCCESS after closing the window.
```

**0.1** Copy the second line of the window.

> `JavaFX 21.0.5+1 on Java 26.0.2.1`

**0.2** JavaFX is not part of the JDK. Which two lines of `pom.xml` bring it in, and why does the
same `pom.xml` work on Windows, macOS and Linux?

> The two dependency declarations are `<artifactId>javafx-controls</artifactId>` and `<artifactId>javafx-fxml</artifactId>`, both under `org.openjfx`. Maven resolves the platform-specific JavaFX libraries for the operating system; this Windows run downloaded the `-win.jar` artifacts.

---

## 1. BEFORE US-12.1 — the compass (starter)

```bash
J compass.jsh
grep -n '"ease"' src/main/java/dungeonforge/generate/LevelGenerator.java
```

**1.1** Write the four numbers and the line number.

> Measured with `J compass.jsh`: `doors 3094   wrong-way-back 0   levels 200   undrawable 100`. The `grep -n '"ease"'` command printed nothing, so there is no matching line number in this project.

**1.2** 380 doors lead back the wrong way. Using the line you found, say which direction they
lead back, and what a player feels.

> The worksheet's 380 wrong-way doors do not apply to this project: the measured count is 0, and `opposite()` already maps east to west and west to east. A misspelled reverse exit such as `ease` would leave the expected east exit unavailable when the player tried to return.

**1.3** Week 10 has a test called `everyDoorLeadsBothWays`. It passes on this tree. Read it and say
in one sentence why it cannot catch this bug.

> `everyDoorLeadsBothWays` checks `containsValue(from)`, so it proves that some exit returns to the original room without checking whether that exit has the correct opposite direction.

**1.4** 149 of 200 levels are "undrawable": no flat grid puts every room on its own square with
every door one step in its direction. Which shape is undrawable even with the typo fixed, and why?

> The ring is undrawable even with correct reverse directions because `RingGenerator.connectRooms()` connects every room north to the next and the last north back to the first; repeated northward steps cannot return to the starting square on a flat grid. This project's measured total is 100 undrawable levels out of 200, rather than the worksheet's 149.

---

## 2. BEFORE US-12.2 — the small debts (end of US-12.1)

```bash
J compass.jsh
printf 'look\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c '] >'
J dice.jsh
J meter.jsh
```

**2.1** Write the compass line, then the three results.

>doors 3024   wrong-way-back 0   levels 200   undrawable 0
3
crypt_warden attack 9
hoarfrost_elk attack 5
warnings 1

**2.2** Three commands went in and the console showed `0` prompts. `Main` calls `session.prompt()`
on every pass. Where does the prompt go?

>My version already prints all three prompts using System.out.print(session.prompt()). The worksheet describes a version that calls session.prompt() but discards the returned string.

**2.3** `crypt_warden` is `2d6+3`. What is the true average, and where did the missing point go?

>The true average of 2d6+3 is 10. Integer division rounds each die’s average down to 3 before multiplying, producing 2 × 3 + 3 = 9 instead of 2 × 7 / 2 + 3 = 10.

**2.4** Week 12's test asserts that the warden's attack is 9. After US-12.2 it asserts 10. Was the
old test wrong, or was it right about a different program?

>The old test accurately described the implementation’s behavior, but its expected value preserved the rounding bug rather than the intended dice average.

**2.5** After US-12.2, run the three commands again.

```bash
printf 'look\nstatus\nquit\n' |
  java -cp target/classes dungeonforge.Main 2>/dev/null |
  grep -c '] >'
# 3

jshell --class-path target/classes scripts/dice.jsh 2>/dev/null
# crypt_warden attack 10
# hoarfrost_elk attack 6

jshell --class-path target/classes scripts/meter.jsh 2>/dev/null
# warnings 2
```

---

## 3. BEFORE US-12.3 — can the game be won? (end of US-12.2)

```bash
ALL() { find src/main/java -name '*.java' -exec python3 scripts/codeonly.py {} \; ; }
ALL | grep -c 'EventType.DELVE_SURVIVED'
WALK | grep -c 'VICTORY'
WALK | tail -6
```

**3.1** Write the two numbers and paste the tail.

> Measured before US-12.3: publisher count `0`; VICTORY count `0`.

```text
[Exploring | HP 39/80] >
  You lay down your pack.
  === YOU leave the dungeon behind === 'quests' for your record, or 'quit'.

  Delver  HP 39/80  ATK 15  DEF 9  Gold 894  XP 447  Carry 19.6/60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)  wearing Scorched Plate
  Actions this session: 108   |   undo stack depth: 25
```

**3.2** After US-12.3, the same three commands.

> Measured after US-12.3: publisher count `1`; VICTORY count `1`.

```text

[Game Over | HP 39/80] >
  You lay down your pack.

  Delver  HP 39/80  ATK 15  DEF 9  Gold 1114  XP 447  Carry 19.6/60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)  wearing Scorched Plate
  Actions this session: 108   |   undo stack depth: 25
```

**3.3** `AchievementSystem` and `CombatLog` both handle `DELVE_SURVIVED`, and neither changed in
US-12.3. What does that tell you about the Observer pattern you built in Week 5?

> The new victory publisher activates both existing observers without changing either one. The model publishes what happened; each observer independently decides how to respond, so the Survivor achievement and daylight message work through the existing event bus.

Validation: `mvn test` — **246 tests, 0 failures, 0 errors, 0 skipped** (238 existing plus eight US-12.3 tests). This project's suite is larger than the starter's expected 235. `WALK` wins once on the default seed, adds the hoard's 220 gold (894 → 1114), and awards Survivor. The eight new tests cover floor and pack unlocking, floor precedence, ordinary locks, one-time payout/event publication, dead/finished guards, all three ending messages, and blocked movement/undo/hourglass after victory.

---

## 4. Observer — US-12.4 (measure 4.1 on the end of US-12.3, before any code)

```bash
J transcript.jsh
WALK | md5sum
```

**4.1** Write both.

> Before US-12.4, measured on US-12.3 commit `b946d00`: `J transcript.jsh` printed `transcript lines 286   repeated-in-a-row 11`. `WALK | md5sum` printed `e4a2d18546e39547cfe1a5dd233f39a2`.

**4.2** 51 lines repeat the line before them. Open `GameSession.TranscriptRecorder` and name the
missing line. Which events trigger it?

> This project's recorder already calls `formatter.clear()` after each event; the starter's missing-line defect and count of 51 do not apply. Without that clear, an event that formats no line (such as `XP_GAINED`, `GOLD_GAINED`, or the new `TURN_ENDED`) could append the formatter's previous line again. The new regression test confirms that these silent events add nothing.

**4.3** After US-12.4, the same two commands.

> `J transcript.jsh`: `transcript lines 286   repeated-in-a-row 11`. `WALK | md5sum`: `e4a2d18546e39547cfe1a5dd233f39a2`. A direct `cmp` of before/after console output also exits 0: byte-identical.

**4.4** One repeat is left. Find it and say whether it is a bug.

> This project has 11 adjacent repeats, not one. Ten are repeated movement messages (`You go west/east/south/north.`); the other is `Frost Wight is now hunting.` at transcript line 166. These are messages from separate game events, not stale formatter output. Identical text alone is not a reason to delete a transcript line.

**4.5** The transcript lost 50 lines and the console printed the same bytes. Why did the console
never have the bug?

> No lines were lost in this project because both the console printer and transcript recorder already clear their formatter after each event. The console never retains an old line for a later silent event to reprint. `TURN_ENDED` uses CombatLog's existing silent default case, so it changes neither output.

**4.6** `GameViewModel` refreshes on `TURN_ENDED` and on nothing else, even though a fight
publishes a dozen events. Give the reason in terms of what a refresh in the middle of a turn
would show.

> A mid-turn refresh could mix old and new state: damage might have changed HP while monster responses, rewards, undo restoration, or the game-state transition are still pending. `TURN_ENDED` is published after `syncState()`, so each command produces one consistent final-state refresh, including refused commands and commands whose changes have no individual event. `watch(session)` performs the initial pull; later refreshes happen only at the turn boundary.

Validation: `mvn test` — **268 tests, 0 failures, 0 errors, 0 skipped** (246 existing plus the 22 supplied US-12.4 tests). Only the US-12.4 section of `MvcTest.java` is included; later-story tests remain deferred. Added `GameViewModel`, immutable `MapSnapshot`/`PackNode`, and the end-of-turn event. No game rules or widgets changed.

---

## 5. Composite — the window (end of US-12.5)

```bash
G=src/main/java/dungeonforge/gui
for f in DungeonView MapPainter; do
  python3 scripts/codeonly.py $G/$f.java | grep -c 'GameSession\|runLine\|getPlayer\|getContext\|dungeonforge.core'; done
find src/main/java -name '*.java' ! -path '*/gui/*' -exec python3 scripts/codeonly.py {} \; | grep -c 'import javafx'
mvn javafx:run
```

**5.1** Write the three numbers.

> `0`, `0`, `0`: neither view class reaches into the game model, and no non-GUI production class imports JavaFX.

**5.2** Play `walkthrough15.txt` in the window: arrows/WASD and Space where you can, a click on a
gold square at least once, typing only where you must. Count each.

> Windows check confirmed by Mo on December 9, 2026: all panels appeared and resized correctly; typing `equip sword`, pressing Esc, moving north with ↑, and attacking with Space worked. Full walkthrough input counts and a manual gold-door click have not yet been recorded; the earlier automated UI walkthrough is separate evidence.

**5.3** Two classes could be called "the controller" this week. Name both, and say which one MVC
means.

> `DungeonView` is the FXML controller: it wires widgets, bindings, and input events. `PlayController` is the MVC controller: it translates input into commands for the shared game session. The FXML name describes a JavaFX wiring role; MVC means the input-to-model role.

**5.4** The pack panel is a `TreeView`, and `PackNode` builds it with one recursive method that
never asks what kind of item it is holding. Which Week 13 method makes that possible, and what does
a locked chest show?

> `Item.children()` returns the iterator used recursively for every item. Leaves return an empty iterator; containers expose their children. A locked chest returns an empty iterator, so the tree shows its locked label with no contents until it is unlocked.

Validation: `mvn clean test` — **283 tests, 0 failures, 0 errors, 0 skipped** (268 existing plus the 15 supplied US-12.5 tests). A separate headless JavaFX smoke check loaded the real FXML/CSS, checked health/pack bindings, keyboard dispatch, typing isolation, Esc, Send and resizing, and drove the walkthrough through the actual view to victory using keyboard events, a mouse click and text submissions. This automated check is separate from the pending Windows play-through in §5.2. No production code outside `gui` changed.

---

## 6. Strategy — controller and look (end of US-12.6)

```bash
diff <(git show 39bf791:src/main/java/dungeonforge/gui/MapPainter.java | sed -n '/void drawTile/,/^    }/p') \
     <(sed -n '/void drawTile/,/^    }/p' src/main/java/dungeonforge/gui/TilesRenderer.java)
python3 scripts/codeonly.py src/main/java/dungeonforge/gui/DungeonView.java | grep -c 'PlayController\|ReplayController'
mvn javafx:run -Djavafx.args="--replay=scripts/walkthrough15.txt"
```

**6.1** How many lines does the `diff` print, and what is the one difference?

> 4 output lines (`1c1`, the old declaration, `---`, and the new declaration). Only the declaration changes from `private void drawTile(...)` to `@Override public void drawTile(...)`; the method body is unchanged.

**6.2** Write the grep count.

> `0`: the view refers to `GameController`, not the concrete play/replay classes.

**6.3** In the window: press Space sixty times. Which level and which mode are you in? Switch to
`play` and press an arrow. What happens, and which pattern decided it?

> Automated headless JavaFX check, using the real window event filter: after 60 Space presses, Level 3: Frost, room `L3R7`, mode `Combat`. Switching to `play` changes the help and input strategy without replacing the session. Pressing ↑ submits `north`; the room stays `L3R7` because Combat State refuses movement. Strategy chooses the meaning of the key; State decides whether the resulting command is allowed. Windows confirmation by Mo on December 9, 2026: all four checks passed—60 replay steps reached the expected location/mode; switching among `ascii`, `fog(tiles)`, and `tiles` worked; selecting `play` restored manual control; ↑ was refused during combat, and Space attacked under player control.

**6.4** `FogOfWarRenderer` holds another `TileRenderer` and adds a rule in front of it. Which
earlier pattern is that shape, and what is it doing differently from the Week 9 one?

> Decorator. `FogOfWarRenderer` wraps any `TileRenderer`, filters visibility, and delegates drawing. Week 9 decorated weapons to add damage/description behavior; this wrapper changes presentation visibility without changing items or game rules. The painter also hides corridors if either endpoint is hidden.

---

## 7. The receipt — what did a whole GUI cost the model? (end of US-12.6)

```bash
git diff --stat b946d00 -- src/main/java ':!src/main/java/dungeonforge/gui'
ls src/main/java/dungeonforge/gui | wc -l
bash scripts/verify_wk15.sh | tail -1
```

**7.1** Paste the `--stat` output and the two other results.

> Measured against the US-12.3 commit `b946d00`:

```text
 src/main/java/dungeonforge/events/EventType.java    | 1 +
 src/main/java/dungeonforge/session/GameSession.java | 1 +
 2 files changed, 2 insertions(+)

15
55 / 55
```

Validation: `mvn clean test` — **293 tests, 0 failures, 0 errors, 0 skipped**. The verification script now expects this repository's actual total (the starter's 282 plus 11 pre-existing tests). The supplied ten US-12.6 tests are included. A separate headless JavaFX smoke check verified actual FXML/CSS loading, toolbar selection and help updates, 60 replay key events, live takeover, resumed victory, log/transcript equality, comment/blank script filtering, stopping after quit, and fog hiding corridors to hidden rooms.

**7.2** Of those 12 lines, how many are comments, and what do the rest do?

> The worksheet anticipates 12 lines, but this implementation adds only 2 outside `gui`, with 0 comment lines: one adds `TURN_ENDED` to `EventType`, and one publishes it after `syncState()` in `GameSession.runLine`. All GUI, replay, and rendering behavior lives in the GUI package.

---

## 8. The honest accounting

**8.1** One thing MVC bought, with a number from §7. One thing it cost, with a number from §5
or §4.

> MVC bought a second interface and interchangeable input/rendering strategies with only 2 added production lines outside `gui` (§7). It cost an observable presentation layer: the 22 US-12.4 tests check snapshots, properties, notifications, and synchronization (§4).

**8.2** Hours per story, actual:

| Story | Points | Hours |
|---|---|---|
| US-12.1 | 3 | |
| US-12.2 | 2 | |
| US-12.3 | 2 | |
| US-12.4 | 3 | |
| US-12.5 | 3 | |
| US-12.6 | 3 | |

**8.3 Retro line.** One sentence: what would you tell yourself on day one of this course?

> ✍️ _your answer_
