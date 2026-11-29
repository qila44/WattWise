
package com.example.wattwise;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.database.sqlite.SQLiteDatabase;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    DataHelper dbHelper;
    Spinner spinnerMonth;
    SeekBar seekRebate;
    TextView textRebate, textTotal, textFinal;
    EditText editUnit;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    int rebate = 0;
    int unit;
    double total, finalCost;
    String month;

    boolean isCalculated = false;
    int calculatedRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        dbHelper = new DataHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinnerMonth = findViewById(R.id.spinnerMonth);
        seekRebate = findViewById(R.id.seekRebate);
        textRebate = findViewById(R.id.textRebate);
        editUnit = findViewById(R.id.editUnit);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebate = progress;
                textRebate.setText("Rebate: " + rebate + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    public void calculateBill(View view) {

        isCalculated = false;

        String input = editUnit.getText().toString();

        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter electricity usage", Toast.LENGTH_SHORT).show();
            return;
        }

        unit = Integer.parseInt(input);

        if (unit < 1 || unit > 1000) {
            Toast.makeText(this, "Please enter between 1 and 1000 kWh", Toast.LENGTH_SHORT).show();
            return;
        }

        month = spinnerMonth.getSelectedItem().toString();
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

        textTotal.setText(String.format(Locale.US, "RM %.2f", total));
        textFinal.setText(String.format(Locale.US, "RM %.2f", finalCost));
        calculatedRebate = rebate;
        isCalculated = true;
    }

    public void saveBill(View view) {

        if (!isCalculated) {
            Toast.makeText(this, "Please calculate the bill first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!editUnit.getText().toString().equals(String.valueOf(unit))
                || seekRebate.getProgress() != calculatedRebate
                || !spinnerMonth.getSelectedItem().toString().equals(month)) {

            Toast.makeText(this, "Please calculate the bill again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL("INSERT INTO bills(month, unit, rebate, total, finalCost) VALUES('" +
                month + "'," +
                unit + "," +
                calculatedRebate + "," +
                total + "," +
                finalCost + ")");

        Toast.makeText(getApplicationContext(),
                "Bill Successfully Saved",
                Toast.LENGTH_SHORT).show();
    }
    public void openHistory(View view) {
        Intent intent = new Intent(MainActivity.this,
                HistoryActivity.class);
        startActivity(intent);
    }
    public void openAbout(View view) {

        Intent intent = new Intent(MainActivity.this,
                AboutActivity.class);

        startActivity(intent);
    }
}
