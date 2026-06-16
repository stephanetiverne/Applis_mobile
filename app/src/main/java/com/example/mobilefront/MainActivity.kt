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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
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

private const val BASE_URL = "https://applis-mobile.onrender.com" // Remplace par l'URL publique de votre backend
private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
private val httpClient = OkHttpClient()

data class Etudiant(
    val numero: String,
    val nom: String,
    val moyenne: String
) {
    val statut: String
        get() {
            val note = moyenne.replace(',', '.').toDoubleOrNull() ?: return "Inconnu"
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

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileFrontTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("Gestion des Étudiants") },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                ) { innerPadding ->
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
    var originalNumero by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var apiError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val noteSaisie = moyenneEtudiant.replace(',', '.').toDoubleOrNull()
    val isMoyenneValide = moyenneEtudiant.isBlank() || (noteSaisie != null && noteSaisie in 0.0..20.0)
    val numeroExiste = numeroEtudiant.isNotBlank() && etudiants.withIndex().any { it.value.numero == numeroEtudiant && it.index != selectedIndex }
    val isNumeroValide = numeroEtudiant.isNotBlank() && !numeroExiste

    fun clearForm() {
        numeroEtudiant = ""
        nomEtudiant = ""
        moyenneEtudiant = ""
        selectedIndex = -1
        originalNumero = ""
    }

    LaunchedEffect(Unit) {
        apiError = null
        isLoading = true
        try {
            etudiants = fetchEtudiants()
        } catch (t: Throwable) {
            apiError = "Impossible de charger les étudiants : ${t.message}"
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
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

            apiError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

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
                    OutlinedTextField(
                        value = numeroEtudiant,
                        onValueChange = { numeroEtudiant = it },
                        label = { Text("Numéro Étudiant") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = numeroExiste,
                        trailingIcon = {
                            if (numeroExiste) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Numéro existe déjà",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        supportingText = {
                            if (numeroExiste) {
                                Text("Ce numéro existe déjà.", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    )

                    OutlinedTextField(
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
                        isError = !isMoyenneValide,
                        supportingText = {
                            if (!isMoyenneValide) {
                                Text("La note doit être comprise entre 0 et 20", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val newEtudiant = addEtudiant(numeroEtudiant, nomEtudiant, moyenneEtudiant)
                                        etudiants = etudiants + newEtudiant
                                        clearForm()
                                        snackbarHostState.showSnackbar("Étudiant ajouté avec succès")
                                    } catch (t: Throwable) {
                                        snackbarHostState.showSnackbar("Erreur ajout : ${t.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = isNumeroValide && nomEtudiant.isNotBlank() && moyenneEtudiant.isNotBlank() && isMoyenneValide,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Ajouter", maxLines = 1, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp))
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        updateEtudiant(originalNumero, nomEtudiant, moyenneEtudiant)
                                        etudiants = etudiants.toMutableList().apply {
                                            set(selectedIndex, Etudiant(numeroEtudiant, nomEtudiant, moyenneEtudiant))
                                        }
                                        clearForm()
                                        snackbarHostState.showSnackbar("Étudiant modifié avec succès")
                                    } catch (t: Throwable) {
                                        snackbarHostState.showSnackbar("Erreur modification : ${t.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1.1f),
                            enabled = selectedIndex >= 0 && isNumeroValide && nomEtudiant.isNotBlank() && moyenneEtudiant.isNotBlank() && isMoyenneValide,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Modifier", maxLines = 1, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp))
                        }

                        Button(
                            onClick = {
                                if (selectedIndex >= 0) {
                                    showDeleteDialog = true
                                }
                            },
                            modifier = Modifier.weight(1.2f),
                            enabled = selectedIndex >= 0,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Supprimer", maxLines = 1, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp))
                        }
                    }
                }
            }

            Text(
                "Tableau de Classe (${etudiants.size} inscrits)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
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
                                    originalNumero = etudiant.numero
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
                    val countAdmis = etudiants.count { it.statut == "Admis" }
                    val countRedoublant = etudiants.count { it.statut == "Redoublant" }
                    val countExclus = etudiants.count { it.statut == "Exclus" }
                    val totalCount = etudiants.size
                    val sweepAdmis = 360f * countAdmis / totalCount
                    val sweepRedoublant = 360f * countRedoublant / totalCount
                    val sweepExclus = 360f * countExclus / totalCount

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Répartition des statuts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .padding(end = 12.dp)
                                ) {
                                    val radius = size.minDimension / 2
                                    val center = Offset(size.width / 2, size.height / 2)
                                    var startAngle = -90f

                                    drawArc(
                                        color = Color(0xFF2E7D32),
                                        startAngle = startAngle,
                                        sweepAngle = sweepAdmis,
                                        useCenter = true,
                                        topLeft = Offset(center.x - radius, center.y - radius),
                                        size = Size(radius * 2, radius * 2)
                                    )
                                    startAngle += sweepAdmis
                                    drawArc(
                                        color = Color(0xFFEF6C00),
                                        startAngle = startAngle,
                                        sweepAngle = sweepRedoublant,
                                        useCenter = true,
                                        topLeft = Offset(center.x - radius, center.y - radius),
                                        size = Size(radius * 2, radius * 2)
                                    )
                                    startAngle += sweepRedoublant
                                    drawArc(
                                        color = Color(0xFFC62828),
                                        startAngle = startAngle,
                                        sweepAngle = sweepExclus,
                                        useCenter = true,
                                        topLeft = Offset(center.x - radius, center.y - radius),
                                        size = Size(radius * 2, radius * 2)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Admis : $countAdmis", color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                                    Text("Redoublant : $countRedoublant", color = Color(0xFFEF6C00), fontWeight = FontWeight.Medium)
                                    Text("Exclus : $countExclus", color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
                                }
                            }
                            Text(
                                text = "Total : $totalCount étudiants",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(16.dp)
    )

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmer la suppression") },
            text = { Text("Voulez-vous vraiment supprimer cet étudiant ?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                deleteEtudiant(originalNumero)
                                etudiants = etudiants.filter { it.numero != originalNumero }
                                clearForm()
                                snackbarHostState.showSnackbar("Étudiant supprimé avec succès")
                            } catch (t: Throwable) {
                                snackbarHostState.showSnackbar("Erreur suppression : ${t.message}")
                            }
                        }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

suspend fun fetchEtudiants(): List<Etudiant> {
    val request = Request.Builder()
        .url("$BASE_URL/api/etudiants")
        .get()
        .build()

    return withContext(Dispatchers.IO) {
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Erreur réseau ${response.code}")
            val body = response.body?.string() ?: throw IOException("Réponse vide")
            val jsonArray = JSONArray(body)
            List(jsonArray.length()) { index ->
                val item = jsonArray.getJSONObject(index)
                Etudiant(
                    numero = item.getString("numero"),
                    nom = item.getString("nom"),
                    moyenne = item.getString("moyenne")
                )
            }
        }
    }
}

suspend fun addEtudiant(numero: String, nom: String, moyenne: String): Etudiant {
    val json = JSONObject().apply {
        put("numero", numero)
        put("nom", nom)
        put("moyenne", moyenne)
    }.toString()

    val request = Request.Builder()
        .url("$BASE_URL/api/etudiants")
        .post(json.toRequestBody(JSON_MEDIA_TYPE))
        .build()

    return withContext(Dispatchers.IO) {
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Erreur ajout ${response.code}")
            val body = response.body?.string() ?: throw IOException("Réponse vide")
            val item = JSONObject(body)
            Etudiant(
                numero = item.getString("numero"),
                nom = item.getString("nom"),
                moyenne = item.getString("moyenne")
            )
        }
    }
}

suspend fun updateEtudiant(originalNumero: String, nom: String, moyenne: String) {
    val json = JSONObject().apply {
        put("nom", nom)
        put("moyenne", moyenne)
    }.toString()

    val request = Request.Builder()
        .url("$BASE_URL/api/etudiants/${originalNumero}")
        .put(json.toRequestBody(JSON_MEDIA_TYPE))
        .build()

    withContext(Dispatchers.IO) {
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Erreur mise à jour ${response.code}")
        }
    }
}

suspend fun deleteEtudiant(numero: String) {
    val request = Request.Builder()
        .url("$BASE_URL/api/etudiants/${numero}")
        .delete()
        .build()

    withContext(Dispatchers.IO) {
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Erreur suppression ${response.code}")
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
