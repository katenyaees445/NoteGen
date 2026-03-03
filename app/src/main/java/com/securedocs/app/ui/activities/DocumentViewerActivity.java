package com.securedocs.app.ui.activities;

import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import timber.log.Timber;

public class DocumentViewerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Simple placeholder UI - replace with full viewer later
        FrameLayout container = new FrameLayout(this);
        TextView tv = new TextView(this);
        tv.setText("Document Viewer - placeholder");
        tv.setTextSize(18f);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        tv.setPadding(padding, padding, padding, padding);
        container.addView(tv);
        setContentView(container);

        Timber.d("DocumentViewerActivity (placeholder) created");
    }
}

