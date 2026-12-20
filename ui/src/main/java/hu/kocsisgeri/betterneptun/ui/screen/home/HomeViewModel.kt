package hu.kocsisgeri.betterneptun.ui.screen.home

import hu.kocsisgeri.betterneptun.common.utils.TickType
import hu.kocsisgeri.betterneptun.common.utils.clockTickFlow
import hu.kocsisgeri.betterneptun.common.utils.getTimeLeft
import hu.kocsisgeri.betterneptun.domain.error.ErrorBus
import hu.kocsisgeri.betterneptun.domain.error.model.ErrorContent
import hu.kocsisgeri.betterneptun.domain.model.UiResult
import hu.kocsisgeri.betterneptun.domain.localization.Localization
import hu.kocsisgeri.betterneptun.domain.usecase.home.FetchUnreadMessagesUseCase
import hu.kocsisgeri.betterneptun.domain.usecase.home.GetCurrentCoursesUseCase
import hu.kocsisgeri.betterneptun.domain.usecase.home.GetNextCourseUseCase
import hu.kocsisgeri.betterneptun.domain.usecase.home.GetStudentDataUseCase
import hu.kocsisgeri.betterneptun.ui.core.ErrorHandlingComposeViewModel
import hu.kocsisgeri.betterneptun.ui.core.permission.PermissionHandler
import hu.kocsisgeri.betterneptun.ui.screen.home.model.CurrentCourseDetail
import hu.kocsisgeri.betterneptun.ui.screen.home.model.NextCourseDetail
import hu.kocsisgeri.betterneptun.ui.screen.home.model.getTimeUntil
import hu.kocsisgeri.betterneptun.ui.screen.timetable.model.getPercent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    val permissionHandler: PermissionHandler,
    private val fetchUnreadMessagesUseCase: FetchUnreadMessagesUseCase,
    getCurrentCoursesUseCase: GetCurrentCoursesUseCase,
    getNextCourseUseCase: GetNextCourseUseCase,
    getStudentDataUseCase: GetStudentDataUseCase,
    errorBus: ErrorBus,
) : ErrorHandlingComposeViewModel(errorBus) {

    val refresher = MutableSharedFlow<Unit>(0, 10)
    val refreshProgress = MutableSharedFlow<UiResult<Unit>>(1, 50)

    val currentCourses = getCurrentCoursesUseCase { event ->
        CurrentCourseDetail(
            id = event.id,
            title = event.title,
            location = event.location,
            progress = event.getPercent(),
            remainingTimeMinutes = event.endTime.getTimeLeft(),
            color = event.color
        )
    }.repeatEveryMinute().stateWhileSubscribed(emptyList())

    val nextCourse = getNextCourseUseCase { event ->
        NextCourseDetail(
            id = event.id,
            title = event.title,
            location = event.location,
            startTime = event.startTime,
            endTime = event.endTime,
            color = event.color,
            timeUntilEvent = event.startTime.getTimeUntil()
        )
    }.repeatEveryMinute().stateWhileSubscribed(null)

    val studentData = getStudentDataUseCase().stateWhileSubscribed()

    val unreadMessages = refresher.flatMapLatest {
        fetchUnreadMessagesUseCase().registerApiResultToGeneralErrors {
            ErrorContent.Snackbar(Localization.fromString("Failed to fetch unread messages")) // TODO
        }.map { result ->
            (result as? UiResult.Success)?.data
        }
    }.stateWhileSubscribed(null)

    init {
        refreshData()
    }

    fun refreshData() {
        refresher.tryEmit(Unit)
    }

    private fun <T> Flow<T>.repeatEveryMinute(): Flow<T> =
        clockTickFlow(TickType.MINUTE).flatMapLatest { this }
}
