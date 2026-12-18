package com.example.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupPayload
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreSheet(
  onDismiss: () -> Unit,
  onBuildJsonBackup: suspend () -> String,
  onBuildCsvExport: suspend () -> String,
  onRestoreBackup: (BackupPayload) -> Unit,
  onShowMessage: (Int, List<Any>) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var pendingRestorePayload by remember { mutableStateOf<BackupPayload?>(null) }

  val exportJsonLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        scope.launch {
          runCatching {
            val content = onBuildJsonBackup()
            withContext(Dispatchers.IO) {
              context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
              } ?: error("Cannot open output stream")
            }
          }.onSuccess {
            onShowMessage(R.string.msg_export_success, emptyList())
            onDismiss()
          }.onFailure { err ->
            onShowMessage(R.string.msg_backup_error, listOf(err.localizedMessage ?: ""))
          }
        }
      }
    }

  val exportCsvLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
      if (uri != null) {
        scope.launch {
          runCatching {
            val content = onBuildCsvExport()
            withContext(Dispatchers.IO) {
              context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
              } ?: error("Cannot open output stream")
            }
          }.onSuccess {
            onShowMessage(R.string.msg_export_success, emptyList())
            onDismiss()
          }.onFailure { err ->
            onShowMessage(R.string.msg_backup_error, listOf(err.localizedMessage ?: ""))
          }
        }
      }
    }

  val restoreJsonLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        scope.launch {
          runCatching {
            val raw =
              withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                  it.readText()
                } ?: error("Cannot read file")
              }
            BackupManager.parseBackupJson(raw)
          }.onSuccess { payload ->
            pendingRestorePayload = payload
          }.onFailure {
            onShowMessage(R.string.msg_invalid_backup_file, emptyList())
          }
        }
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.backup_title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.backup_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(4.dp))

      BackupOptionCard(
        icon = Icons.Outlined.Download,
        title = stringResource(R.string.backup_export_json),
        description = stringResource(R.string.backup_export_json_desc),
        onClick = {
          exportJsonLauncher.launch("amanah_invest_backup_${Formatters.formatFileTimestamp()}.json")
        },
        modifier = Modifier.testTag("export_json_btn"),
      )

      BackupOptionCard(
        icon = Icons.Outlined.UploadFile,
        title = stringResource(R.string.backup_restore_json),
        description = stringResource(R.string.backup_restore_json_desc),
        onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
        modifier = Modifier.testTag("restore_json_btn"),
      )

      BackupOptionCard(
        icon = Icons.Outlined.TableChart,
        title = stringResource(R.string.backup_export_csv),
        description = stringResource(R.string.backup_export_csv_desc),
        onClick = {
          exportCsvLauncher.launch("amanah_invest_history_${Formatters.formatFileTimestamp()}.csv")
        },
        modifier = Modifier.testTag("export_csv_btn"),
      )
    }
  }

  pendingRestorePayload?.let { payload ->
    AlertDialog(
      onDismissRequest = { pendingRestorePayload = null },
      title = { Text(stringResource(R.string.confirm_restore_title)) },
      text = {
        Text(
          stringResource(
            R.string.confirm_restore_msg,
            payload.investments.size,
            payload.transactions.size,
          )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            pendingRestorePayload = null
            onRestoreBackup(payload)
            onDismiss()
          }
        ) {
          Text(stringResource(R.string.btn_restore))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingRestorePayload = null }) {
          Text(stringResource(R.string.btn_cancel))
        }
      },
    )
  }
}

@Composable
private fun BackupOptionCard(
  icon: ImageVector,
  title: String,
  description: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(28.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
