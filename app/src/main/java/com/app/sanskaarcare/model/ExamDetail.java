package com.app.sanskaarcare.model;

public class ExamDetail {

    private String studentid;
    private String rollno;
    private String classid;
    private String name;
    private String fname;
    private String mark;
    private String maxmarks;
    private String passmarks;
    private String ExamDate;

    public String getStudentid() {
        return studentid;
    }

    public void setStudentid(String studentid) {
        this.studentid = studentid;
    }

    public String getRollno() {
        return rollno;
    }

    public void setRollno(String rollno) {
        this.rollno = rollno;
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

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
    }

    public String getMark() {
        return mark;
    }

    public void setMark(String mark) {
        this.mark = mark;
    }

    public String getMaxmarks() {
        return maxmarks;
    }

    public void setMaxmarks(String maxmarks) {
        this.maxmarks = maxmarks;
    }

    public String getPassmarks() {
        return passmarks;
    }

    public void setPassmarks(String passmarks) {
        this.passmarks = passmarks;
    }

    public String getExamDate() {
        return ExamDate;
    }

    public void setExamDate(String examDate) {
        ExamDate = examDate;
    }

    @Override
    public String toString() {
        return "ExamDetail{" +
                "studentid='" + studentid + '\'' +
                ", rollno='" + rollno + '\'' +
                ", classid='" + classid + '\'' +
                ", name='" + name + '\'' +
                ", fname='" + fname + '\'' +
                ", mark='" + mark + '\'' +
                ", maxmarks='" + maxmarks + '\'' +
                ", passmarks='" + passmarks + '\'' +
                ", ExamDate='" + ExamDate + '\'' +
                '}';
    }
}
