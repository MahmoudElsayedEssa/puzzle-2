package com.moe.puzzle_2.domain.usecase

import com.moe.puzzle_2.domain.model.PuzzleBoard
import com.moe.puzzle_2.domain.model.PuzzlePiece
import kotlin.math.hypot
import kotlin.math.min

class TryPlacePieceUseCase {
    operator fun invoke(
        board: PuzzleBoard,
        piece: PuzzlePiece,
        dropX: Float,
        dropY: Float,
        renderedBoardWidth: Float,
        renderedBoardHeight: Float,
    ): Boolean {
        val scaleX = renderedBoardWidth / board.size.width
        val scaleY = renderedBoardHeight / board.size.height
        val targetX = piece.targetFrame.centerX * scaleX
        val targetY = piece.targetFrame.centerY * scaleY
        val threshold = SnapThreshold * min(scaleX, scaleY)

        return hypot(dropX - targetX, dropY - targetY) <= threshold
    }

    private companion object {
        const val SnapThreshold = 110f
    }
}
