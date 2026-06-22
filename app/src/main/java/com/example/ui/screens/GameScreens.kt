package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.LevelConfig
import com.example.domain.LevelManager
import com.example.domain.Point
import com.example.ui.GameScreen
import com.example.ui.GameViewModel
import com.example.ui.components.CharacterRegistry
import com.example.ui.components.CartoonCharacterIcon
import com.example.ui.components.SoundEffectManager
import com.example.ui.theme.*
import kotlin.math.min

// Reusable spring-click animation for juicy feedback!
fun Modifier.bouncyClick(onClick: () -> Unit) = this.composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bounce"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

@Composable
fun MainGameApp(viewModel: GameViewModel) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GeoBg
    ) {
        when (viewModel.currentScreen) {
            GameScreen.Splash -> SplashScreen(viewModel)
            GameScreen.Guide -> GuideScreen(viewModel)
            GameScreen.LevelSelect -> LevelSelectScreen(viewModel)
            GameScreen.Playing -> PlayingScreen(viewModel)
        }
    }
}

// -------------------------------------------------------------
// SCREEN 1: Splash / Lobby Screen
// -------------------------------------------------------------
@Composable
fun SplashScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App Title Row
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                text = "萌 趣 连 连 看",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GeoPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = null,
                    tint = GeoPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "蜡笔小新 • 樱桃小丸子 • 吉伊卡哇",
                    fontSize = 14.sp,
                    color = GeoMutedText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = null,
                    tint = GeoPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Beautiful Generated Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 24.dp)
                .border(3.dp, GeoDarkAccent, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_game_banner),
                    contentDescription = "Cute Cartoon Lianliankan",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Bottom Gradient Shade for rich look
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xAA000000))
                            )
                        )
                )
                Text(
                    text = "经典重现 • 畅快消除 • 重力变幻",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                )
            }
        }

        // Action Buttons Row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Button: Start Adventure Grid Select
            ToyButton(
                onClick = { viewModel.navigateTo(GameScreen.LevelSelect) },
                backgroundColor = GeoPrimary,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(60.dp)
                    .testTag("start_adventure_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "冒险模式 (50个关卡)",
                        fontSize = 18.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Secondary Button: Time Sprint Challenge
            ToyButton(
                onClick = { viewModel.startSprintMode() },
                backgroundColor = GeoAccent,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(56.dp)
                    .testTag("sprint_mode_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = GeoDarkAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "限时冲刺挑战",
                        fontSize = 16.sp,
                        color = GeoDarkAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Helper Guides & Settings Row
            Row(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Guide index button
                ToyButton(
                    onClick = { viewModel.navigateTo(GameScreen.Guide) },
                    backgroundColor = GeoFooterBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = GeoPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "伙伴图鉴",
                            fontSize = 14.sp,
                            color = GeoPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Reset records button
                ToyButton(
                    onClick = { showResetDialog = true },
                    backgroundColor = Color(0xFFFFDFD3),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = GeoPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "重置关卡",
                            fontSize = 14.sp,
                            color = GeoPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Reset Progress confirmation dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = "重置所有进度？",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "这会清空全部 50 个关卡的星级和得分记录，并将等级重新锁回第 1 关哦！",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("重置", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("取消", color = Color.DarkGray)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

// -------------------------------------------------------------
// SCREEN 2: Gameplay Character Guide
// -------------------------------------------------------------
@Composable
fun GuideScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(GameScreen.Splash) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GeoAccent)
                    .border(1.5.dp, GeoDarkAccent, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = GeoDarkAccent
                )
            }
            Text(
                text = "可爱的消除伙伴",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = GeoText
            )
            // Empty spacer for balance
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cute cards list describing all 12 elements
        val charsList = remember { CharacterRegistry.characters.entries.toList() }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(charsList) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ToySurface, RoundedCornerShape(16.dp))
                        .border(1.5.dp, GeoGridBg, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CartoonCharacterIcon(
                        charId = entry.key,
                        modifier = Modifier
                            .size(70.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = entry.value.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GeoText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entry.value.description,
                            fontSize = 13.sp,
                            color = GeoMutedText,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// SCREEN 3: Adventure Levels Map (50 levels)
// -------------------------------------------------------------
@Composable
fun LevelSelectScreen(viewModel: GameViewModel) {
    val progressList by viewModel.levelProgressList.collectAsState()
    var selectedDifficultyTab by remember { mutableStateOf("EASY") } // "EASY", "NORMAL", "HARD"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(GameScreen.Splash) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GeoAccent)
                    .border(1.5.dp, GeoDarkAccent, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "返回主页",
                    tint = GeoDarkAccent
                )
            }
            Text(
                text = "关 卡 选 择",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GeoText
            )
            // Empty spacer for balance
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Difficulty filter tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GeoGridBg, RoundedCornerShape(14.dp))
                .border(2.dp, GeoDarkAccent, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            val tabs = listOf(
                Triple("EASY", "简易 (1-15)", Color(0xFFFFF0C2)),
                Triple("NORMAL", "普通 (16-35)", GeoAccent),
                Triple("HARD", "困难 (36-50)", Color(0xFFFFC5D3))
            )

            tabs.forEach { (type, label, color) ->
                val isSelected = selectedDifficultyTab == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) color else Color.Transparent)
                        .border(
                            width = if (isSelected) 1.5.dp else 0.dp,
                            color = if (isSelected) GeoDarkAccent else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedDifficultyTab = type }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) GeoDarkAccent else GeoMutedText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Levels Grid filtered by difficulty
        val filteredLevels = remember(selectedDifficultyTab) {
            LevelManager.levels.filter { it.difficulty == selectedDifficultyTab }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredLevels) { config ->
                // Look up DB progress for this level
                val prog = progressList.find { it.levelNumber == config.levelNumber }
                val isUnlocked = prog?.isUnlocked ?: (config.levelNumber == 1)
                val starsCount = prog?.starsCount ?: 0

                val btnBgColor = when (config.difficulty) {
                    "EASY" -> Color(0xFFFFF0C2)
                    "NORMAL" -> GeoAccent
                    else -> Color(0xFFFFC5D3)
                }

                Box(
                    modifier = Modifier
                        .aspectRatio(0.9f)
                        .graphicsLayer {
                            // If locked, darken slightly
                            alpha = if (isUnlocked) 1.0f else 0.5f
                        }
                        .bouncyClick {
                            if (isUnlocked) {
                                viewModel.startLevel(config)
                            }
                        }
                        .background(
                            color = if (isUnlocked) btnBgColor else Color(0xFFE5D5C5),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            color = GeoDarkAccent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("level_btn_${config.levelNumber}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (!isUnlocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = GeoMutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                    text = "${config.levelNumber}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GeoDarkAccent
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                // Draw stars
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (s in 1..3) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (s <= starsCount) GeoStarActive else GeoStarInactive,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
    }
}

// -------------------------------------------------------------
// SCREEN 4: Game Play Board Screen
// -------------------------------------------------------------
@Composable
fun PlayingScreen(viewModel: GameViewModel) {
    val config = viewModel.currentLevelConfig ?: return
    val board = viewModel.board
    val selected = viewModel.selectedTile
    val lines = viewModel.pathLinePoints

    val totalRows = board.size
    val totalCols = if (totalRows > 0) board[0].size else 0

    // Handle Time alert styling
    val isTimeAlert = viewModel.timeLeftSeconds < 15

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP BAR: Title, Timer, Quit, Score
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Exit Button
                IconButton(
                    onClick = { viewModel.navigateTo(GameScreen.LevelSelect) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GeoAccent)
                        .border(1.5.dp, GeoDarkAccent, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "退回关卡",
                        tint = GeoDarkAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Level Info Badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (viewModel.isSprintMode) "限时冲刺战" else "第 ${config.levelNumber} 关",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GeoText
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (config.difficulty == "EASY") "简单难度" else if (config.difficulty == "NORMAL") "普通难度" else "困难难度"} • 重力: ${config.gravityStyle.label}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GeoPrimary
                        )
                    }
                }

                // Time String Formatter and Badge
                val minutes = viewModel.timeLeftSeconds / 60
                val seconds = viewModel.timeLeftSeconds % 60
                val timeString = String.format("%02d:%02d", minutes, seconds)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(GeoAccent)
                        .border(1.5.dp, GeoDarkAccent, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        tint = if (isTimeAlert) Color.Red else GeoDarkAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeString,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isTimeAlert) Color.Red else GeoDarkAccent
                    )
                }
            }

            // MIDDLE DECK: Score & Star Target Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val currentRatio = viewModel.timeLeftSeconds.toFloat() / config.timeLimitSeconds.toFloat()
                val currentStars = when {
                    currentRatio >= 0.50f -> 3
                    currentRatio >= 0.25f -> 2
                    else -> 1
                }

                // Left side Score block
                Column {
                    Text(
                        text = "当前分数",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeoMutedText,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format("%,d", viewModel.score),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = GeoPrimary
                    )
                }

                // Right side Stars rating block
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "星级挑战",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeoMutedText,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (s <= currentStars) GeoStarActive else GeoStarInactive,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Countdown Progress Bar
            val progressRatio = viewModel.timeLeftSeconds.toFloat() / config.timeLimitSeconds.toFloat()
            LinearProgressIndicator(
                progress = progressRatio.coerceIn(0f, 1f),
                color = if (isTimeAlert) Color.Red else GeoPrimary,
                trackColor = GeoGridBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            // CORE BOARD PLAY AREA (Calculates grid constraints dynamically inside BoxWithConstraints)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (totalRows > 0 && totalCols > 0) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        // Max row columns dimensions
                        val colsPlus2 = totalCols
                        val rowsPlus2 = totalRows

                        val cellWidth = maxWidth / colsPlus2
                        val cellHeight = maxHeight / rowsPlus2

                        // Scale cards properly with vertical ratio (aspect = height / width)
                        val tileAspect = 1.15f
                        val cellSize = min(cellWidth.value, cellHeight.value / tileAspect).dp

                        val gridWidth = cellSize * colsPlus2
                        val gridHeight = cellSize * tileAspect * rowsPlus2

                        Box(
                            modifier = Modifier
                                .size(width = gridWidth, height = gridHeight)
                                .background(GeoGridBg, RoundedCornerShape(20.dp))
                                .border(1.5.dp, GeoDarkAccent, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            // Layout cells utilizing relative layout rows
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                for (r in 0 until totalRows) {
                                    Row(
                                        modifier = Modifier.height(cellSize * tileAspect),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        for (c in 0 until totalCols) {
                                            val cellVal = board[r][c]
                                            val isCellSelected = selected != null && selected.r == r && selected.c == c

                                            Box(
                                                modifier = Modifier
                                                    .size(width = cellSize, height = cellSize * tileAspect)
                                                    .padding(1.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (r == 0 || r == totalRows - 1 || c == 0 || c == totalCols - 1) {
                                                    // Boundary margin lanes, always invisible helper cells
                                                    Spacer(modifier = Modifier.fillMaxSize())
                                                } else {
                                                    if (cellVal != 0) {
                                                        CartoonCharacterIcon(
                                                            charId = cellVal,
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .bouncyClick { viewModel.onTileClicked(r, c) }
                                                                .graphicsLayer {
                                                                    // Glow halo scale effect if item is selected
                                                                    if (isCellSelected) {
                                                                        scaleX = 1.05f
                                                                        scaleY = 1.05f
                                                                    }
                                                                }
                                                                .border(
                                                                    width = if (isCellSelected) 3.dp else 0.dp,
                                                                    color = if (isCellSelected) GeoPrimary else Color.Transparent,
                                                                    shape = RoundedCornerShape(14.dp)
                                                                )
                                                                .testTag("tile_${r}_${c}")
                                                        )
                                                    } else {
                                                        // Cleared spot draws simple table grid shadow
                                                        Box(
                                                            modifier = Modifier
                                                                .size(cellSize * 0.7f)
                                                                .background(GeoBg, RoundedCornerShape(10.dp))
                                                                .border(1.dp, GeoFooterBg, RoundedCornerShape(10.dp))
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // OVERLAPPING GLOWING PATH LINE COVER
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                lines?.let { pts ->
                                    if (pts.size >= 2) {
                                        val strokePath = Path()
                                        for (i in pts.indices) {
                                            val p = pts[i]
                                            val x = (p.c + 0.5f) / colsPlus2 * size.width
                                            val y = (p.r + 0.5f) / rowsPlus2 * size.height
                                            if (i == 0) {
                                                strokePath.moveTo(x, y)
                                            } else {
                                                strokePath.lineTo(x, y)
                                            }
                                        }

                                        // Draw thick halo line
                                        drawPath(
                                            path = strokePath,
                                            color = Color(0xFFFF4D6D),
                                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        // Draw bright laser center core
                                        drawPath(
                                            path = strokePath,
                                            color = Color(0xFFFFE03B),
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TOOL BAR ROW: Hints, Shuffle, Pause
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pause Menu Button
                ToyButton(
                    onClick = { viewModel.togglePause() },
                    backgroundColor = Color(0xFFFFF0C2),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Pause, contentDescription = "暂停", tint = GeoPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "暂停", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GeoPrimary)
                    }
                }

                // Shuffle Board Button
                ToyButton(
                    onClick = { viewModel.shuffleBoard() },
                    backgroundColor = GeoAccent,
                    enabled = viewModel.shufflesLeft > 0 || viewModel.isSprintMode,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("shuffle_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Casino, contentDescription = "洗牌", tint = GeoDarkAccent)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isSprintMode) "自动洗牌" else "洗牌 (${viewModel.shufflesLeft})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GeoDarkAccent
                        )
                    }
                }

                // Help Hint Search Button
                ToyButton(
                    onClick = { viewModel.triggerHint() },
                    backgroundColor = Color(0xFFFFDFD3),
                    enabled = viewModel.hintsLeft > 0 || viewModel.isSprintMode,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("hint_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.LiveHelp, contentDescription = "提示", tint = GeoPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.isSprintMode) "无限提示" else "提示 (${viewModel.hintsLeft})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GeoPrimary
                        )
                    }
                }
            }
        }

        // Deadlock Auto-Shuffle Overlay (Nice alert slide-in!)
        AnimatedVisibility(
            visible = viewModel.isDeadlockingSignal,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x33000000)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.width(240.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GroupWork,
                            contentDescription = null,
                            tint = Color(0xFF856404),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "无路可走，正在洗牌...",
                            color = Color(0xFF856404),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // ----------------- MODAL OVERLAYS -----------------

        // 1. GAME WIN DIALOG
        if (viewModel.showWinDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(320.dp)
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .border(3.dp, Color(0xFF4A4A4A), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "通 关 成 功",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF5ABABC)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bouncy Star Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (s in 1..3) {
                            val active = s <= viewModel.starsEarned
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (active) Color(0xFFFFD700) else Color(0xFFCCCCCC),
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(text = "恭喜消除完所有方块！", fontSize = 14.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "得分记录: ", fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(text = "${viewModel.score}", fontWeight = FontWeight.Black, color = Color.DarkGray)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "最佳历史: ", fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(text = "${maxOf(viewModel.score, viewModel.levelHighScore)}", fontWeight = FontWeight.Black, color = Color.DarkGray)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToyButton(
                            onClick = { viewModel.navigateTo(GameScreen.LevelSelect) },
                            backgroundColor = Color(0xFFE0E0E0),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(text = "返回地图", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }

                        ToyButton(
                            onClick = {
                                val nextLevelNum = config.levelNumber + 1
                                if (nextLevelNum <= 50) {
                                    viewModel.startLevel(LevelManager.getConfig(nextLevelNum))
                                } else {
                                    viewModel.navigateTo(GameScreen.LevelSelect)
                                }
                            },
                            backgroundColor = Color(0xFFFF85A1),
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp)
                                .testTag("next_level_btn")
                        ) {
                            Text(
                                text = if (config.levelNumber >= 50) "圆满完结" else "下一关",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 2. GAME LOSE DIALOG
        if (viewModel.showLoseDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(300.dp)
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .border(3.dp, Color(0xFF4A4A4A), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "时间到了哟",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE56B6F)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Icon(
                        imageVector = Icons.Default.SentimentVeryDissatisfied,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "别泄气，多用用提示和洗牌助手，再试一次吧！",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ToyButton(
                            onClick = { viewModel.navigateTo(GameScreen.LevelSelect) },
                            backgroundColor = Color(0xFFE0E0E0),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(text = "返回地图", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }

                        ToyButton(
                            onClick = { viewModel.startLevel(config) },
                            backgroundColor = Color(0xFFFF85A1),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                        ) {
                            Text(text = "重新游玩", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // 3. GAME PAUSS MENU DIALOG
        if (viewModel.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(280.dp)
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .border(3.dp, Color(0xFF4A4A4A), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "游 戏 暂 停",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF333333)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Resume play button
                    ToyButton(
                        onClick = { viewModel.togglePause() },
                        backgroundColor = Color(0xFFC7F9CC),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(text = "恢复游戏", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                    }

                    // Restart level button
                    ToyButton(
                        onClick = { viewModel.startLevel(config) },
                        backgroundColor = Color(0xFFC1F0F6),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(text = "重新开始关卡", fontWeight = FontWeight.Bold, color = Color(0xFF0D3B66))
                    }

                    // Return selection map button
                    ToyButton(
                        onClick = { viewModel.navigateTo(GameScreen.LevelSelect) },
                        backgroundColor = Color(0xFFE0E0E0),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(text = "返回主菜单", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// REUSABLE TOY BUTTON: High polished 3D arcade shape!
// -------------------------------------------------------------
@Composable
fun ToyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFFFF9BB5),
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkEdgeColor = Color(0xFF333333)

    Box(
        modifier = modifier
            .bouncyClick { if (enabled) onClick() }
            .then(
                if (enabled) {
                    Modifier
                        .background(darkEdgeColor, RoundedCornerShape(16.dp))
                        .padding(bottom = 4.dp) // Creates 3D depth ridge offset
                } else {
                    Modifier
                }
            )
            .background(
                color = if (enabled) backgroundColor else Color(0xFFE0E0E0),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 2.dp,
                color = darkEdgeColor,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        val alphaVal = if (enabled) 1.0f else 0.5f
        Box(modifier = Modifier.graphicsLayer { alpha = alphaVal }) {
            content()
        }
    }
}
