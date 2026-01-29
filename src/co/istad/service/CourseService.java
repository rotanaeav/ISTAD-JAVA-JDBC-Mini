package co.istad.service;

import co.istad.model.Course;
import java.util.List;

public interface CourseService {

    void createCourse(Course course);

    List<Course> listCourses(int page, int size);

    Course findCourseById(int courseId);

    void updateCourse(Course course);

    void deleteCourse(int courseId);
}
