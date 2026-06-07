package com.example.individualassignment_athiqahtsaljun;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RecordsActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView tvEmpty;
    BillAdapter adapter;
    DataHelper db;
    Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        // Show a back arrow in the title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Bill Records");
        }

        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty       = findViewById(R.id.tvEmpty);

        db = new DataHelper(this);

        loadRecords();

        // When a row is tapped, open DetailActivity with that record's ID
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            // 'id' here is the _id value from the database row automatically
            Intent intent = new Intent(RecordsActivity.this, DetailActivity.class);
            intent.putExtra("RECORD_ID", id);
            startActivity(intent);
        });
    }

    private void loadRecords() {
        cursor = db.getAllRecords();
        adapter = new BillAdapter(this, cursor);
        listViewBills.setAdapter(adapter);

        // Show empty message if no records exist
        if (cursor.getCount() == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }

    // Refresh the list every time you come back to this screen
    // e.g. after deleting or editing a record in DetailActivity
    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            cursor = db.getAllRecords();
            adapter.changeCursor(cursor);

            if (cursor.getCount() == 0) {
                tvEmpty.setVisibility(View.VISIBLE);
                listViewBills.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                listViewBills.setVisibility(View.VISIBLE);
            }
        }
    }

    // Close cursor when Activity is destroyed to prevent memory leaks
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        db.close();
    }

    // Back arrow in title bar goes back to previous screen
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}