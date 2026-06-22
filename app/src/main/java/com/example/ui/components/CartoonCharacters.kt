package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// Color definitions for cute aesthetic
val ColorShinChanSkin = Color(0xFFFFDAB9)
val ColorShinChanShirt = Color(0xFFFF4500)
val ColorBabyBlue = Color(0xFFADD8E6)
val ColorMint = Color(0xFF98FF98)
val ColorPeach = Color(0xFFFFC0CB)
val ColorLavender = Color(0xFFE6E6FA)
val ColorButterCream = Color(0xFFFFFDD0)
val ColorChocobiGreen = Color(0xFF90EE90)
val ColorBoChanOrange = Color(0xFFFFE4C4)
val ColorNoodleYellow = Color(0xFFFFFACD)
val ColorPuddingYellow = Color(0xFFFFE4E1)
val ColorStarYellow = Color(0xFFFFD700)
val ColorRichViolet = Color(0xFFDA70D6)

data class CharacterMeta(
    val name: String,
    val description: String,
    val primaryBgColor: Color
)

object CharacterRegistry {
    val characters = mapOf(
        1 to CharacterMeta("野原新之助", "蜡笔小新：最喜欢动感超人和小饼干", ColorPeach),
        2 to CharacterMeta("樱桃小丸子", "小丸子：古灵精怪、单纯快乐的小学三年级生", ColorButterCream),
        3 to CharacterMeta("吉伊卡哇", "Chiikawa：温柔、胆小而又努力的小可爱", ColorLavender),
        4 to CharacterMeta("小八猫", "Hachiware：小丸的好朋友，开朗乐观会说话的猫咪", ColorBabyBlue),
        5 to CharacterMeta("兔兔乌萨奇", "Usagi: 活力爆表、经常发出呀哈呼叫的搞怪狐尾兔", ColorNoodleYellow),
        6 to CharacterMeta("神犬小白", "Shiro: 蜡笔小新家的棉花糖小棉袄白狗", ColorMint),
        7 to CharacterMeta("小绿龙", "鳄鱼山先生: 巧克比小饼干上的经典小恶魔幼龙", ColorChocobiGreen),
        8 to CharacterMeta("阿呆", "Bo-chan: 总是吸着鼻涕却大智若愚的发呆达人", ColorBoChanOrange),
        9 to CharacterMeta("小玉", "Tama-chan: 小丸子的挚友，温柔聪明的麻花辫眼镜女孩", ColorPuddingYellow),
        10 to CharacterMeta("花轮和彦", "Hanawa: 优雅逗趣的富家少爷，口头禅是Hey, baby", ColorRichViolet),
        11 to CharacterMeta("奇幻流星", "Chiikawa星星: 拥有温暖魔力的许愿流星", ColorStarYellow),
        12 to CharacterMeta("天使焦糖布丁", "Pudding: 摇摇晃晃的可爱焦糖布丁，点缀爱心樱桃", ColorPeach)
    )

    fun getMeta(id: Int): CharacterMeta {
        return characters[id] ?: CharacterMeta("神秘伙伴", "一个可爱的卡通伙伴", Color(0xFFFFF0F5))
    }
}

@Composable
fun CartoonCharacterIcon(
    charId: Int,
    modifier: Modifier = Modifier
) {
    val meta = CharacterRegistry.getMeta(charId)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(meta.primaryBgColor)
            .border(2.dp, Color(0xFF4A4A4A), RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (charId) {
                1 -> { // 蜡笔小新 (Crayon Shin-chan)
                    // Draw cheek outline (famous chubby silhouette)
                    val faceColor = Color(0xFFFFCCAA)
                    val browColor = Color(0xFF222222)

                    // Draw head base
                    drawCircle(faceColor, radius = w * 0.35f, center = Offset(cx, cy * 1.05f))
                    // Chubby cheek swell to left/bottom left
                    drawCircle(faceColor, radius = w * 0.22f, center = Offset(cx - w * 0.18f, cy * 1.15f))

                    // Thick signature eyebrows
                    val leftBrow = Path().apply {
                        moveTo(cx - w * 0.28f, cy - h * 0.15f)
                        quadraticTo(cx - w * 0.18f, cy - h * 0.22f, cx - w * 0.04f, cy - h * 0.12f)
                    }
                    val rightBrow = Path().apply {
                        moveTo(cx + w * 0.04f, cy - h * 0.12f)
                        quadraticTo(cx + w * 0.18f, cy - h * 0.22f, cx + w * 0.28f, cy - h * 0.15f)
                    }
                    drawPath(leftBrow, color = browColor, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
                    drawPath(rightBrow, color = browColor, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))

                    // Big oval eyes
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx - w * 0.12f, cy + h * 0.02f))
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx + w * 0.12f, cy + h * 0.02f))
                    drawCircle(Color.Black, radius = w * 0.05f, center = Offset(cx - w * 0.10f, cy + h * 0.02f))
                    drawCircle(Color.Black, radius = w * 0.05f, center = Offset(cx + w * 0.10f, cy + h * 0.02f))

                    // Rosy flush
                    drawCircle(Color(0xFFFF6688), radius = w * 0.07f, center = Offset(cx - w * 0.22f, cy + h * 0.14f), alpha = 0.6f)
                    drawCircle(Color(0xFFFF6688), radius = w * 0.07f, center = Offset(cx + w * 0.22f, cy + h * 0.14f), alpha = 0.6f)

                    // Simple cute open mouth
                    drawCircle(Color(0xFFE94560), radius = w * 0.06f, center = Offset(cx, cy + h * 0.18f))
                }
                2 -> { // 樱桃小丸子 (Chibi Maruko-chan)
                    val faceColor = Color(0xFFFFDAB9)
                    // Face base
                    drawCircle(faceColor, radius = w * 0.35f, center = Offset(cx, cy * 1.05f))

                    // Zigzag bangs
                    val bangsPath = Path().apply {
                        moveTo(cx - w * 0.40f, cy - h * 0.12f)
                        lineTo(cx - w * 0.30f, cy - h * 0.18f)
                        lineTo(cx - w * 0.20f, cy - h * 0.10f)
                        lineTo(cx - w * 0.10f, cy - h * 0.20f)
                        lineTo(cx, cy - h * 0.10f)
                        lineTo(cx + w * 0.10f, cy - h * 0.20f)
                        lineTo(cx + w * 0.20f, cy - h * 0.10f)
                        lineTo(cx + w * 0.30f, cy - h * 0.18f)
                        lineTo(cx + w * 0.40f, cy - h * 0.12f)
                        quadraticTo(cx + w * 0.40f, cy - h * 0.38f, cx, cy - h * 0.40f)
                        quadraticTo(cx - w * 0.40f, cy - h * 0.38f, cx - w * 0.40f, cy - h * 0.12f)
                        close()
                    }
                    drawPath(bangsPath, color = Color(0xFF1E1E1E))

                    // Rosy round cheeks
                    drawCircle(Color(0xFFFF4F79), radius = w * 0.07f, center = Offset(cx - w * 0.20f, cy + h * 0.15f), alpha = 0.7f)
                    drawCircle(Color(0xFFFF4F79), radius = w * 0.07f, center = Offset(cx + w * 0.20f, cy + h * 0.15f), alpha = 0.7f)

                    // Dots eyes and happy mouth
                    drawCircle(Color(0xFF222222), radius = w * 0.04f, center = Offset(cx - w * 0.11f, cy + h * 0.02f))
                    drawCircle(Color(0xFF222222), radius = w * 0.04f, center = Offset(cx + w * 0.11f, cy + h * 0.02f))

                    // Little curved smile
                    val smile = Path().apply {
                        moveTo(cx - w * 0.07f, cy + h * 0.15f)
                        quadraticTo(cx, cy + h * 0.22f, cx + w * 0.07f, cy + h * 0.15f)
                    }
                    drawPath(smile, color = Color(0xFF222222), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))
                }
                3 -> { // 吉伊卡哇 (Chiikawa)
                    // Draw small pointed ears at corners
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx - w * 0.25f, cy - h * 0.25f))
                    drawCircle(Color.White, radius = w * 0.10f, center = Offset(cx + w * 0.25f, cy - h * 0.25f))

                    // Face base (round fluffy white)
                    drawCircle(Color.White, radius = w * 0.36f, center = Offset(cx, cy * 1.02f))

                    // Outline ears with fine line
                    drawCircle(Color(0xFF4A4A4A), radius = w * 0.10f, center = Offset(cx - w * 0.25f, cy - h * 0.25f), style = Stroke(width = w * 0.04f))
                    drawCircle(Color(0xFF4A4A4A), radius = w * 0.10f, center = Offset(cx + w * 0.25f, cy - h * 0.25f), style = Stroke(width = w * 0.04f))

                    // Re-fill inner body to stack neatly
                    drawCircle(Color.White, radius = w * 0.35f, center = Offset(cx, cy * 1.02f))

                    // Big black-blue eyes with white highlight
                    drawCircle(Color(0xFF1E2A38), radius = w * 0.055f, center = Offset(cx - w * 0.14f, cy + h * 0.04f))
                    drawCircle(Color(0xFF1E2A38), radius = w * 0.055f, center = Offset(cx + w * 0.14f, cy + h * 0.04f))
                    // Sparkles
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx - w * 0.15f, cy + h * 0.025f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx + w * 0.13f, cy + h * 0.025f))

                    // Soft pink blush
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.06f, center = Offset(cx - w * 0.22f, cy + h * 0.16f))
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.06f, center = Offset(cx + w * 0.22f, cy + h * 0.16f))

                    // Happy curve mouth
                    val chiikawaMouth = Path().apply {
                        moveTo(cx - w * 0.04f, cy + h * 0.14f)
                        quadraticTo(cx, cy + h * 0.10f, cx + w * 0.04f, cy + h * 0.14f)
                    }
                    drawPath(chiikawaMouth, color = Color(0xFF4A4A4A), style = Stroke(width = w * 0.035f, cap = StrokeCap.Round))
                }
                4 -> { // 小八猫 (Hachiware)
                    val blueCap = Color(0xFF5ABABC)
                    // Ears
                    drawCircle(blueCap, radius = w * 0.10f, center = Offset(cx - w * 0.25f, cy - h * 0.25f))
                    drawCircle(blueCap, radius = w * 0.10f, center = Offset(cx + w * 0.25f, cy - h * 0.25f))

                    // Large face
                    drawCircle(Color.White, radius = w * 0.36f, center = Offset(cx, cy * 1.02f))

                    // Blue splits on the head top (the pattern) - a divided dome on the forehead
                    val foreheadPattern = Path().apply {
                        moveTo(cx - w * 0.33f, cy - h * 0.12f)
                        quadraticTo(cx - w * 0.24f, cy - h * 0.02f, cx - w * 0.08f, cy - h * 0.03f)
                        lineTo(cx, cy - h * 0.12f)
                        lineTo(cx + w * 0.08f, cy - h * 0.03f)
                        quadraticTo(cx + w * 0.24f, cy - h * 0.02f, cx + w * 0.33f, cy - h * 0.12f)
                        quadraticTo(cx + w * 0.35f, cy - h * 0.32f, cx, cy - h * 0.34f)
                        quadraticTo(cx - w * 0.35f, cy - h * 0.32f, cx - w * 0.33f, cy - h * 0.12f)
                    }
                    drawPath(foreheadPattern, color = blueCap)

                    // Big black-blue eyes
                    drawCircle(Color(0xFF1E2A38), radius = w * 0.055f, center = Offset(cx - w * 0.14f, cy + h * 0.04f))
                    drawCircle(Color(0xFF1E2A38), radius = w * 0.055f, center = Offset(cx + w * 0.14f, cy + h * 0.04f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx - w * 0.15f, cy + h * 0.025f))
                    drawCircle(Color.White, radius = w * 0.02f, center = Offset(cx + w * 0.13f, cy + h * 0.025f))

                    // Pink blush
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.06f, center = Offset(cx - w * 0.22f, cy + h * 0.16f))
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.06f, center = Offset(cx + w * 0.22f, cy + h * 0.16f))

                    // Cat horizontal smile mouth 3
                    val smileLeft = Path().apply {
                        moveTo(cx - w * 0.04f, cy + h * 0.12f)
                        quadraticTo(cx - w * 0.01f, cy + h * 0.16f, cx, cy + h * 0.13f)
                    }
                    val smileRight = Path().apply {
                        moveTo(cx, cy + h * 0.13f)
                        quadraticTo(cx + w * 0.01f, cy + h * 0.16f, cx + w * 0.04f, cy + h * 0.12f)
                    }
                    drawPath(smileLeft, color = Color(0xFF4A4A4A), style = Stroke(width = w * 0.035f, cap = StrokeCap.Round))
                    drawPath(smileRight, color = Color(0xFF4A4A4A), style = Stroke(width = w * 0.035f, cap = StrokeCap.Round))
                }
                5 -> { // 兔兔乌萨奇 (Usagi)
                    val rabbitYellow = Color(0xFFFFF6C3)
                    // Long upright ears
                    val leftEar = Path().apply {
                        moveTo(cx - w * 0.18f, cy - h * 0.25f)
                        quadraticTo(cx - w * 0.20f, cy - h * 0.50f, cx - w * 0.15f, cy - h * 0.52f)
                        quadraticTo(cx - w * 0.05f, cy - h * 0.50f, cx - w * 0.08f, cy - h * 0.25f)
                    }
                    val rightEar = Path().apply {
                        moveTo(cx + w * 0.08f, cy - h * 0.25f)
                        quadraticTo(cx + w * 0.05f, cy - h * 0.50f, cx + w * 0.15f, cy - h * 0.52f)
                        quadraticTo(cx + w * 0.20f, cy - h * 0.49f, cx + w * 0.18f, cy - h * 0.25f)
                    }
                    // Ear outline & fill
                    drawPath(leftEar, color = rabbitYellow)
                    drawPath(rightEar, color = rabbitYellow)

                    // Inner pink ear
                    val leftEarPink = Path().apply {
                        moveTo(cx - w * 0.15f, cy - h * 0.27f)
                        quadraticTo(cx - w * 0.18f, cy - h * 0.44f, cx - w * 0.14f, cy - h * 0.47f)
                        quadraticTo(cx -.09f * w, cy - h * 0.44f, cx - w * 0.11f, cy - h * 0.27f)
                    }
                    drawPath(leftEarPink, color = Color(0xFFFFC0CB))

                    // Base face
                    drawCircle(rabbitYellow, radius = w * 0.35f, center = Offset(cx, cy * 1.02f))

                    // Large circular eyes to show his hyper status
                    drawCircle(Color.White, radius = w * 0.06f, center = Offset(cx - w * 0.13f, cy + h * 0.03f))
                    drawCircle(Color.White, radius = w * 0.06f, center = Offset(cx + w * 0.13f, cy + h * 0.03f))
                    drawCircle(Color.Black, radius = w * 0.03f, center = Offset(cx - w * 0.12f, cy + h * 0.03f))
                    drawCircle(Color.Black, radius = w * 0.03f, center = Offset(cx + w * 0.14f, cy + h * 0.03f))

                    // Excited wide-open smiling mouth!
                    drawCircle(Color(0xFFE94560), radius = w * 0.07f, center = Offset(cx, cy + h * 0.16f))
                    drawCircle(rabbitYellow, radius = w * 0.07f, center = Offset(cx, cy * 1.09f))

                    // Blush
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.05f, center = Offset(cx - w * 0.22f, cy + h * 0.15f))
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.05f, center = Offset(cx + w * 0.22f, cy + h * 0.15f))
                }
                6 -> { // 神犬小白 (Shiro)
                    // Fluffy white cloud face outline using circles
                    drawCircle(Color.White, radius = w * 0.22f, center = Offset(cx, cy * 1.02f))
                    drawCircle(Color.White, radius = w * 0.15f, center = Offset(cx - w * 0.20f, cy * 1.02f))
                    drawCircle(Color.White, radius = w * 0.15f, center = Offset(cx + w * 0.20f, cy * 1.02f))
                    drawCircle(Color.White, radius = w * 0.15f, center = Offset(cx, cy - h * 0.15f))

                    // Fluffy ears hanging down
                    val leftDoggieEar = Path().apply {
                        moveTo(cx - w * 0.28f, cy - h * 0.12f)
                        quadraticTo(cx - w * 0.44f, cy + h * 0.08f, cx - w * 0.28f, cy + h * 0.14f)
                    }
                    val rightDoggieEar = Path().apply {
                        moveTo(cx + w * 0.28f, cy - h * 0.12f)
                        quadraticTo(cx + w * 0.44f, cy + h * 0.08f, cx + w * 0.28f, cy + h * 0.14f)
                    }
                    drawPath(leftDoggieEar, color = Color.White)
                    drawPath(rightDoggieEar, color = Color.White)

                    // Black tiny dots eyes
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx - w * 0.09f, cy - h * 0.03f))
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx + w * 0.09f, cy - h * 0.03f))

                    // Cute simple nose and w-smile
                    drawCircle(Color(0xFF333333), radius = w * 0.03f, center = Offset(cx, cy + h * 0.03f))
                    val mouthP = Path().apply {
                        moveTo(cx - w * 0.04f, cy + h * 0.08f)
                        quadraticTo(cx - w * 0.02f, cy + h * 0.12f, cx, cy + h * 0.09f)
                        quadraticTo(cx + w * 0.02f, cy + h * 0.12f, cx + w * 0.04f, cy + h * 0.08f)
                    }
                    drawPath(mouthP, color = Color.Black, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round))
                }
                7 -> { // 饼干鳄鱼先生 (Chocobi Dinosaur)
                    val greenColor = Color(0xFF6EDC76)
                    val pinkEyeBorder = Color(0xFFFF527B)

                    // Cute polygonal head / rounded star-corner base
                    drawCircle(greenColor, radius = w * 0.35f, center = Offset(cx, cy * 1.05f))

                    // Spikes/Stars represent Chocobi's outer polygon
                    drawCircle(pinkEyeBorder, radius = w * 0.16f, center = Offset(cx - w * 0.14f, cy - h * 0.08f))
                    drawCircle(pinkEyeBorder, radius = w * 0.16f, center = Offset(cx + w * 0.14f, cy - h * 0.08f))

                    // Re-draw inner white eyes over pink spikes
                    drawCircle(Color.White, radius = w * 0.12f, center = Offset(cx - w * 0.14f, cy - h * 0.08f))
                    drawCircle(Color.White, radius = w * 0.12f, center = Offset(cx + w * 0.14f, cy - h * 0.08f))
                    drawCircle(Color.Black, radius = w * 0.05f, center = Offset(cx - w * 0.13f, cy - h * 0.08f))
                    drawCircle(Color.Black, radius = w * 0.05f, center = Offset(cx + w * 0.13f, cy - h * 0.08f))

                    // Red blushing cheeks on green body
                    drawCircle(Color(0xFFFF2A66), radius = w * 0.05f, center = Offset(cx - w * 0.22f, cy + h * 0.14f))
                    drawCircle(Color(0xFFFF2A66), radius = w * 0.05f, center = Offset(cx + w * 0.22f, cy + h * 0.14f))

                    // Big star cookie held in mouth
                    val starPath = Path().apply {
                        moveTo(cx, cy + h * 0.04f)
                        lineTo(cx + w * 0.05f, cy + h * 0.12f)
                        lineTo(cx + w * 0.14f, cy + h * 0.14f)
                        lineTo(cx + w * 0.08f, cy + h * 0.22f)
                        lineTo(cx + w * 0.10f, cy + h * 0.31f)
                        lineTo(cx, cy + h * 0.26f)
                        lineTo(cx - w * 0.10f, cy + h * 0.31f)
                        lineTo(cx - w * 0.08f, cy + h * 0.22f)
                        lineTo(cx - w * 0.14f, cy + h * 0.14f)
                        lineTo(cx - w * 0.05f, cy + h * 0.12f)
                        close()
                    }
                    drawPath(starPath, color = Color(0xFFFFD700))
                }
                8 -> { // 阿呆 (Bo-chan)
                    val skinColor = Color(0xFFFFCC99)
                    // High trim black hair
                    drawArc(
                        color = Color(0xFF222222),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        size = Size(w * 0.76f, h * 0.70f),
                        topLeft = Offset(cx - w * 0.38f, cy - h * 0.33f)
                    )

                    // Face base
                    drawRoundRect(
                        color = skinColor,
                        topLeft = Offset(cx - w * 0.28f, cy - h * 0.10f),
                        size = Size(w * 0.56f, h * 0.52f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.24f, h * 0.24f)
                    )

                    // Blank dot eyes
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx - w * 0.09f, cy + h * 0.08f))
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx + w * 0.09f, cy + h * 0.08f))

                    // Blushing spot on nose area
                    drawCircle(Color(0xFFFFA07A), radius = w * 0.04f, center = Offset(cx, cy + h * 0.18f))

                    // Signature rotating yellow mucus droop (Bo-chan's highlight)
                    val mucusPath = Path().apply {
                        moveTo(cx, cy + h * 0.16f)
                        quadraticTo(cx - w * 0.08f, cy + h * 0.32f, cx - w * 0.04f, cy + h * 0.39f)
                        quadraticTo(cx, cy + h * 0.44f, cx + w * 0.04f, cy + h * 0.39f)
                        quadraticTo(cx + w * 0.08f, cy + h * 0.32f, cx, cy + h * 0.16f)
                    }
                    drawPath(mucusPath, color = Color(0xEED9E54C))
                }
                9 -> { // 小玉 (Tama-chan)
                    val hairColor = Color(0xFF8B4513)
                    val skinColor = Color(0xFFFFE4C4)

                    // Rounded hair backdrop
                    drawCircle(hairColor, radius = w * 0.38f, center = Offset(cx, cy * 1.0f))

                    // Scalp Face
                    drawCircle(skinColor, radius = w * 0.30f, center = Offset(cx, cy * 1.08f))

                    // Glasses (cute twin circular rings)
                    drawCircle(Color(0xFF4A6B82), radius = w * 0.11f, center = Offset(cx - w * 0.13f, cy + h * 0.06f), style = Stroke(width = w * 0.04f))
                    drawCircle(Color(0xFF4A6B82), radius = w * 0.11f, center = Offset(cx + w * 0.13f, cy + h * 0.06f), style = Stroke(width = w * 0.04f))

                    // Tiny black eyes inside glasses
                    drawCircle(Color.Black, radius = w * 0.025f, center = Offset(cx - w * 0.13f, cy + h * 0.06f))
                    drawCircle(Color.Black, radius = w * 0.025f, center = Offset(cx + w * 0.13f, cy + h * 0.06f))

                    // Gentle smile
                    val gentleSmile = Path().apply {
                        moveTo(cx - w * 0.06f, cy + h * 0.22f)
                        quadraticTo(cx, cy + h * 0.27f, cx + w * 0.06f, cy + h * 0.22f)
                    }
                    drawPath(gentleSmile, color = Color.Black, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round))

                    // Pink cheeks
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.05f, center = Offset(cx - w * 0.19f, cy + h * 0.20f))
                    drawCircle(Color(0xFFFFB6C1), radius = w * 0.05f, center = Offset(cx + w * 0.19f, cy + h * 0.20f))
                }
                10 -> { // 花轮同学 (Hanawa-kun)
                    val skinColor = Color(0xFFFFCCAA)
                    val hairColor = Color(
                        if (w.toInt() % 2 == 0) 0xFF5C4033 else 0xFF8B5A2B
                    ) // dark brown

                    // Base head
                    drawCircle(skinColor, radius = w * 0.34f, center = Offset(cx, cy * 1.08f))

                    // Swooping wild styling hair block (sweeps from top-right to bottom-left)
                    val hairSwoop = Path().apply {
                        moveTo(cx - w * 0.36f, cy - h * 0.05f)
                        quadraticTo(cx - w * 0.18f, cy - h * 0.38f, cx + w * 0.18f, cy - h * 0.34f)
                        quadraticTo(cx + w * 0.44f, cy - h * 0.20f, cx + w * 0.36f, cy + h * 0.10f)
                        quadraticTo(cx, cy - h * 0.12f, cx - w * 0.36f, cy - h * 0.05f)
                        close()
                    }
                    drawPath(hairSwoop, color = hairColor)

                    // Dots eyes with single lines as eyelids
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx - w * 0.10f, cy + h * 0.10f))
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx + w * 0.12f, cy + h * 0.10f))

                    // Cheeky smirk mouth
                    val smirk = Path().apply {
                        moveTo(cx - w * 0.08f, cy + h * 0.24f)
                        quadraticTo(cx + w * 0.02f, cy + h * 0.20f, cx + w * 0.09f, cy + h * 0.25f)
                    }
                    drawPath(smirk, color = Color(0xFF222222), style = Stroke(width = w * 0.03f, cap = StrokeCap.Round))
                }
                11 -> { // 奇幻流星 (Chiikawa's Wishing Star)
                    val yellowColor = Color(0xFFFFDF00)

                    // Draw 5 point star shape
                    val starPath = Path().apply {
                        val angle = Math.PI / 5.0
                        for (i in 0..9) {
                            val rDist = if (i % 2 == 0) w * 0.42f else w * 0.20f
                            val theta = i * angle - Math.PI / 2.0
                            val px = cx + (rDist * Math.cos(theta)).toFloat()
                            val py = cy + (rDist * Math.sin(theta)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(starPath, color = yellowColor)

                    // Little eyes
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx - w * 0.08f, cy + h * 0.02f))
                    drawCircle(Color.Black, radius = w * 0.035f, center = Offset(cx + w * 0.08f, cy + h * 0.02f))

                    // Little pink blush
                    drawCircle(Color(0xFFFF69B4), radius = w * 0.04f, center = Offset(cx - w * 0.15f, cy + h * 0.08f))
                    drawCircle(Color(0xFFFF69B4), radius = w * 0.04f, center = Offset(cx + w * 0.15f, cy + h * 0.08f))

                    // Tiny smiley mouth
                    drawArc(
                        color = Color.Black,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        size = Size(w * 0.08f, h * 0.08f),
                        topLeft = Offset(cx - w * 0.04f, cy + h * 0.05f),
                        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
                    )
                }
                12 -> { // 天使焦糖布丁 (Caramel Pudding)
                    val bodyColor = Color(0xFFFCF3C2)
                    val topColor = Color(0xFF8B4513) // Caramel

                    // Draw trapezium pudding body
                    val puddingPath = Path().apply {
                        moveTo(cx - w * 0.22f, cy - h * 0.18f)
                        lineTo(cx + w * 0.22f, cy - h * 0.18f)
                        quadraticTo(cx + w * 0.32f, cy + h * 0.24f, cx + w * 0.28f, cy + h * 0.26f)
                        lineTo(cx - w * 0.28f, cy + h * 0.26f)
                        quadraticTo(cx - w * 0.32f, cy + h * 0.24f, cx - w * 0.22f, cy - h * 0.18f)
                        close()
                    }
                    drawPath(puddingPath, color = bodyColor)

                    // Caramel top overlay
                    val caramelPath = Path().apply {
                        moveTo(cx - w * 0.22f, cy - h * 0.18f)
                        lineTo(cx + w * 0.22f, cy - h * 0.18f)
                        quadraticTo(cx + w * 0.20f, cy - h * 0.08f, cx, cy - h * 0.07f)
                        quadraticTo(cx - w * 0.20f, cy - h * 0.08f, cx - w * 0.22f, cy - h * 0.18f)
                        close()
                    }
                    drawPath(caramelPath, color = topColor)

                    // Tiny smiling eyes and cheeks
                    drawCircle(Color.Black, radius = w * 0.03f, center = Offset(cx - w * 0.10f, cy + h * 0.08f))
                    drawCircle(Color.Black, radius = w * 0.03f, center = Offset(cx + w * 0.10f, cy + h * 0.08f))
                    drawCircle(Color(0xFFFFA07A), radius = w * 0.03f, center = Offset(cx - w * 0.16f, cy + h * 0.12f))
                    drawCircle(Color(0xFFFFA07A), radius = w * 0.03f, center = Offset(cx + w * 0.16f, cy + h * 0.12f))

                    // Smile
                    val smile = Path().apply {
                        moveTo(cx - w * 0.04f, cy + h * 0.12f)
                        quadraticTo(cx, cy + h * 0.17f, cx + w * 0.04f, cy + h * 0.12f)
                    }
                    drawPath(smile, color = Color.Black, style = Stroke(width = w * 0.025f, cap = StrokeCap.Round))

                    // Cherry leaf/berry on top
                    drawCircle(Color.Red, radius = w * 0.06f, center = Offset(cx, cy - h * 0.26f))
                    drawLine(
                        color = Color(0xFF6B8E23),
                        start = Offset(cx, cy - h * 0.26f),
                        end = Offset(cx + w * 0.10f, cy - h * 0.34f),
                        strokeWidth = w * 0.02f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Outer cartoon stroke around the central face shape (helps make things look incredibly sharp!)
            drawCircle(
                color = Color(0xFF4A4A4A),
                radius = w * 0.44f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.035f)
            )
        }
    }
}
