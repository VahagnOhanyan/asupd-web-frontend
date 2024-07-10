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
import javafx.scene.control.TreeItem;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.domain.*;
import motyrev.repo.RequestRepository;
import motyrev.repo.TaskRepository;
import motyrev.repo.TechActRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.controlsfx.control.ListSelectionView;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("techActLink.fxml")
public class TechActLinkController implements Controller {

    @FXML
    private Button btnSave;
    @FXML
    private ListSelectionView taskView;
    @FXML
    private Label lblTechAct;
    @FXML
    private TextField fldSearch;

    private ObservableList<ObservableList<String>> dataSelectSource = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> dataSelectTarget = FXCollections.observableArrayList();

    private final DBconnection dBconnection;

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final RequestRepository requestRepository;
    private final TechActRepository techActRepository;
    private String techActId;
    private String techActNumber;
    private Integer contractNum;
    private String requestQueryString;
    private final TaskRepository taskRepository;
    private TechActEntity techActEntity;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(400);
        stage.setMinWidth(800);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setOnCloseRequest(arg0 -> formClear());

        taskView.setSourceHeader(new Label("Свободные задачи"));
        taskView.setTargetHeader(new Label("Задачи в ТехАкте"));
        fldSearch.textProperty().addListener((observable, oldValue, newValue) ->
                taskView.getSourceItems().setAll(filterList(dataSelectSource, newValue)));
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

    public void show(ArrayList<Object> history, int backCount, String title, String techActNumber, String techActId) {
        addData(techActNumber, techActId);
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

    public void addData(String techActNumber, String techActId) {
        Optional<TechActEntity> techAct = Optional.empty();
        this.techActNumber = techActNumber;
        this.techActId = techActId;
        if (!techActNumber.isEmpty()) {
            techAct = techActRepository.findByTechActNumber(techActNumber);
        } else if (!techActId.isEmpty()) {
            techAct = techActRepository.findById(Integer.valueOf(techActId));
        }

        if (techAct.isPresent()) {
            techActEntity = techAct.get();
            this.techActId = String.valueOf(techActEntity.getTechActId());
            this.techActNumber = techActEntity.getTechActNumber();
            contractNum = techActEntity.getParentContractId().getContractId();
            if (techActEntity.getParentRequestId() != null) {
                requestQueryString = "= " + techActEntity.getParentRequestId().getRequestId();
            } else {
                requestQueryString = "IS NULL";
            }
            lblTechAct.setText("Номер ТехАкта:  " + this.techActNumber);
        /*Optional<RequestEntity> request = requestRepository.findById(requestNum);
        if (request.isPresent()) {
            ContractEntity contractEntity = request.get().getContractId();
            if (contractEntity != null) {
                List<String> taskList = taskRepository.findByRequestId(request.get()).stream().filter(v -> v.getTechActId().getTechActId() == 0 && v.getProjectId() != null).map(v -> v.getTaskNumber() + ", " + v.getTaskName()).collect(Collectors.toList());
                for (String task :
                        taskList) {

                }
            }
        }*/

            taskView.getSourceItems().setAll(dataSource("SELECT t.task_number, t.task_name FROM public.task t " +
                    "join public.project p on p.project_id = t.project_id " +
                    "join public.contract_project cp on cp.project_id = p.project_id " +
                    "join public.contract c on c.contract_id = cp.contract_id " +
                    /*   "join public.request r on r.contract_id = c.contract_id " +*/
                    "WHERE c.contract_id = " + contractNum + " AND t.tech_act_id IS NULL AND t.request_id " + requestQueryString + " ORDER BY t.task_number ASC"));

            taskView.getTargetItems().setAll(dataTarget("SELECT task_number, task_name FROM public.task " +
                    "WHERE tech_act_id = " + this.techActId + " ORDER BY task_number ASC"));
        }
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());

        if (taskView.getTargetItems().size() != 0) {

            for (Object taskTarget : taskView.getTargetItems()) {

                taskRepository.updateTechActIdByTaskNumber(techActEntity, taskTarget.toString().substring(1, taskTarget.toString().indexOf(",")));
            }
            calculateIntensityFromTasks(techActId);
        }
        if (taskView.getSourceItems().size() != 0) {
            for (Object taskSource : taskView.getSourceItems()) {
                taskRepository.updateTechActIdByTaskNumber(null, taskSource.toString().substring(1, taskSource.toString().indexOf(",")));

            }
            calculateIntensityFromTasks(techActId);
        }
        actionClose(actionEvent);
    }

    private void calculateIntensityFromTasks(String techActId) {
        Optional<TechActEntity> techAct = techActRepository.findByTechActNumber(techActNumber);
        if (techAct.isPresent()) {
            List<TaskEntity> taskList = taskRepository.findByTechActId(techAct.get());
            double sum = taskList.stream().map(TaskEntity::getTaskPaIntensity).reduce(0.0, Double::sum);
            techAct.get().setIntensityTz(sum);
            techActRepository.updateIntensityByTechActId(sum, Integer.parseInt(techActId));
        }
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
         /*   errorAlert.setTitle("Ошибка data");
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

    public void formClear() {
        dataSelectSource.clear();
        dataSelectTarget.clear();
        fldSearch.clear();
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }
}
