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
import com.app.sanskaarcare.model.Thought;
import com.app.sanskaarcare.utils.Utils;

public class ThoughtAdapter extends RecyclerView.Adapter<ThoughtAdapter.ViewHolder> {

    ArrayList<Thought> thoughts;
    Context context;

    public ThoughtAdapter(Context context, ArrayList<Thought> thoughtsList) {
        super();
        this.context = context;
        this.thoughts = thoughtsList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.thought_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);


        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, int i) {
        final Thought thought = thoughts.get(i);
        viewHolder.thoughtTv.setText("" + Html.fromHtml(thoughts.get(i).getThoughttxt()));
        viewHolder.thoughtTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (viewHolder.thoughtTv.getLineCount() > 2)
                    Utils.showDailog(context, Html.fromHtml(thought.getThoughttxt()).toString());
            }
        });
    }

    @Override
    public int getItemCount() {
        return thoughts.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {

        public ImageView imgThumbnail;
        public TextView thoughtTv;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            thoughtTv = itemView.findViewById(R.id.thoughtTv);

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

    public void refreshList(ArrayList<Thought> data) {
        this.thoughts = data;
        notifyDataSetChanged();
    }

}
