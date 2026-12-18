package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()
  @get:Rule val tempFolder = TemporaryFolder()

  private var database: AppDatabase? = null

  private fun createHarness(): Triple<AppDatabase, UserPreferencesRepository, MainViewModel> {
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
    val vm = MainViewModel(repo, prefs)
    return Triple(db, prefs, vm)
  }

  private fun waitForCondition(timeoutMs: Long = 5000, predicate: () -> Boolean) {
    composeTestRule.waitUntil(timeoutMillis = timeoutMs) {
      shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
      predicate()
    }
  }

  @After
  fun tearDown() {
    database?.close()
  }

  @Test
  fun jsonBackupRoundTripAndInvalidJsonHandling() {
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

    try {
      BackupManager.parseBackupJson("{not valid backup json")
      fail("Expected invalid JSON backup to throw")
    } catch (_: Exception) {
      // Expected safe rejection
    }
  }

  @Test
  fun englishAndUrduResourcesCoverAllScreensAndErrors() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Amanah Invest", context.getString(R.string.app_name))

    val urConfig =
      Configuration(context.resources.configuration).apply {
        setLocale(Locale.forLanguageTag("ur"))
      }
    val urContext = context.createConfigurationContext(urConfig)
    assertEquals("کل سرمایہ کاری", urContext.getString(R.string.summary_total_invested))
    assertEquals("خالص منافع", urContext.getString(R.string.summary_net_profit))
    assertEquals("لین دین میں ترمیم کریں", urContext.getString(R.string.title_edit_payment))
    assertTrue(urContext.getString(R.string.error_combined_mismatch, "Rs. 1", "Rs. 2").isNotBlank())
  }

  @Test
  fun databaseAndLanguagePreferencePersistAcrossViewModelRestart(): Unit = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dbFile = File(tempFolder.newFolder(), "persist_test.db")
    val prefsFile = File(tempFolder.newFolder(), "persist_prefs.preferences_pb")

    val db1 = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
      .allowMainThreadQueries()
      .build()
    val ds1Scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
    val ds1 = PreferenceDataStoreFactory.create(scope = ds1Scope) { prefsFile }
    val vm1 = MainViewModel(InvestmentRepository(db1), UserPreferencesRepository(context, ds1))

    vm1.setLanguage(AppLanguage.ENGLISH)
    vm1.addInvestment("Lahore Textile", InvestmentCategory.COMPANY, "", 1700000000000L, 100000.0, 15.0, "")
    val deadline = System.currentTimeMillis() + 3000L
    while (db1.investmentDao().getAllInvestmentsOnce().isEmpty() && System.currentTimeMillis() < deadline) {
      shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    Thread.sleep(150)
    ds1Scope.coroutineContext[kotlinx.coroutines.Job]?.cancel()
    Thread.sleep(100)
    db1.close()

    // Simulate reopening the app with new Database/DataStore instances pointing to same files
    val db2 = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
      .allowMainThreadQueries()
      .build()
    database = db2
    val ds2Scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob())
    val ds2 = PreferenceDataStoreFactory.create(scope = ds2Scope) { prefsFile }
    val prefsRepo2 = UserPreferencesRepository(context, ds2)
    val savedLang = prefsRepo2.languageFlow.first()
    val restoredInvestments = db2.investmentDao().getAllInvestmentsOnce()

    assertEquals(AppLanguage.ENGLISH, savedLang)
    assertEquals(1, restoredInvestments.size)
    assertEquals("Lahore Textile", restoredInvestments.first().name)
    assertEquals(100000.0, restoredInvestments.first().initialAmount, 0.001)
    ds2Scope.coroutineContext[kotlinx.coroutines.Job]?.cancel()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w320dp-h568dp-mdpi")
  fun emptyStateRtlAndLtrToggleAndValidationWorkOnSmallPhone() {
    val (_, _, viewModel) = createHarness()
    composeTestRule.setContent { AmanahInvestApp(viewModel = viewModel) }
    composeTestRule.waitForIdle()

    // Default Urdu + empty state shown + RTL layout places Total Invested card to the right of Capital Returned
    composeTestRule.onNodeWithText("کل سرمایہ کاری").assertIsDisplayed()
    composeTestRule.onNodeWithText("ابھی کوئی سرمایہ کاری درج نہیں").performScrollTo().assertIsDisplayed()
    val rtlTotalBounds = composeTestRule.onNodeWithTag("summary_card_total_invested").fetchSemanticsNode().boundsInRoot
    val rtlReturnedBounds = composeTestRule.onNodeWithTag("summary_card_capital_returned").fetchSemanticsNode().boundsInRoot
    assertTrue("Expected RTL layout to place Total Invested on the right", rtlTotalBounds.left > rtlReturnedBounds.left)

    // Test empty investment name validation in Urdu
    composeTestRule.onNodeWithTag("add_investment_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_investment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("investment_form_error").performScrollTo().assertIsDisplayed()

    // Add valid investment
    composeTestRule.onNodeWithTag("input_investment_name").performTextInput("Tariq Traders")
    composeTestRule.onNodeWithTag("input_initial_amount").performTextInput("50000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_investment_button").performClick()
    waitForCondition { viewModel.uiState.value.investments.isNotEmpty() }
    composeTestRule.waitForIdle()

    // Switch to English -> LTR layout places Total Invested on the left, data intact
    composeTestRule.onNodeWithTag("lang_toggle_en").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Total Invested").assertIsDisplayed()
    composeTestRule.onNodeWithText("Tariq Traders").assertIsDisplayed()
    val ltrTotalBounds = composeTestRule.onNodeWithTag("summary_card_total_invested").fetchSemanticsNode().boundsInRoot
    val ltrReturnedBounds = composeTestRule.onNodeWithTag("summary_card_capital_returned").fetchSemanticsNode().boundsInRoot
    assertTrue("Expected LTR layout to place Total Invested on the left", ltrTotalBounds.left < ltrReturnedBounds.left)

    // Switch back to Urdu
    composeTestRule.onNodeWithTag("lang_toggle_ur").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("کل سرمایہ کاری").assertIsDisplayed()

    // Open Backup & Restore sheet (verifies ActivityResultRegistryOwner is preserved across localized context)
    composeTestRule.onNodeWithTag("backup_menu_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("export_json_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("restore_json_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("export_csv_btn").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w840dp-h900dp-xhdpi")
  fun fullInvestmentAndTransactionEditDeleteAndValidationOnTablet() {
    val (_, _, viewModel) = createHarness()
    viewModel.setLanguage(AppLanguage.ENGLISH)
    composeTestRule.setContent { AmanahInvestApp(viewModel = viewModel) }
    composeTestRule.waitForIdle()

    // 1. Add investment with invalid phone rejected, then valid phone accepted (Rs. 100,000)
    composeTestRule.onNodeWithTag("add_investment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_investment_name").performTextInput("Al-Noor Shop")
    composeTestRule.onNodeWithTag("input_initial_amount").performTextInput("100000")
    composeTestRule.onNodeWithTag("input_phone").performScrollTo().performTextInput("12345")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_investment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("investment_form_error").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("input_phone").performScrollTo().performTextClearance()
    composeTestRule.onNodeWithTag("input_phone").performTextInput("0300-1234567")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_investment_button").performClick()
    waitForCondition { viewModel.uiState.value.investments.isNotEmpty() }
    composeTestRule.waitForIdle()

    val invId = viewModel.uiState.value.investments.first().investment.id

    // 2. Test combined payment mismatch validation
    composeTestRule.onNodeWithTag("record_payment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("method_combined_chip").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_combined_capital").performTextInput("20000")
    composeTestRule.onNodeWithTag("input_combined_profit").performTextInput("5000")
    composeTestRule.onNodeWithTag("input_combined_total").performTextClearance()
    composeTestRule.onNodeWithTag("input_combined_total").performTextInput("30000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_payment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("payment_form_error").assertIsDisplayed()

    // Fix total to 25,000 and save
    composeTestRule.onNodeWithTag("input_combined_total").performTextClearance()
    composeTestRule.onNodeWithTag("input_combined_total").performTextInput("25000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_payment_button").performClick()
    waitForCondition { viewModel.uiState.value.portfolioSummary.capitalReturned > 0.0 }
    composeTestRule.waitForIdle()

    assertEquals(20000.0, viewModel.uiState.value.portfolioSummary.capitalReturned, 0.001)
    assertEquals(80000.0, viewModel.uiState.value.portfolioSummary.remainingCapital, 0.001)
    assertEquals(5000.0, viewModel.uiState.value.portfolioSummary.netProfit, 0.001)

    // 3. Test capital returned > remaining capital guard (block unless override checked)
    composeTestRule.onNodeWithTag("record_payment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_payment_amount").performTextInput("90000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_payment_button").assertIsNotEnabled()
    // Dismiss sheet
    composeTestRule.onNodeWithText("Cancel").performClick()
    composeTestRule.waitForIdle()

    // 4. Open Investment Details -> Edit Transaction -> Delete Transaction -> Delete Investment
    composeTestRule.onNodeWithTag("investment_card_$invId").performClick()
    composeTestRule.waitForIdle()

    val txId = viewModel.uiState.value.investments.first().transactions.first().id
    composeTestRule.onNodeWithTag("edit_tx_btn_$txId").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_combined_profit").performTextClearance()
    composeTestRule.onNodeWithTag("input_combined_profit").performTextInput("8000")
    composeTestRule.onNodeWithTag("input_combined_total").performTextClearance()
    composeTestRule.onNodeWithTag("input_combined_total").performTextInput("28000")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_payment_button").performClick()
    waitForCondition { viewModel.uiState.value.portfolioSummary.netProfit == 8000.0 }
    composeTestRule.waitForIdle()

    // Delete transaction with confirmation dialog
    composeTestRule.onNodeWithTag("delete_tx_btn_$txId").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("confirm_delete_tx_btn").performClick()
    waitForCondition { viewModel.uiState.value.portfolioSummary.capitalReturned == 0.0 }
    composeTestRule.waitForIdle()
    assertEquals(100000.0, viewModel.uiState.value.portfolioSummary.remainingCapital, 0.001)

    // Delete investment with confirmation dialog
    composeTestRule.onNodeWithTag("delete_investment_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("confirm_delete_investment_btn").performClick()
    waitForCondition { viewModel.uiState.value.investments.isEmpty() }
    composeTestRule.waitForIdle()
    assertEquals(0.0, viewModel.uiState.value.portfolioSummary.totalInvested, 0.001)
  }
}
