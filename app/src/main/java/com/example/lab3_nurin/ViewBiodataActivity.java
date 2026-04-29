package com.example.lab3_nurin; // CHANGE TO YOUR PACKAGE NAME!

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class ViewBiodataActivity extends AppCompatActivity {

    DataHelper dbHelper;
    TextView textId, textName, textDob, textGender, textAddress;
    Button btnBack;
    String selectedName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_biodata);

        dbHelper = new DataHelper(this);

        textId = findViewById(R.id.textViewId);
        textName = findViewById(R.id.textViewName);
        textDob = findViewById(R.id.textViewDob);
        textGender = findViewById(R.id.textViewGender);
        textAddress = findViewById(R.id.textViewAddress);
        btnBack = findViewById(R.id.buttonBack);

        // Get name from intent
        selectedName = getIntent().getStringExtra("name");

        if (selectedName != null) {
            loadData();
        } else {
            Toast.makeText(this, "No data selected", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM biodata WHERE name = '" + selectedName + "'", null);

        if (cursor.moveToFirst()) {
            textId.setText(cursor.getString(0));      // no
            textName.setText(cursor.getString(1));    // name
            textDob.setText(cursor.getString(2));     // dob
            textGender.setText(cursor.getString(3));  // gender
            textAddress.setText(cursor.getString(4)); // address
        } else {
            Toast.makeText(this, "Data not found", Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
    }
}