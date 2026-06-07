package com.example.individualassignment_athiqahtsaljun;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Back arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("About");
        }

        // ── Fill in your personal details here ──
        TextView tvName      = findViewById(R.id.tvName);
        TextView tvStudentId = findViewById(R.id.tvStudentId);
        TextView tvCourse    = findViewById(R.id.tvCourse);
        TextView tvCopyright = findViewById(R.id.tvCopyright);
        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);

        tvName.setText("Athiqah Tsaljun Binti Muhammad Khairi");
        tvStudentId.setText("2025117851");
        tvCourse.setText("ICT602 - Mobile Technology");
        tvCopyright.setText("© 2025 Athiqah Tsaljun Binti Muhammad Khairi. All rights reserved.");
        tvGithubUrl.setText("https://github.com/athiqahk/IndividualAssignment_AthiqahTsaljun");

        // ── Make the GitHub URL open in browser when tapped ──
        tvGithubUrl.setOnClickListener(v -> {
            String url = "https://github.com/yourusername/yourrepo"; // replace with your actual URL
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}