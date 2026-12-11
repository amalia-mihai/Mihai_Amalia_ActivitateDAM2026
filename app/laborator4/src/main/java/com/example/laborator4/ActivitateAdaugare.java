package com.example.laborator4;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ActivitateAdaugare extends AppCompatActivity {
    private Masina masina = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_adaugare);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent it = getIntent();
        if(it.hasExtra("masina")){
            masina = it.getParcelableExtra("masina");
            EditText etMarca = findViewById(R.id.marca_ET);
            EditText etModel = findViewById(R.id.model_ET);
            Spinner spCombustibil = findViewById(R.id.combustibil_spinner);
            RatingBar rbRecenzii = findViewById(R.id.recenzii_RB);
            CheckBox cbNoua = findViewById(R.id.noua_CB);
            Switch swDisponibila = findViewById(R.id.disponibila_switch);

            etMarca.setText(masina.getMarca());
            etModel.setText(masina.getModel());

            String combustibil = masina.getTipCombustibil();
            ArrayAdapter<String> adapter = (ArrayAdapter<String>) spCombustibil.getAdapter();
            int pozitie = adapter.getPosition(combustibil);
            if (pozitie >= 0) {
                spCombustibil.setSelection(pozitie);
            }
            rbRecenzii.setRating(masina.getRecenzieClienti());
            cbNoua.setChecked(masina.getEsteNoua());
            swDisponibila.setChecked(masina.getEsteDisponibila());
        }
    }

    public void trimitereInstanta(View view) {
        EditText etMarca = findViewById(R.id.marca_ET);
        EditText etModel = findViewById(R.id.model_ET);
        Spinner spCombustibil = findViewById(R.id.combustibil_spinner);
        RatingBar rbRecenzii = findViewById(R.id.recenzii_RB);
        CheckBox cbNoua = findViewById(R.id.noua_CB);
        Switch swDisponibila = findViewById(R.id.disponibila_switch);

        String marca = etMarca.getText().toString();
        String model = etModel.getText().toString();
        String tipCombustibil = spCombustibil.getSelectedItem().toString();
        Float recenzii = rbRecenzii.getRating();
        Boolean esteNoua = cbNoua.isChecked();
        Boolean esteDisponibila = swDisponibila.isChecked();

        //Log.i("Test", masina.toString());


        BazaDate bazaDate = Room.databaseBuilder(getApplicationContext(), BazaDate.class,"bazaDate").build();

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if(masina == null){
                    masina = new Masina(marca, model, tipCombustibil, recenzii, esteDisponibila, esteNoua);
                    bazaDate.masinaDAO().insert(masina);
                }else{
                    masina.setMarca(marca);
                    masina.setModel(model);
                    masina.setTipCombustibil(tipCombustibil);
                    masina.setRecenzieClienti(recenzii);
                    masina.setEsteDisponibila(esteDisponibila);
                    masina.setEsteNoua(esteNoua);

                    bazaDate.masinaDAO().updateMasina(masina);
                }

                try {
                    FileOutputStream fos;
                    fos = openFileOutput("fisier", MODE_PRIVATE);
                    String text = masina.toString() + "\n";
                    fos.write(text.getBytes());
                    fos.close();
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }

                Intent it = new Intent();
                Bundle bundle = new Bundle();
                bundle.putParcelable("masina", masina);

                it.putExtras(bundle); //putExtras pt bundle, putExtra pt int, string etc.
                setResult(RESULT_OK, it);
                finish();
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        Setari.aplicaSetari(findViewById(android.R.id.content),this); //container cu tot continutul activitatii (un copil => linearlayout ul)
        //android.R.id.content scris la fel pt toate activitatile dar duce la view diferit (findViewById cauta in activitatea curenta)
    }
}