package com.app.sanskaarcare.model;

import java.util.ArrayList;
import java.util.List;

public class StudentInfo {

    private String name;
    private String admissionno;
    private String fathername;
    private String mothername;
    private String dateofbirth;
    private String dateofadminssion;
    private String contactno;
    private String classname;
    private String address;
    private String profilepic;
    private String username;
    private String yrid;
    private String userid;
    private String classid;
    private ArrayList<NewsNotice> newsnotice = new ArrayList<>();
    private ArrayList<Teacherbirthday> teacherbirthday = new ArrayList<>();
    private ArrayList<Studentbirthday> studentbirthday = new ArrayList<>();

    public ArrayList<Teacherbirthday> getTeacherbirthday() {
        return teacherbirthday;
    }

    public void setTeacherbirthday(ArrayList<Teacherbirthday> teacherbirthday) {
        this.teacherbirthday = teacherbirthday;
    }

    public ArrayList<Studentbirthday> getStudentbirthday() {
        return studentbirthday;
    }

    public void setStudentbirthday(ArrayList<Studentbirthday> studentbirthday) {
        this.studentbirthday = studentbirthday;
    }

    public String getClassid() {
        return classid;
    }

    public void setClassid(String classid) {
        this.classid = classid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAdmissionno() {
        return admissionno;
    }

    public void setAdmissionno(String admissionno) {
        this.admissionno = admissionno;
    }

    public String getFathername() {
        return fathername;
    }

    public void setFathername(String fathername) {
        this.fathername = fathername;
    }

    public String getMothername() {
        return mothername;
    }

    public void setMothername(String mothername) {
        this.mothername = mothername;
    }

    public String getDateofbirth() {
        return dateofbirth;
    }

    public void setDateofbirth(String dateofbirth) {
        this.dateofbirth = dateofbirth;
    }

    public String getDateofadminssion() {
        return dateofadminssion;
    }

    public void setDateofadminssion(String dateofadminssion) {
        this.dateofadminssion = dateofadminssion;
    }

    public String getContactno() {
        return contactno;
    }

    public void setContactno(String contactno) {
        this.contactno = contactno;
    }

    public String getClassname() {
        return classname;
    }

    public void setClassname(String classname) {
        this.classname = classname;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getProfilepic() {
        return profilepic;
    }

    public void setProfilepic(String profilepic) {
        this.profilepic = profilepic;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getYrid() {
        return yrid;
    }

    public void setYrid(String yrid) {
        this.yrid = yrid;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public ArrayList<NewsNotice> getNewsnotice() {
        return newsnotice;
    }

    public void setNewsnotice(ArrayList<NewsNotice> newsnotice) {
        this.newsnotice = newsnotice;
    }
}
