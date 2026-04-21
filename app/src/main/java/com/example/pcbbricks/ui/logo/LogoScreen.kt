package com.example.pcbbricks.ui.logo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import android.graphics.Typeface

@Composable
fun LogoScreen(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionManager = com.example.pcbbricks.network.SessionManager(context)

    LaunchedEffect(Unit) {
        delay(3000)
        if (sessionManager.isLoggedIn()) {
            val role = sessionManager.getUserRole()
            if (role == "admin") {
                navController.navigate("admin_home") {
                    popUpTo("logo") { inclusive = true }
                }
            } else {
                navController.navigate("home/false") {
                    popUpTo("logo") { inclusive = true }
                }
            }
        } else {
            navController.navigate("customer_login") {
                popUpTo("logo") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFFF4D03F)),
            contentAlignment = Alignment.Center
        ) {
            val darkGray = Color(0xFF333333)

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2
                val cy = h / 2
                val circleRadius = w * 0.4f

                drawCircle(
                    color = darkGray,
                    radius = circleRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 6.dp.toPx())
                )

                val brickW = 40.dp.toPx()
                val brickH = 18.dp.toPx()
                val spacing = 2.dp.toPx()
                val startY = cy - circleRadius + 50.dp.toPx()

                drawRoundRect(
                    color = darkGray,
                    topLeft = Offset(cx - brickW / 2, startY),
                    size = Size(brickW, brickH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )

                val row2Y = startY + brickH + spacing
                drawRoundRect(
                    color = darkGray,
                    topLeft = Offset(cx - brickW - spacing / 2, row2Y),
                    size = Size(brickW, brickH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                drawRoundRect(
                    color = darkGray,
                    topLeft = Offset(cx + spacing / 2, row2Y),
                    size = Size(brickW, brickH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )

                val row3Y = row2Y + brickH + spacing
                drawRoundRect(
                    color = darkGray,
                    topLeft = Offset(cx - brickW * 1.5f - spacing, row3Y),
                    size = Size(brickW, brickH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                drawRoundRect(
                    color = darkGray,
                    topLeft = Offset(cx - brickW / 2, row3Y),
                    size = Size(brickW, brickH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                drawRoundRect(
                    color = darkGray,
                    topLeft = Offset(cx + brickW * 0.5f + spacing, row3Y),
                    size = Size(brickW, brickH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )

                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = darkGray.toArgb()
                        textSize = 28.dp.toPx()
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = android.graphics.Paint.Align.CENTER
                        isAntiAlias = true
                    }

                    val textY = row3Y + brickH + 45.dp.toPx()
                    drawText("PADMAVATHI", cx, textY, paint)

                    paint.textSize = 14.dp.toPx()
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    paint.letterSpacing = 0.1f

                    val path = android.graphics.Path()
                    val textRadius = circleRadius - 15.dp.toPx()
                    val rect = android.graphics.RectF(
                        cx - textRadius,
                        cy - textRadius,
                        cx + textRadius,
                        cy + textRadius
                    )

                    path.addArc(rect, 150f, -120f)
                    drawTextOnPath("CEMENT BRICKS WORKS", path, 0f, -10f, paint)
                }
            }
        }
    }
}
