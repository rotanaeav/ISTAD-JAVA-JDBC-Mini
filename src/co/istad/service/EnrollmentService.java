package co.istad.service;


import co.istad.model.Enrollment;
import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;

import java.sql.SQLException;
import java.util.List;

public interface EnrollmentService {

    void enrollStudent(Enrollment enrollment) throws SQLException;

    void payEnrollment(int enrollmentId, PaymentMethod paymentMethod) throws SQLException;

    List<Enrollment> searchEnrollments(
            Integer courseId,
            String studentName,
            PaymentStatus payStatus,
            Integer size, Integer page
    ) throws SQLException;

    Enrollment findEnrollmentById(int enrollmentId) throws SQLException;
    List<Enrollment> listEnrollments(int page, int size);

    void updateEnrollment(Enrollment enrollment) throws SQLException;
    void deleteEnrollment(int enrollmentId) throws SQLException;

    int expirePendingEnrollments(int months) throws SQLException;
}
