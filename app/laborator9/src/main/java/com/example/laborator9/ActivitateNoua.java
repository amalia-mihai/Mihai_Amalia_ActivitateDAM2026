package com.example.laborator9;

import static android.widget.Toast.LENGTH_LONG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ActivitateNoua extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_noua);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String apiKey="";

        EditText etOras = findViewById(R.id.oras_ET);
        TextView tvTemp = findViewById(R.id.tvVreme);
        Spinner spZile = findViewById(R.id.spZile);

        Button btnAPIOras = findViewById(R.id.btnOras);
        btnAPIOras.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Executor executor = Executors.newSingleThreadExecutor();
                Handler handler = new Handler(Looper.myLooper()); //cand handler-ul trimite un Runnable este executat pe main thread(de oriunde ar fi post)
                //handler-ul are un thread asociat

                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        String oras = etOras.getText().toString();
                        Log.i("ActNoua", oras);
                        String link = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey=" + apiKey + "&q=";
                        link = link + oras;
                        try{
                            Log.i("ActNoua",link);
                            URL url = new URL(link);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                            StringBuilder builder = new StringBuilder("");
                            String line= reader.readLine();
                            while(line!=null){
                                builder.append(line);
                                line = reader.readLine();
                            }
                            Log.i("ActNoua", builder.toString());
                            JSONArray vector = new JSONArray(builder.toString());
                            JSONObject obiect = vector.getJSONObject(0);
                            String cheieOras = obiect.getString("Key");

                            Log.i("ActNoua", cheieOras);


                            if(spZile.getSelectedItem().toString().equals("1zi")) {
                                link = "https://dataservice.accuweather.com/forecasts/v1/daily/1day/";
                            } else if(spZile.getSelectedItem().toString().equals("5zile")){
                                link = "https://dataservice.accuweather.com/forecasts/v1/daily/5day/";
                            }

                            link = link + cheieOras + "?metric=true";
                            link = link + "&apikey=" + apiKey;
                            Log.i("ActNoua", link);
                            url = new URL(link);
                            conn = (HttpURLConnection) url.openConnection();
                            reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                            builder = new StringBuilder("");
                            line = reader.readLine();
                            while (line != null) {
                                builder.append(line);
                                line = reader.readLine();
                            }
                            Log.i("ActNoua", builder.toString());


                            obiect = new JSONObject(builder.toString());
                            JSONArray forecasts = obiect.getJSONArray("DailyForecasts");
                            JSONObject forecast = forecasts.getJSONObject(0);
                            JSONObject temp = forecast.getJSONObject("Temperature");
                            JSONObject min = temp.getJSONObject("Minimum");
                            String tempMin = min.getString("Value");
                            JSONObject max = temp.getJSONObject("Maximum");
                            String tempMax = max.getString("Value");
                            String textVreme = "min:" + tempMin + ", max:" + tempMax;

                            if(spZile.getSelectedItem().toString().equals("5zile")){
                                for(int i = 1; i<5;i++){
                                    forecast = forecasts.getJSONObject(i);
                                    temp = forecast.getJSONObject("Temperature");
                                    min = temp.getJSONObject("Minimum");
                                    tempMin = min.getString("Value");
                                    max = temp.getJSONObject("Maximum");
                                    tempMax = max.getString("Value");
                                    textVreme += "\nmin:" + tempMin + ", max:" + tempMax;  //modif => nu mai e effectively final
                                    Log.i("ActNoua", textVreme);
                                }
                            }
                            //thread-ul secundar in Logcat: pool-4-thread-1

                            //comp UI=> create si gestionate doar de thread-ul principal (altfel ar aparea er de sincronizare)
                            //intr-un thread secundar nu se pot modifica comp UI(Toast-uri, TextView-uri)
                            //doar HTTP, JSON etc

                            final String textFinal = textVreme; //nu se mai modif dupa init (=constanta)
                            //merge si daca e fara final (=> o sa fie effectively final)
                            handler.post(new Runnable() {       //clasa interna anonima
                                @Override
                                public void run() {
                                    Toast.makeText(getApplicationContext(), cheieOras, Toast.LENGTH_SHORT).show();
                                    tvTemp.setText(textFinal); //o var poate fi fol intr-o cls interna daca e final sau effectively final
                                    //effectively final => nu e declarata final si nu e modif dupa init!!! (cheieOras)
                                }
                                //post trimite acel Runnable in coada de mesaje a thread-ului asociat handler-ului
                                //aici codul se executa pe main thread (=> se pot modif comp UI)
                                //handler-ul trimite rezultatele de la executor(din background) catre main thread
                            });
                        } catch (IOException | JSONException e) {
                            throw new RuntimeException(e);
                        }


                    }
                });
            }
        });
    }
}