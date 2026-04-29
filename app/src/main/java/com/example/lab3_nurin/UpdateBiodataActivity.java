package com.example.lab3_nurin;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class UpdateBiodataActivity extends AppCompatActivity {

    DataHelper dbHelper;
    Button buttonUpdate, buttonBack;
    EditText textId, textName, textDob, textGender, textAddress;
    String selectedName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_biodata);

        dbHelper = new DataHelper(this);

        textId = findViewById(R.id.editTextId);
        textName = findViewById(R.id.editTextName);
        textDob = findViewById(R.id.editTextDob);
        textGender = findViewById(R.id.editTextGender);
        textAddress = findViewById(R.id.editTextAddress);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        selectedName = getIntent().getStringExtra("name");

        if (selectedName != null) {
            loadData();
        } else {
            Toast.makeText(this, "No data selected", Toast.LENGTH_SHORT).show();
            finish();
        }

        buttonUpdate.setOnClickListener(v -> updateData());

        buttonBack.setOnClickListener(v -> finish());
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
        }
        cursor.close();
    }

    private void updateData() {
        if (textName.getText().toString().isEmpty() ||
                textDob.getText().toString().isEmpty() ||
                textGender.getText().toString().isEmpty() ||
                textAddress.getText().toString().isEmpty()) {

            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String sql = "UPDATE biodata SET " +
                "name = '" + textName.getText().toString() + "', " +
                "dob = '" + textDob.getText().toString() + "', " +
                "gender = '" + textGender.getText().toString() + "', " +
                "address = '" + textAddress.getText().toString() + "' " +
                "WHERE no = '" + textId.getText().toString() + "'";

        db.execSQL(sql);
        Toast.makeText(getApplicationContext(), "Data Successfully Updated", Toast.LENGTH_SHORT).show();

        MainActivity.ma.RefreshList();  // Refresh the list
        finish();
    }
}