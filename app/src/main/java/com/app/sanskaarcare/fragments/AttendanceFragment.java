package com.app.sanskaarcare.fragments;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.graphics.drawable.VectorDrawableCompat;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.content.res.AppCompatResources;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Build;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.roomorama.caldroid.CaldroidFragment;
import com.roomorama.caldroid.CaldroidListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.AssignmentAdapter;
import com.app.sanskaarcare.model.Assignment;
import com.app.sanskaarcare.model.Attendance;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

public class AttendanceFragment extends Fragment {

    ArrayList<Attendance> dataList = new ArrayList<>();
    User user;
    int pageSize = 0;
    CaldroidFragment caldroidFragment;
    TextView tvLeave;
    TextView tvPresent;
    TextView tvAbsent;
    int leave = 0;
    int present = 0;
    int absent = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_main_attendance, null);
        caldroidFragment = new CaldroidFragment();

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
//        {
//            Drawable leftDrawable = AppCompatResources
//                    .getDrawable(getActivity(), R.drawable.ic_arrow_back_black_24dp);
//            Drawable rightDrawable =  AppCompatResources
//                    .getDrawable(getActivity(), R.drawable.ic_arrow_forward_black_24dp);
//            //titleTextView.setCompoundDrawablesWithIntrinsicBounds(leftDrawable, null, null, null);
//            caldroidFragment.getLeftArrowButton().setBackgroundDrawable(leftDrawable);
//            caldroidFragment.getRightArrowButton().setBackgroundDrawable(rightDrawable);
//        }
//        else
//        {
//            //Safely create our VectorDrawable on pre-L android versions.
//            Drawable leftDrawable = VectorDrawableCompat
//                    .create(getActivity().getResources(), R.drawable.ic_arrow_back_black_24dp, null);
//            Drawable rightDrawable = VectorDrawableCompat
//                    .create(getActivity().getResources(), R.drawable.ic_arrow_forward_black_24dp, null);
//            caldroidFragment.getLeftArrowButton().setBackground(leftDrawable);
//            caldroidFragment.getRightArrowButton().setBackground(rightDrawable);
//            //titleTextView.setCompoundDrawablesWithIntrinsicBounds(leftDrawable, null, null, null);
//        }
        // caldroidFragment.getLeftArrowButton().setba
        // caldroidFragment.getH
        tvAbsent = (TextView) view.findViewById(R.id.noOfAbsentTv);
        tvPresent = (TextView) view.findViewById(R.id.noOfPresentTv);
        tvLeave = (TextView) view.findViewById(R.id.noOfLeaveTv);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());
        if (Utils.isNetworkAvailable(getActivity())) {
            Calendar cal = Calendar.getInstance();
            int mon = cal.get(Calendar.MONTH) + 1;
            getData(mon);
        } else {
            Utils.showNetworkToast(getActivity());
        }

        // If Activity is created after rotation
        if (savedInstanceState != null) {
            caldroidFragment.restoreStatesFromKey(savedInstanceState,
                    "CALDROID_SAVED_STATE");
        }
        // If activity is created from fresh
        else {
            Bundle args = new Bundle();
            Calendar cal = Calendar.getInstance();
            args.putInt(CaldroidFragment.MONTH, cal.get(Calendar.MONTH) + 1);
            args.putInt(CaldroidFragment.YEAR, cal.get(Calendar.YEAR));
            args.putBoolean(CaldroidFragment.ENABLE_SWIPE, true);
            args.putBoolean(CaldroidFragment.SIX_WEEKS_IN_CALENDAR, true);
            caldroidFragment.setArguments(args);
        }

        // Setup listener
        final CaldroidListener listener = new CaldroidListener() {

            @Override
            public void onSelectDate(Date date, View view) {

            }

            @Override
            public void onChangeMonth(int month, int year) {
                absent = 0;
                present = 0;
                leave = 0;
                if (Utils.isNetworkAvailable(getActivity())) {
                    getData(month);
                }else{
                    Utils.showNetworkToast(getActivity());
                }

            }

            @Override
            public void onLongClickDate(Date date, View view) {

            }

            @Override
            public void onCaldroidViewCreated() {
                if (caldroidFragment.getLeftArrowButton() != null) {

                }
            }

        };

        FragmentTransaction t = getChildFragmentManager().beginTransaction();
        t.replace(R.id.calendar1, caldroidFragment);
        t.commit();
        // Setup Caldroid
        caldroidFragment.setCaldroidListener(listener);

        return view;
    }


    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        if (caldroidFragment != null) {
            caldroidFragment.saveStatesToKey(outState, "CALDROID_SAVED_STATE");
        }

    }

    public void getData(final int mon) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                pDialog.setCancelable(false);
                dataList = new ArrayList<>();
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                //user1.setRowno("0");
                user1.setYrid(user.getYrid());

                user1.setMonthint(mon);

                user1.setStudentid(user.getUserid());

                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_ATTENDANCE, new Gson().toJson(user1));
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
                    Type type = new TypeToken<Attendance>() {
                    }.getType();
                    //String json = obj.getJSONArray("responseData").get(0).toString();
                    //System.out.println(json);
                    dataList.clear();
                    if(obj.optString("responseCode").equalsIgnoreCase("200")){
                    JSONArray dataArray = obj.getJSONArray("responseData");

                    if (dataArray != null && dataArray.length() != 0) {
                        for (int i = 0; i < dataArray.length(); i++) {
                            String json = dataArray.getJSONObject(i).toString();
                            Attendance thought = gson.fromJson(json, type);
                            dataList.add(thought);

                        }
                    }
                        // mAdapter.refreshList(dataList);
                    }
                    pDialog.dismiss();
                    setCalData(dataList);


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    private void setCalData(ArrayList<Attendance> dataList) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
        present = 0;
        absent = 0;
        leave = 0;
        Date date = new Date();
        if (dataList.size() == 0) {
            present = 0;
            absent = 0;
            leave = 0;
           // return;
        }else {
            for (Attendance attendance : dataList) {
                // caldroidFragment.s
                ColorDrawable color = null;
                try {
                    date = sdf.parse(attendance.getDate1());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (attendance.getAttandencetype().equals("P")) {
                    color = new ColorDrawable(Color.parseColor("#5ED600"));
                    present++;
                } else if (attendance.getAttandencetype().equals("A")) {
                    color = new ColorDrawable(Color.RED);
                    absent++;
                } else {
                    color = new ColorDrawable(Color.parseColor("#e3b24b"));
                    leave++;
                }

                caldroidFragment.setBackgroundDrawableForDate(color, date);

                if (attendance.getAttandencetype().equals("P")) {
                    caldroidFragment.setTextColorForDate(R.color.black, date);
                } else if (attendance.getAttandencetype().equals("A")) {
                    caldroidFragment.setTextColorForDate(R.color.white, date);
                } else {
                    caldroidFragment.setTextColorForDate(R.color.black, date);
                }
                //Log.e("caldroid","fragment");
            }

        }
        Log.e("present>>>>>>....",present+"");
        tvPresent.setText(present + " Days");
        tvAbsent.setText(absent + " Days");
        tvLeave.setText(leave + " Days");
        caldroidFragment.refreshView();
    }

}
