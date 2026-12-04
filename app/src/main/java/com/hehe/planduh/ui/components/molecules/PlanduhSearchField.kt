package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hehe.planduh.ui.theme.PlanduhColors
import com.komoui.components.Input

/** KomoUI Input with a search icon in front ("Cari catatan..."). */
@Composable
fun PlanduhSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Cari...",
) {
    Input(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = placeholder,
        leadingIcon = {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = PlanduhColors.TextSecondary)
        },
        singleLine = true,
    )
}
