package co.istad.dao;

import co.istad.config.DBConn;
import co.istad.model.Enrollment;
import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;
import co.istad.utils.SetNullableDaoUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDaoImpl implements EnrollmentDao {

    @Override
    public void enrollStudent(Enrollment enrollment) throws SQLException {

        String sql = """
            INSERT INTO enrollments
            (course_id, student_name, email)
            VALUES (?, ?, ?)
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enrollment.getCourseId());
            ps.setString(2, enrollment.getStudentName());
            ps.setString(3, enrollment.getEmail());
            ps.executeUpdate();
        }
    }

    @Override
    public void payEnrollment(int enrollmentId,PaymentMethod paymentMethod) throws SQLException {


        String sql = """
            UPDATE enrollments
            SET payment_status = 'Paid',
                payment_method = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE enrollment_id = ?
              AND payment_status <> 'Paid'
              AND is_deleted = FALSE
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(paymentMethod));
            ps.setInt(2, enrollmentId);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Enrollment not found or already paid");
            }
        }
    }

    @Override
    public List<Enrollment> searchEnrollments(
            Integer courseId,
            String studentName,
            PaymentStatus paymentStatus,
            Integer page,
            Integer size
    ) throws SQLException {

        if (page < 1) page = 1;
        if (size < 1) size = 5;

        int offset = (page - 1) * size;

        String sql = """
        SELECT e.*, c.course_name
        FROM enrollments e
        JOIN courses c ON e.course_id = c.course_id
        WHERE e.is_deleted = FALSE
          AND (? IS NULL OR e.course_id = ?)
          AND (? IS NULL OR LOWER(e.student_name) LIKE LOWER(?))
          AND (? IS NULL OR e.payment_status = ?)
        ORDER BY e.enrollment_id
        LIMIT ? OFFSET ?
    """;

        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // courseId filter
            SetNullableDaoUtils.setNullable(ps, 1, courseId, Types.INTEGER);
            SetNullableDaoUtils.setNullable(ps, 2, courseId, Types.INTEGER);

            // studentName filter
            SetNullableDaoUtils.setNullable(ps, 3, studentName, Types.VARCHAR);
            SetNullableDaoUtils.setNullable(
                    ps,
                    4,
                    studentName == null ? null : "%" + studentName + "%",
                    Types.VARCHAR
            );

            // paymentStatus filter
            String status = paymentStatus == null ? null : paymentStatus.name();
            SetNullableDaoUtils.setNullable(ps, 5, status, Types.VARCHAR);
            SetNullableDaoUtils.setNullable(ps, 6, status, Types.VARCHAR);

            // pagination
            ps.setInt(7, size);    // LIMIT
            ps.setInt(8, offset);  // OFFSET

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Enrollment e = new Enrollment();
                e.setEnrollmentId(rs.getInt("enrollment_id"));
                e.setCourseId(rs.getInt("course_id"));
                e.setCourseName(rs.getString("course_name"));
                e.setStudentName(rs.getString("student_name"));
                e.setEmail(rs.getString("email"));
                e.setEnrollDate(rs.getDate("enroll_date"));

                String method = rs.getString("payment_method");
                e.setPaymentMethod(
                        method == null ? null : PaymentMethod.valueOf(method)
                );

                e.setPaymentStatus(
                        PaymentStatus.valueOf(rs.getString("payment_status"))
                );

                e.setIsDeleted(rs.getBoolean("is_deleted"));
                e.setCreatedAt(rs.getTimestamp("created_at"));
                e.setUpdatedAt(rs.getTimestamp("updated_at"));

                enrollments.add(e);
            }
        }

        return enrollments;
    }

    @Override
    public Enrollment getEnrollmentById(int enrollmentId) throws SQLException {

        String sql = """
            SELECT e.*, c.course_name
            FROM enrollments e
            JOIN courses c ON e.course_id = c.course_id
            WHERE e.enrollment_id = ?
              AND e.is_deleted = FALSE
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, enrollmentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Enrollment e = new Enrollment();
                e.setEnrollmentId(rs.getInt("enrollment_id"));
                e.setCourseId(rs.getInt("course_id"));
                e.setCourseName(rs.getString("course_name"));
                e.setStudentName(rs.getString("student_name"));
                e.setEmail(rs.getString("email"));
                e.setEnrollDate(rs.getDate("enroll_date"));
                String method = rs.getString("payment_method");
                e.setPaymentMethod(method == null ? null : PaymentMethod.valueOf(method));
                e.setPaymentStatus(PaymentStatus.valueOf(rs.getString("payment_status")));
                e.setIsDeleted(rs.getBoolean("is_deleted"));
                e.setCreatedAt(rs.getTimestamp("created_at"));
                e.setUpdatedAt(rs.getTimestamp("updated_at"));
                return e;
            }
        }
        return null;
    }

    @Override
    public List<Enrollment> getEnrollments(int page, int size) throws SQLException {

        int offset = (page - 1) * size;

        String sql = """
        SELECT e.*, c.course_name
        FROM enrollments e
        JOIN courses c ON e.course_id = c.course_id
        WHERE e.is_deleted = FALSE
        ORDER BY e.enrollment_id
        LIMIT ? OFFSET ?
    """;

        List<Enrollment> list = new ArrayList<>();

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Enrollment e = new Enrollment();
                e.setEnrollmentId(rs.getInt("enrollment_id"));
                e.setCourseId(rs.getInt("course_id"));
                e.setCourseName(rs.getString("course_name"));
                e.setStudentName(rs.getString("student_name"));
                e.setEmail(rs.getString("email"));
                e.setEnrollDate(rs.getDate("enroll_date"));

                String method = rs.getString("payment_method");
                e.setPaymentMethod(
                        method == null ? null : PaymentMethod.valueOf(method)
                );

                e.setPaymentStatus(
                        PaymentStatus.valueOf(rs.getString("payment_status"))
                );
                e.setIsDeleted(rs.getBoolean("is_deleted"));
                e.setCreatedAt(rs.getTimestamp("created_at"));
                e.setUpdatedAt(rs.getTimestamp("updated_at"));

                list.add(e);
            }
        }
        return list;
    }

    @Override
    public void updateEnrollment(Enrollment enrollment) throws SQLException {
        String sql = """
            UPDATE enrollments
            SET course_id = ?,
                student_name = ?,
                email = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE enrollment_id = ?
              AND is_deleted = FALSE
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, enrollment.getCourseId());
            ps.setString(2, enrollment.getStudentName());
            ps.setString(3, enrollment.getEmail());
            ps.setInt(4, enrollment.getEnrollmentId());

            ps.executeUpdate();
        }
    }

    @Override
    public void deleteEnrollment(int enrollmentId) throws SQLException {
        String sql = """
            UPDATE enrollments
            SET is_deleted = TRUE,
                updated_at = CURRENT_TIMESTAMP
            WHERE enrollment_id = ?
              AND is_deleted = FALSE
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, enrollmentId);
            ps.executeUpdate();
        }
    }

    @Override
    public int expirePendingEnrollments(Date expDate) throws SQLException {
        String sql = """
            UPDATE enrollments
            SET payment_status = 'Failed',
                updated_at = CURRENT_TIMESTAMP
            WHERE payment_status = 'Pending'
              AND is_deleted = FALSE
              AND enroll_date < ?
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, expDate);
            return ps.executeUpdate();
        }
    }

}
