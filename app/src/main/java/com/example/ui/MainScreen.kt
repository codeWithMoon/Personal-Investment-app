package com.example.ui

import android.content.res.Configuration
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.AppLanguage
import com.example.ui.components.ActionButtonsRow
import com.example.ui.components.DashboardHeader
import com.example.ui.components.EmptyInvestmentsCard
import com.example.ui.components.InvestmentListItem
import com.example.ui.components.SummaryCardsSection
import com.example.ui.sheets.AddEditInvestmentSheet
import com.example.ui.sheets.BackupRestoreSheet
import com.example.ui.sheets.InvestmentDetailsSheet
import com.example.ui.sheets.RecordPaymentSheet
import com.example.ui.theme.AmanahInvestTheme
import java.util.Locale

@Composable
fun AmanahInvestApp(viewModel: MainViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val language = uiState.language

  val locale =
    remember(language) {
      if (language == AppLanguage.URDU) Locale.forLanguageTag("ur") else Locale.ENGLISH
    }
  val baseContext = LocalContext.current
  val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
  val onBackPressedDispatcherOwner = LocalOnBackPressedDispatcherOwner.current
  val localizedContext =
    remember(baseContext, locale) {
      val config =
        Configuration(baseContext.resources.configuration).apply {
          setLocale(locale)
          setLayoutDirection(locale)
        }
      baseContext.createConfigurationContext(config)
    }
  val layoutDirection =
    if (language == AppLanguage.URDU) LayoutDirection.Rtl else LayoutDirection.Ltr

  val providedValues = buildList<ProvidedValue<*>> {
    add(LocalContext provides localizedContext)
    add(LocalConfiguration provides localizedContext.resources.configuration)
    add(LocalResources provides localizedContext.resources)
    add(LocalLayoutDirection provides layoutDirection)
    activityResultRegistryOwner?.let { add(LocalActivityResultRegistryOwner provides it) }
    onBackPressedDispatcherOwner?.let { add(LocalOnBackPressedDispatcherOwner provides it) }
  }

  CompositionLocalProvider(*providedValues.toTypedArray()) {
    AmanahInvestTheme(language = language) {
      DashboardScreen(
        uiState = uiState,
        viewModel = viewModel,
      )
    }
  }
}

@Composable
private fun DashboardScreen(
  uiState: DashboardUiState,
  viewModel: MainViewModel,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(viewModel, context) {
    viewModel.events.collect { event ->
      when (event) {
        is UiEvent.ShowMessage -> {
          val msg =
            if (event.formatArgs.isEmpty()) {
              context.getString(event.messageResId)
            } else {
              context.getString(event.messageResId, *event.formatArgs.toTypedArray())
            }
          snackbarHostState.showSnackbar(msg)
        }
      }
    }
  }

  var showAddInvestmentSheet by remember { mutableStateOf(false) }
  var editingInvestment by remember { mutableStateOf<InvestmentEntity?>(null) }
  var showRecordPaymentSheet by remember { mutableStateOf(false) }
  var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
  var paymentInitialInvestmentId by remember { mutableStateOf<Long?>(null) }
  var showBackupSheet by remember { mutableStateOf(false) }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 860.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item(key = "header") {
          DashboardHeader(
            currentLanguage = uiState.language,
            onLanguageChange = viewModel::setLanguage,
            onOpenBackup = { showBackupSheet = true },
          )
        }

        item(key = "summary_cards") {
          SummaryCardsSection(summary = uiState.portfolioSummary)
        }

        item(key = "action_buttons") {
          ActionButtonsRow(
            hasInvestments = uiState.investments.isNotEmpty(),
            onAddInvestment = {
              editingInvestment = null
              showAddInvestmentSheet = true
            },
            onRecordPayment = {
              if (uiState.investments.isEmpty()) {
                viewModel.emitMessage(R.string.error_no_investment_selected)
              } else {
                editingTransaction = null
                paymentInitialInvestmentId = uiState.investments.firstOrNull()?.investment?.id
                showRecordPaymentSheet = true
              }
            },
          )
        }

        item(key = "section_title") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.section_my_investments),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            if (uiState.investments.isNotEmpty()) {
              Text(
                text =
                  stringResource(
                    R.string.investments_count_format,
                    uiState.investments.size,
                  ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        if (uiState.isLoaded && uiState.investments.isEmpty()) {
          item(key = "empty_state") {
            EmptyInvestmentsCard(
              onAddInvestment = {
                editingInvestment = null
                showAddInvestmentSheet = true
              }
            )
          }
        } else {
          items(
            items = uiState.investments,
            key = { it.investment.id },
          ) { summary ->
            InvestmentListItem(
              summary = summary,
              onClick = { viewModel.selectInvestment(summary.investment.id) },
            )
          }
        }
      }
    }
  }

  // Add / Edit Investment Sheet
  if (showAddInvestmentSheet) {
    AddEditInvestmentSheet(
      existingInvestment = editingInvestment,
      onDismiss = {
        showAddInvestmentSheet = false
        editingInvestment = null
      },
      onSave = { name, category, phone, date, amount, pct, notes ->
        val currentEdit = editingInvestment
        if (currentEdit == null) {
          viewModel.addInvestment(name, category, phone, date, amount, pct, notes)
        } else {
          viewModel.updateInvestment(currentEdit, name, category, phone, date, amount, pct, notes)
        }
        showAddInvestmentSheet = false
        editingInvestment = null
      },
    )
  }

  // Record / Edit Payment Sheet
  if (showRecordPaymentSheet && uiState.investments.isNotEmpty()) {
    RecordPaymentSheet(
      investments = uiState.investments,
      initialInvestmentId = paymentInitialInvestmentId,
      existingTransaction = editingTransaction,
      onDismiss = {
        showRecordPaymentSheet = false
        editingTransaction = null
      },
      onSaveSeparate = { invId, type, amount, date, notes ->
        val currentEdit = editingTransaction
        if (currentEdit == null) {
          viewModel.recordSeparatePayment(invId, type, amount, date, notes)
        } else {
          viewModel.updateSeparatePayment(currentEdit, invId, type, amount, date, notes)
        }
        showRecordPaymentSheet = false
        editingTransaction = null
      },
      onSaveCombined = { invId, total, capital, profit, date, notes ->
        val currentEdit = editingTransaction
        if (currentEdit == null) {
          viewModel.recordCombinedPayment(invId, total, capital, profit, date, notes)
        } else {
          viewModel.updateCombinedPayment(currentEdit, invId, total, capital, profit, date, notes)
        }
        showRecordPaymentSheet = false
        editingTransaction = null
      },
    )
  }

  // Investment Details Sheet
  uiState.selectedInvestmentSummary?.let { selectedSummary ->
    InvestmentDetailsSheet(
      summary = selectedSummary,
      onDismiss = { viewModel.selectInvestment(null) },
      onEditInvestment = {
        editingInvestment = selectedSummary.investment
        showAddInvestmentSheet = true
      },
      onDeleteInvestment = {
        viewModel.deleteInvestment(selectedSummary.investment.id)
      },
      onRecordPaymentForInvestment = {
        editingTransaction = null
        paymentInitialInvestmentId = selectedSummary.investment.id
        showRecordPaymentSheet = true
      },
      onEditTransaction = { tx ->
        editingTransaction = tx
        paymentInitialInvestmentId = tx.investmentId
        showRecordPaymentSheet = true
      },
      onDeleteTransaction = { txId -> viewModel.deleteTransaction(txId) },
    )
  }

  // Backup & Restore Sheet
  if (showBackupSheet) {
    BackupRestoreSheet(
      onDismiss = { showBackupSheet = false },
      onBuildJsonBackup = viewModel::buildJsonBackup,
      onBuildCsvExport = viewModel::buildCsvExport,
      onRestoreBackup = viewModel::restoreBackup,
      onShowMessage = { resId, args -> viewModel.emitMessage(resId, *args.toTypedArray()) },
    )
  }
}
