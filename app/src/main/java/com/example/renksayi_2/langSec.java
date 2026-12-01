package com.example.renksayi_2;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class langSec extends AppCompatActivity implements View.OnClickListener {

    RelativeLayout rl;
    RelativeLayout relativeLayoutLang;
    RelativeLayout.LayoutParams layoutParamsLangLay;
    RelativeLayout.LayoutParams buttonParam ;
    ImageButton imageButton;
    String gelen;
    String intentTipi;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
       // this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        /////////////-----------gelen intent bilgisi alma-------------
        Intent intentTut = getIntent();
        gelen = intentTut.getStringExtra("intentTipi");



        relativeLayoutLang=new RelativeLayout(this);
        layoutParamsLangLay= new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        relativeLayoutLang.setLayoutParams(layoutParamsLangLay);
        relativeLayoutLang.setBackgroundColor(Color.RED);
        addContentView(relativeLayoutLang,layoutParamsLangLay);

        imageButton= new ImageButton(this);
        imageButton.setBackgroundColor(Color.GREEN);

        buttonParam= new RelativeLayout.LayoutParams(200,200);
        imageButton.setLayoutParams(buttonParam);

        relativeLayoutLang.addView(imageButton,buttonParam);
        imageButton.setOnClickListener(this);

        imageButton.setId(1);
    }

    @Override
    public void onClick(View v) {
        int buttonNo=v.getId();
        int ddd=buttonNo*2;

        //////////////---------------  butonlar ekrandan silme-------------
      /*  this.onEnterAnimationComplete();
        ViewGroup viewHolder = (ViewGroup)imageButton.getParent();
        viewHolder.removeView(imageButton);

        if(((RelativeLayout)relativeLayoutLang ).getChildCount() > 0)
        {((RelativeLayout) relativeLayoutLang).removeAllViews();}
*/
        Intent intentTutDonus = new Intent();
        String intentTipi="Language";
        intentTutDonus.putExtra("tipDonus", intentTipi);


        setResult(Activity.RESULT_OK, intentTutDonus);
        finish();

    }
}
