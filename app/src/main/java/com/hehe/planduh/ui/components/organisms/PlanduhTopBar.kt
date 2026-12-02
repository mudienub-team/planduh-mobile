package com.hehe.planduh.ui.components.organisms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.ButtonVariant
import com.komoui.components.IconButton

/** Sub-screen header: back chevron on the left, centered title. */
@Composable
fun PlanduhTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Box(modifier.fillMaxWidth().height(56.dp)) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                variant = ButtonVariant.Ghost,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Kembali")
            }
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = PlanduhColors.TextPrimary,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}
