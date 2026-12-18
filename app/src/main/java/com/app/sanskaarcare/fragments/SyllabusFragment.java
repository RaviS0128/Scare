package com.app.sanskaarcare.fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.CustomClassSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomSubjectSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomTermSpinnerAdapter;
import com.app.sanskaarcare.adapter.SyllabusAdapter;
import com.app.sanskaarcare.model.Assignment;
import com.app.sanskaarcare.model.ClassId;
import com.app.sanskaarcare.model.Subject;
import com.app.sanskaarcare.model.Syllabus;
import com.app.sanskaarcare.model.Term;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.net.RequestHandler;
import com.app.sanskaarcare.net.SyncMessage;
import com.app.sanskaarcare.net.UrlConfig;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;
import com.app.sanskaarcare.utils.FileUtils;
import com.app.sanskaarcare.utils.Utils;

import static android.app.Activity.RESULT_CANCELED;
import static android.app.Activity.RESULT_OK;

public class SyllabusFragment extends Fragment implements SyllabusAdapter.OnItemClickListener {

    private DatePicker eventDatePicker;
    private RecyclerView RecycleSyllabus;
    private RecyclerView classMatRecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private SyllabusAdapter mAdapter;
    private ArrayList<Syllabus> syllabusArrayList = new ArrayList<>();
    private Spinner spinTermId, spinSubId;
    private ArrayList<Term> termIdList = new ArrayList<>();
    private ArrayList<Subject> subjectIdList = new ArrayList<>();
    private ArrayList<ClassId> classIds = new ArrayList<>();
    //ProgressDialog pTSDialog;
    private String termId, subjectId, classId = null;
    private LinearLayout mainLayout;
    private FloatingActionButton fab;
    private TextView txtFileName;
    private String fileExn = null, fileBase64 = null;
    private String subId = null;
    private static final int FILE_SELECT_CODE = 0;
    private CustomSubjectSpinnerAdapter customSubAdapter;
    private CustomTermSpinnerAdapter customTermSpinnerAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private boolean isRefresh=false;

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
        View view = inflater.inflate(R.layout.syllabus_screen, null);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);
        pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
        pDialog.setMessage("Please wait...");
        pDialog.setCancelable(false);
        // Calling the RecyclerView
        RecycleSyllabus = (RecyclerView) view.findViewById(R.id.att_RecyclerView);
        RecycleSyllabus.setHasFixedSize(true);

        spinTermId = (Spinner) view.findViewById(R.id.spinTerm);
        spinSubId = (Spinner) view.findViewById(R.id.spinSubId);
        mainLayout = (LinearLayout) view.findViewById(R.id.mainLayout);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        RecycleSyllabus.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);
        fab = (FloatingActionButton) view.findViewById(R.id.btnAddSyllabus);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            mainLayout.setVisibility(View.GONE);
            if (Utils.isNetworkAvailable(getActivity())) {
                getData();
            }else{
                Utils.showNetworkToast(getActivity());
            }
        } else {
            getTermId(null);
            fab.setVisibility(View.GONE);
        }
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                isRefresh=true;
                getData();
            }
        });
         spinTermId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                termId = termIdList.get(i).getTermid();
                if (Utils.isNetworkAvailable(getActivity())) {
                    getSubId(null, spinSubId);
                    getData();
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
                        if (!user.getRolename().equalsIgnoreCase("Teacher")) {
                            if (Utils.isNetworkAvailable(getActivity())) {
                                getData();
                            } else {
                                Utils.showNetworkToast(getActivity());
                            }
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {

                    }
                });
                return false;
            }
        });


        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDialog();
            }
        });

        return view;
    }


    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

           // ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
                syllabusArrayList = new ArrayList<>();

                if (pDialog != null&&!pDialog.isShowing()&&!isRefresh)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setClassid(user.getClassid());
                if (user.getRolename().equalsIgnoreCase("Teacher")) {
                    user1.setSubjectid("0");
                    user1.setTeacherid(user.getUserid());
                    user1.setTermid("0");
                } else {
                    user1.setSubjectid(subjectId);
                    user1.setTermid(termId);
                }
                Log.e("body =====", new Gson().toJson(user1));
                //SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_THOUGHT, "");
                //String partResponse = syncMessage.getResult();
                String response = "";
                try {
                    SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_SYLLABUS, new Gson().toJson(user1));
                    response = syncMessage.getResult();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("request data====== ", response);
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    if (obj.getString("responseCode").equalsIgnoreCase("100")) {
                        Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_SHORT).show();
                        mAdapter = new SyllabusAdapter(getActivity(), syllabusArrayList, null);
                        RecycleSyllabus.setAdapter(mAdapter);
                    } else {
                        Gson gson = new Gson();
                        Type type = new TypeToken<List<Syllabus>>() {
                        }.getType();
                        syllabusArrayList.clear();
                        JSONArray dataArray = obj.getJSONArray("responseData");
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        syllabusArrayList = gson.fromJson(json, type);
                        Log.e("studentInfo>>>>", syllabusArrayList.size() + "");
                        mAdapter = new SyllabusAdapter(getActivity(), syllabusArrayList, SyllabusFragment.this);
                        RecycleSyllabus.setAdapter(mAdapter);
                        isRefresh=false;
                        swipeRefreshLayout.setRefreshing(false);
                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getTermId(final Spinner spinnerTermId) {

        @SuppressLint("StaticFieldLeak") AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            @Override
            protected void onPreExecute() {
                syllabusArrayList = new ArrayList<>();
               // pTSDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                //pTSDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                Log.e("body ===== get term", new Gson().toJson(user1));
                //SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_THOUGHT, "");
                //String partResponse = syncMessage.getResult();
                String response = "";
                try {
                    SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.TERM_ID, new Gson().toJson(user1));
                    response = syncMessage.getResult();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("request data====== ", response);
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                /*if (pDialog != null)
                    pDialog.dismiss();*/
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Term>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    termIdList = gson.fromJson(json, type);
                    ArrayList<String> termNames = new ArrayList<>();

                    for (Term term : termIdList){
                        termNames.add(term.getTermname());
                    }
                    Log.e("termid list size",termIdList.size()+"");
                    /* customAdapter = new CustomTermSpinnerAdapter(getActivity(), termIdList);
                    if (spinnerTermId != null) {
                        spinnerTermId.setAdapter(customAdapter);
                    }
                    else {
                        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>
                                (getActivity(), android.R.layout.simple_spinner_item,termNames);
                        spinnerArrayAdapter.setDropDownViewResource(android.R.layout
                                .simple_spinner_dropdown_item);
                        spinTermId.setAdapter(spinnerArrayAdapter);
                       // spinTermId.setAdapter(aa);

                        Log.e("spin term id","adapter set"+spinTermId.getAdapter().getCount());
                    }
                    if (!user.getRolename().equalsIgnoreCase("Teacher")) {
                        getSubId(termIdList.get(0).getTermid(), null);
                    } else {
                        if (pDialog != null)
                            pDialog.dismiss();
                    }
*/

                    Log.e("termid list size", termIdList.size() + "");
                    customAdapter = new CustomTermSpinnerAdapter(getActivity(), termIdList);
                    if (classId != null)
                        spinnerTermId.setAdapter(customSubAdapter);
                    else
                        spinTermId.setAdapter(customAdapter);
                    if (pDialog != null)
                        pDialog.dismiss();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    CustomTermSpinnerAdapter customAdapter;

    public void deleteSyllabus(final String id) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {


            @Override
            protected void onPreExecute() {
                syllabusArrayList = new ArrayList<>();
//                pTSDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
//                pTSDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setUserid(user.getUserid());
                user1.setSyllabusid(id);
                Log.e("body =====", new Gson().toJson(user1));
                //SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_THOUGHT, "");
                //String partResponse = syncMessage.getResult();
                String response = "";
                try {
                    SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.DELETE_SYLLABUS, new Gson().toJson(user1));
                    response = syncMessage.getResult();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Log.e("request data====== ", response);
                return response;
            }

            @Override
            protected void onPostExecute(String s) {
                /*if (pDialog != null)
                    pDialog.dismiss();*/
                Log.e("Data ===", s);
//                if (pTSDialog != null)
//                    pTSDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_LONG).show();
                    getData();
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

           // ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
//                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
//                pDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                if(user.getRolename().equalsIgnoreCase("Teacher")){
                    user1.setUserid(user.getUserid());
                }else{
                    user1.setUserid("0");
                }

                if (classId != null)
                    user1.setClassid(classId);
                else
                    user1.setClassid(user.getClassid());
                Log.e("body syllabus getsub id", new Gson().toJson(user1));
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
                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Subject>>() {
                    }.getType();
                    String json = obj.getJSONArray("responseData").toString();
                    System.out.println(json);
                    subjectIdList = gson.fromJson(json, type);
                    customSubAdapter = new CustomSubjectSpinnerAdapter(getActivity(), subjectIdList);
                    if (spinDailogSubId != null) {
                        spinDailogSubId.setAdapter(customSubAdapter);
                    } else
                        spinSubId.setAdapter(customSubAdapter);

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

         //   ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
//                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
//                pDialog.setMessage("Please wait...");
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
                    /*classIds = gson.fromJson(json, type);
                    */
                    classIds = new ArrayList<>();
                    ClassId dummy = new ClassId();
                    dummy.setClassname("Select Class");
//                    classIds.add(dummy);
                    classIds = gson.fromJson(json, type);
                    classIds.add(0,dummy);
                    CustomClassSpinnerAdapter customAdapter = new CustomClassSpinnerAdapter(getActivity(), classIds);
                    spinClassId.setAdapter(customAdapter);


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }


    String termDialogId = null;

    public void showDialog() {

        // custom dialog
        final Dialog dialog = new Dialog(getActivity());
        dialog.setContentView(R.layout.addsyllabusdialog);
       // dialog.setTitle("Add Syllabus");
        Button btnSend = (Button) dialog.findViewById(R.id.btnSend);
        Button btnCancel = (Button) dialog.findViewById(R.id.btnCancel);
        Spinner spinClassId = (Spinner) dialog.findViewById(R.id.spinClassId);
        final Spinner spinTermDialogId = (Spinner) dialog.findViewById(R.id.spinTermId);
        ImageView imgAttach = (ImageView) dialog.findViewById(R.id.imgAttach);
        txtFileName = (TextView) dialog.findViewById(R.id.txtFileName);
        final Spinner spinDailogSubId = (Spinner) dialog.findViewById(R.id.spinSubId);

        // if button is clicked, close the custom dialog
        if (Utils.isNetworkAvailable(getActivity())) {
            getClassId(spinClassId);
        }else{
            Utils.showNetworkToast(getActivity());
        }


        spinClassId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if(!classIds.get(i).getClassname().contains("Select")) {
                    classId = classIds.get(i).getClassid();

                    if (Utils.isNetworkAvailable(getActivity())) {
                        getSubId(classId,spinDailogSubId);
                    }else{
                        Utils.showNetworkToast(getActivity());
                    }

                }else{
                    subjectIdList = new ArrayList<>();
                    Subject dummy = new Subject();
                    dummy.setSubjectname("Select Subject");
                    subjectIdList.add(dummy);
                    customSubAdapter = new CustomSubjectSpinnerAdapter(getActivity(), subjectIdList);
                    spinDailogSubId.setAdapter(customSubAdapter);
                }
                /*classId = classIds.get(i).getClassid();
                getSubId(classId, spinDailogSubId);*/
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spinDailogSubId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!subjectIdList.get(i).getSubjectname().contains("Select")) {
                    subId = subjectIdList.get(i).getSubjectid();
                    Log.e("sdfasdfaf", subId);


                    if (Utils.isNetworkAvailable(getActivity())) {
                        getTermId(spinTermDialogId);
                    }else{
                        Utils.showNetworkToast(getActivity());
                    }

                }else{
                    termIdList = new ArrayList<>();
                    Term dummy = new Term();
                    dummy.setTermname("Select Term");
                    termIdList.add(dummy);
                    customTermSpinnerAdapter = new CustomTermSpinnerAdapter(getActivity(), termIdList);
                    spinTermDialogId.setAdapter(customTermSpinnerAdapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spinTermDialogId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                termDialogId = termIdList.get(i).getTermid();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        imgAttach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showFileChooser();
            }
        });
        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (Utils.isNetworkAvailable(getActivity())) {
                    saveSyllabus(classId, subId, termDialogId);
                }else{
                    Utils.showNetworkToast(getActivity());
                }

                dialog.dismiss();

            }
        });
        dialog.show();
    }

    private void showFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        try {
            startActivityForResult(
                    Intent.createChooser(intent, "Select a File to Upload"),
                    FILE_SELECT_CODE);
        } catch (android.content.ActivityNotFoundException ex) {
            // Potentially direct the user to the Market with a Dialog
            Toast.makeText(getActivity(), "Please install a File Manager.",
                    Toast.LENGTH_SHORT).show();
        }
    }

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
                        if (filePath != null)
                            fileExn = filePath.substring(filePath.lastIndexOf("."));
                        fileBase64 = encodeFileToBase64Binary(filePath);
                        txtFileName.setText(filePath.substring(filePath.lastIndexOf("/")));
                        Log.e("onActivityResult", filePath);

                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private String encodeFileToBase64Binary(String filePath) {
        String encodedfile = null;
        try {
            File file = new File(filePath);
            FileInputStream fileInputStreamReader = new FileInputStream(file);
            byte[] bytes = new byte[(int) file.length()];
            fileInputStreamReader.read(bytes);
            encodedfile = Base64.encodeToString(bytes, Base64.DEFAULT).toString();
            Log.e("encodeFToBase64Binary", encodedfile);
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch <span id="IL_AD6" class="IL_AD">block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return encodedfile;
    }

    ProgressDialog pDialog;

    public void saveSyllabus(final String classId, final String subId, final String termId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {



            @Override
            protected void onPreExecute() {

                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {

                SyllabusJson assignmentJson = new SyllabusJson();
                assignmentJson.setClassid(classId);
                assignmentJson.setSubjectid(subId);
                assignmentJson.setTermid(termId);
                assignmentJson.setYrid(user.getYrid() + "");
                if (fileBase64 != null)
                    assignmentJson.setBase64dstring(fileBase64);
                else
                    assignmentJson.setBase64dstring("");
                if (fileExn != null)
                    assignmentJson.setFextention(fileExn);
                else
                    assignmentJson.setFextention("");

                Log.e("body =====", new Gson().toJson(assignmentJson));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.ADD_SYLLABUS, new Gson().toJson(assignmentJson));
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
                    fileBase64 = "";
                    fileExn = "";
                    JSONObject obj = new JSONObject(s);

                    Gson gson = new Gson();
                    Type type = new TypeToken<Assignment>() {
                    }.getType();
                    //String json = obj.getJSONArray("responseData").get(0).toString();
                    //System.out.println(json);
                    String dataArray = obj.getString("responseData");

                    Toast.makeText(getActivity(), dataArray, Toast.LENGTH_SHORT).show();
                    pDialog.dismiss();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void conformationDialog(String msg, final Syllabus item) {
        //final ViewGroup dialogView = (ViewGroup) LayoutInflater.from(getActivity()).inflate(R.layout.add_thoughts, null);
        final AlertDialog alertDialog = new AlertDialog.Builder(getActivity(), R.style.AppCompatAlertDialogStyle)
                .setMessage(msg).setCancelable(false)
                .setPositiveButton("Yes", null)
                .setNegativeButton("No", null)
                .create();

        alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button b = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                b.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if (Utils.isNetworkAvailable(getActivity())) {
                            deleteSyllabus(item.getSyllabusid()+"");
                        }else{
                            Utils.showNetworkToast(getActivity());
                        }
//                        deleteAssignment(item);
                        alertDialog.dismiss();

                    }
                });

                Button n = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                n.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        alertDialog.dismiss();
                    }
                });
            }
        });

        alertDialog.show();
    }

    @Override
    public void onItemClick(Syllabus item, String mode) {
        if(mode.equalsIgnoreCase("View")) {
            String url = item.getSyllabustxt();
            Log.e("Sylalbus data ::::", item.getSubjectname() + "   " + url.substring(url.lastIndexOf("/") + 1));
            new DownloadFileFromURL().execute(url, url.substring(url.lastIndexOf("/") + 1));
        }else{
            conformationDialog("Do you want to delete this Syllabus?",item);
            // getData();
        }
    }

    /**
     * Background Async Task to download file
     */
    class DownloadFileFromURL extends AsyncTask<String, String, String> {

        private ProgressDialog pDialogNew;

        /**
         * Before starting background thread
         * Show Progress Bar Dialog
         */
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialogNew = new ProgressDialog(getActivity());
            pDialogNew.setMessage("Downloading file. Please wait...");
            pDialogNew.setIndeterminate(false);
            pDialogNew.setMax(100);
            pDialogNew.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            pDialogNew.setCancelable(true);
            pDialogNew.show();
        }

        /**
         * Downloading file in background thread
         */
        @Override
        protected String doInBackground(String... f_url) {
            int count;
            try {
                URL url = new URL(f_url[0]);
                URLConnection conection = url.openConnection();
                conection.connect();
                // getting file length
                int lenghtOfFile = conection.getContentLength();

                // input stream to read file - with 8k buffer
                InputStream input = new BufferedInputStream(url.openStream(), 8192);

                // Output stream to write file
                OutputStream output = new FileOutputStream("/sdcard/" + f_url[1]);

                byte data[] = new byte[1024];

                long total = 0;

                while ((count = input.read(data)) != -1) {
                    total += count;
                    // publishing the progress....
                    // After this onProgressUpdate will be called
                    publishProgress("" + (int) ((total * 100) / lenghtOfFile));

                    // writing data to file
                    output.write(data, 0, count);
                }

                // flushing output
                output.flush();

                // closing streams
                output.close();
                input.close();

            } catch (Exception e) {
                Log.e("Error: ", e.getMessage());
            }

            return f_url[1];
        }

        /**
         * Updating progress bar
         */
        protected void onProgressUpdate(String... progress) {
            // setting progress percentage
            pDialogNew.setProgress(Integer.parseInt(progress[0]));
        }

        /**
         * After completing background task
         * Dismiss the progress dialog
         **/
        @Override
        protected void onPostExecute(String file_url) {
            // dismiss the dialog after the file was downloaded
            pDialogNew.dismiss();
            String imagePath = Environment.getExternalStorageDirectory().toString() + file_url;
            Toast.makeText(getActivity(), "Download completed.\n" + imagePath, Toast.LENGTH_LONG).show();
            // Displaying downloaded image into image view
            // Reading image path from sdcard


        }

    }

}

class SyllabusJson {

    private String yrid;
    private String classid;
    private String subjectid;
    private String base64dstring;
    private String fextention;
    private String termid;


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

    public String getBase64dstring() {
        return base64dstring;
    }

    public void setBase64dstring(String base64dstring) {
        this.base64dstring = base64dstring;
    }

    public String getFextention() {
        return fextention;
    }

    public void setFextention(String fextention) {
        this.fextention = fextention;
    }

    public String getTermid() {
        return termid;
    }

    public void setTermid(String termid) {
        this.termid = termid;
    }
}
