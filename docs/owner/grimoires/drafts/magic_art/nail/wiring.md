# Nail Magic

Figures (paint_figures, all Blender through spell_lib): nail_iron, nail_hammer, nail_staple, nail_plate, nail_hook, nail_claw, nail_steel, nail_sprout, nail_lance.
Picture: tex/magic_kit_draft.png (the kit sheet of these figures). Model source: models.py. Rows: rows.txt. Preview sheet: nail.sheet.
Two looks on purpose: forged iron nails (NailFlow, the approved look) for thrown and driven nails; long fingernails for claws, lance, hardening and thicket.

needs code
- The prop nails (PropKind NAIL_1) send NAIL_FX3 on hit and on sticking without the page's art context, so those still draw the old nail and hammer.
- nail_barrage: the drawing always shows 3 nails (the server throws 3, or 5 at high might) and flies to the wall even when a real nail pins a foe first.
- attribute_bolt and every +cast stop at blocks only, so the drawn shot passes through an entity the real one hit.
- nail_driver and nail_pin stay where they were cast; the hammer prop follows its target until it strikes.
- nail_mail, nail_hardening and attribute_guard draw nothing on an attacker who is hurt by the thorns.

possible bug (server)
- attribute_domain: WikiBooks passes atAim=true to nova, so it bursts at the aim point while its description says it is around you.

sources
- English wiki (search summary, the page itself was refused with 402): Hischer Ongg, Nail Magic, lengthens and hardens his fingernails at will. No named spells found. Japanese search found nothing.
- Canon-based: nail_claws, nail_hardening. All others: original, from the mod's descriptions, server code and NailFlow (no nail page in .github/wiki).

not happy with
- Shots seen from straight behind at 12 blocks or more are small at the far end (hook anchor, barrage heads); rings and wakes carry them near the caster.
- nail_lance end-on looks like a pink rosette more than a lance.
- attribute_bolt burst is mostly hidden by the target itself when seen from straight behind.
- Not seen in the game: first person, motion, whether the hammer drawing fully covers the hammer prop.
