package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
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
import com.app.sanskaarcare.adapter.QuestionAdapter;
import com.app.sanskaarcare.model.Question;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class AllQuestionFragment extends Fragment implements QuestionAdapter.OnItemClickListener {


    private RecyclerView queList;
    private RecyclerView.LayoutManager mLayoutManager;
    private Context context;
    //  private SharedPreferences pref;
    private ArrayList<Question> questions;
    private QuestionAdapter questionAdapter;
    private TextView txtCount;
    private String queKey;
    private User user;
    private Button nextBtn, prevBtn;
    SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.question_screen, null);
        context = getActivity();
        queKey = getArguments().getString("queKey");
        queList = (RecyclerView) view.findViewById(R.id.queList);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(context);
        queList.setLayoutManager(mLayoutManager);
        queList.setItemAnimator(new DefaultItemAnimator());
        txtCount = (TextView) view.findViewById(R.id.txtCount);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        } else {
            Utils.showNetworkToast(getActivity());
        }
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
                if (pageSize > 10) {
                    pageSize = pageSize - 10;
                    if (Utils.isNetworkAvailable(getActivity())) {
                        getData();
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }
                }
            }
        });
       // setUpActionBar();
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
            }

            @Override
            protected String doInBackground(String... strings) {
                QuestionJson questionJson = new QuestionJson();
                questionJson.setYrid(user.getYrid() + "");
                questionJson.setRowno(pageSize);
                if (queKey.equals("allQuestion"))
                    questionJson.setUsername("");
                else
                    questionJson.setUsername(user.getUsername());
                Log.e("Param", new Gson().toJson(questionJson));
                SyncMessage syncMessage;
                syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_AII_QUESTION, new Gson().toJson(questionJson));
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
                    Type type = new TypeToken<List<Question>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    questions = gson.fromJson(json, type);
                    Log.e("studentInfo>>>>", questions.size() + "");
                    questionAdapter = new QuestionAdapter(context, questions, AllQuestionFragment.this);
                    queList.setAdapter(questionAdapter);
                    txtCount.setText(questions.size()+"");
                    if (questions.size() < 10) {
                        nextBtn.setEnabled(false);
                    }
                    if (pageSize > 10) {
                        prevBtn.setEnabled(true);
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


    @Override
    public void onItemClick(Question item) {
        AnswerFragment answerFragment = new AnswerFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("QueObject", item);
        answerFragment.setArguments(bundle);
        Log.e("Question id : >>>", item.getQuestionid());
        getActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, answerFragment)
                .commit();
    }

}

class QuestionJson {

    private String yrid;
    private int rowno;
    private String username;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getYrid() {
        return yrid;
    }

    public void setYrid(String yrid) {
        this.yrid = yrid;
    }

    public int getRowno() {
        return rowno;
    }

    public void setRowno(int rowno) {
        this.rowno = rowno;
    }

    @Override
    public String toString() {
        return "QuestionJson{" +
                "yrid='" + yrid + '\'' +
                ", rowno=" + rowno +
                ", username='" + username + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
