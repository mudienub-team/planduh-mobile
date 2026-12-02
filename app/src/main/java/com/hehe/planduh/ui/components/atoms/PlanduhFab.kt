package com.hehe.planduh.ui.components.atoms

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.theme.PlanduhColors

/** Round primary "+" button. KomoUI has no FAB, so this is ours. */
@Composable
fun PlanduhFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.size(56.dp),
        shape = CircleShape,
        containerColor = PlanduhColors.Primary,
        contentColor = PlanduhColors.TextInverse,
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}
