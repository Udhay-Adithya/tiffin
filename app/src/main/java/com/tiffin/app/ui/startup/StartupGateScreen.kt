package com.tiffin.app.ui.startup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tiffin.app.R
import com.tiffin.app.ui.components.TiffinBowlMark
import com.tiffin.app.ui.theme.LocalTiffinAccents

@Composable
internal fun StartupGateScreen(modifier: Modifier = Modifier) {
    val accents = LocalTiffinAccents.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(accents.heroBackground)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TiffinBowlMark(
                size = 76.dp,
                containerColor = accents.heroControlContainer,
                contentColor = accents.heroContent,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                color = accents.heroContent,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.startup_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = accents.heroMutedContent,
            )
            Spacer(modifier = Modifier.height(28.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = accents.heroContent,
                trackColor = accents.heroContent.copy(alpha = 0.25f),
                strokeWidth = 2.5.dp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.startup_loading),
                style = MaterialTheme.typography.labelMedium,
                color = accents.heroMutedContent,
            )
        }
    }
}
