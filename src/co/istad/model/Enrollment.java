package co.istad.model;

import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;
import lombok.*;

import java.sql.Date;
import java.sql.Timestamp;
@Data
@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
public class Enrollment {
        private Integer enrollmentId;
        @NonNull
        private Integer courseId;
        private String courseName;
        @NonNull
        private String studentName;
        @NonNull
        private String email;
        private Date enrollDate;
        private PaymentMethod paymentMethod;
        private PaymentStatus paymentStatus;
        private Boolean isDeleted;
        private Timestamp createdAt;
        private Timestamp updatedAt;
}
