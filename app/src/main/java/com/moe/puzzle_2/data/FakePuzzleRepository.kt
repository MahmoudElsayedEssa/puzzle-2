package com.moe.puzzle_2.data

import com.moe.puzzle_2.domain.model.BoardRect
import com.moe.puzzle_2.domain.model.BoardSize
import com.moe.puzzle_2.domain.model.PuzzleBoard
import com.moe.puzzle_2.domain.model.PuzzlePiece
import com.moe.puzzle_2.domain.repository.PuzzleRepository

object FakePuzzleRepository : PuzzleRepository {
    override fun getPuzzle() = PuzzleBoard(
        size = BoardSize(width = 618f, height = 561f),
        pieces = listOf(
            piece("1", 0f, 0f, 366f, 278f),
            piece("3", 308f, 0f, 304f, 336f),
            piece("2", 0f, 218f, 308f, 340f),
            piece("4", 250f, 280f, 362f, 280f),
            piece("5", 55f, 48f, 499f, 459f),
        ),
    )

    private fun piece(
        id: String,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
    ) = PuzzlePiece(
        id = id,
        imageUrl = null,
        targetFrame = BoardRect(x = x, y = y, width = width, height = height),
    )
}
/*

{
  "board": {
    "imageUrl": "https://cdn.example.com/puzzles/summer-2026/board.png",
    "width": 618,
    "height": 561
  },
  "pieces": [
    {
      "id": "1",
      "status": "placed",
      "imageUrl": "https://cdn.example.com/puzzles/summer-2026/piece-1.png",
      "frame": {
        "x": 0,
        "y": 0,
        "width": 366,
        "height": 278
      }
    }
    }
  ]
}
* */