package com.securedocs.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.securedocs.app.R;
import com.securedocs.app.ui.adapters.OnboardingPagerAdapter;

import timber.log.Timber;

/**
 * OnboardingActivity - First-time user onboarding flow
 *
 * Features:
 * - Welcome screens
 * - Security setup
 * - PIN configuration
 * - Tutorial screens
 *
 * @author SecureDocs Team
 */
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private Button skipButton;
    private Button nextButton;
    private Button finishButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        Timber.d("OnboardingActivity created");

        // Initialize views
        initializeViews();

        // Setup ViewPager
        setupViewPager();

        // Setup buttons
        setupButtons();
    }

    /**
     * Initialize views
     */
    private void initializeViews() {
        viewPager = findViewById(R.id.onboarding_viewpager);
        tabLayout = findViewById(R.id.tab_layout);
        skipButton = findViewById(R.id.skip_button);
        nextButton = findViewById(R.id.next_button);
        finishButton = findViewById(R.id.finish_button);
    }

    /**
     * Setup ViewPager with adapters
     */
    private void setupViewPager() {
        try {
            // Create onboarding screens
            OnboardingPagerAdapter.OnboardingScreen[] screens = {
                    new OnboardingPagerAdapter.OnboardingScreen(
                            R.string.onboarding_welcome,
                            R.string.onboarding_description,
                            R.drawable.ic_document),
                    new OnboardingPagerAdapter.OnboardingScreen(
                            R.string.security_pin_title,
                            R.string.security_pin_prompt,
                            R.drawable.ic_image),
                    new OnboardingPagerAdapter.OnboardingScreen(
                            R.string.vault_title,
                            R.string.vault_unlock_required,
                            R.drawable.ic_text)
            };

            // Setup adapter
            OnboardingPagerAdapter adapter = new OnboardingPagerAdapter(
                    getSupportFragmentManager(), getLifecycle(), screens);
            viewPager.setAdapter(adapter);

            // Connect TabLayout to ViewPager
            new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                // Tab titles are optional, we use indicators
            }).attach();

            // Handle page changes
            viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    // Show finish button on last page
                    if (position == screens.length - 1) {
                        nextButton.setVisibility(View.GONE);
                        finishButton.setVisibility(View.VISIBLE);
                    } else {
                        nextButton.setVisibility(View.VISIBLE);
                        finishButton.setVisibility(View.GONE);
                    }
                }
            });

            Timber.d("ViewPager setup completed with %d screens", screens.length);
        } catch (Exception e) {
            Timber.e(e, "Error setting up ViewPager");
        }
    }

    /**
     * Setup button listeners
     */
    private void setupButtons() {
        try {
            // Skip button - go directly to main
            skipButton.setOnClickListener(v -> finishOnboarding());

            // Next button - go to next screen
            nextButton.setOnClickListener(v -> {
                int currentItem = viewPager.getCurrentItem();
                viewPager.setCurrentItem(currentItem + 1);
            });

            // Finish button - complete onboarding
            finishButton.setOnClickListener(v -> finishOnboarding());

        } catch (Exception e) {
            Timber.e(e, "Error setting up buttons");
        }
    }

    /**
     * Finish onboarding and go to main activity
     */
    private void finishOnboarding() {
        try {
            // Mark onboarding as complete
            // TODO: Save onboarding complete flag

            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();

            // Apply transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

        } catch (Exception e) {
            Timber.e(e, "Error finishing onboarding");
        }
    }
}
