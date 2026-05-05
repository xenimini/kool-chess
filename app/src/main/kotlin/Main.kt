package com.chess.kool

import de.fabmax.kool.EditorApp
import de.fabmax.kool.KoolContext
import de.fabmax.kool.math.Vec3f
import de.fabmax.kool.scene.Mesh
import de.fabmax.kool.scene.Scene
import de.fabmax.kool.scene.geometry.BoxGeometry
import de.fabmax.kool.scene.geometry.SphereGeometry
import de.fabmax.kool.ui.Surface
import de.fabmax.kool.ui.Text
import de.fabmax.kool.ui.modifier.Modifier
import de.fabmax.kool.util.Color
import de.fabmax.kool.util.MdColor
import kotlin.math.abs

// ============================================
// КЛАСС ШАХМАТНОЙ ИГРЫ
// ============================================

class ChessGame : EditorApp() {

    // Игровая доска 8x8: null - пусто, иначе строка с названием фигуры
    val board = Array(8) { arrayOfNulls<String>(8) }

    // Ссылки на 3D модели фигур для перемещения
    val piecesMeshes = mutableMapOf<Pair<Int, Int>, Mesh>()

    // Состояние игры
    var selectedX: Int = -1
    var selectedZ: Int = -1
    var currentPlayer: String = "White" // White или Black
    var gameOver: Boolean = false
    var winner: String? = null

    init {
        setupInitialBoard()
    }

    // Начальная расстановка фигур
    private fun setupInitialBoard() {
        // Белые фигуры (ряд 0 и 1)
        board[0][0] = "WhiteRook"
        board[1][0] = "WhiteKnight"
        board[2][0] = "WhiteBishop"
        board[3][0] = "WhiteQueen"
        board[4][0] = "WhiteKing"
        board[5][0] = "WhiteBishop"
        board[6][0] = "WhiteKnight"
        board[7][0] = "WhiteRook"

        for (i in 0..7) {
            board[i][1] = "WhitePawn"
        }

        // Черные фигуры (ряд 6 и 7)
        board[0][7] = "BlackRook"
        board[1][7] = "BlackKnight"
        board[2][7] = "BlackBishop"
        board[3][7] = "BlackQueen"
        board[4][7] = "BlackKing"
        board[5][7] = "BlackBishop"
        board[6][7] = "BlackKnight"
        board[7][7] = "BlackRook"

        for (i in 0..7) {
            board[i][6] = "BlackPawn"
        }
    }

    override fun Scene.setupScene(ctx: KoolContext) {
        // Настройка камеры
        camera.setPosition(-6.0, 12.0, -8.0)
        camera.lookAt(0.0, 0.0, 0.0)

        // Создаем шахматную доску
        createBoard()

        // Создаем все фигуры
        for (x in 0..7) {
            for (z in 0..7) {
                board[x][z]?.let { pieceType ->
                    createPiece(pieceType, x, z)
                }
            }
        }

        // Добавляем свет
        createLighting()

        // Добавляем UI
        setupUI(ctx)

        // Обработка кликов мыши
        setupInputHandling(ctx)
    }

    private fun Scene.createBoard() {
        val darkColor = Color(0.6f, 0.4f, 0.2f)   // Темно-коричневый
        val lightColor = Color(0.95f, 0.9f, 0.8f) // Светло-бежевый

        for (x in 0..7) {
            for (z in 0..7) {
                val isDark = (x + z) % 2 == 1
                val boxColor = if (isDark) darkColor else lightColor

                val geometry = BoxGeometry(width = 0.95f, height = 0.15f, depth = 0.95f)
                val mesh = Mesh(geometry) {
                    generateDefaultColors(boxColor)
                    shader = de.fabmax.kool.scene.shader.Standard3dShader()
                }
                mesh.translate(Vec3f(x - 3.5f, -0.1f, z - 3.5f))
                addChild(mesh)
            }
        }
    }

    private fun Scene.createPiece(pieceType: String, x: Int, z: Int) {
        val isWhite = pieceType.startsWith("White")
        val mainColor = if (isWhite) MdColor.GREY_200 else MdColor.GREY_800
        val accentColor = if (isWhite) Color.WHITE else Color.GRAY

        val posX = x - 3.5f
        val posZ = z - 3.5f

        val mesh = when {
            pieceType.contains("Pawn") -> createPawn(mainColor, accentColor)
            pieceType.contains("Rook") -> createRook(mainColor, accentColor)
            pieceType.contains("Knight") -> createKnight(mainColor, accentColor)
            pieceType.contains("Bishop") -> createBishop(mainColor, accentColor)
            pieceType.contains("Queen") -> createQueen(mainColor, accentColor)
            pieceType.contains("King") -> createKing(mainColor, accentColor)
            else -> createDefaultPiece(mainColor)
        }

        mesh.translate(Vec3f(posX, 0.2f, posZ))
        addChild(mesh)
        piecesMeshes[x to z] = mesh
    }

    private fun createPawn(mainColor: Color, accentColor: Color): Mesh {
        val geometry = SphereGeometry(radius = 0.32f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun createRook(mainColor: Color, accentColor: Color): Mesh {
        val geometry = BoxGeometry(width = 0.6f, height = 0.55f, depth = 0.6f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun createKnight(mainColor: Color, accentColor: Color): Mesh {
        val geometry = BoxGeometry(width = 0.5f, height = 0.5f, depth = 0.45f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun createBishop(mainColor: Color, accentColor: Color): Mesh {
        val geometry = BoxGeometry(width = 0.48f, height = 0.55f, depth = 0.48f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun createQueen(mainColor: Color, accentColor: Color): Mesh {
        val geometry = BoxGeometry(width = 0.55f, height = 0.6f, depth = 0.55f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun createKing(mainColor: Color, accentColor: Color): Mesh {
        val geometry = BoxGeometry(width = 0.58f, height = 0.65f, depth = 0.58f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun createDefaultPiece(mainColor: Color): Mesh {
        val geometry = BoxGeometry(width = 0.5f, height = 0.5f, depth = 0.5f)
        return Mesh(geometry) {
            generateDefaultColors(mainColor)
            shader = de.fabmax.kool.scene.shader.Standard3dShader()
        }
    }

    private fun Scene.createLighting() {
        // Добавляем направленный свет
        val lightDir = Vec3f(-1f, -2f, -1f).normalize()
        // В Kool свет добавляется автоматически, но для лучшего эффекта
        // можно настроить ambient
    }

    private fun setupUI(ctx: KoolContext) {
        Surface(modifier = Modifier.fillMaxSize()).renderOffscreen(ctx) {
            // Заголовок игры
            Text(
                text = "Шахматы на Kool-Engine",
                modifier = Modifier.padding(20.dp),
                color = Color.WHITE,
                textSize = 24.dp
            )

            // Текущий игрок
            Text(
                text = if (!gameOver) "Ход: $currentPlayer" else "Победил: $winner!",
                modifier = Modifier.padding(20.dp).paddingTop(60.dp),
                color = if (currentPlayer == "White") MdColor.YELLOW_200 else MdColor.CYAN_200,
                textSize = 18.dp
            )

            // Подсказка
            if (selectedX != -1 && !gameOver) {
                Text(
                    text = "Выбрана клетка: ${'A' + selectedX}${8 - selectedZ}",
                    modifier = Modifier.padding(20.dp).paddingTop(100.dp),
                    color = Color.GREEN,
                    textSize = 14.dp
                )
            }

            // Кнопка рестарта
            de.fabmax.kool.ui.Button(
                text = "Новая игра",
                modifier = Modifier.padding(20.dp).paddingTop(800.dp),
                onClick = {
                    restartGame()
                }
            )
        }
    }

    private fun setupInputHandling(ctx: KoolContext) {
        ctx.inputHandler.pickNode = { node, _, _ ->
            if (gameOver) return@pickNode true

            // Ищем, на какую фигуру кликнули
            val clickedPiece = piecesMeshes.entries.find { it.value == node }

            if (clickedPiece != null) {
                val (x, z) = clickedPiece.key
                val piece = board[x][z]

                // Если ничего не выбрано
                if (selectedX == -1) {
                    // Проверяем, что фигура существует и принадлежит текущему игроку
                    if (piece != null && piece.startsWith(currentPlayer)) {
                        selectedX = x
                        selectedZ = z
                        highlightPiece(clickedPiece.value, true)
                    }
                }
                // Если уже есть выбранная фигура
                else {
                    // Пробуем сделать ход
                    val isValid = movePiece(selectedX, selectedZ, x, z)

                    if (isValid) {
                        // Смена игрока
                        currentPlayer = if (currentPlayer == "White") "Black" else "White"

                        // Проверка на победу
                        checkGameOver()
                    }

                    // Снимаем подсветку с предыдущей фигуры
                    piecesMeshes[selectedX to selectedZ]?.let { oldMesh ->
                        highlightPiece(oldMesh, false)
                    }

                    // Сбрасываем выделение
                    selectedX = -1
                    selectedZ = -1
                }
            }

            true
        }
    }

    private fun highlightPiece(mesh: Mesh, highlight: Boolean) {
        if (highlight) {
            mesh.generateDefaultColors(Color.GREEN)
        } else {
            // Возвращаем исходный цвет на основе фигуры
            val entry = piecesMeshes.entries.find { it.value == mesh }
            if (entry != null) {
                val (x, z) = entry.key
                val piece = board[x][z]
                if (piece != null) {
                    val isWhite = piece.startsWith("White")
                    val color = if (isWhite) MdColor.GREY_200 else MdColor.GREY_800
                    mesh.generateDefaultColors(color)
                }
            }
        }
    }

    private fun movePiece(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        val piece = board[fromX][fromZ] ?: return false

        // Нельзя есть свои фигуры
        val targetPiece = board[toX][toZ]
        if (targetPiece != null && targetPiece.startsWith(currentPlayer)) {
            return false
        }

        // Проверка правильности хода в зависимости от типа фигуры
        val isValid = when {
            piece.contains("Pawn") -> isValidPawnMove(fromX, fromZ, toX, toZ, piece)
            piece.contains("Rook") -> isValidRookMove(fromX, fromZ, toX, toZ)
            piece.contains("Knight") -> isValidKnightMove(fromX, fromZ, toX, toZ)
            piece.contains("Bishop") -> isValidBishopMove(fromX, fromZ, toX, toZ)
            piece.contains("Queen") -> isValidQueenMove(fromX, fromZ, toX, toZ)
            piece.contains("King") -> isValidKingMove(fromX, fromZ, toX, toZ)
            else -> false
        }

        if (!isValid) return false

        // Проверка, что путь свободен (для фигур, которые не прыгают)
        if (!piece.contains("Knight") && !isPathClear(fromX, fromZ, toX, toZ)) {
            return false
        }

        // Выполняем ход
        executeMove(fromX, fromZ, toX, toZ)
        return true
    }

    private fun isValidPawnMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int, piece: String): Boolean {
        val direction = if (piece.startsWith("White")) 1 else -1
        val startRow = if (piece.startsWith("White")) 1 else 6
        val dx = abs(toX - fromX)
        val dz = toZ - fromZ
        val targetPiece = board[toX][toZ]

        // Ход вперед на 1 клетку
        if (dx == 0 && dz == direction && targetPiece == null) {
            return true
        }

        // Ход вперед на 2 клетки с начальной позиции
        if (dx == 0 && dz == 2 * direction && fromZ == startRow && targetPiece == null) {
            // Проверяем, что промежуточная клетка пуста
            val midZ = fromZ + direction
            return board[toX][midZ] == null
        }

        // Взятие по диагонали
        if (dx == 1 && dz == direction && targetPiece != null && targetPiece.startsWith(if (piece.startsWith("White")) "Black" else "White")) {
            return true
        }

        return false
    }

    private fun isValidRookMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        return fromX == toX || fromZ == toZ
    }

    private fun isValidKnightMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        val dx = abs(toX - fromX)
        val dz = abs(toZ - fromZ)
        return (dx == 2 && dz == 1) || (dx == 1 && dz == 2)
    }

    private fun isValidBishopMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        return abs(toX - fromX) == abs(toZ - fromZ)
    }

    private fun isValidQueenMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        return isValidRookMove(fromX, fromZ, toX, toZ) || isValidBishopMove(fromX, fromZ, toX, toZ)
    }

    private fun isValidKingMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        val dx = abs(toX - fromX)
        val dz = abs(toZ - fromZ)
        return dx <= 1 && dz <= 1
    }

    private fun isPathClear(fromX: Int, fromZ: Int, toX: Int, toZ: Int): Boolean {
        val dx = (toX - fromX).sign
        val dz = (toZ - fromZ).sign

        var x = fromX + dx
        var z = fromZ + dz

        while (x != toX || z != toZ) {
            if (board[x][z] != null) return false
            x += dx
            z += dz
        }

        return true
    }

    private fun executeMove(fromX: Int, fromZ: Int, toX: Int, toZ: Int) {
        val piece = board[fromX][fromZ]!!

        // Удаляем целевую фигуру (если есть)
        piecesMeshes[toX to toZ]?.removeFromParent()
        piecesMeshes.remove(toX to toZ)

        // Перемещаем фигуру
        board[toX][toZ] = piece
        board[fromX][fromZ] = null

        // Перемещаем 3D модель
        piecesMeshes[fromX to fromZ]?.let { mesh ->
            mesh.removeFromParent()
            piecesMeshes.remove(fromX to fromZ)

            val newMesh = when {
                piece.contains("Pawn") -> createPawn(
                    if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                    Color.WHITE
                )
                piece.contains("Rook") -> createRook(
                    if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                    Color.WHITE
                )
                piece.contains("Knight") -> createKnight(
                    if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                    Color.WHITE
                )
                piece.contains("Bishop") -> createBishop(
                    if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                    Color.WHITE
                )
                piece.contains("Queen") -> createQueen(
                    if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                    Color.WHITE
                )
                piece.contains("King") -> createKing(
                    if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                    Color.WHITE
                )
                else -> createDefaultPiece(if (piece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800)
            }

            val posX = toX - 3.5f
            val posZ = toZ - 3.5f
            newMesh.translate(Vec3f(posX, 0.2f, posZ))

            // Добавляем модель обратно на сцену
            scene.addChild(newMesh)
            piecesMeshes[toX to toZ] = newMesh
        }

        // Превращение пешки (если дошла до конца)
        if (piece.contains("Pawn") && (toZ == 0 || toZ == 7)) {
            val newPiece = if (piece.startsWith("White")) "WhiteQueen" else "BlackQueen"
            board[toX][toZ] = newPiece

            // Пересоздаем фигуру как ферзя
            piecesMeshes[toX to toZ]?.removeFromParent()
            val queen = createQueen(
                if (newPiece.startsWith("White")) MdColor.GREY_200 else MdColor.GREY_800,
                Color.WHITE
            )
            queen.translate(Vec3f(toX - 3.5f, 0.2f, toZ - 3.5f))
            scene.addChild(queen)
            piecesMeshes[toX to toZ] = queen
        }
    }

    private fun checkGameOver() {
        // Проверяем, есть ли у текущего игрока король на доске
        val opponent = if (currentPlayer == "White") "Black" else "White"
        var hasKing = false

        for (x in 0..7) {
            for (z in 0..7) {
                if (board[x][z] == "${opponent}King") {
                    hasKing = true
                    break
                }
            }
        }

        if (!hasKing) {
            gameOver = true
            winner = currentPlayer
        }
    }

    private fun restartGame() {
        // Очищаем доску
        for (x in 0..7) {
            for (z in 0..7) {
                board[x][z] = null
            }
        }

        // Удаляем все фигуры со сцены
        piecesMeshes.values.forEach { it.removeFromParent() }
        piecesMeshes.clear()

        // Сбрасываем состояние
        setupInitialBoard()
        selectedX = -1
        selectedZ = -1
        currentPlayer = "White"
        gameOver = false
        winner = null

        // Пересоздаем фигуры
        for (x in 0..7) {
            for (z in 0..7) {
                board[x][z]?.let { pieceType ->
                    createPiece(pieceType, x, z)
                }
            }
        }
    }
}

// ============================================
// ТОЧКА ВХОДА
// ============================================

fun main() {
    ChessGame().start()
}