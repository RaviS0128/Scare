package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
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
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.InboxAdapter;
import com.app.sanskaarcare.model.Inbox;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class InboxFragment extends Fragment {

    private RecyclerView inboxRecyclerView;
    private InboxAdapter inboxAdapter;
    private Context context;
    private SharedPreferences pref;
    private String username;
    private ArrayList<Inbox> inbox;
    private User user;
    private TextView txtCount;
    private Button nextBtn, prevBtn;
    SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.inbox_fragment, null);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);
        context = getActivity();

        /*DatePicker simpleDatePicker = (DatePicker) view.findViewById(R.id.eventDatePicker);
        simpleDatePicker.setSpinnersShown(false);*/

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        initView(view);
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

    int pageSize = 0;
    int listSize;

    public void initView(View view) {

        txtCount = (TextView) view.findViewById(R.id.txtCount);
        inboxRecyclerView = (RecyclerView) view.findViewById(R.id.inboxRecyclerView);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(context);
        inboxRecyclerView.setLayoutManager(mLayoutManager);
        inboxRecyclerView.setItemAnimator(new DefaultItemAnimator());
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
                inbox=new ArrayList<>();
            }

            @Override
            protected String doInBackground(String... strings) {
                InboxJson inboxJson = new InboxJson();
                inboxJson.setMailboxtype("inbox");
                inboxJson.setUsername(user.getUsername());
                inboxJson.setRowno(pageSize);
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.BASE_URL + UrlConfig.inboxUrl, new Gson().toJson(inboxJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    String code = obj.getString("responseCode").toString();
                    if(code.equals("100")){
                        String json = obj.getString("responseData").toString();
                        Toast.makeText(context, json, Toast.LENGTH_SHORT).show();
                        pDialog.dismiss();
                    }else {
                        Gson gson = new Gson();
                        Type type = new TypeToken<List<Inbox>>() {
                        }.getType();
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        inbox = gson.fromJson(json, type);
                        Log.e("studentInfo>>>>", inbox.size() + "");
                        inboxAdapter = new InboxAdapter(context, inbox);
                        inboxRecyclerView.setAdapter(inboxAdapter);
                        txtCount.setText(inbox.size() + "");
                        if(inbox.size()<10){
                            nextBtn.setEnabled(false);
                        }else{
                            nextBtn.setEnabled(true);
                        }
                        if(pageSize>=10){
                            prevBtn.setEnabled(true);
                        }else {
                            prevBtn.setEnabled(false);
                        }
                        pDialog.dismiss();
                        isRefresh=false;
                        swipeRefreshLayout.setRefreshing(false);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(context,"There is some problem.",Toast.LENGTH_SHORT).show();
                    pDialog.dismiss();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

}

class InboxJson {

    private String mailboxtype;
    private String username;
    private int rowno;

    public int getRowno() {
        return rowno;
    }

    public void setRowno(int rowno) {
        this.rowno = rowno;
    }

    public String getMailboxtype() {
        return mailboxtype;
    }

    public void setMailboxtype(String mailboxtype) {
        this.mailboxtype = mailboxtype;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}