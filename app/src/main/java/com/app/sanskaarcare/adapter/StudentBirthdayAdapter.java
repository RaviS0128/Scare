package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.fragments.WelcomeParent;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.Studentbirthday;

public class StudentBirthdayAdapter extends RecyclerView.Adapter<StudentBirthdayAdapter.ViewHolder> {

    ArrayList<Studentbirthday> alImage;
    Context context;

    public StudentBirthdayAdapter(Context context, ArrayList<Studentbirthday> alImage) {
        super();
        this.context = context;
        this.alImage = alImage;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.item_images, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
       // viewHolder.imgThumbnail.setImageResource(alImage.get(i));
        viewHolder.imgThumbnail.setImageURI(Uri.parse(alImage.get(i).getProfilepic()));
        Glide.with(context)
                .load(alImage.get(i).getProfilepic())
                .placeholder(R.drawable.default_user)
                .error(R.drawable.default_user)
                .into(viewHolder.imgThumbnail);
        viewHolder.birthTv.setText(alImage.get(i).getBirthday());
        viewHolder.nameTv.setText(alImage.get(i).getName());
        viewHolder.setClickListener(new ItemClickListener() {
            @Override
            public void onClick(View view, int position, boolean isLongClick) {
                if (isLongClick) {
                   // Toast.makeText(context, "#" + position + " - " + alImage.get(position) + " (Long click)", Toast.LENGTH_SHORT).show();
//                    context.startActivity(new Intent(context, WelcomeParent.class));
                } else {
                  //  Toast.makeText(context, "#" + position + " - " + alImage.get(position), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return alImage.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {

        public ImageView imgThumbnail;
        public TextView nameTv;
        public TextView birthTv;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            imgThumbnail = (ImageView) itemView.findViewById(R.id.img);
            nameTv = (TextView) itemView.findViewById(R.id.nameTv);
            birthTv = (TextView) itemView.findViewById(R.id.birthdayTv);
            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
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

}
