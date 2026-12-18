package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Activity;
import com.app.sanskaarcare.model.TimeTable;
import com.app.sanskaarcare.model.TimeTableView;
import com.app.sanskaarcare.utils.Utils;


public class TimeTableAdapter extends BaseAdapter {

    HashMap<String, List<TimeTableView>> dataList;
    Context context;

    public TimeTableAdapter(Context context, HashMap<String, List<TimeTableView>> activityArrayList) {
        super();
        this.context = context;
        this.dataList = activityArrayList;
    }

    @Override
    public int getCount() {
        return dataList.size();
    }

    @Override
    public Object getItem(int i) {
        return dataList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View convertView = inflater.inflate(R.layout.time_table_item, null);
        Log.e("position", i + ">>");
        final List<TimeTableView> timeTable = dataList.get(String.valueOf(i + 1));
        Log.e("timeTable", timeTable.size() + ">>");
        TextView tvTime1 = (TextView) convertView.findViewById(R.id.tvTime1);
        TextView tvTime2 = (TextView) convertView.findViewById(R.id.tvTime2);
        TextView tvTime3 = (TextView) convertView.findViewById(R.id.tvTime3);
        TextView tvTime4 = (TextView) convertView.findViewById(R.id.tvTime4);
        TextView tvTime5 = (TextView) convertView.findViewById(R.id.tvTime5);
        TextView tvTime6 = (TextView) convertView.findViewById(R.id.tvTime6);

        for (int j = 0; j < timeTable.size(); j++) {
            //if (j == 0 && timeTable.get(0) != null) {
            TimeTableView tt1 = timeTable.get(j);
            if (tt1.getDay().equals("1"))
                tvTime1.setText(tt1.getClassName());
            if (tt1.getDay().equals("2"))
                tvTime2.setText(tt1.getClassName());
            if (tt1.getDay().equals("3"))
                tvTime3.setText(tt1.getClassName());
            if (tt1.getDay().equals("4"))
                tvTime4.setText(tt1.getClassName());
            if (tt1.getDay().equals("5"))
                tvTime5.setText(tt1.getClassName());
            if (tt1.getDay().equals("6"))
                tvTime6.setText(tt1.getClassName());
            // }

          /*  else if (j == 1 && timeTable.get(1) != null) {
                TimeTableView tt2 = timeTable.get(1);
                if (tt2.getDay().equals("1"))
                    tvTime1.setText(tt2.getClassName());
                if (tt2.getDay().equals("2"))
                    tvTime2.setText(tt2.getClassName());
                if (tt2.getDay().equals("3"))
                    tvTime3.setText(tt2.getClassName());
                if (tt2.getDay().equals("4"))
                    tvTime4.setText(tt2.getClassName());
                if (tt2.getDay().equals("5"))
                    tvTime5.setText(tt2.getClassName());
                if (tt2.getDay().equals("6"))
                    tvTime6.setText(tt2.getClassName());
            } else if (i == 2 && timeTable.get(2) != null) {
                TimeTableView tt3 = timeTable.get(2);
                if (tt3.getDay().equals("1"))
                    tvTime1.setText(tt3.getClassName());
                if (tt3.getDay().equals("2"))
                    tvTime2.setText(tt3.getClassName());
                if (tt3.getDay().equals("3"))
                    tvTime3.setText(tt3.getClassName());
                if (tt3.getDay().equals("4"))
                    tvTime4.setText(tt3.getClassName());
                if (tt3.getDay().equals("5"))
                    tvTime5.setText(tt3.getClassName());
                if (tt3.getDay().equals("6"))
                    tvTime6.setText(tt3.getClassName());
            } else if (i == 3  && timeTable.get(3) != null) {
                TimeTableView tt4 = timeTable.get(3);
                if (tt4.getDay().equals("1"))
                    tvTime1.setText(tt4.getClassName());
                if (tt4.getDay().equals("2"))
                    tvTime2.setText(tt4.getClassName());
                if (tt4.getDay().equals("3"))
                    tvTime3.setText(tt4.getClassName());
                if (tt4.getDay().equals("4"))
                    tvTime4.setText(tt4.getClassName());
                if (tt4.getDay().equals("5"))
                    tvTime5.setText(tt4.getClassName());
                if (tt4.getDay().equals("6"))
                    tvTime6.setText(tt4.getClassName());
            } else if (i == 4  && timeTable.get(4) != null) {
                TimeTableView tt5 = timeTable.get(4);
                if (tt5.getDay().equals("1"))
                    tvTime1.setText(tt5.getClassName());
                if (tt5.getDay().equals("2"))
                    tvTime2.setText(tt5.getClassName());
                if (tt5.getDay().equals("3"))
                    tvTime3.setText(tt5.getClassName());
                if (tt5.getDay().equals("4"))
                    tvTime4.setText(tt5.getClassName());
                if (tt5.getDay().equals("5"))
                    tvTime5.setText(tt5.getClassName());
                if (tt5.getDay().equals("6"))
                    tvTime6.setText(tt5.getClassName());
            } else if (i == 5 && timeTable.get(5) != null) {
                TimeTableView tt6 = timeTable.get(5);
                if (tt6.getDay().equals("1"))
                    tvTime1.setText(tt6.getClassName());
                if (tt6.getDay().equals("2"))
                    tvTime2.setText(tt6.getClassName());
                if (tt6.getDay().equals("3"))
                    tvTime3.setText(tt6.getClassName());
                if (tt6.getDay().equals("4"))
                    tvTime4.setText(tt6.getClassName());
                if (tt6.getDay().equals("5"))
                    tvTime5.setText(tt6.getClassName());
                if (tt6.getDay().equals("6"))
                    tvTime6.setText(tt6.getClassName());
            }*/
        }

        if (timeTable.size() > i) {

            //tvTime1.setText(timeTable.get);
        }
        tvTime1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int j = 0; j < timeTable.size(); j++) {
                    //if (j == 0 && timeTable.get(0) != null) {
                    TimeTableView tt1 = timeTable.get(j);
                    if (tt1.getDay().equals("1")) {
                        String msg = "Subject Name: " + tt1.getSubjectname();
                        Utils.showDailog(context, msg);
                        break;
                    }
                }

            }
        });
        tvTime6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int j = 0; j < timeTable.size(); j++) {
                    //if (j == 0 && timeTable.get(0) != null) {
                    TimeTableView tt1 = timeTable.get(j);
                    if (tt1.getDay().equals("6")) {
                        String msg = "Subject Name: " + tt1.getSubjectname();
                        Utils.showDailog(context, msg);
                        break;
                    }
                }
            }
        });
        tvTime2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int j = 0; j < timeTable.size(); j++) {
                    //if (j == 0 && timeTable.get(0) != null) {
                    TimeTableView tt1 = timeTable.get(j);
                    if (tt1.getDay().equals("2")) {
                        String msg = "Subject Name: " + tt1.getSubjectname();
                        Utils.showDailog(context, msg);
                        break;
                    }
                }
            }
        });
        tvTime3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int j = 0; j < timeTable.size(); j++) {
                    //if (j == 0 && timeTable.get(0) != null) {
                    TimeTableView tt1 = timeTable.get(j);
                    if (tt1.getDay().equals("3")) {
                        String msg = "Subject Name: " + tt1.getSubjectname();// + "\nTeacher Name:" + tt1.getTeacherName();
                        Utils.showDailog(context, msg);
                        break;
                    }
                }
            }
        });
        tvTime4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int j = 0; j < timeTable.size(); j++) {
                    //if (j == 0 && timeTable.get(0) != null) {
                    TimeTableView tt1 = timeTable.get(j);
                    if (tt1.getDay().equals("4")) {
                        String msg = "Subject Name: " + tt1.getSubjectname();// + "\nTeacher Name:" + tt1.getTeacherName();
                        Utils.showDailog(context, msg);
                        break;
                    }
                }
            }
        });
        tvTime5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int j = 0; j < timeTable.size(); j++) {
                    //if (j == 0 && timeTable.get(0) != null) {
                    TimeTableView tt1 = timeTable.get(j);
                    if (tt1.getDay().equals("5")) {
                        String msg = "Subject Name: " + tt1.getSubjectname();// + "\nTeacher Name:" + tt1.getTeacherName();
                        Utils.showDailog(context, msg);
                        break;
                    }
                }
            }
        });
        return convertView;
    }
}
