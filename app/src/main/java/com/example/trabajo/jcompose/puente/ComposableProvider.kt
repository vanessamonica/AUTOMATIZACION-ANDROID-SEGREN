package com.example.trabajo.jcompose.puente

import androidx.compose.runtime.Composable


fun interface ComposableProvider {
    @Composable
    fun ProvideComposableContentParam(
        codigo: String
    )
}