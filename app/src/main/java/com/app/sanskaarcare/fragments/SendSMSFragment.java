package com.app.sanskaarcare.fragments;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.CustomClassSpinnerAdapter;
import com.app.sanskaarcare.adapter.MemberAdapter;
import com.app.sanskaarcare.model.ClassId;
import com.app.sanskaarcare.model.Member;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class SendSMSFragment extends Fragment {

    private Button btnSendMain;
    private Button btnSubmit;
    private Context context;
    private User user;
    private Spinner spinUserType, spinClass;
    private String userType;
    private RecyclerView att_RecyclerView;
    private ArrayList<Member> memberArrayList;
    private RecyclerView.LayoutManager mLayoutManager;
    private MemberAdapter mAdapter;
    private ArrayList<ClassId> classIds;
    private String classId = "0";
    private String toMobiles = "", subject, msg;
    private LinearLayout layout_main;
    private CheckBox checkBox;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.send_msg, null);
        context = getActivity();

        att_RecyclerView = (RecyclerView) view.findViewById(R.id.att_RecyclerView);
        att_RecyclerView.setHasFixedSize(true);
        spinUserType = (Spinner) view.findViewById(R.id.spinUserType);
        spinClass = (Spinner) view.findViewById(R.id.spinClass);
        btnSendMain = (Button) view.findViewById(R.id.btnSendMain);
        layout_main = (LinearLayout) view.findViewById(R.id.layout_main);
        checkBox = (CheckBox) view.findViewById(R.id.checkBox);
        btnSendMain.setText("Send SMS");

        checkBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkBox.isChecked()) {
                    for (int i = 0; i < memberArrayList.size(); i++) {
                        memberArrayList.get(i).setSelected(true);
                    }
                }else {
                    for (int i = 0; i < memberArrayList.size(); i++) {
                        memberArrayList.get(i).setSelected(false);
                    }
                }

                mAdapter.notifyDataSetChanged();
            }
        });

        spinClass.setVisibility(View.GONE);
        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        att_RecyclerView.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);

        String userObj = ScarePrefrences.getPref(context, "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            spinClass.setVisibility(View.VISIBLE);
            if (Utils.isNetworkAvailable(getActivity())) {
                getClassId();
            }else{
                Utils.showNetworkToast(getActivity());
            }
        } else {
            layout_main.setVisibility(View.GONE);

            if (Utils.isNetworkAvailable(getActivity())) {
                getMembers();
            }else{
                Utils.showNetworkToast(getActivity());
            }
        }

        spinClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                classId = classIds.get(i).getClassid();
                if (Utils.isNetworkAvailable(getActivity())) {
                    getMembers();
                }else{
                    Utils.showNetworkToast(getActivity());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        spinUserType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                userType = spinUserType.getSelectedItem().toString();
                Log.e("Spinner user Type:::::", userType);
                if (memberArrayList != null && memberArrayList.size() > 0)
                    memberArrayList.clear();
                if (Utils.isNetworkAvailable(getActivity())) {
                    getMembers();
                }else{
                    Utils.showNetworkToast(getActivity());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        btnSendMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<Member> memberList = ((MemberAdapter) mAdapter).getMemberList();
                for (int i = 0; i < memberList.size(); i++) {
                    Member member = memberList.get(i);
                    if (member.isSelected() == true) {
                        toMobiles = toMobiles + member.getMobile() + ",";
                    }
                }
                if (toMobiles.equalsIgnoreCase("") || toMobiles == null) {
                    Toast.makeText(getActivity(), "Please select user", Toast.LENGTH_SHORT).show();
                } else {
                    // custom dialog
                    final Dialog dialog = new Dialog(context);
                    dialog.setContentView(R.layout.customsendsmsdialog);
                    final EditText txtMsg = (EditText) dialog.findViewById(R.id.txtMsg);
                    Button btnSend = (Button) dialog.findViewById(R.id.btnSend);
                    Button btnCancel = (Button) dialog.findViewById(R.id.btnCancel);
                    // if button is clicked, close the custom dialog
                    btnCancel.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dialog.dismiss();
                            toMobiles = "";
                        }
                    });
                    btnSend.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            msg = txtMsg.getText().toString();
                            if (msg.equalsIgnoreCase("")) {
                                Toast.makeText(getActivity(), "Please Enter valid message !", Toast.LENGTH_SHORT).show();
                            } else {

                                if (Utils.isNetworkAvailable(getActivity())) {
                                    sendMsg();
                                }else{
                                    Utils.showNetworkToast(getActivity());
                                }
                                dialog.dismiss();
                            }
                        }
                    });
                    dialog.show();
                }
            }
        });
        return view;
    }

    public void getMembers() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                MemberJson getMemberJson = new MemberJson();
                getMemberJson.setUsername(user.getUsername());
                if (user.getRolename().equalsIgnoreCase("Teacher")) {
                    getMemberJson.setClassid(classId);
                    getMemberJson.setMembertype(userType.toLowerCase());
                } else {
                    getMemberJson.setClassid(user.getClassid());
                    getMemberJson.setMembertype("teacher");
                }
                getMemberJson.setYrid(user.getYrid());

                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_MEMBERS, new Gson().toJson(getMemberJson));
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

                    if (obj.getString("responseCode").equalsIgnoreCase("100")) {
                        Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_SHORT).show();
                    } else {

                        Gson gson = new Gson();
                        Type type = new TypeToken<List<Member>>() {
                        }.getType();
                        JSONArray dataArray = obj.getJSONArray("responseData");
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        memberArrayList = gson.fromJson(json, type);
                        ArrayList<Member> newMemberList = new ArrayList<>();
                        for (Member member : memberArrayList){
                            if(member.getMobile()!= null && member.getMobile() !=""){
                                newMemberList.add(member);
                            }
                        }
                        Log.e("studentInfo>>>>", newMemberList.size() + "");
                        mAdapter = new MemberAdapter(getActivity(), newMemberList);
                        att_RecyclerView.setAdapter(mAdapter);
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getClassId() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                MemberJson memberJson = new MemberJson();
                memberJson.setUserid(user.getUserid());
                memberJson.setYrid(user.getYrid());
                memberJson.setClassid("0");
                Log.e("Request param =========", memberJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_CLASSID, new Gson().toJson(memberJson
                ));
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
                    Type type = new TypeToken<List<ClassId>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    classIds = gson.fromJson(json, type);
                    CustomClassSpinnerAdapter customAdapter = new CustomClassSpinnerAdapter(getActivity(), classIds);
                    spinClass.setAdapter(customAdapter);


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void sendMsg() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                MemberJson sendJson = new MemberJson();
                /*sendJson.setSubject(subject);
                sendJson.setFromname(user.getName());
                sendJson.setFromusername(user.getUsername());
                sendJson.setTousername(toMobiles);
                sendJson.setBody(msg);
                sendJson.setSendfor(userType);*/
                sendJson.setMessage(msg);
                sendJson.setMobilenumbers(toMobiles);

                Log.e("Request param =========", sendJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.SEND_SMS, new Gson().toJson(sendJson
                ));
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

                    JSONObject jsonObject = new JSONObject(s);
                    toMobiles = "";
                    Toast.makeText(getActivity(), jsonObject.optString("responseData"), Toast.LENGTH_SHORT).show();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public static class MemberJson {

        private String username;
        private String classid;
        private int yrid;
        private String membertype;
        private String userid;
        private String subject;
        private String fromname;
        private String fromusername;
        private String tousername;
        private String body;
        private String sendfor;
        private String subjectid;
        private String message;
        private String mobilenumbers;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getMobilenumbers() {
            return mobilenumbers;
        }

        public void setMobilenumbers(String mobilenumbers) {
            this.mobilenumbers = mobilenumbers;
        }

        public String getSubjectid() {
            return subjectid;
        }

        public void setSubjectid(String subjectid) {
            this.subjectid = subjectid;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public String getFromname() {
            return fromname;
        }

        public void setFromname(String fromname) {
            this.fromname = fromname;
        }

        public String getFromusername() {
            return fromusername;
        }

        public void setFromusername(String fromusername) {
            this.fromusername = fromusername;
        }

        public String getTousername() {
            return tousername;
        }

        public void setTousername(String tousername) {
            this.tousername = tousername;
        }

        public String getBody() {
            return body;
        }

        public void setBody(String body) {
            this.body = body;
        }

        public String getSendfor() {
            return sendfor;
        }

        public void setSendfor(String sendfor) {
            this.sendfor = sendfor;
        }

        public String getUserid() {
            return userid;
        }

        public void setUserid(String userid) {
            this.userid = userid;
        }

        public int getYrid() {
            return yrid;
        }

        public void setYrid(int yrid) {
            this.yrid = yrid;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getClassid() {
            return classid;
        }

        public void setClassid(String classid) {
            this.classid = classid;
        }

        public String getMembertype() {
            return membertype;
        }

        public void setMembertype(String membertype) {
            this.membertype = membertype;
        }

        @Override
        public String toString() {
            return "MemberJson{" +
                    "username='" + username + '\'' +
                    ", classid='" + classid + '\'' +
                    ", yrid=" + yrid +
                    ", membertype='" + membertype + '\'' +
                    ", userid='" + userid + '\'' +
                    ", subject='" + subject + '\'' +
                    ", fromname='" + fromname + '\'' +
                    ", fromusername='" + fromusername + '\'' +
                    ", tousername='" + tousername + '\'' +
                    ", body='" + body + '\'' +
                    ", sendfor='" + sendfor + '\'' +
                    ", subjectid='" + subjectid + '\'' +
                    ", message='" + message + '\'' +
                    ", mobilenumbers='" + mobilenumbers + '\'' +
                    '}';
        }
    }
}
