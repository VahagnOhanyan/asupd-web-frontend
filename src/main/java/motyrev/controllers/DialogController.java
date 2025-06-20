package motyrev.controllers;

import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Optional;


@Slf4j
@RequiredArgsConstructor
@Component
public class DialogController {
    public enum DialogType {
        QUESTION, WARNING
    }

    public static String result = null;

    public void show(String title, String header, String content, DialogType type) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setHeaderText(header);
        dialog.setTitle(title);
        ButtonType ok = new ButtonType("Подтвердить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Отменить", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.setContentText(content);
        switch (type) {
            case QUESTION:
                try {
                    InputStream image = this.getClass().getResource("/images/question.png").openStream();
                    Image icon = new Image(image);
                    image.close();
                    dialog.setGraphic(new ImageView(icon));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            case WARNING:
                try {
                    InputStream image = this.getClass().getResource("/images/warning.png").openStream();
                    Image icon = new Image(image);
                    image.close();
                    dialog.setGraphic(new ImageView(icon));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
        }

        dialog.getDialogPane().getButtonTypes().add(ok);
        dialog.getDialogPane().getButtonTypes().add(cancel);
        Optional<ButtonType> buttonType = dialog.showAndWait();
        if (buttonType.isPresent()) {
            ButtonType res = buttonType.get();
            if (res == ok) {
                result = "confirm";
            } else {
                result = "cancel";
            }
        }
    }

}