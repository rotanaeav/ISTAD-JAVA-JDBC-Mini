package co.istad.dao;

import co.istad.model.Enrollment;
import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public interface EnrollmentDao {

    void enrollStudent(Enrollment enrollment) throws SQLException;

    void payEnrollment(int enrollmentId, PaymentMethod paymentMethod) throws SQLException;

    List<Enrollment> searchEnrollments(
            Integer courseId,
            String studentName,
            PaymentStatus paymentStatus
            , Integer size, Integer page
    ) throws SQLException;

    Enrollment getEnrollmentById(int enrollmentId) throws SQLException;
    List<Enrollment> getEnrollments(int page, int size) throws SQLException;
    void updateEnrollment(Enrollment enrollment) throws SQLException;
    void deleteEnrollment(int enrollmentId) throws SQLException;
    int expirePendingEnrollments(Date expDate) throws SQLException;

}
