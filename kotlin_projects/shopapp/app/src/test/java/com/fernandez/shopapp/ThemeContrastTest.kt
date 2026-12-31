package com.fernandez.shopapp

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Info
import com.fernandez.shopapp.theme.OnAccent
import com.fernandez.shopapp.theme.StatusShipped
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import com.fernandez.shopapp.theme.Warning
import org.junit.Assert.assertTrue
import org.junit.Test

/** WCAG AA pide un contraste de al menos 4.5:1 para texto normal. */
class ThemeContrastTest {

    private val accents = mapOf(
        "Accent" to Accent, "Success" to Success, "Warning" to Warning,
        "Error" to Error, "Info" to Info, "StatusShipped" to StatusShipped,
    )

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    private fun assertReadable(name: String, text: Color, background: Color) {
        val ratio = contrast(text, background)
        assertTrue("$name: contraste $ratio", ratio >= 4.5f)
    }

    @Test
    fun textos_seLeenSobreTodosLosFondos() {
        val texts = accents + mapOf("TextPrimary" to TextPrimary, "TextSecondary" to TextSecondary)
        texts.forEach { (name, color) ->
            listOf(Background, Surface, Surface2).forEach { assertReadable(name, color, it) }
        }
    }

    @Test
    fun etiquetas_seLeenSobreSuPropioTinte() {
        accents.forEach { (name, color) ->
            assertReadable("$name sobre su tinte", color, color.copy(alpha = 0.12f).compositeOver(Surface))
        }
    }

    @Test
    fun botones_textoLegible() {
        assertReadable("OnAccent", OnAccent, Accent)
        assertReadable("OnAccent sobre Error", OnAccent, Error)
    }
}
