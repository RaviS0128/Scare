package com.app.sanskaarcare.utils;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.app.sanskaarcare.R;
import com.app.sanskaarcare.model.User;

/**
 * Created by msahakyan on 22/10/15.
 */
public class ExpandableListDataSource {

    /**
     * Returns fake data of films
     *
     * @param context
     * @return
     */
    public static Map<String, List<String>> getData(Context context, User user) {
        //Map<String, List<String>> expandableListData = new HashMap<String, List<String>>();
        LinkedHashMap<String, List<String>> expandableListData = new LinkedHashMap<>();
        List<String> headerMenu = new ArrayList<>();
        List<String> academicMenu = new ArrayList<>();
        List<String> messageMenu = new ArrayList<>();
        List<String> messageMenuTeacher = new ArrayList<>();
        List<String> discussionMenu = new ArrayList<>();


        headerMenu = Arrays.asList(context.getResources().getStringArray(R.array.Header_menu));

        academicMenu = Arrays.asList(context.getResources().getStringArray(R.array.academicMenu));
        messageMenu = Arrays.asList(context.getResources().getStringArray(R.array.messageMenu));
        messageMenuTeacher = Arrays.asList(context.getResources().getStringArray(R.array.messageMenuTeacher));
        discussionMenu = Arrays.asList(context.getResources().getStringArray(R.array.discussionMenu));

        List<String> timeTable = new ArrayList<>();
        List<String> addMark = new ArrayList<>();
        List<String> teacherDiary = new ArrayList<>();
        List<String> dashboard = new ArrayList<>();

        expandableListData.put(headerMenu.get(0), dashboard);
        expandableListData.put(headerMenu.get(1), academicMenu);
        if (user.getRolename().equalsIgnoreCase("Parent") || user.getRolename().equalsIgnoreCase("Student"))
            expandableListData.put(headerMenu.get(2), messageMenu);
        else
            expandableListData.put(headerMenu.get(2), messageMenuTeacher);
        expandableListData.put(headerMenu.get(3), discussionMenu);

        if (user.getRolename().equalsIgnoreCase("Parent"))
            expandableListData.put(headerMenu.get(4), timeTable);

        //if (user.getRolename().equalsIgnoreCase("Student") user.getRolename().equalsIgnoreCase("Parent") || user.getRolename().equalsIgnoreCase("Student"))
            expandableListData.put(headerMenu.get(5), timeTable);

        if (user.getRolename().equalsIgnoreCase("Parent") || user.getRolename().equalsIgnoreCase("Student"))
            expandableListData.put(headerMenu.get(6), timeTable);

        if (user.getRolename().equalsIgnoreCase("Parent") || user.getRolename().equalsIgnoreCase("Student"))
            expandableListData.put(headerMenu.get(7), timeTable);

        expandableListData.put(headerMenu.get(8), timeTable);

        if (user.getRolename().equalsIgnoreCase("Teacher"))
            expandableListData.put(headerMenu.get(9), addMark);
        if (user.getRolename().equalsIgnoreCase("Teacher"))
            expandableListData.put(headerMenu.get(10), teacherDiary);
        if (user.getRolename().equalsIgnoreCase("Student") || user.getRolename().equalsIgnoreCase("Parent"))
            expandableListData.put(headerMenu.get(11), teacherDiary);
        if (user.getRolename().equalsIgnoreCase("Teacher"))
            expandableListData.put(headerMenu.get(12), teacherDiary);

        return expandableListData;
    }
}
