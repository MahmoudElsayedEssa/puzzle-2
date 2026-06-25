package com.moe.puzzle_2.presentation.puzzle

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moe.puzzle_2.R
import com.moe.puzzle_2.domain.model.PuzzlePiece
import kotlin.math.roundToInt

@Composable
fun PuzzleRoute(
    viewModel: PuzzleViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PuzzleScreen(
        uiState = uiState,
        onPieceDropped = viewModel::onPieceDropped,
    )
}

@Composable
fun PuzzleScreen(
    uiState: PuzzleUiState,
    onPieceDropped: (String, Float, Float, Float, Float) -> Unit,
) {
    var boardTopLeft by remember { mutableStateOf(Offset.Zero) }
    var boardSizePx by remember { mutableStateOf(IntSize.Zero) }
    var draggingPiece by remember { mutableStateOf<PuzzlePiece?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8EF)),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val aspectRatio = uiState.board.size.width / uiState.board.size.height

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PuzzleBoardCard {
                    PuzzleBoardView(
                        uiState = uiState,
                        modifier = Modifier
                            .widthIn(max = 386.dp)
                            .fillMaxWidth()
                            .aspectRatio(aspectRatio)
                            .onSizeChanged { boardSizePx = it }
                            .onGloballyPositioned { boardTopLeft = it.positionInRoot() },
                    )
                }
            }
        }

        PuzzleTraySheet(
            pieces = uiState.board.pieces.filterNot { it.id in uiState.placedPieceIds },
            isComplete = uiState.isComplete,
            modifier = Modifier.align(Alignment.BottomCenter),
            onDragStart = { piece, position ->
                draggingPiece = piece
                dragPosition = position
            },
            onDrag = { dragPosition += it },
            onDragEnd = { piece ->
                val drop = dragPosition - boardTopLeft
                onPieceDropped(
                    piece.id,
                    drop.x,
                    drop.y,
                    boardSizePx.width.toFloat(),
                    boardSizePx.height.toFloat(),
                )
                draggingPiece = null
                dragPosition = Offset.Zero
            },
            onDragCancel = {
                draggingPiece = null
                dragPosition = Offset.Zero
            },
        )

        draggingPiece?.let { piece ->
            val scaleX = boardSizePx.width / uiState.board.size.width
            val scaleY = boardSizePx.height / uiState.board.size.height
            val pieceWidthPx = piece.targetFrame.width * scaleX
            val pieceHeightPx = piece.targetFrame.height * scaleY

            FloatingPiece(
                piece = piece,
                width = with(density) { pieceWidthPx.toDp() },
                height = with(density) { pieceHeightPx.toDp() },
                modifier = Modifier.offset {
                    IntOffset(
                        x = (dragPosition.x - pieceWidthPx / 2f).roundToInt(),
                        y = (dragPosition.y - pieceHeightPx / 2f).roundToInt(),
                    )
                },
            )
        }
    }
}

@Composable
private fun PuzzleBoardCard(
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFAFBFD))
            .border(1.dp, Color(0xFFFF2B2B), RoundedCornerShape(18.dp))
            .padding(horizontal = 54.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Puzzle Board",
            color = Color.Black,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
        )

        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
private fun PuzzleBoardView(
    uiState: PuzzleUiState,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    Box(
        modifier = modifier,
    ) {
        val boardSizePx = remember { mutableStateOf(IntSize.Zero) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { boardSizePx.value = it },
        ) {
            Image(
                painter = painterResource(R.drawable.puzzle_board_outline),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            val scaleX = boardSizePx.value.width / uiState.board.size.width
            val scaleY = boardSizePx.value.height / uiState.board.size.height

            uiState.board.pieces
                .filter { it.id in uiState.placedPieceIds }
                .forEach { piece ->
                    val frame = piece.targetFrame

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (frame.x * scaleX).roundToInt(),
                                    y = (frame.y * scaleY).roundToInt(),
                                )
                            }
                            .size(
                                width = with(density) { (frame.width * scaleX).toDp() },
                                height = with(density) { (frame.height * scaleY).toDp() },
                            ),
                    ) {
                        Image(
                            painter = painterResource(piece.drawableRes()),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
        }
    }
}

@Composable
private fun PuzzleTraySheet(
    pieces: List<PuzzlePiece>,
    isComplete: Boolean,
    modifier: Modifier = Modifier,
    onDragStart: (PuzzlePiece, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: (PuzzlePiece) -> Unit,
    onDragCancel: () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        tonalElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .border(
                    1.dp,
                    Color(0xFFFFD4D4),
                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                )
                .padding(top = 32.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (isComplete) "Complete" else "Drag & Drop Piece",
                color = Color.Black,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
            )

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                pieces.forEach { piece ->
                    TrayPiece(
                        piece = piece,
                        onDragStart = onDragStart,
                        onDrag = onDrag,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrayPiece(
    piece: PuzzlePiece,
    onDragStart: (PuzzlePiece, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: (PuzzlePiece) -> Unit,
    onDragCancel: () -> Unit,
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }

    PuzzlePieceCard(
        piece = piece,
        size = 104,
        modifier = Modifier
            .onGloballyPositioned { topLeft = it.positionInRoot() }
            .pointerInput(piece.id) {
                detectDragGestures(
                    onDragStart = { onDragStart(piece, topLeft + it) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount)
                    },
                    onDragEnd = { onDragEnd(piece) },
                    onDragCancel = onDragCancel,
                )
            },
    )
}

@Composable
private fun FloatingPiece(
    piece: PuzzlePiece,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(piece.drawableRes()),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = modifier.size(width = width, height = height),
    )
}

@Composable
private fun PuzzlePieceCard(
    piece: PuzzlePiece,
    size: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = size.dp, height = (size * 0.82f).dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFFE1E1E1)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(piece.drawableRes()),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxSize(),
        )
    }
}

private fun PuzzlePiece.drawableRes(): Int = when (id) {
    "1" -> R.drawable.puzzle_piece_1
    "2" -> R.drawable.puzzle_piece_2
    "3" -> R.drawable.puzzle_piece_3
    "4" -> R.drawable.puzzle_piece_4
    "5" -> R.drawable.puzzle_piece_5
    else -> error("Missing drawable for puzzle piece $id")
}
