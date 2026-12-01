package com.example.renksayi_2;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

/**
 * Created by anita on 12.3.2017.
 */

public class updateTipAdapter extends  ArrayAdapter<String>{

private final Activity context;
private final String[] web;
    int uzun;
    double boylu;
//private final Integer[] imageId;
public updateTipAdapter(Activity context,
                        String[] web, Integer[] imageId) {
        super(context, R.layout.update_gelir_gider, web);
        this.context = context;
        this.web = web;
        //this.imageId = imageId;

        }
@Override
public View getView(int position, View view, ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View rowView= inflater.inflate(R.layout.update_gelir_gider, null, true);
        //ImageView imageView = (ImageView) rowView.findViewById(R.id.imageUpdateGelirGiderTipi);
        TextView txtTitle = (TextView) rowView.findViewById(R.id.textUpdateGelirGiderTipi);
    //txtTitle.setBackgroundResource(R.drawable.button_base);
        dimens textVD = new dimens();
       int screenHeight = textVD.getScreenHeight(context);
        int screenWidth = textVD.getScreenWidth(context);
        //imageView.setMaxWidth(screenWidth/20);
       // imageView.setMaxHeight(screenWidth/20);
       // txtTitle.setMaxWidth(screenHeight/20);
        //txtTitle.setMaxHeight(screenHeight/5);
    //txtTitle.setMaxWidth(screenHeight/50);
    uzun=(int)Math.sqrt (web.length);

    /////////////15.5.2023 eklemesi, gridin hücre yüksekliği için


    if (uzun == 2) boylu=(2.5);
    else if (uzun==4) boylu=5;
    else if (uzun==6) boylu=7;
    else boylu=uzun+2.1;




    /////////////15.5.2023 eklemesi, gridin hücre yüksekliği için

    ///////buraya koşullu bir ekleme yapabilirim   15.5.2023

    txtTitle.setWidth(screenHeight/14);

    //////////15.5.2023 değişikliği
    // //////////txtTitle.setHeight(screenHeight/(uzun+2));
    //***/////txtTitle.setHeight(screenHeight/(boylu));
    int abc= (int) Math.ceil(screenHeight/boylu);
    txtTitle.setHeight(abc);



        int fortextVWidth = ((screenWidth * 9 / 10) / 4);
        int sabitSize = (int) Math.floor(fortextVWidth/ 250);
        int fortextSize = 12 + (sabitSize * 4);



        txtTitle.setText(web[position]);
    //txtTitle.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
    txtTitle.setTextSize(fortextSize*3/4);
       // imageView.setImageResource(imageId[position]);
        return rowView;
        }
        }
