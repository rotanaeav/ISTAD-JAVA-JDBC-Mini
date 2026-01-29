package co.istad.service;

import co.istad.dao.*;
import co.istad.model.Course;
import co.istad.model.Enrollment;
import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EnrollmentServiceImpl implements EnrollmentService{
    private final EnrollmentDao enrollmentDao = new EnrollmentDaoImpl();
    private final CourseDao courseDao = new CourseDaoImpl();

    @Override
    public void enrollStudent(Enrollment enrollment) throws SQLException {
        if (enrollment.getCourseId() == null) {
            throw new IllegalArgumentException("Course not found or deleted");
        }
        Course course = courseDao.getCourseById(enrollment.getCourseId());
        if (course == null || Boolean.TRUE.equals(course.getIsDeleted())) {
            throw new IllegalArgumentException("Course not found or deleted");
        }

        // new enrollment is always Pending
        enrollment.setPaymentStatus(PaymentStatus.valueOf("Pending"));
        enrollment.setPaymentMethod(null);

        enrollmentDao.enrollStudent(enrollment);
    }

    @Override
    public void payEnrollment(int enrollmentId,PaymentMethod paymentMethod) throws SQLException {

//        // rule validation of payment method
//        if (!paymentMethod.equals("KHQR")
//                && !paymentMethod.equals("Cash")
//                && !paymentMethod.equals("Card")) {
//            throw new IllegalArgumentException("Invalid payment method");
//        }

        Enrollment enrollment = enrollmentDao.getEnrollmentById(enrollmentId);

        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment not found");
        }
        enrollmentDao.payEnrollment(enrollmentId, paymentMethod);
    }

    @Override
    public List<Enrollment> searchEnrollments(
            Integer courseId,
            String studentName,
            PaymentStatus payStatus,
            Integer size,
            Integer page
    ) throws SQLException {

        return enrollmentDao.searchEnrollments(courseId, studentName, payStatus,size,page);
    }

    @Override
    public Enrollment findEnrollmentById(int enrollmentId) throws SQLException {
        return enrollmentDao.getEnrollmentById(enrollmentId);
    }

    @Override
    public List<Enrollment> listEnrollments(int page, int size) {
        try {
            return enrollmentDao.getEnrollments(page, size);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load enrollments");
        }
    }

    @Override
    public void updateEnrollment(Enrollment enrollment) throws SQLException {
        enrollmentDao.updateEnrollment(enrollment);
    }

    @Override
    public void deleteEnrollment(int enrollmentId) throws SQLException {
        enrollmentDao.deleteEnrollment(enrollmentId);
    }

    @Override
    public int expirePendingEnrollments(int months) throws SQLException {
        LocalDate cutoff = LocalDate.now().minusMonths(months);
        return enrollmentDao.expirePendingEnrollments(Date.valueOf(cutoff));
    }

}
