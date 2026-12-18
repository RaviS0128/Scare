package com.app.sanskaarcare.adapter;

import android.content.Context;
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
import com.app.sanskaarcare.model.Circular;
import com.app.sanskaarcare.utils.Utils;

public class CircularAdapter extends RecyclerView.Adapter<CircularAdapter.ViewHolder> {

    ArrayList<Circular> circularArrayList;
    Context context;

    public CircularAdapter(Context context, ArrayList<Circular> circularArrayList) {
        super();
        this.context = context;
        this.circularArrayList = circularArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.circular_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int i) {

        final Circular circular = circularArrayList.get(i);
        try {
            Date date = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a").parse(circular.getDate()); // DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
            // LocalDateTime dateTime = LocalDateTime.parse(newsNotice.getUpdatedate(), formatter);
            SimpleDateFormat newFormatter = new SimpleDateFormat("dd MMMM");
            String noticDate = newFormatter.format(date);
            SimpleDateFormat simpleDateformat = new SimpleDateFormat("EEEE"); // the day of the week spelled out completely
            String dayOfWeek = simpleDateformat.format(date);
            System.out.println(simpleDateformat.format(date));
            Log.e("Day of date ====",dayOfWeek+"");
            holder.monthTv.setText(noticDate);
            holder.txtDay.setText(dayOfWeek);
            holder.txtDetail.setText(Html.fromHtml(circular.getMessage()));
            holder.txtDetail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(holder.txtDetail.getLineCount()>2)
                        Utils.showDailog(context,Html.fromHtml(circular.getMessage()).toString());
                }
            });
            //DetailTv.makeTextViewResizable(holder.txtDetail,3,"show more...",true);
        }catch (Exception e){
            e.printStackTrace();
        }


    }

    @Override
    public int getItemCount() {
        return circularArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder  {

        public TextView monthTv,txtDetail,txtDay;

        public ViewHolder(View itemView) {
            super(itemView);

            monthTv = (TextView) itemView.findViewById(R.id.monthTv);
            txtDetail = (TextView) itemView.findViewById(R.id.txtDetail);
            txtDay = (TextView) itemView.findViewById(R.id.txtDay);
        }


    }

}
