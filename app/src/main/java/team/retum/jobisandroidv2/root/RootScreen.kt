package team.retum.jobisandroidv2.root

import android.annotation.SuppressLint
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import team.retum.bookmark.navigation.NAVIGATION_BOOKMARK
import team.retum.bookmark.navigation.bookmarks
import team.retum.common.model.ApplicationData
import team.retum.common.utils.ResourceKeys
import team.retum.company.navigation.NAVIGATION_COMPANIES
import team.retum.company.navigation.companies
import team.retum.home.R
import team.retum.home.navigation.NAVIGATION_HOME
import team.retum.home.navigation.home
import team.retum.jobis.navigation.NAVIGATION_MY_PAGE
import team.retum.jobis.navigation.myPage
import team.retum.jobis.recruitment.navigation.NAVIGATION_RECRUITMENTS
import team.retum.jobis.recruitment.navigation.recruitments
import team.retum.jobisandroidv2.ui.BottomNavigationBar
import team.retum.jobisdesignsystemv2.button.ButtonColor
import team.retum.jobisdesignsystemv2.button.JobisButton
import team.retum.jobisdesignsystemv2.foundation.JobisTheme
import team.retum.jobisdesignsystemv2.foundation.JobisTypography
import team.retum.jobisdesignsystemv2.text.JobisText
import team.retum.review.navigation.NAVIGATION_REVIEW
import team.retum.review.navigation.review

@Composable
internal fun Root(
    initialTab: String?,
    applicationId: Long?,
    onAlarmClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onEmploymentClick: () -> Unit,
    onWinterInternClick: (Boolean) -> Unit,
    onRecruitmentDetailsClick: (Long) -> Unit,
    onCompaniesClick: () -> Unit,
    onCompanyItemClick: (Long) -> Unit,
    onRecruitmentFilterClick: () -> Unit,
    onSearchRecruitmentClick: (Boolean) -> Unit,
    onNotificationSettingClick: () -> Unit,
    onNoticeClick: () -> Unit,
    onSelectInterestClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onReportBugClick: () -> Unit,
    onPostReviewClick: (String, Long) -> Unit,
    onSearchCompaniesClick: () -> Unit,
    onReviewFilterClick: () -> Unit,
    onCompanyContentClick: (Long) -> Unit,
    onSearchReviewClick: () -> Unit,
    onReviewDetailClick: (Long) -> Unit,
    navigateToLanding: () -> Unit,
    navigateToApplication: (ApplicationData) -> Unit,
    navigateToRecruitmentDetails: (Long) -> Unit,
    navigatedFromNotifications: Boolean,
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true,
    )
    var applicationData by remember { mutableStateOf(ApplicationData.getDefaultApplicationData()) }

    RootScreen(
        sheetState = sheetState,
        initialTab = initialTab,
        applicationId = applicationId,
        onAlarmClick = onAlarmClick,
        onCalendarClick = onCalendarClick,
        showRejectionModal = {
            applicationData = it
            coroutineScope.launch {
                sheetState.show()
            }
        },
        onEmploymentClick = onEmploymentClick,
        onWinterInternClick = onWinterInternClick,
        onRecruitmentDetailsClick = onRecruitmentDetailsClick,
        onCompaniesClick = onCompaniesClick,
        onCompanyItemClick = onCompanyItemClick,
        onRecruitmentFilterClick = onRecruitmentFilterClick,
        onSearchRecruitmentClick = onSearchRecruitmentClick,
        onNotificationSettingClick = onNotificationSettingClick,
        onNoticeClick = onNoticeClick,
        onSelectInterestClick = onSelectInterestClick,
        onChangePasswordClick = onChangePasswordClick,
        onReportBugClick = onReportBugClick,
        rejectionReason = applicationData.rejectionReason,
        rejectionApplicationId = applicationData.applicationId,
        rejectionAttachmentUrls = applicationData.attachmentUrls,
        navigateToLanding = navigateToLanding,
        onPostReviewClick = onPostReviewClick,
        onReviewFilterClick = onReviewFilterClick,
        onCompanyContentClick = onCompanyContentClick,
        onSearchCompaniesClick = onSearchCompaniesClick,
        onSearchReviewClick = onSearchReviewClick,
        onReviewDetailClick = onReviewDetailClick,
        navigateToApplicationByRejectionBottomSheet = {
            coroutineScope.launch {
                sheetState.hide()
            }
            navigateToApplication(applicationData)
        },
        navigateToRecruitmentDetails = navigateToRecruitmentDetails,
        navigatedFromNotifications = navigatedFromNotifications,
        navigateToApplication = { navigateToApplication(it) },
    )
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun RootScreen(
    navController: NavHostController = rememberNavController(),
    sheetState: ModalBottomSheetState,
    initialTab: String?,
    applicationId: Long?,
    onAlarmClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onEmploymentClick: () -> Unit,
    onWinterInternClick: (Boolean) -> Unit,
    onRecruitmentDetailsClick: (Long) -> Unit,
    onRecruitmentFilterClick: () -> Unit,
    onSearchRecruitmentClick: (Boolean) -> Unit,
    showRejectionModal: (ApplicationData) -> Unit,
    onCompaniesClick: () -> Unit,
    onCompanyItemClick: (Long) -> Unit,
    onNotificationSettingClick: () -> Unit,
    onNoticeClick: () -> Unit,
    onSelectInterestClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onReportBugClick: () -> Unit,
    rejectionReason: String,
    rejectionApplicationId: Long,
    rejectionAttachmentUrls: List<String>,
    navigateToLanding: () -> Unit,
    onPostReviewClick: (String, Long) -> Unit,
    onCompanyContentClick: (Long) -> Unit,
    onSearchCompaniesClick: () -> Unit,
    onReviewFilterClick: () -> Unit,
    onSearchReviewClick: () -> Unit,
    onReviewDetailClick: (Long) -> Unit,
    navigateToApplicationByRejectionBottomSheet: () -> Unit,
    navigateToApplication: (ApplicationData) -> Unit,
    navigateToRecruitmentDetails: (Long) -> Unit,
    navigatedFromNotifications: Boolean,
) {
    val selectedRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(NAVIGATION_HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToCompaniesTab = { navigateToTab(NAVIGATION_COMPANIES) }

    LaunchedEffect(initialTab) {
        if (initialTab != null) {
            navigateToTab(initialTab)
        }
    }

    ModalBottomSheetLayout(
        modifier = Modifier.clipToBounds(),
        sheetState = sheetState,
        sheetContent = {
            RejectionBottomSheet(
                reason = rejectionReason,
                applicationId = rejectionApplicationId,
                attachmentUrls = rejectionAttachmentUrls,
                onReApplyClick = navigateToApplicationByRejectionBottomSheet,
            )
        },
        sheetShape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp,
        ),
    ) {
        Scaffold(
            bottomBar = {
                BottomNavigationBar(
                    selectedRoute = selectedRoute,
                    onHomeClick = { navigateToTab(NAVIGATION_HOME) },
                    onRecruitmentsClick = { navigateToTab(NAVIGATION_RECRUITMENTS) },
                    onCompaniesClick = navigateToCompaniesTab,
                    onReviewClick = { navigateToTab(NAVIGATION_REVIEW) },
                    onMyPageClick = { navigateToTab(NAVIGATION_MY_PAGE) },
                )
            },
        ) {
            NavHost(
                navController = navController,
                startDestination = NAVIGATION_HOME,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                modifier = Modifier
                    .background(JobisTheme.colors.background)
                    .padding(bottom = it.calculateBottomPadding()),
            ) {
                home(
                    applicationId = applicationId,
                    onAlarmClick = onAlarmClick,
                    onCalendarClick = onCalendarClick,
                    showRejectionModal = showRejectionModal,
                    onCompaniesClick = onCompaniesClick,
                    onEmploymentClick = onEmploymentClick,
                    onWinterInternClick = onWinterInternClick,
                    navigateToRecruitmentDetails = navigateToRecruitmentDetails,
                    onCompanyItemClick = onCompanyItemClick,
                    navigatedFromNotifications = navigatedFromNotifications,
                    navigateToApplication = navigateToApplication,
                )
                recruitments(
                    onRecruitmentDetailsClick = onRecruitmentDetailsClick,
                    onRecruitmentFilterClick = onRecruitmentFilterClick,
                    onSearchRecruitmentClick = onSearchRecruitmentClick,
                )
                companies(
                    onBackPressed = {},
                    onSearchClick = onSearchCompaniesClick,
                    onCompanyContentClick = onCompanyContentClick,
                )
                bookmarks(
                    onRecruitmentsClick = {
                        navController.navigate(NAVIGATION_RECRUITMENTS) {
                            popUpTo(NAVIGATION_HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onRecruitmentDetailClick = onRecruitmentDetailsClick,
                    onBackPressed = {
                        navController.popBackStack()
                    },
                )
                review(
                    onReviewFilterClick = onReviewFilterClick,
                    onSearchReviewClick = onSearchReviewClick,
                    onReviewDetailClick = onReviewDetailClick,
                )
                myPage(
                    onSelectInterestClick = onSelectInterestClick,
                    onChangePasswordClick = onChangePasswordClick,
                    onReportBugClick = onReportBugClick,
                    onNoticeClick = onNoticeClick,
                    onBookmarkClick = {
                        navController.navigate(NAVIGATION_BOOKMARK) {
                            launchSingleTop = true
                        }
                    },
                    onPostReviewClick = onPostReviewClick,
                    navigateToLanding = navigateToLanding,
                    onNotificationSettingClick = onNotificationSettingClick,
                )
            }
        }
    }
}

@Composable
private fun RejectionBottomSheet(
    reason: String,
    applicationId: Long,
    attachmentUrls: List<String>,
    onReApplyClick: () -> Unit,
) {
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.8f
    val scrollState = key(applicationId) { rememberScrollState() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxSheetHeight)
            .background(JobisTheme.colors.inverseSurface),
    ) {
        Column(
            modifier = Modifier
                .weight(weight = 1f, fill = false)
                .verticalScroll(scrollState)
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 24.dp,
                    bottom = 16.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            JobisText(
                text = stringResource(id = R.string.reason_rejection),
                style = JobisTypography.SubBody,
                color = JobisTheme.colors.onSurfaceVariant,
            )
            JobisText(
                text = reason.ifBlank { stringResource(id = R.string.empty_rejection_reason) },
                style = JobisTypography.Body,
            )
            if (attachmentUrls.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    JobisText(
                        text = stringResource(id = R.string.rejection_attachments),
                        style = JobisTypography.SubBody,
                        color = JobisTheme.colors.onSurfaceVariant,
                    )
                    attachmentUrls.forEach { attachmentUrl ->
                        RejectionAttachment(attachmentUrl = attachmentUrl)
                    }
                }
            }
        }
        JobisButton(
            text = stringResource(id = R.string.re_apply),
            onClick = onReApplyClick,
            color = ButtonColor.Primary,
        )
    }
}

@Composable
private fun RejectionAttachment(attachmentUrl: String) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val openFailureMessage = stringResource(id = R.string.toast_attachment_open_failure)
    val attachmentUri = if (attachmentUrl.startsWith("http")) {
        attachmentUrl
    } else {
        ResourceKeys.IMAGE_URL + attachmentUrl
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = JobisTheme.colors.background,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable {
                runCatching { uriHandler.openUri(attachmentUri) }
                    .onFailure {
                        Toast.makeText(context, openFailureMessage, Toast.LENGTH_SHORT).show()
                    }
            }
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(id = R.drawable.ic_attachment),
            contentDescription = null,
            tint = JobisTheme.colors.onSurfaceVariant,
        )
        JobisText(
            modifier = Modifier.weight(1f),
            text = Uri.parse(attachmentUrl).lastPathSegment.orEmpty().ifBlank { attachmentUrl },
            style = JobisTypography.Body,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
