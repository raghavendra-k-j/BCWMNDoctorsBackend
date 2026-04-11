package sentia.aryamba.clinic_mgmt.core.utils;

import java.util.Objects;
import java.util.stream.Stream;

public class AppObjUtils {

    public static boolean hasAny(Object... objects) {
        return objects != null && Stream.of(objects).anyMatch(Objects::nonNull);
    }
}