package com.tiffin.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiffin.app.R

@DrawableRes
internal fun kitchenPhotoRes(kitchenId: String): Int = when (kitchenId) {
    "annapurna-ghar-ki-rasoi" -> R.drawable.kitchen_annapurna
    "madras-tiffin-room" -> R.drawable.kitchen_madras
    "biryani-bhavan" -> R.drawable.kitchen_biryani
    "maa-kalis-rasoi" -> R.drawable.kitchen_bengali
    "gujarati-thali-ghar" -> R.drawable.kitchen_gujarati
    "punjabi-dhaba-home" -> R.drawable.kitchen_punjabi
    "coastal-curry-house" -> R.drawable.kitchen_coastal
    "jain-shuddh-bhojnalaya" -> R.drawable.kitchen_jain
    "marathi-mavla-mess" -> R.drawable.kitchen_marathi
    "lucknowi-handi" -> R.drawable.kitchen_lucknowi
    "kerala-mess" -> R.drawable.kitchen_kerala
    "rajasthani-rasoi" -> R.drawable.kitchen_rajasthani
    else -> R.drawable.hero_tiffin_bowl
}

@Composable
internal fun KitchenPhoto(
    kitchenId: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Image(
            painter = painterResource(id = kitchenPhotoRes(kitchenId)),
            contentDescription = null,
            contentScale = contentScale,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
internal fun HeroTiffinPhoto(
    size: Dp,
    ringColor: Color,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.hero_tiffin_bowl),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(width = 3.dp, color = ringColor, shape = CircleShape),
    )
}
