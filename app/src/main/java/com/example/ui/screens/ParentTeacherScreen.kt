package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AgeTier
import com.example.model.CustomMaterial
import com.example.model.MaterialCategory
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.VioletPurple
import com.example.viewmodel.CustomMaterialsUiState

@Composable
fun ParentTeacherScreen(
    materialsState: CustomMaterialsUiState,
    isSaving: Boolean,
    defaultAgeTier: AgeTier,
    onBack: () -> Unit,
    onAddMaterial: (
        title: String,
        category: MaterialCategory,
        ageTier: AgeTier,
        question: String,
        correctAnswer: String,
        wrongOption1: String,
        wrongOption2: String,
        wrongOption3: String,
        explanation: String,
        onSaved: () -> Unit
    ) -> Unit,
    onDeleteMaterial: (CustomMaterial) -> Unit,
    onPlayMaterials: (List<CustomMaterial>) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MaterialCategory.TAMBAH) }
    var selectedAgeTier by remember { mutableStateOf(defaultAgeTier) }
    var question by remember { mutableStateOf("") }
    var correctAnswer by remember { mutableStateOf("") }
    var wrongOption1 by remember { mutableStateOf("") }
    var wrongOption2 by remember { mutableStateOf("") }
    var wrongOption3 by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<CustomMaterial?>(null) }

    val materialsList = when (materialsState) {
        is CustomMaterialsUiState.Success -> materialsState.materials
        else -> emptyList()
    }

    fun validateAndSave() {
        val t = title.trim()
        val q = question.trim()
        val c = correctAnswer.trim()
        val w1 = wrongOption1.trim()
        val w2 = wrongOption2.trim()
        val w3 = wrongOption3.trim()
        val exp = explanation.trim()

        validationError = when {
            t.isEmpty() -> "Judul materi wajib diisi."
            t.length > 80 -> "Judul materi maksimal 80 karakter."
            q.length < 3 -> "Pertanyaan minimal 3 karakter."
            q.length > 240 -> "Pertanyaan maksimal 240 karakter."
            c.isEmpty() -> "Jawaban benar wajib diisi."
            c.length > 120 -> "Jawaban benar maksimal 120 karakter."
            w1.isEmpty() || w2.isEmpty() || w3.isEmpty() -> "Ketiga pilihan jawaban lain wajib diisi."
            w1.length > 120 || w2.length > 120 || w3.length > 120 -> "Pilihan jawaban maksimal 120 karakter."
            listOf(c, w1, w2, w3).map { it.lowercase() }.distinct().size < 4 ->
                "Jawaban benar dan 3 pilihan lain harus berbeda."
            exp.length > 320 -> "Penjelasan maksimal 320 karakter."
            else -> null
        }

        if (validationError == null) {
            onAddMaterial(
                t,
                selectedCategory,
                selectedAgeTier,
                q,
                c,
                w1,
                w2,
                w3,
                exp
            ) {
                title = ""
                question = ""
                correctAnswer = ""
                wrongOption1 = ""
                wrongOption2 = ""
                wrongOption3 = ""
                explanation = ""
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("parent_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_button),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "👩‍🏫 ${stringResource(R.string.parent_teacher_title)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.parent_teacher_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Play Banner if materials exist
            if (materialsList.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldGreen.copy(alpha = 0.14f)),
                        border = BorderStroke(1.5.dp, EmeraldGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📚 ${materialsList.size} Materi Siap Dimainkan!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldDark
                                )
                                Text(
                                    text = "Ajak anak mengerjakan soal buatan Orang Tua / Guru.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onPlayMaterials(materialsList) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("parent_play_all_button")
                            ) {
                                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Mainkan", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Form Card: Tambah Materi Baru
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, BrandIndigo.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "➕ Tambah Materi & Soal Baru",
                            style = MaterialTheme.typography.titleLarge,
                            color = BrandIndigo
                        )

                        // Category Selector
                        Text(
                            text = "Pilih Kategori Materi",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MaterialCategory.entries.forEach { cat ->
                                val selected = cat == selectedCategory
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) cat.accentColor else cat.accentColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, cat.accentColor.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(CircleShape)
                                        .clickable { selectedCategory = cat }
                                        .testTag("parent_cat_${cat.key}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = cat.emoji, fontSize = 16.sp)
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else cat.accentColor
                                        )
                                    }
                                }
                            }
                        }

                        // Age Tier Selector
                        Text(
                            text = "Untuk Tingkat Usia",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AgeTier.entries.forEach { tier ->
                                val selected = tier == selectedAgeTier
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) VioletPurple else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedAgeTier = tier }
                                        .testTag("parent_tier_${tier.key}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = tier.emoji, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tier.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = { if (it.length <= 80) title = it },
                            label = { Text("Judul Materi (contoh: Latihan PR Perkalian)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_input_title")
                        )

                        OutlinedTextField(
                            value = question,
                            onValueChange = { if (it.length <= 240) question = it },
                            label = { Text("Pertanyaan / Soal (minimal 3 karakter)") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_input_question")
                        )

                        OutlinedTextField(
                            value = correctAnswer,
                            onValueChange = { if (it.length <= 120) correctAnswer = it },
                            label = { Text("Jawaban Benar ✅") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_input_correct")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = wrongOption1,
                                onValueChange = { if (it.length <= 120) wrongOption1 = it },
                                label = { Text("Pilihan Lain 1") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("parent_input_wrong1")
                            )
                            OutlinedTextField(
                                value = wrongOption2,
                                onValueChange = { if (it.length <= 120) wrongOption2 = it },
                                label = { Text("Pilihan Lain 2") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("parent_input_wrong2")
                            )
                        }

                        OutlinedTextField(
                            value = wrongOption3,
                            onValueChange = { if (it.length <= 120) wrongOption3 = it },
                            label = { Text("Pilihan Lain 3") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_input_wrong3")
                        )

                        OutlinedTextField(
                            value = explanation,
                            onValueChange = { if (it.length <= 320) explanation = it },
                            label = { Text("Cara Nalar / Penjelasan (opsional)") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_input_explanation")
                        )

                        if (validationError != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = validationError.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { validateAndSave() },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("parent_save_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Menyimpan...", style = MaterialTheme.typography.titleMedium)
                            } else {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Simpan Materi ke Cloud",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }

            // Saved Materials List Header
            item {
                Text(
                    text = "📋 Daftar Materi Tersimpan",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            when (materialsState) {
                is CustomMaterialsUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is CustomMaterialsUiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = materialsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is CustomMaterialsUiState.Success -> {
                    if (materialsState.materials.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = "📝", fontSize = 36.sp)
                                    Text(
                                        text = "Belum ada materi buatan Orang Tua / Guru",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Isi formulir di atas untuk menambahkan soal latihan khusus sesuai pelajaran sekolah atau mengaji.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(materialsState.materials, key = { it.id }) { item ->
                            CustomMaterialCard(
                                material = item,
                                onSpeak = { onSpeak("${item.title}. ${item.question}") },
                                onPlaySingle = { onPlayMaterials(listOf(item)) },
                                onDeleteRequest = { pendingDelete = item }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    val targetDelete = pendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus Materi?") },
            text = { Text("Materi \"${targetDelete.title}\" akan dihapus permanen dari daftar latihan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMaterial(targetDelete)
                        pendingDelete = null
                    }
                ) {
                    Text("Hapus", color = CoralOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun CustomMaterialCard(
    material: CustomMaterial,
    onSpeak: () -> Unit,
    onPlaySingle: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, material.category.accentColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_material_card_${material.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = material.category.accentColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${material.category.emoji} ${material.category.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = material.category.accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${material.ageTier.emoji} ${material.ageTier.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSpeak) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Bacakan ${material.title}",
                            tint = BrandIndigo
                        )
                    }
                    IconButton(
                        onClick = onDeleteRequest,
                        modifier = Modifier.testTag("delete_material_${material.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Hapus ${material.title}",
                            tint = CoralOrange
                        )
                    }
                }
            }

            Text(
                text = material.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = material.question,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldGreen.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✅ Jawaban Benar: ${material.correctAnswer}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            OutlinedButton(
                onClick = onPlaySingle,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("play_material_${material.id}")
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Latihkan Soal Ini", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
