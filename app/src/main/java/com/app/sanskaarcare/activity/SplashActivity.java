package com.app.sanskaarcare.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;

import com.google.gson.Gson;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;

public class SplashActivity extends AppCompatActivity {

    private Runnable mRunnable;
    private Handler handler = new Handler();
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_screen);
        String userObj = ScarePrefrences.getPref(this,"user_obj","");
        if(!userObj.equals("")){
            user = new Gson().fromJson(userObj,User.class);
        }

        mRunnable = new Runnable() {
            @Override
            public void run() {

                if(user==null) {
                    Intent mainIntent = new Intent(SplashActivity.this, LoginActivity.class);
                    startActivity(mainIntent);
                    finish();
                }else{
                    Intent mainIntent2 = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(mainIntent2);
                    finish();
                }
            }
        };
        handler.postDelayed(mRunnable, 3000);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        handler.removeCallbacks(mRunnable);
    }
}
