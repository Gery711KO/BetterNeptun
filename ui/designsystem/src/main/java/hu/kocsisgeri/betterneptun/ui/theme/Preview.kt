package hu.kocsisgeri.betterneptun.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.PreviewWrapperProvider
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.gery711k.destinator.LocalSharedTransitionScope

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
@PreviewWrapper(PreviewThemeProvider::class)
@PreviewLightDark
@Preview(
    name = "Phone - Landscape",
    device = "spec:width=411dp,height=891dp,orientation=landscape,dpi=420",
)
@Preview(
    name = "Tablet",
    device = "spec:width=1280dp,height=800dp,dpi=240",
)
@Preview(
    name = "Hungarian",
    locale = "hu"
)
annotation class BetterNeptunPreview

internal class PreviewThemeProvider : PreviewWrapperProvider {

    @Composable
    override fun Wrap(content: @Composable (() -> Unit)) {
        AnimatedContent(true) { visible ->
            if (visible) BetterNeptunTheme(
                darkTheme = isSystemInDarkTheme(),
                content = {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = BetterNeptunTheme.colorScheme.background,
                        content = {
                            SharedTransitionLayout {
                                CompositionLocalProvider(
                                    LocalNavAnimatedContentScope provides this@AnimatedContent,
                                    LocalSharedTransitionScope provides this@SharedTransitionLayout
                                ) {
                                    content()
                                }
                            }
                        }
                    )
                }
            )
        }
    }
}
