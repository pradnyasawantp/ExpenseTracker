package com.techmania.expensetracker.ui.dashboard

import android.os.Bundle
import androidx.navigation.NavDirections
import com.techmania.expensetracker.R
import kotlin.Int
import kotlin.Long

public class DashboardFragmentDirections private constructor() {
  private data class ActionDashboardToAddTransaction(
    public val transactionId: Long = -1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_dashboard_to_addTransaction

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("transactionId", this.transactionId)
        return result
      }
  }

  public companion object {
    public fun actionDashboardToAddTransaction(transactionId: Long = -1L): NavDirections =
        ActionDashboardToAddTransaction(transactionId)
  }
}
