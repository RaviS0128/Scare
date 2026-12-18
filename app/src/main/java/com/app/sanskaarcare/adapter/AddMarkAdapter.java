package com.app.sanskaarcare.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.interfaces.ItemClickListener;
import com.app.sanskaarcare.model.ExamDetail;
import com.app.sanskaarcare.model.Syllabus;
import com.app.sanskaarcare.utils.Utils;

public class AddMarkAdapter extends RecyclerView.Adapter<AddMarkAdapter.ViewHolder> {

    public static ArrayList<ExamDetail> examDetailArrayList = new ArrayList<>();
    public  Context context;
    public  ArrayList<ExamDetail> mainList = new ArrayList<>();
//    private final OnItemClickListener mListener;

    public AddMarkAdapter(Context context, ArrayList<ExamDetail> examDetailArrayList) {
        super();
        this.context = context;
       // examDetailArrayList.clear();
        this.examDetailArrayList = examDetailArrayList;
        mainList = examDetailArrayList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.add_mark_row, viewGroup, false);
        ViewHolder viewHolder = new ViewHolder(v);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, final int i) {
        viewHolder.stuName.setText("" + Html.fromHtml(mainList.get(i).getName()));
        viewHolder.className.setText("Roll No. :- "+mainList.get(i).getRollno());
        viewHolder.txtMaxmark.setText(mainList.get(i).getMaxmarks());
        viewHolder.edtAddExam.setText(mainList.get(i).getMark());
//        viewHolder.bind(examDetailArrayList.get(i),mListener);

        viewHolder.edtAddExam.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i0, int i1, int i2) {
                if(viewHolder.edtAddExam.getText().toString().length()>0){
                    int marks = Integer.parseInt(viewHolder.edtAddExam.getText().toString());
                    int maxMarks = Integer.parseInt(viewHolder.txtMaxmark.getText().toString());
                    if(marks<=maxMarks){
                        mainList.get(i).setMark(viewHolder.edtAddExam.getText().toString());
                        examDetailArrayList.get(i).setMark(viewHolder.edtAddExam.getText().toString());
                    }else{
                        viewHolder.edtAddExam.setText(mainList.get(i).getMark());
                        examDetailArrayList.get(i).setMark(mainList.get(i).getMark());
                        mainList.get(i).setMark(mainList.get(i).getMark());
                        Utils.showToast(context,"Marks should not be greater than "+maxMarks);
                    }
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    @Override
    public int getItemCount() {
        return mainList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public TextView stuName;
        public TextView className,txtMaxmark;
        public EditText edtAddExam;
        private ItemClickListener clickListener;

        public ViewHolder(View itemView) {
            super(itemView);
            stuName = (TextView) itemView.findViewById(R.id.stuName);
            className = (TextView) itemView.findViewById(R.id.className);
            txtMaxmark = (TextView) itemView.findViewById(R.id.txtMaxmark);
            edtAddExam = (EditText) itemView.findViewById(R.id.edtAddExam);


        }

        public void bind(final ExamDetail item, final OnItemClickListener listener) {
            /*imgAction.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(item);
                }
            });*/
        }
    }

    public interface OnItemClickListener {
        void onItemClick(ExamDetail item);
    }

}
