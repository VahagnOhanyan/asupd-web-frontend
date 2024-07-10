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

import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

/**
 * todo Document type AlertController
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class AlertController {
    public enum AlertType {
        INFO, WARN, ERROR
    }

    public static final String CHOOSE_ERROR = "Ошибка выбора";
    public static final String CHOOSE_TASK = "Выберите задачу";
    public static final String DATA_ERROR = "Ошибка data";
    public static final String DATA_DELETE_ERROR = "Ошибка удаления данных";
    public static final String NO_RIGHTS = "Недостаточный уровень прав";
    public static final String NO_RIGHTS_FOR_ACTION = "Недостаточно прав для выполнения действия";
    public static final String ACCESS_ERROR = "Ошибка доступа";
    public static final String EDIT_ERROR = "Ошибка редактирования";
    public static final String CHOOSE_VALUE_IN_TABLE = "Выберите значение в таблице";
    public static final String NO_ROLE_FOR_LOOK_UP = "Ваша роль в системе не позволяет просматривать выбранные данные.";
    public static final String NO_ROLE_FOR_MANAGE_DATA = "Ваша роль в системе не позволяет управлять выбранными данными.";

    public void show(String title, String header, String content, AlertType type, GridPane expContent) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setHeaderText(header);
        dialog.setTitle(title);
        switch (type) {
            case INFO:
                try {
                    InputStream image = this.getClass().getResource("/images/exclamation-mark.png").openStream();
                    Image icon = new Image(image);
                    image.close();
                    dialog.setGraphic(new ImageView(icon));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                break;
            case ERROR:
                try {
                    InputStream image = this.getClass().getResource("/images/error.png").openStream();
                    Image icon = new Image(image);
                    image.close();
                    dialog.setGraphic(new ImageView(icon));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                break;
            case WARN:
                break;
        }
        ButtonType ok = new ButtonType("Ok", ButtonBar.ButtonData.OK_DONE);
        dialog.setContentText(content);
        if (expContent != null) {
            dialog.getDialogPane().setExpandableContent(expContent);
        }
        dialog.getDialogPane().getButtonTypes().add(ok);
        dialog.showAndWait();

    }

}
