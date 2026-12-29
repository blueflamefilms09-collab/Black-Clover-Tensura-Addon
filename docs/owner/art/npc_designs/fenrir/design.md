# Fenrir (SUR beast) - design (pass 2)

Card: giant icy-white wolf lunging, snarling, glowing blue eyes, huge clawed paws, shaggy mane, long plume tail, golden crescent collar and long broken chains, blue aura and lightning.

- Pose: lunge. Chest and forelegs low and forward, haunch raised, head lowered with the lower jaw hinged open. Four-legged custom cube body (no player cubes), 225 cubes, one 256x256 sheet, box UV.
- Head: tapered stepped muzzle (snout1, snout2, nose), open jaw with tongue and red mouth, row of white fangs top and bottom, bright cyan emissive eyes plus translucent glow cubes, angry brow cubes, swept-back ears.
- Fur: layered ruff of tuft cubes (cheek/neck both sides, mane crest, chest ruff, shoulder and flank shags, leg fringes). Clean 5-step gradient (white highlight to deep blue shadow) with blue rim tone and cyan glow veins; no speckle noise.
- Body: massive forelegs (upper + lower segments), big paws with four claws each (ivory base + dark hooked tip), tail of 8 tapering segments curving up with side tufts.
- Gold: collar with studs and a crescent pendant with a cyan gem; hollow links (3x3x1 / 1x3x3 alternating) in continuous chains from the collar to the ground, over the shoulders and flank (one snapped), a trailing fragment, shackle cuff.
- Effects: translucent blue aura columns, cyan lightning wisps around the mane, ice shards at the paws.
- Blender: tools/blender/gacha_fenrir_prop.py now has thicker links and a boolean-cut crescent pendant (prop_chain_collar.glb, prop_blender.png). Still a reference prop, not wired into the cube model.
- Blockbench-format: fenrir.bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback), not hand-modelled in the app; previews are real Blockbench web renders.
- Honest limits: cube-stepped, not furry cards; tail reads long/thin from the back; mouth interior dark from the front; no animation.
