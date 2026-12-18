package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.activity.ForgotPassword;
import com.app.sanskaarcare.adapter.ActivityAdapter;
import com.app.sanskaarcare.model.Activity;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

import static android.content.Context.MODE_PRIVATE;

public class ActivityFragment extends Fragment implements View.OnClickListener {

    private RecyclerView.LayoutManager mLayoutManager;
    private ArrayList<Activity> activityArrayList = new ArrayList<>();
    private Context context;
    private ActivityJson activityJson;
    private ActivityAdapter activityAdapter;
    private RecyclerView activityList;
    private SharedPreferences pref;
    private int monthInt;
    private TextView monthTv;
    private ImageView previousArrow, nextArrow;
    private HashMap<Integer, String> monthData;
    private User user;
    private SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_screen, null);

        context = getActivity();
        pref = context.getSharedPreferences("MyPref", MODE_PRIVATE);

        previousArrow = (ImageView) view.findViewById(R.id.previousArrow);
        nextArrow = (ImageView) view.findViewById(R.id.nextArrow);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);
        previousArrow.setOnClickListener(this);
        nextArrow.setOnClickListener(this);
        Date date = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        monthInt = cal.get(Calendar.MONTH);
        monthData = setMonthData();

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        monthTv = (TextView) view.findViewById(R.id.monthTv);


        activityList = (RecyclerView) view.findViewById(R.id.activityList);

        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(context);
        activityList.setLayoutManager(mLayoutManager);
        activityList.setItemAnimator(new DefaultItemAnimator());
        initView(view);
        if (Utils.isNetworkAvailable(getActivity()))
        getData(monthInt);
        else{
            Utils.showToast(getActivity(),getResources().getString(R.string.internet));
        }
        //setUpActionBar();

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                isRefresh=true;
                getData(monthInt);
            }
        });
        return view;
    }

    public void setUpActionBar(){
        Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.back_small);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getActivity().onBackPressed();
            }
        });
    }

    public void initView(View view) {

        Log.e("Current month int  ", monthInt + "");


    }


    public void getData(final int monthInt) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if(!isRefresh)
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {


                activityJson = new ActivityJson();
                activityJson.setMonthint(monthInt + "");
                if(user.getRolename().equalsIgnoreCase("Teacher")){
                    activityJson.setClassid("0");
                }else{
                    activityJson.setClassid(user.getClassid());
                }
               // activityJson.setClassid(user.getClassid());
                activityJson.setYrid(user.getYrid()+"");
                Log.e("body =====", new Gson().toJson(activityJson));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.BASE_URL + UrlConfig.activityUrl, new Gson().toJson(activityJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    activityArrayList.clear();
                    JSONObject obj = new JSONObject(s);
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Activity>>() {
                    }.getType();
                    if (obj.getJSONArray("responseData").toString() != null) {
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        activityArrayList = gson.fromJson(json, type);
                        activityAdapter = new ActivityAdapter(context, activityArrayList);
                        activityList.setAdapter(activityAdapter);
                        monthTv.setText(monthData.get(monthInt));
                        if (activityArrayList.size() == 0) {
                            pDialog.dismiss();
                            monthTv.setText(monthData.get(monthInt));
                        }
                    } else {
                        pDialog.dismiss();
                        activityAdapter = new ActivityAdapter(context, activityArrayList);
                        activityList.setAdapter(activityAdapter);
                        monthTv.setText(monthData.get(monthInt));
                    }
                    pDialog.dismiss();
                    isRefresh=false;
                    swipeRefreshLayout.setRefreshing(false);

                } catch (JSONException e) {
                    e.printStackTrace();
                    pDialog.dismiss();
                    activityAdapter = new ActivityAdapter(context, activityArrayList);
                    activityList.setAdapter(activityAdapter);
                    monthTv.setText(monthData.get(monthInt));
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public HashMap<Integer, String> setMonthData() {

        HashMap<Integer, String> monthData = new HashMap<>();
        monthData.put(1, "January");
        monthData.put(2, "February");
        monthData.put(3, "March");
        monthData.put(4, "April");
        monthData.put(5, "May");
        monthData.put(6, "June");
        monthData.put(7, "July");
        monthData.put(8, "August");
        monthData.put(9, "September");
        monthData.put(10, "October");
        monthData.put(11, "November");
        monthData.put(12, "December");

        return monthData;

    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {

            case R.id.previousArrow:
                if (monthInt != 1) {
                    monthInt = monthInt - 1;
                    //getData(monthInt);
                    if (Utils.isNetworkAvailable(getActivity()))
                        getData(monthInt);
                    else{
                        Utils.showToast(getActivity(),getResources().getString(R.string.internet));
                    }
                    initView(v);
                    Log.e("month int ====", +monthInt + "");
                }
                break;

            case R.id.nextArrow:
                if (monthInt < 12) {
                    monthInt = monthInt + 1;
                  //  getData(monthInt);
                    if (Utils.isNetworkAvailable(getActivity()))
                        getData(monthInt);
                    else{
                        Utils.showToast(getActivity(),getResources().getString(R.string.internet));
                    }
                    initView(v);
                    Log.e("month int ====", +monthInt + "");
                }
                break;
        }
    }
}

class ActivityJson {

    private String monthint;
    private String yrid;
    private String classid;

    public String getMonthint() {
        return monthint;
    }

    public void setMonthint(String monthint) {
        this.monthint = monthint;
    }

    public String getYrid() {
        return yrid;
    }

    public void setYrid(String yrid) {
        this.yrid = yrid;
    }

    public String getClassid() {
        return classid;
    }

    public void setClassid(String classid) {
        this.classid = classid;
    }
}
