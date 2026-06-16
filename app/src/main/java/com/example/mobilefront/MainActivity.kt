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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

private val PrimaryBackground = Color(0xFF0A1929)
private val VeryDarkBackground = Color(0xFF050D17)

private val HeaderBlue = Color(0xFF1565C0)

private val CardBackground = Color(0xFF1E293B)
private val FieldBorder = Color(0xFF64748B)

private val TextPrimary = Color(0xFFF8FAFC)
private val TextSecondary = Color(0xFFCBD5E1)

private val AccentBlue = Color(0xFF3B82F6)

private val SuccessGreen = Color(0xFF22C55E)
private val WarningOrange = Color(0xFFF59E0B)
private val ErrorRed = Color(0xFFEF4444)

@Composable
private fun BaseFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    disabledTextColor = TextSecondary,
    errorTextColor = TextPrimary,
    focusedContainerColor = VeryDarkBackground,
    unfocusedContainerColor = VeryDarkBackground,
    disabledContainerColor = VeryDarkBackground,
    errorContainerColor = VeryDarkBackground,
    cursorColor = AccentBlue,
    errorCursorColor = ErrorRed,
    focusedBorderColor = FieldBorder,
    unfocusedBorderColor = FieldBorder,
    disabledBorderColor = FieldBorder,
    errorBorderColor = ErrorRed,
    focusedLeadingIconColor = TextSecondary,
    unfocusedLeadingIconColor = TextSecondary,
    disabledLeadingIconColor = TextSecondary,
    errorLeadingIconColor = ErrorRed,
    focusedTrailingIconColor = TextSecondary,
    unfocusedTrailingIconColor = TextSecondary,
    disabledTrailingIconColor = TextSecondary,
    errorTrailingIconColor = ErrorRed,
    focusedLabelColor = AccentBlue,
    unfocusedLabelColor = TextSecondary,
    disabledLabelColor = TextSecondary,
    errorLabelColor = ErrorRed,
    focusedPlaceholderColor = TextSecondary,
    unfocusedPlaceholderColor = TextSecondary,
    disabledPlaceholderColor = TextSecondary,
    errorPlaceholderColor = TextSecondary,
    focusedSupportingTextColor = TextSecondary,
    unfocusedSupportingTextColor = TextSecondary,
    disabledSupportingTextColor = TextSecondary,
    errorSupportingTextColor = ErrorRed,
    focusedPrefixColor = TextSecondary,
    unfocusedPrefixColor = TextSecondary,
    disabledPrefixColor = TextSecondary,
    errorPrefixColor = TextSecondary,
    focusedSuffixColor = TextSecondary,
    unfocusedSuffixColor = TextSecondary,
    disabledSuffixColor = TextSecondary,
    errorSuffixColor = TextSecondary
)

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
            "Admis" -> SuccessGreen
            "Redoublant" -> WarningOrange
            else -> ErrorRed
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
                            title = { Text("Gestion des étudiants") },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = HeaderBlue,
                                titleContentColor = TextPrimary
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
    var searchQuery by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusColor by remember { mutableStateOf(TextPrimary) }
    var showAllEtudiants by remember { mutableStateOf(false) }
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

    val filteredEtudiants = remember(etudiants, searchQuery) {
        if (searchQuery.isBlank()) etudiants
        else {
            val query = searchQuery.trim().lowercase()
            etudiants.filter {
                it.nom.lowercase().contains(query) || it.numero.lowercase().contains(query)
            }
        }
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(4000)
            statusMessage = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PrimaryBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Tableau de bord",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = HeaderBlue,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                "Suivi des performances, gestion et statut des élèves",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            SnackbarHost(hostState = snackbarHostState)
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Rechercher un étudiant") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            colors = BaseFieldColors()
        )

        statusMessage?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.16f))
            ) {
                Text(
                    text = message,
                    color = statusColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        apiError?.let { errorMessage ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.15f))
            ) {
                Text(
                    text = errorMessage,
                    color = TextPrimary,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Inscrits", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Text("${etudiants.size}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Moyenne générale", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    val moyenneGenerale = etudiants.mapNotNull { it.moyenne.replace(',', '.').toDoubleOrNull() }.takeIf { it.isNotEmpty() }?.average()
                    Text(
                        moyenneGenerale?.let { String.format("%.1f", it) } ?: "--",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Ajout et modification", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)

                OutlinedTextField(
                    value = numeroEtudiant,
                    onValueChange = { numeroEtudiant = it },
                    label = { Text("Numéro Étudiant") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = numeroExiste,
                    colors = BaseFieldColors(),
                    trailingIcon = {
                        if (numeroExiste) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Numéro existe déjà",
                                tint = ErrorRed
                            )
                        }
                    },
                    supportingText = {
                        if (numeroExiste) {
                            Text("Ce numéro existe déjà.", color = ErrorRed)
                        }
                    }
                )

                OutlinedTextField(
                    value = nomEtudiant,
                    onValueChange = { nomEtudiant = it },
                    label = { Text("Nom de l'Étudiant") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = BaseFieldColors()
                )

                OutlinedTextField(
                    value = moyenneEtudiant,
                    onValueChange = { moyenneEtudiant = it },
                    label = { Text("Moyenne (sur 20)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = !isMoyenneValide,
                    colors = BaseFieldColors(),
                    supportingText = {
                        if (!isMoyenneValide) {
                            Text("La note doit être comprise entre 0 et 20", color = ErrorRed)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    val newEtudiant = addEtudiant(numeroEtudiant, nomEtudiant, moyenneEtudiant)
                                    etudiants = etudiants + newEtudiant
                                    clearForm()
                                    statusMessage = "Étudiant ajouté avec succès"
                statusColor = SuccessGreen
                snackbarHostState.showSnackbar("Étudiant ajouté avec succès")
                                } catch (t: Throwable) {
                                    statusMessage = "Erreur ajout : ${t.message}"
                statusColor = ErrorRed
                snackbarHostState.showSnackbar("Erreur ajout : ${t.message}")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = isNumeroValide && nomEtudiant.isNotBlank() && moyenneEtudiant.isNotBlank() && isMoyenneValide
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ajouter")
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
                        modifier = Modifier.weight(1f),
                        enabled = selectedIndex >= 0 && isNumeroValide && nomEtudiant.isNotBlank() && moyenneEtudiant.isNotBlank() && isMoyenneValide,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Modifier")
                    }
                }

                Button(
                    onClick = { if (selectedIndex >= 0) showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedIndex >= 0,
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Supprimer")
                }
            }
        }

        Text(
            "Liste des Étudiants (${filteredEtudiants.size} résultats)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (etudiants.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Text(
                    "Aucun étudiant chargé pour le moment.",
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            val displayedEtudiants = if (showAllEtudiants || filteredEtudiants.size <= 5) filteredEtudiants else filteredEtudiants.take(5)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(displayedEtudiants) { index, etudiant ->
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
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = if (selectedIndex == index) {
                            CardDefaults.cardColors(containerColor = HeaderBlue.copy(alpha = 0.18f))
                        } else {
                            CardDefaults.cardColors(containerColor = CardBackground)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(etudiant.nom, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("N° ${etudiant.numero}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text("Moyenne : ${etudiant.moyenne} / 20", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }

                            Box(
                                modifier = Modifier
                                    .background(etudiant.statutColor.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = etudiant.statut,
                                    color = etudiant.statutColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            if (etudiants.size > 5) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = { showAllEtudiants = !showAllEtudiants },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        if (showAllEtudiants) "Voir moins" else "Voir plus",
                        color = AccentBlue,
                        fontWeight = FontWeight.SemiBold
                    )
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
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Répartition des statuts",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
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
                                color = SuccessGreen,
                                startAngle = startAngle,
                                sweepAngle = sweepAdmis,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2)
                            )
                            startAngle += sweepAdmis
                            drawArc(
                                color = WarningOrange,
                                startAngle = startAngle,
                                sweepAngle = sweepRedoublant,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2)
                            )
                            startAngle += sweepRedoublant
                            drawArc(
                                color = ErrorRed,
                                startAngle = startAngle,
                                sweepAngle = sweepExclus,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Admis : $countAdmis", color = SuccessGreen, fontWeight = FontWeight.Medium)
                            Text("Redoublant : $countRedoublant", color = WarningOrange, fontWeight = FontWeight.Medium)
                            Text("Exclus : $countExclus", color = ErrorRed, fontWeight = FontWeight.Medium)
                        }
                    }
                    Text(
                        text = "Total : $totalCount étudiants",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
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
                                statusMessage = "Étudiant supprimé avec succès"
                                statusColor = SuccessGreen
                                snackbarHostState.showSnackbar("Étudiant supprimé avec succès")
                            } catch (t: Throwable) {
                                statusMessage = "Erreur suppression : ${t.message}"
                                statusColor = ErrorRed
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
