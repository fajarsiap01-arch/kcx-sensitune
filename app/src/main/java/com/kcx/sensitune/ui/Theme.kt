package com.kcx.sensitune.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Orange = Color(0xFFFF7A00)
val OrangeDim = Color(0xFFCC5A00)
val Black = Color(0xFF0A0A0A)
val Panel = Color(0xFF1A1A1A)
val PanelHi = Color(0xFF2A2A2A)
val Txt = Color(0xFFFFFFFF)
val Muted = Color(0xFF8A8A8A)
val Green = Color(0xFF3AE374)
private val scheme = darkColorScheme(primary = Orange, onPrimary = Black, background = Black, onBackground = Txt, surface = Panel, onSurface = Txt, secondary = OrangeDim, error = Color(0xFFFF3B3B))
@Composable
fun SensiTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = scheme, content = content) }
