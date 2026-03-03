package com.securedocs.app.ui.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.securedocs.app.R;
import com.securedocs.app.ui.fragments.HomeFragment;
import com.securedocs.app.ui.fragments.SearchFragment;
import com.securedocs.app.ui.fragments.SettingsFragment;
import com.securedocs.app.ui.fragments.VaultFragment;

import timber.log.Timber;

/**
 * MainActivity - Main application activity with fragment navigation
 *
 * Features:
 * - Bottom navigation with 4 tabs
 * - Fragment container
 * - Document import FAB
 *
 * @author SecureDocs Team
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private FloatingActionButton fabImport;
    private Toolbar toolbar;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        initializeViews();

        // Setup toolbar
        setupToolbar();

        // Setup bottom navigation
        setupBottomNavigation();

        // Setup FAB
        setupFAB();

        Timber.d("MainActivity created");
    }

    /**
     * Initialize views
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        fabImport = findViewById(R.id.fab_import);
        fragmentManager = getSupportFragmentManager();
    }

    /**
     * Setup toolbar
     */
    private void setupToolbar() {
        try {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.home_title);
            }
        } catch (Exception e) {
            Timber.e(e, "Error setting up toolbar");
        }
    }

    /**
     * Setup bottom navigation
     */
    private void setupBottomNavigation() {
        try {
            bottomNavigation.setOnItemSelectedListener(item -> {
                Fragment selectedFragment = null;
                String title = getString(R.string.home_title);
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    selectedFragment = new HomeFragment();
                    title = getString(R.string.nav_home);
                } else if (itemId == R.id.nav_search) {
                    selectedFragment = new SearchFragment();
                    title = getString(R.string.nav_search);
                } else if (itemId == R.id.nav_vault) {
                    selectedFragment = new VaultFragment();
                    title = getString(R.string.nav_vault);
                } else if (itemId == R.id.nav_settings) {
                    selectedFragment = new SettingsFragment();
                    title = getString(R.string.nav_settings);
                }

                if (selectedFragment != null) {
                    replaceFragment(selectedFragment);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(title);
                    }
                    return true;
                }

                return false;
            });

            // Set home as default
            bottomNavigation.setSelectedItemId(R.id.nav_home);

        } catch (Exception e) {
            Timber.e(e, "Error setting up bottom navigation");
        }
    }

    /**
     * Setup FAB
     */
    private void setupFAB() {
        try {
            fabImport.setOnClickListener(v -> {
                // TODO: Implement document import
                Timber.d("Import FAB clicked");
                showImportOptions();
            });
        } catch (Exception e) {
            Timber.e(e, "Error setting up FAB");
        }
    }

    /**
     * Show import options
     */
    private void showImportOptions() {
        try {
            // TODO: Show dialog or menu with import options
            Timber.d("Show import options");
        } catch (Exception e) {
            Timber.e(e, "Error showing import options");
        }
    }

    /**
     * Replace fragment in container
     */
    private void replaceFragment(Fragment fragment) {
        try {
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        } catch (Exception e) {
            Timber.e(e, "Error replacing fragment");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check vault auto-lock
        // TODO: Implement vault auto-lock check
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Update last activity time
        // TODO: Implement activity time tracking
    }

    @Override
    public void onBackPressed() {
        // Handle back press with fragment stack
        if (fragmentManager.getBackStackEntryCount() > 0) {
            fragmentManager.popBackStack();
        } else {
            super.onBackPressed();
        }
    }
}



