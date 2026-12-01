package com.example.renksayi_2;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Timer;
import java.util.TimerTask;

public class Oyunum extends AppCompatActivity {
    String myPlace,zorlukDeger;
    GridView gridviewBeginner,gridView;
    int screenWidth, screenHeight,bittiMi,geriMi,end;
    Integer[] imageRandomSayi = {R.drawable.button_base};
    long startTime;

    forTimer timer0;
    TimerTask timerTask0;
    GifImage gifImageCongrate,gifImageCongrate1,gifImageCongrate2,gifImageCongrate3,gifImageCongrate4,gifImageCongrate5,gifImageTimeEnd,gifImageWrong;
    LinearLayout.LayoutParams endTimeParams;
    MediaPlayer mPlayerWork = new MediaPlayer();
    MediaPlayer mPlayerTrueFalse = new MediaPlayer();
    MediaPlayer mPlayerEnd = new MediaPlayer();
    MediaPlayer mPlayerTimeEnd = new MediaPlayer();
    MediaPlayer mPlayerCongrate = new MediaPlayer();




    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_gelir_gider);
        final Vibrator vibe = (Vibrator) this.getSystemService(Context.VIBRATOR_SERVICE);


        myPlace="Oyun";
        myPlace="hadi be yaw";
        
        //////dimension tanımlama
        dimens textVD = new dimens();
        screenHeight = textVD.getScreenHeight(this);
        screenWidth = textVD.getScreenWidth(this);


        /////layout tanımlama

        int gridLeft, gridHeight, gridWidth, boxLeft, boxHeight, boxWidth, betweenTwo,difference;
        LinearLayout.LayoutParams linearLayoutForGridParams;
        LinearLayout linearLayoutForGrid = null;
        linearLayoutForGrid=new LinearLayout(this);


        ///////-------------grid ve kutu için size tanımlama
        gridLeft = screenWidth / 20;
        gridHeight = (screenHeight / 100) * 100;
        gridWidth = gridHeight;
        boxLeft = 0;
        boxHeight = (screenHeight / 10) * 6;
        boxWidth = boxHeight;
        betweenTwo = screenHeight / 20;



        //////////---------layoutun yapısını tanımlama
        linearLayoutForGridParams = new LinearLayout.LayoutParams(gridWidth, gridHeight);
        linearLayoutForGrid.setBackgroundResource(R.drawable.back_date_paper_deney);
        linearLayoutForGrid.setOrientation(LinearLayout.HORIZONTAL);
        linearLayoutForGridParams.leftMargin = gridLeft;
        //linearLayoutForGrid.setId(1);
        this.addContentView(linearLayoutForGrid,linearLayoutForGridParams);

        //////////////////----------------grid için satır ve sütün sayısı tanımlama
        int beginnerColumnNum = 2;
        int beginnerRowNum = 2;


        /////grid veri dizisi
        final String[] sayilar = new String[4];
        sayilar[0]="a";
        sayilar[1]="b";
        sayilar[2]="c";
        sayilar[3]="d";

        ////grid tanımlama, grid parametre tanımlama
        gridviewBeginner = new GridView(this);
        gridviewBeginner.setNumColumns(beginnerColumnNum);

        ///////adapter çalıştırma
        adaptForGrid(gridviewBeginner, sayilar, imageRandomSayi);

        /////--------------- gridi ekrana eklenmesi
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        linearLayoutForGrid.addView(gridviewBeginner, listParams);
        bittiMi=0;

        ///////------------saat tik tak sesi---------------
        mPlayerWork = MediaPlayer.create(Oyunum.this, R.raw.allworking);
        mPlayerWork.start();
        startTime=System.currentTimeMillis();






        ////////------------timer tanımlama-------------------

        ///+++++timer için bir deneme yapma


        final forTimer timer0 = new forTimer();
        timerTask0= new TimerTask() {
            @Override
            public void run() {



                gridviewBeginner.post(new Runnable() {
                    @Override
                    public void run() {
                        if (bittiMi==0) {
                            ////////---------------zaman dolduğunda yapılması istenenin tanımlandığı yer-------------
                            String textToast111 = "İşaretlediğiniz zaman  numaralı satırdaki   gösterilecektir";
                            Toast toast = Toast.makeText(getApplicationContext(), textToast111, Toast.LENGTH_SHORT);
                            //toast.show();
                            bittiMi=1;
                            vibe.vibrate(300);
                            //////ses efekti
                            mPlayerWork.stop();
                            mPlayerTimeEnd = MediaPlayer.create(Oyunum.this, R.raw.timeended);
                            mPlayerTimeEnd.start();
                            gridviewBeginner.setBackgroundColor(Color.RED);
                            gridviewBeginner.setEnabled(false);
                            gifImageTimeEnd=new GifImage(Oyunum.this);
                            gifImageTimeEnd.setGifImageResource(R.drawable.timeend0);
                            endTimeParams = new LinearLayout.LayoutParams(250,250);
                            endTimeParams.leftMargin=(screenWidth/4);endTimeParams.topMargin=screenHeight/8;

                            gifImageTimeEnd.setLayoutParams(endTimeParams);
                            addContentView(gifImageTimeEnd, endTimeParams);

                        }
                    }
                });
            }
        };
        ////////------------------zorluğa göre geçmesi gereken zamanın tanımlanması ve timer için schedule çalıştırılması
        if(geriMi==1){
            timer0.cancelTimeX();
            //timer0.purge();
        }
        difference= Integer.valueOf((int) Math.pow(2,(Integer.valueOf(1)+2)));

        timer0. scheduleTimer(difference); // 1000 = 1 second.

        //////
        TextView ttttt= new TextView(this);
        ttttt.setTextSize(100);
        ttttt.setTextColor(Color.RED);
        LinearLayout.LayoutParams tl= new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        addContentView(ttttt,tl);
        new CountDownTimer(difference*1000,1000) {

            // 2. parametrede girilen (1000) saniyede bir aşağıdaki işlem yapılsın.
            @Override
            public void onTick(long l) {
                // Her 1 saniyede bir TextView'a kalan değer yazdırılısın.
                // Milisaniye türünden gözükmesin diye 1000'e bölüyoruz.
                ttttt.setText(""+l/1000);
            }

            // Geriye sayım işlemi bittiğinde yapılacak işlem.
            @Override
            public void onFinish() {
                Toast.makeText(Oyunum.this,"bitti", Toast.LENGTH_SHORT);
                //Toast.makeText(this, "Sayım Bitti!", Toast.LENGTH_SHORT).show();
            }
        }.start();









        //////grid için clicklistener
        gridviewBeginner.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                int updatePosition = (int) id;
                int sayim = Integer.valueOf(sayilar[updatePosition]);

            }
        });



    }


    public void adaptForGrid(GridView gridViewUpdatealttip, String[] sayiTipleri, Integer[] randomSayiImages) {
        updateTipAdapter adapter = new
                updateTipAdapter(Oyunum.this, sayiTipleri, randomSayiImages);
        gridViewUpdatealttip.setAdapter(adapter);

    }


    //////////////--------timer için -----------------
    public class forTimer {
        Timer forTime;
        TimerTask forTimeTask;
        int differenceT;

        public void setForTime(Timer forTime) {

        }
        public Timer getForTime() {
            forTime=new Timer(true);
            return forTime;
        }

        public void setForTimeTask(TimerTask forTimeTask) {


        }
        public TimerTask getForTimeTask() {


            forTimeTask = new TimerTask() {
                public void run() {
                    if (bittiMi == 0) {
                        ////////---------------zaman dolduğunda yapılması istenenin tanımlandığı yer-------------
                        String textToast111 = "İşaretlediğiniz zaman  numaralı satırdaki   gösterilecektir";
                        Toast toast = Toast.makeText(getApplicationContext(), textToast111, Toast.LENGTH_SHORT);
                        // toast.show();
                        bittiMi = 1;
                        Vibrator vibeT = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);    //this    .getSystemService(Context.VIBRATOR_SERVICE);
                        vibeT.vibrate(300);
                        //////ses efekti
                        mPlayerWork.stop();
                        mPlayerTimeEnd = MediaPlayer.create(Oyunum.this, R.raw.timeended);
                        mPlayerTimeEnd.start();
                        gridviewBeginner.setBackgroundColor(Color.RED);
                        gridviewBeginner.setEnabled(false);
                        gifImageTimeEnd = new GifImage(Oyunum.this);
                        gifImageTimeEnd.setGifImageResource(R.drawable.timeend0);
                        endTimeParams = new LinearLayout.LayoutParams(250, 250);
                        endTimeParams.leftMargin = (screenWidth / 4);
                        endTimeParams.topMargin = screenHeight / 8;

                        gifImageTimeEnd.setLayoutParams(endTimeParams);
                        addContentView(gifImageTimeEnd, endTimeParams);

                    }
                }
            }
            ;
            return forTimeTask;
        }
        public void cancelTimeX(){
            Timer tm2= new Timer();
            tm2.cancel();
        }

        public void scheduleTimer(int differenceT ){
            this.differenceT=differenceT;
            Timer tm1= new Timer();

            tm1.schedule(timerTask0, Integer.valueOf(differenceT*1000));

            return;
        }
        public void cancelTimeTaskX(){
            forTimeTask.cancel();
        }

    }



}
