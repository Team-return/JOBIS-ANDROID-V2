package team.retum.signup.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import team.retum.jobisdesignsystemv2.appbar.JobisLargeTopAppBar
import team.retum.jobisdesignsystemv2.button.ButtonColor
import team.retum.jobisdesignsystemv2.button.JobisButton
import team.retum.jobisdesignsystemv2.foundation.JobisIcon
import team.retum.jobisdesignsystemv2.foundation.JobisTheme
import team.retum.jobisdesignsystemv2.toast.JobisToast
import team.retum.signup.BuildConfig
import team.retum.signup.R
import team.retum.signup.model.SignUpData
import team.retum.signup.viewmodel.TermsSideEffect
import team.retum.signup.viewmodel.TermsState
import team.retum.signup.viewmodel.TermsViewModel

private const val WEB_VIEW_SCROLL_BOTTOM = 1

@Composable
internal fun Terms(
    onBackPressed: () -> Unit,
    navigateToRoot: () -> Unit,
    signUpData: SignUpData,
    termsViewModel: TermsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by termsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        termsViewModel.sideEffect.collect {
            when (it) {
                is TermsSideEffect.Success -> {
                    navigateToRoot()
                }

                is TermsSideEffect.CheckInternetConnection -> {
                    JobisToast.create(
                        context = context,
                        message = context.getString(R.string.toast_check_internet_connection),
                        drawable = JobisIcon.Error,
                    ).show()
                }

                is TermsSideEffect.UnknownException -> {
                    JobisToast.create(
                        context = context,
                        message = context.getString(R.string.toast_unknown_exception),
                        drawable = JobisIcon.Error,
                    ).show()
                }

                is TermsSideEffect.ServerTimeOut -> {
                    JobisToast.create(
                        context = context,
                        message = context.getString(R.string.toast_connection_time_out),
                        drawable = JobisIcon.Error,
                    ).show()
                }
            }
        }
    }

    TermsScreen(
        onBackPressed = onBackPressed,
        onCompleteClick = { termsViewModel.onCompleteClick(signUpData = signUpData) },
        state = state,
        onReachTheEnded = termsViewModel::onReachTheEnded,
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TermsScreen(
    onBackPressed: () -> Unit,
    onCompleteClick: () -> Unit,
    state: TermsState,
    onReachTheEnded: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JobisTheme.colors.background),
    ) {
        JobisLargeTopAppBar(
            title = stringResource(id = R.string.terms),
            onBackPressed = onBackPressed,
        )
        AndroidView(
            modifier = Modifier.weight(1f),
            factory = {
                WebView(it).apply {
                    var hasPageLoadError = false
                    var isPageLoaded = false
                    var pageLoadGeneration = 0L

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            pageLoadGeneration += 1
                            hasPageLoadError = false
                            isPageLoaded = false
                            onReachTheEnded(false)
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            if (!hasPageLoadError) {
                                view.postVisualStateCallback(
                                    pageLoadGeneration,
                                    object : WebView.VisualStateCallback() {
                                        override fun onComplete(requestId: Long) {
                                            if (requestId == pageLoadGeneration && !hasPageLoadError) {
                                                isPageLoaded = true
                                                onReachTheEnded(
                                                    !view.canScrollVertically(WEB_VIEW_SCROLL_BOTTOM),
                                                )
                                            }
                                        }
                                    },
                                )
                            }
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: WebResourceError,
                        ) {
                            if (request.isForMainFrame) {
                                hasPageLoadError = true
                                isPageLoaded = false
                                onReachTheEnded(false)
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView,
                            request: WebResourceRequest,
                            errorResponse: WebResourceResponse,
                        ) {
                            if (request.isForMainFrame) {
                                hasPageLoadError = true
                                isPageLoaded = false
                                onReachTheEnded(false)
                            }
                        }
                    }
                    settings.javaScriptEnabled = true
                    setOnScrollChangeListener { _, _, _, _, _ ->
                        if (isPageLoaded && !hasPageLoadError) {
                            onReachTheEnded(!canScrollVertically(WEB_VIEW_SCROLL_BOTTOM))
                        }
                    }
                    BuildConfig.TERMS_URL
                        .takeIf { url -> url.isNotBlank() }
                        ?.let(::loadUrl)
                }
            },
        )
        JobisButton(
            text = stringResource(id = R.string.agree),
            onClick = onCompleteClick,
            color = ButtonColor.Primary,
            enabled = state.buttonEnabled,
        )
    }
}
