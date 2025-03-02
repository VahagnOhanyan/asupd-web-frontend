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

import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Map;

/**
 * todo Document type ContextController
 */
@Slf4j
public class CommonController {
    /**
     * Handles null values by returning a default replacement.
     */
    public static double handleNull(String value, String defaultValue) {
        System.out.println(value);
        String val = value == null || value.equals("null") || value.trim().isEmpty() ? defaultValue : value;
        System.out.println("val: " + val);
        return Double.parseDouble(val);
    }

    public static String handleNullStr(String value, String defaultValue) {
        System.out.println("value str: " + value);
        return value == null || value.equals("null") || value.trim().isEmpty() ? defaultValue : value;
    }

    public static void openFile(String filePath) {
        try {
            File file = new File(filePath);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            } else {
                Runtime.getRuntime().exec("cmd /c start " + filePath);
            }
        } catch (IOException e) {
            log.error("Error opening file: {}", filePath, e);
        }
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
