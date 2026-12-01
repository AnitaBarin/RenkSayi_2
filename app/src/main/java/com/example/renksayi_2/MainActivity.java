package com.example.renksayi_2;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;


import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.view.View;

import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.DialerFilter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int REQUEST_USER=100;

    public String intentDonus,intentDonusB;
    String myPlace;
   String DATABASE_NAME="Modpoints.db";
    TextView textView;
    RelativeLayout.LayoutParams tParam;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        //this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        //langSecimi();
        textView = new TextView(this);
        textView.setText("bitti");
        tParam=new RelativeLayout.LayoutParams(200,200);
        addContentView(textView,tParam);

        Intent oyun=new Intent(this,Oyunum.class);
        startActivity(oyun);



    }
    private void langSecimi(){
        Intent intLangSec= new Intent(this, langSec.class);

        intentDonus="Dil";
        intLangSec.putExtra("intentTipi",intentDonus);
        startActivityForResult(intLangSec,REQUEST_USER);
    }




}