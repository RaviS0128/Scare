package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.Notices;
import com.app.sanskaarcare.utils.Utils;

public class AllNoticeAdapter extends RecyclerView.Adapter<AllNoticeAdapter.ViewHolder> {

    ArrayList<Notices> noticesArrayList;
    Context context;

    public AllNoticeAdapter(Context context, ArrayList<Notices> noticesArrayList) {
        super();
        this.context = context;
        this.noticesArrayList = noticesArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.allnotice_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);


        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, final int i) {
        final Notices notices = noticesArrayList.get(i);
        viewHolder.txtHeading.setText(Html.fromHtml(noticesArrayList.get(i).getNheading()));
        viewHolder.txtDetail.setText(Html.fromHtml(noticesArrayList.get(i).getNallnotice()));
        viewHolder.txtDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (viewHolder.txtDetail.getLineCount() > 2)
                    Utils.showDailog(context, Html.fromHtml(notices.getNallnotice()).toString());
            }
        });
    }

    @Override
    public int getItemCount() {
        return noticesArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder  {

        public ImageView imgThumbnail;
        public TextView txtHeading, txtDetail;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            txtHeading = itemView.findViewById(R.id.txtHeading);
            txtDetail = itemView.findViewById(R.id.txtDetail);

        }

    }

}
