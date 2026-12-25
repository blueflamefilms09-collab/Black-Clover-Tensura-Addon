---
name: skill-icon
description: Create or update low-resolution Minecraft skill icons, passives, Ultimate and Unique evolutions, status badges, skill-tree nodes and single effect sprites. Use for new ability artwork, converting reference art into HUD textures, and reviewing icon readability.
argument-hint: "[skill name, type, visual brief or local reference]"
---

# Make a skill icon

Use the user's brief and pictures as the source of truth. Work on the requested skills only. Do not redesign an approved stage or import assets from an unrelated skill.

## 1. Establish the visual identity

- Identify the existing registry ID, displayed name, kind, stage, palette, one dominant silhouette, one identifying detail, and the background treatment. Get project data from the mod. Resolve uncertain mappings before wiring. Never create skills or mechanics to fill missing artwork.
- Reference art has priority. Preserve orientation, pose, negative spaces, emblem proportions, color identity and the order of references. Keep the ability readable even with a dark cooldown overlay. A higher stage should evolve the focal motif or show a specific scene from the brief.
- For an original design, sketch a visual idea in words before drawing. Use a concrete focal shape. Avoid generic shiny badges, stock symbols, font glyphs, tiny scene clutter and unrelated effects.

## 2. Create a master

Use the bundled tools in `${CLAUDE_SKILL_DIR}` (or the directory containing this file). Read README.md and copy example.json into a new work area. Pick a lowercase underscore ID. Choose one mode per master.

- `cutout` for an emblem, item, active, passive, status or node on real transparency.
- `scene` for a square, full-bleed composition with an opaque background.
- `effect` for a sprite with fractional alpha, such as magical light or a trail.

If an approved PNG exists, run the offline exporter on it. If artwork is missing, generate a prompt using create-skill.mjs. Use an available authorized image model to draw the actual master. If no model is available, give the user the prepared prompt and reference instructions. Preserve the real art requirement. Do not substitute a blank icon or a rough diagram and call it complete.

Never enable online generation, send a reference or spend API credits without user authorization. Keep credentials in the environment and out of chat, source, logs and game resources. No automated retries. Always save the chosen master.

## 3. Export and inspect

Run SkillIcons.java or the local --source workflow. Use a fresh output directory. Open the review image on dark and light backgrounds. Check the 16 px silhouette, the 32 px focal shape and 64 px details. Compare each to the user's original. The report is a technical check. Visual inspection still matters.

At 16 px, simplify to the strongest outline, two or three tonal groups and one highlight. A face needs clear eyes and a muzzle, a crest needs its distinctive cutouts, and a scene needs separable subjects. Remove stray specks and close unintended gaps. At 32 px, make the identity legible before adding glints. At 64 px, refine the edges while keeping the palette and form consistent. Use hand-tuned per-size PNG overrides where needed. For related effects, preserve the same canvas dimensions, palette and pivot across the sequence. Do not ship detached frames as a finished animation.

## 4. Deliver

Show the proof at native and enlarged scale. For project updates, inspect the existing resource layout and import only the chosen PNGs under the correct namespace. Prefer 32 px if only a single texture is used and the mod does not specify another resolution. Never blindly copy all variants to the same location. Reuse existing stage selection logic. Test actual size, GUI scaling, reload, light and dark slots and stage transitions. Report any untested step. A Java decode check alone does not establish that the renderer can locate the asset.

