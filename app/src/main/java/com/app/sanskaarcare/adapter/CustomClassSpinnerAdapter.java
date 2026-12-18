package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.ClassId;
import com.app.sanskaarcare.model.Term;

public class CustomClassSpinnerAdapter extends BaseAdapter {

    Context context;
    ArrayList<ClassId> classIds;
    LayoutInflater inflter;

    public CustomClassSpinnerAdapter(Context applicationContext, ArrayList<ClassId> classIds) {
        this.context = applicationContext;
        this.classIds = classIds;
        inflter = (LayoutInflater.from(applicationContext));
    }

    @Override
    public int getCount() {
        return classIds.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflter.inflate(R.layout.custom_spinner_items, null);
        TextView names = (TextView) view.findViewById(R.id.textView);
        names.setText(classIds.get(i).getClassname());
        return view;
    }

}