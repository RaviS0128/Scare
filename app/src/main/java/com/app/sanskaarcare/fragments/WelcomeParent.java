package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.ImageAdapter;
import com.app.sanskaarcare.adapter.NewsAdapter;
import com.app.sanskaarcare.adapter.StudentBirthdayAdapter;
import com.app.sanskaarcare.adapter.TeacherBirthdayAdapter;
import com.app.sanskaarcare.model.StudentInfo;
import com.app.sanskaarcare.model.Studentbirthday;
import com.app.sanskaarcare.model.Teacherbirthday;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class WelcomeParent extends Fragment {

    private DatePicker eventDatePicker;
    private RecyclerView teacherRecyclerView;
    private RecyclerView classMatRecyclerView;
    private RecyclerView newsRecyclerView;
    private NewsAdapter newsAdapter;
    private RecyclerView.LayoutManager mLayoutManager;
    private RecyclerView.Adapter mAdapter;
    private TeacherBirthdayAdapter teacherBirthdayAdapter;
    private StudentBirthdayAdapter studentBirthdayAdapter;
    private ArrayList<Integer> alImage;
    private Context context;
    private StudentInfo studentInfo;
    private TextView classMatesTitle;
    private ArrayList<Teacherbirthday> teacherbirthday = new ArrayList<>();
    private ArrayList<Studentbirthday> studentbirthday = new ArrayList<>();
    private ImageView userPic;

    private TextView txtAdmissionNo, txtFatherName, txtMotherName, txtDob, txtDoa, txtContactNo, txtAddress, txtClass, txtName;
    private static final String KEY_MOVIE_TITLE = "key_title";


    public static WelcomeParent newInstance(String movieTitle) {
        WelcomeParent fragmentWelcome = new WelcomeParent();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentWelcome.setArguments(args);

        return fragmentWelcome;
    }

    User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.welcome_parent_section, null);
        context = getActivity();

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());
        initView(view);

        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        }else{
            Utils.showNetworkToast(getActivity());
        }

        return view;
    }

    public void initView(View view) {

        alImage = new ArrayList<>(Arrays.asList(R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image, R.drawable.no_image));

        // Calling the RecyclerView
        teacherRecyclerView = (RecyclerView) view.findViewById(R.id.teacherRecyclerView);
        teacherRecyclerView.setHasFixedSize(true);

        classMatRecyclerView = (RecyclerView) view.findViewById(R.id.classMatRecyclerView);
        classMatRecyclerView.setHasFixedSize(true);

        newsRecyclerView = (RecyclerView) view.findViewById(R.id.newsRecyclerView);
        newsRecyclerView.setHasFixedSize(true);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        teacherRecyclerView.setLayoutManager(mLayoutManager);
        classMatRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false));

        mAdapter = new ImageAdapter(getActivity(), alImage);


        teacherBirthdayAdapter = new TeacherBirthdayAdapter(getActivity(), teacherbirthday);
        studentBirthdayAdapter = new StudentBirthdayAdapter(getActivity(), studentbirthday);
        teacherRecyclerView.setAdapter(teacherBirthdayAdapter);
        classMatRecyclerView.setAdapter(studentBirthdayAdapter);

        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(context);
        newsRecyclerView.setLayoutManager(mLayoutManager);
        newsRecyclerView.setItemAnimator(new DefaultItemAnimator());

        txtAdmissionNo = (TextView) view.findViewById(R.id.txtAdmissionNo);
        txtFatherName = (TextView) view.findViewById(R.id.txtFatherName);
        userPic = (ImageView) view.findViewById(R.id.userPic);
        txtMotherName = (TextView) view.findViewById(R.id.txtMotherName);
        txtDob = (TextView) view.findViewById(R.id.txtDob);
        txtDoa = (TextView) view.findViewById(R.id.txtDoa);
        txtContactNo = (TextView) view.findViewById(R.id.txtContactNo);
        txtAddress = (TextView) view.findViewById(R.id.txtAddress);
        txtClass = (TextView) view.findViewById(R.id.txtClass);
        txtName = (TextView) view.findViewById(R.id.txtName);
        thoughtTv = (TextView) view.findViewById(R.id.thoughtText);
        classMatesTitle = (TextView) view.findViewById(R.id.classMatesTitle);
        teacherAddress = (TextView) view.findViewById(R.id.txtAddressTeacher);
        teacherPhone = (TextView) view.findViewById(R.id.phoneTeacher);
        teacherDob = (TextView) view.findViewById(R.id.txtDobTeacher);
        teacherLayout = (LinearLayout)view.findViewById(R.id.teacherLayout);
        studentLayout = (LinearLayout)view.findViewById(R.id.parentLayout);
    }

    TextView thoughtTv;
    LinearLayout teacherLayout;
    LinearLayout studentLayout;
    TextView teacherAddress;
    TextView teacherPhone;
    TextView teacherDob;

    public void setData(String thought) {
        txtAdmissionNo.setText(studentInfo.getAdmissionno());
        txtAddress.setText(studentInfo.getAddress());
        txtClass.setText("Class: " + studentInfo.getClassname());
        txtName.setText(studentInfo.getName());
        txtContactNo.setText(studentInfo.getContactno());
        txtDoa.setText(studentInfo.getDateofadminssion());
        txtDob.setText(studentInfo.getDateofbirth());
        txtFatherName.setText(studentInfo.getFathername());
        txtMotherName.setText(studentInfo.getMothername());
        thoughtTv.setText(Html.fromHtml(thought));

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            txtClass.setVisibility(View.GONE);
            txtAddress.setVisibility(View.GONE);
            teacherAddress.setText(studentInfo.getAddress());
            teacherPhone.setText(studentInfo.getContactno());
            teacherDob.setText("Date of Birth: "+studentInfo.getDateofbirth());
            teacherLayout.setVisibility(View.VISIBLE);
            studentLayout.setVisibility(View.GONE);
        }else {
            teacherLayout.setVisibility(View.GONE);
            studentLayout.setVisibility(View.VISIBLE);
        }

        if (user.getRolename().equalsIgnoreCase("Parent") || user.getRolename().equalsIgnoreCase("Student")) {
            classMatesTitle.setText("Classmate Birthday");
        } else {
            classMatesTitle.setText("Student Birthday");
        }

        Glide.with(context)
                .load(studentInfo.getProfilepic())
                .placeholder(R.drawable.default_user)
                .error(R.drawable.default_user)
                .into(userPic);
    }

    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(context, R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setUsername(user.getUsername());
                user1.setIsrole(user.getRolename());
                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_DASHBOARD, new Gson().toJson(user1));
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
                    Type type = new TypeToken<StudentInfo>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").get(0).toString();
                    JSONObject data = obj.getJSONArray("responseData").getJSONObject(0);
                    JSONArray thoughts = data.getJSONArray("todaythought");
                    String thought = thoughts.getJSONObject(0).getString("thoughttxt");
                    studentInfo = gson.fromJson(json, type);
                    if (studentInfo.getTeacherbirthday() != null && studentInfo.getTeacherbirthday().size() > 0)
                        teacherbirthday = studentInfo.getTeacherbirthday();
                    if (studentInfo.getStudentbirthday() != null && studentInfo.getStudentbirthday().size() > 0)
                        studentbirthday = studentInfo.getStudentbirthday();
                    Log.e("studentInfo>>>>", studentInfo.getNewsnotice().size() + "");

                    if (data != null) {
                        user.setClassid(data.getInt("classid") + "");
                        user.setUserid(data.getInt("userid") + "");
                        user.setYrid(data.getInt("yrid"));
                        user.setClassName(data.getString("classname"));
                        user.setName(data.getString("name"));
                    }
                    ScarePrefrences.setPref(getActivity(), "user_obj", new Gson().toJson(user));

                    newsAdapter = new NewsAdapter(context, studentInfo.getNewsnotice());
                    newsRecyclerView.setAdapter(newsAdapter);

                    teacherBirthdayAdapter = new TeacherBirthdayAdapter(getActivity(), teacherbirthday);
                    studentBirthdayAdapter = new StudentBirthdayAdapter(getActivity(), studentbirthday);
                    teacherRecyclerView.setAdapter(teacherBirthdayAdapter);
                    classMatRecyclerView.setAdapter(studentBirthdayAdapter);

                    setData(thought);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

}