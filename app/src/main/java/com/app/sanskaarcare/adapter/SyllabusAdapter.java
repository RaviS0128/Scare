package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.Syllabus;
import com.app.sanskaarcare.model.User;
import com.app.sanskaarcare.shared_preferences.ScarePrefrences;

public class SyllabusAdapter extends RecyclerView.Adapter<SyllabusAdapter.ViewHolder> {

    private final ArrayList<Syllabus> syllabusArrayList;
    Context context;
    private final OnItemClickListener mListener;
    private User user;

    public SyllabusAdapter(Context context, ArrayList<Syllabus> thoughtsList, OnItemClickListener mListener) {
        super();
        this.context = context;
        this.syllabusArrayList = thoughtsList;
        this.mListener = mListener;
        String userObj = ScarePrefrences.getPref(context, "user_obj", "");
        if (!userObj.equals("")) {
            user = new Gson().fromJson(userObj, User.class);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.def_list_row, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, int i) {
        viewHolder.syllabusName.setText("" + Html.fromHtml(syllabusArrayList.get(i).getSubjectname()));
        viewHolder.className.setText("Class: " + syllabusArrayList.get(i).getClassname());
        viewHolder.bind(syllabusArrayList.get(i),mListener);

        if (user.getRolename().equalsIgnoreCase("Teacher")) {
            viewHolder.imgDelete.setVisibility(View.VISIBLE);
            viewHolder.imgDownload.setVisibility(View.VISIBLE);
        } else if (user.getRolename().equalsIgnoreCase("Student")) {
            viewHolder.imgDelete.setVisibility(View.GONE);
            viewHolder.imgDownload.setVisibility(View.VISIBLE);
        } else {
            viewHolder.imgDelete.setVisibility(View.GONE);
            viewHolder.imgDownload.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public int getItemCount() {
        return syllabusArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public ImageView imgDelete, imgDownload;
        public TextView syllabusName;
        public TextView className;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            syllabusName = (TextView) itemView.findViewById(R.id.syllabusName);
            className = (TextView) itemView.findViewById(R.id.className);
            imgDelete = (ImageView) itemView.findViewById(R.id.imgDelete);
            imgDownload = (ImageView) itemView.findViewById(R.id.imgDownload);
        }

        public void bind(final Syllabus item, final OnItemClickListener listener) {
            imgDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item,"Delete");
                }
            });

            imgDownload.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    listener.onItemClick(item,"View");
                }
            });

        }
    }

    public interface OnItemClickListener {
        void onItemClick(Syllabus item,String mode);
    }

}
