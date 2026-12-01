package com.example.renksayi_2;
import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;


import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import android.util.Log;
import android.view.View;

import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.DialerFilter;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.security.AccessController;

public class MainActivity extends Activity {

    private static final int REQUEST_USER=100;

    public String intentDonus,intentDonusB;
    String myPlace;
   String DATABASE_NAME="Modpoints.db";
    TextView textView;
    RelativeLayout.LayoutParams tParam;
    View view;
    


    @SuppressLint("ResourceType")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        //langSecimi();
        textView = new TextView(this);
        textView.setTextSize(100);
        textView.setText("bitti");
        Typeface tf=Typeface.createFromAsset(getAssets(),"fonts/aguafina_script.xml");
        textView.setTypeface(tf);
        tParam=new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        //addContentView(textView,tParam);

        //Intent oyun=new Intent(this,Oyunum.class);
       // startActivity(oyun);



        /*view= findViewById(R.id.activity_main);
        int nightModeFlags = view .getContext().getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;

        switch (nightModeFlags) {
            case Configuration.UI_MODE_NIGHT_YES:
                Log.e(TAG, "onClick: NIGHT YES ");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast toast1 = Toast.makeText(getApplicationContext(), "XXXXXXXXXXXXXXXXXXXXX", Toast.LENGTH_SHORT);
                toast1.show();
                textView = new TextView(this);
                textView.setText("XXXXXXXXXXXXXXXXXxx");
                tParam=new RelativeLayout.LayoutParams(200,200);
                addContentView(textView,tParam);
                break;
            case Configuration.UI_MODE_NIGHT_NO:
                Log.e(TAG, "onClick: LIGHT");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast toast = Toast.makeText(getApplicationContext(), "naberjsdsakdlsakdsalkdaslkdsadksa", Toast.LENGTH_SHORT);
                 toast.show();

                break;
            case Configuration.UI_MODE_NIGHT_UNDEFINED:
                //   doStuff();
                break;
        }
*/
    }
/*    private void langSecimi(){
        Intent intLangSec= new Intent(this, langSec.class);

        intentDonus="Dil";
        intLangSec.putExtra("intentTipi",intentDonus);
        startActivityForResult(intLangSec,REQUEST_USER);
    }*/




}