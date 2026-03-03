package com.securedocs.app.ui.adapters;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.securedocs.app.R;

/**
 * OnboardingPagerAdapter - ViewPager2 adapter for onboarding screens
 *
 * @author SecureDocs Team
 */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    private final OnboardingScreen[] screens;

    public OnboardingPagerAdapter(@NonNull FragmentManager fragmentManager,
                                  @NonNull Lifecycle lifecycle,
                                  OnboardingScreen[] screens) {
        super(fragmentManager, lifecycle);
        this.screens = screens;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return OnboardingFragment.newInstance(screens[position]);
    }

    @Override
    public int getItemCount() {
        return screens.length;
    }

    /**
     * Data class for onboarding screens
     */
    public static class OnboardingScreen {
        public final int titleRes;
        public final int descriptionRes;
        public final int iconRes;

        public OnboardingScreen(int titleRes, int descriptionRes, int iconRes) {
            this.titleRes = titleRes;
            this.descriptionRes = descriptionRes;
            this.iconRes = iconRes;
        }
    }

    /**
     * Fragment for individual onboarding screens
     */
    public static class OnboardingFragment extends Fragment {
        private static final String ARG_TITLE = "title";
        private static final String ARG_DESC = "desc";
        private static final String ARG_ICON = "icon";

        public static OnboardingFragment newInstance(OnboardingScreen screen) {
            OnboardingFragment fragment = new OnboardingFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_TITLE, screen.titleRes);
            args.putInt(ARG_DESC, screen.descriptionRes);
            args.putInt(ARG_ICON, screen.iconRes);
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public View onCreateView(
                @NonNull LayoutInflater inflater, ViewGroup container,
                Bundle savedInstanceState) {

            View view = inflater.inflate(R.layout.fragment_onboarding_screen, container, false);

            if (getArguments() != null) {
                int titleRes = getArguments().getInt(ARG_TITLE);
                int descRes = getArguments().getInt(ARG_DESC);
                int iconRes = getArguments().getInt(ARG_ICON);

                TextView titleView = view.findViewById(R.id.onboarding_title);
                TextView descView = view.findViewById(R.id.onboarding_description);
                ImageView iconView = view.findViewById(R.id.onboarding_icon);

                if (titleView != null) titleView.setText(titleRes);
                if (descView != null) descView.setText(descRes);
                if (iconView != null) iconView.setImageResource(iconRes);
            }

            return view;
        }
    }
}
