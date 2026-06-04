package com.example.electricitybillapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView tvId, tvRebate, tvTotal, tvFinal;
    Spinner spMonth;
    EditText etUnit;
    SeekBar seekRebate;

    Button btnCalculate, btnUpdate, btnDelete;

    DBHelper dbHelper;

    int id;

    double totalCharges = 0;
    double finalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DBHelper(this);

        // UI connect
        tvId = findViewById(R.id.tvId);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);

        spMonth = findViewById(R.id.spMonth);
        etUnit = findViewById(R.id.etUnit);
        seekRebate = findViewById(R.id.seekRebate);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        // month spinner setup
        String[] months = {
                "January","February","March","April",
                "May","June","July","August",
                "September","October","November","December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(adapter);

        // get id from history page
        id = getIntent().getIntExtra("id", -1);

        if (id == -1) {
            Toast.makeText(this, "Invalid ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadData();

        seekRebate.setMax(5);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebate.setText(progress + "%");
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculate());

        btnUpdate.setOnClickListener(v -> updateData());

        btnDelete.setOnClickListener(v -> deleteData());
    }

    // =========================
    // LOAD DATA
    // =========================
    private void loadData() {

        Cursor cursor = dbHelper.getOneData(id);

        if (cursor != null && cursor.moveToFirst()) {

            String month = cursor.getString(1);
            int unit = cursor.getInt(2);
            double rebate = cursor.getDouble(4);

            tvId.setText("ID: " + id);
            etUnit.setText(String.valueOf(unit));

            seekRebate.setProgress((int) rebate);
            tvRebate.setText((int) rebate + "%");

            // set spinner selected month
            ArrayAdapter adapter = (ArrayAdapter) spMonth.getAdapter();
            int position = adapter.getPosition(month);
            spMonth.setSelection(position);

            cursor.close();
        }
    }

    // =========================
    // CALCULATE
    // =========================
    private void calculate() {

        String unitText = etUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            etUnit.setError("Enter unit");
            return;
        }

        int unit = Integer.parseInt(unitText);

        double rebate = seekRebate.getProgress() / 100.0;

        if (unit <= 200)
            totalCharges = unit * 0.218;
        else if (unit <= 300)
            totalCharges = (200 * 0.218) + ((unit - 200) * 0.334);
        else if (unit <= 600)
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        else
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);

        finalCost = totalCharges - (totalCharges * rebate);

        tvTotal.setText("Total: RM " + String.format("%.2f", totalCharges));
        tvFinal.setText("Final: RM " + String.format("%.2f", finalCost));
    }

    // =========================
    // UPDATE
    // =========================
    private void updateData() {

        String unitText = etUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            etUnit.setError("Enter unit");
            return;
        }

        String month = spMonth.getSelectedItem().toString();
        int unit = Integer.parseInt(unitText);
        double rebate = seekRebate.getProgress();

        boolean result = dbHelper.updateData(
                id,
                month,
                unit,
                totalCharges,
                rebate,
                finalCost
        );

        if (result) {
            Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
        }
    }

    // =========================
    // DELETE
    // =========================
    private void deleteData() {

        boolean result = dbHelper.deleteData(id);

        if (result) {
            Toast.makeText(this, "Deleted Successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show();
        }
    }
}