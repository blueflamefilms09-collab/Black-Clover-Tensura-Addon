# Minecraft skill icon generator

Two local tools, no package installation. Use a JDK 17 or newer for PNG conversion. The optional prompt and generation helper uses Node.js 20 or newer. The tools never install files into your Minecraft project. Keep generated outputs in a new folder to protect prior work.

## 1. Start from an approved PNG

Run these examples from the folder containing this README. A source can be one PNG or a folder of lowercase PNG files. Use short names like `aurora_ward.png`. Keep source images below 20 megapixels and 8192 pixels per side.

```sh
java SkillIcons.java ../masters/teacher_unique.png demo cutout
java SkillIcons.java ../masters demo_pair auto ../overrides
```

The second example uses the packaged Teacher masters. After installing the Claude command, replace those example paths with paths to the assets you actually want to convert.

The exporter builds separate 16, 32 and 64 pixel PNGs directly from each master. It samples colors with alpha weighting, sharpens local contrast, and selects a small palette. Cutouts have hard alpha edges. Scene mode keeps the complete opaque image. Effect mode preserves soft alpha and skips color reduction for glows. Rectangular cutouts and effects are centered with proportional padding. Recompose an opaque scene into a square first.

Each size is written to `<output>/<size>/textures/gui/skills/`. Open `review/<id>.png` to compare zoomed and real sizes, then check `checks.csv`. The exporter reads the written PNGs back and checks every pixel. Contrast and scale warnings are prompts for visual review. A sprite can pass all numeric tests and still need a clearer silhouette.

## 2. Start from an idea

Copy `example.json` to a working file. Edit the ID, description, palette, required features and exclusions. Supported kinds are `active`, `passive`, `unique`, `ultimate`, `status`, `node`, `item` and `effect`. Use `cutout`, `scene` or `effect` for the mode. The two Teacher JSON files are examples of matching different stages to references.

With no flags, this writes a free, local prompt and the brief. It does not draw an image or contact any service.

```sh
node create-skill.mjs example.json prompt_only
```

For a reference-based prompt add `--reference my_reference.png`. Attach the reference yourself when using that prompt with an image tool. Save the approved result as a PNG. The next example imports that artwork and runs the local converter using the ID in the brief.

```sh
node create-skill.mjs example.json local_build --source approved.png
```

This produces `local_build/aurora_ward.png`, the prompt and brief, a source hash, and a `sprites/` directory. Use a new destination on every run. Only the PNG is passed to the local converter.

## 3. Optional online artwork

Only use these commands when authorized to send the prompt and, if supplied, the reference to the OpenAI Image API. A request may incur a separate API charge. Set `OPENAI_API_KEY` in the calling environment. Do not paste it into the JSON or any project file. With `--online`, the helper makes one high-quality 1024 × 1024 PNG request and then runs the Java exporter. There is no automatic retry. The optional environment variable `OPENAI_IMAGE_MODEL` selects another available model compatible with these settings.

```sh
node create-skill.mjs example.json new_design --online
node create-skill.mjs teacher_unique.json revised_design --reference reference.png --online
```

For an edit use an authorized PNG, JPEG or WebP under 14 MB. The online route sends the generated prompt, request settings and the single named reference. The credentials stay out of the bundle. If the image was saved but export failed, rerun the local Java step on the saved PNG. Check request status before repeating a timed-out request.

API reference links: [Image generation](https://developers.openai.com/api/docs/guides/image-generation) and [Image edits](https://developers.openai.com/api/reference/resources/images/methods/edit).

## 4. Keep manual improvements

For a target size, create an exact-size PNG at `fixes/16/aurora_ward.png`, `fixes/32/aurora_ward.png` or `fixes/64/aurora_ward.png`. Use fully clear or fully opaque pixels for a cutout, and no transparency for a scene. The optional fourth argument points to the parent fixes directory.

```sh
java SkillIcons.java local_build/aurora_ward.png final_build cutout fixes
```

Overrides replace only their matching size. The exporter validates them and regenerates the preview. Manual review of small details is how the included Teacher pair was finished.

## 5. Reuse in Claude Code

For a project command, place this folder's contents under `.claude/skills/skill-icon/` in the repository. The file `SKILL.md` should be directly inside that directory. Preserve any project-specific files that already exist. Invoke `/skill-icon` with the brief or a reference path. The command provides a workflow. It does not grant access to an image model or an API key. See [Claude Code skills](https://code.claude.com/docs/en/skills).

