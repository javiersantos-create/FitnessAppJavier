package org.insbaixcamp.fitnessappb.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Component reutilitzable: un títol petit amb el seu valor
@Composable
fun DadaPerfil(titol: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp)) {
        Text(titol, fontSize = 16.sp, color = Color.Gray)
        Text(valor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
