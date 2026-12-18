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
import android.widget.ListView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.StudentTimeTableAdapter;
import com.app.sanskaarcare.adapter.TimeTableAdapter;
import com.app.sanskaarcare.model.TimeTable;
import com.app.sanskaarcare.model.TimeTableView;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class StudentTimeTableFragment extends Fragment {

    private ArrayList<TimeTable> timeTableList = new ArrayList<>();
    private Context context;
    private TimeTableJson timeTableJson;
    private TimeTableAdapter adapter;

    private HashMap<String, List<TimeTableView>> dataMap = new HashMap<>();
    private ListView timeTableListView;
    private User user;

    TextView classNameTv;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.student_time_table, null);
        context = getActivity();
        timeTableListView = (ListView) view.findViewById(R.id.timeTableList);
        classNameTv = (TextView) view.findViewById(R.id.className);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        if (Utils.isNetworkAvailable(getActivity()))
            getData();
        else {
            Utils.showNetworkToast(getActivity());
        }
        classNameTv.setText("Class: " + user.getClassName());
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
                StudentTimeTableJson timeTableJson = new StudentTimeTableJson();
                timeTableJson.setUserid(user.getUserid());
                timeTableJson.setClassid(user.getClassid());
                timeTableJson.setYrid(user.getYrid() + "");
                Log.e("body =====", new Gson().toJson(timeTableJson));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_TIMETABLE, new Gson().toJson(timeTableJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    dataMap = new HashMap<>();
                    timeTableList.clear();
                    JSONObject obj = new JSONObject(s);
                    List<TimeTableView> p1Data = new ArrayList<>();
                    List<TimeTableView> p2Data = new ArrayList<>();
                    List<TimeTableView> p3Data = new ArrayList<>();
                    List<TimeTableView> p4Data = new ArrayList<>();
                    List<TimeTableView> p5Data = new ArrayList<>();
                    List<TimeTableView> p6Data = new ArrayList<>();

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<TimeTable>>() {
                    }.getType();
                    if (obj.getJSONArray("responseData").toString() != null) {
                        String json = obj.getJSONArray("responseData").toString();
                        timeTableList = gson.fromJson(json, type);
                        System.out.println(timeTableList.size() + " timeTableList>>>");
                        for (TimeTable data : timeTableList) {
                            if (data.getPeroid().equals("1")) {
                                TimeTableView timeView = new TimeTableView();
                                timeView.setSubjectname(data.getSubjectname());
                                timeView.setDay(data.getDay());
                                timeView.setTeacherName(data.getName());
                                p1Data.add(timeView);
                            } else if (data.getPeroid().equals("2")) {
                                TimeTableView timeView = new TimeTableView();
                                timeView.setSubjectname(data.getSubjectname());
                                timeView.setDay(data.getDay());
                                timeView.setTeacherName(data.getName());
                                p2Data.add(timeView);
                            } else if (data.getPeroid().equals("3")) {
                                TimeTableView timeView = new TimeTableView();
                                timeView.setSubjectname(data.getSubjectname());
                                timeView.setDay(data.getDay());
                                timeView.setTeacherName(data.getName());
                                p3Data.add(timeView);
                            } else if (data.getPeroid().equals("4")) {
                                TimeTableView timeView = new TimeTableView();
                                timeView.setSubjectname(data.getSubjectname());
                                timeView.setDay(data.getDay());
                                timeView.setTeacherName(data.getName());
                                p4Data.add(timeView);
                            } else if (data.getPeroid().equals("5")) {
                                TimeTableView timeView = new TimeTableView();
                                timeView.setSubjectname(data.getSubjectname());
                                timeView.setDay(data.getDay());
                                timeView.setTeacherName(data.getName());
                                p5Data.add(timeView);
                            } else if (data.getPeroid().equals("6")) {
                                TimeTableView timeView = new TimeTableView();
                                timeView.setSubjectname(data.getSubjectname());
                                timeView.setTeacherName(data.getName());
                                timeView.setDay(data.getDay());
                                p6Data.add(timeView);
                            }

                        }
                        dataMap.put("1", p1Data);
                        dataMap.put("2", p2Data);
                        dataMap.put("3", p3Data);
                        dataMap.put("4", p4Data);
                        dataMap.put("5", p5Data);
                        dataMap.put("6", p6Data);
                        //totalPeriod.setText("Total period:"+timeTableList.size());
                        timeTableListView.setAdapter(new StudentTimeTableAdapter(getActivity(), dataMap));
                        System.out.println(dataMap.size() + ">>>");
                    } else {
                        pDialog.dismiss();
                    }
                    pDialog.dismiss();

                } catch (JSONException e) {
                    e.printStackTrace();
                    pDialog.dismiss();

                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

}

class StudentTimeTableJson {

    private String userid;
    private String yrid;
    private String classid;

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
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
