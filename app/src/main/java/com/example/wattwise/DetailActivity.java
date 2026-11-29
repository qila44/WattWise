
package com.example.wattwise;

import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    DataHelper dbHelper;

    TextView detailMonth, detailUnit, detailRebate;
    TextView detailTotal, detailFinal;

    Button btnBack, btnEdit, btnDelete;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        dbHelper = new DataHelper(this);

        detailMonth = findViewById(R.id.detailMonth);
        detailUnit = findViewById(R.id.detailUnit);
        detailRebate = findViewById(R.id.detailRebate);
        detailTotal = findViewById(R.id.detailTotal);
        detailFinal = findViewById(R.id.detailFinal);

        btnBack = findViewById(R.id.btnBack);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        billId = getIntent().getIntExtra("id", -1);

        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailActivity.this, EditActivity.class);

            intent.putExtra("id", billId);

            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> deleteBill());

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBill();
    }

    public void loadBill() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);
            int unit = cursor.getInt(2);
            int rebate = cursor.getInt(3);
            double total = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            detailMonth.setText(month);
            detailUnit.setText(unit + " kWh");
            detailRebate.setText(rebate + "%");

            detailTotal.setText(String.format(
                    Locale.US, "RM %.2f", total));

            detailFinal.setText(String.format(
                    Locale.US, "RM %.2f", finalCost));

        } else {

            Toast.makeText(this, "Bill not found",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
        db.close();
    }

    public void deleteBill() {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Delete Bill");

        builder.setMessage(
                "Are you sure you want to delete this bill?");

        builder.setPositiveButton("Delete", (dialog, which) -> {

            SQLiteDatabase db =
                    dbHelper.getWritableDatabase();

            int result = db.delete(
                    "bills",
                    "id = ?",
                    new String[]{String.valueOf(billId)});

            db.close();

            if (result > 0) {

                Toast.makeText(this,
                        "Bill Successfully Deleted",
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Failed to Delete Bill",
                        Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }
}
