package com.moe.puzzle_2.domain.usecase

import com.moe.puzzle_2.domain.model.BoardRect
import com.moe.puzzle_2.domain.model.BoardSize
import com.moe.puzzle_2.domain.model.PuzzleBoard
import com.moe.puzzle_2.domain.model.PuzzlePiece
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TryPlacePieceUseCaseTest {
    private val board = PuzzleBoard(
        size = BoardSize(width = 618f, height = 561f),
        pieces = emptyList(),
    )
    private val piece = PuzzlePiece(
        id = "1",
        imageUrl = null,
        targetFrame = BoardRect(x = 0f, y = 0f, width = 366f, height = 278f),
    )
    private val useCase = TryPlacePieceUseCase()

    @Test
    fun acceptsDropNearScaledTargetCenter() {
        assertTrue(
            useCase(
                board = board,
                piece = piece,
                dropX = 91.5f,
                dropY = 69.5f,
                renderedBoardWidth = 309f,
                renderedBoardHeight = 280.5f,
            ),
        )
    }

    @Test
    fun rejectsDropFarFromScaledTargetCenter() {
        assertFalse(
            useCase(
                board = board,
                piece = piece,
                dropX = 220f,
                dropY = 180f,
                renderedBoardWidth = 309f,
                renderedBoardHeight = 280.5f,
            ),
        )
    }
}
