package com.weather.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.weather.app.presentation.theme.GlassBorderLight
import com.weather.app.presentation.theme.GlassLight

/**
 * A frosted-glass styled container: a soft translucent gradient fill with a
 * subtle light border, used across Home/Details to "float" content above
 * the animated weather background.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GlassLight, Color(0x14FFFFFF))
                )
            )
            .border(width = 1.dp, color = GlassBorderLight, shape = shape)
            .padding(contentPadding)
    ) {
        content()
    }
}
