package com.tiffin.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.tiffin.app.R
import com.tiffin.app.domain.policy.KitchenFormatting
import com.tiffin.app.ui.theme.LocalTiffinAccents

@Composable
internal fun RatingPill(
    rating: Double,
    modifier: Modifier = Modifier,
) {
    val accents = LocalTiffinAccents.current
    val formatted = KitchenFormatting.formatOneDecimal(rating)
    val description = stringResource(R.string.rating_out_of_five, formatted)

    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = accents.star,
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
