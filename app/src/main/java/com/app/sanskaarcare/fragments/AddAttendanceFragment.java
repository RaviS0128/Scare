package com.app.sanskaarcare.fragments;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ListPopupWindow;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.AddAttendanceAdapter;
import com.app.sanskaarcare.adapter.AddMarkAdapter;
import com.app.sanskaarcare.adapter.CustomClassSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomSubjectSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomTermSpinnerAdapter;
import com.app.sanskaarcare.model.AddAttendance;
import com.app.sanskaarcare.model.Attendance;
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

public class AddAttendanceFragment extends Fragment implements View.OnClickListener {

    private RecyclerView addMark_RecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private AddAttendanceAdapter mAdapter;
    private ArrayList<AddAttendance> examDetailArrayList = new ArrayList<>();
    private Spinner spinClassId;
    private ArrayList<ClassId> classIds = new ArrayList<>();
    private String classId = "";
    private String className = "";
    public static String dateStr = "";
    private TextView classNameTv;
    private Button btnSubmit;
    private Button btnSaveAll;
    private static Button btnDate;
    private User user;
    private ListPopupWindow listPopupWindow;
    boolean isLoadFirst=true;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.add_attendance_screen, null);
        // Calling the RecyclerView
        addMark_RecyclerView = (RecyclerView) view.findViewById(R.id.add_attendance_RecyclerView);
        addMark_RecyclerView.setHasFixedSize(true);
        btnSubmit = (Button) view.findViewById(R.id.btnShow);
        btnDate = (Button) view.findViewById(R.id.dateBtn);
        btnSaveAll = (Button) view.findViewById(R.id.btnSaveAll);
        btnSubmit.setOnClickListener(this);
        btnDate.setOnClickListener(this);

        spinClassId = (Spinner) view.findViewById(R.id.spinClassId);
        classNameTv = (TextView) view.findViewById(R.id.txtClassName);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        addMark_RecyclerView.setLayoutManager(mLayoutManager);

        listPopupWindow = new ListPopupWindow(
                getActivity());
        listPopupWindow.setAdapter(new ArrayAdapter(
                getActivity(),
                android.R.layout.simple_list_item_1, attendanceItems));

        listPopupWindow.setWidth(300);
        listPopupWindow.setHeight(400);

        listPopupWindow.setModal(true);

        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        dateStr = year+"-"+(month+1)+"-"+day;
        btnDate.setText(day+"-"+(month+1)+"-"+year);


        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");

        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        if (Utils.isNetworkAvailable(getActivity()))
            getClassId(spinClassId);
        else{
            Utils.showToast(getActivity(),getResources().getString(R.string.internet));
        }


        spinClassId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                classId = classIds.get(i).getClassid();
                className = classIds.get(i).getClassname();
                classNameTv.setText("Class: "+className);
                if(isLoadFirst){
                    if (Utils.isNetworkAvailable(getActivity()))
                        getAttendanceForStudent(classId, dateStr);
                    else{
                        Utils.showToast(getActivity(),getResources().getString(R.string.internet));
                    }
                    isLoadFirst=false;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        btnSaveAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createAttendanceData();
                if (Utils.isNetworkAvailable(getActivity()))
                sendStudentAttendance(attendanceData);
                else{
                    Utils.showToast(getActivity(),getResources().getString(R.string.internet));
                }
            }
        });

        return view;

    }

    String attendanceData="";
    public String createAttendanceData() {

        ArrayList<AddAttendance> examDetails = AddAttendanceAdapter.examDetailArrayList;
        for (int i = 0; i < examDetails.size(); i++) {
            attendanceData += examDetails.get(i).getStudentid() + "_" + examDetails.get(i).getAttandence() + ",";
        }
        Log.e("String ; ", attendanceData);
        return null;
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
               // memberJson.setClassid("0");
                Log.e("Request param =========", memberJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_CLASS_TEACHER, new Gson().toJson(memberJson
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

    public void getAttendanceForStudent(final String classid, final String date) {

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
                AddAttendanceData addMarkJson = new AddAttendanceData();
                addMarkJson.setYrid(user.getYrid() + "");
                addMarkJson.setClassid(classid);
                addMarkJson.setDate(date);
                addMarkJson.setUserid(user.getUserid());

                Log.e("Request param =========", addMarkJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_ATTENDANCE_TO_MARK, new Gson().toJson(addMarkJson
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
                    } else {
                        Gson gson = new Gson();
                        Type type = new TypeToken<List<AddAttendance>>() {
                        }.getType();
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        examDetailArrayList = gson.fromJson(json, type);
                        Log.e("studentInfo>>>>", examDetailArrayList.size() + "");
                        mAdapter = new AddAttendanceAdapter(getActivity(), examDetailArrayList, AddAttendanceFragment.this);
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

    public void sendStudentAttendance(final String stuId_attendance) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                SendAttendanceData sendMark = new SendAttendanceData();
                sendMark.setStudentid_attandence(stuId_attendance);
                sendMark.setClassid(classId);
                sendMark.setYrid(user.getYrid() + "");
                sendMark.setDate(dateStr);
                Log.e("body =====", new Gson().toJson(sendMark));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.ADD_ATTENDANCE, new Gson().toJson(sendMark));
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
                    if(obj.getString("responseCode").equalsIgnoreCase("200"))
                    Toast.makeText(getActivity(), "Attendance marked successfully", Toast.LENGTH_SHORT).show();
                    else{
                        Toast.makeText(getActivity(),obj.getString("responseData"), Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public String[] attendanceItems = new String[]{"P", "A", "L", "Not available"};

    public String[] attendanceParams = new String[]{"1", "2", "3", "4"};

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btnShow:
                if (classId.length() != 0 && dateStr.length() != 0) {
                    if (Utils.isNetworkAvailable(getActivity()))
                    getAttendanceForStudent(classId, dateStr);
                    else{
                        Utils.showToast(getActivity(),getResources().getString(R.string.internet));
                    }
                }
                else {
                    if (classId.length() == 0) {
                        Utils.showToast(getActivity(), "Please select class");
                    } else if (dateStr.length() == 0) {
                        Utils.showToast(getActivity(), "Please select date");
                    }
                }
                break;

            case R.id.dateBtn:
                DialogFragment newFragment = new DatePickerFragment();
                newFragment.show(getChildFragmentManager(), "datePicker");
                break;
        }
    }


    public static class DatePickerFragment extends DialogFragment
            implements DatePickerDialog.OnDateSetListener {

        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            // Use the current date as the default date in the picker
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            // Create a new instance of DatePickerDialog and return it
            return new DatePickerDialog(getActivity(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            // Do something with the date chosen by the user
            dateStr = year + "-" + (month+1) + "-" + day;
            btnDate.setText(day + "-" + (month+1) + "-" + year);


        }
    }
}

class AddAttendanceData {

    private String yrid;
    private String classid;
    private String date;
    private String userid;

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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "AddAttendanceData{" +
                "yrid='" + yrid + '\'' +
                ", classid='" + classid + '\'' +
                ", date='" + date + '\'' +
                ", userid='" + userid + '\'' +
                '}';
    }
}
class SendAttendanceData {

    private String yrid;
    private String classid;
    private String date;
    private String studentid_attandence;

    public String getStudentid_attandence() {
        return studentid_attandence;
    }

    public void setStudentid_attandence(String studentid_attandence) {
        this.studentid_attandence = studentid_attandence;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
