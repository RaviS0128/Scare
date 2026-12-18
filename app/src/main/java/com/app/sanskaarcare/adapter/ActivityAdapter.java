package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Activity;
import com.app.sanskaarcare.utils.Utils;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {

    ArrayList<Activity> activityArrayList;
    Context context;

    public ActivityAdapter(Context context, ArrayList<Activity> activityArrayList) {
        super();
        this.context = context;
        this.activityArrayList = activityArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.activity_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int i) {

        final Activity activity = activityArrayList.get(i);
        try {
            Date date = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a").parse(activity.getDate()); // DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
            // LocalDateTime dateTime = LocalDateTime.parse(newsNotice.getUpdatedate(), formatter);
            SimpleDateFormat newFormatter = new SimpleDateFormat("MMMM dd");
            String noticDate = newFormatter.format(date);
            holder.txtMonth.setText(noticDate);
            holder.txtDetail.setText(activity.getEvent());
            holder.txtDetail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (holder.txtDetail.getLineCount() > 2)
                        Utils.showDailog(context, activity.getEvent());
                }
            });
//            DetailTv.makeTextViewResizable(holder.txtDetail, 3, "show more...", true);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public int getItemCount() {
        return activityArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtMonth, txtDetail;

        public ViewHolder(View itemView) {
            super(itemView);
            txtMonth = (TextView) itemView.findViewById(R.id.txtMonth);
            txtDetail = (TextView) itemView.findViewById(R.id.txtDetail);
        }

    }


}
