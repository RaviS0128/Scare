package com.app.sanskaarcare.model;

public class User {

    private String syllabusid;
    private String isrole;
    private String username;
    private String name;
    private String className;
    private String classid;
    private int yrid;
    private String userid;
    private String userpwd;
    private int rowno;
    private String subjectid;
    private String termid;
    private String teacherid;
    private String assignid;
    private String devicetoken;


    public String getDevicetoken() {
        return devicetoken;
    }

    public void setDevicetoken(String devicetoken) {
        this.devicetoken = devicetoken;
    }

    public String getAssignid() {
        return assignid;
    }

    public void setAssignid(String assignid) {
        this.assignid = assignid;
    }

    private int monthint;
    private String studentid;

    public String getSyllabusid() {
        return syllabusid;
    }

    public void setSyllabusid(String syllabusid) {
        this.syllabusid = syllabusid;
    }

    public int getMonthint() {
        return monthint;
    }

    public void setMonthint(int monthint) {
        this.monthint = monthint;
    }

    public String getStudentid() {
        return studentid;
    }

    public void setStudentid(String studentid) {
        this.studentid = studentid;
    }

    public String getSubjectid() {
        return subjectid;
    }

    public void setSubjectid(String subjectid) {
        this.subjectid = subjectid;
    }

    public String getTermid() {
        return termid;
    }

    public void setTermid(String termid) {
        this.termid = termid;
    }

    public String getTeacherid() {
        return teacherid;
    }

    public void setTeacherid(String teacherid) {
        this.teacherid = teacherid;
    }

    public int getRowno() {
        return rowno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public void setRowno(int rowno) {
        this.rowno = rowno;
    }

    public String getUserpwd() {
        return userpwd;
    }

    public void setUserpwd(String userpwd) {
        this.userpwd = userpwd;
    }

    public String getClassid() {
        return classid;
    }

    public void setClassid(String classid) {
        this.classid = classid;
    }

    public int getYrid() {
        return yrid;
    }

    public void setYrid(int yrid) {
        this.yrid = yrid;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRolename() {
        return rolename;
    }

    public void setRolename(String rolename) {
        this.rolename = rolename;
    }

    public String getIslockedout() {
        return islockedout;
    }

    public void setIslockedout(String islockedout) {
        this.islockedout = islockedout;
    }

    public String getIsapproved() {
        return isapproved;
    }

    public void setIsapproved(String isapproved) {
        this.isapproved = isapproved;
    }

    private String password;
    private String rolename;
    private String role;
    private String islockedout;
    private String isapproved;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIsrole() {
        return isrole;
    }

    public void setIsrole(String isrole) {
        this.isrole = isrole;
    }
}
