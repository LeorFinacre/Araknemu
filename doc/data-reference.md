# Data reference

What the database can use to build the game content: conditions, NPC dialog actions, map trigger actions,
the columns added to the original structure, and the admin commands.
The complete structure is in `resources/db/000-init_mysql.sql`.

## Conditions

Conditions are used by the NPC questions and responses, the items, the monster drops and the map triggers.
A condition is a list of terms separated by `&` (and) and `|` (or), like `Ps=1&QF=73&QA=74|QO=74`.
The operators are `=`, `!`, `<` and `>`.

### Player

| Condition | Meaning                                                  | Example                          |
|-----------|----------------------------------------------------------|----------------------------------|
| `PL`      | Player level                                             | `PL>9`                           |
| `PG`      | Race (breed) id                                          | `PG=1` for a Feca                |
| `PS`      | Gender                                                   | `PS=0` male, `PS=1` female       |
| `PK`      | Kamas                                                    | `PK>99`                          |
| `PO`      | Has the item, optionally with a quantity                 | `PO=8545`, `PO=289,6`, `PO!8545` |
| `PW`      | Free pods (maximum pods minus the inventory weight)      | `PW>499`                         |
| `PT`      | Hours since an item has been received (effect 805)       | `PT>2052,24`                     |
| `Pe`      | An item of the template is equipped                      | `Pe=150`                         |
| `Pf`      | The player is a ghost                                    | `Pf=1` ghost, `Pf=0` alive       |
| `PJ`      | Knows the job, optionally with a minimal level           | `PJ=36`, `PJ=41,20`              |
| `Ph`      | A hunting weapon is equipped (effect 795)                | `Ph=1`                           |
| `SP`      | Knows the spell                                          | `SP=413`, `SP!413`               |
| `PR`      | Is married                                               | `PR=1`                           |
| `Fr`      | Number of friends in the contacts list                   | `Fr>0`                           |
| `Mp`      | Current map (the fight map at the end of a fight)        | `Mp=8338`, `Mp!8338`             |
| `Th`      | Hour of the server time (0 to 23)                        | `Th=21` from 21:00 to 21:59      |

### Alignment

| Condition | Meaning                                           | Example                              |
|-----------|---------------------------------------------------|--------------------------------------|
| `Ps`      | Alignment id                                      | `Ps=0` neutral, `Ps=1` Bonta, `Ps=2` Brâkmar |
| `PP`      | Grade (0 if not aligned)                          | `PP>2`                               |
| `PD`      | Dishonor points                                   | `PD>0`                               |
| `PZ`      | Days since the last alignment change              | `PZ<14`                              |
| `Pa`      | Alignment level                                   | `Pa>19`                              |
| `Pg`      | Has the feat                                      | `Pg=1`                               |
| `Pv`      | Can use the advantages of the conquest village    | `Pv=81`, `Pv!81`                     |
| `Pi`      | Is a prisoner of an alignment prison              | `Pi=1`, `Pi=0`                       |
| `Am`      | The alignment is the minority one of the conquest | `Am=1` Bonta, `Am=2` Brâkmar         |

### Quests

| Condition | Meaning                                                |
|-----------|--------------------------------------------------------|
| `QA`      | The quest can be started                               |
| `QO`      | The quest is in progress                               |
| `QF`      | The quest is finished                                  |
| `QT`      | The current step of a quest in progress                |
| `QV`      | The objective is validated, in a quest in progress     |
| `QJ`      | The objective can be validated by talking              |

## NPC dialogs

A NPC shows the first question of its list (`NPC.QUESTIONS`) whose conditions are checked.
The responses of a question are filtered by their `CONDITION` action.
A response with the `AUTO` action is never displayed: its actions run as soon as the question is shown, if its condition is checked.

| Action            | Arguments                         | Effect                                                    |
|-------------------|-----------------------------------|-----------------------------------------------------------|
| `NEXT`            | question id                       | Show another question                                     |
| `LEAVE`           |                                   | Close the dialog                                          |
| `AUTO`            |                                   | Run the response actions when the question is shown       |
| `CONDITION`       | condition                         | Hide the response when the condition is not checked       |
| `START_QUEST`     | quest id                          | Start a quest                                             |
| `QUEST_OBJ`       | `objective[,objective...]`        | Validate one or several quest objectives                  |
| `ADD_OBJECT`      | `item,quantity`                   | Give an item                                              |
| `REM_OBJECT`      | `item,quantity[,0]`, several items separated by `;` | Take items. The response needs the items, unless the third argument is `0` |
| `ADD_KAMAS`       | amount                            | Give kamas                                                |
| `REM_KAMAS`       | amount                            | Take kamas (the response is hidden without enough kamas)  |
| `ADD_XP`          | experience                        | Give experience, depending on the player level            |
| `TELEPORT`        | `map,cell`                        | Teleport the player                                       |
| `FIGHT`           | `monster[,grade];...`             | Start a fight against monsters                            |
| `ENERGY`          | points                            | Add or remove energy                                      |
| `BANK`            |                                   | Open the bank                                             |
| `LEARNJOB`        | `job[,successQuestion,failureQuestion]` | Learn a job                                         |
| `LEARN_SPELL`     | spell id                          | Learn a spell                                             |
| `TEACH_EMOTE`     | emote id                          | Learn an emote                                            |
| `ALIGNMENT`       | alignment id                      | Join an alignment                                         |
| `NEUTRAL`         |                                   | Become neutral again                                      |
| `JOIN_ORDER`      | order id                          | Join an alignment order                                   |
| `ALIGNMENT_LEVEL` | levels                            | Give alignment levels                                     |
| `MARRY`, `DIVORCE`|                                   | Marriage with the priest                                  |
| `RESET_STATS`     | maximal level                     | Reset the characteristics                                 |
| `SPELL_FORGET`    | optional maximal level            | Open the spell forget window                              |
| `DOPLON_TRADE`    | exchange, `reset` or `forget`     | Doploons exchanges and services of the temple masters     |
| `GOTO_ASTRUB`     |                                   | Leave Incarnam                                            |

Only one action of each type can be used in a response.

## Map triggers

The table `MAP_TRIGGER` places an action on a cell of a map.
The action is performed when the player stops on the cell, or, for a clickable action, when the player clicks the object of the cell.
The `CONDITIONS` column is checked before the action (not for the clickable actions): `-1` or empty for no condition.

| `ACTION` | Action                          | `ARGUMENTS`               | Performed                                                                |
|----------|---------------------------------|---------------------------|--------------------------------------------------------------------------|
| `0`      | Teleport                        | `map,cell`                | On the cell                                                              |
| `1`      | Learn an emote                  | emote id                  | Click (emote pedestals)                                                  |
| `2`      | Open a passage                  | passage definition        | On the cell, when all the plates are stepped on                          |
| `3`      | Guild creation                  |                           | Click (guild pedestal)                                                   |
| `4`      | Find a quest item               | `stepId,itemId[,quantity]`| On the cell, during the quest step, when the player has none of the item. Also performed by the skills "open" of a chest of no house and "Ramasser" (skill 42) of the object of the cell |
| `5`      | Validate a quest objective      | objective id              | On the cell                                                              |
| `6`      | Search with a tool              | `stepId,itemId,toolItemId`| Click: gives the item during the step if the tool is equipped, otherwise the client error "missing item" |
| `7`      | Use a quest item                | `objectiveId,itemId`      | Click: if the player has the item and can validate the objective, one item is taken and the objective is validated |

## Columns added to the original structure

| Column                          | Usage                                                                                          |
|---------------------------------|------------------------------------------------------------------------------------------------|
| `QUEST.ALIGNMENT_LEVEL`         | Alignment levels given when the quest is finished (1 for each alignment quest)                 |
| `MONSTER_REWARD_ITEM.CONDITIONS`| Conditions of the drop, like `QO=58` for a quest item dropped only during the quest            |
| `MONSTER_GROUP.ROAMING`         | `1` for a roaming group: one map at a time, among its positions                                |
| `MONSTER_GROUP_POSITION`        | The primary key includes the group id: a map and cell can hold several groups                   |
| `MAP_TRIGGER.CONDITIONS`        | Conditions of the trigger, now checked                                                         |
| `ITEM_EFFECT` (table)           | Type of each item effect and modified characteristic                                           |
| `ITEM_GIFT` (table)             | Items of the gifts: gift item, obtained item and weight of the draw (chance = weight / total)  |
| `MONSTER_TEMPLATE.AGGRESSION_DISTANCE` | Text: one distance for all the grades (`4`), or one by grade (`4\|5\|6\|7\|8`, the last one for the next grades) |

## Admin commands

The commands added by this fork (type `help` in game for the complete list):

| Command                 | Usage                                                            |
|-------------------------|------------------------------------------------------------------|
| `quest`                 | Start, finish or reset the quests of a player                    |
| `job`                   | Learn a job or change its experience                             |
| `kamas`                 | Add or remove kamas                                              |
| `energy`                | Change the energy of a player                                    |
| `alignment`, `honor`    | Change the alignment and the honor of a player                   |
| `order`                 | Change the alignment order and level                             |
| `givemount`             | Give a mount                                                     |
| `spellforget`           | Open the spell forget window                                     |
| `guildcreate`, `guildxp`| Create a guild, give guild experience                            |
| `aggression`            | Toggle the aggression of the monsters                            |
| `stars`                 | Change the stars of the monster groups of the map                |
| `spawn --id`            | Spawn a monster group                                            |
| `npcgfx`                | Display temporary NPCs with a given gfx, to find a NPC appearance|
