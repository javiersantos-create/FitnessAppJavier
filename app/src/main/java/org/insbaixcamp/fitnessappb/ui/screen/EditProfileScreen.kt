package org.insbaixcamp.fitnessappb.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.insbaixcamp.fitnessappb.ui.component.CalendariPicker
import org.insbaixcamp.fitnessappb.ui.component.MenuDesplegable
import org.insbaixcamp.fitnessappb.ui.component.FotoPerfil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    nom: String,
    email: String,
    dataNaixement: Long,
    genere: String,
    pes: Double,
    pesObjectiu: Double,
    alçada: Int,
    objectiu: String,
    foto: String?,
    onSave: (
        nom: String,
        email: String,
        dataNaixement: Long,
        genere: String,
        pes: Double,
        pesObjectiu: Double,
        alçada: Int,
        objectiu: String,
        foto: String?
    ) -> Unit,
    onCancel: () -> Unit
) {
    // La foto també és un esborrany: només es confirma amb Guardar canvis.
    var fotoNova by remember { mutableStateOf(foto) }
    val triarFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) fotoNova = uri.toString()
    }
    var nomNou: String by remember { mutableStateOf(nom) }
    var emailNou: String by remember { mutableStateOf(email) }
    var dataNaixementNou: Long by remember { mutableStateOf(dataNaixement) }
    var genereNou: String by remember { mutableStateOf(genere) }
    var pesNou: String by remember { mutableStateOf(pes.toString()) }
    var pesObjectiuNou: String by remember { mutableStateOf(pesObjectiu.toString()) }
    var alçadaNou: String by remember { mutableStateOf(alçada.toString()) }
    var objectiuNou: String by remember { mutableStateOf(objectiu) }

    val opcionsGenere = listOf("Masculí", "Femení", "Prefereixo no dir-ho")
    val opcionsObjectiu = listOf(
        "Guanyar massa muscular",
        "Perdre pes",
        "Mantenir el pes",
        "Millorar la resistència"
    )

    // Convertim els textos a números (null si el valor no és vàlid)
    val alçadaValor = alçadaNou.toIntOrNull()
    val pesValor = pesNou.replace(',', '.').toDoubleOrNull()
    val pesObjectiuValor = pesObjectiuNou.replace(',', '.').toDoubleOrNull()

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Row(Modifier
            .fillMaxWidth()
            .padding(16.dp)) {
            FotoPerfil(foto = fotoNova, modifier = Modifier.size(100.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                Button(onClick = {
                    triarFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Canviar foto") }
                Button(onClick = { fotoNova = null }, enabled = fotoNova != null) { Text("Eliminar foto") }
            }
        }
        Text("Dades personals", modifier = Modifier.padding(8.dp))
        OutlinedTextField(
            value = nomNou,
            onValueChange = { nomNou = it },
            label = { Text("Nom complet") },
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
        )
        OutlinedTextField(
            value = emailNou,
            onValueChange = { emailNou = it },
            label = { Text("Email") },
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
        )

        //Calendari
        CalendariPicker(
            label = "Data de naixement",
            selectedDateMillis = dataNaixementNou,
            onDateSelected = { dataNaixementNou = it },
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        )

        //genere
        MenuDesplegable(
            label = "Genere",
            opcions = opcionsGenere,
            valorSeleccionat = genereNou,
            onValorSeleccionat = { genereNou = it },
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        )


        Text("Dades físiques")
        Row(Modifier.padding(8.dp)) {
            OutlinedTextField(
                value = alçadaNou,
                onValueChange = { alçadaNou = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Alçada") },
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = pesNou,
                onValueChange = { pesNou = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text("Pes") },
                modifier = Modifier.weight(1f).padding(start = 8.dp, end = 8.dp),

                )
            OutlinedTextField(
                value = pesObjectiuNou,
                onValueChange = { pesObjectiuNou = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text("Pes objectiu") },
                modifier = Modifier.weight(1f),

                )
        }
        //Objectiu
        MenuDesplegable(
            label = "Objectiu",
            opcions = opcionsObjectiu,
            valorSeleccionat = objectiuNou,
            onValorSeleccionat = { objectiuNou = it },
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        )

        Button(
            enabled = alçadaValor != null && pesValor != null && pesObjectiuValor != null,
            onClick = {
                onSave(
                    nomNou,
                    emailNou,
                    dataNaixementNou,
                    genereNou,
                    pesValor!!,
                    pesObjectiuValor!!,
                    alçadaValor!!,
                    objectiuNou,
                    fotoNova
                )
            },
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        )
        {
            Text("Guardar canvis")
        }
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            Text("Cancel·lar")
        }
    }

}
