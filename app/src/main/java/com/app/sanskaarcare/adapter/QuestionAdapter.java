package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Question;
import com.app.sanskaarcare.utils.Utils;

public class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.ViewHolder> {

    ArrayList<Question> questionArrayList;
    Context context;
    OnItemClickListener clickListener;

    public QuestionAdapter(Context context, ArrayList<Question> questionArrayList, OnItemClickListener clickListener) {
        super();
        this.context = context;
        this.questionArrayList = questionArrayList;
        this.clickListener = clickListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.allquestion_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int i) {

        final Question question = questionArrayList.get(i);
        try {
           /* Date date = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a").parse(circular.getDate()); // DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
            // LocalDateTime dateTime = LocalDateTime.parse(newsNotice.getUpdatedate(), formatter);
            SimpleDateFormat newFormatter = new SimpleDateFormat("dd MMMM");
            String noticDate = newFormatter.format(date);
            SimpleDateFormat simpleDateformat = new SimpleDateFormat("EEEE"); // the day of the week spelled out completely
            String dayOfWeek = simpleDateformat.format(date);
            System.out.println(simpleDateformat.format(date));
            Log.e("Day of date ====", dayOfWeek + "");*/
            holder.txtDate.setText(question.getAskingdate());
            holder.txtQuesBy.setText(question.getName());
            holder.txtQue.setText(Html.fromHtml(question.getQuestions()));
            /*holder.txtQue.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (holder.txtQue.getLineCount()>2)
                        Utils.showDailog(context,Html.fromHtml(question.getQuestions()).toString());
                }
            });*/
            holder.layout_item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clickListener.onItemClick(question);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    @Override
    public int getItemCount() {
        return questionArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtDate, txtQuesBy, txtQue;
        public LinearLayout layout_item;

        public ViewHolder(View itemView) {
            super(itemView);

            txtDate = (TextView) itemView.findViewById(R.id.txtDate);
            txtQuesBy = (TextView) itemView.findViewById(R.id.txtQuesBy);
            txtQue = (TextView) itemView.findViewById(R.id.txtQue);
            layout_item = (LinearLayout) itemView.findViewById(R.id.layout_item);

        }


    }

    public interface OnItemClickListener {
        void onItemClick(Question item);
    }

}
