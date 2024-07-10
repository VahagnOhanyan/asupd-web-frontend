package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.rgielen.fxweaver.core.FxmlView;
import org.controlsfx.control.ListSelectionView;
import motyrev.code.DBconnection;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("userAccess.fxml")
public class UserAccessController implements Controller {

    @FXML
    private Button btnSave;
    @FXML
    private ListSelectionView accessView;
    @FXML
    private Label lblUser;
    @FXML
    private TextField fldSearch;
    String userNum = null;

    private final DialogController dialogController;
    private final AlertController alertController;
    private ObservableList<ObservableList<String>> dataSelectSource = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> dataSelectTarget = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();

    private final DBconnection dBconnection;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(400);
        stage.setMinWidth(800);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);

        accessView.setSourceHeader(new Label("Сотрудники"));
        accessView.setTargetHeader(new Label("В подчинении"));
        fldSearch.textProperty().addListener((observable, oldValue, newValue) ->
                accessView.getSourceItems().setAll(filterList(dataSelectSource, newValue))

        );
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        addData(exemp);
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

    private ObservableList<ObservableList<String>> filterList(ObservableList<ObservableList<String>> list, String searchText) {
        ObservableList<ObservableList<String>> filteredList = FXCollections.observableArrayList();
        if (searchText.trim().equals("")) {
            return dataSelectSource;
        }
        for (ObservableList<String> l : list) {
            for (String txt : l) {
                if (txt.toLowerCase().contains(searchText.toLowerCase())) {
                    filteredList.add(l);
                }
            }
        }
        return filteredList;
    }

    public void addData(String userNum) {
        this.userNum = userNum;
        lblUser.setText("Табельный номер: " + userNum);
        accessView.getSourceItems().setAll(dataSource("SELECT u.user_id_number, u.user_fullname FROM public.user u " +
                "WHERE u.user_id NOT IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                "join public.user ur on ur.user_id = us.user_id " +
                "WHERE ur.user_id_number = '" + userNum + "') AND u.user_id_number != '" + userNum + "' AND u.user_fullname != 'super_user' " +
                "ORDER BY u.user_fullname"));

        accessView.getTargetItems().setAll(dataTarget("SELECT u.user_id_number, u.user_fullname FROM public.user u " +
                "WHERE u.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                "join public.user ur on ur.user_id = us.user_id " +
                "WHERE ur.user_id_number = '" + userNum + "') AND u.user_id_number != '" + userNum + "' " +
                "ORDER BY u.user_fullname"));
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        dBconnection.openDB();
        try {
            dBconnection.getStmt().executeUpdate("DELETE FROM public.user_subordination " +
                    "WHERE user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + userNum + "')");

            if (accessView.getTargetItems().size() != 0) {
                for (Object access : accessView.getTargetItems()) {

                    dBconnection.getStmt().executeUpdate("INSERT INTO public.user_subordination (user_id, user_sub_id) VALUES " +
                            "((SELECT user_id FROM public.user WHERE user_id_number = '" + userNum +
                            "'), (SELECT user_id FROM public.user WHERE user_id_number = '" + access.toString().substring(1, access.toString().indexOf(",")) +
                            "'))");
                }
            }

            dBconnection.getStmt().executeUpdate("INSERT INTO public.user_subordination (user_id, user_sub_id) VALUES " +
                    "((SELECT user_id FROM public.user WHERE user_id_number = '" + userNum + "'), (SELECT user_id FROM public.user WHERE user_id_number = '" +
                    userNum + "'))");

            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();

        actionClose(actionEvent);
    }

    private ObservableList dataSource(String k) {
        return data("source", k);
    }

    private ObservableList dataTarget(String k) {
        return data("target", k);
    }

    private ObservableList data(String type, String k) {
        if (type.equals("target")) {
            dataSelectTarget.clear();
        }
        if (type.equals("source")) {
            dataSelectSource.clear();
        }
        try {
            dBconnection.openDB();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }

                if (type.equals("target")) {
                    dataSelectTarget.add(row);
                }
                if (type.equals("source")) {
                    dataSelectSource.add(row);
                }
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
          /*  errorAlert.setTitle("Ошибка data");
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        if (type.equals("target")) {
            return dataSelectTarget;
        }
        if (type.equals("source")) {
            return dataSelectSource;
        }
        return null;
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public void formClear() {
        data.clear();
        dataSelectSource.clear();
        dataSelectTarget.clear();
        userNum = null;
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }
}
