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
import com.tiffin.app.ui.theme.ChilliRed
import com.tiffin.app.ui.theme.TiffinCream
import com.tiffin.app.ui.theme.TiffinInk
import com.tiffin.app.ui.theme.TiffinRedBright

@Composable
internal fun StartupGateScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TiffinInk)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TiffinBowlMark(
                size = 76.dp,
                containerColor = ChilliRed,
                contentColor = TiffinCream,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = TiffinCream,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.startup_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = TiffinCream.copy(alpha = 0.78f),
            )
            Spacer(modifier = Modifier.height(30.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                color = TiffinRedBright,
                trackColor = TiffinCream.copy(alpha = 0.18f),
                strokeWidth = 2.5.dp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.startup_loading),
                style = MaterialTheme.typography.labelMedium,
                color = TiffinCream.copy(alpha = 0.72f),
            )
        }
    }
}
