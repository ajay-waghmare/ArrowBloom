package com.aweagle.arrowbloom.engine

import kotlin.math.abs

/**
 * The outline of a board. Every few levels the board takes a shape instead of a rectangle,
 * which changes how arrows have to wind around each other and gives a chapter a landmark.
 * Shapes are pure functions of a cell's centre, so a board stays deterministic per level.
 */
enum class BoardShape {
    RECT,
    HEART,
    FLOWER,
    DIAMOND,
    CIRCLE,
    LOTUS,
    CROWN,
    BUTTERFLY;

    /** True when cell ([row], [col]) of a [rows] x [cols] board belongs to this shape. */
    fun contains(row: Int, col: Int, rows: Int, cols: Int): Boolean {
        if (this == RECT) return true
        // Cell centre mapped to [-1, 1] on both axes, y pointing up.
        val x = ((col + 0.5) / cols) * 2.0 - 1.0
        val y = 1.0 - ((row + 0.5) / rows) * 2.0
        val ax = abs(x)
        return when (this) {
            RECT -> true
            CIRCLE -> x * x + y * y <= 1.02
            DIAMOND -> ax + abs(y) <= 1.1
            HEART -> {
                // (X^2 + Y^2 - 1)^3 - X^2 Y^3 <= 0, scaled so the heart fills the box.
                val hx = x * 1.16
                val hy = y * 1.14 + 0.1
                val a = hx * hx + hy * hy - 1.0
                a * a * a - hx * hx * hy * hy * hy <= 0.0
            }
            FLOWER -> {
                // Four round petals around a round centre, notched on the diagonals.
                x * x + y * y <= 0.36 ||
                    PETALS.any { (px, py) -> (x - px) * (x - px) + (y - py) * (y - py) <= 0.25 }
            }
            LOTUS -> {
                // Layered symmetric lotus: central bloom crown + wide twin side petals + flat calm base.
                val center = (x * x) / 0.16 + ((y - 0.1) * (y - 0.1)) / 0.72 <= 1.0
                val side = ((ax - 0.45) * (ax - 0.45)) / 0.22 + ((y + 0.15) * (y + 0.15)) / 0.32 <= 1.0
                val base = y in -0.78..-0.28 && ax <= 0.85 - (y + 0.28) * -0.25
                center || side || base
            }
            CROWN -> {
                // Architectural crest with three peaks and a sturdy lower pedestal.
                val inPedestal = y in -0.82..-0.18 && ax <= 0.86
                val centerPeak = y > -0.25 && y <= 0.88 - ax * 2.1
                val sidePeaks = y > -0.25 && y <= 0.72 - abs(ax - 0.58) * 1.9 && ax <= 0.92
                inPedestal || centerPeak || sidePeaks
            }
            BUTTERFLY -> {
                // Twin upper forewings and tapered lower hindwings around a slender spine.
                val spine = ax <= 0.16 && abs(y) <= 0.65
                val upperWing = ((ax - 0.46) * (ax - 0.46)) / 0.26 + ((y - 0.28) * (y - 0.28)) / 0.28 <= 1.0
                val lowerWing = ((ax - 0.36) * (ax - 0.36)) / 0.20 + ((y + 0.36) * (y + 0.36)) / 0.22 <= 1.0
                spine || upperWing || lowerWing
            }
        }
    }

    private companion object {
        val PETALS = listOf(0.0 to 0.5, 0.0 to -0.5, 0.5 to 0.0, -0.5 to 0.0)
    }
}
