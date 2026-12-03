package com.atom.cuidat.onBoardViews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atom.cuidat.data.PageData
import com.atom.cuidat.ui.theme.CuidaTTheme

@Composable
fun OnBoardingPager(
    pages: List<PageData>,
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth()
    ) { pageIndex ->
        val page = pages[pageIndex]
        OnBoardingPageContent(
            page = page,
            pageIndex = pageIndex
        )
    }
}

@Composable
private fun OnBoardingPageContent(
    page: PageData,
    pageIndex: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(32.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            when (pageIndex) {
                0 -> {
                    // TODO: INSERTAR AQUÍ la animación Lottie / ilustración de la pantalla 1 (R.raw.xxx)
                    if (page.image != null) {
                        LoaderData(
                            rawRes = page.image,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = page.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                }
                1 -> {
                    // TODO: INSERTAR AQUÍ la animación Lottie / ilustración de la pantalla 2 (R.raw.xxx)
                    if (page.image != null) {
                        LoaderData(
                            rawRes = page.image,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.EditCalendar,
                            contentDescription = page.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                }
                else -> {
                    // TODO: INSERTAR AQUÍ la animación Lottie / ilustración de la pantalla 3 (R.raw.xxx)
                    if (page.image != null) {
                        LoaderData(
                            rawRes = page.image,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MonitorHeart,
                            contentDescription = page.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OnBoardingPagerPreview() {
    val samplePages = listOf(
        PageData(
            image = null,
            title = "Bienvenido a cuida+",
            description = "Registra tu presión, glucosa y oxigenación en un solo lugar."
        )
    )
    val pagerState = rememberPagerState(pageCount = { samplePages.size })

    CuidaTTheme {
        Surface(modifier = Modifier.height(460.dp)) {
            OnBoardingPager(
                pages = samplePages,
                pagerState = pagerState
            )
        }
    }
}
