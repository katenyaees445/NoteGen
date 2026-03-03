package com.securedocs.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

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
import com.securedocs.app.viewmodel.SearchViewModel;

import timber.log.Timber;

/**
 * SearchFragment - Search documents by name, tags, and category
 *
 * Features:
 * - Real-time search
 * - Search history
 * - Popular tags
 * - Advanced filtering
 *
 * @author SecureDocs Team
 */
public class SearchFragment extends Fragment implements DocumentAdapter.DocumentClickListener {

    private SearchViewModel searchViewModel;
    private DocumentAdapter documentAdapter;
    private EditText searchEditText;
    private RecyclerView recyclerView;
    private CircularProgressIndicator loadingIndicator;

    private static final int SEARCH_DEBOUNCE_MS = 300;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_search, container, false);

        // Initialize views
        initializeViews(root);

        // Setup ViewModel
        setupViewModel();

        // Setup search field
        setupSearchField();

        // Setup RecyclerView
        setupRecyclerView();

        // Observe data
        observeData();

        Timber.d("SearchFragment created");

        return root;
    }

    /**
     * Initialize views
     */
    private void initializeViews(View root) {
        searchEditText = root.findViewById(R.id.search_edit_text);
        recyclerView = root.findViewById(R.id.search_results_recycler_view);
        loadingIndicator = root.findViewById(R.id.loading_indicator);
    }

    /**
     * Setup ViewModel
     */
    private void setupViewModel() {
        try {
            searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        } catch (Exception e) {
            Timber.e(e, "Error initializing ViewModel");
        }
    }

    /**
     * Setup search field with debounce
     */
    private void setupSearchField() {
        try {
            searchEditText.addTextChangedListener(new TextWatcher() {
                private android.os.Handler handler = new android.os.Handler();
                private Runnable runnable;

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    // Remove previous callback
                    handler.removeCallbacks(runnable);

                    // Add new callback with debounce
                    runnable = () -> {
                        String query = s.toString().trim();
                        if (!query.isEmpty()) {
                            searchViewModel.search(query);
                        } else {
                            searchViewModel.clearSearch();
                        }
                    };

                    handler.postDelayed(runnable, SEARCH_DEBOUNCE_MS);
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        } catch (Exception e) {
            Timber.e(e, "Error setting up search field");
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
            // Observe search results
            searchViewModel.getSearchResults().observe(getViewLifecycleOwner(), results -> {
                if (results != null) {
                    documentAdapter.submitList(results);
                    Timber.d("Search results: %d items", results.size());
                } else {
                    documentAdapter.submitList(null);
                }
            });

            // Observe loading state
            searchViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
                loadingIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            });

            // Observe error messages
            searchViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
                if (error != null && !error.isEmpty()) {
                    showError(error);
                    searchViewModel.clearError();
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
        // Not used in search
    }

    @Override
    public void onMoreOptionsClick(com.securedocs.app.data.model.DocumentEntity document, View view) {
        // Not used in search
    }
}

