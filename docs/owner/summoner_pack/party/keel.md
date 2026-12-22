# Keel von Karnel (キール=フォン=カルネル): the healer

## Sheet (canon)
| Field | What the sources say | Source |
|---|---|---|
| Talent / class | Saint-type: Holy One (聖者, ch. 4) → Great Holy One (大聖者, ch. 5) → Holy King (聖王, ch. 5) → **Holy Emperor (聖帝)** (ch. 10). (English publisher blurb calls his first talent "Cleric".) | [P9][P10] |
| Skills (end ch. 8) | Holy King 6, Heal 6, Demon Break (破魔) 6, Purify (浄化) 6, Holy Wall (聖壁) 6, Holy Prayer (聖祈) 2, Sword Art 3 | [S9] |
| Extra skill | **Drop of God (神の雫)**; effect not described in the book | [S9]; full-heal effect from [PACK] |
| Divine | by ch. 10 has a blessing, a god technique and a divine item; names not given | [P10] |
| Gear | holy-tree staff (+20 % healing), holy robe (−20 % physical damage) | [S9] |
| Role | head priest of Allen's army; links to the Hero's army | [P9] |

## Mod now
`drops_of_god` ("Tears of the Saint"), `saint` ("Sanctuary Warden"), `holy_emperor` ("Seraph of the Garden", LORD). 3 / 5 / 5 moves.

## Kit plan
Staff (3D). Engraving: `holy_weapon` (fits a priest).

### Extra: Drop of God (4)
| Move | Does | Look | Raw / cd |
|---|---|---|---|
| Drop of God | full heal one ally | one gold drop falls on them, ripple | 100 %, cd 300 (kept) |
| Heal (回復) | 25 % one ally | green cross | cd 15 (kept) |
| Purify (浄化) | removes bad effects | white wash | cd 12 (kept) |
| Prayer Light | lights undead 8 blocks | soft glow | 6 **(proposal)**, cd 10 |

### Unique: Saint (6)
| Move | Canon | Does | Look | Raw / cd |
|---|---|---|---|---|
| Drop of God | | | | |
| Heal | 回復 | | | cd 12 |
| Holy Wall | 聖壁 | wall in front, takes 60 damage, 10 s | glass wall with gold edge | 60 (from [PACK]), cd 25 |
| Demon Break | 破魔 | x2 on undead/demons, 6-block area | white burst | 18, cd 10 (kept) |
| Blessing (50 %) | | team regen 15 s | | cd 30 (kept) |
| Holy Prayer (75 %) | 聖祈 | kneel 2 s: next heal is area | rays from above | cd 30 **(proposal)** |

### Ultimate: Holy Emperor (7, LORD)
Divine Herb Garden (field 12 blocks, 20 s, 5 %/s, kept), Cure-All (kept), Last Prayer (revive one fallen ally, cd 600 per [PACK]; now cd 120 in table: **owner to choose**), Sanctuary (shield 60, kept), Demon Break (kept), Holy Wall, Drop of God.
Passives kept; [PACK] passive "30 % less damage, 30 % more healing" to be added **(proposal)**.

## Costs, mastery, perf
- Costs **(proposal)**: heals 3 %, Drop of God 10 %.
- Worst case: 1 garden field + 1 wall per player; server cap 32 fields. Heals go through `BalanceLaw.heal`.
- Tie-in: heals also reach the Summoner's followers.

## Not sure
- Divine items have no names; not used. The revive cooldown differs between [PACK] (10 min) and the table (120 s).
