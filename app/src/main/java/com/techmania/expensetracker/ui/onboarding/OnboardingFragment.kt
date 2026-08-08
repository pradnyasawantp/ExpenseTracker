package com.techmania.expensetracker.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.techmania.expensetracker.MainActivity
import com.techmania.expensetracker.databinding.FragmentOnboardingBinding

/**
 * First-launch screen explaining why we need SMS permission before we ask for it.
 * Real permission dialogs are triggered on MainActivity so the request survives
 * this fragment being popped off the back stack immediately after.
 */
class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonGrant.setOnClickListener {
            (activity as? MainActivity)?.requestSmsAndNotificationPermissions()
            findNavController().navigate(
                com.techmania.expensetracker.R.id.action_onboarding_to_dashboard
            )
        }

        binding.buttonSkip.setOnClickListener {
            findNavController().navigate(
                com.techmania.expensetracker.R.id.action_onboarding_to_dashboard
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
