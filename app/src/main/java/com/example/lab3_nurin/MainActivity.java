package com.example.lab3_nurin;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Button btnAdd;
    DataHelper dbHelper;
    public static MainActivity ma;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ma = this;
        dbHelper = new DataHelper(this);

        listView = findViewById(R.id.listView1);
        btnAdd = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CreateBiodataActivity.class);
                startActivity(intent);
            }
        });

        // Load and display all data
        displayAllData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list every time you come back to this screen
        displayAllData();
    }

    public void displayAllData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM biodata", null);

        String[] dataList = new String[cursor.getCount()];

        if (cursor.getCount() == 0) {
            // Show message when no data
            dataList = new String[1];
            dataList[0] = "⚠️ No data. Click ADD to add biodata ⚠️";
        } else {
            cursor.moveToFirst();
            for (int i = 0; i < cursor.getCount(); i++) {
                cursor.moveToPosition(i);
                // Format: "ID: 1 | Name: John Doe"
                String id = cursor.getString(0);
                String name = cursor.getString(1);
                dataList[i] = "ID: " + id + " | " + name;
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dataList);
        listView.setAdapter(adapter);

        // Set click listener for items (only if there is data)
        if (cursor.getCount() > 0) {
            final Cursor finalCursor = cursor;
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    finalCursor.moveToPosition(position);
                    final String selectedName = finalCursor.getString(1);
                    final String selectedId = finalCursor.getString(0);

                    final CharSequence[] options = {"View Biodata", "Update Biodata", "Delete Biodata"};

                    AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                    builder.setTitle("Select Action for " + selectedName);
                    builder.setItems(options, (dialog, item) -> {
                        switch (item) {
                            case 0: // View
                                Intent viewIntent = new Intent(MainActivity.this, ViewBiodataActivity.class);
                                viewIntent.putExtra("name", selectedName);
                                startActivity(viewIntent);
                                break;
                            case 1: // Update
                                Intent updateIntent = new Intent(MainActivity.this, UpdateBiodataActivity.class);
                                updateIntent.putExtra("name", selectedName);
                                startActivity(updateIntent);
                                break;
                            case 2: // Delete
                                SQLiteDatabase db2 = dbHelper.getWritableDatabase();
                                db2.execSQL("DELETE FROM biodata WHERE name = '" + selectedName + "'");
                                Toast.makeText(MainActivity.this, "Data Deleted", Toast.LENGTH_SHORT).show();
                                displayAllData(); // Refresh the list
                                break;
                        }
                    });
                    builder.create().show();
                }
            });
        }

        cursor.close();
    }

    public void RefreshList() {
        displayAllData();
    }
}