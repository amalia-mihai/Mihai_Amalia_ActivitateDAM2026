package com.example.laborator4;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class Setari {
    public static void aplicaSetari(View v, Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences("sharedPref", Context.MODE_PRIVATE);//nu merge fara context (getSharedPref e met a clasei context, activity extinde context)
        int dim = sp.getInt("dimText", 12);
        int culoare = sp.getInt("culoare", Color.BLACK);
        Log.i("Setari",dim + " " + culoare);
        aplica(v, dim, culoare);
    }

    private static void aplica(View v, int dim, int culoare) {
        if (v instanceof TextView) {
            ((TextView) v).setTextSize(dim);
            ((TextView) v).setTextColor(culoare);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                aplica(g.getChildAt(i), dim, culoare);
            }
        }
    }
}
