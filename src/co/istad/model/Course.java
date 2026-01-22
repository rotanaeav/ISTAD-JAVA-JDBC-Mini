package co.istad.model;

import co.istad.model.enums.CourseLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Course {
    private int courseId;
    private String courseName;
    private String description;
    private String instructor;
    private BigDecimal price;
    private int duration;
    private CourseLevel level;
    private boolean isDeleted;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}