package com.securedocs.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.securedocs.app.R;
import com.securedocs.app.ui.activities.DocumentViewerActivity;
import com.securedocs.app.ui.adapters.DocumentAdapter;
import com.securedocs.app.viewmodel.DocumentViewModel;

import timber.log.Timber;

/**
 * HomeFragment - Display documents and recent files
 *
 * Features:
 * - Document list with RecyclerView
 * - Favorite documents
 * - Recent documents
 * - Search integration
 *
 * @author SecureDocs Team
 */
public class HomeFragment extends Fragment implements DocumentAdapter.DocumentClickListener {

    private DocumentViewModel documentViewModel;
    private DocumentAdapter documentAdapter;
    private RecyclerView recyclerView;
    private CircularProgressIndicator loadingIndicator;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize views
        initializeViews(root);

        // Setup ViewModel
        setupViewModel();

        // Setup RecyclerView
        setupRecyclerView();

        // Observe data
        observeData();

        Timber.d("HomeFragment created");

        return root;
    }

    /**
     * Initialize views
     */
    private void initializeViews(View root) {
        recyclerView = root.findViewById(R.id.documents_recycler_view);
        loadingIndicator = root.findViewById(R.id.loading_indicator);
    }

    /**
     * Setup ViewModel
     */
    private void setupViewModel() {
        try {
            documentViewModel = new ViewModelProvider(this).get(DocumentViewModel.class);
        } catch (Exception e) {
            Timber.e(e, "Error initializing ViewModel");
        }
    }

    /**
     * Setup RecyclerView with adapter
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
            // Observe all documents
            documentViewModel.getAllDocuments().observe(getViewLifecycleOwner(), documents -> {
                if (documents != null) {
                    documentAdapter.submitList(documents);
                    Timber.d("Documents loaded: %d items", documents.size());
                }
            });

            // Observe loading state
            documentViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
                loadingIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            });

            // Observe error messages
            documentViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
                if (error != null && !error.isEmpty()) {
                    showError(error);
                    documentViewModel.clearError();
                }
            });

        } catch (Exception e) {
            Timber.e(e, "Error observing ViewModel data");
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
            documentViewModel.selectDocument(document);
            documentViewModel.markDocumentViewed(document.id);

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
        try {
            documentViewModel.toggleFavorite(document.id);
            Timber.d("Favorite toggled: %s", document.name);
        } catch (Exception e) {
            Timber.e(e, "Error toggling favorite");
        }
    }

    @Override
    public void onMoreOptionsClick(com.securedocs.app.data.model.DocumentEntity document, View view) {
        try {
            // TODO: Show popup menu with options
            Timber.d("More options clicked: %s", document.name);
        } catch (Exception e) {
            Timber.e(e, "Error showing more options");
        }
    }
}

