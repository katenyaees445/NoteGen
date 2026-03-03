package com.securedocs.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.securedocs.app.R;
import com.securedocs.app.viewmodel.SettingsViewModel;

import timber.log.Timber;

/**
 * SettingsFragment - App settings and configuration
 *
 * Features:
 * - Security settings
 * - PIN management
 * - Auto-lock timeout
 * - Theme selection
 *
 * @author SecureDocs Team
 */
public class SettingsFragment extends Fragment {

    private SettingsViewModel settingsViewModel;
    private Switch pinSwitch;
    private Switch vaultLockSwitch;
    private AppCompatSpinner timeoutSpinner;
    private AppCompatSpinner themeSpinner;
    private Button setPINButton;
    private Button changePINButton;
    private LinearLayout pinButtonsContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);

        // Initialize views
        initializeViews(root);

        // Setup ViewModel
        setupViewModel();

        // Setup listeners
        setupListeners();

        // Observe data
        observeData();

        Timber.d("SettingsFragment created");

        return root;
    }

    /**
     * Initialize views
     */
    private void initializeViews(View root) {
        pinSwitch = root.findViewById(R.id.pin_switch);
        vaultLockSwitch = root.findViewById(R.id.vault_lock_switch);
        timeoutSpinner = root.findViewById(R.id.timeout_spinner);
        themeSpinner = root.findViewById(R.id.theme_spinner);
        setPINButton = root.findViewById(R.id.set_pin_button);
        changePINButton = root.findViewById(R.id.change_pin_button);
        pinButtonsContainer = root.findViewById(R.id.pin_buttons_container);

        // Biometric settings removed or moved to a different implementation
    }

    /**
     * Setup ViewModel
     */
    private void setupViewModel() {
        try {
            settingsViewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        } catch (Exception e) {
            Timber.e(e, "Error initializing ViewModel");
        }
    }

    /**
     * Setup listeners
     */
    private void setupListeners() {
        try {
            // Vault lock toggle
            vaultLockSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    settingsViewModel.enableVaultSecurity(false);
                } else {
                    settingsViewModel.disableVaultSecurity();
                }
            });

            // Set PIN button
            setPINButton.setOnClickListener(v -> {
                // TODO: Show PIN setup dialog
                Timber.d("Set PIN clicked");
            });

            // Change PIN button
            changePINButton.setOnClickListener(v -> {
                // TODO: Show PIN change dialog
                Timber.d("Change PIN clicked");
            });

        } catch (Exception e) {
            Timber.e(e, "Error setting up listeners");
        }
    }

    /**
     * Observe ViewModel data
     */
    private void observeData() {
        try {
            // Observe PIN status
            settingsViewModel.getIsPINEnabled().observe(getViewLifecycleOwner(), isEnabled -> {
                pinSwitch.setChecked(isEnabled != null && isEnabled);
                updatePINButtonsVisibility(isEnabled != null && isEnabled);
            });

            // Observe vault lock status
            settingsViewModel.getIsVaultLockEnabled().observe(getViewLifecycleOwner(), isEnabled -> {
                vaultLockSwitch.setChecked(isEnabled != null && isEnabled);
            });

            // Observe success messages
            settingsViewModel.getSuccessMessage().observe(getViewLifecycleOwner(), message -> {
                if (message != null && !message.isEmpty()) {
                    showSuccess(message);
                    settingsViewModel.clearSuccess();
                }
            });

            // Observe error messages
            settingsViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
                if (error != null && !error.isEmpty()) {
                    showError(error);
                    settingsViewModel.clearError();
                }
            });

        } catch (Exception e) {
            Timber.e(e, "Error observing ViewModel data");
        }
    }

    /**
     * Update PIN buttons visibility
     */
    private void updatePINButtonsVisibility(boolean isPINEnabled) {
        try {
            if (isPINEnabled) {
                setPINButton.setVisibility(View.GONE);
                changePINButton.setVisibility(View.VISIBLE);
            } else {
                setPINButton.setVisibility(View.VISIBLE);
                changePINButton.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Timber.e(e, "Error updating PIN buttons");
        }
    }

    /**
     * Show success message
     */
    private void showSuccess(String message) {
        try {
            com.google.android.material.snackbar.Snackbar.make(
                    requireView(),
                    message,
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
            ).show();
        } catch (Exception e) {
            Timber.e(e, "Error showing success message");
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        try {
            com.google.android.material.snackbar.Snackbar.make(
                    requireView(),
                    message,
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
            ).show();
        } catch (Exception e) {
            Timber.e(e, "Error showing error message");
        }
    }
}
