package com.app.sanskaarcare.fragments;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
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
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.adapter.AddMarkAdapter;
import com.app.sanskaarcare.adapter.CircularAdapter;
import com.app.sanskaarcare.adapter.CustomClassSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomSubjectSpinnerAdapter;
import com.app.sanskaarcare.adapter.CustomTermSpinnerAdapter;
import com.app.sanskaarcare.adapter.TeacherDiaryAdapter;
import com.app.sanskaarcare.model.Assignment;
import com.app.sanskaarcare.model.ClassId;
import com.app.sanskaarcare.model.ExamDetail;
import com.app.sanskaarcare.model.Subject;
import com.app.sanskaarcare.model.TeacherDiary;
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

public class TeacherDiaryFragment extends Fragment implements View.OnClickListener,TeacherDiaryAdapter.OnItemClickListener{

    private DatePicker eventDatePicker;
    private RecyclerView teacherRecycle;
    private RecyclerView.LayoutManager mLayoutManager;
    private TeacherDiaryAdapter mAdapter;
    private ArrayList<TeacherDiary> teacherDiaryArrayList = new ArrayList<>();
    private Spinner spinSubId, spinClassId;
    private ArrayList<Subject> subjectIdList = new ArrayList<>();
    private ArrayList<ClassId> classIds = new ArrayList<>();
    //ProgressDialog pTSDialog;
    private String termId, subjectId, classId = null, mode = "0", diaryId = "0";
    private Button btnAdd;
    private static final int FILE_SELECT_CODE = 0;
    private String fileExn = null, fileBase64 = null;
    private TextView txtFileName;

    private static final String KEY_MOVIE_TITLE = "key_title";
    ProgressDialog pDialog;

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
        View view = inflater.inflate(R.layout.teacher_dairy_screen, null);
        pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
        pDialog.setMessage("Please wait...");
        pDialog.setCancelable(false);
        // Calling the RecyclerView
        teacherRecycle = (RecyclerView) view.findViewById(R.id.diary_RecyclerView);
        teacherRecycle.setHasFixedSize(true);

        spinSubId = (Spinner) view.findViewById(R.id.spinSubId);
        spinClassId = (Spinner) view.findViewById(R.id.spinClassId);
        btnAdd = (Button) view.findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(this);

        // The number of Columns
        mLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        teacherRecycle.setLayoutManager(mLayoutManager);
        //classMatRecyclerView.setLayoutManager(mLayoutManager);

        String userObj = ScarePrefrences.getPref(getActivity(), "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
        if (Utils.isNetworkAvailable(getActivity())) {
            getClassId(spinClassId);
        }else{
            Utils.showNetworkToast(getActivity());
        }

        spinClassId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                classId = classIds.get(i).getClassid();

                if (Utils.isNetworkAvailable(getActivity())) {
                    getSubId(classId, spinSubId);
                }else{
                    Utils.showNetworkToast(getActivity());
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        spinSubId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                //  Toast.makeText(getActivity(), subjectIdList.get(i).getSubjectid()+"  "+subjectIdList.get(i).getSubjectname(), Toast.LENGTH_LONG).show();
                subjectId = subjectIdList.get(i).getSubjectid();

                if (Utils.isNetworkAvailable(getActivity())) {
                    getTeacherDiary();
                }else{
                    Utils.showNetworkToast(getActivity());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        return view;
    }


    public void getSubId(final String classId, final Spinner spinDailogSubId) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            /*@Override
            protected void onPreExecute() {
                syllabusArrayList = new ArrayList<>();
                pTSDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
                pDialog.setMessage("Please wait...");
                if (pDialog != null)
                    pDialog.show();
            }*/

            @Override
            protected String doInBackground(String... strings) {
                User user1 = new User();
                user1.setYrid(user.getYrid());
                user1.setUserid(user.getUserid());
                if (classId != null)
                    user1.setClassid(classId);
                else
                    user1.setClassid(user.getClassid());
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
                    CustomSubjectSpinnerAdapter customAdapter = new CustomSubjectSpinnerAdapter(getActivity(), subjectIdList);
                    if (spinDailogSubId != null) {
                        spinDailogSubId.setAdapter(customAdapter);
                    } else
                        spinSubId.setAdapter(customAdapter);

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



            @Override
            protected void onPreExecute() {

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
                    classIds = gson.fromJson(json, type);
                    CustomClassSpinnerAdapter customClassSpinnerAdapter = new CustomClassSpinnerAdapter(getActivity(), classIds);
                    spinClassId.setAdapter(customClassSpinnerAdapter);


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void getTeacherDiary() {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

          //  ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
//                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
//                pDialog.setMessage("Please wait...");
                if(pDialog!=null&&!pDialog.isShowing())
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                SendMsgFragment.MemberJson memberJson = new SendMsgFragment.MemberJson();
                memberJson.setYrid(user.getYrid());
                memberJson.setUserid(user.getUserid());
                Log.e("Request param =========", memberJson.toString());
                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.VIEW_TEACHER_DAIRY, new Gson().toJson(memberJson
                ));
                String partResponse = syncMessage.getResult();
               // Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

                if (pDialog != null)
                    pDialog.dismiss();
                Log.e("Data ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    if (obj.getString("responseCode").equalsIgnoreCase("100")) {
                        Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_LONG).show();
                    } else {

                        Gson gson = new Gson();
                        Type type = new TypeToken<List<TeacherDiary>>() {
                        }.getType();
                        String json = obj.getJSONArray("responseData").toString();
                        System.out.println(json);
                        teacherDiaryArrayList = gson.fromJson(json, type);
                        Log.e("studentInfo>>>>", teacherDiaryArrayList.size() + "");
                        mAdapter = new TeacherDiaryAdapter(getActivity(), teacherDiaryArrayList, TeacherDiaryFragment.this);
                        teacherRecycle.setAdapter(mAdapter);

                    }


                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }


    public void conformationDialog(String msg, final TeacherDiary item) {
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
                            deleteTeacherDiary(item.getId());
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


    public void addTeacherDiary(final String title, final String comment, final String mode, final String id) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            //ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
//                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
//                pDialog.setMessage("Please wait...");
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                AddDiary diary = new AddDiary();
                diary.setClassid(classId);
                diary.setSubjectid(subjectId);
                diary.setUserid(user.getUserid());
                diary.setYrid(user.getYrid() + "");
                if (mode != null) {
                    if (mode.equalsIgnoreCase("Edit") && isAttachmentUpdate) {
                        diary.setMode("2");
                        diary.setFilename(fileName);
                        diary.setId(diaryId);
                    }
                    else if (mode.equalsIgnoreCase("Edit")) {
                        diary.setMode("1");
                        diary.setId(diaryId);
                    } else {
                        diary.setMode("0");
                        diary.setId("0");
                    }
                } else {
                    diary.setMode("0");
                    diary.setId("0");
                }
                diary.setTopic(title);
                diary.setComments(comment);
                if (fileBase64 != null)
                    diary.setBase64string(fileBase64);
                else
                    diary.setBase64string("");
                if (fileExn != null)
                    diary.setFextention(fileExn);
                else
                    diary.setFextention("");

                Log.e("Json data ::>>> ", new Gson().toJson(diary));

                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.ADD_TEACHER_DIARY, new Gson().toJson(diary
                ));
                String partResponse = syncMessage.getResult();
                //Log.e("request data====== ", partResponse);
                return partResponse;
            }

            @Override
            protected void onPostExecute(String s) {

//                if (pDialog != null)
//                    pDialog.dismiss();
                Log.e("response ===", s);
                try {
                    JSONObject obj = new JSONObject(s);
                    Toast.makeText(getActivity(), obj.getString("responseData"), Toast.LENGTH_LONG).show();
                    getTeacherDiary();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }

    public void deleteTeacherDiary(final String id) {

        AsyncTask<String, String, String> asyncTask = new AsyncTask<String, String, String>() {

            //ProgressDialog pDialog;

            @Override
            protected void onPreExecute() {
//                pDialog = new ProgressDialog(getActivity(), R.style.MyAlertDialogStyle);
//                pDialog.setMessage("Please wait...");
                pDialog.show();
            }

            @Override
            protected String doInBackground(String... strings) {
                AddDiary diary = new AddDiary();
                diary.setYrid(user.getYrid() + "");
                diary.setUserid(user.getUserid());
                diary.setId(id);

                Log.e("Json data ::>>> ", new Gson().toJson(diary));

                SyncMessage syncMessage = RequestHandler.getInstance().sendPostRequestWithBody(UrlConfig.DELETE_TEACHER_PROFILE, new Gson().toJson(diary
                ));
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
                    getTeacherDiary();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                super.onPostExecute(s);
            }
        };

        asyncTask.execute();

    }
    LinearLayout layout;
    boolean isAttachmentUpdate=false;


    public void showDialog(final TeacherDiary teacherDiary, final String mode) {
        isAttachmentUpdate=false;
        // custom dialog
        final Dialog dialog = new Dialog(getActivity());
        dialog.setContentView(R.layout.addteachernotedialog);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.getWindow().setAttributes(lp);
        TextView title = (TextView)dialog.findViewById(R.id.titleDiary);
        final EditText txtTitle = (EditText) dialog.findViewById(R.id.txtTitle);
        final EditText txtMsg = (EditText) dialog.findViewById(R.id.txtMsg);
        Button btnSend = (Button) dialog.findViewById(R.id.btnSend);
        Button btnCancel = (Button) dialog.findViewById(R.id.btnCancel);
        ImageView imgAttach = (ImageView) dialog.findViewById(R.id.imgAttach);
        txtFileName = (TextView) dialog.findViewById(R.id.txtFileName);
        layout = (LinearLayout)dialog.findViewById(R.id.imgLayout);
        layout.setVisibility(View.GONE);
        ImageView deleteAttach = (ImageView) dialog.findViewById(R.id.imgDelete);
        LinearLayout addAttachView = (LinearLayout)dialog.findViewById(R.id.addAttachView);
        // if button is clicked, close the custom dialog
        if(mode!=null&&mode.equalsIgnoreCase("Edit")){
            title.setText("Edit Note");
        }
        if (teacherDiary != null) {
            txtTitle.setText(teacherDiary.getTopic());
            txtMsg.setText(teacherDiary.getComments());
            String fileUrl = teacherDiary.getAttachment();

           // String fileName = null;
            if (fileUrl != null && fileUrl != "") {
                Log.e("file url",fileUrl+"");
                fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
                if (fileName != null) {
                    txtFileName.setText(fileName);
                    layout.setVisibility(View.VISIBLE);
                }

            }else{
                layout.setVisibility(View.GONE);
            }
            this.mode = mode;
            diaryId = teacherDiary.getId();
        }
        if (mode!=null&&mode.equalsIgnoreCase("View")) {
            btnCancel.setVisibility(View.GONE);
            addAttachView.setVisibility(View.GONE);
            deleteAttach.setVisibility(View.GONE);
            txtTitle.setEnabled(false);
            txtMsg.setEnabled(false);
            btnSend.setText("Cancel");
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
                if (mode != null && mode.equalsIgnoreCase("View")) {
                    dialog.dismiss();
                } else {
                    String title = txtTitle.getText().toString();
                    String msg = txtMsg.getText().toString();
//                subId = spinSubId.getSelectedItem().toString();
                    if (title.equalsIgnoreCase("") || msg.equalsIgnoreCase("")) {
                        Toast.makeText(getActivity(), "Please enter valid title/comment", Toast.LENGTH_SHORT).show();
                    } else {

                        if (Utils.isNetworkAvailable(getActivity())) {
                            addTeacherDiary(title, msg, mode, diaryId);
                        } else {
                            Utils.showNetworkToast(getActivity());
                        }
                        dialog.dismiss();
                        // getTeacherDiary();
                    }

                }
            }
        });
        dialog.show();
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btnAdd:
                showDialog(null, "add");
        }
    }

    String fileName="";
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
                        isAttachmentUpdate=true;
                        String uriString = uri.toString();
                        String filePath = FileUtils.getPath(getActivity(), uri);
                        if (filePath != null)
                            fileExn = filePath.substring(filePath.lastIndexOf("."));
                        fileBase64 = encodeFileToBase64Binary(filePath);
                        fileName = filePath.substring(filePath.lastIndexOf("/"));
                        txtFileName.setText(fileName);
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

    @Override
    public void onItemClick(TeacherDiary item, String mode) {

        if(mode!=null){
            if(mode.equalsIgnoreCase("Delete")){
                conformationDialog("Do you want to delete this note?",item);
            }else if(mode.equalsIgnoreCase("View")){
                showDialog(item,mode);
            }else if(mode.equalsIgnoreCase("Edit")){
                    showDialog(item,mode);
            }
        }
    }
}

class AddDiary {

    private String mode;
    private String id;
    private String yrid;
    private String classid;
    private String base64string;
    private String fextention;
    private String topic;
    private String comments;
    private String userid;
    private String subjectid;
    private String filename;

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getBase64string() {
        return base64string;
    }

    public void setBase64string(String base64string) {
        this.base64string = base64string;
    }

    public String getFextention() {
        return fextention;
    }

    public void setFextention(String fextention) {
        this.fextention = fextention;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getSubjectid() {
        return subjectid;
    }

    public void setSubjectid(String subjectid) {
        this.subjectid = subjectid;
    }

    @Override
    public String toString() {
        return "AddDiary{" +
                "mode='" + mode + '\'' +
                ", id='" + id + '\'' +
                ", yrid='" + yrid + '\'' +
                ", classid='" + classid + '\'' +
                ", base64string='" + base64string + '\'' +
                ", fextention='" + fextention + '\'' +
                ", topic='" + topic + '\'' +
                ", comments='" + comments + '\'' +
                ", userid='" + userid + '\'' +
                ", subjectid='" + subjectid + '\'' +
                '}';
    }
}

class DairyJson {

    private String studentid_marks;
    private String examid;
    private String yrid;

    public String getStudentid_marks() {
        return studentid_marks;
    }

    public void setStudentid_marks(String studentid_marks) {
        this.studentid_marks = studentid_marks;
    }

    public String getExamid() {
        return examid;
    }

    public void setExamid(String examid) {
        this.examid = examid;
    }

    public String getYrid() {
        return yrid;
    }

    public void setYrid(String yrid) {
        this.yrid = yrid;
    }
}
