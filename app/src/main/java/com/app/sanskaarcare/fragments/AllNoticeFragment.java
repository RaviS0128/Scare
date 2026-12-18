package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.AllNoticeAdapter;
import com.app.sanskaarcare.adapter.ThoughtAdapter;
import com.app.sanskaarcare.model.Notices;
import com.app.sanskaarcare.model.Thought;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class AllNoticeFragment extends Fragment {

    private DatePicker eventDatePicker;
    private RecyclerView allNoticeList;
    private RecyclerView.LayoutManager mLayoutManager;
    private AllNoticeAdapter mAdapter;
    private ArrayList<Integer> alImage;
    private ArrayList<Notices> dataList = new ArrayList<>();
    private Button nextBtn, prevBtn;
    private TextView txtCount;
    private int pageSize =0;

    private static final String KEY_MOVIE_TITLE = "key_title";
    private boolean isRefresh=false;


    public static AllNoticeFragment newInstance(String movieTitle) {
        AllNoticeFragment fragmentThought = new AllNoticeFragment();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentThought.setArguments(args);

        return fragmentThought;
    }

    User user;
    SwipeRefreshLayout swipeRefreshLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.allnotice_screen, null);

        // Calling the RecyclerView
        allNoticeList = (RecyclerView) view.findViewById(R.id.allNoticeList);
        allNoticeList.setHasFixedSize(true);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        allNoticeList.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());

        txtCount = (TextView) view.findViewById(R.id.txtCount);
        nextBtn = (Button) view.findViewById(R.id.nextBtn);
        prevBtn = (Button) view.findViewById(R.id.prevBtn);
        prevBtn.setEnabled(false);

        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pageSize = pageSize + 10;
                if (Utils.isNetworkAvailable(getActivity())) {
                    getData();
                } else {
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
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }
                }
            }
        });


        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        } else {
            Utils.showNetworkToast(getActivity());
        }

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
                dataList = new ArrayList<>();
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if (pDialog != null&&!isRefresh)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setRowno(pageSize);
                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody( UrlConfig.ALL_NOTICE, new Gson().toJson(user1));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Notices>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    dataList = gson.fromJson(json, type);
                    Log.e("studentInfo>>>>", dataList.size() + "");
                    mAdapter = new AllNoticeAdapter(getActivity(), dataList);
                    allNoticeList.setAdapter(mAdapter);

                    txtCount.setText("Total Notices : "+dataList.size() + "");
                    if(dataList.size()<10){
                        nextBtn.setEnabled(false);
                    }else{
                        nextBtn.setEnabled(true);
                    }
                    if(pageSize==10){
                        prevBtn.setEnabled(true);
                    }else {
                        prevBtn.setEnabled(false);
                    }
                    isRefresh=false;
                    swipeRefreshLayout.setRefreshing(false);
                    pDialog.dismiss();


                } catch (JSONException e) {
                    e.printStackTrace();
                }

                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }
}
