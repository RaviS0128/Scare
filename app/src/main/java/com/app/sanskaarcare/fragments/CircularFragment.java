package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.CircularAdapter;
import com.app.sanskaarcare.model.Circular;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class CircularFragment extends Fragment {

    private RecyclerView circularList;
    private RecyclerView.LayoutManager mLayoutManager;
    private Context context;
  //  private SharedPreferences pref;
    private ArrayList<Circular> circulars;
    private CircularAdapter circularAdapter;
    private TextView txtCount;
    private Button prevBtn, nextBtn;
    private User user;
    int pageSize = 0;
    SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.circular_screen,null);
        context = getActivity();
      //  pref = context.getSharedPreferences("MyPref", MODE_PRIVATE);
        circularList = (RecyclerView) view.findViewById(R.id.circularList);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);

        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(context);
        circularList.setLayoutManager(mLayoutManager);
        circularList.setItemAnimator(new DefaultItemAnimator());
        txtCount = (TextView) view.findViewById(R.id.txtCount);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        }else{
            Utils.showNetworkToast(getActivity());
        }
        nextBtn = (Button) view.findViewById(R.id.nextBtn);
        prevBtn = (Button) view.findViewById(R.id.prevBtn);

        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pageSize = pageSize + 10;
                if (Utils.isNetworkAvailable(getActivity())) {
                    getData();
                }else{
                    Utils.showNetworkToast(getActivity());
                }

            }
        });

        prevBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (pageSize >= 10) {
                    pageSize = pageSize - 10;
                    if (Utils.isNetworkAvailable(getActivity())) {
                        getData();
                    }else{
                        Utils.showNetworkToast(getActivity());
                    }
                }
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                isRefresh=true;
                getData();
            }
        });
        return view;
    }

    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if(!isRefresh)
                pDialog.show();
                circulars= new ArrayList<>();
            }

            @Override
            protected String doInBackground(String... strings) {
                CircularJson circularJson = new CircularJson();
                circularJson.setYrid(user.getYrid()+"");
                circularJson.setRowno(pageSize+"");
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.BASE_URL + UrlConfig.circularUrl, new Gson().toJson(circularJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Circular>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    circulars = gson.fromJson(json, type);
                    Log.e("studentInfo>>>>", circulars.size() + "");
                    circularAdapter = new CircularAdapter(context, circulars);
                    circularList.setAdapter(circularAdapter);
                    txtCount.setText("Total Circular: "+circulars.size());
                    if(circulars.size()<10){
                        nextBtn.setEnabled(false);
                    }else{
                        nextBtn.setEnabled(true);
                    }
                    if(pageSize==10){
                        prevBtn.setEnabled(true);
                    }else {
                        prevBtn.setEnabled(false);
                    }
                    pDialog.dismiss();
                    isRefresh=false;
                    swipeRefreshLayout.setRefreshing(false);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

}

class CircularJson{

    private String yrid;
    private String rowno;

    public String getYrid() {
        return yrid;
    }

    public void setYrid(String yrid) {
        this.yrid = yrid;
    }

    public String getRowno() {
        return rowno;
    }

    public void setRowno(String rowno) {
        this.rowno = rowno;
    }
}
