package hu.kocsisgeri.betterneptun.ui.di

import com.gery711k.destinator.Destinator.Companion.navEntryInstaller
import com.gery711k.destinator.transition.Transition
import hu.kocsisgeri.betterneptun.ui.navigation.destination.GeneralErrorDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.HomeDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoadingDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.LoginDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.MessageDetailDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.MessagesDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.SemestersDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.SettingsDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.SubjectsDestination
import hu.kocsisgeri.betterneptun.ui.navigation.destination.TimetableDestination
import hu.kocsisgeri.betterneptun.ui.navigation.transition.SlideInOutTransition
import hu.kocsisgeri.betterneptun.ui.navigation.transition.SplashTransition
import hu.kocsisgeri.betterneptun.ui.screen.error.GeneralErrorScreen
import hu.kocsisgeri.betterneptun.ui.screen.home.HomeScreen
import hu.kocsisgeri.betterneptun.ui.screen.loading.LoadingScreen
import hu.kocsisgeri.betterneptun.ui.screen.login.LoginScreen
import hu.kocsisgeri.betterneptun.ui.screen.messages.MessagesScreen
import hu.kocsisgeri.betterneptun.ui.screen.messages.detail.MessageDetailScreen
import hu.kocsisgeri.betterneptun.ui.screen.semesters.SemestersScreen
import hu.kocsisgeri.betterneptun.ui.screen.settings.SettingsScreen
import hu.kocsisgeri.betterneptun.ui.screen.subjects.SubjectsScreen
import hu.kocsisgeri.betterneptun.ui.screen.timetable.TimetableScreen
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Qualifier
import org.koin.core.annotation.Single

/**
 * Dynamic destination provider approach.
 *
 * Creating a [navEntryInstaller] implementation will register the entry as a navigation destination.
 */
@Module
@Configuration
class FeatureModule {

    @Single
    @Qualifier(HomeDestination::class)
    fun home() = navEntryInstaller<HomeDestination>(
        metadata = { Transition.transition(SplashTransition) }
    ) {
        HomeScreen(
            onNavigate = { screen -> navigator.push(screen) },
        )
    }

    @Single
    @Qualifier(LoadingDestination::class)
    fun loading() = navEntryInstaller<LoadingDestination>(
        metadata = { Transition.transition(SplashTransition) }
    ) {
        LoadingScreen(
            onSetStartDestination = { destination ->
                navigator.resetTo(destination)
            },
        )
    }

    @Single
    @Qualifier(LoginDestination::class)
    fun login() = navEntryInstaller<LoginDestination>(
        metadata = { Transition.transition(SplashTransition) }
    ) {
        LoginScreen(
            onSetStartToHome = { navigator.resetTo(HomeDestination) },
        )
    }

    @Single
    @Qualifier(MessagesDestination::class)
    fun messages() = navEntryInstaller<MessagesDestination> {
        MessagesScreen(
            onBack = { navigator.pop() },
            onMessageClick = { message ->
                navigator.push(MessageDetailDestination(message.id))
            },
        )
    }

    @Single
    @Qualifier(MessageDetailDestination::class)
    fun messageDetail() = navEntryInstaller<MessageDetailDestination>(
        metadata = {
            Transition.transition(SlideInOutTransition)
        }
    ) {
        MessageDetailScreen(
            onBack = { navigator.pop() },
        )
    }

    @Single
    @Qualifier(SemestersDestination::class)
    fun semesters() = navEntryInstaller<SemestersDestination> {
        SemestersScreen(
            onBack = { navigator.pop() },
        )
    }

    @Single
    @Qualifier(SettingsDestination::class)
    fun settings() = navEntryInstaller<SettingsDestination> {
        SettingsScreen(
            onBack = { navigator.pop() },
        )
    }

    @Single
    @Qualifier(SubjectsDestination::class)
    fun subjects() = navEntryInstaller<SubjectsDestination> {
        SubjectsScreen(
            onBack = { navigator.pop() },
        )
    }

    @Single
    @Qualifier(TimetableDestination::class)
    fun timetable() = navEntryInstaller<TimetableDestination> {
        TimetableScreen(
            initialId = it.selected,
            onBack = { navigator.pop() },
        )
    }

    @Single
    @Qualifier(GeneralErrorDestination::class)
    fun generalError() = navEntryInstaller<GeneralErrorDestination> {
        GeneralErrorScreen(
            onBack = { navigator.pop() },
            onRetryAppStart = { navigator.resetTo(LoadingDestination) },
            onSetStartDestinationToHome = { navigator.resetTo(HomeDestination) }
        )
    }
}
