package team.retum.company.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import team.retum.common.base.BaseViewModel
import team.retum.common.enums.CompanySortType
import team.retum.usecase.entity.CompaniesEntity
import team.retum.usecase.usecase.company.FetchCompaniesUseCase
import team.retum.usecase.usecase.company.FetchCompanyCountUseCase
import javax.inject.Inject

private const val SEARCH_DEBOUNCE_MILLIS = 1000L
private const val NUMBER_OF_ITEM_ON_PAGE = 12

@HiltViewModel
internal class CompaniesViewModel @Inject constructor(
    private val fetchCompaniesUseCase: FetchCompaniesUseCase,
    private val fetchCompanyCountUseCase: FetchCompanyCountUseCase,
) : BaseViewModel<CompaniesState, CompaniesSideEffect>(CompaniesState.getDefaultState()) {

    private val _companies: SnapshotStateList<CompaniesEntity.CompanyEntity> = mutableStateListOf()
    internal val companies: List<CompaniesEntity.CompanyEntity> = _companies

    @Volatile
    private var queryGeneration = 0L
    private var fetchCompaniesJob: Job? = null
    private var fetchCompanyCountJob: Job? = null

    init {
        debounceName()
    }

    @OptIn(FlowPreview::class)
    private fun debounceName() {
        viewModelScope.launch {
            state.map { it.name }.distinctUntilChanged().debounce(SEARCH_DEBOUNCE_MILLIS).collect {
                if (!it.isNullOrBlank()) {
                    fetchTotalCompanyPageCount()
                }
            }
        }
    }

    internal fun setName(name: String) {
        val initialState = CompaniesState.getDefaultState()
        invalidateCompanyQueries()
        _companies.clear()
        setState {
            state.value.copy(
                name = name,
                page = initialState.page,
                totalPage = initialState.totalPage,
                showCompaniesEmptyContent = initialState.showCompaniesEmptyContent,
            )
        }
    }

    internal fun setSortType(sortType: CompanySortType?) {
        invalidateCompanyQueries()
        _companies.clear()
        setState {
            state.value.copy(
                page = 0,
                totalPage = 1,
                sortType = sortType,
                showCompaniesEmptyContent = false,
            )
        }
        fetchTotalCompanyPageCount()
    }

    internal fun fetchCompanies() {
        if (fetchCompaniesJob?.isActive == true) return

        val requestGeneration = queryGeneration
        val nextPage = state.value.page + 1
        val name = state.value.name
        val sortType = state.value.sortType
        addCompanyEntities()
        fetchCompaniesJob = viewModelScope.launch {
            fetchCompaniesUseCase(
                page = nextPage,
                name = name,
                sortType = sortType,
            ).onSuccess { result ->
                if (requestGeneration != queryGeneration) return@onSuccess

                removeLoadingCompanies()
                _companies.addAll(result.companies)
                setState {
                    state.value.copy(
                        page = nextPage,
                        showCompaniesEmptyContent = nextPage == 1 && result.companies.isEmpty(),
                    )
                }
            }.onFailure { exception ->
                if (requestGeneration != queryGeneration || exception is CancellationException) return@onFailure

                removeLoadingCompanies()
                postSideEffect(CompaniesSideEffect.FetchCompaniesError)
            }
        }
    }

    private fun addCompanyEntities() {
        repeat(NUMBER_OF_ITEM_ON_PAGE) {
            _companies.add(CompaniesEntity.CompanyEntity.getDefaultEntity())
        }
    }

    private fun removeLoadingCompanies() {
        _companies.removeAll { it.id == 0L }
    }

    internal fun whetherFetchNextPage(lastVisibleItemIndex: Int): Boolean = with(state.value) {
        return lastVisibleItemIndex == companies.lastIndex && page < totalPage
    }

    internal fun fetchTotalCompanyPageCount() {
        val requestGeneration = queryGeneration
        val name = state.value.name
        fetchCompanyCountJob?.cancel()
        fetchCompanyCountJob = viewModelScope.launch {
            fetchCompanyCountUseCase(name = name).onSuccess { result ->
                if (requestGeneration != queryGeneration) return@onSuccess

                val totalPage = result.totalPageCount.toInt()
                setState {
                    state.value.copy(
                        totalPage = totalPage,
                        showCompaniesEmptyContent = totalPage == 0,
                    )
                }
                if (totalPage > 0) {
                    fetchCompanies()
                }
            }
        }
    }

    private fun invalidateCompanyQueries() {
        queryGeneration += 1
        fetchCompaniesJob?.cancel()
        fetchCompanyCountJob?.cancel()
    }
}

internal data class CompaniesState(
    val totalPage: Int,
    val page: Int,
    val name: String?,
    val showCompaniesEmptyContent: Boolean,
    val sortType: CompanySortType?,
) {
    companion object {
        fun getDefaultState() = CompaniesState(
            totalPage = 1,
            page = 0,
            name = null,
            showCompaniesEmptyContent = false,
            sortType = null,
        )
    }
}

internal sealed interface CompaniesSideEffect {
    data object FetchCompaniesError : CompaniesSideEffect
}
