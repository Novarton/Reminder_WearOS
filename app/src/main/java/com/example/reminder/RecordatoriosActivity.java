package com.example.reminder;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.wear.widget.WearableRecyclerView;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import androidx.wear.widget.WearableLinearLayoutManager;

public class RecordatoriosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recordatorios);

        WearableRecyclerView recyclerView = findViewById(R.id.listRecordatorios);

        recyclerView.setLayoutManager(new WearableLinearLayoutManager(this));

        ArrayList<String> listaRecordatorios = new ArrayList<>();

        SharedPreferences prefs = getSharedPreferences("recordatorios", MODE_PRIVATE);
        String json = prefs.getString("lista", "[]");

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                listaRecordatorios.add(array.getString(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Adapter simple
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, listaRecordatorios);

        recyclerView.setAdapter(new WearableAdapter(adapter));

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
    }
}
