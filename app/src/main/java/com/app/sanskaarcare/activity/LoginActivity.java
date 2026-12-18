package com.app.sanskaarcare.activity;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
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
public class LoginActivity extends AppCompatActivity {

    private UserLoginTask mAuthTask = null;
    // UI references.
    private EditText mEmailView;
    private EditText mPasswordView;
    private Button loginBtn;
    private Button forgotPassword;
    private ProgressDialog progressDialog;
    private static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 10;
    boolean visible=false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        progressDialog = new ProgressDialog(LoginActivity.this);
        progressDialog.setMessage("Please wait logging in...");
        progressDialog.setCancelable(false);

        mEmailView = (EditText) findViewById(R.id.editUserName);
        mPasswordView = (EditText) findViewById(R.id.edtPassword);
        forgotPassword = (Button) findViewById(R.id.forgotPassword);

        ImageView visibleNewPwd = (ImageView) findViewById(R.id.visibleNewPwd);
//        mEmailView.setText("PUSHPENDRA3");
//        mPasswordView.setText("PUSHPENDRA321884");

       // mEmailView.setText("ANSHIKA118");
      //  mPasswordView.setText("11843902");

        loginBtn = (Button) findViewById(R.id.buttonLogin);

        visibleNewPwd.setOnClickListener(new View.OnClickListener() {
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

        forgotPassword.setVisibility(View.GONE);
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent mainIntent = new Intent(LoginActivity.this, ForgotPassword.class);
                startActivity(mainIntent);
                //finish();
            }
        });
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkAndRequestPermissions()){
                    if(Utils.isNetworkAvailable(LoginActivity.this))
                    attemptLogin();
                    else{
                        Utils.showToast(LoginActivity.this,getResources().getString(R.string.internet));
                    }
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

        // Store values at the time of the login attempt.
        String email = mEmailView.getText().toString();
        String password = mPasswordView.getText().toString();

        boolean cancel = false;
        View focusView = null;

        // Check for a valid password, if the user entered one.
        if (!TextUtils.isEmpty(password) && !isPasswordValid(password)) {
            mPasswordView.setError(getString(R.string.error_invalid_password));
            focusView = mPasswordView;
            cancel = true;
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

            mAuthTask = new UserLoginTask(email, password);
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

        UserLoginTask(String email, String password) {
            mEmail = email;
            mPassword = password;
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
            User user = new User();
            user.setUsername(mEmail);
            user.setUserpwd(mPassword);
            Log.e("Device Token",ScarePrefrences.getPref(LoginActivity.this,"regId",""));
            user.setDevicetoken(ScarePrefrences.getPref(LoginActivity.this,"regId",""));
            Log.e("user object login",new Gson().toJson(user));
            SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.LOGIN_URL, new Gson().toJson(user));
            // TODO: register the new account here.
            return syncMessage;
        }

        @Override
        protected void onPostExecute(final SyncMessage syncMessage) {
            mAuthTask = null;
            if (progressDialog != null)
                progressDialog.dismiss();

            Log.e("response login", syncMessage.getResult());
            if (syncMessage.isSuccess()) {
                try {
                    JSONObject obj = new JSONObject(syncMessage.getResult());
                    Gson gson = new Gson();
                    Type type = new TypeToken<User>() {
                    }.getType();
                    if (obj.optString("responseCode").equalsIgnoreCase("100")) {
                        Utils.showToast(LoginActivity.this,"Invalid username or password");
                    }
                    else{
                        String json = obj.getJSONArray("responseData").get(0).toString();
                        User user = gson.fromJson(json, type);
                        ScarePrefrences.setPref(LoginActivity.this, "user_obj", new Gson().toJson(user));
                        Log.e("user.getRolename()", user.getRolename());
                        Intent mainIntent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(mainIntent);
                        finish();
                     }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Utils.showToast(LoginActivity.this, syncMessage.getResult());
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

