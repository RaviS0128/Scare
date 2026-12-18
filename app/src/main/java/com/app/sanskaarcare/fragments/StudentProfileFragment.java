package com.app.sanskaarcare.fragments;


import android.app.ProgressDialog;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.StudentProfile;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;


public class StudentProfileFragment extends Fragment implements View.OnClickListener {

    private static final String KEY_MOVIE_TITLE = "key_title";
    public StudentProfile profile;
    private EditText  edtPAddress, edtName,edtFatName;
    private EditText edtFatherDesignation, edtFatPhone, edtFatDOB, edtMotherName, edtMotherDesig, edtMotherPhone,
            edtMotherDOB, edtContactPerson, edtContactMobile, edtContactEmail, edtBloodGroup, edtReligion, edtNationality, edtMedicalHistory, edtHouse,
            edtClassName, edtSection, edtFatherAdd, edtFatOfficialAddress, edtFatEmail1, edtFatEmail2, edtFatMob2,
            edtFatProfession, edtMotherAdd, edtMotherEmail1, edtMotherOfficialAdd, edtMotherEmail2, edtMotherMob, edtMotherProf, edtTransport, edtSiblings;

    public static EditText edtdoj, edtdoa, edtdob;

    private User user;
    private ImageView imageProfile;
    private RadioButton maleRadio, femaleRadio;
    private RadioGroup genderStatus;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.student_profile_screen, null);
        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");

        imageProfile = (ImageView) view.findViewById(R.id.imageProfile);
        genderStatus = (RadioGroup) view.findViewById(R.id.genderRadioGrp);

        maleRadio = (RadioButton) view.findViewById(R.id.maleRadio);
        femaleRadio = (RadioButton) view.findViewById(R.id.femaleRadio);

        edtPAddress = (EditText) view.findViewById(R.id.edtPAddress);
        edtdob = (EditText) view.findViewById(R.id.edtdob);
        edtName = (EditText) view.findViewById(R.id.edtName);
        edtFatName = (EditText) view.findViewById(R.id.edtFatName);
        edtFatherDesignation = (EditText) view.findViewById(R.id.edtFatherDesignation);
        edtdoa = (EditText) view.findViewById(R.id.edtAdmissionDate);

        edtFatDOB = (EditText) view.findViewById(R.id.edtFatDOB);
        edtFatPhone = (EditText) view.findViewById(R.id.edtFatPhone);
        edtMotherName = (EditText) view.findViewById(R.id.edtMotherName);
        edtMotherDesig = (EditText) view.findViewById(R.id.edtMotherDesig);
        edtFatherDesignation = (EditText) view.findViewById(R.id.edtFatherDesignation);
        edtContactEmail = (EditText) view.findViewById(R.id.edtContactEmail);
        edtContactMobile = (EditText) view.findViewById(R.id.edtContactMobile);
        edtContactPerson = (EditText) view.findViewById(R.id.edtContactPerson);

        edtMotherDOB = (EditText) view.findViewById(R.id.edtMotherDOB);
        edtMotherPhone = (EditText) view.findViewById(R.id.edtMotherPhone);
        edtBloodGroup = (EditText) view.findViewById(R.id.edtBloodGroup);
        edtReligion = (EditText) view.findViewById(R.id.edtReligion);
        edtNationality = (EditText) view.findViewById(R.id.edtNationality);
        edtMedicalHistory = (EditText) view.findViewById(R.id.edtMedicalHistory);

        edtHouse = (EditText) view.findViewById(R.id.edtHouse);
        edtClassName = (EditText) view.findViewById(R.id.edtClassName);
        edtSection = (EditText) view.findViewById(R.id.edtSection);
        edtFatherAdd = (EditText) view.findViewById(R.id.edtFatherAdd);
        edtFatOfficialAddress = (EditText) view.findViewById(R.id.edtFatOfficialAddress);
        edtFatEmail1 = (EditText) view.findViewById(R.id.edtFatEmail1);
        edtFatEmail2 = (EditText) view.findViewById(R.id.edtFatEmail2);
        edtFatMob2 = (EditText) view.findViewById(R.id.edtFatMob2);
        edtFatProfession = (EditText) view.findViewById(R.id.edtFatProfession);
        edtMotherAdd = (EditText) view.findViewById(R.id.edtMotherAdd);
        edtMotherEmail1 = (EditText) view.findViewById(R.id.edtMotherEmail1);
        edtMotherOfficialAdd = (EditText) view.findViewById(R.id.edtMotherOfficialAdd);
        edtMotherEmail2 = (EditText) view.findViewById(R.id.edtMotherEmail2);
        edtMotherMob = (EditText) view.findViewById(R.id.edtMotherMob);
        edtMotherProf = (EditText) view.findViewById(R.id.edtMotherProf);
        edtTransport = (EditText) view.findViewById(R.id.edtTransport);
        edtSiblings = (EditText) view.findViewById(R.id.edtTransport);

        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());

        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        }else{
            Utils.showNetworkToast(getActivity());
        }

        return view;
    }

    public void setData(StudentProfile profile) {
        edtPAddress.setText(profile.getStaddrres());
        edtName.setText(profile.getStname());
        if (profile.getGender().equalsIgnoreCase("Male")) {
            maleRadio.setChecked(true);
        }
        if (profile.getGender().equalsIgnoreCase("Female")) {
            femaleRadio.setChecked(true);
        }

        edtFatName.setText(profile.getFathername());
        edtdoa.setText(profile.getStdoad());
        edtdob.setText(profile.getDob());

        if (profile.getProfilepic() != null)
            Glide.with(getActivity()).load(Uri.parse(profile.getProfilepic())).into(imageProfile);

        edtFatDOB.setText(profile.getFatherdob());
        edtFatPhone.setText(profile.getFatherphone());
        edtMotherName.setText(profile.getMothername());
        edtMotherDesig.setText(profile.getMotherdesignation());
        edtFatherDesignation.setText(profile.getFatherdesignation());
        edtContactEmail.setText(profile.getContactemail());
        edtContactMobile.setText(profile.getContactmob());
        edtContactPerson.setText(profile.getContactperson());

        edtMotherDOB.setText(profile.getMotherdob());
        edtMotherPhone.setText(profile.getMotherphone());
        edtBloodGroup.setText(profile.getBloodgroup());
        edtReligion.setText(profile.getRelegion());
        edtNationality.setText(profile.getNationality());
        edtMedicalHistory.setText(profile.getMedicalhistory());

        edtHouse.setText(profile.getHouse());
        edtClassName.setText(profile.getClassname());
        edtSection.setText(profile.getSection());
        edtFatherAdd.setText(profile.getFatherraddress());
        edtFatOfficialAddress.setText(profile.getFatherofficeaddress());
        edtFatEmail1.setText(profile.getFatheremail1());
        edtFatEmail2.setText(profile.getFatheremail2());
        edtFatMob2.setText(profile.getFathermob2());
        edtFatProfession.setText(profile.getFatherprofession());

        edtMotherAdd.setText(profile.getMotherraddress());
        edtMotherEmail1.setText(profile.getMotheremail1());
        edtMotherOfficialAdd.setText(profile.getMotherofficeaddress());
        edtMotherEmail2.setText(profile.getMotheremail2());
        edtMotherMob.setText(profile.getMothermob2());
        edtMotherProf.setText(profile.getMotherprofession());
        edtTransport.setText(profile.getTransport());
        edtSiblings.setText(profile.getSibling());

    }

    ProgressDialog pDialog;

    public String getNewDate(String date) {
        String pattern = "MMM dd,yyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
        String patternNew = "yyyy-MM-dd";
        SimpleDateFormat simpleDateFormatNew = new SimpleDateFormat(patternNew);
        String dateStr = "";
        try {
            Date dateNew = simpleDateFormat.parse(date);
            dateStr = simpleDateFormatNew.format(dateNew);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dateStr;
    }

    public void getData() {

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
                ProfileJson profileJson = new ProfileJson();
                profileJson.setUsername(user.getUsername());
                profileJson.setIsrole(user.getRolename());
                Log.e("body =====", new Gson().toJson(profileJson));
                SyncMessage syncMessage = null;
                // if (user.getRolename().equalsIgnoreCase("Teacher")) {
                syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.VIEW_STUDENT_PROFILE, new Gson().toJson(profileJson));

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
                    Type type = new TypeToken<StudentProfile>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").get(0).toString();
                    System.out.println(json);
                    profile = gson.fromJson(json, type);
                    setData(profile);
                    enableEdt(false);
                    pDialog.dismiss();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();


    }

    public void enableEdt(boolean isEdit) {
        edtPAddress.setEnabled(isEdit);
        edtName.setEnabled(isEdit);
        maleRadio.setEnabled(isEdit);
        femaleRadio.setEnabled(isEdit);
        edtFatName.setEnabled(isEdit);
        edtdoa.setEnabled(isEdit);
        edtdob.setEnabled(isEdit);

        if (profile.getProfilepic() != null)
            Glide.with(getActivity()).load(Uri.parse(profile.getProfilepic())).into(imageProfile);

        edtFatDOB.setEnabled(isEdit);
        edtFatPhone.setEnabled(isEdit);
        edtMotherName.setEnabled(isEdit);
        edtMotherDesig.setEnabled(isEdit);
        edtFatherDesignation.setEnabled(isEdit);
        edtContactEmail.setEnabled(isEdit);
        edtContactMobile.setEnabled(isEdit);
        edtContactPerson.setEnabled(isEdit);

        edtMotherDOB.setEnabled(isEdit);
        edtMotherPhone.setEnabled(isEdit);
        edtBloodGroup.setEnabled(isEdit);
        edtReligion.setEnabled(isEdit);
        edtNationality.setEnabled(isEdit);
        edtMedicalHistory.setEnabled(isEdit);

        edtHouse.setEnabled(isEdit);
        edtClassName.setEnabled(isEdit);
        edtSection.setEnabled(isEdit);
        edtFatherAdd.setEnabled(isEdit);
        edtFatOfficialAddress.setEnabled(isEdit);
        edtFatEmail1.setEnabled(isEdit);
        edtFatEmail2.setEnabled(isEdit);
        edtFatMob2.setEnabled(isEdit);
        edtFatProfession.setEnabled(isEdit);

        edtMotherAdd.setEnabled(isEdit);
        edtMotherEmail1.setEnabled(isEdit);
        edtMotherOfficialAdd.setEnabled(isEdit);
        edtMotherEmail2.setEnabled(isEdit);
        edtMotherMob.setEnabled(isEdit);
        edtMotherProf.setEnabled(isEdit);
        edtTransport.setEnabled(isEdit);
        edtSiblings.setEnabled(isEdit);

    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {

        }
    }
}
