package org.insbaixcamp.fitnessappb.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

@Composable
fun FotoPerfil(foto: String?, modifier: Modifier = Modifier) {
    val forma = modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
    if (foto == null) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Sense foto de perfil",
            modifier = forma
        )
    } else {
        AsyncImage(
            model = foto,
            contentDescription = "Foto de perfil",
            contentScale = ContentScale.Crop,
            modifier = forma
        )
    }
}
