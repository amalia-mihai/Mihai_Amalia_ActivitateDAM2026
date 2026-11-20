package com.example.laborator4;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class MasinaImgAdapter extends BaseAdapter {
    private List<ImagineMasina> imagini;
    private Context ctx;
    private int idRes;

    public MasinaImgAdapter(List<ImagineMasina> imagini, Context ctx, int idRes) {
        this.imagini = imagini;
        this.ctx = ctx;
        this.idRes = idRes;
    }

    @Override
    public int getCount() {
        return imagini.size();
    }

    @Override
    public Object getItem(int position) {
        return imagini.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(ctx);
        View v = inflater.inflate(idRes, parent, false);

        ImageView imgIV = v.findViewById(R.id.imagine_IV);
        TextView textImgTV = v.findViewById(R.id.textImg_TV);

        ImagineMasina imgMasina = (ImagineMasina) getItem(position);

        imgIV.setImageBitmap(imgMasina.getImagine());
        textImgTV.setText(imgMasina.getTextAfisat());
        return v;
    }
}

