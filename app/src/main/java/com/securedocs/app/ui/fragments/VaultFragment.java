package com.securedocs.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.securedocs.app.R;
import com.securedocs.app.security.SecurityManager;
import com.securedocs.app.ui.activities.DocumentViewerActivity;
import com.securedocs.app.ui.adapters.DocumentAdapter;
import com.securedocs.app.viewmodel.VaultViewModel;

import timber.log.Timber;

/**
 * VaultFragment - Secure vault for sensitive documents
 *
 * Features:
 * - Vault lock/unlock
 * - Authentication required
 * - Auto-lock timer
 * - Secure document storage
 *
 * @author SecureDocs Team
 */
public class VaultFragment extends Fragment implements DocumentAdapter.DocumentClickListener {

    private VaultViewModel vaultViewModel;
    private DocumentAdapter documentAdapter;
    private RecyclerView recyclerView;
    private LinearLayout lockedView;
    private LinearLayout unlockedView;
    private Button unlockButton;
    private Button lockButton;
    private CircularProgressIndicator loadingIndicator;
    private TextView timerText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_vault, container, false);

        // Initialize views
        initializeViews(root);

        // Setup ViewModel
        setupViewModel();

        // Setup RecyclerView
        setupRecyclerView();

        // Observe data
        observeData();

        Timber.d("VaultFragment created");

        return root;
    }

    /**
     * Initialize views
     */
    private void initializeViews(View root) {
        recyclerView = root.findViewById(R.id.vault_documents_recycler_view);
        lockedView = root.findViewById(R.id.vault_locked_view);
        unlockedView = root.findViewById(R.id.vault_unlocked_view);
        unlockButton = root.findViewById(R.id.unlock_button);
        lockButton = root.findViewById(R.id.lock_button);
        loadingIndicator = root.findViewById(R.id.loading_indicator);
        timerText = root.findViewById(R.id.vault_timer_text);
    }

    /**
     * Setup ViewModel
     */
    private void setupViewModel() {
        try {
            vaultViewModel = new ViewModelProvider(this).get(VaultViewModel.class);
        } catch (Exception e) {
            Timber.e(e, "Error initializing ViewModel");
        }
    }

    /**
     * Setup RecyclerView
     */
    private void setupRecyclerView() {
        try {
            documentAdapter = new DocumentAdapter(requireContext(), this);

            LinearLayoutManager layoutManager = new LinearLayoutManager(
                    requireContext(),
                    LinearLayoutManager.VERTICAL,
                    false
            );

            recyclerView.setLayoutManager(layoutManager);
            recyclerView.setAdapter(documentAdapter);

            Timber.d("RecyclerView setup completed");
        } catch (Exception e) {
            Timber.e(e, "Error setting up RecyclerView");
        }
    }

    /**
     * Observe ViewModel data
     */
    private void observeData() {
        try {
            if (vaultViewModel == null) {
                Timber.w("VaultViewModel is null; skipping observeData");
                return;
            }

            // Observe vault lock status
            vaultViewModel.getIsVaultLocked().observe(getViewLifecycleOwner(), isLocked -> {
                updateVaultUI(isLocked);
            });

            // Observe vault documents
            vaultViewModel.getVaultDocuments().observe(getViewLifecycleOwner(), documents -> {
                if (documents != null) {
                    documentAdapter.submitList(documents);
                    Timber.d("Vault documents loaded: %d items", documents.size());
                }
            });

            // Observe loading state
            vaultViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
                loadingIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            });

            // Observe error messages
            vaultViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
                if (error != null && !error.isEmpty()) {
                    showError(error);
                    vaultViewModel.clearError();
                }
            });

            // Observe auto-lock timer
            vaultViewModel.getTimeUntilAutoLock().observe(getViewLifecycleOwner(), timeRemaining -> {
                if (timeRemaining != null && timeRemaining > 0) {
                    long seconds = timeRemaining / 1000;
                    timerText.setText(String.format("Auto-lock in: %d seconds", seconds));
                }
            });

            // Setup button listeners
            unlockButton.setOnClickListener(v -> {
                vaultViewModel.authenticateVault(SecurityManager.AuthenticationMethod.PIN);
            });

            lockButton.setOnClickListener(v -> {
                vaultViewModel.lockVault();
            });

        } catch (Exception e) {
            Timber.e(e, "Error observing ViewModel data");
        }
    }

    /**
     * Update vault UI based on lock status
     */
    private void updateVaultUI(boolean isLocked) {
        try {
            if (isLocked) {
                lockedView.setVisibility(View.VISIBLE);
                unlockedView.setVisibility(View.GONE);
                Timber.d("Vault locked view displayed");
            } else {
                lockedView.setVisibility(View.GONE);
                unlockedView.setVisibility(View.VISIBLE);
                Timber.d("Vault unlocked view displayed");

                // Start timer check
                if (vaultViewModel != null) {
                    vaultViewModel.checkAutoLock();
                }
            }
        } catch (Exception e) {
            Timber.e(e, "Error updating vault UI");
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

    @Override
    public void onDocumentClick(com.securedocs.app.data.model.DocumentEntity document) {
        try {
            // Navigate to DocumentViewerActivity and pass document id
            Intent intent = new Intent(requireContext(), DocumentViewerActivity.class);
            intent.putExtra("document_id", document.id);
            startActivity(intent);

            Timber.d("Document clicked: %s", document.name);
        } catch (Exception e) {
            Timber.e(e, "Error handling document click");
        }
    }

    @Override
    public void onFavoriteClick(com.securedocs.app.data.model.DocumentEntity document) {
        // Not used in vault
    }

    @Override
    public void onMoreOptionsClick(com.securedocs.app.data.model.DocumentEntity document, View view) {
        // Not used in vault
    }

    @Override
    public void onResume() {
        super.onResume();
        // Check if vault needs auto-lock
        if (vaultViewModel != null) {
            vaultViewModel.checkAutoLock();
        }
    }
}
