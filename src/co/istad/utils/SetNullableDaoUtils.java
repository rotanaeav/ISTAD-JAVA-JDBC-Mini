package co.istad.utils;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SetNullableDaoUtils {
        public static void setNullable(
                PreparedStatement ps,
                int index,
                Object value,
                int sqlType
        ) throws SQLException {

            if (value == null) {
                ps.setNull(index, sqlType);
            } else {
                ps.setObject(index, value, sqlType);
            }
        }
    }