package com.pilaperfecta.game

import kotlin.random.Random

/** Lógica pura del juego: bandejas con capas de colores (índice de color). */
class Game(val level: Int) {
    val colors: Int = minOf(3 + (level - 1) / 2, 9)
    val perColor: Int = minOf(6 + (level - 1) % 4, 10)
    val capacity: Int = 12
    val trays: List<MutableList<Int>>
    var moves = 0
        private set

    private val history = ArrayDeque<Pair<List<List<Int>>, Int>>()

    init {
        val rnd = Random(level * 7919L)
        val pool = ArrayList<Int>()
        for (c in 0 until colors) repeat(perColor) { pool.add(c) }
        pool.shuffle(rnd)
        val list = ArrayList<MutableList<Int>>()
        repeat(colors + 2) { list.add(ArrayList()) }
        pool.forEachIndexed { i, c -> list[i % colors].add(c) }
        trays = list
    }

    private fun runLength(t: List<Int>): Int {
        if (t.isEmpty()) return 0
        val top = t.last()
        var n = 0
        for (i in t.indices.reversed()) { if (t[i] == top) n++ else break }
        return n
    }

    fun canMove(from: Int, to: Int): Boolean {
        if (from == to) return false
        val s = trays[from]; val d = trays[to]
        if (s.isEmpty() || d.size >= capacity) return false
        return d.isEmpty() || d.last() == s.last()
    }

    /** Devuelve cuántas capas se movieron (0 si el movimiento no es válido). */
    fun move(from: Int, to: Int): Int {
        if (!canMove(from, to)) return 0
        val s = trays[from]; val d = trays[to]
        val n = minOf(runLength(s), capacity - d.size)
        history.addLast(trays.map { it.toList() } to moves)
        repeat(n) { d.add(s.removeAt(s.size - 1)) }
        moves++
        return n
    }

    fun undo(): Boolean {
        val (snap, m) = history.removeLastOrNull() ?: return false
        for (i in trays.indices) { trays[i].clear(); trays[i].addAll(snap[i]) }
        moves = m
        return true
    }

    fun isSolved(): Boolean {
        var full = 0
        for (t in trays) {
            if (t.isEmpty()) continue
            if (t.any { it != t[0] }) return false
            full++
        }
        return full == colors
    }
}
