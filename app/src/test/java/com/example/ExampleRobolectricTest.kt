package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.AppDatabase
import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.InvestmentCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.InvestmentRepository
import com.example.ui.AmanahInvestApp
import com.example.ui.MainViewModel
import java.io.File
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()
  @get:Rule val tempFolder = TemporaryFolder()

  private var database: AppDatabase? = null

  private fun createViewModel(): MainViewModel {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db =
      Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
        .also { database = it }
    val testPrefsFile = File(tempFolder.newFolder(), "test_prefs.preferences_pb")
    val testDataStore = PreferenceDataStoreFactory.create { testPrefsFile }
    val repo = InvestmentRepository(db)
    val prefs = UserPreferencesRepository(context, testDataStore)
    return MainViewModel(repo, prefs)
  }

  @After
  fun tearDown() {
    database?.close()
  }

  @Test
  fun viewModelAddInvestmentUpdatesPortfolioImmediately() = kotlinx.coroutines.runBlocking {
    val viewModel = createViewModel()
    viewModel.addInvestment(
      name = "Test Shop",
      category = InvestmentCategory.SHOP,
      phone = "",
      investmentDate = 1700000000000L,
      initialAmount = 25000.0,
      expectedProfitPercentage = null,
      notes = "",
    )
    val deadline = System.currentTimeMillis() + 3000L
    while (database!!.investmentDao().getAllInvestmentsOnce().isEmpty() && System.currentTimeMillis() < deadline) {
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    val dbCount = database!!.investmentDao().getAllInvestmentsOnce().size
    assertEquals(1, dbCount)
  }

  @Test
  fun jsonBackupRoundTripPreservesInvestmentsAndTransactions() {
    val inv =
      InvestmentEntity(
        id = 7L,
        name = "Ali Dairy, Lahore",
        category = InvestmentCategory.PERSON,
        phone = "03001234567",
        investmentDate = 1700000000000L,
        initialAmount = 50000.0,
        expectedProfitPercentage = 12.5,
        notes = "Monthly profit \"share\"",
      )
    val tx =
      TransactionEntity(
        id = 11L,
        investmentId = 7L,
        transactionType = TransactionType.COMBINED_PAYMENT,
        amount = 25000.0,
        capitalReturned = 20000.0,
        profitReceived = 5000.0,
        paymentMethod = PaymentMethod.COMBINED,
        date = 1700500000000L,
        notes = "First installment",
      )

    val json = BackupManager.exportToJson(listOf(inv), listOf(tx))
    val parsed = BackupManager.parseBackupJson(json)
    assertEquals(1, parsed.investments.size)
    assertEquals(1, parsed.transactions.size)
    assertEquals(inv.name, parsed.investments.first().name)
    assertEquals(12.5, parsed.investments.first().expectedProfitPercentage!!, 0.001)
    assertEquals(20000.0, parsed.transactions.first().capitalReturned, 0.001)
    assertEquals(5000.0, parsed.transactions.first().profitReceived, 0.001)
  }

  @Test
  fun englishAndUrduResourcesArePresent() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val enAppName = context.getString(R.string.app_name)
    assertTrue(enAppName.isNotBlank())

    val urConfig =
      Configuration(context.resources.configuration).apply {
        setLocale(Locale.forLanguageTag("ur"))
      }
    val urContext = context.createConfigurationContext(urConfig)
    assertEquals("کل سرمایہ کاری", urContext.getString(R.string.summary_total_invested))
    assertEquals("خالص منافع", urContext.getString(R.string.summary_net_profit))
  }

  @Test
  @Config(sdk = [36], qualifiers = "w360dp-h780dp-xhdpi")
  fun addInvestmentAndSwitchLanguagePreservesDataOnPhone() {
    val viewModel = createViewModel()
    composeTestRule.setContent { AmanahInvestApp(viewModel = viewModel) }
    composeTestRule.waitForIdle()

    // First-time default language is Urdu
    composeTestRule.onNodeWithText("کل سرمایہ کاری").assertIsDisplayed()

    // Add investment via UI
    composeTestRule.onNodeWithTag("add_investment_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("input_investment_name").performTextInput("Tariq Traders")
    composeTestRule.onNodeWithTag("input_initial_amount").performTextInput("50000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_investment_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(20)
      viewModel.uiState.value.investments.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    // Investment appears on dashboard
    composeTestRule.onNodeWithText("Tariq Traders").assertIsDisplayed()

    // Switch to English -> labels change to English, data stays intact
    composeTestRule.onNodeWithTag("lang_toggle_en").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Total Invested").assertIsDisplayed()
    composeTestRule.onNodeWithText("Tariq Traders").assertIsDisplayed()
    assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.language)
    assertEquals(50000.0, viewModel.uiState.value.portfolioSummary.totalInvested, 0.001)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w840dp-h900dp-xhdpi")
  fun combinedPaymentValidationAndCalculationOnTablet() {
    val viewModel = createViewModel()
    viewModel.setLanguage(AppLanguage.ENGLISH)
    composeTestRule.setContent { AmanahInvestApp(viewModel = viewModel) }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("add_investment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_investment_name").performTextInput("Al-Noor Shop")
    composeTestRule.onNodeWithTag("input_initial_amount").performTextInput("100000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_investment_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(20)
      viewModel.uiState.value.investments.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    // Open Record Payment and choose Combined method
    composeTestRule.onNodeWithTag("record_payment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("method_combined_chip").performClick()
    composeTestRule.waitForIdle()

    // Enter 20,000 capital + 5,000 profit (total auto-calculated as 25,000)
    composeTestRule.onNodeWithTag("input_combined_capital").performTextInput("20000")
    composeTestRule.onNodeWithTag("input_combined_profit").performTextInput("5000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_payment_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(20)
      viewModel.uiState.value.portfolioSummary.capitalReturned > 0.0
    }
    composeTestRule.waitForIdle()

    val portfolio = viewModel.uiState.value.portfolioSummary
    assertEquals(100000.0, portfolio.totalInvested, 0.001)
    assertEquals(20000.0, portfolio.capitalReturned, 0.001)
    assertEquals(80000.0, portfolio.remainingCapital, 0.001)
    assertEquals(5000.0, portfolio.netProfit, 0.001)
  }
}
