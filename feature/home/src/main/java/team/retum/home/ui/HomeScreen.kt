package team.retum.home.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import team.retum.common.enums.AttachmentType
import team.retum.common.model.ApplicationData
import team.retum.home.R
import team.retum.home.model.CarouselItem
import team.retum.home.viewmodel.HomeSideEffect
import team.retum.home.viewmodel.HomeState
import team.retum.home.viewmodel.HomeViewModel
import team.retum.jobisdesignsystemv2.appbar.JobisSmallTopAppBar
import team.retum.jobisdesignsystemv2.button.ButtonColor
import team.retum.jobisdesignsystemv2.button.JobisIconButton
import team.retum.jobisdesignsystemv2.card.JobisCard
import team.retum.jobisdesignsystemv2.dialog.JobisDialog
import team.retum.jobisdesignsystemv2.foundation.JobisIcon
import team.retum.jobisdesignsystemv2.foundation.JobisTheme
import team.retum.jobisdesignsystemv2.foundation.JobisTypography
import team.retum.jobisdesignsystemv2.text.JobisText
import team.retum.jobisdesignsystemv2.toast.JobisToast
import team.retum.usecase.entity.application.AppliedCompaniesEntity
import team.retum.usecase.entity.banner.BannersEntity
import team.retum.usecase.entity.student.StudentInformationEntity
import java.net.URLEncoder

private const val PAGER_AUTO_SCROLL_TIME = 3000L

@Composable
internal fun Home(
    applicationId: Long?,
    onAlarmClick: () -> Unit,
    onCalendarClick: () -> Unit,
    showRejectionModal: (ApplicationData) -> Unit,
    onCompaniesClick: () -> Unit,
    onEmploymentClick: () -> Unit,
    onWinterInternClick: (Boolean) -> Unit,
    navigateToRecruitmentDetails: (Long) -> Unit,
    onCompanyItemClick: (Long) -> Unit,
    navigatedFromNotifications: Boolean,
    navigateToApplication: (ApplicationData) -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by homeViewModel.state.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val lifecycleOwner = LocalLifecycleOwner.current

    if (state.cancelApplicationId != null) {
        JobisDialog(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = homeViewModel::dismissCancelApplication,
            title = stringResource(R.string.cancel_application_title),
            description = stringResource(R.string.cancel_application_description),
            subButtonText = stringResource(R.string.cancel),
            mainButtonText = stringResource(R.string.confirm),
            subButtonColor = ButtonColor.Default,
            showButtonArrow = false,
            onSubButtonClick = homeViewModel::dismissCancelApplication,
            onMainButtonClick = homeViewModel::cancelApplication,
        )
    }

    if (state.isCancelApplicationFailureDialogVisible) {
        JobisDialog(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = homeViewModel::dismissCancelApplicationFailureDialog,
            title = stringResource(R.string.cancel_application_failure_title),
            description = stringResource(R.string.cancel_application_failure_description),
            mainButtonText = stringResource(R.string.confirm),
            mainButtonColor = ButtonColor.Primary,
            showButtonArrow = false,
            onMainButtonClick = homeViewModel::dismissCancelApplicationFailureDialog,
        )
    }

    LaunchedEffect(Unit) {
        with(homeViewModel) {
            calculateTerm()
            fetchStudentInformation()
            fetchEmploymentCount(state.employmentYear)
            fetchBanners()
            fetchWinterIntern()
            fetchRecentCompanies()
        }

        homeViewModel.sideEffect.collect {
            when (it) {
                is HomeSideEffect.ShowRejectionModal -> {
                    showRejectionModal(it.applicationData)
                }

                is HomeSideEffect.NotFoundApplication -> {
                    JobisToast.create(
                        context = context,
                        message = context.getString(R.string.toast_not_found_application),
                        drawable = JobisIcon.Error,
                    ).show()
                }

                is HomeSideEffect.FetchRejectionReasonFailure -> {
                    JobisToast.create(
                        context = context,
                        message = context.getString(R.string.toast_fetch_rejection_reason_failure),
                        drawable = JobisIcon.Error,
                    ).show()
                }

                is HomeSideEffect.ScrollToApplication -> {
                    scrollState.animateScrollTo(it.sectionOneCoordinates)
                }
            }
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            homeViewModel.fetchAppliedCompanies()
        }
    }

    HomeScreen(
        scrollState = scrollState,
        onAlarmClick = onAlarmClick,
        onCalendarClick = onCalendarClick,
        onCompaniesClick = onCompaniesClick,
        onWinterInternClick = onWinterInternClick,
        onEmploymentClick = onEmploymentClick,
        onRejectionReasonClick = homeViewModel::onRejectionReasonClick,
        onCancelApplicationClick = homeViewModel::onCancelApplicationClick,
        state = state,
        banners = state.banners.toPersistentList(),
        studentInformation = state.studentInformation,
        appliedCompanies = state.appliedCompanies.toPersistentList(),
        recentCompanies = state.recentCompanies,
        applicationId = applicationId,
        setScroll = { position ->
            homeViewModel.fetchScroll(
                applicationId = applicationId,
                position = position,
                enabled = navigatedFromNotifications,
            )
        },
        navigateToRecruitmentDetails = navigateToRecruitmentDetails,
        onCompanyItemClick = onCompanyItemClick,
        navigateToApplication = navigateToApplication,
    )
}

@Composable
private fun HomeScreen(
    scrollState: ScrollState,
    onAlarmClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onCompaniesClick: () -> Unit,
    onEmploymentClick: () -> Unit,
    onWinterInternClick: (Boolean) -> Unit,
    onRejectionReasonClick: (ApplicationData) -> Unit,
    onCancelApplicationClick: (Long) -> Unit,
    state: HomeState,
    banners: ImmutableList<BannersEntity.BannerEntity>,
    studentInformation: StudentInformationEntity,
    appliedCompanies: ImmutableList<AppliedCompaniesEntity.ApplicationEntity>,
    recentCompanies: List<CarouselItem>,
    applicationId: Long?,
    setScroll: (Float) -> Unit,
    navigateToRecruitmentDetails: (Long) -> Unit,
    onCompanyItemClick: (Long) -> Unit,
    navigateToApplication: (ApplicationData) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JobisTheme.colors.background),
        verticalArrangement = Arrangement.Top,
    ) {
        JobisSmallTopAppBar(showLogo = true) {
            JobisIconButton(
                drawableResId = JobisIcon.Bell,
                contentDescription = "notification",
                onClick = onAlarmClick,
            )
        }
        Column(
            modifier = Modifier
                .verticalScroll(scrollState),
        ) {
            Banner(
                state = state,
                banners = banners,
                onEmploymentClick = onEmploymentClick,
            )
            WinterIntern(
                modifier = Modifier.padding(
                    vertical = 12.dp,
                    horizontal = 24.dp,
                ),
                isWinterInternAvailable = state.isWinterIntern,
                onWinterInternClick = onWinterInternClick,
            )
            RecentlyViewedCompanies(
                modifier = Modifier.padding(
                    vertical = 12.dp,
                    horizontal = 24.dp,
                ),
                companies = recentCompanies,
                onCompanyItemClick = onCompanyItemClick,
            )
            // TODO :: 지원 했을 때 홈 진입 시 ui에 바로 반영
            ApplyStatus(
                modifier = Modifier.padding(
                    vertical = 12.dp,
                    horizontal = 24.dp,
                ),
                applicationId = applicationId,
                appliedCompanies = appliedCompanies,
                onShowRejectionReasonClick = onRejectionReasonClick,
                onCancelApplicationClick = onCancelApplicationClick,
                setScroll = setScroll,
                navigateToRecruitmentDetails = navigateToRecruitmentDetails,
                navigateToApplication = navigateToApplication,
            )
        }
    }
}

@Composable
private fun Banner(
    state: HomeState,
    banners: ImmutableList<BannersEntity.BannerEntity>,
    onEmploymentClick: () -> Unit,
) {
    val pagerState = rememberPagerState { banners.size + 1 }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.settledPage) {
        launch {
            delay(PAGER_AUTO_SCROLL_TIME)
            with(pagerState) {
                val target = if (settledPage < pageCount - 1) settledPage + 1 else 0

                coroutineScope.launch {
                    animateScrollToPage(
                        page = target,
                        animationSpec = tween(
                            durationMillis = 500,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                }
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 18.dp),
        beyondViewportPageCount = pagerState.pageCount + 1,
    ) { page ->
        JobisCard(
            modifier = Modifier
                .padding(
                    top = 16.dp,
                    bottom = 10.dp,
                    start = 6.dp,
                    end = 6.dp,
                ),
            background = JobisTheme.colors.inverseSurface,
        ) {
            if (page == 0) {
                EmploymentRate(
                    term = state.term,
                    rate = state.rate,
                    onEmploymentClick = onEmploymentClick,
                )
            } else {
                val banner = banners.getOrNull(page - 1)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    JobisText(
                        text = banner?.title.orEmpty(),
                        style = JobisTypography.SubHeadLine,
                        color = JobisTheme.colors.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    JobisText(
                        text = banner?.content.orEmpty(),
                        style = JobisTypography.Description,
                        color = JobisTheme.colors.onSurface,
                    )
                }
            }
        }
    }
    if (pagerState.pageCount > 1) {
        Row(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(pagerState.pageCount) { page ->
                val (color, size) = when (pagerState.currentPage) {
                    page -> JobisTheme.colors.onPrimary to DpSize(12.dp, 6.dp)
                    else -> JobisTheme.colors.surfaceVariant to DpSize(6.dp, 6.dp)
                }
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(size),
                )
            }
        }
    }
}

@Composable
private fun WinterIntern(
    modifier: Modifier = Modifier,
    isWinterInternAvailable: Boolean,
    onWinterInternClick: (Boolean) -> Unit,
) {
    Column(modifier = modifier) {
        JobisText(
            modifier = Modifier.padding(vertical = 8.dp),
            text = stringResource(R.string.experiential_field_training),
            style = JobisTypography.Description,
            color = JobisTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        JobisCard(
            modifier = Modifier.border(
                width = 1.dp,
                color = JobisTheme.colors.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
            ),
            background = JobisTheme.colors.inverseSurface,
            onClick = { onWinterInternClick(isWinterInternAvailable) },
        ) {
            WinterInternBanner()
        }
    }
}

@Composable
private fun WinterInternBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(start = 24.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            JobisText(
                text = stringResource(R.string.winter_intern_banner_title),
                style = JobisTypography.SubHeadLine,
                color = JobisTheme.colors.onSurface,
            )
            JobisText(
                text = stringResource(R.string.winter_intern_banner_action),
                style = JobisTypography.Description,
                color = JobisTheme.colors.onSurfaceVariant,
            )
        }
        Image(
            modifier = Modifier.size(144.dp),
            painter = painterResource(id = JobisIcon.WinterIntern),
            contentDescription = "winter intern",
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun EmploymentRate(
    term: Int,
    rate: String,
    onEmploymentClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.padding(24.dp)) {
            JobisText(
                text = stringResource(id = R.string.employment_rate, term),
                style = JobisTypography.HeadLine,
            )
            JobisText(
                text = "$rate%",
                style = JobisTypography.PageTitle,
                color = JobisTheme.colors.onPrimary,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .background(
                        color = JobisTheme.colors.onPrimary,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .width(138.dp)
                    .height(40.dp)
                    .clickable(onClick = onEmploymentClick),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    JobisText(
                        modifier = Modifier
                            .background(JobisTheme.colors.onPrimary),
                        text = stringResource(R.string.check_employment),
                        style = JobisTypography.Body,
                        color = JobisTheme.colors.surface,
                    )
                }
            }
        }
        Image(
            painter = painterResource(id = JobisIcon.File),
            contentDescription = "file",
        )
    }
}

@Composable
private fun RecentlyViewedCompanies(
    modifier: Modifier = Modifier,
    companies: List<CarouselItem>,
    onCompanyItemClick: (Long) -> Unit,
) {
    if (companies.isNotEmpty()) {
        Column(modifier = modifier) {
            JobisText(
                modifier = Modifier.padding(vertical = 8.dp),
                text = stringResource(R.string.recent_viewed_companies),
                style = JobisTypography.Description,
                color = JobisTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CompanyCarousel(
                companies = companies,
                onCompanyItemClick = onCompanyItemClick,
            )
        }
    }
}

@Composable
private fun CompanyCarousel(
    companies: List<CarouselItem>,
    onCompanyItemClick: (Long) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        items(companies, key = { it.id }) { company ->
            CompanyItem(item = company, onCompanyItemClick = onCompanyItemClick)
        }
    }
}

@Composable
private fun CompanyItem(
    item: CarouselItem,
    onCompanyItemClick: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(200.dp)
            .clickable { onCompanyItemClick(item.id) }
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(12.dp),
                clip = false,
            )
            .clip(RoundedCornerShape(12.dp))
            .background(JobisTheme.colors.background),
    ) {
        AsyncImage(
            model = item.logoUrl,
            contentDescription = item.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            contentScale = ContentScale.Crop,
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = JobisTheme.colors.surfaceVariant.copy(alpha = 0.5f),
        )

        Column(
            modifier = Modifier.padding(
                start = 10.dp,
                end = 14.dp,
                top = 10.dp,
                bottom = 10.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val badgeColor = if (item.isRecruiting) {
                JobisTheme.colors.onPrimary
            } else {
                JobisTheme.colors.onSurfaceVariant
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Start)
                    .border(
                        width = 1.dp,
                        color = badgeColor,
                        shape = RoundedCornerShape(999.dp),
                    )
                    .padding(
                        horizontal = 8.dp,
                        vertical = 3.dp,
                    ),
            ) {
                JobisText(
                    text = stringResource(
                        if (item.isRecruiting) {
                            R.string.company_recruiting_open
                        } else {
                            R.string.company_recruiting_closed
                        },
                    ),
                    style = JobisTypography.Caption,
                    color = badgeColor,
                )
            }
            JobisText(
                text = item.name,
                style = JobisTypography.Body,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ApplyStatus(
    modifier: Modifier = Modifier,
    applicationId: Long?,
    appliedCompanies: ImmutableList<AppliedCompaniesEntity.ApplicationEntity>,
    onShowRejectionReasonClick: (ApplicationData) -> Unit,
    onCancelApplicationClick: (Long) -> Unit,
    setScroll: (position: Float) -> Unit,
    navigateToRecruitmentDetails: (Long) -> Unit,
    navigateToApplication: (ApplicationData) -> Unit,
) {
    Column(
        modifier = modifier
            .onGloballyPositioned { layoutCoordinates ->
                setScroll(layoutCoordinates.positionInRoot().y)
            },
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Start)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JobisText(
                text = stringResource(id = R.string.apply_status),
                style = JobisTypography.Description,
                color = JobisTheme.colors.onSurfaceVariant,
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = JobisTheme.colors.surfaceTint,
            )
            JobisText(
                text = stringResource(id = R.string.description_apply_status),
                style = JobisTypography.Description,
                color = JobisTheme.colors.onSurfaceVariant,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (appliedCompanies.isNotEmpty()) {
                appliedCompanies.forEach {
                    key(it.applicationId, it.applicationStatus) {
                        val applicationData = ApplicationData(
                            applicationId = it.applicationId,
                            recruitmentId = it.recruitmentId,
                            rejectionReason = "",
                            attachmentUrls = it.attachments
                                .filter { attachment -> attachment.type == AttachmentType.FILE }
                                .map { attachment -> attachment.url },
                            companyLogoUrl = URLEncoder.encode(it.companyLogoUrl, "UTF8"),
                            companyName = it.company,
                            isReApply = true,
                        )
                        ApplyCompanyItem(
                            onShowRejectionReasonClick = { onShowRejectionReasonClick(applicationData) },
                            onCancelApplicationClick = { onCancelApplicationClick(it.applicationId) },
                            appliedCompany = it,
                            isFocus = applicationId == it.applicationId,
                            navigateToRecruitmentDetails = navigateToRecruitmentDetails,
                            navigateToApplication = { navigateToApplication(applicationData) },
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.dp,
                            color = JobisTheme.colors.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    JobisText(
                        modifier = Modifier.padding(vertical = 22.dp),
                        text = stringResource(id = R.string.empty_apply_companies),
                        style = JobisTypography.Body,
                        color = JobisTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
