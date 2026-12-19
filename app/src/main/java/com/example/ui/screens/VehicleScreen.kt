package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AmbientAccent
import com.example.model.CockpitUiState
import com.example.model.MaintenanceItem
import com.example.model.RapidEngine
import com.example.model.RapidTrim
import com.example.model.SpeedUnit
import com.example.ui.components.MetricCard
import com.example.ui.theme.StatusDangerRed
import com.example.ui.theme.StatusSafeGreen
import com.example.ui.theme.StatusWarningAmber
import java.util.Locale

@Composable
fun VehicleScreen(
    uiState: CockpitUiState,
    onSelectEngine: (RapidEngine) -> Unit,
    onSelectTrim: (RapidTrim) -> Unit,
    onUpdateOdometer: (Int) -> Unit,
    onSelectAccent: (AmbientAccent) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSelectSpeedUnit: (SpeedUnit) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onDemoToggle: () -> Unit,
    onToggleMaintenanceDone: (String) -> Unit,
    onAddMaintenance: (title: String, category: String, nextDueKm: Int, note: String) -> Unit,
    onDeleteMaintenance: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val primary = MaterialTheme.colorScheme.primary
    var showOdometerDialog by remember { mutableStateOf(false) }
    var showAddMaintenanceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Araç & Ayarlar",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Studio Car Card with Odometer Edit
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_rapid_hero),
                contentDescription = "Kırmızı 2017 Skoda Rapid Spaceback",
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x18000000), Color(0xEB080C0A))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${prefs.vehicleNickname} • ${prefs.selectedTrim.displayName}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "NH1 Spaceback • ${prefs.selectedEngine.displayName} • ${prefs.selectedEngine.torque}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCDE0D6)
                    )
                }

                Surface(
                    onClick = { showOdometerDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = primary.copy(alpha = 0.22f),
                    modifier = Modifier
                        .border(1.dp, primary.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .testTag("edit_odometer_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${String.format(Locale("tr", "TR"), "%,d", prefs.odometerKm)} km",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "KM düzenle",
                            tint = primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Factory Reference Specs (2017 Skoda Rapid Spaceback NH1)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                label = "Yakıt Deposu",
                value = "55",
                unit = "L",
                icon = Icons.Rounded.LocalGasStation,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Bagaj Hacmi",
                value = "415",
                unit = "L",
                icon = Icons.Rounded.Luggage,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Lastik Basıncı",
                value = "2.2-2.4",
                unit = "Bar",
                icon = Icons.Rounded.TireRepair,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Fabrika Tüketim",
                value = prefs.selectedEngine.consumption.substringBefore(" "),
                unit = "L/100km",
                icon = Icons.Rounded.DirectionsCar,
                modifier = Modifier.weight(1f)
            )
        }

        // Engine & Trim Selector
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Motor & Donanım Paketi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RapidTrim.entries.forEach { trim ->
                        FilterChip(
                            selected = prefs.selectedTrim == trim,
                            onClick = { onSelectTrim(trim) },
                            label = { Text(trim.displayName) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RapidEngine.entries.forEach { engine ->
                        FilterChip(
                            selected = prefs.selectedEngine == engine,
                            onClick = { onSelectEngine(engine) },
                            label = { Text(engine.displayName) }
                        )
                    }
                }
            }
        }

        // Ambient Theme & Cockpit Preferences
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Kokpit Ambiyans & Görünüm",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Ambient color swatches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AmbientAccent.entries.forEach { accent ->
                        val selected = prefs.ambientAccent == accent
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) accent.swatch.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent.swatch else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectAccent(accent) }
                                .testTag("accent_${accent.name.lowercase()}")
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(accent.swatch, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Seçili",
                                        tint = Color(0xFF0A100D),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = accent.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Toggles
                SettingSwitchRow(
                    title = "Koyu Gece Kokpiti",
                    subtitle = "OLED dostu düşük parlaklıklı sürüş teması",
                    checked = prefs.darkTheme,
                    onCheckedChange = onSetDarkTheme,
                    testTag = "dark_theme_switch"
                )
                SettingSwitchRow(
                    title = "Ekranı Açık Tut",
                    subtitle = "Sürüş sırasında ekran kilitlenmez",
                    checked = prefs.keepScreenOn,
                    onCheckedChange = onSetKeepScreenOn,
                    testTag = "keep_screen_on_switch"
                )
                SettingSwitchRow(
                    title = "Demo / Simülasyon Modu",
                    subtitle = "Göstergeleri test etmek için güvenli simülasyon",
                    checked = uiState.telemetry.isDemoMode,
                    onCheckedChange = { onDemoToggle() },
                    testTag = "settings_demo_switch"
                )

                // Speed unit picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Hız Birimi",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpeedUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = prefs.speedUnit == unit,
                                onClick = { onSelectSpeedUnit(unit) },
                                label = { Text(unit.symbol) }
                            )
                        }
                    }
                }
            }
        }

        // Maintenance Reminders Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Build, contentDescription = null, tint = primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Bakım & Muayene Takibi",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Button(
                onClick = { showAddMaintenanceDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("add_maintenance_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ekle", style = MaterialTheme.typography.labelLarge)
            }
        }

        uiState.maintenanceItems.forEach { item ->
            MaintenanceCard(
                item = item,
                currentOdometerKm = prefs.odometerKm,
                onToggleDone = { onToggleMaintenanceDone(item.id) },
                onDelete = { onDeleteMaintenance(item.id) }
            )
        }

        // Safety Disclaimer
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Güvenlik Notu: Sürüş güvenliğiniz için ayarları ve bakım girişlerini araç park halindeyken yapınız. Hız verileri cihaz GPS sensöründen alınır; aracınızın resmi hız göstergesini esas alınız.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(10.dp))
    }

    if (showOdometerDialog) {
        EditOdometerDialog(
            currentKm = prefs.odometerKm,
            onDismiss = { showOdometerDialog = false },
            onSave = { newKm ->
                onUpdateOdometer(newKm)
                showOdometerDialog = false
            }
        )
    }

    if (showAddMaintenanceDialog) {
        AddMaintenanceDialog(
            suggestedDueKm = prefs.odometerKm + 10000,
            onDismiss = { showAddMaintenanceDialog = false },
            onAdd = { title, cat, km, note ->
                onAddMaintenance(title, cat, km, note)
                showAddMaintenanceDialog = false
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun MaintenanceCard(
    item: MaintenanceItem,
    currentOdometerKm: Int,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit
) {
    val remainingKm = item.nextDueKm - currentOdometerKm
    val (statusColor, statusText) = when {
        item.completed -> StatusSafeGreen to "Tamamlandı"
        remainingKm <= 0 -> StatusDangerRed to "${-remainingKm} km gecikti"
        remainingKm <= 3000 -> StatusWarningAmber to "$remainingKm km kaldı"
        else -> StatusSafeGreen to "$remainingKm km kaldı"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (!item.completed && remainingKm <= 3000) statusColor.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleDone) {
                Icon(
                    imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (item.completed) "Tamamlandı olarak işaretli" else "Tamamlandı işaretle",
                    tint = if (item.completed) StatusSafeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${String.format(Locale("tr", "TR"), "%,d", item.nextDueKm)} km",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "•  $statusText",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }
                if (item.note.isNotBlank()) {
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Bakım kaydını sil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EditOdometerDialog(
    currentKm: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var text by remember { mutableStateOf(currentKm.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Toplam KM Güncelle") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { value -> text = value.filter { it.isDigit() }.take(6) },
                label = { Text("Güncel Kilometre") },
                suffix = { Text("km") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("odometer_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = text.toIntOrNull() ?: currentKm
                    onSave(parsed)
                },
                modifier = Modifier.testTag("odometer_save_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}

@Composable
private fun AddMaintenanceDialog(
    suggestedDueKm: Int,
    onDismiss: () -> Unit,
    onAdd: (title: String, category: String, nextDueKm: Int, note: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Periyodik") }
    var dueKmText by remember { mutableStateOf(suggestedDueKm.toString()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Bakım Hatırlatıcı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("İşlem Adı (örn. Buji Değişimi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("maintenance_title_input")
                )
                OutlinedTextField(
                    value = dueKmText,
                    onValueChange = { dueKmText = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Hedef Kilometre") },
                    suffix = { Text("km") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Not (isteğe bağlı)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val due = dueKmText.toIntOrNull() ?: suggestedDueKm
                    onAdd(title, category, due, note)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("maintenance_save_button")
            ) {
                Text("Ekle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}
