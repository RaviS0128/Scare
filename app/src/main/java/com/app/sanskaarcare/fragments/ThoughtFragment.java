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
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.OutboxAdapter;
import com.app.sanskaarcare.adapter.ThoughtAdapter;
import com.app.sanskaarcare.model.Inbox;
import com.app.sanskaarcare.model.Thought;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class ThoughtFragment extends Fragment {

    private DatePicker eventDatePicker;
    private RecyclerView teacherRecyclerView;
    private RecyclerView classMatRecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private ThoughtAdapter mAdapter;
    private ArrayList<Integer> alImage;
    private FloatingActionButton fab;
    private ArrayList<Thought> dataList = new ArrayList<>();
    private Button nextBtn, prevBtn;
    private TextView txtCount;
    private int pageSize = 0;
    SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

    private static final String KEY_MOVIE_TITLE = "key_title";


    public static ThoughtFragment newInstance(String movieTitle) {
        ThoughtFragment fragmentThought = new ThoughtFragment();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentThought.setArguments(args);

        return fragmentThought;
    }

    User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.thoughts_screen, null);
        fab = (FloatingActionButton) view.findViewById(R.id.btnAddThought);
        alImage = new ArrayList<>(Arrays.asList(R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image));
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);
        // Calling the RecyclerView
        teacherRecyclerView = (RecyclerView) view.findViewById(R.id.thoughtList);
        teacherRecyclerView.setHasFixedSize(true);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        teacherRecyclerView.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);

        mAdapter = new ThoughtAdapter(getActivity(), dataList);
        teacherRecyclerView.setAdapter(mAdapter);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDialog();
            }
        });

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
        return view;
    }


    public void showDialog() {
        final ViewGroup dialogView = (ViewGroup) LayoutInflater.from(getActivity()).inflate(R.layout.add_thoughts, null);
        final AlertDialog alertDialog = new AlertDialog.Builder(getActivity(), R.style.AppCompatAlertDialogStyle)
                .setView(dialogView).setCancelable(false)
                .create();

        final EditText etThought = (EditText) dialogView.findViewById(R.id.editThought);
        TextView textView = (TextView) dialogView.findViewById(R.id.thoughtTitle);
        ImageView closeIv = (ImageView) dialogView.findViewById(R.id.closeIV);

        closeIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
            }
        });


        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            textView.setText("Note: Dear Teacher you can submit your valuable thought over here which you wish to share with all.It will be displayed for a day or two after approval Thanks.");
        } else if (user.getRolename().equalsIgnoreCase("Student")) {
            textView.setText("Note: Dear Student you can submit your valuable thought over here which you wish to share with all.It will be displayed for a day or two after approval Thanks.");
        } else {
            textView.setText("Note: Dear Parent you can submit your valuable thought over here which you wish to share with all.It will be displayed for a day or two after approval Thanks.");
        }

        Button submit = (Button) dialogView.findViewById(R.id.submitThought);

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (etThought.getText().toString().trim().length() > 0) {

                    if (Utils.isNetworkAvailable(getActivity())) {
                        saveThought(etThought.getText().toString().trim(), alertDialog);
                    }else{
                        Utils.showNetworkToast(getActivity());
                    }
                } else {
                    Utils.showToast(getActivity(), "Please enter thought");
                }
            }
        });
        alertDialog.setCancelable(true);
        alertDialog.show();
    }

    public void saveThought(final String thought, final AlertDialog dialog) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                dataList = new ArrayList<>();
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {

                Thought thought1 = new Thought();
                thought1.setEntered_by(user.getUsername());
                thought1.setThoughttxt(thought);
                thought1.setRole(user.getRolename());

                String response = "";
                try {
                    SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.ADD_THOUGHT, new Gson().toJson(thought1));
                    response = syncMessage.getResult();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("request data====== ", response);
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    if (dialog != null)
                        dialog.dismiss();
                    Utils.showToast(getActivity(), "Thought has been shared successfully");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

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
                if (pDialog != null && !isRefresh)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setUsername(user.getUsername());
                user1.setIsrole(user.getRolename());
                Log.e("body =====", new Gson().toJson(user1));
                //SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_THOUGHT, "");
                //String partResponse = syncMessage.getResult();
                String response = "";
                try {
                    response = Utils.sendPost(UrlConfig.GET_THOUGHT);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("request data====== ", response);
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Thought>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    dataList = gson.fromJson(json, type);
                    Log.e("studentInfo>>>>", dataList.size() + "");
                    mAdapter = new ThoughtAdapter(getActivity(), dataList);
                    teacherRecyclerView.setAdapter(mAdapter);

                    txtCount.setText("Total Thoughts : " + dataList.size() + "");
                    if (dataList.size() < 10) {
                        nextBtn.setEnabled(false);
                    } else {
                        nextBtn.setEnabled(true);
                    }
                    if (pageSize >= 10) {
                        prevBtn.setEnabled(true);
                    } else {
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
