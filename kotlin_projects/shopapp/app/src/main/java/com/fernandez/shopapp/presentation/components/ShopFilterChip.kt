package com.fernandez.shopapp.presentation.components

import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextSecondary

/** Chip de filtro de los listados (catálogo, pedidos, administración). */
@Composable
fun ShopFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = AccentOnDark,
            containerColor = Surface2,
            labelColor = TextSecondary,
        ),
    )
}
