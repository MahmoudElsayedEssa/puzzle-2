package com.moe.puzzle_2.domain.model

data class BoardSize(
    val width: Float,
    val height: Float,
) {
    init {
        require(width > 0f && height > 0f)
    }
}

data class BoardRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
) {
    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f
}

data class PuzzlePiece(
    val id: String,
    val imageUrl: String?,
    val targetFrame: BoardRect,
)

data class PuzzleBoard(
    val size: BoardSize,
    val pieces: List<PuzzlePiece>,
)
