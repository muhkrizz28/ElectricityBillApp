package com.example.electricitybillapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewData;
    DBHelper dbHelper;
    ArrayList<String> listData;
    ArrayList<Integer> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewData = findViewById(R.id.listViewData);
        dbHelper = new DBHelper(this);

        listData = new ArrayList<>();
        idList = new ArrayList<>();

        loadData();

        // CLICK ITEM → OPEN DETAIL
        listViewData.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
                intent.putExtra("id", idList.get(position));
                startActivity(intent);
            }
        });
    }

    private void loadData() {

        Cursor cursor = dbHelper.getAllData();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No Data Found", Toast.LENGTH_SHORT).show();
            return;
        }

        while (cursor.moveToNext()) {

            idList.add(cursor.getInt(0)); // ID

            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);

            listData.add(
                    month + " - RM " +
                            String.format("%.2f", finalCost)
            );
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listData
        );

        listViewData.setAdapter(adapter);
    }
}