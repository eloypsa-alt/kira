package app.kira.android.di

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider

/**
 * The container reaches the UI through a CompositionLocal provided once by MainActivity.
 * UI tests provide a test container the same way; no screen ever builds a dependency.
 */
val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided. Wrap the UI in CompositionLocalProvider(LocalAppContainer provides …).")
}

/**
 * Builds a ViewModel factory from the container. [create] receives the container and the
 * SavedStateHandle (navigation arguments), and passes the use cases to the constructor.
 */
inline fun <reified VM : ViewModel> containerViewModelFactory(
    container: AppContainer,
    crossinline create: (container: AppContainer, handle: SavedStateHandle) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer { create(container, createSavedStateHandle()) }
}

