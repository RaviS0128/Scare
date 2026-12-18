package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Answer;
import com.app.sanskaarcare.utils.Utils;

public class AnswerAdapter extends RecyclerView.Adapter<AnswerAdapter.ViewHolder> {

    ArrayList<Answer> answerArrayList;
    Context context;

    public AnswerAdapter(Context context, ArrayList<Answer> answerArrayList) {
        super();
        this.context = context;
        this.answerArrayList = answerArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.answer_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int i) {

        final Answer answer = answerArrayList.get(i);
        try {
            /*Date date = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a").parse(answer.getAnswerdate()); // DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");
            // LocalDateTime dateTime = LocalDateTime.parse(newsNotice.getUpdatedate(), formatter);
            SimpleDateFormat newFormatter = new SimpleDateFormat("dd MMMM");
            String noticDate = newFormatter.format(date);
            Log.e("Day of date ====", noticDate + "");*/
            holder.txtDate.setText(answer.getAnswerdate());
            holder.txtAnsBy.setText(answer.getName());
            holder.txtAns.setText(Html.fromHtml(answer.getAnswer()));
            holder.txtAns.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(holder.txtAns.getLineCount()>2)
                        Utils.showDailog(context,answer.getAnswer());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    @Override
    public int getItemCount() {
        return answerArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtAnsBy, txtAns, txtDate;

        public ViewHolder(View itemView) {
            super(itemView);

            txtDate = (TextView) itemView.findViewById(R.id.txtDate);
            txtAns = (TextView) itemView.findViewById(R.id.txtAns);
            txtAnsBy = (TextView) itemView.findViewById(R.id.txtAnsBy);
        }


    }

}
