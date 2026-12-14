package org.insbaixcamp.fitnessappb.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import org.insbaixcamp.fitnessappb.ui.component.DadaPerfil
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.insbaixcamp.fitnessappb.R
import org.insbaixcamp.fitnessappb.data.Profile
import org.insbaixcamp.fitnessappb.ui.component.formatDate

@Composable
fun ProfileScreen(
    nom:String,
    email:String,
    dataNaixement:Long,
    genere:String,
    pes: Double,
    pesObjectiu: Double,
    alçada:Int,
    objectiu:String,
    onEditar:()->Unit
){
    Column(Modifier.verticalScroll(rememberScrollState())) {
        //caixa de foto i nom
        Column(Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
            )
            Text(
                text = nom,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(email,
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center)
        }
        Spacer(Modifier.padding(16.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth()){
            Row {
                DadaPerfil("Naixement", formatDate(dataNaixement), Modifier.weight(1f))
                DadaPerfil("Genere", genere, Modifier.weight(1f))
            }
            Row {
                DadaPerfil("Alçada", "$alçada cm", Modifier.weight(1f))
                DadaPerfil("Pes", "$pes Kg", Modifier.weight(1f))
            }
        }
        Spacer(Modifier.padding(16.dp))
        Text("Objectiu", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth()){
            Text(objectiu,
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.padding(16.dp))
            DadaPerfil("Pes objectiu", "$pesObjectiu Kg")
        }

        Button(
            onClick = onEditar,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text("Editar")
        }
    }
}
