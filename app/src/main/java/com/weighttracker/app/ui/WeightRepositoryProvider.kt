package com.weighttracker.app.ui

import androidx.compose.runtime.compositionLocalOf
import com.weighttracker.app.data.WeightRepository

val LocalWeightRepository = compositionLocalOf<WeightRepository> {
    error("No WeightRepository provided")
}
