package co.istad.ui;

import co.istad.exception.ExitException;
import co.istad.service.EnrollmentService;
import co.istad.service.EnrollmentServiceImpl;

import static co.istad.utils.InputUtils.*;
import static co.istad.utils.PrintUtils.*;

public class Menu {

    private static final EnrollmentService enrollmentService =
            new EnrollmentServiceImpl();

    public static void displayMenu() {
        try {
            enrollmentService.expirePendingEnrollments(3);
        } catch (Exception e) {
            printErr("Failed to update expired enrollments");
        }
        try{
        while (true) {
            printTitle("E-Learning Management System");

            println("[1] Course Management");
            println("[2] Enrollment Management");
            println("[0] Exit");

            int choice = readInt("Choose menu");

            switch (choice) {
                case 1:
                    CourseMenu.display();
                    break;
                case 2:
                    EnrollMenu.display();
                    break;
                case 0:
                    printSuccess("Exiting......");
                    return;

                default:
                    printErr("Invalid menu choice");
                    pressEnter();
            }
                }
            }catch (ExitException e){
                printSuccess("Exiting Program...");
                System.exit(0);
            }
        }
    }
