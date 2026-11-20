package com.example.laborator4;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ActivitateAfisareImg extends AppCompatActivity {
    private MasinaImgAdapter adapter = null;
    private List<Bitmap> imagini = new ArrayList<>();
    private List<ImagineMasina> lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate_afisare_img);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        List<String> linkuriImagini = new ArrayList<>();
        linkuriImagini.add("https://www.serus-renault.ro/image/articles/20210716135847.jpg");
        linkuriImagini.add("https://static.bcchauto.ro/blog/311/suzuki-vitara-hybrid-14-min.jpg");
        linkuriImagini.add("https://carmatik-images.fra1.cdn.digitaloceanspaces.com/askkar/aa/IMG-3-article-2048x2048.jpg");
        linkuriImagini.add("https://pixnio.com/free-images/2018/11/27/2018-11-27-15-44-25.jpg");
        linkuriImagini.add("https://gadget.ro/wp-content/uploads/2021/06/kia-sportahe.png");

        ListView lvImagini = findViewById(R.id.imagini_LV);

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.myLooper());
        executor.execute(new Runnable() {
            @Override
            public void run() {
                for(String link: linkuriImagini){
                    HttpURLConnection con = null;
                    try{
                        URL url = new URL(link);
                        con = (HttpURLConnection) url.openConnection();
                        InputStream is = con.getInputStream();
                        imagini.add(BitmapFactory.decodeStream(is));

                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        lista = new ArrayList<>();
                        lista.add(new ImagineMasina("Imagine1", imagini.get(0), "https://www.renault.ro/"));
                        lista.add(new ImagineMasina("Imagine2", imagini.get(1),"https://www.suzuki.ro/"));
                        lista.add(new ImagineMasina("Imagine3", imagini.get(2),"https://www.citroen.ro/"));
                        lista.add(new ImagineMasina("Imagine4", imagini.get(3),"https://www.bmw.ro/ro/index.html"));
                        lista.add(new ImagineMasina("Imagine5", imagini.get(4),"https://www.kia.ro/"));

                        adapter = new MasinaImgAdapter(lista, getApplicationContext(), R.layout.layout_imagine);
                        lvImagini.setAdapter(adapter);
                    }
                });
            }
        });

        lvImagini.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent it = new Intent(getApplicationContext(), ActivitateWebView.class);
                it.putExtra("link", lista.get(position).getLink());
                startActivity(it);
            }
        });
    }
}