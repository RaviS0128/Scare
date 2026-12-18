package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.NewsNotice;
import com.app.sanskaarcare.utils.Utils;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {

    ArrayList<NewsNotice> newsNotices;
    Context context;

    public NewsAdapter(Context context, ArrayList<NewsNotice> newsNotices) {
        super();
        this.context = context;
        this.newsNotices = newsNotices;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.item_event, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, int i) {
        final NewsNotice newsNotice = newsNotices.get(i);
        try {
            Date date = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a").parse(newsNotice.getUpdatedate()); // DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
            // LocalDateTime dateTime = LocalDateTime.parse(newsNotice.getUpdatedate(), formatter);
            SimpleDateFormat newFormatter = new SimpleDateFormat("dd MMM");
            String noticDate = newFormatter.format(date);
            Log.e("News Date === ", noticDate + "");
            viewHolder.monthTv.setText(noticDate);
            viewHolder.tvDetail.setText(Html.fromHtml(newsNotice.getNallnotice().trim()));
            viewHolder.tvDetail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (viewHolder.tvDetail.getLineCount() > 2)
                        Utils.showDailog(context, Html.fromHtml(newsNotice.getNallnotice().trim()).toString());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return newsNotices.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView monthTv;
        private TextView tvDetail;

        public ViewHolder(View itemView) {
            super(itemView);
            monthTv = (TextView) itemView.findViewById(R.id.monthTv);
            tvDetail = (TextView) itemView.findViewById(R.id.tvDetail);
        }

    }

}
