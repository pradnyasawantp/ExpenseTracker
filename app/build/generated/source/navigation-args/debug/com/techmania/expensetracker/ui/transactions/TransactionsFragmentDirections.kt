package com.techmania.expensetracker.ui.transactions

import android.os.Bundle
import androidx.navigation.NavDirections
import com.techmania.expensetracker.R
import kotlin.Int
import kotlin.Long

public class TransactionsFragmentDirections private constructor() {
  private data class ActionTransactionsToAddTransaction(
    public val transactionId: Long = -1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_transactions_to_addTransaction

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("transactionId", this.transactionId)
        return result
      }
  }

  public companion object {
    public fun actionTransactionsToAddTransaction(transactionId: Long = -1L): NavDirections =
        ActionTransactionsToAddTransaction(transactionId)
  }
}
