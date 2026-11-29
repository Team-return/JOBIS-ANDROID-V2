package team.retum.review.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import team.retum.common.base.BaseViewModel
import team.retum.common.enums.InterviewLocation
import team.retum.common.enums.InterviewType
import team.retum.usecase.entity.FetchReviewsEntity
import team.retum.usecase.usecase.review.FetchReviewsCountUseCase
import team.retum.usecase.usecase.review.FetchReviewsUseCase
import javax.inject.Inject

private const val NUMBER_OF_ITEM_ON_PAGE = 12

/**
 * 면접 후기 목록 조회 비즈니스 로직을 담당하는 뷰모델
 *
 * @property fetchReviewsUseCase 면접 후기 조회를 담당하는 유즈케이스
 * @property fetchReviewsCountUseCase 면접 후기 전체 페이지 갯수 조회를 담당하는 유즈케이스
 */
@HiltViewModel
internal class ReviewViewModel @Inject constructor(
    private val fetchReviewsUseCase: FetchReviewsUseCase,
    private val fetchReviewsCountUseCase: FetchReviewsCountUseCase,
) : BaseViewModel<ReviewState, ReviewSideEffect>(ReviewState.getInitialState()) {

    private val _reviews: SnapshotStateList<FetchReviewsEntity.Review> = mutableStateListOf()
    val reviews: List<FetchReviewsEntity.Review> = _reviews
    private var requestGeneration = 0L
    private var fetchReviewsJob: Job? = null
    private var fetchReviewsCountJob: Job? = null

    init {
        clear()
    }

    private fun clear() {
        _reviews.clear()
        setState {
            state.value.copy(
                page = 0L,
            )
        }
    }

    internal fun setCode(code: Long?) = setState {
        state.value.copy(code = code)
    }

    internal fun setYear(year: ImmutableList<Int>) = setState {
        state.value.copy(year = year)
    }

    internal fun setInterviewType(interviewType: InterviewType?) = setState {
        state.value.copy(interviewType = interviewType)
    }

    internal fun setLocation(location: InterviewLocation?) = setState {
        state.value.copy(location = location)
    }

    internal fun clearReviews() {
        invalidateReviewQueries()
        _reviews.clear()
        setState {
            state.value.copy(
                page = 0L,
                totalPage = 1L,
                showReviewEmptyContent = false,
            )
        }
    }

    internal fun fetchReviews() {
        if (fetchReviewsJob?.isActive == true) return

        val generation = requestGeneration
        val requestState = state.value
        val nextPage = requestState.page + 1
        if (nextPage > requestState.totalPage) return

        addReviewEntities()
        fetchReviewsJob = viewModelScope.launch {
            fetchReviewsUseCase(
                page = nextPage.toInt(),
                location = requestState.location,
                interviewType = requestState.interviewType,
                companyId = null,
                keyword = null,
                year = requestState.year,
                code = requestState.code,
            ).onSuccess { result ->
                if (generation != requestGeneration) return@onSuccess

                removeLoadingReviews()
                _reviews.addAll(result.reviews)
                setState {
                    state.value.copy(
                        page = nextPage,
                        showReviewEmptyContent = nextPage == 1L && result.reviews.isEmpty(),
                    )
                }
            }.onFailure { exception ->
                if (generation != requestGeneration || exception is CancellationException) return@onFailure

                removeLoadingReviews()
                postSideEffect(ReviewSideEffect.FetchErrorReview)
            }
        }
    }

    private fun addReviewEntities() {
        repeat(NUMBER_OF_ITEM_ON_PAGE) {
            _reviews.add(FetchReviewsEntity.Review.getDefaultEntity())
        }
    }

    private fun removeLoadingReviews() {
        _reviews.removeAll { it.reviewId == 0L }
    }

    internal fun fetchTotalReviewCount() {
        val generation = requestGeneration
        val requestState = state.value
        fetchReviewsCountJob?.cancel()
        fetchReviewsCountJob = viewModelScope.launch {
            fetchReviewsCountUseCase.invoke(
                location = requestState.location,
                interviewType = requestState.interviewType,
                keyword = null,
                year = requestState.year,
                code = requestState.code,
            ).onSuccess { result ->
                if (generation != requestGeneration) return@onSuccess

                setState {
                    state.value.copy(
                        totalPage = result.totalPageCount,
                        showReviewEmptyContent = result.totalPageCount == 0L,
                    )
                }
                if (result.totalPageCount > 0L) {
                    fetchReviews()
                }
            }.onFailure { exception ->
                if (generation != requestGeneration || exception is CancellationException) return@onFailure

                postSideEffect(ReviewSideEffect.FetchErrorCount)
            }
        }
    }

    private fun invalidateReviewQueries() {
        requestGeneration += 1
        fetchReviewsJob?.cancel()
        fetchReviewsCountJob?.cancel()
    }

    internal fun whetherFetchNextPage(lastVisibleItemIndex: Int): Boolean = with(state.value) {
        return fetchReviewsJob?.isActive != true &&
            lastVisibleItemIndex == _reviews.lastIndex &&
            page < totalPage
    }
}

internal data class ReviewState(
    val totalPage: Long,
    val page: Long,
    val companyId: Long,
    val code: Long?,
    val year: ImmutableList<Int>,
    val interviewType: InterviewType?,
    val location: InterviewLocation?,
    val showReviewEmptyContent: Boolean,
) {
    companion object {
        fun getInitialState() = ReviewState(
            totalPage = 1,
            page = 0L,
            companyId = 0,
            code = null,
            year = persistentListOf(),
            interviewType = null,
            location = null,
            showReviewEmptyContent = false,
        )
    }
}

internal sealed class ReviewSideEffect {
    data object FetchErrorCount : ReviewSideEffect()
    data object FetchErrorReview : ReviewSideEffect()
    data object SetReplaceReviewError : ReviewSideEffect()
}
