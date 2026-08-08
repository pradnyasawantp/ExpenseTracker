package com.techmania.expensetracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.techmania.expensetracker.databinding.ActivityMainBinding
import com.techmania.expensetracker.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // SMS + notification permissions are requested together on first launch;
    // OnboardingFragment (the actual rationale UI) triggers this via a callback,
    // but we also cover the case where onboarding is skipped on a later run.
    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* SmsReceiver/BudgetNotifier simply won't fire without grants - no crash either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdgeInsets()

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Bottom nav mirrors nav_graph.xml destination ids directly (see bottom_nav_menu.xml)
        binding.bottomNav.setupWithNavController(navController)

        // Skip onboarding on subsequent launches - only first-run users without
        // the permission yet need to see the rationale screen.
        if (hasSmsPermission()) {
            navController.navigate(
                R.id.dashboardFragment,
                null,
                androidx.navigation.navOptions {
                    popUpTo(R.id.onboardingFragment) { inclusive = true }
                }
            )
        }

        // Hide bottom nav on the onboarding screen - nothing to navigate to yet
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNav.visibility =
                if (destination.id == R.id.onboardingFragment) android.view.View.GONE
                else android.view.View.VISIBLE
        }
    }

    /**
     * Android 15 (targetSdk 35) enforces edge-to-edge by default, meaning content
     * draws straight under the status bar/gesture nav unless we explicitly pad for
     * it. Top inset goes on the root (pushes the NavHost content area down);
     * bottom inset goes on the bottom nav itself (so it doesn't overlap the
     * gesture bar, without leaving a visible gap above it).
     */
    private fun setupEdgeToEdgeInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.updatePadding(top = systemBars.top)
            binding.bottomNav.updatePadding(bottom = systemBars.bottom)
            insets
        }
    }

    fun requestSmsAndNotificationPermissions() {
        val permissions = mutableListOf(Manifest.permission.READ_SMS, Manifest.permission.RECEIVE_SMS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val notGranted = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isNotEmpty()) {
            requestPermissions.launch(notGranted.toTypedArray())
        }
    }

    fun hasSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) ==
            PackageManager.PERMISSION_GRANTED
}
