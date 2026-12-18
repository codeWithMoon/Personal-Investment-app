package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupPayload
import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.InvestmentCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.InvestmentRepository
import com.example.domain.FinancialCalculator
import com.example.domain.InvestmentSummary
import com.example.domain.PortfolioSummary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
  val language: AppLanguage = AppLanguage.URDU,
  val portfolioSummary: PortfolioSummary = PortfolioSummary(),
  val investments: List<InvestmentSummary> = emptyList(),
  val selectedInvestmentId: Long? = null,
  val isLoaded: Boolean = false,
) {
  val selectedInvestmentSummary: InvestmentSummary?
    get() = investments.firstOrNull { it.investment.id == selectedInvestmentId }
}

sealed interface UiEvent {
  data class ShowMessage(val messageResId: Int, val formatArgs: List<Any> = emptyList()) : UiEvent
}

class MainViewModel(
  private val repository: InvestmentRepository,
  private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

  private val selectedInvestmentId = MutableStateFlow<Long?>(null)
  private val optimisticLanguage = MutableStateFlow<AppLanguage?>(null)
  private val _events = MutableSharedFlow<UiEvent>()
  val events: SharedFlow<UiEvent> = _events.asSharedFlow()

  val uiState: StateFlow<DashboardUiState> =
    combine(
        preferencesRepository.languageFlow,
        optimisticLanguage,
        repository.investmentSummaries,
        selectedInvestmentId,
      ) { persistedLang, overrideLang, summaries, selectedId ->
        DashboardUiState(
          language = overrideLang ?: persistedLang,
          portfolioSummary = FinancialCalculator.calculatePortfolioSummary(summaries),
          investments = summaries,
          selectedInvestmentId = selectedId,
          isLoaded = true,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(),
      )

  fun setLanguage(language: AppLanguage) {
    optimisticLanguage.value = language
    viewModelScope.launch { preferencesRepository.setLanguage(language) }
  }

  fun selectInvestment(investmentId: Long?) {
    selectedInvestmentId.value = investmentId
  }

  fun addInvestment(
    name: String,
    category: InvestmentCategory,
    phone: String,
    investmentDate: Long,
    initialAmount: Double,
    expectedProfitPercentage: Double?,
    notes: String,
  ) {
    viewModelScope.launch {
      repository.addInvestment(
        InvestmentEntity(
          name = name.trim(),
          category = category,
          phone = phone.trim(),
          investmentDate = investmentDate,
          initialAmount = FinancialCalculator.roundCurrency(initialAmount),
          expectedProfitPercentage = expectedProfitPercentage,
          notes = notes.trim(),
        )
      )
      _events.emit(UiEvent.ShowMessage(R.string.msg_investment_saved))
    }
  }

  fun updateInvestment(
    existing: InvestmentEntity,
    name: String,
    category: InvestmentCategory,
    phone: String,
    investmentDate: Long,
    initialAmount: Double,
    expectedProfitPercentage: Double?,
    notes: String,
  ) {
    viewModelScope.launch {
      repository.updateInvestment(
        existing.copy(
          name = name.trim(),
          category = category,
          phone = phone.trim(),
          investmentDate = investmentDate,
          initialAmount = FinancialCalculator.roundCurrency(initialAmount),
          expectedProfitPercentage = expectedProfitPercentage,
          notes = notes.trim(),
        )
      )
      _events.emit(UiEvent.ShowMessage(R.string.msg_investment_updated))
    }
  }

  fun deleteInvestment(investmentId: Long) {
    viewModelScope.launch {
      repository.deleteInvestment(investmentId)
      if (selectedInvestmentId.value == investmentId) {
        selectedInvestmentId.value = null
      }
      _events.emit(UiEvent.ShowMessage(R.string.msg_investment_deleted))
    }
  }

  fun recordSeparatePayment(
    investmentId: Long,
    transactionType: TransactionType,
    amount: Double,
    date: Long,
    notes: String,
  ) {
    val roundedAmount = FinancialCalculator.roundCurrency(amount)
    val capitalPortion =
      if (transactionType == TransactionType.CAPITAL_RETURNED) roundedAmount else 0.0
    val profitPortion =
      if (transactionType == TransactionType.PROFIT_RECEIVED) roundedAmount else 0.0

    viewModelScope.launch {
      repository.addTransaction(
        TransactionEntity(
          investmentId = investmentId,
          transactionType = transactionType,
          amount = roundedAmount,
          capitalReturned = capitalPortion,
          profitReceived = profitPortion,
          paymentMethod = PaymentMethod.SEPARATE,
          date = date,
          notes = notes.trim(),
        )
      )
      _events.emit(UiEvent.ShowMessage(R.string.msg_payment_recorded))
    }
  }

  fun recordCombinedPayment(
    investmentId: Long,
    totalAmount: Double,
    capitalPortion: Double,
    profitPortion: Double,
    date: Long,
    notes: String,
  ) {
    viewModelScope.launch {
      repository.addTransaction(
        TransactionEntity(
          investmentId = investmentId,
          transactionType = TransactionType.COMBINED_PAYMENT,
          amount = FinancialCalculator.roundCurrency(totalAmount),
          capitalReturned = FinancialCalculator.roundCurrency(capitalPortion),
          profitReceived = FinancialCalculator.roundCurrency(profitPortion),
          paymentMethod = PaymentMethod.COMBINED,
          date = date,
          notes = notes.trim(),
        )
      )
      _events.emit(UiEvent.ShowMessage(R.string.msg_payment_recorded))
    }
  }

  fun updateSeparatePayment(
    existing: TransactionEntity,
    investmentId: Long,
    transactionType: TransactionType,
    amount: Double,
    date: Long,
    notes: String,
  ) {
    val roundedAmount = FinancialCalculator.roundCurrency(amount)
    val capitalPortion =
      if (transactionType == TransactionType.CAPITAL_RETURNED) roundedAmount else 0.0
    val profitPortion =
      if (transactionType == TransactionType.PROFIT_RECEIVED) roundedAmount else 0.0

    viewModelScope.launch {
      repository.updateTransaction(
        existing.copy(
          investmentId = investmentId,
          transactionType = transactionType,
          amount = roundedAmount,
          capitalReturned = capitalPortion,
          profitReceived = profitPortion,
          paymentMethod = PaymentMethod.SEPARATE,
          date = date,
          notes = notes.trim(),
        )
      )
      _events.emit(UiEvent.ShowMessage(R.string.msg_tx_updated))
    }
  }

  fun updateCombinedPayment(
    existing: TransactionEntity,
    investmentId: Long,
    totalAmount: Double,
    capitalPortion: Double,
    profitPortion: Double,
    date: Long,
    notes: String,
  ) {
    viewModelScope.launch {
      repository.updateTransaction(
        existing.copy(
          investmentId = investmentId,
          transactionType = TransactionType.COMBINED_PAYMENT,
          amount = FinancialCalculator.roundCurrency(totalAmount),
          capitalReturned = FinancialCalculator.roundCurrency(capitalPortion),
          profitReceived = FinancialCalculator.roundCurrency(profitPortion),
          paymentMethod = PaymentMethod.COMBINED,
          date = date,
          notes = notes.trim(),
        )
      )
      _events.emit(UiEvent.ShowMessage(R.string.msg_tx_updated))
    }
  }

  fun deleteTransaction(transactionId: Long) {
    viewModelScope.launch {
      repository.deleteTransaction(transactionId)
      _events.emit(UiEvent.ShowMessage(R.string.msg_tx_deleted))
    }
  }

  suspend fun buildJsonBackup(): String {
    val (investments, transactions) = repository.getAllSnapshot()
    return BackupManager.exportToJson(investments, transactions)
  }

  suspend fun buildCsvExport(): String {
    val (investments, transactions) = repository.getAllSnapshot()
    return BackupManager.exportToCsv(investments, transactions)
  }

  fun restoreBackup(payload: BackupPayload) {
    viewModelScope.launch {
      repository.replaceAllData(payload.investments, payload.transactions)
      selectedInvestmentId.value = null
      _events.emit(UiEvent.ShowMessage(R.string.msg_restore_success))
    }
  }

  fun emitMessage(resId: Int, vararg args: Any) {
    viewModelScope.launch { _events.emit(UiEvent.ShowMessage(resId, args.toList())) }
  }

  class Factory(
    private val repository: InvestmentRepository,
    private val preferencesRepository: UserPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainViewModel(repository, preferencesRepository) as T
    }
  }
}
