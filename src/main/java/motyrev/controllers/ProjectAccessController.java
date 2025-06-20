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
import lombok.extern.slf4j.Slf4j;
import motyrev.domain.ProjectEntity;
import motyrev.repo.ProjectRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.controlsfx.control.ListSelectionView;
import motyrev.code.DBconnection;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

import static org.apache.commons.io.filefilter.FileFilterUtils.filterList;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("projectAccess.fxml")
public class ProjectAccessController implements Controller {
    @FXML
    public TextField fldSearch;
    @FXML
    private Button btnSave;
    @FXML
    private ListSelectionView accessView;
    @FXML
    private Label lblProject;
    String projectNum = null;
    private ObservableList<ObservableList<String>> dataSelectSource = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> dataSelectTarget = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();

    private final DBconnection dBconnection;
    private final DialogController dialogController;
    private final AlertController alertController;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final ProjectRepository projectRepository;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(400);
        stage.setMinWidth(800);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);

        accessView.setSourceHeader(new Label("Без доступа"));
        accessView.setTargetHeader(new Label("Доступ к проекту"));
        fldSearch.textProperty().addListener((observable, oldValue, newValue) ->
                accessView.getSourceItems().setAll(filterList(dataSelectSource, newValue)));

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

    public void show(ArrayList<Object> history, int backCount, String title, String projectNum) {
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        System.out.println("-------------");
        System.out.println("history: " + history);
        System.out.println("backCount: " + backCount);
        System.out.println("-------------");
        addData(projectNum);
        stage.setTitle(title);
        stage.show();
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void addData(String projectNum) {
        this.projectNum = projectNum;
        Optional<ProjectEntity> project = projectRepository.findById(Integer.valueOf(projectNum));
        if (project.isPresent()) {
            lblProject.setText("Название проекта: " + project.get().getProjectName());
            accessView.getSourceItems().setAll(dataSource("SELECT u.user_id_number, u.user_fullname FROM public.user u " +
                    "WHERE u.user_id NOT IN (SELECT ur.user_id FROM public.user ur " +
                    "join public.project_manager pm on pm.user_id = ur.user_id " +
                    "join public.project p on p.project_id = pm.project_id " +
                    "WHERE p.project_id = '" + projectNum + "') AND u.user_fullname != 'super_user' " +
                    "ORDER BY u.user_fullname"));

            accessView.getTargetItems().setAll(dataTarget("SELECT u.user_id_number, u.user_fullname FROM public.user u " +
                    "WHERE u.user_id IN (SELECT ur.user_id FROM public.user ur " +
                    "join public.project_manager pm on pm.user_id = ur.user_id " +
                    "join public.project p on p.project_id = pm.project_id " +
                    "WHERE p.project_id = '" + projectNum + "') AND u.user_fullname != 'super_user' " +
                    "ORDER BY u.user_fullname"));
        }
    }

    private ObservableList dataSource(String k) {
        return data("source", k);
    }

    private ObservableList dataTarget(String k) {
        return data("target", k);
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        dBconnection.openDB();
        try {
            dBconnection.getStmt().executeUpdate("DELETE FROM public.project_manager " +
                    "WHERE project_id = '" + projectNum + "'");

            if (accessView.getTargetItems().size() != 0) {
                for (Object access : accessView.getTargetItems()) {

                    dBconnection.getStmt().executeUpdate("INSERT INTO public.project_manager (project_id, user_id) VALUES " +
                            "('" + projectNum + "', (SELECT user_id FROM public.user WHERE user_id_number = '" + access.toString().substring(1, access.toString().indexOf(",")) + "'))");
                }
            }

            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();

        actionClose(actionEvent);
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
            if (type.equals("target")) {
                dataSelectTarget.clear();
            }
            if (type.equals("source")) {
                dataSelectSource.clear();
            }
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
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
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
        projectNum = null;

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }

}
