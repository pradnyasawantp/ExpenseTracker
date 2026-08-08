package com.techmania.expensetracker.ui.onboarding

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.techmania.expensetracker.R

public class OnboardingFragmentDirections private constructor() {
  public companion object {
    public fun actionOnboardingToDashboard(): NavDirections =
        ActionOnlyNavDirections(R.id.action_onboarding_to_dashboard)
  }
}
