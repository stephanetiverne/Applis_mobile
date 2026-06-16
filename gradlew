package com.example.mobilefront

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobilefront.ui.theme.MobileFrontTheme

data class Etudiant(
    val numero: String,
    val nom: String,
    val moyenne: String
) {
    val statut: String
        get() {
            val note = moyenne.toDoubleOrNull() ?: return "Inconnu"
            return when {
                note >= 10.0 -> "Admis"
                note >= 5.0 -> "Redoublant"
                else -> "Exclus"
            }
        }

    val statutColor: Color
        get() = when (statut) {
            "Admis" -> Color(0xFF2E7D32)
            "Redoublant" -> Color(0xFFEF6C00)
            else -> Color(0xFFC62828)
        }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileFrontTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EtudiantFormScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun EtudiantFormScreen(modifier: Modifier = Modifier) {
    var numeroEtudiant by remember { mutableStateOf("") }
    var nomEtudiant by remember { mutableStateOf("") }
    var moyenneEtudiant by remember { mutableStateOf("") }
    var etudiants by remember { mutableStateOf(listOf<Etudiant>()) }
    var selectedIndex by remember { mutableStateOf(-1) }

    val moyennesNumeriques = etudiants.mapNotNull { it.moyenne.replace(',', '.').toDoubleOrNull() }
    val moyenneMin = if (moyennesNumeriques.isNotEmpty()) moyennesNumeriques.minOrNull() ?: 0.0 else 0.0
    val moyenneMax = if (moyennesNumeriques.isNotEmpty()) moyennesNumeriques.maxOrNull() ?: 0.0 else 0.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Portail Académique",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = numeroEtudiant,
                    onValueChange = { numeroEtudiant = it },
                    label = { Text("Numéro Étudiant") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                TextField(
                    value = nomEtudiant,
                    onValueChange = { nomEtudiant = it },
                    label = { Text("Nom de l'Étudiant") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                TextField(
                    value = moyenneEtudiant,
                    onValueChange = { moyenneEtudiant = it },
                    label = { Text("Moyenne (sur 20)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                // Vos boutons d'actions modernes et optimisés
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = {
                            if (numeroEtudiant.isNotBlank() && nomEtudiant.isNotBlank() && moyenneEtudiant.isNotBlank()) {
                                etudiants = etudiants + Etudiant(numeroEtudiant, nomEtudiant, moyenneEtudiant)
                                numeroEtudiant = ""; nomEtudiant = ""; moyenneEtudiant = ""; selectedIndex = -1
                            }
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Ajouter",
                            maxLines = 1,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
                        )
                    }

                    Button(
                        onClick = {
                            if (selectedIndex >= 0 && numeroEtudiant.isNotBlank() && nomEtudiant.isNotBlank() && moyenneEtudiant.isNotBlank()) {
                                etudiants = etudiants.toMutableList().apply {
                                    set(selectedIndex, Etudiant(numeroEtudiant, nomEtudiant, moyenneEtudiant))
                                }
                                numeroEtudiant = ""; nomEtudiant = ""; moyenneEtudiant = ""; selectedIndex = -1
                            }
                        },
                        modifier = Modifier.weight(1.1f),
                        enabled = selectedIndex >= 0,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Modifier",
                            maxLines = 1,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
                        )
                    }

                    Button(
                        onClick = {
                            if (selectedIndex >= 0) {
                                etudiants = etudiants.toMutableList().apply { removeAt(selectedIndex) }
                                numeroEtudiant = ""; nomEtudiant = ""; moyenneEtudiant = ""; selectedIndex = -1
                            }
                        },
                        modifier = Modifier.weight(1.2f),
                        enabled = selectedIndex >= 0,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Supprimer",
                            maxLines = 1,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp)
                        )
                    }
                }
            }
        }

        Text(
            "Tableau de Classe (${etudiants.size} inscrits)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(etudiants) { index, etudiant ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedIndex = index
                            numeroEtudiant = etudiant.numero
                            nomEtudiant = etudiant.nom
                            moyenneEtudiant = etudiant.moyenne
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = if (selectedIndex == index) {
                        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    } else {
                        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("N° ${etudiant.numero} — ${etudiant.nom}", fontWeight = FontWeight.Bold)
                            Text(
                                "Note finale : ${etudiant.moyenne} / 20",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(etudiant.statutColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = etudiant.statut,
                                color = etudiant.statutColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        if (etudiants.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Performances de la promotion",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Moyenne Minimale : ${String.format("%.2f", moyenneMin)} / 20", color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
                            Text("Moyenne Maximale : ${String.format("%.2f", moyenneMax)} / 20", color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                        }

                        val animMin by animateFloatAsState(targetValue = moyenneMin.toFloat(), animationSpec = tween(500))
                        val animMax by animateFloatAsState(targetValue = moyenneMax.toFloat(), animationSpec = tween(500))

                        Canvas(
                            modifier = Modifier
                                .size(width = 100.dp, height = 60.dp)
                                .padding(horizontal = 8.dp)
                        ) {
                            val widthBar = 25.dp.toPx()
                            val maxCanvasHeight = size.height
                            
                            val heightBarMin = (animMin / 20f) * maxCanvasHeight
                            val heightBarMax = (animMax / 20f) * maxCanvasHeight

                            drawRoundRect(
                                color = Color(0xFFE57373),
                                topLeft = Offset(x = 10.dp.toPx(), y = maxCanvasHeight - heightBarMin),
                                size = Size(width = widthBar, height = heightBarMin),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )

                            drawRoundRect(
                                color = Color(0xFF81C784),
                                topLeft = Offset(x = 45.dp.toPx(), y = maxCanvasHeight - heightBarMax),
                                size = Size(width = widthBar, height = heightBarMax),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EtudiantFormPreview() {
    MobileFrontTheme {
        EtudiantFormScreen()
    }
}