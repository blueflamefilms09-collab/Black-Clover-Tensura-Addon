"""Kept name: render.py counts the quads of every tick from 32 camera places and stops over the budget. Run: python3 -B quads.py"""
import render
for n in render.LIMIT: render.effect(n)
