package com.atom.cuidat.onBoardViews

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atom.cuidat.R
import com.atom.cuidat.data.PageData
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.viewModel.OnboardingViewModel

private val onboardingPages = listOf(
    PageData(
        image = R.raw.medicalcare,
        title = "Bienvenido a cuida+",
        description = "Registra tu presión, glucosa y oxigenación en un solo lugar."
    ),
    PageData(
        image = R.raw.insurance,
        title = "Registro diario",
        description = "Guarda tus mediciones cada día y consúltalas cuando quieras."
    ),
    PageData(
        image = R.raw.healthheart,
        title = "Tu salud, a la vista",
        description = "Mira tus promedios de un vistazo."
    )
)

@Composable
fun MainOnBoarding(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    MainOnBoardingContent(
        pages = onboardingPages,
        onFinishClick = {
            viewModel.finalizarOnboarding(onComplete = onFinish)
        }
    )
}

@Composable
fun MainOnBoardingContent(
    pages: List<PageData>,
    onFinishClick: () -> Unit,
    initialPage: Int = 0
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pages.size }
    )
    val isLastPage = pagerState.currentPage == pages.size - 1

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            OnBoardingPager(
                pages = pages,
                pagerState = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            PageIndicator(
                totalPages = pages.size,
                currentPage = pagerState.currentPage
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!isLastPage) {
                    Text(
                        text = "Desliza para continuar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = isLastPage,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    ButtonFinish(onClick = onFinishClick)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainOnBoardingFirstPagePreview() {
    CuidaTTheme {
        MainOnBoardingContent(
            pages = onboardingPages,
            onFinishClick = {},
            initialPage = 0
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MainOnBoardingLastPagePreview() {
    CuidaTTheme {
        MainOnBoardingContent(
            pages = onboardingPages,
            onFinishClick = {},
            initialPage = onboardingPages.size - 1
        )
    }
}
