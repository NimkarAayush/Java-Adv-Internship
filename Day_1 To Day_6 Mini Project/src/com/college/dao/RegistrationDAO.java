package com.college.dao;

import com.college.model.Course;
import com.college.model.Registration;
import com.college.model.Student;
import com.college.util.HibernateUtil;
import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;

public class RegistrationDAO {

    public String registerCourse(int studentId, int courseId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // 1. Check duplicate registration via HQL
            Query<Long> dupQuery = session.createQuery(
                "SELECT COUNT(r.id) FROM Registration r WHERE r.student.id = :sid AND r.course.id = :cid",
                Long.class);
            dupQuery.setParameter("sid", studentId);
            dupQuery.setParameter("cid", courseId);
            Long existing = dupQuery.uniqueResult();
            if (existing != null && existing > 0) {
                tx.rollback();
                return "ALREADY_REGISTERED";
            }

            // 2. Lock Course entity row to prevent concurrent overbooking
            Course course = session.find(Course.class, courseId, LockModeType.PESSIMISTIC_WRITE);
            if (course == null) {
                tx.rollback();
                return "COURSE_NOT_FOUND";
            }
            if (course.getAvailableSeats() <= 0) {
                tx.rollback();
                return "NO_SEATS";
            }

            Student student = session.get(Student.class, studentId);

            // 3. Decrement seat & persist Registration atomically
            course.setAvailableSeats(course.getAvailableSeats() - 1);
            session.merge(course);

            Registration registration = new Registration(student, course);
            session.persist(registration);

            tx.commit();
            return "SUCCESS";

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return "ERROR";
        }
    }

    // HQL Query 2: Fetch all courses registered by a particular student
    public List<Registration> getCoursesByStudentId(int studentId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Registration> query = session.createQuery(
                "FROM Registration r WHERE r.student.id = :studentId ORDER BY r.registrationDate DESC",
                Registration.class);
            query.setParameter("studentId", studentId);
            return query.list();
        }
    }

    public List<Registration> getAllRegistrations() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Registration r ORDER BY r.registrationDate DESC", Registration.class).list();
        }
    }
}