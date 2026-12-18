package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.os.Build;
import android.support.annotation.RequiresApi;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Inbox;
import com.app.sanskaarcare.utils.Utils;

public class InboxAdapter extends RecyclerView.Adapter<InboxAdapter.ViewHolder> {

    ArrayList<Inbox> inboxes;
    Context context;

    public InboxAdapter(Context context, ArrayList<Inbox> inboxes) {
        super();
        this.context = context;
        this.inboxes = inboxes;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.inbox_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, int i) {
        try {
            final Inbox inbox = inboxes.get(i);
            viewHolder.txtName.setText(inboxes.get(i).getFromname());
            viewHolder.txtDate.setText(inboxes.get(i).getDate1());
            viewHolder.txtSub.setText(inboxes.get(i).getSubject());
            viewHolder.txtText.setText(Html.fromHtml(inboxes.get(i).getBody()));
            viewHolder.card_view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(viewHolder.txtText.getLineCount()>2)
                        Utils.showDailog(context,Html.fromHtml(inbox.getBody()).toString());
                }
            });
           // ResizableCustomView.doResizeTextView(viewHolder.txtText,3,"show more...",true);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return inboxes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder  {

        public TextView txtName,txtDate,txtSub,txtText;
        public LinearLayout card_view;
        public ViewHolder(View itemView) {
            super(itemView);
            txtName = (TextView) itemView.findViewById(R.id.txtName);
            txtDate = (TextView) itemView.findViewById(R.id.txtDate);
            txtSub = (TextView) itemView.findViewById(R.id.txtSub);
            txtText = (TextView) itemView.findViewById(R.id.txtText);
            card_view = (LinearLayout)itemView.findViewById(R.id.card_view);
        }

    }

}
