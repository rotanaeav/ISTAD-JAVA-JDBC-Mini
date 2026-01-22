package co.istad.model;

import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.sql.Timestamp;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Enrollment {
        private int enrollmentId;
        private int courseId;
        private String studentName;
        private String email;
        private Date enrollDate;
        private PaymentMethod paymentMethod;
        private PaymentStatus paymentStatus;
        private boolean isDeleted;
        private Timestamp createdAt;
        private Timestamp updatedAt;
}
