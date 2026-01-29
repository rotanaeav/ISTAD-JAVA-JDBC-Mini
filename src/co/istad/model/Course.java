package co.istad.model;

import co.istad.model.enums.CourseLevel;
import lombok.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
@Data
@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
public class Course {
    private Integer courseId;
    @NonNull
    private String courseName;
    private String description;
    @NonNull
    private String instructor;
    @NonNull
    private BigDecimal price;
    @NonNull
    private Integer duration;
    @NonNull
    private CourseLevel level;
    private Boolean isDeleted;
    private Timestamp createdAt;
    private Timestamp updatedAt;

}