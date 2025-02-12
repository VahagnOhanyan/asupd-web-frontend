/*
 * Copyright (c) 2008-2022
 * LANIT
 * All rights reserved.
 *
 * This product and related documentation are protected by copyright and
 * distributed under licenses restricting its use, copying, distribution, and
 * decompilation. No part of this product or related documentation may be
 * reproduced in any form by any means without prior written authorization of
 * LANIT and its licensors, if any.
 *
 * $
 */
package motyrev.controllers;

import java.util.Calendar;
import java.util.Map;

/**
 * todo Document type ContextController
 */
public class CommonController {
    /**
     * Handles null values by returning a default replacement.
     */
    public static String handleNull(String value, String defaultValue) {
        System.out.println(value);
        return (value == null || value.equals("null") || value.trim().isEmpty()) ? defaultValue : value;
    }

    public static int returnMonth(String month) {
        switch (month) {
            case "Январь":
                return Calendar.JANUARY;     // Calendar.JANUARY == 0
            case "Февраль":
                return Calendar.FEBRUARY;    // Calendar.FEBRUARY == 1
            case "Март":
                return Calendar.MARCH;       // Calendar.MARCH == 2
            case "Апрель":
                return Calendar.APRIL;       // Calendar.APRIL == 3
            case "Май":
                return Calendar.MAY;         // Calendar.MAY == 4
            case "Июнь":
                return Calendar.JUNE;        // Calendar.JUNE == 5
            case "Июль":
                return Calendar.JULY;        // Calendar.JULY == 6
            case "Август":
                return Calendar.AUGUST;      // Calendar.AUGUST == 7
            case "Сентябрь":
                return Calendar.SEPTEMBER;   // Calendar.SEPTEMBER == 8
            case "Октябрь":
                return Calendar.OCTOBER;     // Calendar.OCTOBER == 9
            case "Ноябрь":
                return Calendar.NOVEMBER;    // Calendar.NOVEMBER == 10
            case "Декабрь":
                return Calendar.DECEMBER;    // Calendar.DECEMBER == 11
            default:
                throw new IllegalArgumentException("Invalid month: " + month);
        }
    }
}
