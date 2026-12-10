package com.college.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(
    name = "registrations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"})
)
public class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "registration_date", insertable = false, updatable = false)
    private Timestamp registrationDate;

    public Registration() {}

    public Registration(Student student, Course course) {
        this.student = student;
        this.course = course;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public Timestamp getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(Timestamp registrationDate) { this.registrationDate = registrationDate; }

    // Convenience getters so existing JSP EL expressions (${r.courseName}, etc.) continue working seamlessly
    @Transient
    public String getStudentName() { return student != null ? student.getName() : ""; }

    @Transient
    public String getStudentEmail() { return student != null ? student.getEmail() : ""; }

    @Transient
    public String getCourseName() { return course != null ? course.getName() : ""; }

    @Transient
    public String getInstructor() { return course != null ? course.getInstructor() : ""; }

    @Transient
    public String getDuration() { return course != null ? course.getDuration() : ""; }
}