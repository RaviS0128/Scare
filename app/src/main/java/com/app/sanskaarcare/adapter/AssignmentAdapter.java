package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.graphics.PorterDuff;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import com.app.sanskaarcare.adapter.AssignmentAdapter.OnItemClickListener;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.Assignment;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.utils.Utils;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.ViewHolder> {

    ArrayList<Assignment> assignments;
    Context context;
    User user;
    private final OnItemClickListener mListener;

    public AssignmentAdapter(Context context, ArrayList<Assignment> data,User user, OnItemClickListener mListener) {
        super();
        this.context = context;
        this.assignments = data;
        this.user=user;
        this.mListener = mListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.assignment_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        final Assignment assignment = assignments.get(i);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        Date date = null;
        try {
            date = sdf.parse(assignment.getDate());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        sdf = new SimpleDateFormat("d MMM");
        String dateStr = sdf.format(date);

        viewHolder.tvDate.setText(dateStr);
        viewHolder.tvSubject.setText(assignment.getSubjectname());
        viewHolder.tvAssigned.setText(assignment.getName());
        viewHolder.tvTitle.setText(assignment.getTitle());
        viewHolder.tvClass.setText(assignment.getClassname());
        if(assignment.getAssignmentfile() != null && !assignment.getAssignmentfile().equalsIgnoreCase(""))
            viewHolder.attach.setColorFilter(context.getResources().getColor(R.color.colorPrimary), PorterDuff.Mode.SRC_IN);
        else {
            viewHolder.attach.setColorFilter(context.getResources().getColor(R.color.grey), PorterDuff.Mode.SRC_IN);
            viewHolder.attach.setEnabled(false);
        }
        if(user.getRolename().equalsIgnoreCase("Teacher")){
            viewHolder.edit.setVisibility(View.VISIBLE);
            viewHolder.attach.setVisibility(View.VISIBLE);
            viewHolder.delete.setVisibility(View.VISIBLE);
        }else{
            viewHolder.edit.setVisibility(View.GONE);
            viewHolder.attach.setVisibility(View.GONE);
            viewHolder.delete.setVisibility(View.GONE);
        }
        viewHolder.bind(assignments.get(i),mListener);
        viewHolder.tvTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.showDailog(context,assignment.getAssignment());
            }
        });
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder  {

        public ImageView imgThumbnail;
        public TextView tvDate;
        public TextView tvClass;
        public TextView tvSubject;
        public TextView tvTitle;
        public TextView tvAssigned;
        public ImageView edit;
        public ImageView delete;
        public ImageView attach;
        public TextView tvSpecies;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            tvDate = (TextView)itemView.findViewById(R.id.dateTv);
            tvClass = (TextView) itemView.findViewById(R.id.className);
            edit = (ImageView)itemView.findViewById(R.id.editBtn);
            delete = (ImageView)itemView.findViewById(R.id.deleteBtn);
            attach = (ImageView)itemView.findViewById(R.id.imgDownload);

            tvSubject = (TextView)itemView.findViewById(R.id.subjectTv);
            tvTitle = (TextView)itemView.findViewById(R.id.titleTv);
            tvAssigned = (TextView)itemView.findViewById(R.id.assignedBy);

        }
        public void bind(final Assignment item, final OnItemClickListener listener) {
            edit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"Edit");
                }
            });
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"delete");
                }
            });
            attach.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"download");
                }
            });
        }
    } 

    public interface OnItemClickListener {
        void onItemClick(Assignment item,String mode);
    }

}
