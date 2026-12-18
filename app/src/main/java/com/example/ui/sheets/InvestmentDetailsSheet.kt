package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.domain.InvestmentSummary
import com.example.ui.components.categoryIcon
import com.example.ui.components.localizedLabel
import com.example.ui.theme.CapitalBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ProfitGreen
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentDetailsSheet(
  summary: InvestmentSummary,
  onDismiss: () -> Unit,
  onEditInvestment: () -> Unit,
  onDeleteInvestment: () -> Unit,
  onRecordPaymentForInvestment: () -> Unit,
  onEditTransaction: (TransactionEntity) -> Unit,
  onDeleteTransaction: (Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showDeleteInvestmentDialog by remember { mutableStateOf(false) }
  var txToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

  val investment = summary.investment

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header row with title, category, edit & delete buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = categoryIcon(investment.category),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = investment.name,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = investment.category.localizedLabel(),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onEditInvestment,
            modifier = Modifier.testTag("edit_investment_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = stringResource(R.string.btn_edit),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = { showDeleteInvestmentDialog = true },
            modifier = Modifier.testTag("delete_investment_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.btn_delete),
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      // Quick Record Payment CTA for this investment
      FilledTonalButton(
        onClick = onRecordPaymentForInvestment,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("detail_record_payment_btn"),
        shape = MaterialTheme.shapes.medium,
      ) {
        Icon(
          imageVector = Icons.Rounded.Payments,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.action_record_payment).removePrefix("+ "))
      }

      // Financial Breakdown Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DetailRow(
            label = stringResource(R.string.detail_initial_capital),
            value = Formatters.formatPkr(summary.initialAmount),
          )
          DetailRow(
            label = stringResource(R.string.detail_additional_capital),
            value = Formatters.formatPkr(summary.additionalInvestment),
          )
          DetailRow(
            label = stringResource(R.string.detail_total_contributed),
            value = Formatters.formatPkr(summary.totalCapitalContributed),
            bold = true,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          DetailRow(
            label = stringResource(R.string.detail_capital_returned),
            value = Formatters.formatPkr(summary.capitalReturned),
            valueColor = MaterialTheme.colorScheme.secondary,
          )
          DetailRow(
            label = stringResource(R.string.detail_remaining_capital),
            value = Formatters.formatPkr(summary.remainingCapital),
            valueColor = CapitalBlue,
            bold = true,
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          DetailRow(
            label = stringResource(R.string.detail_profit_received),
            value = Formatters.formatPkr(summary.totalProfitReceived),
            valueColor = ProfitGreen,
          )
          DetailRow(
            label = stringResource(R.string.detail_recorded_losses),
            value = Formatters.formatPkr(summary.recordedLosses),
            valueColor = if (summary.recordedLosses > 0) ErrorRed else MaterialTheme.colorScheme.onSurface,
          )
          DetailRow(
            label = stringResource(R.string.detail_recorded_expenses),
            value = Formatters.formatPkr(summary.recordedExpenses),
            valueColor = if (summary.recordedExpenses > 0) ErrorRed else MaterialTheme.colorScheme.onSurface,
          )
          DetailRow(
            label = stringResource(R.string.detail_net_profit),
            value = Formatters.formatPkr(summary.netProfit),
            valueColor = if (summary.netProfit >= 0.0) ProfitGreen else ErrorRed,
            bold = true,
          )
        }
      }

      // Investment Metadata (if phone, expected %, notes exist)
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          DetailRow(
            label = stringResource(R.string.detail_date),
            value = Formatters.formatDate(investment.investmentDate),
          )
          if (investment.phone.isNotBlank()) {
            DetailRow(
              label = stringResource(R.string.detail_phone),
              value = "\u2066${investment.phone}\u2069",
            )
          }
          if (investment.expectedProfitPercentage != null) {
            DetailRow(
              label = stringResource(R.string.detail_expected_profit),
              value = "\u2066${Formatters.formatPlainNumber(investment.expectedProfitPercentage)}%\u2069",
            )
          }
          if (investment.notes.isNotBlank()) {
            Text(
              text = stringResource(R.string.detail_notes),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = investment.notes,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // Transaction History Section
      Text(
        text = stringResource(R.string.section_transaction_history),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (summary.transactions.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ) {
          Text(
            text = stringResource(R.string.empty_transactions),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          summary.transactions.forEach { tx ->
            TransactionHistoryRow(
              transaction = tx,
              onEditClick = { onEditTransaction(tx) },
              onDeleteClick = { txToDelete = tx },
            )
          }
        }
      }
    }
  }

  if (showDeleteInvestmentDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteInvestmentDialog = false },
      title = { Text(stringResource(R.string.confirm_delete_investment_title)) },
      text = { Text(stringResource(R.string.confirm_delete_investment_msg, investment.name)) },
      confirmButton = {
        Button(
          onClick = {
            showDeleteInvestmentDialog = false
            onDeleteInvestment()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("confirm_delete_investment_btn"),
        ) {
          Text(stringResource(R.string.btn_delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteInvestmentDialog = false }) {
          Text(stringResource(R.string.btn_cancel))
        }
      },
    )
  }

  txToDelete?.let { tx ->
    AlertDialog(
      onDismissRequest = { txToDelete = null },
      title = { Text(stringResource(R.string.confirm_delete_tx_title)) },
      text = {
        Text(
          stringResource(
            R.string.confirm_delete_tx_msg,
            "${tx.transactionType.localizedLabel()} - ${Formatters.formatPkr(tx.amount)}",
          )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val id = tx.id
            txToDelete = null
            onDeleteTransaction(id)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("confirm_delete_tx_btn"),
        ) {
          Text(stringResource(R.string.btn_delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { txToDelete = null }) { Text(stringResource(R.string.btn_cancel)) }
      },
    )
  }
}

@Composable
private fun DetailRow(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  bold: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
      color =
        if (bold) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f).padding(end = 8.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
      color = valueColor,
    )
  }
}

@Composable
private fun TransactionHistoryRow(
  transaction: TransactionEntity,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  val amountColor =
    when {
      transaction.paymentMethod == PaymentMethod.COMBINED -> MaterialTheme.colorScheme.primary
      transaction.transactionType == TransactionType.PROFIT_RECEIVED -> ProfitGreen
      transaction.transactionType == TransactionType.LOSS ||
        transaction.transactionType == TransactionType.EXPENSE -> ErrorRed
      transaction.transactionType == TransactionType.CAPITAL_RETURNED ->
        MaterialTheme.colorScheme.secondary
      else -> CapitalBlue
    }

  Card(
    modifier = Modifier.fillMaxWidth().testTag("tx_row_${transaction.id}"),
    shape = MaterialTheme.shapes.small,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(
          text = transaction.transactionType.localizedLabel(),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${Formatters.formatDate(transaction.date)}  •  ${transaction.paymentMethod.localizedLabel()}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (transaction.paymentMethod == PaymentMethod.COMBINED) {
          Text(
            text =
              stringResource(
                R.string.tx_combined_breakdown,
                Formatters.formatPkr(transaction.capitalReturned),
                Formatters.formatPkr(transaction.profitReceived),
              ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        if (transaction.notes.isNotBlank()) {
          Text(
            text = transaction.notes,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = Formatters.formatPkr(transaction.amount),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = amountColor,
        )
        IconButton(
          onClick = onEditClick,
          modifier = Modifier.testTag("edit_tx_btn_${transaction.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.btn_edit),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = onDeleteClick,
          modifier = Modifier.testTag("delete_tx_btn_${transaction.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.btn_delete),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
