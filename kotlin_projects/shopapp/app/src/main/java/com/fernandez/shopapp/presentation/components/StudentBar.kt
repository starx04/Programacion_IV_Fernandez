package com.fernandez.shopapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.R
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentSoft
import com.fernandez.shopapp.theme.Border

/** Franja superior con el autor del proyecto. Está en el Scaffold raíz: aparece en todas las pantallas. */
@Composable
fun StudentBar() {
    Column(Modifier.fillMaxWidth().background(AccentSoft).statusBarsPadding()) {
        Text(
            stringResource(R.string.student_name),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Accent,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        )
        HorizontalDivider(color = Border)
    }
}
