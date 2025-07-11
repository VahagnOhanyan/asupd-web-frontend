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

import java.util.HashMap;
import java.util.Map;

/**
 * todo Document type ContextController
 */
public class ContextController {

    // ROLES
    public static boolean isManager;
    public static boolean isSuperUser;
    public static boolean isAdmin;
    public static boolean isDepartmentHead;
    public static boolean isLeadSpecialist;
    public static boolean isAUP;
    public static boolean isUser;
    public static Map<String, Integer> authorities;
    public static String who;
    public static String userIdNumber;
    public static int who_id;
    public static String who_id_number;
    public static String role;
}
