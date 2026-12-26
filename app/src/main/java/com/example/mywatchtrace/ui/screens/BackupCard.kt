package com.example.mywatchtrace.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mywatchtrace.ui.WatchViewModel
import java.time.LocalDate
import com.example.mywatchtrace.ui.theme.cardBorder
import com.example.mywatchtrace.ui.theme.cardContainerColor

@Composable
fun BackupCard(viewModel: WatchViewModel) {
    val state by viewModel.backupState.collectAsState()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> if (uri != null) viewModel.exportBackup(uri) }

    // Bazı dosya yöneticileri zip türünü farklı bildirdiği için tüm dosyalar gösterilir; içerik ayrıca doğrulanır.
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) viewModel.inspectBackup(uri) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor()),
        border = cardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(
                    text = "Yedekleme",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Saatlerinizi, takvim kayıtlarınızı, fotoğraflarınızı ve ayarlarınızı tek bir dosyaya kaydedin. Telefon kaybına karşı dosyayı Drive gibi telefon dışında bir yerde saklayın.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { exportLauncher.launch("WatchTrace-yedek-${LocalDate.now()}.zip") },
                    enabled = !state.busy,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("Yedek Al") }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                    enabled = !state.busy,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("Geri Yükle") }
            }
        }
    }

    state.pending?.let { pending ->
        val db = pending.content.database
        AlertDialog(
            onDismissRequest = viewModel::cancelRestore,
            title = { Text("Yedek geri yüklensin mi?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Yedek tarihi: ${pending.content.createdAt}\n" +
                        "${db.watches.size} saat, ${db.wearLogs.size} kullanım kaydı, ${db.accuracyLogs.size} sapma ölçümü\n\n" +
                        "Uygulamadaki mevcut kayıtların yerine bu yedek geçecek. Yedek tarihinden sonra eklediğiniz kayıtlar silinir."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmRestore) { Text("Geri Yükle", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelRestore) { Text("Vazgeç") }
            }
        )
    }

    state.message?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::clearBackupMessage,
            title = { Text("Yedekleme", fontWeight = FontWeight.Bold) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = viewModel::clearBackupMessage) { Text("Tamam") } }
        )
    }
}
