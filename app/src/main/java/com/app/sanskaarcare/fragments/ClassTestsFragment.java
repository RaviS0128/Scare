package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.ClassTestAdapter;
import com.app.sanskaarcare.model.ClassTests;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class ClassTestsFragment extends Fragment {

    private DatePicker eventDatePicker;
    private RecyclerView teacherRecyclerView;
    private RecyclerView classMatRecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private ClassTestAdapter mAdapter;
    private ArrayList<Integer> alImage;
    private ArrayList<ClassTests> dataList;
    private TextView totalSize;
    SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

    private static final String KEY_MOVIE_TITLE = "key_title";


    public static ClassTestsFragment newInstance(String movieTitle) {
        ClassTestsFragment fragmentAssignment = new ClassTestsFragment();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentAssignment.setArguments(args);

        return fragmentAssignment;
    }

    User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.class_tests_screen,null);
        dataList = new ArrayList<>();
        alImage = new ArrayList<>(Arrays.asList(R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image));
        //totalSize = (TextView) view.findViewById(R.id.totalSize);
        // Calling the RecyclerView
        teacherRecyclerView = (RecyclerView) view.findViewById(R.id.testList);
        teacherRecyclerView.setHasFixedSize(true);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);
        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        teacherRecyclerView.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);
        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());

        mAdapter = new ClassTestAdapter(getActivity(), dataList,user);
        teacherRecyclerView.setAdapter(mAdapter);
        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        }else{
            Utils.showNetworkToast(getActivity());
        }
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                isRefresh=true;
                getData();
            }
        });
       // classMatRecyclerView.setAdapter(mAdapter);
        return view;
    }

    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if(pDialog!=null&&!isRefresh)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setUserid(user.getUserid());
                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_CLASS_TESTS, new Gson().toJson(user1));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {
                if(pDialog!=null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<ClassTests>() {
                    }.getType();
                    //String json = obj.getJSONArray("responseData").get(0).toString();
                    //System.out.println(json);
                    JSONArray dataArray = obj.getJSONArray("responseData");

                    if (dataArray != null && dataArray.length() != 0) {
                        for (int i = 0; i < dataArray.length(); i++) {
                            String json = dataArray.getJSONObject(i).toString();
                            ClassTests thought = gson.fromJson(json, type);
                            dataList.add(thought);

                        }
                        mAdapter = new ClassTestAdapter(getActivity(), dataList,user);
                        teacherRecyclerView.setAdapter(mAdapter);
                       // mAdapter.refreshList(dataList);
                        isRefresh=false;
                        swipeRefreshLayout.setRefreshing(false);
                    }
                 //   totalSize.setText("Total Assignments: "+dataList.size());

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

}
