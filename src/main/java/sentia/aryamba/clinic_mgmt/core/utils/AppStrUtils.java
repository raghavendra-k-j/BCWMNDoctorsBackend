package sentia.aryamba.clinic_mgmt.core.utils;

public class AppStrUtils {

    public static boolean isEmpty(String... strings) {
        if (strings == null) {
            return true;
        }
        for (String str : strings) {
            if (str != null && !str.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

}
