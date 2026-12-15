package com.example.inframonitor.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.inframonitor.ui.theme.SurfaceAlt

fun Modifier.shimmerEffect(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerColors = listOf(
        SurfaceAlt.copy(alpha = 0.6f),
        SurfaceAlt.copy(alpha = 0.15f),
        SurfaceAlt.copy(alpha = 0.6f)
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    background(brush)
}

@Composable
fun SkeletonCard(
    modifier: Modifier = Modifier,
    height: Int = 80
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(SurfaceAlt.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .shimmerEffect()
    )
}

@Composable
fun DashboardSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        SkeletonCard(height = 56)
        SkeletonCard(height = 100)
        SkeletonCard(height = 100)
        SkeletonCard(height = 100)
        SkeletonCard(height = 64)
        SkeletonCard(height = 64)
    }
}

@Composable
fun ContainersSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonCard(height = 48)
        SkeletonCard(height = 36)
        SkeletonCard(height = 84)
        SkeletonCard(height = 84)
        SkeletonCard(height = 84)
        SkeletonCard(height = 84)
    }
}

@Composable
fun HealthCheckSkeleton() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SkeletonCard(height = 52)
        SkeletonCard(height = 52)
        SkeletonCard(height = 52)
    }
}
