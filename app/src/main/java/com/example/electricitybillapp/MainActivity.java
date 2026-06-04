package com.example.electricitybillapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText etUnit;
    SeekBar seekRebate;

    TextView tvRebate;
    TextView tvTotal;
    TextView tvFinal;

    Button btnCalculate;
    Button btnSave;
    Button btnHistory;
    Button btnAbout;

    DBHelper dbHelper;

    double totalCharges = 0;
    double finalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        // Connect UI
        spMonth = findViewById(R.id.spMonth);
        etUnit = findViewById(R.id.etUnit);
        seekRebate = findViewById(R.id.seekRebate);

        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Month Spinner
        String[] months = {
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMonth.setAdapter(adapter);

        // Rebate SeekBar
        seekRebate.setMax(5);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                });

        // Buttons
        btnCalculate.setOnClickListener(v -> calculateBill());

        btnSave.setOnClickListener(v -> saveData());

        btnHistory.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            HistoryActivity.class);

            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            AboutActivity.class);

            startActivity(intent);
        });
    }

    // =========================
    // CALCULATE BILL
    // =========================

    private void calculateBill() {

        String unitText =
                etUnit.getText().toString().trim();

        // Validation
        if (unitText.isEmpty()) {

            etUnit.setError("Enter Unit Used");

            return;
        }

        int unit;

        try {

            unit = Integer.parseInt(unitText);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Invalid Unit",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (unit < 1 || unit > 1000) {

            etUnit.setError(
                    "Unit must be between 1 - 1000"
            );

            return;
        }

        double rebate =
                seekRebate.getProgress() / 100.0;

        // TNB Block Rate Calculation
        if (unit <= 200) {

            totalCharges =
                    unit * 0.218;

        } else if (unit <= 300) {

            totalCharges =
                    (200 * 0.218)
                            + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            totalCharges =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + ((unit - 300) * 0.516);

        } else {

            totalCharges =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + (300 * 0.516)
                            + ((unit - 600) * 0.546);
        }

        finalCost =
                totalCharges -
                        (totalCharges * rebate);

        tvTotal.setText(
                "Total Charges : RM "
                        + String.format(
                        "%.2f",
                        totalCharges)
        );

        tvFinal.setText(
                "Final Cost : RM "
                        + String.format(
                        "%.2f",
                        finalCost)
        );
    }

    // =========================
    // SAVE DATA TO SQLITE
    // =========================

    private void saveData() {

        String unitText =
                etUnit.getText().toString().trim();

        if (unitText.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please enter unit used",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (finalCost == 0) {

            Toast.makeText(
                    this,
                    "Please calculate first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String month =
                spMonth.getSelectedItem().toString();

        int unitUsed =
                Integer.parseInt(unitText);

        double rebate =
                seekRebate.getProgress();

        boolean result =
                dbHelper.insertData(
                        month,
                        unitUsed,
                        totalCharges,
                        rebate,
                        finalCost
                );

        if (result) {

            Toast.makeText(
                    this,
                    "Record Saved Successfully",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Failed To Save",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}