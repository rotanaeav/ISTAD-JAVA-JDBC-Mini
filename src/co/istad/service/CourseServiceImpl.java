package co.istad.service;

import co.istad.dao.CourseDao;
import co.istad.dao.CourseDaoImpl;
import co.istad.model.Course;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CourseServiceImpl implements CourseService {

    private final CourseDao courseDao = new CourseDaoImpl();

    @Override
    public void createCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }

        if (course.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }

        try {
            courseDao.addCourse(course);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create course");
        }
    }

    @Override
    public List<Course> listCourses(int page, int size) {

        if (page <= 0 || size <= 0) {
            throw new IllegalArgumentException("Page and size must be positive");
        }

        try {
            return courseDao.getCourses(page, size);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load course list");
        }
    }

    @Override
    public Course findCourseById(int courseId) {

        if (courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }

        try {
            return courseDao.getCourseById(courseId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find course");
        }
    }

    @Override
    public void updateCourse(Course course) {

        if (course == null || course.getCourseId()==null) {
            throw new IllegalArgumentException("Course ID is required");
        }

        try {
            courseDao.updateCourse(course);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update course");
        }
    }

    @Override
    public void deleteCourse(int courseId) {

        if (courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }

        try {
            courseDao.deleteCourse(courseId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete course");
        }
    }
}
