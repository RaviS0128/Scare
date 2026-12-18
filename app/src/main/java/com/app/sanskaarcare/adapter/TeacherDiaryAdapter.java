package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.media.Image;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.ExamDetail;
import com.app.sanskaarcare.model.TeacherDiary;

public class TeacherDiaryAdapter extends RecyclerView.Adapter<TeacherDiaryAdapter.ViewHolder> {

    public static ArrayList<TeacherDiary> teacherDiaries;
    Context context;
    private final OnItemClickListener mListener;

    public TeacherDiaryAdapter(Context context, ArrayList<TeacherDiary> teacherDiaries,OnItemClickListener mListener) {
        super();
        this.context = context;
        this.teacherDiaries = teacherDiaries;
        this.mListener=mListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.teacher_dairy_row, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, int i) {
        TeacherDiary teacherDiary = teacherDiaries.get(i);
        viewHolder.txtTopic.setText("" + Html.fromHtml(teacherDiary.getTopic()));
        viewHolder.txtComment.setText(Html.fromHtml(teacherDiary.getComments()));
        viewHolder.txtUserName.setText(teacherDiary.getName());
        viewHolder.bind(teacherDiary,mListener);

    }

    @Override
    public int getItemCount() {
        return teacherDiaries.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtUserName;
        public TextView txtTopic,txtComment;
        private ItemClickListener clickListener;
        private ImageView imgView,imgEdit,imgDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            txtTopic = (TextView) itemView.findViewById(R.id.txtTopic);
            txtComment = (TextView) itemView.findViewById(R.id.txtComment);
            txtUserName = (TextView) itemView.findViewById(R.id.txtUserName);
            imgDelete = (ImageView) itemView.findViewById(R.id.imgDelete);
            imgView = (ImageView) itemView.findViewById(R.id.imgView);
            imgEdit = (ImageView) itemView.findViewById(R.id.imgEdit);

        }

        public void bind(final TeacherDiary item, final OnItemClickListener listener) {
            imgDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"Delete");
                }
            });

            imgView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"View");
                }
            });

            imgEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"Edit");
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(TeacherDiary item, String mode);
      //  void onItemClick(TeacherDiary item, String mode);
    }

}
