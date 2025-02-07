package motyrev.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Properties;


@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("passChange.fxml")
public class PassChangeController implements Controller {

    @FXML
    private PasswordField fldPassOld;
    @FXML
    private PasswordField fldPassNew;
    @FXML
    private PasswordField fldPassCheck;

    @Value("${spring.datasource.url}")
    private String url;
    @Value("${spring.datasource.username}")
    private String username;
    @Value("${spring.datasource.password}")
    private String password;
    Connection c = null;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final DialogController dialogController;
    private final AlertController alertController;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(300);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
    }

    public void show(ArrayList<Object> history, int backCount, String title) {
        // addData();
        stage.setTitle(title);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        System.out.println("-------------");
        System.out.println("history: " + history);
        System.out.println("backCount: " + backCount);
        System.out.println("-------------");
        stage.showAndWait();


    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void actionButtonPressed(ActionEvent actionEvent) {

        Object source = actionEvent.getSource();

        if (!(source instanceof Button)) {
            return;
        }

        Button clickedButton = (Button) source;

        switch (clickedButton.getId()) {
            case "btnCancel":
                formClear();
                actionClose(actionEvent);
                break;
        }
    }

    public void changePass(ActionEvent actionEvent) {
        try {
            Class.forName("org.postgresql.Driver");
            c = DriverManager.getConnection(url, username, password);
            c.setAutoCommit(false);
            PreparedStatement passCheck = c.prepareStatement("SELECT u.user_id_number, ui.user_info_id FROM public.user u " +
                    "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                    "WHERE u.user_fullname = ? AND ui.user_pass = ?");
            if (fldPassOld.getText().equals("") || fldPassNew.getText().equals("") || fldPassCheck.getText().equals("")) {
                setAlertStage("Ошибка", "", "Введите данные для смены пароля", AlertController.AlertType.INFO, null);
            } else if (fldPassNew.getText().equals(fldPassCheck.getText())) {
                passCheck.setString(1, ContextController.who);
                passCheck.setString(2, fldPassOld.getText());
                ResultSet rs = passCheck.executeQuery();
                if (rs.next()) {
                    Statement stmt = c.createStatement();
                    stmt.executeUpdate("UPDATE public.user_info SET user_pass = '" + fldPassNew.getText() + "' " +
                            "WHERE user_info_id = '" + rs.getString(2) + "'");
                    c.commit();
                    stmt.close();
                    setAlertStage("Смена пароля", "", "Пароль успешно изменен в системе", AlertController.AlertType.INFO, null);


                    actionClose(actionEvent);
                } else {
                    setAlertStage("Ошибка", "", "Введен неверный пароль", AlertController.AlertType.INFO, null);
                    c.close();
                    passCheck.close();
                    return;
                }
                rs.close();
                passCheck.close();
                c.close();

            } else {
                setAlertStage("Ошибка", "", "Введенные пароли не совпадают", AlertController.AlertType.INFO, null);
            }

        } catch (Exception e) {
           log.error(e.getMessage());
e.printStackTrace();
            setAlertStage("Ошибка подключения", "", "База данных не доступна, обратитесь к системному администратору.", AlertController.AlertType.ERROR, null);
        }

        formClear();
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        fldPassNew.clear();
        fldPassOld.clear();
        fldPassCheck.clear();
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }

}
