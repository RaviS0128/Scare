package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.AddMarkAdapter;
import com.app.sanskaarcare.adapter.CustomClassSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomSubjectSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomTermSpinnerAdapter;
import com.app.sanskaarcare.model.ClassId;
import com.app.sanskaarcare.model.ExamDetail;
import com.app.sanskaarcare.model.Subject;
import com.app.sanskaarcare.model.Term;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class AddMarkFragment extends Fragment implements View.OnClickListener {

    private DatePicker eventDatePicker;
    private RecyclerView addMark_RecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private AddMarkAdapter mAdapter;
    private ArrayList<ExamDetail> examDetailArrayList = new ArrayList<>();
    private Spinner spinSubId, spinClassId, spinExam;
    private ArrayList<Term> termIdList = new ArrayList<>();
    private ArrayList<Subject> subjectIdList = new ArrayList<>();
    private ArrayList<ClassId> classIds = new ArrayList<>();
    ProgressDialog pTSDialog;
    private String termId, subjectId, classId = null, markData = "";
    private Button btnSubmit;

    private static final String KEY_MOVIE_TITLE = "key_title";


    public static SyllabusFragment newInstance(String movieTitle) {
        SyllabusFragment fragmentThought = new SyllabusFragment();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentThought.setArguments(args);

        return fragmentThought;
    }

    User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.addmark_screen, null);

        // Calling the RecyclerView
        addMark_RecyclerView = (RecyclerView) view.findViewById(R.id.addMark_RecyclerView);
        addMark_RecyclerView.setHasFixedSize(true);
        btnSubmit = (Button) view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        spinSubId = (Spinner) view.findViewById(R.id.spinSubId);
        spinClassId = (Spinner) view.findViewById(R.id.spinClassId);
        spinExam = (Spinner) view.findViewById(R.id.spinExam);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        addMark_RecyclerView.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        if (Utils.isNetworkAvailable(getActivity())) {
            getClassId(spinClassId);
        } else {
            Utils.showNetworkToast(getActivity());
        }


        spinClassId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                classId = classIds.get(i).getClassid();

                if (Utils.isNetworkAvailable(getActivity())) {
                    getSubId(classId, spinSubId);
                } else {
                    Utils.showNetworkToast(getActivity());
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        spinSubId.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                spinSubId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        //  Toast.makeText(getActivity(), subjectIdList.get(i).getSubjectid()+"  "+subjectIdList.get(i).getSubjectname(), Toast.LENGTH_LONG).show();
                        subjectId = subjectIdList.get(i).getSubjectid();

                        if (Utils.isNetworkAvailable(getActivity())) {
                            getExam(spinExam, classId);
                            if (termId != null)
                                getExamDetail(user.getYrid() + "", classId, termId, subjectId);
                        } else {
                            Utils.showNetworkToast(getActivity());
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
                return false;
            }
        });

        spinExam.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {

                spinExam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                        termId = termIdList.get(i).getTermid();


                        if (Utils.isNetworkAvailable(getActivity())) {
                            getExamDetail(user.getYrid() + "", classId, termId, subjectId);
                        } else {
                            Utils.showNetworkToast(getActivity());
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
                return false;
            }
        });


        return view;
    }


    public void sendStuMarks() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                AddMarkAdapter.examDetailArrayList.clear();
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                SendMark sendMark = new SendMark();
                sendMark.setStudentid_marks(markData);
                sendMark.setExamid(termId);
                sendMark.setYrid(user.getYrid() + "");
                Log.e("body =====", new Gson().toJson(sendMark));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.SEND_ADD_MARKS, new Gson().toJson(sendMark));
                String response = syncMessage.getResult();
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_SHORT).show();


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }


    public void getSubId(final String classId, final Spinner spinDailogSubId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            /*@Override
            protected void onPreExecute() {
                syllabusArrayList = new ArrayList<>();
                pTSDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
            }*/

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setUserid(user.getUserid());
                if (classId != null)
                    user1.setClassid(classId);
                else
                    user1.setClassid(user.getClassid());
                Log.e("body =====", new Gson().toJson(user1));
                //SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_THOUGHT, "");
                //String partResponse = syncMessage.getResult();
                String response = "";
                try {
                    SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.SUBJECT_ID, new Gson().toJson(user1));
                    response = syncMessage.getResult();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("request data====== ", response);
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pTSDialog != null)
                    pTSDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Subject>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    subjectIdList = gson.fromJson(json, type);
                    CustomSubjectSpinnerAdapter customAdapter = new CustomSubjectSpinnerAdapter(getActivity(), subjectIdList);
                    if (spinDailogSubId != null) {
                        spinDailogSubId.setAdapter(customAdapter);
                        // spinDailogSubId.setSelection(-1);
                    } else {
                        spinSubId.setAdapter(customAdapter);
                        // spinDailogSubId.setSelection(-1);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getClassId(final Spinner spinClassId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                SendMsgFragment.MemberJson memberJson = new SendMsgFragment.MemberJson();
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
                    CustomClassSpinnerAdapter customClassSpinnerAdapter = new CustomClassSpinnerAdapter(getActivity(), classIds);
                    spinClassId.setAdapter(customClassSpinnerAdapter);

                    spinClassId.setSelection(-1);


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getExam(final Spinner spinExam, final String classId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                SendMsgFragment.MemberJson memberJson = new SendMsgFragment.MemberJson();
                memberJson.setYrid(user.getYrid());
                memberJson.setClassid(classId);
                memberJson.setSubjectid(subjectId);
                Log.e("Request param =========", memberJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.EXAM_ID, new Gson().toJson(memberJson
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
                    if (obj.get("responseCode").equals("100")) {
                        Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_LONG).show();
                        termIdList = new ArrayList<>();
                        CustomTermSpinnerAdapter customTermSpinnerAdapter = new CustomTermSpinnerAdapter(getActivity(), termIdList);
                        spinExam.setAdapter(customTermSpinnerAdapter);
                    } else {

                        Gson gson = new Gson();
                        Type type = new TypeToken<List<Term>>() {
                        }.getType();
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        termIdList = gson.fromJson(json, type);
                        CustomTermSpinnerAdapter customTermSpinnerAdapter = new CustomTermSpinnerAdapter(getActivity(), termIdList);
                        spinExam.setAdapter(customTermSpinnerAdapter);

                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }

        };

        asyncTask.execute();

    }

    public void getExamDetail(final String yrid, final String classid, final String examid, final String subjectId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                AddMarkJson addMarkJson = new AddMarkJson();
                addMarkJson.setYrid(yrid);
                addMarkJson.setClassid(classid);
                addMarkJson.setSubjectid(subjectId);
                addMarkJson.setExamid(termId);
                Log.e("Request param =========", addMarkJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_EXAM_DETAIL, new Gson().toJson(addMarkJson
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

                    if (obj.get("responseCode").equals("100")) {
                        Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_LONG).show();
                        examDetailArrayList = new ArrayList<>();
                        mAdapter = new AddMarkAdapter(getActivity(), examDetailArrayList);
                        addMark_RecyclerView.setAdapter(mAdapter);
                        mAdapter.notifyDataSetChanged();
                    } else {
                        examDetailArrayList = new ArrayList<>();
                        Gson gson = new Gson();
                        Type type = new TypeToken<List<ExamDetail>>() {
                        }.getType();
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        examDetailArrayList = gson.fromJson(json, type);
                        Log.e("studentInfo>>>>", examDetailArrayList.size() + "");
                        mAdapter = new AddMarkAdapter(getActivity(), examDetailArrayList);
                        addMark_RecyclerView.setAdapter(mAdapter);
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public String createStudentData() {

        ArrayList<ExamDetail> examDetails = AddMarkAdapter.examDetailArrayList;
        for (int i = 0; i < examDetails.size(); i++) {
            markData += examDetails.get(i).getStudentid() + "_" + examDetails.get(i).getMark() + ",";
        }
        Log.e("String ; ", markData);
        return null;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {

            case R.id.btnSubmit:
                createStudentData();

                if (Utils.isNetworkAvailable(getActivity())) {
                    sendStuMarks();
                } else {
                    Utils.showNetworkToast(getActivity());
                }
        }
    }
}

class AddMarkJson {

    private String yrid;
    private String classid;
    private String subjectid;
    private String examid;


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

    public String getSubjectid() {
        return subjectid;
    }

    public void setSubjectid(String subjectid) {
        this.subjectid = subjectid;
    }

    public String getExamid() {
        return examid;
    }

    public void setExamid(String examid) {
        this.examid = examid;
    }

    @Override
    public String toString() {
        return "AddMarkJson{" +
                "yrid='" + yrid + '\'' +
                ", classid='" + classid + '\'' +
                ", subjectid='" + subjectid + '\'' +
                ", termid='" + examid + '\'' +
                '}';
    }
}

class SendMark {

    private String studentid_marks;
    private String examid;
    private String yrid;

    public String getStudentid_marks() {
        return studentid_marks;
    }

    public void setStudentid_marks(String studentid_marks) {
        this.studentid_marks = studentid_marks;
    }

    public String getExamid() {
        return examid;
    }

    public void setExamid(String examid) {
        this.examid = examid;
    }

    public String getYrid() {
        return yrid;
    }

    public void setYrid(String yrid) {
        this.yrid = yrid;
    }
}
