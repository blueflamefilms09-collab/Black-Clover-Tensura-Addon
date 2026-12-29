# Needs code / to check in the game
- mist_prison: the server's grip effect stands at the foe's feet for the held time (60 ticks, shorter on bosses). The drawing takes any length; the grip is always shut at tick 10. The foe should not be hidden: the drawing leaves its middle free.
- mist_doubles: the page sends MIRROR_PANE for 30 ticks; the drawing wants 60 ticks at the caster's feet (the time the caster is unseen). The doubles are only a drawing, mobs cannot hit them.
- sea_of_fog: the field follows the caster, so the trees move along with them. Better: leave the drawing where it was cast, or accept it. The radius is the server's (8 at rest, grows with the player).
- HqMist.hand: the hand in first person, only used to keep the doubles out of the caster's view.
- rows.txt is written after the brief's form, not tried out.
