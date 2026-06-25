package com.moe.puzzle_2.domain.repository

import com.moe.puzzle_2.domain.model.PuzzleBoard

interface PuzzleRepository {
    fun getPuzzle(): PuzzleBoard
}
