package com.example.ui.sheets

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.InvestmentEntity
import com.example.data.model.InvestmentCategory
import com.example.ui.components.DatePickerField
import com.example.ui.components.localizedLabel
import com.example.util.Formatters
import com.example.util.InputValidators

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditInvestmentSheet(
  existingInvestment: InvestmentEntity?,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    category: InvestmentCategory,
    phone: String,
    investmentDate: Long,
    initialAmount: Double,
    expectedProfitPercentage: Double?,
    notes: String,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var name by remember(existingInvestment) { mutableStateOf(existingInvestment?.name ?: "") }
  var category by remember(existingInvestment) {
    mutableStateOf(existingInvestment?.category ?: InvestmentCategory.PERSON)
  }
  var phone by remember(existingInvestment) { mutableStateOf(existingInvestment?.phone ?: "") }
  var investmentDate by remember(existingInvestment) {
    mutableLongStateOf(existingInvestment?.investmentDate ?: System.currentTimeMillis())
  }
  var amountText by remember(existingInvestment) {
    mutableStateOf(existingInvestment?.let { Formatters.formatPlainNumber(it.initialAmount) } ?: "")
  }
  var expectedPctText by remember(existingInvestment) {
    mutableStateOf(
      existingInvestment?.expectedProfitPercentage?.let { Formatters.formatPlainNumber(it) } ?: ""
    )
  }
  var notes by remember(existingInvestment) { mutableStateOf(existingInvestment?.notes ?: "") }
  var errorResId by remember { mutableStateOf<Int?>(null) }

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
              if (existingInvestment == null) R.string.title_add_investment
              else R.string.title_edit_investment
            ),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            errorResId = null
          },
          label = { Text(stringResource(R.string.field_investment_name)) },
          isError = errorResId == R.string.error_name_required,
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_investment_name"),
        )

        Text(
          text = stringResource(R.string.category_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          InvestmentCategory.entries.forEach { item ->
            FilterChip(
              selected = category == item,
              onClick = { category = item },
              label = { Text(item.localizedLabel()) },
              modifier = Modifier.heightIn(min = 48.dp).testTag("category_chip_${item.name}"),
            )
          }
        }

        OutlinedTextField(
          value = amountText,
          onValueChange = {
            amountText = it
            errorResId = null
          },
          label = { Text(stringResource(R.string.field_initial_amount)) },
          isError = errorResId == R.string.error_amount_positive,
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("input_initial_amount"),
        )

        DatePickerField(
          label = stringResource(R.string.field_investment_date),
          selectedDateMillis = investmentDate,
          onDateSelected = { investmentDate = it },
        )

        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            errorResId = null
          },
          label = { Text(stringResource(R.string.field_phone_optional)) },
          isError = errorResId == R.string.error_phone_invalid,
          supportingText =
            if (errorResId == R.string.error_phone_invalid) {
              { Text(stringResource(R.string.error_phone_invalid)) }
            } else {
              null
            },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth().testTag("input_phone"),
        )

        OutlinedTextField(
          value = expectedPctText,
          onValueChange = {
            expectedPctText = it
            errorResId = null
          },
          label = { Text(stringResource(R.string.field_expected_profit_pct)) },
          isError = errorResId == R.string.error_expected_pct_invalid,
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("input_expected_pct"),
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text(stringResource(R.string.field_notes_optional)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("input_investment_notes"),
        )

        errorResId?.let { resId ->
          Text(
            text = stringResource(resId),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("investment_form_error"),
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
            val trimmedName = name.trim()
            val parsedAmount = amountText.trim().toDoubleOrNull()
            val trimmedPhone = phone.trim()
            val trimmedPct = expectedPctText.trim()
            val parsedPct = if (trimmedPct.isEmpty()) null else trimmedPct.toDoubleOrNull()

            when {
              trimmedName.isEmpty() -> errorResId = R.string.error_name_required
              parsedAmount == null || parsedAmount <= 0.0 ->
                errorResId = R.string.error_amount_positive
              !InputValidators.isValidOptionalPhone(trimmedPhone) ->
                errorResId = R.string.error_phone_invalid
              trimmedPct.isNotEmpty() &&
                (parsedPct == null || parsedPct < 0.0 || parsedPct > 100.0) ->
                errorResId = R.string.error_expected_pct_invalid
              else -> {
                onSave(
                  trimmedName,
                  category,
                  trimmedPhone,
                  investmentDate,
                  parsedAmount,
                  parsedPct,
                  notes.trim(),
                )
              }
            }
          },
          modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("save_investment_button"),
          shape = MaterialTheme.shapes.medium,
        ) {
          Text(
            stringResource(
              if (existingInvestment == null) R.string.btn_save else R.string.btn_update
            )
          )
        }
      }
    }
  }
}
