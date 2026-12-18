package hu.kocsisgeri.betterneptun.ui.navigation.providers

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import hu.kocsisgeri.betterneptun.common.utils.serialization.Serialization
import kotlinx.serialization.serializer
import timber.log.Timber

@Composable
internal inline fun <T : Any> SavedStateHandleArgsProvider(
    args: T,
    crossinline content: @Composable (T) -> Unit
) {
    val parentOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner provided via LocalViewModelStoreOwner"
    }

    val argsOwner = remember(parentOwner, args) {
        object : ViewModelStoreOwner by parentOwner, HasDefaultViewModelProviderFactory {

            override val defaultViewModelProviderFactory: ViewModelProvider.Factory
                get() = (parentOwner as? HasDefaultViewModelProviderFactory)
                    ?.defaultViewModelProviderFactory
                    ?: ViewModelProvider.NewInstanceFactory()

            override val defaultViewModelCreationExtras: CreationExtras
                get() {
                    val baseExtras = (parentOwner as? HasDefaultViewModelProviderFactory)
                        ?.defaultViewModelCreationExtras
                        ?: CreationExtras.Empty

                    return MutableCreationExtras(baseExtras).apply {
                        val bundleArgs = (get(DEFAULT_ARGS_KEY) ?: Bundle()).apply {
                            runCatching {
                                val serializer = serializer(args::class.java)
                                putString(
                                    "nav_key_json",
                                    Serialization.instance.encodeToString(serializer, args)
                                )
                            }.onFailure {
                                Timber.e(it)
                            }
                        }
                        set(DEFAULT_ARGS_KEY, bundleArgs)
                    }
                }
        }
    }

    CompositionLocalProvider(LocalViewModelStoreOwner provides argsOwner) {
        content(args)
    }
}