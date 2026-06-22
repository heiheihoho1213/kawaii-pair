package com.example.domain

import kotlin.math.max
import kotlin.math.min

data class Point(val r: Int, val c: Int)

object ShisenShoSolver {

    /**
     * Checks if a straight horizontal or vertical line between p1 and p2 contains only empty cells (0).
     * Note that p1 and p2 themselves are not checked, only the cells STRICTLY between them.
     */
    fun isLineClear(p1: Point, p2: Point, board: Array<IntArray>): Boolean {
        // Must be in the same row or column
        if (p1.r != p2.r && p1.c != p2.c) return false

        if (p1.r == p2.r) {
            val minC = min(p1.c, p2.c)
            val maxC = max(p1.c, p2.c)
            for (col in (minC + 1) until maxC) {
                if (board[p1.r][col] != 0) return false
            }
            return true
        } else {
            val minR = min(p1.r, p2.r)
            val maxR = max(p1.r, p2.r)
            for (row in (minR + 1) until maxR) {
                if (board[row][p1.c] != 0) return false
            }
            return true
        }
    }

    /**
     * Checks if p1 and p2 can connect with 0 turns (straight line).
     */
    fun check0Turn(p1: Point, p2: Point, board: Array<IntArray>): List<Point>? {
        if (isLineClear(p1, p2, board)) {
            return listOf(p1, p2)
        }
        return null
    }

    /**
     * Checks if p1 and p2 can connect with exactly 1 turn.
     * Returns the path [p1, corner, p2] if valid.
     */
    fun check1Turn(p1: Point, p2: Point, board: Array<IntArray>): List<Point>? {
        // Corners can be:
        // Corner A (p1.r, p2.c)
        // Corner B (p2.r, p1.c)

        val cornerA = Point(p1.r, p2.c)
        if (board[cornerA.r][cornerA.c] == 0 &&
            isLineClear(p1, cornerA, board) &&
            isLineClear(cornerA, p2, board)
        ) {
            return listOf(p1, cornerA, p2)
        }

        val cornerB = Point(p2.r, p1.c)
        if (board[cornerB.r][cornerB.c] == 0 &&
            isLineClear(p1, cornerB, board) &&
            isLineClear(cornerB, p2, board)
        ) {
            return listOf(p1, cornerB, p2)
        }

        return null
    }

    /**
     * Checks if p1 and p2 can connect with exactly 2 turns.
     * Scans in directions from p1 to find a valid joint intermediate point that connects to p2 via 1 turn.
     */
    fun check2Turn(p1: Point, p2: Point, board: Array<IntArray>): List<Point>? {
        val rows = board.size
        val cols = board[0].size

        var bestPath: List<Point>? = null

        // 1. Scan horizontally along row p1.r
        for (c in 0 until cols) {
            if (c == p1.c) continue
            val pInt = Point(p1.r, c)
            // The intermediate cell must be empty and the path from p1 to pInt must be clear
            if (board[pInt.r][pInt.c] == 0 && isLineClear(p1, pInt, board)) {
                // Check if pInt can connect to p2 with 1 turn
                // Since pInt and p1 share a row, the turn from pInt to horizontal is already checked.
                // Now check corner connection between pInt and p2.
                // Corner 1: (pInt.r, p2.c) -> which is Corner (p1.r, p2.c). The cell must be empty.
                val cor1 = Point(pInt.r, p2.c)
                if (board[cor1.r][cor1.c] == 0 && isLineClear(pInt, cor1, board) && isLineClear(cor1, p2, board)) {
                    val path = listOf(p1, pInt, cor1, p2)
                    if (bestPath == null || path.size < bestPath.size) {
                        bestPath = path
                    }
                }
                // Corner 2: (p2.r, pInt.c) -> which is Corner (p2.r, c).
                val cor2 = Point(p2.r, pInt.c)
                if (board[cor2.r][cor2.c] == 0 && isLineClear(pInt, cor2, board) && isLineClear(cor2, p2, board)) {
                    val path = listOf(p1, pInt, cor2, p2)
                    if (bestPath == null || path.size < bestPath.size) {
                        bestPath = path
                    }
                }
            }
        }

        // 2. Scan vertically along column p1.c
        for (r in 0 until rows) {
            if (r == p1.r) continue
            val pInt = Point(r, p1.c)
            if (board[pInt.r][pInt.c] == 0 && isLineClear(p1, pInt, board)) {
                // Corner 1: (pInt.r, p2.c) -> Corner (r, p2.c)
                val cor1 = Point(pInt.r, p2.c)
                if (board[cor1.r][cor1.c] == 0 && isLineClear(pInt, cor1, board) && isLineClear(cor1, p2, board)) {
                    val path = listOf(p1, pInt, cor1, p2)
                    if (bestPath == null || path.size < bestPath.size) {
                        bestPath = path
                    }
                }
                // Corner 2: (p2.r, pInt.c) -> Corner (p2.r, p1.c)
                val cor2 = Point(p2.r, pInt.c)
                if (board[cor2.r][cor2.c] == 0 && isLineClear(pInt, cor2, board) && isLineClear(cor2, p2, board)) {
                    val path = listOf(p1, pInt, cor2, p2)
                    if (bestPath == null || path.size < bestPath.size) {
                        bestPath = path
                    }
                }
            }
        }

        return bestPath
    }

    /**
     * Finds the complete valid path (0, 1, or 2 turns) connecting p1 and p2.
     * Returns a list of vertex points from p1 to p2, or null if no valid connection.
     */
    fun findConnectionPath(p1: Point, p2: Point, board: Array<IntArray>): List<Point>? {
        if (p1 == p2) return null
        if (board[p1.r][p1.c] == 0 || board[p2.r][p2.c] == 0) return null
        if (board[p1.r][p1.c] != board[p2.r][p2.c]) return null

        // Try 0-turn
        val path0 = check0Turn(p1, p2, board)
        if (path0 != null) return path0

        // Try 1-turn
        val path1 = check1Turn(p1, p2, board)
        if (path1 != null) return path1

        // Try 2-turn
        val path2 = check2Turn(p1, p2, board)
        if (path2 != null) return path2

        return null
    }

    /**
     * Checks if there are ANY matches left on the board.
     * Returns a matching pair [Point, Point] that has a valid path, or null if deadlock.
     */
    fun findAnyValidMatch(board: Array<IntArray>): Pair<Point, Point>? {
        val rows = board.size
        val cols = board[0].size

        // Gather all occupied points
        val points = mutableListOf<Point>()
        for (r in 1 until (rows - 1)) {
            for (c in 1 until (cols - 1)) {
                if (board[r][c] != 0) {
                    points.add(Point(r, c))
                }
            }
        }

        // Check pairwise
        for (i in 0 until points.size) {
            val p1 = points[i]
            for (j in (i + 1) until points.size) {
                val p2 = points[j]
                if (board[p1.r][p1.c] == board[p2.r][p2.c]) {
                    if (findConnectionPath(p1, p2, board) != null) {
                        return Pair(p1, p2)
                    }
                }
            }
        }

        return null
    }
}
