package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.repo.SiteRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("site.fxml")
public class SiteController implements Controller {

    private final SiteRepository siteRepository;
    @FXML
    private TextField siteName;
    @FXML
    private TextField shortSiteName;
    @FXML
    private Button addBtn;

    private String exemp;

    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private final DialogController dialogController;
    private final AlertController alertController;
    private final DBconnection dBconnection;

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        siteName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                addBtn.setDisable(true);
                shortSiteName.clear();
                shortSiteName.setDisable(true);
            } else {
                shortSiteName.setDisable(false);
            }
        });

        shortSiteName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                addBtn.setDisable(true);
            } else {
                addBtn.setDisable(false);
            }
        });
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        if (title.contains("Добавить")) {
            createData();
        } else {
            setData(exemp);
        }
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

    public void createData() {
        formClear();
    }

    public void setData(String exemp) {
        this.exemp = exemp;

        data("SELECT site_name, site_code FROM public.site WHERE site_id = '" + exemp + "'");

        addBtn.setText("Изменить");
        siteName.setText(dataSelect.get(0).get(0).toString());
        if (dataSelect.get(0).get(1) != null) {
            shortSiteName.setText(dataSelect.get(0).get(1).toString());
        } else {
            shortSiteName.setText("");
        }
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        boolean exists = siteRepository.existsBySiteNameIgnoreCaseOrSiteCodeIgnoreCase(siteName.getText(), shortSiteName.getText());
        if (exists) {
            setAlertStage("Ошибка", "", "При внесении данных о площадке произошла ошибка, данные уже есть в базе", AlertController.AlertType.ERROR, null);
            return;
        }


        dBconnection.openDB();
        try {
            if (addBtn.getText().equals("Добавить")) {
                dBconnection.getStmt().executeUpdate("INSERT INTO public.site (site_name, site_code) VALUES ('" + siteName.getText() + "', '" + shortSiteName.getText() + "')");
            } else {
                setDialogStage("Подтвердите выбор", null, "Вы действительно хотите изменить наименование площадки? Это приведет к изменениям во всех связанных структурах системы.", DialogController.DialogType.QUESTION);

                if (DialogController.result.equals("confirm")) {
                    dBconnection.getStmt().executeUpdate("UPDATE public.site SET site_name = '" + siteName.getText() + "' " +
                            "WHERE site_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.site SET site_code = '" + shortSiteName.getText() + "' " +
                            "WHERE site_id = '" + exemp + "'");
                    addBtn.setText("Добавить");
                } else {
                    dBconnection.closeDB();
                    return;
                }

            }
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            e.printStackTrace();
            return;
        }
        dBconnection.closeDB();
        actionClose(actionEvent);
    }

    private ObservableList data(String k) {
        try {
            dBconnection.openDB();
            dataSelect.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataSelect.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        siteName.clear();
        addBtn.setDisable(true);
        shortSiteName.clear();
        shortSiteName.setDisable(true);
        addBtn.setText("Добавить");
        exemp = "";

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }
}
