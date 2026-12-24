package com.tiffin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.tiffin.app.R
import com.tiffin.app.domain.model.DietType
import com.tiffin.app.ui.theme.LocalTiffinAccents

@Composable
internal fun DietBadge(
    diet: DietType,
    modifier: Modifier = Modifier,
) {
    val accents = LocalTiffinAccents.current
    val isVeg = diet == DietType.VEG
    val label = stringResource(if (isVeg) R.string.diet_veg else R.string.diet_non_veg)
    val contentColor = if (isVeg) accents.veg else accents.nonVeg
    val containerColor = if (isVeg) accents.vegContainer else accents.nonVegContainer

    Surface(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .border(width = 1.5.dp, color = contentColor, shape = RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(color = contentColor, shape = CircleShape),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
            )
        }
    }
}
