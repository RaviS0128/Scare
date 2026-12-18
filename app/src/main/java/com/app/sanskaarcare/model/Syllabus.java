package com.app.sanskaarcare.model;

/**
 * Created by Aditya Sharma on 13/5/18.
 */

public class Syllabus {

    private String subjectname;
    private String classname;
    private Integer yrid;
    private Integer classid;
    private Integer subjectid;
    private Integer syllabusid;
    private String syllabustxt;

    public String getSubjectname() {
        return subjectname;
    }

    public void setSubjectname(String subjectname) {
        this.subjectname = subjectname;
    }

    public String getClassname() {
        return classname;
    }

    public void setClassname(String classname) {
        this.classname = classname;
    }

    public Integer getYrid() {
        return yrid;
    }

    public void setYrid(Integer yrid) {
        this.yrid = yrid;
    }

    public Integer getClassid() {
        return classid;
    }

    public void setClassid(Integer classid) {
        this.classid = classid;
    }

    public Integer getSubjectid() {
        return subjectid;
    }

    public void setSubjectid(Integer subjectid) {
        this.subjectid = subjectid;
    }

    public Integer getSyllabusid() {
        return syllabusid;
    }

    public void setSyllabusid(Integer syllabusid) {
        this.syllabusid = syllabusid;
    }

    public String getSyllabustxt() {
        return syllabustxt;
    }

    public void setSyllabustxt(String syllabustxt) {
        this.syllabustxt = syllabustxt;
    }
}
