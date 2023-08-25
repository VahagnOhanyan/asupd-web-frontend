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

import java.util.Arrays;

/**
 * todo Document type TableColumnController
 */
public class ControlController {


    private String type = "";

    public ControlController(String prevNode, String columnName) {

        defineColumnType(prevNode, columnName);

    }

    public ControlController() {

    }

    public String defineColumnType(String prevNode, String columnName) {
        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            switch (columnName) {
                case "Статус":
                case "Ед. изм. задачи":
                    type = "ComboBox";
                    break;
                case "Индивид. план":
                case "Аутсорс":
                    type = "CheckBox";
                    break;
                case "Номер задачи":
                case "Наименование задачи":
                case "Тр-ть план. внешн.":
                case "Тр-ть план. внутр.":
                case "Ед. факт":
                case "Ед. план":
                    type = "TextField";
                    break;
                case "Дата получения":
                    type = "DatePicker";
                    break;
                default:
                    type = "";
            }
        }
        return type;
    }
}
