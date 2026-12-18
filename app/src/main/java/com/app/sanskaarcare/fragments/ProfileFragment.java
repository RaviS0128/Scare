package com.app.sanskaarcare.fragments;


import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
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
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.app.sanskaarcare.R;

import com.app.sanskaarcare.adapter.CustomReligionSpinnerAdapter;
import com.app.sanskaarcare.model.Profile;
import com.app.sanskaarcare.model.Religion;
import com.app.sanskaarcare.model.Subject;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.FileUtils;
import com.app.sanskaarcare.utils.Utils;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;


public class ProfileFragment extends Fragment implements View.OnClickListener {

    private static final String KEY_MOVIE_TITLE = "key_title";
    public Profile profileMain;
    private TextView txtName;
    private EditText edtAddress, edtPAddress, edtFname, edtLname, edtGender, edtMstatus, edtFatName,  edtPhone, edtMobile, edtENum, edtOtherNum, edtEmail, edtEmail_2;
    private Button btnEdit, buttonUpdate;

    public static EditText edtdoj, edtdoa,edtdob;

    private User user;
    private int pageSize = 0;
    private ImageView imageProfile;
    private RadioGroup marriedStatus;
    private RadioButton maleRadio,femaleRadio;
    private RadioButton marriedRadio,unmarriedRadio;
    private RadioGroup genderStatus;
    private static final int FILE_SELECT_CODE = 0;
    private ImageView uploadPic;
    private Spinner religionSpin;
    private ArrayList<Religion> religions=new ArrayList<>();
    private String religionId="";
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.profile_screen, null);
        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
        pDialog.setCancelable(false);
        pDialog.setMessage("Please wait...");
        imageProfile = (ImageView) view.findViewById(R.id.imageProfile);
        uploadPic = (ImageView) view.findViewById(R.id.uploadPic);
        buttonUpdate = (Button) view.findViewById(R.id.buttonUpdate);
        txtName = (TextView) view.findViewById(R.id.txtName);
        religionSpin = (Spinner)view.findViewById(R.id.spinReligion);
        marriedStatus =(RadioGroup) view.findViewById(R.id.maritalGrp);
        genderStatus = (RadioGroup) view.findViewById(R.id.genderRadioGrp);

        maleRadio = (RadioButton) view.findViewById(R.id.maleRadio);
        femaleRadio = (RadioButton) view.findViewById(R.id.femaleRadio);
        marriedRadio = (RadioButton) view.findViewById(R.id.marriedRadio);
        unmarriedRadio = (RadioButton) view.findViewById(R.id.unmarriedRadio);

        edtAddress = (EditText) view.findViewById(R.id.edtAddress);
        edtPAddress = (EditText) view.findViewById(R.id.edtPAddress);
        edtdob = (EditText) view.findViewById(R.id.edtdob);
        edtFname = (EditText) view.findViewById(R.id.edtFname);
        edtLname = (EditText) view.findViewById(R.id.edtLname);
        edtGender = (EditText) view.findViewById(R.id.edtGender);
        edtMstatus = (EditText) view.findViewById(R.id.edtMstatus);
        edtFatName = (EditText) view.findViewById(R.id.edtFatName);
        edtdoj = (EditText) view.findViewById(R.id.edtdoj);
        edtdoa = (EditText) view.findViewById(R.id.edtdoa);
        edtPhone = (EditText) view.findViewById(R.id.edtPhone);
        edtMobile = (EditText) view.findViewById(R.id.edtMobile);
        edtENum = (EditText) view.findViewById(R.id.edtENum);
        edtOtherNum = (EditText) view.findViewById(R.id.edtOtherNum);
        edtEmail = (EditText) view.findViewById(R.id.edtEmail);
        edtEmail_2 = (EditText) view.findViewById(R.id.edtEmail_2);

        btnEdit = (Button) view.findViewById(R.id.btnEdit);
        btnEdit.setOnClickListener(this);
        buttonUpdate.setOnClickListener(this);
        edtdob.setOnClickListener(this);
        edtdoa.setOnClickListener(this);
        edtdoj.setOnClickListener(this);

        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            btnEdit.setVisibility(View.VISIBLE);
            buttonUpdate.setVisibility(View.GONE);
        } else {
            buttonUpdate.setVisibility(View.GONE);
            btnEdit.setVisibility(View.GONE);
        }
        uploadPic.setVisibility(View.GONE);
        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        }else{
            Utils.showNetworkToast(getActivity());
        }


        uploadPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showFileChooser();
            }
        });

        marriedStatus.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if(i==R.id.marriedRadio){
                    marital = "Married";
                }else if(i==R.id.unmarriedRadio){
                    marital = "Unmarried";
                }
            }
        });

        genderStatus.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                if(i==R.id.maleRadio){
                    gender="Male";
                }else if(i==R.id.femaleRadio){
                    gender="Female";
                }
            }
        });
        religionSpin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                religionId = religions.get(i).getReligioncd();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        return view;
    }

   // boolean ismarried=false;
    String gender="";
    String marital="";
    String religionName="";

    public void setData(Profile profile) {
        religionName = profile.getReligion();
        for (int i=0;i<religions.size();i++){
            if(religions.get(i).getReligion().equalsIgnoreCase(religionName)){
                religionId = religions.get(i).getReligioncd();
                religionSpin.setSelection(i);
                break;
            }
        }
        txtName.setText(profile.getName());
        edtAddress.setText(profile.getAddress());
        edtPAddress.setText(profile.getPaddress());
        edtFname.setText(profile.getFirstname());
        edtLname.setText(profile.getLastname());
        if(profile.getGender().equalsIgnoreCase("Male")){
            maleRadio.setChecked(true);
        }
        if(profile.getGender().equalsIgnoreCase("Female")){
            femaleRadio.setChecked(true);
        }
        if(profile.getMarriedstatus().equalsIgnoreCase("Married")){
            marriedRadio.setChecked(true);
        }
        if(profile.getMarriedstatus().equalsIgnoreCase("Unmarried")){
            unmarriedRadio.setChecked(true);
        }
        edtGender.setText(profile.getGender());
        edtMstatus.setText(profile.getMarriedstatus());
        edtFatName.setText(profile.getFathername());
        edtdoj.setText(profile.getDoj());
        edtdob.setText(profile.getDob());
        edtdoa.setText(profile.getDoannerversary());
        edtPhone.setText(profile.getPhone());
        edtMobile.setText(profile.getMobile());
        edtEmail.setText(profile.getEmail());
        edtEmail_2.setText(profile.getEmail2());
        edtOtherNum.setText(profile.getFathermob());
        edtENum.setText(profile.getEmergencyno());

        if (profile.getProfilepic() != null)
            Glide.with(getActivity()).load(Uri.parse(profile.getProfilepic())).into(imageProfile);

        if(profile.getProfilepic()!=null){
            String url = profile.getProfilepic();
            if(url.contains(".")) {
                fileExn = url.substring(url.lastIndexOf(".")+1);
            }
//            if(profile.getProfilepic().endsWith(".jpg")||profile.getProfilepic().endsWith(".jpeg")
//                    ||profile.getProfilepic().endsWith(".png")){
//                profileMain.setBase64string(Utils.loadBase64FromURL(profile.getProfilepic()));
//            }
        }

    }

    ProgressDialog pDialog;

    public void submitData(final Profile profile1) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {


            @Override
            protected void onPreExecute() {

            }

            @Override
            protected String doInBackground(String... strings) {
                SyncMessage syncMessage = null;
                profile1.setName(profileMain.getName());
                profile1.setMobile2(profileMain.getMobile2());
                profile1.setReligion(religionId);
                profile1.setMidname(profileMain.getMidname());
                profile1.setFextention(fileExn);
                Log.e("fileExn",""+fileExn);


                if(profile1.getEmail()==null || profile1.getEmail().length()==0){
                    profile1.setEmail(profileMain.getEmail());
                }
                if(profile1.getEmail2()==null ||profile1.getEmail2().length()==0){
                    profile1.setEmail2(profileMain.getEmail2());
                }
                if(profile1.getMarriedstatus()==null || profile1.getMarriedstatus().length()==0){
                    profile1.setMarriedstatus(profileMain.getMarriedstatus());
                }
                if(profile1.getGender()==null ||profile1.getGender().length()==0){
                    profile1.setGender(profileMain.getGender());
                }
                if(profile1.getAddress()==null ||profile1.getAddress().length()==0){
                    profile1.setAddress(profileMain.getAddress());
                }
                if(profile1.getDoannerversary()==null ||profile1.getDoannerversary().length()==0){
                    profile1.setDoannerversary(getNewDate(profileMain.getDoannerversary()));
                }
                if(profile1.getDob()==null || profile1.getDob().length()==0){
                    Log.e("doj>>",getNewDate(profileMain.getDob()));
                    profile1.setDob(getNewDate(profileMain.getDob()));
                }
                if(profile1.getDoj()==null ||profileMain.getDoj().length()==0){
                    profile1.setDoj(getNewDate(profileMain.getDoj()));
                }
                if(profile1.getEmergencyno()==null ||profile1.getEmergencyno().length()==0){
                    profile1.setEmergencyno(profileMain.getEmergencyno());
                }
                if(profile1.getFathermob()==null || profile1.getFathermob().length()==0){
                    profile1.setFathermob(profileMain.getFathermob());
                }
                if(profile1.getFathername()==null ||profile1.getFathername().length()==0){
                    profile1.setFathername(profileMain.getFathername());
                }
                if(profile1.getFirstname()==null || profile1.getFirstname().length()==0){
                    profile1.setFirstname(profileMain.getFirstname());
                }
                if(profile1.getLastname()==null || profile1.getLastname().length()==0){
                    profile1.setLastname(profileMain.getLastname());
                }
                if(profile1.getPhone()==null || profile1.getPhone().length()==0){
                    profile1.setPhone(profileMain.getPhone());
                }
                if(profile1.getPaddress()==null || profile1.getPaddress().length()==0){
                    profile1.setPaddress(profileMain.getPaddress());
                }
                if(profile1.getMobile()==null || profile1.getMobile().length()==0){
                    profile1.setMobile(profileMain.getMobile());
                }
                if(profile1.getBase64string()==null || profile1.getBase64string().length()==0){

                    if(profileMain.getProfilepic()!=null&&(profileMain.getProfilepic().endsWith(".jpg") || profileMain.getProfilepic().endsWith(".png") ||
                            profileMain.getProfilepic().endsWith(".jpeg"))){
                        profile1.setBase64string(profileMain.getBase64string());
                    }else{
                        profile1.setBase64string("");
                    }
                }

                if(profile1.getBase64string()==null){
                    profile1.setBase64string("");
                }
                profile1.setProfilepic(null);
                syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.EDIT_TEACHER_PROFILE, new Gson().toJson(profile1));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                Log.e("profile1 data====== ", new Gson().toJson(profile1));
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    if (obj.optString("responseCode").equalsIgnoreCase("200")) {
                        Toast.makeText(getActivity(), "Profile updated successfully", Toast.LENGTH_LONG).show();
                    }else{
                        Utils.showToast(getActivity(),"Something went wrong!!");
                    }
                    //pDialog.dismiss();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();
    }

    public String getNewDate(String date){
        String pattern = "dd-MM-yyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        String patternNew = "yyyy-MM-dd";
        SimpleDateFormat simpleDateFormatNew = new SimpleDateFormat(patternNew);
        String dateStr="";
        try {
            Date dateNew = simpleDateFormat.parse(date);
            dateStr =  simpleDateFormatNew.format(dateNew);
        }catch (Exception e){
            e.printStackTrace();
        }
        return dateStr;
    }

    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            //ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {

                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                ProfileJson profileJson = new ProfileJson();
                profileJson.setUsername(user.getUsername());
                profileJson.setIsrole(user.getRolename());
                Log.e("body =====", new Gson().toJson(profileJson));
                SyncMessage syncMessage = null;
                // if (user.getRolename().equalsIgnoreCase("Teacher")) {
                syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.VIEW_TEACHER_PROFILE, new Gson().toJson(profileJson));

                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {
//                if (pDialog != null)
//                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<Profile>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").get(0).toString();
                    System.out.println(json);
                    profileMain = gson.fromJson(json, type);
                    if(profileMain.getProfilepic()!=null){

                        if(profileMain.getProfilepic().endsWith(".jpg")||profileMain.getProfilepic().endsWith(".jpeg")
                                ||profileMain.getProfilepic().endsWith(".png")){
                            profileMain.setBase64string(Utils.loadBase64FromURL(profileMain.getProfilepic()));
                        }
                    }
                    getReligionData();

                   // pDialog.dismiss();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();


    }

    public void enableEdt(boolean isEdit) {

        txtName.setEnabled(isEdit);
        edtAddress.setEnabled(isEdit);
        edtPAddress.setEnabled(isEdit);
        edtFname.setEnabled(isEdit);
        edtLname.setEnabled(isEdit);
        edtGender.setEnabled(isEdit);
        edtMstatus.setEnabled(isEdit);
        edtFatName.setEnabled(isEdit);
        edtdoj.setEnabled(isEdit);
        edtdoa.setEnabled(isEdit);
        //edtPAddress.setEnabled(isEdit);
        edtMobile.setEnabled(isEdit);
        edtEmail.setEnabled(isEdit);
        edtEmail_2.setEnabled(isEdit);
        edtPhone.setEnabled(isEdit);
        edtdob.setEnabled(isEdit);
        edtOtherNum.setEnabled(isEdit);
        edtENum.setEnabled(isEdit);
    }

    boolean isEditClick = false;
    static boolean isDOA = false;
    static boolean isDOB = false;
    static boolean isDOJ = false;

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btnEdit:
                if (!isEditClick) {
                    isEditClick = true;
                    btnEdit.setText("View");
                    buttonUpdate.setVisibility(View.VISIBLE);
                    uploadPic.setVisibility(View.VISIBLE);
                } else {
                    isEditClick = false;
                    btnEdit.setText("Edit");
                    buttonUpdate.setVisibility(View.GONE);
                    uploadPic.setVisibility(View.GONE);
                }

                enableEdt(isEditClick);
                break;

            case R.id.buttonUpdate:
                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
                Profile profile = new Profile();
                profile.setUserid(user.getUserid());
                if (edtAddress.getText().toString().trim().length() > 0)
                    profile.setAddress(edtAddress.getText().toString().trim());

                if (DOA_Str.length() > 0)
                    profile.setDoannerversary(DOA_Str);

                if (DOB_Str.length() > 0)
                    profile.setDob(DOB_Str);

                if (DOJ_Str.length() > 0)
                    profile.setDoj(DOJ_Str);

                if (edtEmail.getText().toString().trim().length() > 0)
                    profile.setEmail(edtEmail.getText().toString().trim());

                if (edtEmail_2.getText().toString().trim().length() > 0)
                    profile.setEmail2(edtEmail_2.getText().toString().trim());

                if (edtENum.getText().toString().trim().length() > 0)
                    profile.setEmergencyno(edtENum.getText().toString().trim());

                if (edtOtherNum.getText().toString().trim().length() > 0)
                    profile.setFathermob(edtOtherNum.getText().toString().trim());

                if (edtFatName.getText().toString().trim().length() > 0)
                    profile.setFathername(edtFatName.getText().toString().trim());

                if (edtFname.getText().toString().trim().length() > 0)
                    profile.setFirstname(edtFname.getText().toString().trim());

                if (edtLname.getText().toString().trim().length() > 0)
                    profile.setLastname(edtLname.getText().toString().trim());

                if (marital.toString().trim().length() > 0)
                    profile.setMarriedstatus(marital.toString().trim());

                if (gender.toString().trim().length() > 0)
                    profile.setGender(gender);

                if (edtPhone.getText().toString().trim().length() > 0)
                    profile.setPhone(edtPhone.getText().toString().trim());

                if (edtPAddress.getText().toString().trim().length() > 0)
                    profile.setPaddress(edtPAddress.getText().toString().trim());

                if (edtMobile.getText().toString().trim().length() > 0)
                    profile.setMobile(edtMobile.getText().toString().trim());

                if(fileBase64!=null && fileBase64.length()!=0) {
                    profile.setBase64string(fileBase64);
                }else{
                    if(profileMain.getBase64string()!=null && profileMain.getBase64string().length()!=0)
                        profile.setBase64string(profileMain.getBase64string());
                }

                if (Utils.isNetworkAvailable(getActivity())) {
                    submitData(profile);
                }else{
                    Utils.showNetworkToast(getActivity());
                }

                break;

            case R.id.edtdoj:
                isDOJ = true;
                isDOA = false;
                isDOB = false;
                DialogFragment newFragment = new DatePickerFragment();
                newFragment.show(getChildFragmentManager(), "datePicker");
                break;

            case R.id.edtdoa:
                isDOA = true;
                isDOB = false;
                isDOJ = false;
                DialogFragment newFragment1 = new DatePickerFragment();
                newFragment1.show(getChildFragmentManager(), "datePicker1");
                break;

            case R.id.edtdob:
                isDOB = true;
                isDOA = false;
                isDOJ = false;
                DialogFragment newFragment2 = new DatePickerFragment();
                newFragment2.show(getChildFragmentManager(), "datePicker2");
                break;

        }
    }
    static String DOA_Str="";
    static String DOJ_Str="";
    static String DOB_Str="";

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
            if(isDOA){
                DOA_Str = year+"-"+(month+1)+"-"+day;
                edtdoa.setText(day+"-"+(month+1)+"-"+year);
            }
            if(isDOB){
                DOB_Str = year+"-"+(month+1)+"-"+day;
                edtdob.setText(day+"-"+(month+1)+"-"+year);
            }
            if(isDOJ){
                DOJ_Str = year+"-"+(month+1)+"-"+day;
                edtdoj.setText(day+"-"+(month+1)+"-"+year);
            }
        }

    }

    private void showFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        try {
            startActivityForResult(
                    Intent.createChooser(intent, "Select a picture"),
                    FILE_SELECT_CODE);
        } catch (android.content.ActivityNotFoundException ex) {
            // Potentially direct the user to the Market with a Dialog
            Toast.makeText(getActivity(), "Please install a File Manager.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    String fileExn;
    String fileBase64;

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case FILE_SELECT_CODE:
                String displayName = null;
                if (resultCode != RESULT_CANCELED) {
                    if (resultCode == RESULT_OK) {
                        // Get the Uri of the selected file
                        Uri uri = data.getData();
                        String uriString = uri.toString();
                        String filePath = FileUtils.getPath(getActivity(), uri);
                        if (filePath != null) {
                             fileExn = filePath.substring(filePath.lastIndexOf(".")+1);
                            fileBase64 = Utils.encodeFileToBase64Binary(filePath);
                           // if (profile.getProfilepic() != null)
                           // Glide.with(getActivity()).load(Uri.parse(filePath)).into(imageProfile);
                            Glide.with(getActivity()).load(new File(filePath)).into(imageProfile);

                        }
                       // txtFileName.setText(filePath.substring(filePath.lastIndexOf("/")));
                        Log.e("onActivityResult", filePath+"");

                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }


    public void getReligionData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            @Override
            protected void onPreExecute() {
                religions = new ArrayList<>();
            }

            @Override
            protected String doInBackground(String... strings) {
                ReligionJSON user1 = new ReligionJSON();
                user1.setUserid(user.getUserid());
                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_RELIGION, new Gson().toJson(user1));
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
                    Type type = new TypeToken<List<Religion>>() {
                    }.getType();
                    if(obj.optString("responseCode").equalsIgnoreCase("200")) {
                        String json = obj.getJSONArray("responseData").toString();
                        religions = gson.fromJson(json, type);
                        CustomReligionSpinnerAdapter adapter = new CustomReligionSpinnerAdapter(getActivity(),religions);
                        religionSpin.setAdapter(adapter);
                        setData(profileMain);
                        enableEdt(false);

                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }

                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }
}


class ProfileJson {

    private String username;
    private String isrole;


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIsrole() {
        return isrole;
    }

    public void setIsrole(String isrole) {
        this.isrole = isrole;
    }

    @Override
    public String toString() {
        return "ProfileJson{" +
                "username='" + username + '\'' +
                ", isrole='" + isrole + '\'' +
                '}';
    }
}

class ReligionJSON {

    private String userid;

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }
}