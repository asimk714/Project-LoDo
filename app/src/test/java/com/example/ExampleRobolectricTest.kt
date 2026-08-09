package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.services.AiTransactionCategorizerService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LoDo", appName)
  }

  @Test
  fun `ai transaction categorizer stress test`() = runBlocking {
    // Test Food
    val foodResult = AiTransactionCategorizerService.categorize("Food & Catering Expense", "Team lunch meal", "-₹1,200")
    assertEquals("Food & Dining", foodResult.categoryTag)

    // Test Transport
    val transportResult = AiTransactionCategorizerService.categorize("Logistics Transport", "Fuel cab shipment", "-₹3,400")
    assertEquals("Transport & Travel", transportResult.categoryTag)

    // Test Utilities
    val utilityResult = AiTransactionCategorizerService.categorize("Power Utility Bill", "Monthly electricity payment", "-₹12,000")
    assertEquals("Utilities & Bills", utilityResult.categoryTag)

    // Test Stress Edge Cases (empty input, huge strings, weird characters)
    val emptyResult = AiTransactionCategorizerService.categorize("", "", "")
    assertNotNull(emptyResult)
    assertEquals("Operations & Misc", emptyResult.categoryTag)

    val hugeString = "a".repeat(1000)
    val hugeResult = AiTransactionCategorizerService.categorize(hugeString, "special !@#$%^&*()", "0")
    assertNotNull(hugeResult)
  }
}

