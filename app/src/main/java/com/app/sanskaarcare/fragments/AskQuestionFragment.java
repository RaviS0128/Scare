package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import org.json.JSONObject;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class AskQuestionFragment extends Fragment  implements View.OnClickListener{

    private EditText editQue;
    private Button btnSubmit;
    private Context context;
    private User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.ask_question, null);
        context = getActivity();
        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        editQue = (EditText) view.findViewById(R.id.editQue);
        btnSubmit = (Button) view.findViewById(R.id.btnSubmit);
        TextView title = (TextView)view.findViewById(R.id.title);

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            title.setText("Note : Dear Teacher, You can ask questions, which you wish to share with all, any one can answer it. It will be displayed with in a day or two after the approval. Thanks.");
        } else if (user.getRolename().equalsIgnoreCase("Student")) {
            title.setText("Note : Dear Student, You can ask questions, which you wish to share with all, any one can answer it. It will be displayed with in a day or two after the approval. Thanks.");
        } else {
            title.setText("Note : Dear Parent, You can ask questions, which you wish to share with all, any one can answer it. It will be displayed with in a day or two after the approval. Thanks.");
        }
        btnSubmit.setOnClickListener(this);


        return view;
    }

    public void postQuestion() {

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
                AskQuestionJson questionJson = new AskQuestionJson();
                questionJson.setUsername(user.getUsername());
                questionJson.setQuestion(editQue.getText().toString());
                questionJson.setYrid(user.getYrid());
                questionJson.setRole(user.getRolename());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.ASK_QUESTION, new Gson().toJson(questionJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    String json = obj.getString("responseData").toString();
                    Log.e("Response",json);
                    editQue.setText("");
                    Toast.makeText(context,json,Toast.LENGTH_LONG).show();

                    pDialog.dismiss();

                } catch (Exception e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    @Override
    public void onClick(View v) {

        switch (v.getId()){

            case R.id.btnSubmit:
                if(editQue.getText().toString().equals("")){
                    Toast.makeText(context,"Please Enter the Question",Toast.LENGTH_LONG).show();
                }else {
                    if (Utils.isNetworkAvailable(getActivity())) {
                        postQuestion();
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }


                }
        }

    }
}

class AskQuestionJson {

    private String username;
    private String question;
    private int yrid;
    private String role;

    public int getYrid() {
        return yrid;
    }

    public void setYrid(int yrid) {
        this.yrid = yrid;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
