package com.example.laborator4;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class ActivitateAfisareFavorite extends AppCompatActivity {
    List<String> elemente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_afisare_favorite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ListView lvFavorite = findViewById(R.id.lvFavorite);

        SharedPreferences sp;
        sp = getSharedPreferences("sharedPref", MODE_PRIVATE);
        int nr = sp.getInt("nr",0);
        elemente = new ArrayList<>();
        for(int i =0;i<nr;i++)
        {
            elemente.add(sp.getString("obiect" + i,""));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,elemente);
        lvFavorite.setAdapter(adapter);
    }
}