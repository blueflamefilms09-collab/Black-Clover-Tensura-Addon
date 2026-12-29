#!/bin/bash
# everything again: sword (needs a python with bpy as $1), look, checks, pictures
cd "$(dirname "$0")" && G=../../../../../../npc_skin_guide/tools && { [ -z "$1" ] || "$1" -B ../weapon/make_rapier.py; } && python3 -B build_look.py && python3 -B $G/skin_check.py ../model/ironvine.png --geo ../model/ironvine_parts.geo.json ../model/ironvine_parts.png --geo ../model/ironvine_armour.geo.json ../model/ironvine_armour.png && python3 -B sheets.py "${@:2}"
