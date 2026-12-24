package notrustore.presentation.screens.appdetails

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import notrustore.R
import notrustore.presentation.preview.previewApp
import notrustore.presentation.theme.NotRuStoreTheme
import notrustore.presentation.theme.Spacing

private const val SCREENSHOT_ASPECT_RATIO = 16f / 9f

@Composable
fun ScreenshotsList(
    screenshotUrlList: List<String>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by rememberSaveable(screenshotUrlList) { mutableStateOf<Int?>(null) }

    Column(modifier) {
        Text(
            text = stringResource(R.string.app_details_screenshots),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(contentPadding),
        )
        Spacer(Modifier.height(Spacing.s))
        HorizontalPager(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = contentPadding,
            pageSpacing = Spacing.s,
            state = rememberPagerState { screenshotUrlList.size },
        ) { index ->
            AsyncImage(
                model = screenshotUrlList[index],
                contentDescription = stringResource(
                    R.string.screenshot_description,
                    index + 1,
                    screenshotUrlList.size,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(SCREENSHOT_ASPECT_RATIO)
                    .clip(MaterialTheme.shapes.small)
                    .clickable { selectedIndex = index },
            )
        }
    }

    selectedIndex?.let { index ->
        if (index in screenshotUrlList.indices) {
            ScreenshotViewer(
                urls = screenshotUrlList,
                index = index,
                onIndexChange = { selectedIndex = it },
                onClose = { selectedIndex = null },
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    NotRuStoreTheme {
        ScreenshotsList(
            screenshotUrlList = previewApp.screenshotUrlList,
            contentPadding = PaddingValues(horizontal = Spacing.l),
        )
    }
}
