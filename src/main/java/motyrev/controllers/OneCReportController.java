package motyrev.controllers;

import au.com.bytecode.opencsv.CSVReader;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.val;
import motyrev.domain.OnecEntity;
import motyrev.domain.OnecImportedEntity;
import motyrev.repo.OnecImportedRepository;
import motyrev.repo.OnecRepository;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static motyrev.controllers.AlertController.AlertType.ERROR;
import static motyrev.controllers.AlertController.AlertType.INFO;

@RequiredArgsConstructor
@Component
@FxmlView("oneCReport.fxml")
public class OneCReportController implements Controller {
    @FXML
    public BorderPane anchorPane;
    @FXML
    public Label noReportImported;
    @FXML
    private Button openExportToExcelWindow;
    private Stage stage;
    private final FxWeaver fxWeaver;
    private final OnecImportedRepository onecImportedRepository;
    private final AlertController alertController;
    ArrayList<Object> history;
    private int backCount;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        List<OnecImportedEntity> onecImportedEntities = onecImportedRepository.findAll();


        boolean imported = onecImportedEntities.size() > 0;
        if (!imported) {
            noReportImported.setText("Нет загруженных отчётов");
            noReportImported.setVisible(true);
            openExportToExcelWindow.setDisable(true);
        } else {
            noReportImported.setVisible(false);
            openExportToExcelWindow.setDisable(false);
        }
    }

    public void show(ArrayList<Object> history, int backCount, String title) {
        stage.setTitle(title);
        this.backCount = backCount;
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

    public void openExportToExcelWindow() {
        setExportToExcelStage();
    }

    private void setExportToExcelStage() {

        fxWeaver.loadController(ExportToExcelController.class).show(history, backCount, "Выгрузить в Excel");

    }

    public void openImportOneCReportWindow() {
        setImportOneCReportStage();
    }

    private void setImportOneCReportStage() {

        fxWeaver.loadController(ImportOneCReportController.class).show(history, backCount, "Загрузить 1С файл");

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }


    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }
}
