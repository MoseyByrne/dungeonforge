# The Pipeline / Proxy Clinic — Week 14, Part D

Four questions, 10 points. 🔨 means you change code, measure, and **put it back**
(`git checkout -- src`). 🔎 means you read code and count. Unmarked means you think.
Do this after US-11.3 is green. Every number needs its command.

```bash
WALK() { java -cp target/classes dungeonforge.Main < scripts/walkthrough14-project.txt 2>/dev/null; }
```

---

## D1 — Order is a rule · 3 pts 🔨

`DamagePipeline.standard()` lists four steps. Nothing in Java stops you listing them in another
order.

**D1.1** *Before you run anything.* An **enraged** monster (×1.5) with attack **10** hits a
player with **DEF 3** in melee. Write the five numbers `trace()` returns for the standard order.
Then write them for a pipeline where `DefenseStep` is moved to the **front**.

> Standard order: [10, 15, 15, 12, 12].
> Defense first: [10, 7, 11, 11, 11].
> Subtracting defense before the multiplier changes what gets multiplied;
> Math.round(7 × 1.5) rounds 10.5 to 11.

**D1.2** Now move `.then(new DefenseStep())` to the front of `standard()` and run:

```bash
mvn -q test 2>&1 | grep 'ERROR\]   ' | sed 's/:[0-9].*//'
WALK | grep -c 'you for'
WALK | grep -o 'you for [0-9]*' | awk '{s+=$3} END{print s}'
WALK | grep 'DEF' | tail -1 | cut -c1-24
```

Paste the failing tests and the three results. Put the code back.

>[ERROR]   PipelineProxyTest.defenseComesOffAfterTheMultipliersAndBeforeTheFloor
>[ERROR]   PipelineProxyTest.theStandardPipelineListsItsRulesInOrder
>31
>53
>Delver  HP 52/80  ATK

**D1.3** Which order is correct?

> The standard order is correct for our game's rules: state multiplier,
> ranged penalty, defense, then minimum damage. Defense first is a different
> rule, not a Java error; the walkthrough's total damage changed from 57 to 53.

**D1.4** In Week 13's `Combat`, where was this same decision made, and who made it?

> Week 13's Combat.damageFrom() applied the state multiplier, rounding,
> and minimum damage; the ranged attack branch then applied its penalty
> and another minimum. The programmer encoded that order directly in Combat.
> Defense was not applied at all.

---

## D2 — Why the floor is last · 2 pts 🔨

**D2.1** Swap the last two lines of `standard()` so `MinimumDamageStep` runs **before**
`DefenseStep`. Run:

```bash
mvn -q test 2>&1 | grep -c 'ERROR\]   '
WALK | grep -c 'you for -'
WALK | grep 'you for -' | head -1
WALK | grep 'DEF' | tail -1 | cut -c1-24
```

Paste the four results. Put the code back.

```bash
4
23
  Ghoul hits you for -5.
  Delver  HP 51/80  ATK
```

**D2.2** The log says a Ghoul hit you for −5. Did you gain 5 HP? Find the line that answers that
and quote it.

> No. Negative damage is clamped to zero, so that hit neither heals nor
> damages the player. Entity.java contains:
>
> ```java
> public void takeDamage(int amount) { hp = Math.max(0, hp - Math.max(0, amount)); }
> ```

**D2.3** `MinimumDamageStep` is an *invariant* ("a blow that lands costs at least 1"), not a
*modifier*. What in the code guarantees it stays last? Be exact.

> Nothing structurally guarantees that MinimumDamageStep stays last.
> standard() currently registers it last, and tests check that order and
> behavior, but then() still allows another step to be appended afterward.

---

## D3 — Pipeline or Chain? · 2 pts

Head First's appendix describes **Chain of Responsibility**: each handler either deals with the
request or passes it to the next one. Our damage code is its cousin, a **pipeline**: every step
runs, and each one transforms the amount.

**D3.1** Fill in the table.

| | Classic chain | DamagePipeline |
|---|---|---|
| Who decides whether the next handler runs? | Each handler decides whether to handle or forward the request. | The pipeline's loop runs every registered step. |
| How many handlers act on one request? | Typically one handles it; several may inspect and forward it, and none may accept it. | Every registered step runs. |
| What does a handler return? | Depends on the implementation: a result, handled status, or nothing. | An int containing the transformed damage amount. |


**D3.2** Read `CommandParser.parse()` (Week 7). It checks: blank input → unknown verb → verb not
allowed in this state → build the command. Which family is *that*, and what is your evidence?

> CommandParser.parse() has chain-like short-circuit behavior: each guard
> can return immediately, preventing later checks from running. It is not
> a full object-based Chain of Responsibility implementation because the
> checks are written together in one method.

**D3.3** Suppose `DefenseStep` were allowed to stop the pipeline when it reduced a blow to zero
or less. Name the rule that would silently stop holding.

> The rule that every landed blow costs at least 1 damage would stop holding,
> because stopping at DefenseStep would prevent MinimumDamageStep from running.

---

## D4 — Three wrappers and one hole · 3 pts 🔎🔨

You have now written three classes that hold another object and stand in front of it.

**D4.1** 🔎 Fill in the table from the code, not from memory.

| | WeaponDecorator (Wk 9) | LegacyBestiaryAdapter (Wk 12) | LockedChest (Wk 14) |
|---|---|---|---|
| Same interface as what it wraps? | Yes: implements Weapon and holds Weapon. | No: implements MonsterSource but holds LegacyBestiary. | Yes: both proxy and Chest implement Item. |
| What does it do to a call? | Delegates and adds or modifies weapon behavior. | Translates legacy fields and operations into MonsterDef definitions. | Guards access while locked and delegates permitted calls. |
| Who creates it? | EnchantmentRegistry uses registered constructor references to create concrete weapon decorators. | GameSession.buildWorldOnly(). | BossRoomPopulator.present(). |
| Can you stack several? | Yes: a decorator accepts another Weapon. | Not directly: its constructor requires LegacyBestiary, not another adapter. | Not directly: its constructor requires Chest, not another LockedChest. |

**D4.2** A `boolean locked` field inside `Chest`, checked in `Chest.children()`, would also have
been exactly one `if`. Run this and then say what the proxy bought that the boolean would not,
and what the boolean would have spared you.

```bash
git diff --stat <starter-sha> -- src/main/java/dungeonforge/items/Chest.java | wc -l
find src/main/java -name '*.java' -exec python3 scripts/codeonly.py {} \; | grep -c 'instanceof Chest'
```

> The commands returned 0 diff-stat lines for Chest.java and 2 occurrences
> of instanceof Chest. The proxy added access control without modifying
> Chest and kept locking separate from ordinary container behavior.
> A boolean inside Chest would have spared us the extra wrapper class
> and the integration work caused by LockedChest not being a Chest.

**D4.3** 🔨 Add this to `LockedChest` and run the tests:

```java
public Chest getSubject() { return subject; }
```
```bash
mvn -q test 2>&1 | grep 'ERROR\]   ' | sed 's/:[0-9].*//'
```

Paste what fails. Then write the two lines of code a `TakeCommand` could now use to empty a locked
hoard. Put the code back.

> Adding getSubject() caused this failure:
>
> ```text
> [ERROR]   PipelineProxyTest.theProxyNeverHandsOutTheRealChest
> ```
>
> Assuming lockedChest refers to the proxy, a TakeCommand could bypass
> the lock and transfer its contents using:
>
> ```java
> player().getInventory().addAll(lockedChest.getSubject().getContents());
> lockedChest.getSubject().getContents().clear();
> ```
>
> These lines bypass children(), so the lock never gets consulted.
> The temporary getter was removed afterward.

**D4.4** `TurnSnapshot` needed the contents to make undo work, and it was not given them. What
was it given instead, and why is that safer?

> TurnSnapshot received a Runnable restore action from memento().
> The action captures the previous lock state and contents inside the proxy.
> This lets the snapshot restore them without receiving the chest or a mutable
> contents list that it could use to bypass the lock.

---

## Turning it in

Commit `docs/proxy-pipeline-clinic.md` with your answers. Before you do, run
`git status --short src` and confirm it prints nothing: every 🔨 experiment is reverted.
