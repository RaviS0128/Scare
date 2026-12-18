package com.app.sanskaarcare.activity;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.Utils;

/**
 * A login screen that offers login via email/password.
 */
public class ForgotPassword extends AppCompatActivity {

    private UserLoginTask mAuthTask = null;
    // UI references.
    private EditText mEmailView;
    private EditText mPasswordView;
    private EditText mPasswordNew;
    private Button changeBtn;
    private Button forgotPassword;
    private ProgressDialog progressDialog;
    private static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 10;
    boolean visible=false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot);
        progressDialog = new ProgressDialog(ForgotPassword.this);
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);

        mEmailView = (EditText) findViewById(R.id.editUserName);
        mPasswordView = (EditText) findViewById(R.id.edtPassword);
        mPasswordNew = (EditText) findViewById(R.id.edtPasswordConfirm);
        changeBtn = (Button) findViewById(R.id.buttonPassword);


        ImageView visiblePwd = (ImageView) findViewById(R.id.visiblePwd);
        final ImageView visibleNewPwd = (ImageView) findViewById(R.id.visibleNewPwd);
        ImageView closeIv = (ImageView) findViewById(R.id.closeIV);

        closeIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


        visibleNewPwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!visible) {
                    visible=true;
                    mPasswordNew.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                }
                else{
                    visible=false;
                    mPasswordNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                }
            }
        });

        visiblePwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!visible) {
                    visible=true;
                    mPasswordView.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                }
                else{
                    visible=false;
                    mPasswordView.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                }
            }
        });

        changeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Utils.isNetworkAvailable(ForgotPassword.this))
                    attemptLogin();
                else{
                    Utils.showToast(ForgotPassword.this,getResources().getString(R.string.internet));
                }
            }
        });

    }


    /**
     * Attempts to sign in or register the account specified by the login form.
     * If there are form errors (invalid email, missing fields, etc.), the
     * errors are presented and no actual login attempt is made.
     */
    private void attemptLogin() {
        if (mAuthTask != null) {
            return;
        }

        // Reset errors.
        mEmailView.setError(null);
        mPasswordView.setError(null);
        mPasswordNew.setError(null);
        // Store values at the time of the login attempt.
        String email = mEmailView.getText().toString().trim();
        String password = mPasswordView.getText().toString().trim();
        String newPassword = mPasswordNew.getText().toString().trim();

        boolean cancel = false;
        View focusView = null;

        // Check for a valid password, if the user entered one.
        if (!TextUtils.isEmpty(password) && !isPasswordValid(password)) {
            mPasswordView.setError(getString(R.string.error_invalid_password));
            focusView = mPasswordView;
            cancel = true;
        }
        if (!TextUtils.isEmpty(newPassword) && !isPasswordValid(newPassword)) {
            mPasswordNew.setError(getString(R.string.error_invalid_password));
            focusView = mPasswordNew;
            cancel = true;
        }

        if (!TextUtils.isEmpty(password) && !TextUtils.isEmpty(newPassword)){
            if(password.equalsIgnoreCase(newPassword)){
               // Utils.showToast(ForgotPassword.this,"Old and new password should not be same.");
                mPasswordNew.setError(getString(R.string.error_invalid_password));
                focusView = mPasswordNew;
                cancel = true;
            }
        }
        // Check for a valid email address.
        if (TextUtils.isEmpty(email)) {
            mEmailView.setError(getString(R.string.error_field_required));
            focusView = mEmailView;
            cancel = true;
        }
//        else if (!isEmailValid(email)) {
//            mEmailView.setError(getString(R.string.error_invalid_email));
//            focusView = mEmailView;
//            cancel = true;
//        }

        if (cancel) {
            // There was an error; don't attempt login and focus the first
            // form field with an error.
            focusView.requestFocus();
        } else {
            // Show a progress spinner, and kick off a background task to
            // perform the user login attempt.
            // showProgress(true);

            // mAuthTask = new UserLoginTask(email, password);
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                if (checkPermissions()) {
//                    mAuthTask = new UserLoginTask(email, password);
//                    mAuthTask.execute((Void) null);
//                }
//            } else {
//               // deviceImei = Utils.getDeviceIMEI(this);
//                mAuthTask = new UserLoginTask(email, password);
//                mAuthTask.execute((Void) null);
//            }

            mAuthTask = new UserLoginTask(email, password,newPassword);
            mAuthTask.execute((Void) null);
        }
    }


    private boolean isEmailValid(String email) {
        //TODO: Replace this with your own logic
        return email.contains("@");
    }

    private boolean isPasswordValid(String password) {
        //TODO: Replace this with your own logic
        return password.length() > 4;
    }


    private boolean checkPermissions() {
        List<String> listPermissionsNeeded = new ArrayList<>();
        for (String permission : getRequestedPermission()) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(permission);
            }
        }
        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, listPermissionsNeeded.toArray(new String[listPermissionsNeeded.size()]), REQUEST_ID_MULTIPLE_PERMISSIONS);
            return false;
        }
        return true;
    }


    private boolean checkAndRequestPermissions() {
        List<String> permissionList = getRequestedPermission();
        List<String> listPermissionsNeeded = new ArrayList<>();
        for (String permission : permissionList) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(permission);
            }
        }
        if (!listPermissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, listPermissionsNeeded.toArray(new String[listPermissionsNeeded.size()]), REQUEST_ID_MULTIPLE_PERMISSIONS);
            return false;
        }
        return true;
    }

    private List<String> getRequestedPermission() {
        List<String> requestedPermission = new ArrayList<String>();
//        requestedPermission.add(Manifest.permission.ACCESS_FINE_LOCATION);
        requestedPermission.add(Manifest.permission.ACCESS_NETWORK_STATE);
        requestedPermission.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        requestedPermission.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        requestedPermission.add(Manifest.permission.READ_PHONE_STATE);
//        requestedPermission.add(Manifest.permission.CAMERA);
        requestedPermission.add(Manifest.permission.INTERNET);
        return requestedPermission;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {
            case REQUEST_ID_MULTIPLE_PERMISSIONS: {

                if ((grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    Log.e("Permission name==== ", grantResults[0] + "");

                    attemptLogin();
                }
            }
        }
    }

    /**
     * Represents an asynchronous login/registration task used to authenticate
     * the user.
     */
    public class UserLoginTask extends AsyncTask<Void, Void, SyncMessage> {

        private final String mEmail;
        private final String mPassword;
        private final String mPasswordNewStr;

        UserLoginTask(String email, String password,String newPWd) {
            mEmail = email;
            mPassword = password;
            mPasswordNewStr=newPWd;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            if (progressDialog != null)
                progressDialog.show();
        }

        @Override
        protected SyncMessage doInBackground(Void... params) {
            // TODO: attempt authentication against a network service.
            ForgotPasswordData user = new ForgotPasswordData();
            user.setUsername(mEmail);
            user.setOldpassword(mPassword);
            user.setNewpassword(mPasswordNewStr);
            SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.CHANGE_PASSWORD, new Gson().toJson(user));
            // TODO: register the new account here.
            return syncMessage;
        }

        @Override
        protected void onPostExecute(final SyncMessage syncMessage) {
            mAuthTask = null;
            if (progressDialog != null)
                progressDialog.dismiss();
            mEmailView.setText("");
            mPasswordNew.setText("");
            mPasswordView.setText("");

            Log.e("response login", syncMessage.getResult());
            if (syncMessage.isSuccess()) {
                try {
                    JSONObject obj = new JSONObject(syncMessage.getResult());
                    Gson gson = new Gson();
                    Type type = new TypeToken<User>() {
                    }.getType();
                    if (obj.optString("responseCode").equalsIgnoreCase("100")) {
                        Utils.showToast(ForgotPassword.this,"Invalid credentials");
                    }
                    else{
                        Utils.showToast(ForgotPassword.this,"Password changed successfully");
                     }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Utils.showToast(ForgotPassword.this, syncMessage.getResult());
            }

        }

        @Override
        protected void onCancelled() {
            mAuthTask = null;
            if (progressDialog != null)
                progressDialog.dismiss();
        }
    }
}

class ForgotPasswordData{
    String username;
    String oldpassword;
    String newpassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getOldpassword() {
        return oldpassword;
    }

    public void setOldpassword(String oldpassword) {
        this.oldpassword = oldpassword;
    }

    public String getNewpassword() {
        return newpassword;
    }

    public void setNewpassword(String newpassword) {
        this.newpassword = newpassword;
    }
}

