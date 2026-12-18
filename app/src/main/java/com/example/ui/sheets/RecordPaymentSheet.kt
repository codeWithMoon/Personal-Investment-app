package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.domain.FinancialCalculator
import com.example.domain.InvestmentSummary
import com.example.ui.components.DatePickerField
import com.example.ui.components.localizedLabel
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.Formatters
import kotlin.math.abs

private val SEPARATE_TYPES =
  listOf(
    TransactionType.CAPITAL_RETURNED,
    TransactionType.PROFIT_RECEIVED,
    TransactionType.LOSS,
    TransactionType.EXPENSE,
    TransactionType.ADDITIONAL_INVESTMENT,
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordPaymentSheet(
  investments: List<InvestmentSummary>,
  initialInvestmentId: Long?,
  existingTransaction: TransactionEntity? = null,
  onDismiss: () -> Unit,
  onSaveSeparate: (
    investmentId: Long,
    transactionType: TransactionType,
    amount: Double,
    date: Long,
    notes: String,
  ) -> Unit,
  onSaveCombined: (
    investmentId: Long,
    totalAmount: Double,
    capitalPortion: Double,
    profitPortion: Double,
    date: Long,
    notes: String,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedId by remember(initialInvestmentId, existingTransaction, investments) {
    mutableStateOf(
      existingTransaction?.investmentId?.takeIf { id -> investments.any { it.investment.id == id } }
        ?: initialInvestmentId?.takeIf { id -> investments.any { it.investment.id == id } }
        ?: investments.firstOrNull()?.investment?.id
    )
  }
  val selectedSummary = investments.firstOrNull { it.investment.id == selectedId }

  var dropdownExpanded by remember { mutableStateOf(false) }
  var paymentMethod by remember(existingTransaction) {
    mutableStateOf(existingTransaction?.paymentMethod ?: PaymentMethod.SEPARATE)
  }
  var separateType by remember(existingTransaction) {
    mutableStateOf(
      existingTransaction?.transactionType?.takeIf { it != TransactionType.COMBINED_PAYMENT }
        ?: TransactionType.CAPITAL_RETURNED
    )
  }
  var separateAmountText by remember(existingTransaction) {
    mutableStateOf(
      if (existingTransaction != null && existingTransaction.paymentMethod == PaymentMethod.SEPARATE) {
        Formatters.formatPlainNumber(existingTransaction.amount)
      } else {
        ""
      }
    )
  }

  // Combined payment fields
  var totalReceivedText by remember(existingTransaction) {
    mutableStateOf(
      if (existingTransaction != null && existingTransaction.paymentMethod == PaymentMethod.COMBINED) {
        Formatters.formatPlainNumber(existingTransaction.amount)
      } else {
        ""
      }
    )
  }
  var isTotalManuallyEdited by remember(existingTransaction) { mutableStateOf(false) }
  var capitalPortionText by remember(existingTransaction) {
    mutableStateOf(
      if (existingTransaction != null && existingTransaction.paymentMethod == PaymentMethod.COMBINED) {
        Formatters.formatPlainNumber(existingTransaction.capitalReturned)
      } else {
        ""
      }
    )
  }
  var profitPortionText by remember(existingTransaction) {
    mutableStateOf(
      if (existingTransaction != null && existingTransaction.paymentMethod == PaymentMethod.COMBINED) {
        Formatters.formatPlainNumber(existingTransaction.profitReceived)
      } else {
        ""
      }
    )
  }

  var dateMillis by remember(existingTransaction) {
    mutableLongStateOf(existingTransaction?.date ?: System.currentTimeMillis())
  }
  var notes by remember(existingTransaction) {
    mutableStateOf(existingTransaction?.notes ?: "")
  }
  var allowExceedRemaining by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  fun syncCombinedTotalIfAuto(capText: String, profText: String) {
    if (!isTotalManuallyEdited) {
      val cap = capText.trim().toDoubleOrNull() ?: 0.0
      val prof = profText.trim().toDoubleOrNull() ?: 0.0
      val sum = FinancialCalculator.roundCurrency(cap + prof)
      totalReceivedText = if (sum > 0.0 || capText.isNotBlank() || profText.isNotBlank()) {
        Formatters.formatPlainNumber(sum)
      } else {
        ""
      }
    }
  }

  val capValue = capitalPortionText.trim().toDoubleOrNull() ?: 0.0
  val profValue = profitPortionText.trim().toDoubleOrNull() ?: 0.0
  val portionSum = FinancialCalculator.roundCurrency(capValue + profValue)

  val capitalBeingReturned =
    when (paymentMethod) {
      PaymentMethod.SEPARATE ->
        if (separateType == TransactionType.CAPITAL_RETURNED) {
          separateAmountText.trim().toDoubleOrNull() ?: 0.0
        } else 0.0
      PaymentMethod.COMBINED -> capValue
    }

  val priorCapitalReturnedFromThisTx =
    if (existingTransaction != null && existingTransaction.investmentId == selectedId) {
      when (existingTransaction.paymentMethod) {
        PaymentMethod.COMBINED -> existingTransaction.capitalReturned
        PaymentMethod.SEPARATE ->
          if (existingTransaction.transactionType == TransactionType.CAPITAL_RETURNED) {
            existingTransaction.amount
          } else 0.0
      }
    } else 0.0

  val remainingCapital =
    FinancialCalculator.roundCurrency(
      (selectedSummary?.remainingCapital ?: 0.0) + priorCapitalReturnedFromThisTx
    )
  val exceedsRemaining =
    selectedSummary != null &&
      capitalBeingReturned > 0.0 &&
      capitalBeingReturned > remainingCapital + 0.005

  // Resolve localized error strings cleanly during composition for validation checks
  val msgNoInv = stringResource(R.string.error_no_investment_selected)
  val msgPositive = stringResource(R.string.error_amount_positive)
  val msgNegativePortion = stringResource(R.string.error_negative_portion)
  val msgCombinedTotalZero = stringResource(R.string.error_combined_total_zero)
  val msgCombinedMismatch =
    stringResource(
      R.string.error_combined_mismatch,
      Formatters.formatPkr(portionSum),
      Formatters.formatPkr(totalReceivedText.trim().toDoubleOrNull() ?: 0.0),
    )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .imePadding()
          .padding(bottom = 20.dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
      Text(
        text =
          stringResource(
            if (existingTransaction == null) R.string.title_record_payment
            else R.string.title_edit_payment
          ),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Investment Selector Dropdown
      ExposedDropdownMenuBox(
        expanded = dropdownExpanded,
        onExpandedChange = { dropdownExpanded = !dropdownExpanded },
      ) {
        OutlinedTextField(
          value = selectedSummary?.investment?.name ?: "",
          onValueChange = {},
          readOnly = true,
          label = { Text(stringResource(R.string.label_select_investment)) },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
          modifier =
            Modifier.fillMaxWidth()
              .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
              .testTag("payment_investment_dropdown"),
        )
        ExposedDropdownMenu(
          expanded = dropdownExpanded,
          onDismissRequest = { dropdownExpanded = false },
        ) {
          investments.forEach { item ->
            DropdownMenuItem(
              text = {
                Text("${item.investment.name} (${Formatters.formatPkr(item.remainingCapital)})")
              },
              onClick = {
                selectedId = item.investment.id
                allowExceedRemaining = false
                dropdownExpanded = false
                errorText = null
              },
            )
          }
        }
      }

      selectedSummary?.let { summary ->
        Text(
          text =
            stringResource(
              R.string.label_remaining_capital_hint,
              Formatters.formatPkr(summary.remainingCapital),
            ),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      // Payment Method Selector (Separate vs Combined)
      Text(
        text = stringResource(R.string.label_payment_method),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = paymentMethod == PaymentMethod.SEPARATE,
          onClick = {
            paymentMethod = PaymentMethod.SEPARATE
            errorText = null
          },
          label = { Text(stringResource(R.string.method_separate)) },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("method_separate_chip"),
        )
        FilterChip(
          selected = paymentMethod == PaymentMethod.COMBINED,
          onClick = {
            paymentMethod = PaymentMethod.COMBINED
            errorText = null
          },
          label = { Text(stringResource(R.string.method_combined)) },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("method_combined_chip"),
        )
      }

      if (paymentMethod == PaymentMethod.SEPARATE) {
        Text(
          text = stringResource(R.string.label_transaction_type),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          SEPARATE_TYPES.forEach { type ->
            FilterChip(
              selected = separateType == type,
              onClick = {
                separateType = type
                allowExceedRemaining = false
                errorText = null
              },
              label = { Text(type.localizedLabel()) },
              modifier = Modifier.heightIn(min = 48.dp).testTag("tx_type_chip_${type.name}"),
            )
          }
        }

        OutlinedTextField(
          value = separateAmountText,
          onValueChange = {
            separateAmountText = it
            errorText = null
          },
          label = { Text(stringResource(R.string.field_amount_pkr)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("input_payment_amount"),
        )
      } else {
        // Method B: Combined Payment
        OutlinedTextField(
          value = capitalPortionText,
          onValueChange = {
            capitalPortionText = it
            errorText = null
            syncCombinedTotalIfAuto(it, profitPortionText)
          },
          label = { Text(stringResource(R.string.field_capital_portion)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("input_combined_capital"),
        )

        OutlinedTextField(
          value = profitPortionText,
          onValueChange = {
            profitPortionText = it
            errorText = null
            syncCombinedTotalIfAuto(capitalPortionText, it)
          },
          label = { Text(stringResource(R.string.field_profit_portion)) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("input_combined_profit"),
        )

        OutlinedTextField(
          value = totalReceivedText,
          onValueChange = {
            totalReceivedText = it
            isTotalManuallyEdited = it.isNotBlank()
            errorText = null
          },
          label = { Text(stringResource(R.string.field_total_received)) },
          supportingText = {
            if (!isTotalManuallyEdited) {
              Text(stringResource(R.string.hint_auto_calculated_total))
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("input_combined_total"),
        )

        if (isTotalManuallyEdited) {
          val manualTotal = totalReceivedText.trim().toDoubleOrNull() ?: 0.0
          if (abs(portionSum - manualTotal) >= 0.01) {
            TextButton(
              onClick = {
                isTotalManuallyEdited = false
                totalReceivedText = Formatters.formatPlainNumber(portionSum)
                errorText = null
              }
            ) {
              Text(
                stringResource(
                  R.string.action_sync_total,
                  Formatters.formatPkr(portionSum),
                )
              )
            }
          }
        }
      }

      if (exceedsRemaining) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = WarningAmberContainer,
          border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
              text =
                stringResource(
                  R.string.warning_capital_exceeds_remaining,
                  Formatters.formatPkr(capitalBeingReturned),
                  Formatters.formatPkr(remainingCapital),
                ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(top = 6.dp),
            ) {
              Checkbox(
                checked = allowExceedRemaining,
                onCheckedChange = { allowExceedRemaining = it },
                modifier = Modifier.testTag("override_exceed_capital_checkbox"),
              )
              Text(
                text = stringResource(R.string.override_exceed_capital_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      DatePickerField(
        label = stringResource(R.string.field_date),
        selectedDateMillis = dateMillis,
        onDateSelected = { dateMillis = it },
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text(stringResource(R.string.field_notes_optional)) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("input_payment_notes"),
      )

      errorText?.let { msg ->
        Text(
          text = msg,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
          modifier = Modifier.testTag("payment_form_error"),
        )
      }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).heightIn(min = 50.dp),
          shape = MaterialTheme.shapes.medium,
        ) {
          Text(stringResource(R.string.btn_cancel))
        }
        Button(
          onClick = {
            val invId = selectedId
            if (invId == null) {
              errorText = msgNoInv
              return@Button
            }
            if (exceedsRemaining && !allowExceedRemaining) {
              return@Button
            }

            if (paymentMethod == PaymentMethod.SEPARATE) {
              val amount = separateAmountText.trim().toDoubleOrNull()
              if (amount == null || amount <= 0.0) {
                errorText = msgPositive
                return@Button
              }
              onSaveSeparate(invId, separateType, amount, dateMillis, notes.trim())
            } else {
              val capRaw = capitalPortionText.trim()
              val profRaw = profitPortionText.trim()
              val totalRaw = totalReceivedText.trim()

              val capParsed = if (capRaw.isEmpty()) 0.0 else capRaw.toDoubleOrNull()
              val profParsed = if (profRaw.isEmpty()) 0.0 else profRaw.toDoubleOrNull()
              val totalParsed = totalRaw.toDoubleOrNull()

              if (capParsed == null || profParsed == null || capParsed < 0.0 || profParsed < 0.0) {
                errorText = msgNegativePortion
                return@Button
              }
              if (totalParsed == null || totalParsed <= 0.0) {
                errorText = msgCombinedTotalZero
                return@Button
              }
              if (abs((capParsed + profParsed) - totalParsed) >= 0.01) {
                errorText = msgCombinedMismatch
                return@Button
              }
              onSaveCombined(invId, totalParsed, capParsed, profParsed, dateMillis, notes.trim())
            }
          },
          enabled = !exceedsRemaining || allowExceedRemaining,
          modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("save_payment_button"),
          shape = MaterialTheme.shapes.medium,
        ) {
          Text(
            stringResource(
              if (existingTransaction == null) R.string.btn_save else R.string.btn_update
            )
          )
        }
      }
    }
  }
}
