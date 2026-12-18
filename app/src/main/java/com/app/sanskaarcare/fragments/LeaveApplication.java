package com.app.sanskaarcare.fragments;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import com.google.gson.Gson;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.util.Calendar;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.DateListener;
import com.app.sanskaarcare.model.LeaveApp;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class LeaveApplication extends Fragment implements DateListener {

    private DatePicker eventDatePicker;
    private Context context;
    private TextView txtAdmissionNo, txtFatherName, txtMotherName, txtDob, txtDoa, txtContactNo, txtAddress, txtClass, txtName;
    private static final String KEY_MOVIE_TITLE = "key_title";


    public static LeaveApplication newInstance(String movieTitle) {
        LeaveApplication fragmentWelcome = new LeaveApplication();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentWelcome.setArguments(args);

        return fragmentWelcome;
    }

    User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.leave_application, null);
        context = getActivity();

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());
        initView(view);
        return view;
    }

    DateListener listener = null;
    TextView txtStudentName;
    EditText txtDayTv;
    static TextView txtFromDate;
    EditText txtReason;
    EditText txtSubmittedBy;
    static TextView txtToDate;
    DatePickerDialog dpd = null;

    public void initView(View view) {

        txtStudentName = (TextView) view.findViewById(R.id.studentName);
        txtDayTv = (EditText) view.findViewById(R.id.dayText);
        txtDayTv.setVisibility(View.GONE);
        txtFromDate = (TextView) view.findViewById(R.id.fromDate);
        txtReason = (EditText) view.findViewById(R.id.reasonText);
        txtSubmittedBy = (EditText) view.findViewById(R.id.submittedBy);
        txtToDate = (TextView) view.findViewById(R.id.toDate);
        Button submittBtn = (Button) view.findViewById(R.id.submitBtn);
        txtStudentName.setText(user.getName() + " " + user.getClassName());
        final Calendar now = Calendar.getInstance();

        txtFromDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DialogFragment newFragment = new DatePickerFragment();
                newFragment.show(getActivity().getSupportFragmentManager(), "datePicker");
            }
        });

        txtToDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DialogFragment newFragment = new DatePickerFragmentTo();
                newFragment.show(getActivity().getSupportFragmentManager(), "datePickerto");
            }
        });

        submittBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String dateFromStr = txtFromDate.getText().toString().trim();
                // String dayStr = txtDayTv.getText().toString().trim();
                String dateToStr = txtToDate.getText().toString().trim();
                String submitStr = txtSubmittedBy.getText().toString().trim();
                String reasonStr = txtReason.getText().toString().trim();

                if (dateFromStr.length() != 0 &&
                                reasonStr.length() != 0
                                && submitStr.length() != 0 &&
                                dateToStr.length() != 0) {
                    if (Utils.isNetworkAvailable(getActivity())) {
                        saveData(dateToStr, dateFromStr, reasonStr, submitStr);
                    }else{
                        Utils.showNetworkToast(getActivity());
                    }

                } else {
                    if (dateFromStr.length() == 0) {
                        Utils.showToast(context, "Please enter start date");
                    } else if (dateToStr.length() == 0) {
                        Utils.showToast(context, "Please enter end date");
                    } else if (reasonStr.length() == 0) {
                        Utils.showToast(context, "Please enter reason for leave");
                    } else if (submitStr.length() == 0) {
                        Utils.showToast(context, "Please enter submitted by");
                    }
                }
            }
        });

    }

    public void saveData(String dateTo, String dateFrom, String reason, String submittedBy) {

        final LeaveApp leaveApp = new LeaveApp();
        leaveApp.setTodate(toDate);
        leaveApp.setFromdate(fromDate);
        leaveApp.setUsername(user.getUsername());
        leaveApp.setSubmitby(submittedBy);
        leaveApp.setReason(reason);
        leaveApp.setYrid(user.getYrid());
        leaveApp.setUserid(user.getUserid());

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
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.LEAVE_APPLICATION, new Gson().toJson(leaveApp));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                Log.e("Data ===", s);
                try {
                    txtDayTv.setText("");
                    txtToDate.setText("");
                    txtFromDate.setText("");
                    txtReason.setText("");
                    txtSubmittedBy.setText("");
                    Utils.showToast(context, "Leave application submitted successfully");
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
    public void onDateSet(String date) {
        Utils.showToast(context, date);
    }

    public static class DatePickerFragment extends DialogFragment
            implements android.app.DatePickerDialog.OnDateSetListener {
        DateListener listener;
        // String dateStr="";

        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            // Use the current date as the default date in the picker
            //  listener = this;

            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            // Create a new instance of DatePickerDialog and return it
            return new android.app.DatePickerDialog(getActivity(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            // Do something with the date chosen by the user
            dateStrFrom = day + "-" + (month + 1) + "-" + year;
            Log.e("date", dateStrFrom);
            txtFromDate.setText(dateStrFrom);
            //   Utils.showToast(getActivity(),dateStr);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, (month + 1));
            cal.set(Calendar.DAY_OF_MONTH, day);
            fromDate = cal.getTime();
        }
    }

    static String dateStrFrom = "";
    static String dateStrTo = "";
    static Date toDate;
    static Date fromDate;

    public static class DatePickerFragmentTo extends DialogFragment
            implements android.app.DatePickerDialog.OnDateSetListener {
        DateListener listener;


        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            // Use the current date as the default date in the picker
            //listener = this;
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            // Create a new instance of DatePickerDialog and return it
            return new android.app.DatePickerDialog(getActivity(), this, year, month, day);
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
            // Do something with the date chosen by the user
            dateStrTo = day + "-" + (month + 1) + "-" + year;
            //   SimpleDateFormat sdfTo = new SimpleDateFormat("dd-MM-yyyy");
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, (month + 1));
            cal.set(Calendar.DAY_OF_MONTH, day);
            toDate = cal.getTime();
            Log.e("date", dateStrTo);
            txtToDate.setText(dateStrTo);
            //Utils.showToast(getActivity(),dateStr);
        }


    }


}