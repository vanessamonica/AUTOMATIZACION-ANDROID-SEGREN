package com.example.trabajo.jcompose.puente


import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object ComposeViewManager {

    fun setComposableContent(
        composeView: ComposeView,
        content: ComposableProvider,
        codigo:String
    ) {
        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    //content.ProvideComposableContent()
                    content.ProvideComposableContentParam(codigo)
                }
            }
        }
    }

}