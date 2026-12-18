package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.Religion;
import com.app.sanskaarcare.model.Term;

public class CustomReligionSpinnerAdapter extends BaseAdapter {

    Context context;
    ArrayList<Religion> termIdList;
    LayoutInflater inflter;

    public CustomReligionSpinnerAdapter(Context applicationContext, ArrayList<Religion> termIdList) {
        this.context = applicationContext;
        this.termIdList = termIdList;
        inflter = (LayoutInflater.from(applicationContext));
    }

    @Override
    public int getCount() {
        return termIdList.size();
    }

    @Override
    public Object getItem(int i) {
        return termIdList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflter.inflate(R.layout.custom_spinner_items, null);
        Log.e("pos term",i+"");
        TextView names = (TextView) view.findViewById(R.id.textView);
        names.setText(termIdList.get(i).getReligion());
        return view;
    }

}