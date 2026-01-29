package co.istad.dao;

import co.istad.model.Course;

import java.sql.SQLException;
import java.util.List;

public interface CourseDao {
    void addCourse(Course course) throws SQLException;

    List<Course> getCourses(int page, int size) throws SQLException;

    Course getCourseById(int courseId) throws SQLException;

    void updateCourse(Course course) throws SQLException;

    void deleteCourse(int courseId) throws SQLException;
}
