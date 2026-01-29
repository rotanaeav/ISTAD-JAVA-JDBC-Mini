package co.istad.dao;

import co.istad.config.DBConn;
import co.istad.model.Course;
import co.istad.model.enums.CourseLevel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDaoImpl implements CourseDao {

    @Override
    public void addCourse(Course course) throws SQLException {
        String sql = """
            INSERT INTO courses
            (course_name, description, instructor, price, duration, level)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setDBParams(course, ps);

            ps.executeUpdate();
        }
    }

    @Override
    public List<Course> getCourses(int page, int size) throws SQLException {
        if (page < 1) page = 1;
        if (size < 1) size = 5;
        int offset = (page-1) * size;

        String sql = """
            SELECT * FROM courses
            ORDER BY course_id
            LIMIT ? OFFSET ?
        """;

        List<Course> courses = new ArrayList<>();

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                courses.add(mapCourse(rs));
            }
        }

        return courses;
    }

    @Override
    public Course getCourseById(int courseId) throws SQLException {
        String sql = """
            SELECT * FROM courses
            WHERE course_id = ?
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapCourse(rs);
            }
        }
        return null;
    }

    @Override
    public void updateCourse(Course course) throws SQLException {
        String sql = """
            UPDATE courses
            SET course_name = ?,
                description = ?,
                instructor = ?,
                price = ?,
                duration = ?,
                level = ?,
                is_deleted = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE course_id = ?
        """;

        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setDBParams(course, ps);

            ps.setInt(8, course.getCourseId());

            ps.executeUpdate();
        }
    }

    private void setDBParams(Course course, PreparedStatement ps) throws SQLException {
        ps.setString(1, course.getCourseName());
        ps.setString(2, course.getDescription());
        ps.setString(3, course.getInstructor());
        ps.setBigDecimal(4, course.getPrice());
        ps.setInt(5, course.getDuration());
        ps.setString(6, course.getLevel().name());
        ps.setBoolean(7, course.getIsDeleted());
    }

    @Override
    public void deleteCourse(int courseId) throws SQLException {
        String sql = """
            UPDATE courses
            SET is_deleted = TRUE,
                updated_at = CURRENT_TIMESTAMP
            WHERE course_id = ?
        """;
        try (Connection conn = DBConn.getConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            ps.executeUpdate();
        }
    }

    private Course mapCourse(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setCourseId(rs.getInt("course_id"));
        course.setCourseName(rs.getString("course_name"));
        course.setDescription(rs.getString("description"));
        course.setInstructor(rs.getString("instructor"));
        course.setPrice(rs.getBigDecimal("price"));
        course.setDuration(rs.getInt("duration"));
        course.setLevel(CourseLevel.valueOf(rs.getString("level")));
        course.setIsDeleted(rs.getBoolean("is_deleted"));
        course.setCreatedAt(rs.getTimestamp("created_at"));
        course.setUpdatedAt(rs.getTimestamp("updated_at"));
        return course;
    }
}
