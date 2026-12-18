package com.app.sanskaarcare.fragments;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.Fragment;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.activity.MainActivity;
import com.app.sanskaarcare.adapter.AnswerAdapter;
import com.app.sanskaarcare.model.Assignment;
import com.app.sanskaarcare.model.Question;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class AnswerFragment extends Fragment {


    private RecyclerView answerList;
    private RecyclerView.LayoutManager mLayoutManager;
    private Context context;
    //  private SharedPreferences pref;
    private FloatingActionButton fab;
    private AnswerAdapter answerAdapter;
    private Question que;
    private TextView txtPlace, txtQue, txtDate;
    private User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.answer_screen, null);
        context = getActivity();
        answerList = (RecyclerView) view.findViewById(R.id.answerList);
        que = (Question) getArguments().getSerializable("QueObject");

      //  ((MainActivity)getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        Log.e("Question :>>>>>", que.getQuestions());
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(context);
        answerList.setLayoutManager(mLayoutManager);
        answerList.setItemAnimator(new DefaultItemAnimator());
        fab = (FloatingActionButton) view.findViewById(R.id.btnAddAnswer);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        try {
            Date date = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a").parse(que.getAskingdate()); // DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
            // LocalDateTime dateTime = LocalDateTime.parse(newsNotice.getUpdatedate(), formatter);
            SimpleDateFormat newFormatter = new SimpleDateFormat("dd MMMM");
            String noticDate = newFormatter.format(date);
            Log.e("Day of date ====", noticDate + "");


            txtPlace = (TextView) view.findViewById(R.id.txtPlace);
            txtQue = (TextView) view.findViewById(R.id.txtQue);
            txtDate = (TextView) view.findViewById(R.id.txtDate);

            txtDate.setText(noticDate);
            txtPlace.setText(que.getAskingdate().split(" ")[1]+" "+que.getAskingdate().split(" ")[2]);
            txtQue.setText(Html.fromHtml(que.getQuestions()));

            if (Utils.isNetworkAvailable(getActivity())) {
                getData();
            } else {
                Utils.showNetworkToast(getActivity());
            }

            fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showDialog();
                }
            });
           // setUpActionBar();

        } catch (Exception e) {
            e.printStackTrace();
        }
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
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                AnswerJson answerJson = new AnswerJson();
                answerJson.setQuestionid(que.getQuestionid());
                answerJson.setUsername(user.getUsername());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_AII_ANSWER, new Gson().toJson(answerJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                JSONObject obj = null;
                try {
                    obj = new JSONObject(s);
                    Gson gson = new Gson();
                    Type type = new TypeToken<Question>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").get(0).toString();
                    System.out.println(json);
                    que = gson.fromJson(json, type);
                    answerAdapter = new AnswerAdapter(context, que.getAnswers());
                    answerList.setAdapter(answerAdapter);
                    pDialog.dismiss();

                } catch (JSONException e) {
                    e.printStackTrace();
                    try {
                        String msg = obj.getString("responseData");
                        pDialog.dismiss();
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
                       // FragmentManager fm = getActivity().getSupportFragmentManager();
                        //fm.popBackStack();
                    } catch (JSONException e1) {
                        e1.printStackTrace();
                    }
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void sendAnswer(final String ans) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                SendAnswerJson answerJson = new SendAnswerJson();
                answerJson.setQid(que.getQuestionid());
                answerJson.setUsername(user.getUsername());
                answerJson.setAnswertext(ans);
                answerJson.setRole(user.getRolename());
                Log.e("request Json :::",new Gson().toJson(answerJson));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.TAKE_ANSWER, new Gson().toJson(answerJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                JSONObject obj = null;
                try {
                    obj = new JSONObject(s);
                    String json = obj.getString("responseData");
                    Toast.makeText(context,json,Toast.LENGTH_LONG).show();
                    pDialog.dismiss();

                } catch (JSONException e) {
                    e.printStackTrace();
                    try {
                        String msg = obj.getString("responseData");
                        pDialog.dismiss();
                        Toast.makeText(context, "Your answer has been posted successfully", Toast.LENGTH_LONG).show();
                        // FragmentManager fm = getActivity().getSupportFragmentManager();
                        //fm.popBackStack();
                    } catch (JSONException e1) {
                        e1.printStackTrace();
                    }
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }
    public void setUpActionBar(){
        final Toolbar toolbar = (Toolbar) getActivity().findViewById(R.id.toolbar);
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setNavigationIcon(R.drawable.back_small);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(getActivity()!=null) {
                    ((MainActivity) getActivity()).getSupportActionBar().setHomeAsUpIndicator(R.drawable.menubar);
                    ((MainActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                    ((MainActivity) getActivity()).getSupportActionBar().setHomeButtonEnabled(true);
                    Fragment frag = getActivity().getSupportFragmentManager().findFragmentByTag("answer");
                    getActivity().getSupportFragmentManager().beginTransaction().remove(frag);
                    getActivity().onBackPressed();
                }
            }
        });
    }

    public void showDialog() {
        // custom dialog
        final Dialog dialog = new Dialog(getActivity());
      //  dialog.setTitle("Put answer here");
//        dialog.requestWindowFeature(Window.FEATURE_CUSTOM_TITLE);
//        dialog.getWindow().setFeatureInt(Window.FEATURE_CUSTOM_TITLE,R.string.answer_title);
        dialog.setContentView(R.layout.answerdialog);

        final EditText txtMsg = (EditText) dialog.findViewById(R.id.txtMsg);
        Button btnSend = (Button) dialog.findViewById(R.id.btnSend);
        Button btnCancel = (Button) dialog.findViewById(R.id.btnCancel);
        final Spinner spinSubId = (Spinner) dialog.findViewById(R.id.spinSubId);
        // if button is clicked, close the custom dialog
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String msg = txtMsg.getText().toString();
//                subId = spinSubId.getSelectedItem().toString();
                if (msg.equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please Enter Answer !", Toast.LENGTH_SHORT).show();
                } else {

                    if (Utils.isNetworkAvailable(getActivity())) {
                        sendAnswer(msg);
                        getData();
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }

                    dialog.dismiss();
                }
            }
        });
        dialog.show();
    }

}

class AnswerJson {

    private String questionid;
    private String username;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getQuestionid() {
        return questionid;
    }

    public void setQuestionid(String questionid) {
        this.questionid = questionid;
    }
}

class SendAnswerJson {

    private String qid;
    private String username;
    private String answertext;
    private String role;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getQid() {
        return qid;
    }

    public void setQid(String qid) {
        this.qid = qid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAnswertext() {
        return answertext;
    }

    public void setAnswertext(String answertext) {
        this.answertext = answertext;
    }

    @Override
    public String toString() {
        return "SendAnswerJson{" +
                "qid='" + qid + '\'' +
                ", username='" + username + '\'' +
                ", answertext='" + answertext + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
