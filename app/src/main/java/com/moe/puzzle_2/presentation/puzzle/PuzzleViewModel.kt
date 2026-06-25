package com.moe.puzzle_2.presentation.puzzle

import androidx.lifecycle.ViewModel
import com.moe.puzzle_2.data.FakePuzzleRepository
import com.moe.puzzle_2.domain.repository.PuzzleRepository
import com.moe.puzzle_2.domain.usecase.TryPlacePieceUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class PuzzleViewModel(
    private val repository: PuzzleRepository = FakePuzzleRepository,
    private val tryPlacePiece: TryPlacePieceUseCase = TryPlacePieceUseCase(),
) : ViewModel() {
    private val board = repository.getPuzzle()

    private val _uiState = MutableStateFlow(
        PuzzleUiState(
            board = board,
            placedPieceIds = emptySet(),
        ),
    )
    val uiState: StateFlow<PuzzleUiState> = _uiState

    fun onPieceDropped(
        pieceId: String,
        dropX: Float,
        dropY: Float,
        renderedBoardWidth: Float,
        renderedBoardHeight: Float,
    ) {
        val state = _uiState.value
        if (pieceId in state.placedPieceIds) return
        val piece = state.board.pieces.firstOrNull { it.id == pieceId } ?: return

        if (tryPlacePiece(state.board, piece, dropX, dropY, renderedBoardWidth, renderedBoardHeight)) {
            _uiState.update { it.copy(placedPieceIds = it.placedPieceIds + pieceId) }
        }
    }
}
