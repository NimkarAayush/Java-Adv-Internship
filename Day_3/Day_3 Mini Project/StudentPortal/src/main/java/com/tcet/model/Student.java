package com.tcet.model;

public class Student {
    private String rollNo;
    private String name;
    private String email;
    private String department;
    private int sub1;
    private int sub2;
    private int sub3;
    private int total;
    private double percentage;
    private String grade;
    private boolean marksEntered;

    public Student() {
        this.marksEntered = false;
    }

    public Student(String rollNo, String name, String email, String department) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.department = department;
        this.marksEntered = false;
    }

    public void calculateResult(int sub1, int sub2, int sub3) {
        this.sub1 = sub1;
        this.sub2 = sub2;
        this.sub3 = sub3;
        this.total = sub1 + sub2 + sub3;
        this.percentage = Math.round((this.total / 3.0) * 100.0) / 100.0;
        this.marksEntered = true;

        if (sub1 < 40 || sub2 < 40 || sub3 < 40) {
            this.grade = "FAIL";
        } else if (this.percentage >= 75) {
            this.grade = "DISTINCTION";
        } else if (this.percentage >= 60) {
            this.grade = "FIRST CLASS";
        } else {
            this.grade = "PASS";
        }
    }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public int getSub1() { return sub1; }
    public int getSub2() { return sub2; }
    public int getSub3() { return sub3; }
    public int getTotal() { return total; }
    public double getPercentage() { return percentage; }
    public String getGrade() { return grade; }
    public boolean isMarksEntered() { return marksEntered; }
}
