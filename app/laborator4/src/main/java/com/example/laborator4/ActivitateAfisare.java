package com.example.laborator4;

import android.app.ComponentCaller;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ActivitateAfisare extends AppCompatActivity {

    private MasinaAdapter adapter = null;
    private ArrayList<Masina> elemente;
    private int idModificat = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_afisare);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent it = getIntent();
        Bundle bundle = it.getExtras();
        //elemente = new ArrayList<>(bundle.getParcelableArrayList("lista"));
        elemente = new ArrayList<>();
        ListView lvObiecte = findViewById(R.id.lista_obiecte_LV);
        EditText etCautareModel = findViewById(R.id.etCautare);
        Button btnCautare = findViewById(R.id.btnCautare);

        BazaDate bazaDate = Room.databaseBuilder(getApplicationContext(),BazaDate.class,"bazaDate").build();

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.myLooper());

        executor.execute(new Runnable() {
            @Override
            public void run() {
                elemente.addAll(bazaDate.masinaDAO().selectALL());
                adapter = new MasinaAdapter(elemente, getApplicationContext(), R.layout.item_layout);

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        lvObiecte.setAdapter(adapter);
                    }
                });
            }
        });

//        ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                this,
//                android.R.layout.simple_list_item_1,
//                elemente
//        );


        lvObiecte.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intentModifica = new Intent(getApplicationContext(), ActivitateAdaugare.class);
                intentModifica.putExtra("masina", elemente.get(position));
                idModificat = position;
                startActivityForResult(intentModifica, 209);
                Toast.makeText(getApplicationContext(), elemente.get(position).toString(), Toast.LENGTH_SHORT).show();
            }
        });

        lvObiecte.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                SharedPreferences sp;
                sp = getSharedPreferences("sharedPref", MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();
                int nr = sp.getInt("nr",0);
                editor.putString("obiect" + nr, elemente.get(position).toString());
                nr++;
                editor.putInt("nr", nr);
                editor.commit();

//                executor.execute(new Runnable() {
//                    @Override
//                    public void run() {
//                        bazaDate.masinaDAO().deleteMasina(elemente.get(position));
//                        elemente.remove(position);
//
//                        handler.post(new Runnable() {
//                            @Override
//                            public void run() {
//                                adapter.notifyDataSetChanged();
//                            }
//                        });
//                    }
//                });
                adapter.notifyDataSetChanged();

                Intent it = new Intent();
                it.putExtra("listaRez", elemente);
                setResult(RESULT_OK, it);
                //finish(); //intoarcere in MainActivity
                //fara finish(), cu butonul back se intoarce si se modif lista (pt ca result ul este ok)

                return true;
            }
        });

        btnCautare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String modelCautat = etCautareModel.getText().toString();
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        elemente.clear();
                        elemente.addAll(bazaDate.masinaDAO().selectModel(modelCautat));

                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                });
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data, @NonNull ComponentCaller caller) {
        super.onActivityResult(requestCode, resultCode, data, caller);
        if(resultCode == RESULT_OK){
            if(requestCode == 209){
                elemente.set(idModificat, data.getParcelableExtra("masina"));
                adapter.notifyDataSetChanged();

                Intent it = new Intent();
                it.putExtra("listaRez", elemente);
                setResult(RESULT_OK, it);
                //pt modificat lista init dupa modificare obiect
                //mai multe setResult() => pastrat ultimul
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Setari.aplicaSetari(findViewById(android.R.id.content),this);
    }
    //intors cu back => activitatea e distrusa
    //apasat butonul pt activitatea de afisare => MainActivity in onStop (nu e distrusa)
}