
package com.example.wattwise;

import android.os.Bundle;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class EditActivity extends AppCompatActivity {

    DataHelper dbHelper;

    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekRebate;
    TextView textRebate, textTotal, textFinal;

    int billId;
    int unit, rebate;
    double total, finalCost;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.editSpinnerMonth);
        editUnit = findViewById(R.id.editBillUnit);
        seekRebate = findViewById(R.id.editSeekRebate);
        textRebate = findViewById(R.id.editTextRebate);
        textTotal = findViewById(R.id.editTextTotal);
        textFinal = findViewById(R.id.editTextFinal);

        Button btnRecalculate = findViewById(R.id.btnRecalculate);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnCancel = findViewById(R.id.btnCancel);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                                                  int progress,
                                                  boolean fromUser) {

                        textRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        billId = getIntent().getIntExtra("id", -1);

        loadBill();

        btnRecalculate.setOnClickListener(v -> calculateBill());

        btnUpdate.setOnClickListener(v -> updateBill());

        btnCancel.setOnClickListener(v -> finish());
    }

    public void loadBill() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);

            for (int i = 0; i < months.length; i++) {

                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }

            editUnit.setText(cursor.getString(2));

            seekRebate.setProgress(cursor.getInt(3));

            textRebate.setText(
                    "Rebate: " + cursor.getInt(3) + "%");

            textTotal.setText(String.format(
                    Locale.US, "RM %.2f", cursor.getDouble(4)));

            textFinal.setText(String.format(
                    Locale.US, "RM %.2f", cursor.getDouble(5)));

        } else {

            Toast.makeText(this, "Bill not found",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
        db.close();
    }

    public boolean calculateBill() {

        String input = editUnit.getText().toString().trim();

        if (input.isEmpty()) {

            editUnit.setError("Please enter electricity usage");
            return false;
        }

        try {
            unit = Integer.parseInt(input);
        } catch (NumberFormatException e) {

            editUnit.setError("Please enter a valid number");
            return false;
        }

        if (unit < 1 || unit > 1000) {

            editUnit.setError("Enter units between 1 and 1000");
            return false;
        }

        rebate = seekRebate.getProgress();

        if (unit <= 200) {

            total = unit * 0.218;

        } else if (unit <= 300) {

            total = (200 * 0.218)
                    + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);

        } else {

            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }

        finalCost = total - (total * rebate / 100.0);

        textTotal.setText(
                String.format(Locale.US, "RM %.2f", total));

        textFinal.setText(
                String.format(Locale.US, "RM %.2f", finalCost));

        return true;
    }

    public void updateBill() {

        if (!calculateBill()) {
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("unit", unit);
        values.put("rebate", rebate);
        values.put("total", total);
        values.put("finalCost", finalCost);

        int result = db.update(
                "bills",
                values,
                "id = ?",
                new String[]{String.valueOf(billId)});

        db.close();

        if (result > 0) {

            Toast.makeText(this, "Bill Successfully Updated",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this, "Failed to Update Bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
