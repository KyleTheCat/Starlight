/**
 * Starlight Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package dev.kylethecat.starlight.ui.utils

import java.text.DecimalFormat

fun numberFormatter(n: Int) =
    DecimalFormat("#,###")
        .format(n)
        .replace(",", ".")
