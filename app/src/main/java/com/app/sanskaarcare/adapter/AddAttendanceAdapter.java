package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.graphics.Color;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.fragments.AddAttendanceFragment;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.AddAttendance;
import com.app.sanskaarcare.model.ExamDetail;
import com.app.sanskaarcare.utils.Utils;

public class AddAttendanceAdapter extends RecyclerView.Adapter<AddAttendanceAdapter.ViewHolder> {

    public static ArrayList<AddAttendance> examDetailArrayList;
    private Context context;
    private AddAttendanceFragment fragment;
    public String [] attendanceItems = new String[]{"P","A","L","Not available"};

    public String [] attendanceParams = new String[]{"1","2","3","4"};

    public AddAttendanceAdapter(Context context, ArrayList<AddAttendance> examDetailArrayList,AddAttendanceFragment frag) {
        super();
        this.context = context;
        this.fragment=frag;
        this.examDetailArrayList = examDetailArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.add_attendance_row, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, final int i) {
        AddAttendance addAttendance = examDetailArrayList.get(i);
        viewHolder.stuName.setText("" + Html.fromHtml(addAttendance.getStname()));
        viewHolder.fatherName.setText("S/o "+addAttendance.getFathername());
        viewHolder.rollNo.setText("Roll No:"+addAttendance.getRollno());

        if(addAttendance.getAttandence().equalsIgnoreCase("1")){
            viewHolder.attendanceTv.setText("P");
            viewHolder.attendanceView.setBackgroundColor(Color.parseColor("#5ED600"));
        }
        if(addAttendance.getAttandence().equalsIgnoreCase("2")){
            viewHolder.attendanceTv.setText("A");
            viewHolder.attendanceView.setBackgroundColor(Color.RED);
        }
        if(addAttendance.getAttandence().equalsIgnoreCase("3")){
            viewHolder.attendanceTv.setText("L");
            viewHolder.attendanceView.setBackgroundColor(Color.parseColor("#e3b24b"));
        }
        if(addAttendance.getAttandence().equalsIgnoreCase("4")){
            viewHolder.attendanceTv.setText("NA");
            viewHolder.attendanceView.setBackgroundColor(Color.DKGRAY);
        }



        viewHolder.attendanceView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDropdown(examDetailArrayList.get(i),viewHolder.attendanceView,viewHolder.attendanceTv,i);
            }
        });
    }

    @Override
    public int getItemCount() {
        return examDetailArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView stuName;
        public TextView fatherName,rollNo,attendanceTv;
        public EditText edtAddExam;
        public LinearLayout attendanceView;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            stuName = (TextView) itemView.findViewById(R.id.stuName);
            fatherName = (TextView) itemView.findViewById(R.id.fatherName);
            attendanceTv = (TextView) itemView.findViewById(R.id.edtAttendanceStatus);
            rollNo = (TextView) itemView.findViewById(R.id.rollNoTv);
            attendanceView = (LinearLayout)itemView.findViewById(R.id.attendanceView);

        }
    }


    public void showDropdown(final AddAttendance addAttendance,final View atView,final TextView textView,final int pos){
        final ListPopupWindow  listPopupWindow = new ListPopupWindow(
                context);
        listPopupWindow.setAdapter(new ArrayAdapter(
                context,
                android.R.layout.simple_list_item_1, attendanceItems));

        listPopupWindow.setWidth(300);
        listPopupWindow.setHeight(400);

        listPopupWindow.setModal(true);

        listPopupWindow.setAnchorView(atView);
        Log.e("addAttendance>>>>",addAttendance.stname);
        listPopupWindow.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String attendanceStatus = attendanceParams[i];
                textView.setText(attendanceItems[i]);
                listPopupWindow.dismiss();

                if(attendanceStatus.equalsIgnoreCase("1")){
                 //   viewHolder.attendanceTv.setText("P");
                    atView.setBackgroundColor(Color.parseColor("#5ED600"));
                }
                if(attendanceStatus.equalsIgnoreCase("2")){
                    //viewHolder.attendanceTv.setText("A");
                    atView.setBackgroundColor(Color.RED);
                }
                if(attendanceStatus.equalsIgnoreCase("3")){
                   // viewHolder.attendanceTv.setText("L");
                    atView.setBackgroundColor(Color.parseColor("#e3b24b"));
                }
                if(attendanceStatus.equalsIgnoreCase("4")){
                   // viewHolder.attendanceTv.setText("NA");
                    atView.setBackgroundColor(Color.DKGRAY);
                }
                addAttendance.setAttandence(attendanceStatus);
                examDetailArrayList.set(pos,addAttendance);
                notifyDataSetChanged();
             //   fragment.sendStudentAttendance(addAttendance.getStudentid()+"_"+attendanceStatus);

            }
        });
        listPopupWindow.show();

       /* view.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {

            }
        });*/
    }



}
