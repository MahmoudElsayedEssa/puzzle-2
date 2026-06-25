package com.moe.puzzle_2.presentation.puzzle

import com.moe.puzzle_2.domain.model.PuzzleBoard

data class PuzzleUiState(
    val board: PuzzleBoard,
    val placedPieceIds: Set<String>,
) {
    val isComplete: Boolean get() = placedPieceIds.size == board.pieces.size
}
