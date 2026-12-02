package com.hehe.planduh.ui.components.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTextStyles

/** Uppercase label above any control (input, select, chips): "MATA PELAJARAN". */
@Composable
fun LabeledField(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier) {
        Text(label.uppercase(), style = PlanduhTextStyles.fieldLabel, color = PlanduhColors.TextSecondary)
        Spacer(Modifier.height(6.dp))
        content()
    }
}
