package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Member;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    ArrayList<Member> memberArrayList;
    Context context;

    public MemberAdapter(Context context, ArrayList<Member> circularArrayList) {
        super();
        this.context = context;
        this.memberArrayList = circularArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.member_item, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int i) {

        final int pos = i;
        try {
            holder.txtName.setText(memberArrayList.get(i).getName());
            holder.txtAddress.setText(Html.fromHtml(memberArrayList.get(i).getAddress()));
            holder.checkBox.setChecked(memberArrayList.get(i).isSelected());

            holder.checkBox.setTag(memberArrayList.get(i));

            holder.checkBox.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    CheckBox cb = (CheckBox) v;
                    Member contact = (Member) cb.getTag();

                    contact.setSelected(cb.isChecked());
                    memberArrayList.get(pos).setSelected(cb.isChecked());


                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    @Override
    public int getItemCount() {
        return memberArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView txtName, txtAddress;
        public CheckBox checkBox;

        public ViewHolder(View itemView) {
            super(itemView);

            txtName = (TextView) itemView.findViewById(R.id.txtName);
            txtAddress = (TextView) itemView.findViewById(R.id.txtAddress);
            checkBox = (CheckBox) itemView.findViewById(R.id.checkBox);
        }


    }

    // method to access in activity after updating selection
    public List<Member> getMemberList() {
        return memberArrayList;
    }

}
