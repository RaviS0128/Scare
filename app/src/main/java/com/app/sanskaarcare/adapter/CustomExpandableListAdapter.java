package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;
import java.util.Map;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.User;

public class CustomExpandableListAdapter extends BaseExpandableListAdapter {

    private Context mContext;
    private List<String> mExpandableListTitle;
    private Map<String, List<String>> mExpandableListDetail;
    private LayoutInflater mLayoutInflater;
    User user;

    public CustomExpandableListAdapter(Context context, List<String> expandableListTitle,
                                       Map<String, List<String>> expandableListDetail,User user) {
        mContext = context;
        mExpandableListTitle = expandableListTitle;
        mExpandableListDetail = expandableListDetail;
        this.user=user;
        mLayoutInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public Object getChild(int listPosition, int expandedListPosition) {
        return mExpandableListDetail.get(mExpandableListTitle.get(listPosition))
            .get(expandedListPosition);
    }

    @Override
    public long getChildId(int listPosition, int expandedListPosition) {
        return expandedListPosition;
    }

    @Override
    public View getChildView(int listPosition, final int expandedListPosition,
                             boolean isLastChild, View convertView, ViewGroup parent) {
        final String expandedListText = (String) getChild(listPosition, expandedListPosition);
        if (convertView == null) {
            convertView = mLayoutInflater.inflate(R.layout.list_item, null);
        }
        TextView expandedListTextView = (TextView) convertView
            .findViewById(R.id.expandedListItem);
        expandedListTextView.setText("-"+expandedListText);
        return convertView;
    }

    @Override
    public int getChildrenCount(int listPosition) {
        return mExpandableListDetail.get(mExpandableListTitle.get(listPosition))
            .size();
    }

    @Override
    public Object getGroup(int listPosition) {
        return mExpandableListTitle.get(listPosition);
    }

    @Override
    public int getGroupCount() {
        return mExpandableListTitle.size();
    }

    @Override
    public long getGroupId(int listPosition) {
        return listPosition;
    }

    @Override
    public View getGroupView(int listPosition, boolean isExpanded,
                             View convertView, ViewGroup parent) {
        String listTitle = (String) getGroup(listPosition);
        if (convertView == null) {
            convertView = mLayoutInflater.inflate(R.layout.list_group, null);
        }
        TextView listTitleTextView = (TextView) convertView
            .findViewById(R.id.listTitle);
        final ImageView imgGroup = (ImageView) convertView.findViewById(R.id.imgGroup);

        listTitleTextView.setTypeface(null, Typeface.BOLD);


        listTitleTextView.setText(listTitle);

        if(listTitle.equalsIgnoreCase("ACADEMIC")){
            imgGroup.setImageResource(R.drawable.academic_icon);
        }else if(listTitle.equalsIgnoreCase("MESSAGE")){
            imgGroup.setImageResource(R.drawable.message_icon);
        }else if(listTitle.equalsIgnoreCase("DISCUSSION")){
            imgGroup.setImageResource(R.drawable.discussion_icon);
        }else if(listTitle.equalsIgnoreCase("ADD MARK")){
            imgGroup.setImageResource(R.drawable.add_mark_icon);
        }else if(listTitle.equalsIgnoreCase("TIME TABLE")){
            imgGroup.setImageResource(R.drawable.timetable_icon);
        }else if(listTitle.equalsIgnoreCase("TEACHER DIARY")){
            imgGroup.setImageResource(R.drawable.teacher_icon);
        }



       /* if(listTitle.equalsIgnoreCase("LEAVE APPLICATION")
                && !user.getRolename().equalsIgnoreCase("Parent")){
            listTitleTextView.setVisibility(View.GONE);
        }
        else if(listTitle.equalsIgnoreCase("CLASS TESTS")
                && !user.getRolename().equalsIgnoreCase("Student")){
            listTitleTextView.setVisibility(View.GONE);
        }
        else if(listTitle.equalsIgnoreCase("BUS ROUTE")
                && !user.getRolename().equalsIgnoreCase("Student")){
            listTitleTextView.setVisibility(View.GONE);
        }
        else if(listTitle.equalsIgnoreCase("ADD MARK")
                && !user.getRolename().equalsIgnoreCase("Parent")){
            listTitleTextView.setVisibility(View.GONE);
        }
        else if(listTitle.equalsIgnoreCase("TEACHER DIARY")
                && !user.getRolename().equalsIgnoreCase("Parent")){
            listTitleTextView.setVisibility(View.GONE);
        }
        else {
            listTitleTextView.setVisibility(View.VISIBLE);
            listTitleTextView.setText(listTitle);
        }*/
        return convertView;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public boolean isChildSelectable(int listPosition, int expandedListPosition) {
        return true;
    }
}
