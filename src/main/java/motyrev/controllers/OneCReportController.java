package motyrev.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.domain.OnecImportedEntity;
import motyrev.repo.OnecImportedRepository;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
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
