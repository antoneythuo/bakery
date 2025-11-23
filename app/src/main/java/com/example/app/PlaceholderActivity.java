package com.example.app;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ness.R;

public class PlaceholderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_placeholder);

        String title = getIntent().getStringExtra("TITLE");
        if (title != null) {
            setTitle(title);
        }
        
        TextView tvMessage = findViewById(R.id.tvMessage);
        tvMessage.setText("This is the " + title + " page.");
    }
}
