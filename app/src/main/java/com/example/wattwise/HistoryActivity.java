
package com.example.wattwise;

import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    String[] bills;
    int[] billIds;
    ListView listBills;
    Cursor cursor;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        dbHelper = new DataHelper(this);


        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    public void RefreshList() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery("SELECT * FROM bills", null);

        bills = new String[cursor.getCount()];
        billIds = new int[cursor.getCount()];

        cursor.moveToFirst();

        for (int cc = 0; cc < cursor.getCount(); cc++) {

            cursor.moveToPosition(cc);

            billIds[cc] = cursor.getInt(0);

            bills[cc] = cursor.getString(1)
                    + " - "
                    + String.format(Locale.US,
                    "RM %.2f", cursor.getDouble(5));
        }

        listBills = findViewById(R.id.listBills);

        listBills.setAdapter(new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                bills));

        listBills.setOnItemClickListener((parent, view, position, id) -> {

            Intent intent = new Intent(HistoryActivity.this,
                    DetailActivity.class);

            intent.putExtra("id", billIds[position]);

            startActivity(intent);
        });

        cursor.close();
    }
}
