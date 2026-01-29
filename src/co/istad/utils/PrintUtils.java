package co.istad.utils;

import co.istad.model.enums.CourseLevel;
import co.istad.model.enums.PaymentStatus;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import static co.istad.model.enums.PaymentStatus.*;
import static co.istad.utils.COLOR.*;

public class PrintUtils {

    public static void print(String msg) {
        System.out.print(msg);
    }

    public static void println(String msg) {
        System.out.println(msg);
    }

    public static void printErr(String msg) {
        println(RED+"❌ " + msg+RESET);
    }

    public static void printSuccess(String msg) {
       println(GREEN+"✅ " + msg+RESET);
    }

    public static void printTitle(String title) {
        println(BOLD+"\n[**********[ " + title.toUpperCase() + " ]**********] \n"+RESET);
    }

    public static void printTable(String[] headers, List<String[]> rows) {
        Table table = new Table(headers.length,
                BorderStyle.UNICODE_BOX_DOUBLE_BORDER);
                CellStyle center = new CellStyle(CellStyle.HorizontalAlign.center);
        for (String h : headers) {
            table.addCell(CYAN+h+RESET,center);
        }
        for (String[] row : rows) {
            for (String cell : row) {
                table.addCell(cell == null ? "" : cell,center);
            }
        }

        println(table.render());
    }
    public static String trimDate(Date date ) {
        if (date == null) return "-";

        SimpleDateFormat sdf =
                new SimpleDateFormat("yyyy-MM-dd HH:mm");

        return sdf.format(date);
    }
    public static String formatPaymentStatus(PaymentStatus status) {
        if (status == null) return "-";

        return switch (status) {
            case Pending -> YELLOW + "Pending" + RESET;
            case Paid    -> GREEN  + "Paid"    + RESET;
            case Failed  -> RED    + "Failed"  + RESET;
        };
    }
    public static String formatCourseLevel(CourseLevel level) {
        if (level == null) return "-";

        return switch (level) {
            case Intermediate -> YELLOW + "Intermediate" + RESET;
            case Beginner -> GREEN + "Beginner" + RESET;
            case Advanced -> RED + "Advanced" + RESET;
        };
    }
        public static String formatCourseStatus(boolean isDeleted) {
        if (isDeleted) return RED + "Deleted" + RESET;
        else return GREEN + "Active" + RESET;
            };
        }
