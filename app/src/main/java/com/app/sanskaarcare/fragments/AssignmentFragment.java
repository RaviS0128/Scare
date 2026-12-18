package com.app.sanskaarcare.fragments;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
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
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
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
import com.app.sanskaarcare.adapter.AssignmentAdapter;
import com.app.sanskaarcare.adapter.CustomClassSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomSubjectSpinnerAdapter;
import com.app.sanskaarcare.model.Assignment;
import com.app.sanskaarcare.model.ClassId;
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

public class AssignmentFragment extends Fragment implements AssignmentAdapter.OnItemClickListener {

    private RecyclerView teacherRecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private AssignmentAdapter mAdapter;
    private ArrayList<Assignment> dataList;
    private TextView totalSize;
    private Button prevBtn, nextBtn;
    private FloatingActionButton fab;
    private ArrayList<ClassId> classIds;
    private static final String KEY_MOVIE_TITLE = "key_title";
    private ArrayList<Subject> subjectIdList = new ArrayList<>();
    private String fileExn = null, fileBase64 = null;
    private String classId = null, subId = null;
    private TextView txtFileName;
    private static final int FILE_SELECT_CODE = 0;
    private CustomClassSpinnerAdapter customClassAdapter;
    private CustomSubjectSpinnerAdapter customSubAdapter;
    private String assignmentId = "0";
    private boolean isEdit = false;


    public static AssignmentFragment newInstance(String movieTitle) {
        AssignmentFragment fragmentAssignment = new AssignmentFragment();
        Bundle args = new Bundle();
        args.putString(KEY_MOVIE_TITLE, movieTitle);
        fragmentAssignment.setArguments(args);

        return fragmentAssignment;
    }

    User user;
    int pageSize = 0;
    private ProgressDialog pDialog;
    SwipeRefreshLayout swipeRefreshLayout;
    boolean isRefresh=false;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.assignment_screen, null);
        pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
        pDialog.setMessage("Please wait...");
        pDialog.setCancelable(false);
        dataList = new ArrayList<>();
        totalSize = (TextView) view.findViewById(R.id.totalSize);
        nextBtn = (Button) view.findViewById(R.id.nextBtn);
        prevBtn = (Button) view.findViewById(R.id.prevBtn);
        fab = (FloatingActionButton) view.findViewById(R.id.btnAddThought);
        swipeRefreshLayout = (SwipeRefreshLayout)view.findViewById(R.id.pullToRefresh);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDialog(null,null);
            }
        });

        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pageSize = pageSize + 10;

                if (Utils.isNetworkAvailable(getActivity())) {
                    getData();
                } else {
                    Utils.showNetworkToast(getActivity());
                }
            }
        });

        prevBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (pageSize >= 10) {
                    pageSize = pageSize - 10;
                    if (Utils.isNetworkAvailable(getActivity())) {
                        getData();
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }
                }
            }
        });
        // Calling the RecyclerView
        teacherRecyclerView = (RecyclerView) view.findViewById(R.id.assignmentList);
        teacherRecyclerView.setHasFixedSize(true);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        teacherRecyclerView.setLayoutManager(mLayoutManager);

        //classMatRecyclerView.setLayoutManager(mLayoutManager);
        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        Log.e("user from sf", "" + user.getRolename());

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            fab.setVisibility(View.VISIBLE);
        } else {
            fab.setVisibility(View.GONE);
        }

        mAdapter = new AssignmentAdapter(getActivity(), dataList, user, null);
        teacherRecyclerView.setAdapter(mAdapter);
        if (Utils.isNetworkAvailable(getActivity())) {
            getData();
        } else {
            Utils.showNetworkToast(getActivity());
        }

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                isRefresh=true;
                getData();
            }
        });
        // classMatRecyclerView.setAdapter(mAdapter);
        return view;
    }

    LinearLayout layout;
    boolean isAttachmentUpdate=false;

    public void showDialog(final Assignment assignment,String mode) {
        isAttachmentUpdate=false;
        // custom dialog
        final Dialog dialog = new Dialog(getActivity());
        dialog.setContentView(R.layout.addassignmentdialog);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;
        dialog.getWindow().setAttributes(lp);
        TextView title = (TextView)dialog.findViewById(R.id.assignTitle);
        final EditText txtTitle = (EditText) dialog.findViewById(R.id.txtTitle);
        final EditText txtMsg = (EditText) dialog.findViewById(R.id.txtMsg);
        Button btnSend = (Button) dialog.findViewById(R.id.btnSend);
        Button btnCancel = (Button) dialog.findViewById(R.id.btnCancel);
        final Spinner spinClassId = (Spinner) dialog.findViewById(R.id.spinClassId);
        ImageView imgAttach = (ImageView) dialog.findViewById(R.id.imgAttach);
        ImageView deleteAttach = (ImageView) dialog.findViewById(R.id.imgDelete);
        txtFileName = (TextView) dialog.findViewById(R.id.txtFileName);
        layout = (LinearLayout)dialog.findViewById(R.id.imgLayout);
        layout.setVisibility(View.GONE);
        final Spinner spinSubId = (Spinner) dialog.findViewById(R.id.spinSubId);
        // if button is clicked, close the custom dialog
        if (Utils.isNetworkAvailable(getActivity())) {
            getClassId(spinClassId,mode);
        } else {
            Utils.showNetworkToast(getActivity());
        }

        if(mode!=null && mode.equalsIgnoreCase("Edit")){
            title.setText("Edit Assignment");
        }

        deleteAttach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fileBase64="";
                isAttachmentUpdate=true;
                txtFileName.setText("");
                layout.setVisibility(View.GONE);
            }
        });
        spinClassId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (assignment != null) {
                    classId = assignment.getClassid();
                    int index = 0;
                    for (int j = 0; j < customClassAdapter.getCount(); j++) {
                        if (assignment.getClassname().trim().equalsIgnoreCase(classIds.get(j).getClassname())) {
                            index = j;
                        }
                    }
                    spinClassId.setSelection(index);

                    if (Utils.isNetworkAvailable(getActivity())) {
                        getSubId(spinSubId, classId);
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }
                } else {
                    if (!classIds.get(i).getClassname().contains("Select")) {
                        classId = classIds.get(i).getClassid();


                        if (Utils.isNetworkAvailable(getActivity())) {
                            getSubId(spinSubId, classId);
                        } else {
                            Utils.showNetworkToast(getActivity());
                        }
                    } else {
                        subjectIdList = new ArrayList<>();
                        Subject dummy = new Subject();
                        dummy.setSubjectname("Select Subject");
                        subjectIdList.add(dummy);
                        customSubAdapter = new CustomSubjectSpinnerAdapter(getActivity(), subjectIdList);
                        spinSubId.setAdapter(customSubAdapter);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spinSubId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (assignment != null) {
                    int index = 0;
                    for (int j = 0; j < customSubAdapter.getCount(); j++) {
                        if (assignment.getSubjectname().trim().equalsIgnoreCase(subjectIdList.get(j).getSubjectname())) {
                            index = j;
                        }
                    }
                    spinSubId.setSelection(index);
                    txtTitle.setText(assignment.getTitle());
                    txtMsg.setText(assignment.getAssignment());
                    assignmentId = assignment.getAssignId();
                    isEdit = true;
                    String fileUrl = assignment.getAssignmentfile();
                    String fileNameStr = null;
                    if (fileUrl != null && fileUrl != "") {
                        Log.e("file url",fileUrl+"");
                        fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
                        //fileName = fileNameStr;
                        if (fileName != null) {
                            txtFileName.setText(fileName);
                            layout.setVisibility(View.VISIBLE);
                        }


                    }else{
                        layout.setVisibility(View.GONE);
                    }
                }
                if (classId != null) {
                    subId = subjectIdList.get(i).getSubjectid();
//                    Log.e("sdfasdfaf", subId);

                }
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
                String title = txtTitle.getText().toString();
                String msg = txtMsg.getText().toString();
//                subId = spinSubId.getSelectedItem().toString();
                Log.e("sub Id:::", subId);
                if (title.equalsIgnoreCase("") || msg.equalsIgnoreCase("")) {
                    Toast.makeText(getActivity(), "Please Enter valid title/body", Toast.LENGTH_SHORT).show();
                } else {
                    if (Utils.isNetworkAvailable(getActivity())) {
                        saveAssignment(classId, subId, title, msg);
                    } else {
                        Utils.showNetworkToast(getActivity());
                    }

                    dialog.dismiss();
                }
            }
        });
        dialog.show();
    }

    public void getData() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            //ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
              //  pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
              //  pDialog.setMessage("Please wait...");
                dataList = new ArrayList<>();
                if (pDialog != null&&!pDialog.isShowing()&&!isRefresh)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                //user1.setRowno("0");
                user1.setYrid(user.getYrid());
                if (user.getRolename().equalsIgnoreCase("Teacher")) {
                    user1.setClassid("0");
                } else {
                    user1.setClassid(user.getClassid());
                }
                user1.setUserid(user.getUserid());
                user1.setRowno(pageSize);
                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.GET_ASSIGNMENTS, new Gson().toJson(user1));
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
                    Type type = new TypeToken<Assignment>() {
                    }.getType();
                    //String json = obj.getJSONArray("responseData").get(0).toString();
                    //System.out.println(json);
                    JSONArray dataArray = obj.getJSONArray("responseData");

                    if (dataArray != null && dataArray.length() != 0) {
                        for (int i = 0; i < dataArray.length(); i++) {
                            String json = dataArray.getJSONObject(i).toString();
                            Assignment thought = gson.fromJson(json, type);
                            dataList.add(thought);

                        }

                        // mAdapter.refreshList(dataList);
                    }
                    mAdapter = new AssignmentAdapter(getActivity(), dataList, user,AssignmentFragment.this);
                    teacherRecyclerView.setAdapter(mAdapter);
                    totalSize.setText("Total Assignments: " + dataList.size());

                    if (dataList.size() < 10) {
                        nextBtn.setEnabled(false);
                    } else {
                        nextBtn.setEnabled(true);
                    }
                    if (pageSize >= 10) {
                        prevBtn.setEnabled(true);
                    } else {
                        prevBtn.setEnabled(false);
                    }
                    pDialog.dismiss();
                    isRefresh=false;
                    swipeRefreshLayout.setRefreshing(false);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void saveAssignment(final String classId, final String subId, final String title, final String msg) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

           // ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
               // pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
             //   pDialog.setMessage("Please wait...");
                dataList = new ArrayList<>();
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {

                AssignmentJson assignmentJson = new AssignmentJson();
                assignmentJson.setAssignId(assignmentId);
                assignmentJson.setClassid(classId);
                assignmentJson.setSubjectid(subId);
                if (isEdit)
                    assignmentJson.setIsnew("0");
                else
                    assignmentJson.setIsnew("1");
                assignmentJson.setTitle(title);
                assignmentJson.setYrid(user.getYrid() + "");

                if (isEdit && isAttachmentUpdate) {
                    assignmentJson.setMode("2");
                    assignmentJson.setFilename(fileName);
                }
                else  if (isEdit && !isAttachmentUpdate)
                    assignmentJson.setMode("1");
                else
                    assignmentJson.setMode("0");
                assignmentJson.setUserid(user.getUserid());
                assignmentJson.setAssignment(msg);
                if (fileBase64 != null)
                    assignmentJson.setBase64dstring(fileBase64);
                else
                    assignmentJson.setBase64dstring("");
                if (fileExn != null)
                    assignmentJson.setFextention(fileExn);
                else
                    assignmentJson.setFextention("");

                Log.e("body =====", new Gson().toJson(assignmentJson));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.ADD_ASSIGNMENT, new Gson().toJson(assignmentJson));
                String partResponse = syncMessage.getResult();
                Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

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
                  //  pDialog.dismiss();
                    getData();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getClassId(final Spinner spinClassId, final String mode) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

         //   ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
             //   pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
               // pDialog.setMessage("Please wait...");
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
                    if(mode == null || !mode.equalsIgnoreCase("Edit")) {
                        classIds = new ArrayList<>();
                        ClassId dummy = new ClassId();
                        dummy.setClassname("Select Class");
//                    classIds.add(dummy);
                        classIds = gson.fromJson(json, type);
                        classIds.add(0, dummy);
                        customClassAdapter = new CustomClassSpinnerAdapter(getActivity(), classIds);
                        spinClassId.setAdapter(customClassAdapter);
                    }else{
                        classIds = gson.fromJson(json, type);
                        customClassAdapter = new CustomClassSpinnerAdapter(getActivity(), classIds);
                        spinClassId.setAdapter(customClassAdapter);
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getSubId(final Spinner spinSubId, final String classId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

           // ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
            //    pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
              //  pDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setUserid(user.getUserid());
                user1.setClassid(classId);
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
                    spinSubId.setAdapter(customSubAdapter);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    private void showFileChooser() {
        String[] mimeTypes =
                {"application/msword","application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .doc & .docx
                        "application/vnd.ms-powerpoint","application/vnd.openxmlformats-officedocument.presentationml.presentation", // .ppt & .pptx
                        "application/vnd.ms-excel","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", // .xls & .xlsx
                        "text/plain",
                        "application/pdf",
                        "application/zip"};
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
       // intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            intent.setType(mimeTypes.length == 1 ? mimeTypes[0] : "*/*");
            if (mimeTypes.length > 0) {
                intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
            }
        } else {
            String mimeTypesStr = "";
            for (String mimeType : mimeTypes) {
                mimeTypesStr += mimeType + "|";
            }
            intent.setType(mimeTypesStr.substring(0,mimeTypesStr.length() - 1));
        }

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

    public void deleteAssignment(final Assignment assignment) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

           // ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {

                dataList = new ArrayList<>();
                if (pDialog != null)
                    pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                //user1.setRowno("0");
                user1.setYrid(user.getYrid());
                user1.setUserid(user.getUserid());
                user1.setAssignid(assignment.getAssignId());
                Log.e("body =====", new Gson().toJson(user1));
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.DELETE_ASSIGNMENT, new Gson().toJson(user1));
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

    public void conformationDialog(String msg, final Assignment item) {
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
                            deleteAssignment(item);
                        }else{
                            Utils.showNetworkToast(getActivity());
                        }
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

    String fileName="";

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case FILE_SELECT_CODE:
                String displayName = null;
                if (resultCode != RESULT_CANCELED) {
                    if (resultCode == RESULT_OK) {
                        // Get the Uri of the selected file
                        isAttachmentUpdate=true;
                        Uri uri = data.getData();
                        String uriString = uri.toString();
                        String filePath = FileUtils.getPath(getActivity(), uri);
                        if (filePath != null)
                            fileExn = filePath.substring(filePath.lastIndexOf("."));
                        fileBase64 = Utils.encodeFileToBase64Binary(filePath);
                        fileName=filePath.substring(filePath.lastIndexOf("/"));
                        txtFileName.setText(fileName);
                        layout.setVisibility(View.VISIBLE);
                        Log.e("onActivityResult", filePath);

                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }


    @Override
    public void onItemClick(Assignment item, String mode) {
        Log.e("Mode value >>>>",mode);
        if (mode.equalsIgnoreCase("Edit"))
            showDialog(item, mode);
        else if(mode.equalsIgnoreCase("delete")){
            conformationDialog("Do you want to delete this Assignment?",item);
            // getData();
        }
        else if (mode.equalsIgnoreCase("Download")){
            String url = item.getAssignmentfile();
            Log.e("Sylalbus data ::::", item.getSubjectname() + "   " + url.substring(url.lastIndexOf("/") + 1));
            new DownloadFileFromURL().execute(url, url.substring(url.lastIndexOf("/") + 1));

        }
    }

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
           // pDialogNew.dismiss();
            getData();
            String imagePath = Environment.getExternalStorageDirectory().toString() + file_url;
            Toast.makeText(getActivity(), "Download completed.\n" + imagePath, Toast.LENGTH_LONG).show();
            // Displaying downloaded image into image view
            // Reading image path from sdcard


        }

    }

}

class AssignmentJson {

    private String yrid;
    private String classid;
    private String subjectid;
    private String base64dstring;
    private String title;
    private String assignment;
    private String userid;
    private String assignId;
    private String mode;
    private String isnew;
    private String fextention;
    private String filename;

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAssignment() {
        return assignment;
    }

    public void setAssignment(String assignment) {
        this.assignment = assignment;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getAssignId() {
        return assignId;
    }

    public void setAssignId(String assignId) {
        this.assignId = assignId;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getIsnew() {
        return isnew;
    }

    public void setIsnew(String isnew) {
        this.isnew = isnew;
    }

    public String getFextention() {
        return fextention;
    }

    public void setFextention(String fextention) {
        this.fextention = fextention;
    }
}
