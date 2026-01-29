package co.istad.ui;

import co.istad.exception.ExitException;
import co.istad.model.Course;
import co.istad.model.enums.CourseLevel;
import co.istad.service.CourseService;
import co.istad.service.CourseServiceImpl;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static co.istad.utils.InputUtils.*;
import static co.istad.utils.PrintUtils.*;
import static co.istad.utils.COLOR.*;

public class CourseMenu {

    protected static final CourseService courseService = new CourseServiceImpl();

    public static void display() {
        try{
        while (true) {
                printTitle("Course Management");

                println("[1] Add Course");
                println("[2] View Courses");
                println("[3] Update Course");
                println("[4] Delete Course");
                println("[0] Back");

                int choice = readInt("Choose menu");

                switch (choice) {
                    case 1 -> addCourse();
                    case 2 -> viewCourses();
                    case 3 -> updateCourse();
                    case 4 -> deleteCourse();
                    case 0 -> {
                        return;
                    }
                    default -> {
                        printErr("Invalid choice");
                        pressEnter();
                    }
                }
            }
        }catch (ExitException e){
                printSuccess("Exiting to main menu...");
            }
        }

    private static void addCourse() {
        printTitle("Add Course");

        try {
            String name = readRequiredText("Course name");
            String instructor = readRequiredText("Instructor");
            double price = readDouble("Price");
            int duration = readPositiveInt("Duration (hours)");

            CourseLevel level = readEnum(
                    "Select course level",
                    CourseLevel.class
            );

            Course course = new Course(
                    name,
                    instructor,
                    BigDecimal.valueOf(price),
                    duration,
                    level
            );
            courseService.createCourse(course);
            printSuccess("Course added successfully");

        } catch (Exception e) {
            printErr(e.getMessage());
        }
        pressEnter();
    }

    private static void viewCourses() {

        int page = 1;
        final int size = 5;

        while (true) {
            printTitle("Course List (Page " + page + ")");

            try {
                List<Course> courses = courseService.listCourses(page, size);
                if (courses.isEmpty()) {
                    printErr("No courses found");
                    pressEnter();
                    return;
                }

                String[] headers = {
                        "ID", "Name", "Description", "Instructor",
                        "Price", "Duration", "Level", "Created", "Updated",
                        "Status"
                };

                List<String[]> rows = new ArrayList<>();

                for (Course c : courses) {
                    rows.add(new String[]{
                    String.valueOf(c.getCourseId()),
                            c.getCourseName(),
                            c.getDescription(),
                            c.getInstructor(),
                            c.getPrice().toString(),
                            c.getDuration() + "hrs",
                            formatCourseLevel(c.getLevel()),
                            trimDate(c.getCreatedAt()),
                            trimDate(c.getUpdatedAt()),
                            formatCourseStatus(c.getIsDeleted())
                    });
                }
                printTable(headers, rows);


                println(CYAN+"\n[n] Next   [p] Prev   [q] Back"+RESET);
                String option = readText("Choose").toLowerCase();

                switch (option) {
                    case "n" -> {
                        if (courses.size() == size) page++;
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
                    case "q" -> { return; }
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

    private static void updateCourse() {
        printTitle("Update Course (Partial)");

        try {
            int id = readInt("Course ID");

            Course course = courseService.findCourseById(id);
            if (course == null) {
                printErr("Course not found");
                pressEnter();
                return;
            }

            println(BLUE+"Press ENTER to keep current value\n"+RESET);

            String name = readText("Course name [" + course.getCourseName() + "]");
            if (!name.isEmpty()) course.setCourseName(name);

            String description = readText("Description [" + course.getDescription() + "]");
            if (!description.isEmpty()) course.setDescription(description);

            String instructor = readText("Instructor [" + course.getInstructor() + "]");
            if (!instructor.isEmpty()) course.setInstructor(instructor);

            String priceInput = readText("Price [" + course.getPrice() + "]");
            if (!priceInput.isEmpty()) {
                course.setPrice(new BigDecimal(priceInput));
            }

            String durationInput = readText("Duration [" + course.getDuration() + "]");
            if (!durationInput.isEmpty()) {
                course.setDuration(Integer.parseInt(durationInput));
            }

            boolean changeLevel = readConfirm(
                    "Change level? (current: " + course.getLevel() + ")"
            );

            if (changeLevel) {
                CourseLevel level = readEnum(
                        "Select course level",
                        CourseLevel.class
                );
                course.setLevel(level);
            }
            if(course.getIsDeleted()){
                boolean status = readConfirm("Change status to active? (current: Deleted)");
                if(status)course.setIsDeleted(false);
            }

            courseService.updateCourse(course);

            printSuccess("Course updated successfully");

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }

    private static void deleteCourse() {
        printTitle("Delete Course");

        try {
            int id = readInt("Course ID");

            Course course = courseService.findCourseById(id);
            if (course == null) {
                printErr("Course not found");
                pressEnter();
                return;
            }

            println("Course name: " + course.getCourseName());

            boolean confirm = readConfirm("Are you sure you want to delete this course");
            if (!confirm) {
                printErr("Delete cancelled");
                pressEnter();
                return;
            }

            courseService.deleteCourse(id);
            printSuccess("Course deleted successfully");

        } catch (Exception e) {
            printErr(e.getMessage());
        }

        pressEnter();
    }
}
