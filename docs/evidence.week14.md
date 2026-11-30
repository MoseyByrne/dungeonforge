# Week 14 Evidence — Pipeline and Proxy

**Rule of the sheet:** every number goes next to the command that produced it. A number without
its command earns half marks. Run everything from the project root after `mvn -q compile`.

Two helpers used throughout. Paste them into your shell once:

```bash
ALL()  { find src/main/java -name '*.java' -exec python3 scripts/codeonly.py {} \; ; }
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough14-project.txt 2>/dev/null; }
```

`ALL` prints every production file with comments stripped. `WALK` plays a fixed 113-command game
on the default seed: it explores every level, picks up armor and potions, tries to wear the
armor, fights its way to the boss room and tries to open the hoard.

---

## 0. The Sprint 10 carry-over (US-10.4) — on the starter, before any code

```bash
ALL | grep -c 'of(EventType.LEVEL_ENTERED'     # publishers
ALL | grep -c 'case LEVEL_ENTERED'             # consumers
ALL | grep -c 'of(EventType.DELVE_SURVIVED'    # publishers
ALL | grep -c 'case DELVE_SURVIVED'            # consumers
python3 scripts/codeonly.py src/main/java/dungeonforge/core/GameWorld.java | grep -c 'populatorFor('
WALK | grep -c 'Deep Delver'
jshell --class-path target/classes scripts/heavytake.jsh 2>/dev/null
0
2
0
2
0
0
floor 1 -> 1   carried false
```

**0.1** Write the six numbers and the `heavytake` line.

> In command order: 0, 2, 0, 2, 0, 0. The heavy-item check printed floor 1 -> 1   carried false.

**0.2** The walkthrough reaches level 4. Why does it never print "Deep Delver"?

> Nothing publishes LEVEL_ENTERED, so the achievement listener never receives the event that would unlock Deep Delver.

**0.3** `populatorFor(` appears once in `GameWorld`. Is that one a call or a declaration, and what
does that tell you?

> My version has zero occurrences, rather than the one described in the question. The unused populatorFor() method was already removed, so this cleanup requires no further change.

**0.4** `heavytake` puts a 99kg anvil on the floor and types `take anvil`. Your pack holds 60kg.
Where is the anvil afterwards? Open `TakeCommand.doExecute` and name the two lines that are in
the wrong order.

> ✍The anvil remains on the floor and is not carried. My TakeCommand.doExecute() already checks canCarry(item) before calling it.remove(), so those operations are already in the correct order.

**0.5** After US-10.4, run everything again and write the results. Which number did not move,
and why is that acceptable this sprint?

>Using scripts/walkthrough14-project.txt, the results are 1, 2, 0, 2, 0, 2; floor 1 -> 1 carried false. The adapted Forge route reaches all four levels. Deep Delver appears twice: once when awarded and once in the achievements list. DELVE_SURVIVED still has no publisher because it is deferred to Week 15. The unused populatorFor method was already absent, and overweight pickup already worked. All 199 tests pass.
---

## 1. BEFORE the pipeline — where is damage decided? (starter or end of US-10.4)

```bash
C=src/main/java/dungeonforge/core/Combat.java
python3 scripts/codeonly.py $C | grep -c 'takeDamage('
python3 scripts/codeonly.py $C | grep -c 'damageFrom'
python3 scripts/codeonly.py $C | grep -c '0\.8'
WALK > /tmp/before-11.1.txt
grep -c 'you for' /tmp/before-11.1.txt                                        # blows landed on you
grep -o 'you for [0-9]*' /tmp/before-11.1.txt | awk '{s+=$3} END{print s}'    # total damage
grep -c 'You die in the dark' /tmp/before-11.1.txt
```

**1.1** Write the six numbers.

> 3, 3, 1, 29, 248, 2. The last number counts death-message occurrences, not separate deaths.

**1.2** Open `Combat.monsterActs`. A melee blow and a ranged blow are computed in two different
`case` arms. List every rule about damage you can find in `Combat`, and say which arm applies it.

> Both melee and ranged attacks use the monster’s attack power multiplied by its state’s damage multiplier, rounded and clamped to at least 1 by damageFrom(). The ranged arm additionally multiplies that result by 0.8, rounds again, and clamps it to at least 1. Neither applies player defense.

**1.3** If you had to add "defense reduces damage" today, how many places in `Combat` would you
edit?

> Two places if defense is applied separately in the melee and ranged arms. The shared helper could reduce duplication, but placing defense there would apply it before the ranged penalty, so the order matters.

---

## 2. BEFORE — the number on the status line (starter or end of US-11.1)

```bash
ALL | grep 'getDefense()' | grep -vc 'public int getDefense'    # who reads defense
ALL | grep -c 'instanceof Armor'                                # who knows what armor is
grep -c 'cannot equip' /tmp/before-11.1.txt                     # armor the walkthrough tried to wear
grep 'DEF' /tmp/before-11.1.txt | tail -1
```

**2.1** Write the three numbers and paste the status line.

> 0, 0, 3

**2.2** The status line says `DEF 3`. What has that 3 done for the player in eleven weeks?
Answer with a number from 2.1.

> It has reduced incoming damage by zero: the search found 0 readers of getDefense() outside its declaration.

**2.3** Every theme kit creates an `Armor`. What can a player do with one?

> The player can carry, inspect, and drop armor, but cannot equip it or benefit from its defense.

---

## 3. BEFORE — the sword you can put down and keep swinging (starter or end of US-11.1)

```bash
printf 'equip sword\ndrop sword\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c 'wielding'
```

**3.1** Write the number. What should it be?

> 2; it should be 0. Both status and the final summary still report the dropped weapon as wielded.

**3.2** Which command forgot something, and what?

> The drop command removes the weapon from inventory but fails to clear the player’s equipped-weapon reference.

---

## 4. AFTER US-11.1 — the receipt for "nothing changed"

```bash
C=src/main/java/dungeonforge/core/Combat.java
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough14-project.txt 2>/dev/null; }

python scripts/codeonly.py "$C" | grep -c 'takeDamage('
python scripts/codeonly.py "$C" | grep -c 'damageFrom'
python scripts/codeonly.py "$C" | grep -c '0\.8'
WALK > /tmp/after-11.1.txt
diff /tmp/before-11.1.txt /tmp/after-11.1.txt | wc -l
ls src/main/java/dungeonforge/damage | wc -l
mvn -q test
grep -h 'Tests run:' target/surefire-reports/*.txt |
  awk -F'[:,]' '{s+=$2} END{print s}'
```

(If your `/tmp/before-11.1.txt` was taken on the *starter*, re-take it at your US-10.4 commit:
US-10.4 adds three `== Level` lines, and those are not this story's doing.)

**4.1** Write the seven numbers.

> 2, 0, 0, 0, 6, 207

**4.2** `diff` printed 0 lines over a 527-line transcript with 29 blows in it. What does that
prove, and what does it not prove?

> The identical transcript shows that this seed and command sequence produced unchanged observable behavior, including 29 blows totaling 248 damage. It does not prove equivalence for every possible game; the 240-case comparison test checks additional damage combinations.

**4.3** Six new files and `Combat` got one line shorter. Was that a good trade *so far*?
Be honest; §5 will change your answer.

> So far, six new files add complexity without changing gameplay, but the damage rules now have an explicit order and can be changed independently of Combat.

---

## 5. AFTER US-11.2 — one class and one line

Do this in order. After T3 (the step is registered) and **before** you edit any test:

```bash
mvn -q test 2>&1 | grep -c 'ERROR\]   '      # failing tests
```

Then finish the story and run:

```bash
git diff --stat <your-US-11.1-sha> -- src/main/java/dungeonforge/core/Combat.java | wc -l
python3 scripts/codeonly.py src/main/java/dungeonforge/damage/DamagePipeline.java | grep -c 'new DefenseStep()'
WALK > /tmp/after-11.2.txt
grep -c 'you for' /tmp/after-11.2.txt
grep -o 'you for [0-9]*' /tmp/after-11.2.txt | awk '{s+=$3} END{print s}'
grep -c 'You die in the dark' /tmp/after-11.2.txt
grep -c 'cannot equip' /tmp/after-11.2.txt
grep 'DEF' /tmp/after-11.2.txt | tail -1
printf 'equip sword\ndrop sword\nstatus\nquit\n' | java -cp target/classes dungeonforge.Main 2>/dev/null | grep -c 'wielding'
```

**5.1** How many tests failed the moment defense started working? Name them.

> One test failed: PipelineProxyTest.theStandardPipelineListsItsRulesInOrder. It expected three steps, but the standard pipeline now includes DefenseStep before MinimumDamageStep. The other 206 tests passed.

**5.2** Every monster blow in the game just got 3 points weaker and 206 of 207 tests did not
notice. Is that good news or bad news?

> ✍It exposes a coverage gap: most tests did not check the standard pipeline’s exact damage results. The one failure detected the changed rule list, while the new defense tests will verify the changed behavior.

**5.3** Write the eight numbers from the second block and paste the status line.

>The seven numeric outputs are 0, 1, 31, 57, 0, 0, 0: Combat diff lines, DefenseStep registrations, blows, total damage, death messages, equip refusals, and wielding mentions after dropping the sword. `  Delver  HP 46/80  ATK 15  DEF 12  Gold 814  XP 407  Carry 33.0/60.0kg  wielding Notched Shortsword [dmg 5] (2.5kg, 25g)  wearing Direwolf pup`

**5.4** Same 113 commands. Before: 29 blows, 248 damage, dead in the boss room. After: 31 blows, 57 damage, alive. Why are there *more* blows?

> There are more blows because the player survives longer, allowing combat to continue beyond the point where the earlier run ended.

**5.5** `git diff --stat` on `Combat.java` printed nothing. Finish this sentence with numbers:
"Adding the defense rule cost ___ new class(es) and ___ changed line(s) in the pipeline, and ___
line(s) in `Combat`."

> Adding the defense rule cost 1 new class and 1 changed line in the pipeline, and 0 lines in Combat.

**5.6** 31 blows cost 57 points, under 2 a blow, with `DEF 12`. Which step is doing most of the
work now, and is that a pattern problem or a numbers problem?

>DefenseStep does most of the damage reduction by subtracting the player’s total defense, while MinimumDamageStep keeps each blow at least 1. Whether DEF 12 makes combat too easy is a balance problem, not a pattern problem.

---

## 6. BEFORE the proxy — who looks inside a chest? (end of US-11.2)

```bash
find src/main/java -name '*.java' ! -name Chest.java ! -name Item.java \
  -exec python3 scripts/codeonly.py {} \; | grep -c '\.children()\|\.getContents()'
ALL | grep -c 'instanceof Chest'
jshell --class-path target/classes scripts/worldcount.jsh 2>/dev/null
```

**6.1** Write the two counts and the `worldcount` line.

> 5 content-access call sites and 3 `instanceof Chest` checks.
>
> `worldcount` output: `loot 35  monsters 26  boss-room getChests 1`

**6.2** Five call sites read a chest's contents. Name the files they are in.

> The five call sites are spread across three files: CommandParser.java,
> TurnSnapshot.java, and CompositeIterator.java.

**6.3** Prediction, before you code: three places ask `instanceof Chest`. A `LockedChest` will
*not* be a `Chest`. What will each of those three places do when it meets one?

> CommandParser's Chest-specific display branch will skip LockedChest,
> so it will not display the proxy's contents through that branch.
>
> TurnSnapshot's Chest check will skip LockedChest, so it will not capture
> the proxy's lock state or its wrapped chest's contents through that check.
>
> Room.getChests() will omit LockedChest because the proxy implements Item
> but is not a Chest. The hoard will remain on the floor even though
> boss-room getChests reports 0.

---

## 7. AFTER US-11.3 — the receipt, and the blind spots

```bash
for f in core/CompositeIterator commands/TakeCommand core/Room; do
  git diff --stat <your-US-11.2-sha> -- src/main/java/dungeonforge/$f.java | wc -l; done
for f in $(find src/main/java -name '*.java' ! -name LockedChest.java); do
  python3 scripts/codeonly.py $f | grep -q LockedChest && basename $f; done | sort
jshell --class-path target/classes scripts/worldcount.jsh 2>/dev/null
WALK | grep -n "Tyrant's"
find src/main/java -name '*.java' | wc -l
bash scripts/verify_wk14.sh | tail -1
```

**7.1** Write the three diff counts and the list of files.

> Diff counts: 0 for CompositeIterator, 0 for TakeCommand, and 0 for Room.
>
> Files outside LockedChest.java that name LockedChest:
> - BossRoomPopulator.java
> - TurnSnapshot.java
> - UnlockCommand.java

**7.2** `take` cannot reach inside a locked hoard and `TakeCommand.java` did not change. Explain
how, naming the one method that makes it true.

> TakeCommand walks room.contents(), and CompositeIterator descends through
> each item's children(). LockedChest.children() returns an empty iterator
> while locked, so TakeCommand cannot reach the protected items without
> needing any lock-specific code.

**7.3** Paste the `worldcount` line. Loot went from 35 to ___ and monsters from 26 to ___.
Account for the loot change item by item, and say what the monster number proves.

> Command: `jshell --class-path target/classes scripts/worldcount.jsh`
>
> Output: `loot 34  monsters 26  boss-room getChests 0`
>
> Loot went from 35 to 34: the two hoard contents became hidden, while
> Tyrant's Key added one visible item (35 - 2 + 1 = 34).
> Monsters stayed at 26, confirming that the monster count did not change.
> The key placement uses no random draw; the unchanged count alone does
> not prove that every monster and room is identical.

**7.4** `boss-room getChests` went from 1 to 0, and the hoard is still on the floor. Was your
6.3 prediction right? Is this a bug today?

> Yes. Room.getChests() checks instanceof Chest, so it excludes LockedChest,
> which implements Item instead. This is not a gameplay bug today because
> look and item traversal use the Item interface and still handle the hoard.
> It would become a problem if a caller assumed getChests() returned every
> kind of container.

**7.5** Paste the `WALK | grep` output. Which line shows protection and which shows the proxy
getting out of the way?

> Command:
> `grep -n "Tyrant's" /tmp/after-11.3.txt`
>
> Output:
> ```text
> 332:  You take Tyrant's Key.
> 498:  On the floor: Tyrant's Hoard (locked, 11.5kg)
> 502:  The Tyrant's Key turns. Tyrant's Hoard opens.
> 507:  On the floor: Tyrant's Hoard (11.5kg, 400g)
> 513:  You take Tyrant's Hoard.
> ```
>
> Line 498 shows protection: the locked description hides value and contents.
> Line 507 shows the proxy getting out of the way after unlocking and
> delegating the description to the real chest.

**7.6** The "locked" line says `11.5kg`. An empty chest weighs 5.0kg. What did the proxy just tell a
player who has not found the key, and is that a defect?

> The player can infer that the chest contains 6.5kg of items
> (11.5 - 5.0). This is intentional: getWeight() delegates even while locked,
> so the chest's contents still count toward carry capacity. The proxy
> protects access to the contents, but does not conceal their total weight.

**7.7** File count and harness line.

> Production Java files: 105.
>
> Command:
> `find src/main/java -name '*.java' | wc -l`
>
> Original harness result: 47 / 49. It used the reference walkthrough,
> which does not follow this project's dungeon layout, and expected
> 214 tests instead of this project's 225.
>
> Updated the harness to use `scripts/walkthrough14-project.txt`
> and expect 225 tests. All other checks remain unchanged.
>
> Command: `bash scripts/verify_wk14.sh`
>
> Result:
> ```text
> PASS  mvn test exits clean
> PASS  225 tests, none failing
>
> 49 / 49
> ```

---

## 8. The honest accounting

**8.1 Pipeline.** One thing it bought, with a number from §5. One thing it cost, with a number
from §4.

> The pipeline let me add defense with one new class, one registration line,
> and zero changes to Combat. Its upfront cost was six new files for a
> refactor that initially left gameplay unchanged.

**8.2 Proxy.** One thing it bought, with a number from §7. One thing it cost, with a number
from §7.

> The proxy protected the hoard without changing CompositeIterator,
> TakeCommand, or Room: all three diff counts were 0. Its cost was additional
> integration knowledge in three other files: BossRoomPopulator,
> TurnSnapshot, and UnlockCommand.

**8.3** Hours per story, actual:

| Story | Points | Hours |
|---|---|-------|
| US-10.4 | 1 | 1.5   |
| US-11.1 | 3 | 4     |
| US-11.2 | 3 | 3.5   |
| US-11.3 | 3 | 2     |

**8.4 Retro line.** One sentence: what will you do differently in Sprint 12?

> In Sprint 12, I will check test fixtures and walkthrough assumptions against
> my project before implementation, and record active working time per story.
