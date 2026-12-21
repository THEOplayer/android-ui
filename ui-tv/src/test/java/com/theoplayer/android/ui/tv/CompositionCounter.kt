package com.theoplayer.android.ui.tv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ExperimentalComposeRuntimeApi
import androidx.compose.runtime.InternalComposeApi
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.RecomposeScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.currentComposer
import androidx.compose.runtime.tooling.CompositionObserver
import androidx.compose.runtime.tooling.ObservableComposition
import androidx.compose.runtime.tooling.setObserver

internal class CompositionCounter {
    var count: Int = 0
        private set

    @Composable
    @NonRestartableComposable
    fun CountAppliedComposition() {
        SideEffect { count++ }
    }

    /** Counts composition passes, including passes that skip unchanged derived state readers. */
    @OptIn(ExperimentalComposeRuntimeApi::class, InternalComposeApi::class)
    @Composable
    fun Observe() {
        val composition = currentComposer.composition
        DisposableEffect(composition) {
            val observer =
                checkNotNull(
                    composition.setObserver(
                        object : CompositionObserver {
                            override fun onBeginComposition(composition: ObservableComposition) {
                                count++
                            }

                            override fun onEndComposition(composition: ObservableComposition) {}

                            override fun onScopeEnter(scope: RecomposeScope) {}

                            override fun onScopeExit(scope: RecomposeScope) {}

                            override fun onScopeDisposed(scope: RecomposeScope) {}

                            override fun onReadInScope(scope: RecomposeScope, value: Any) {}

                            override fun onScopeInvalidated(scope: RecomposeScope, value: Any?) {}
                        }
                    )
                )
            onDispose { observer.dispose() }
        }
    }
}
