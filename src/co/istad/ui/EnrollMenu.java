package co.istad.ui;

import co.istad.exception.ExitException;
import co.istad.model.Enrollment;
import co.istad.model.enums.PaymentMethod;
import co.istad.model.enums.PaymentStatus;
import co.istad.service.EnrollmentService;
import co.istad.service.EnrollmentServiceImpl;
import co.istad.utils.PrintUtils;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import static co.istad.ui.CourseMenu.courseService;
import static co.istad.utils.InputUtils.*;
import static co.istad.utils.PrintUtils.*;
import static co.istad.utils.COLOR.*;

public class EnrollMenu {

    private static final EnrollmentService enrollmentService =
            new EnrollmentServiceImpl();


    public static void display() {
        try {
            while (true) {

                printTitle("Enrollment Management");

                println("[1] Enroll Student");
                println("[2] Pay Enrollment");
                println("[3] View Enrollments");
                println("[4] Search Enrollments");
                println("[5] Update Enrollment");
                println("[6] Delete Enrollment");
                println("[0] Back");

                int choice = readInt("Choose menu");

                switch (choice) {
                    case 1 -> enrollStudent();
                    case 2 -> payEnrollment();
                    case 3 -> viewEnrollments();
                    case 4 -> searchEnrollments();
                    case 5 -> updateEnrollment();
                    case 6 -> deleteEnrollment();
                    case 0 -> {
                        return;
                    }
                    default -> {
                        printErr("Invalid choice");
                        pressEnter();
                    }
                }
            }
        }catch (ExitException e) {
                printSuccess("Exiting to main menu...");
            }
    }

    private static void enrollStudent() {
        printTitle("Enroll Student");

        try {
            int courseId;
            while (true) {
                courseId = readInt("Course ID");

                if (courseService.findCourseById(courseId) == null) {
                    printErr("Invalid course ID. Please try again.");
                    continue;
                }
                break;
            }
            String name = readRequiredText("Student name");
            String email = readRequiredEmail("Email");

            Enrollment enrollment = new Enrollment(courseId, name, email);
            enrollmentService.enrollStudent(enrollment);

            printSuccess("Enrollment created (Pending)");

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }

    private static void payEnrollment() {
        printTitle("Pay Enrollment");

        try {
            int id = readInt("Enrollment ID");

            PaymentMethod method = readEnum(
                    "Select payment method",
                    PaymentMethod.class
            );

            enrollmentService.payEnrollment(id, method);
            printSuccess("Payment successful");

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }

    private static void viewEnrollments() {

        int page = 1;
        final int size = 5;

        while (true) {
            printTitle("Enrollment List (Page " + page + ")");

            try {
                List<Enrollment> list =
                        enrollmentService.listEnrollments(page, size);

                if (list.isEmpty()) {
                    printErr("No enrollments found");
                    pressEnter();
                    return;
                }

                List<String[]> rows = new ArrayList<>();

                for (Enrollment e : list) {
                    rows.add(toRow(e));
                }

                printTable(ENROLLMENT_HEADERS, rows);

                println(BLUE+"\n[n] Next   [p] Prev   [q] Back"+RESET);
                String action = readText("Choose").toLowerCase();

                switch (action) {
                    case "n" -> {
                        if (list.size() == size) page++;
                        else {
                            printErr("No next page");
                            pressEnter();
                        }
                    }
                    case "p" -> {
                        if (page > 1) page--;
                        else {
                            printErr("Already at first page");
                            pressEnter();
                        }
                    }
                    case "q" -> {
                        return;
                    }
                    default -> {
                        printErr("Invalid option");
                        pressEnter();
                    }
                }

            } catch (Exception e) {
                printErr(e.getMessage());
                pressEnter();
                return;
            }
        }
    }

    private static void searchEnrollments() {
        int page = 1;
        final int size = 5;
        printTitle("Search Enrollments");

        try {
            Integer courseId = readOptionalInt("Course ID (blank for any)");
            String studentName = readOptionalText("Student name (blank for any)");

            PaymentStatus status = null;
            boolean filterStatus = readConfirm("Filter by payment status");
            if (filterStatus) {
                status = readEnum("Select payment status", PaymentStatus.class);
            }

            List<Enrollment> list =
                    enrollmentService.searchEnrollments(courseId, studentName, status,page,size);

            if (list.isEmpty()) {
                printErr("No enrollments found");
                pressEnter();
                return;
            }

            List<String[]> rows = new ArrayList<>();
            for (Enrollment e : list) {
                rows.add(toRow(e));
            }
            printTable(ENROLLMENT_HEADERS, rows);

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }

    private static void updateEnrollment() {
        printTitle("Update Enrollment (Partial)");

        try {
            int id = readInt("Enrollment ID");

            Enrollment enrollment = enrollmentService.findEnrollmentById(id);
            if (enrollment == null) {
                printErr("Enrollment not found");
                pressEnter();
                return;
            }

            println(BLUE+"Press ENTER to keep current value\n"+RESET);

            String courseInput = readText("Course ID [" + enrollment.getCourseId() + "]");
            if (!courseInput.isEmpty()) {
                enrollment.setCourseId(Integer.parseInt(courseInput));
            }

            String name = readText("Student name [" + enrollment.getStudentName() + "]");
            if (!name.isEmpty()) enrollment.setStudentName(name);

            String email = readOptionalEmail(
                    "Email [" + enrollment.getEmail() + "]"
            );
            if (!email.isEmpty()) enrollment.setEmail(email);

            enrollmentService.updateEnrollment(enrollment);
            printSuccess("Enrollment updated successfully");

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }

    private static void deleteEnrollment() {
        printTitle("Delete Enrollment");

        try {
            int id = readInt("Enrollment ID");

            Enrollment enrollment = enrollmentService.findEnrollmentById(id);
            if (enrollment == null) {
                printErr("Enrollment not found");
                pressEnter();
                return;
            }

            println("Student name: " + enrollment.getStudentName());

            boolean confirm = readConfirm("Are you sure you want to delete this enrollment");
            if (!confirm) {
                printErr("Delete cancelled");
                pressEnter();
                return;
            }

            enrollmentService.deleteEnrollment(id);
            printSuccess("Enrollment deleted successfully");

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }

    private static String[] toRow(Enrollment e) {
        return new String[]{
                String.valueOf(e.getEnrollmentId()),
                String.valueOf(e.getCourseId()),
                e.getCourseName() == null ? "-" : e.getCourseName(),
                e.getStudentName(),
                e.getEmail(),
                trimDate(e.getEnrollDate()),
                trimDate(e.getCreatedAt()),
                trimDate(e.getUpdatedAt()),
                formatPaymentStatus(e.getPaymentStatus()),
                e.getPaymentMethod()==null ? "-" : e.getPaymentMethod().name(),
                e.getIsDeleted() ? "Deleted" : GREEN+"Active"+RESET
        };

    }
    private static final String[] ENROLLMENT_HEADERS = {
            "E-ID", "Course ID", "Course Name", "Student", "Email", "Enroll Date",
            "Created", "Updated", "PaidStatus", "Method","Status"
    };
}
