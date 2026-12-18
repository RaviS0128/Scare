package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.ClassTests;
import com.app.sanskaarcare.model.User;

public class ClassTestAdapter extends RecyclerView.Adapter<ClassTestAdapter.ViewHolder> {

    ArrayList<ClassTests> assignments;
    Context context;
    User user;

    public ClassTestAdapter(Context context, ArrayList<ClassTests> data, User user) {
        super();
        this.context = context;
        this.assignments = data;
        this.user = user;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.class_test_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        ClassTests assignment = assignments.get(i);
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a");
        Date date = null;
        try {
            date = sdf.parse(assignment.getExamdt());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        sdf = new SimpleDateFormat("d MMM");
        String dateStr = sdf.format(date);

        viewHolder.tvDate.setText(dateStr);
        viewHolder.tvSubject.setText(assignment.getSubjectname());
        viewHolder.tvMarksObtained.setText(assignment.getMark());
        viewHolder.tvMinMaxMarks.setText(assignment.getMaxmarks() + "/" + assignment.getPassmarks());
        viewHolder.tvTeacherName.setText("---");
        int marksMax = Integer.parseInt(assignment.getMaxmarks());
        int markGet = Integer.parseInt(assignment.getMark());
        float percent = (float) markGet/marksMax*100;

        Log.e("percent",percent+"");
        Log.e("marksMax",marksMax+"");
        Log.e("markGet",markGet+"");
        viewHolder.tvTestName.setText("Test Name: "+assignment.getExamname());
        String per = new DecimalFormat("##.##").format(percent) + "%";
        Log.e("per",per+"");
        viewHolder.tvPercentage.setText("Percentage- "+per);
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {

        public ImageView imgThumbnail;
        public TextView tvDate;
        public TextView tvPercentage;
        public TextView tvTeacherName;
        public TextView tvSubject;
        public TextView tvTestName;
        public TextView tvMarksObtained;
        public TextView tvMinMaxMarks;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            tvDate = (TextView) itemView.findViewById(R.id.dateTv);
            tvPercentage = (TextView) itemView.findViewById(R.id.percentageTv);
            tvTeacherName = (TextView) itemView.findViewById(R.id.teacherTv);
            tvTestName = (TextView) itemView.findViewById(R.id.testName);
            tvMarksObtained = (TextView) itemView.findViewById(R.id.marksObt);

            tvSubject = (TextView) itemView.findViewById(R.id.subjectTv);
            tvMinMaxMarks = (TextView) itemView.findViewById(R.id.marksMinMax);

        }

        public void setClickListener(ItemClickListener itemClickListener) {
            this.clickListener = itemClickListener;
        }

        @Override
        public void onClick(View view) {
            clickListener.onClick(view, getPosition(), false);
        }

        @Override
        public boolean onLongClick(View view) {
            clickListener.onClick(view, getPosition(), true);
            return true;
        }
    }

    public void refreshList(ArrayList<ClassTests> data) {
        this.assignments = data;
        notifyDataSetChanged();
    }
}
