package com.example.laborator4;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;
import java.util.Map;

public class ActivitateSetari extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_setari);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etDimText = findViewById(R.id.etDimText);
        Spinner spCuloare = findViewById(R.id.spCuloare);

        Map<String, Integer> mapCulori = new HashMap<>();
        mapCulori.put("Negru", Color.BLACK);
        mapCulori.put("Rosu", Color.RED);
        mapCulori.put("Albastru", Color.BLUE);

        Button btnSalvarePref = findViewById(R.id.btnSalvarePref);
        btnSalvarePref.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int dimText = Integer.parseInt(etDimText.getText().toString());
                int culoare = mapCulori.get(spCuloare.getSelectedItem());

                SharedPreferences sp;
                sp = getSharedPreferences("sharedPref", MODE_PRIVATE);  //trebuie sa fie o activitate (cu context)
                SharedPreferences.Editor editor = sp.edit();
                editor.putInt("culoare", culoare);
                editor.putInt("dimText", dimText);
                editor.commit();
                finish();
            }
        });
    }
}