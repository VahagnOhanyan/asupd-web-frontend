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
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.code.custom.ListButtonCell;
import motyrev.domain.ContractEntity;
import motyrev.domain.RequestEntity;
import motyrev.domain.TaskEntity;
import motyrev.domain.TechActEntity;
import motyrev.repo.ContractRepository;
import motyrev.repo.RequestRepository;
import motyrev.repo.TaskRepository;
import motyrev.repo.TechActRepository;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.controlsfx.control.ListSelectionView;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("requestLink.fxml")
public class RequestLinkController implements Controller {


    @FXML
    private Button btnSave;
    @FXML
    private ListSelectionView<String> taskView;
    @FXML
    public ListSelectionView<String> techActView;
    @FXML
    private Label lblRequest;
    @FXML
    private TextField fldSearch;

    String requestNum = null;
    String requestNumber = null;
    String contractId = null;


    private final FxWeaver fxWeaver;
    private final DialogController dialogController;
    private final AlertController alertController;

    private ObservableList<String> dataSelectSource = FXCollections.observableArrayList();
    private ObservableList<String> dataSelectSourceTA = FXCollections.observableArrayList();
    private ObservableList<String> dataSelectTarget = FXCollections.observableArrayList();
    private ObservableList<String> dataSelectTargetTA = FXCollections.observableArrayList();

    private final DBconnection dBconnection;

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final TechActRepository techActRepository;
    private final RequestRepository requestRepository;
    private final ContractRepository contractRepository;
    private final TaskRepository taskRepository;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(400);
        stage.setMinWidth(1000);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setOnCloseRequest(arg0 -> formClear());
        techActView.setVisible(ContextController.authorities.containsKey("readTechActs") && ContextController.authorities.get("readTechActs") == 1);

        taskView.setSourceHeader(new Label("Свободные задачи"));
        taskView.setTargetHeader(new Label("Задачи в заявке"));

        fldSearch.textProperty().addListener((observable, oldValue, newValue) ->
                taskView.getSourceItems().setAll(filterList(dataSelectSource, newValue)));
        techActView.setSourceHeader(new Label("Свободные ТехАкты"));
        techActView.setTargetHeader(new Label("ТехАкты в заявке"));

    }

    private ObservableList<String> filterList(ObservableList<String> list, String searchText) {
        System.out.println("list :" + list);
        System.out.println("searchText :" + searchText);
        ObservableList<String> filteredList = FXCollections.observableArrayList();
        if (searchText.trim().isEmpty()) {
            return list;
        }
        for (String l : list) {

            if (l.toLowerCase().contains(searchText.toLowerCase())) {
                filteredList.add(l);

            }
        }
        return filteredList;
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        addData(exemp);
        stage.setTitle(title);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        stage.showAndWait();


    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void addData(String requestNum) {

        dBconnection.openDB();
        dBconnection.query("select request_number from request r WHERE r.request_id = " + requestNum);
        try {
            while (dBconnection.getRs().next()) {
                requestNumber = dBconnection.getRs().getString(1);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }

        this.requestNum = requestNum;
        Optional<RequestEntity> request = requestRepository.findById(Integer.valueOf(requestNum));
        request.ifPresent(requestEntity -> requestNumber = requestEntity.getRequestNumber());
        request.ifPresent(requestEntity -> contractId = String.valueOf(requestEntity.getContractId().getContractId()));
        lblRequest.setText("Номер заявки: " + requestNumber);

        taskView.getSourceItems().setAll(dataSource("task", "SELECT t.task_number, t.task_name FROM public.task t " +
                "join public.project p on p.project_id = t.project_id " +
                "join public.contract_project cp on cp.project_id = p.project_id " +
                "join public.contract c on c.contract_id = cp.contract_id " +
                "join public.request r on r.contract_id = c.contract_id " +
                "WHERE r.request_id = '" + requestNum + "' AND t.request_id IS NULL AND t.tech_act_id IS NULL " + "ORDER BY t.task_number ASC"));

        taskView.getTargetItems().setAll(dataTarget("task", "SELECT task_number, task_name FROM public.task " +
                "WHERE request_id = '" + requestNum + "' " + "ORDER BY task_number ASC"));

        // techActView.setOnMouseClicked(event -> setTechActLinkStage(requestNum));
       /* Optional<ContractEntity> contract = contractRepository.findById(Integer.valueOf(contractId));
        if (contract.isPresent()) {
            List<String> techActs = techActRepository.findByParentContractIdAndParentRequestIdOrderByTechActNumberAsc(contract.get(), null).stream().map(v -> v.getTechActNumber() + ", " + v.getTechActName()).collect(Collectors.toList());
            for (String ta :
                    techActs) {
                techActView.getSourceItems().add(ta);

            }

        }*/
        dBconnection.queryClose();
        dBconnection.closeDB();

        techActView.getSourceItems().setAll(dataSource("techAct",
                "SELECT ta.tech_act_number, ta.tech_act_name FROM public.tech_act ta " +
                        "left join public.task t on t.tech_act_id = ta.tech_act_id " +
                        "left join public.project p on p.project_id = t.project_id " +
                        "left join public.contract_project cp on cp.project_id = p.project_id " +
                        "left join public.contract c on c.contract_id = cp.contract_id " +
                        "left join public.request r on r.contract_id = c.contract_id " +
                        "WHERE ta.parent_contract_id = '" + contractId + "' AND ta.parent_request_id IS NULL " +
                        "GROUP BY ta.tech_act_number, ta.tech_act_name " +
                        "ORDER BY ta.tech_act_number ASC"));
        Optional<RequestEntity> req = requestRepository.findById(Integer.valueOf(requestNum));
        if (req.isPresent()) {
            List<String> techActs = techActRepository.findByParentRequestIdOrderByTechActNumberAsc(req.get()).stream().map(v -> v.getTechActNumber() + ", " + v.getTechActName()).collect(Collectors.toList());
            for (String ta :
                    techActs) {
                techActView.getTargetItems().add(ta);

            }
        }
        //   techActView.setCellFactory(param -> new ListButtonCell(fxWeaver));

        techActView.getTargetItems().setAll(dataTarget("techAct", "SELECT ta.tech_act_number, ta.tech_act_name FROM public.tech_act ta " +
                "WHERE ta.parent_request_id = '" + requestNum + "' " + "ORDER BY ta.tech_act_number ASC"));
        //   techActView.setOnMouseClicked(event -> setTechActLinkStage(requestNum));

       /* techActView.sourceItemsProperty().addListener((observable, oldValue, newValue) -> {
            setTechActLinkStage(requestNum);

        });*/
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        dBconnection.openDB();
        try {
            if (!taskView.getTargetItems().isEmpty()) {
                for (String taskTarget : taskView.getTargetItems()) {
                    String taskNumber = taskTarget.substring(0, taskTarget.indexOf(","));
                    System.out.println(taskNumber);
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET request_id = '" + requestNum + "' " +
                            "WHERE task_number = '" + taskNumber + "'");
                }
            }

            dBconnection.getC().commit();

            if (taskView.getSourceItems().size() != 0) {
                for (String taskSource : taskView.getSourceItems()) {
                    String taskNumber = taskSource.substring(0, taskSource.indexOf(","));
                    System.out.println(taskNumber);
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET request_id = default " +
                            "WHERE task_number = '" + taskNumber + "'");
                }
            }

            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        try {
            if (!techActView.getTargetItems().isEmpty()) {
                System.out.println("techActView.getTargetItems(): " + techActView.getTargetItems());
                for (String techActTarget : techActView.getTargetItems()) {
                    Optional<RequestEntity> request = requestRepository.findById(Integer.valueOf(requestNum));
                    if (request.isPresent()) {
                        String techActNumber = techActTarget.substring(0, techActTarget.indexOf(","));
                        System.out.println(techActNumber);
                        Optional<TechActEntity> techAct = techActRepository.findByTechActNumber(techActNumber);
                        if (techAct.isPresent()) {
                            techActRepository.updateParentRequestIdByTechActNumber(request.get(), techAct.get().getTechActNumber());
                            List<TaskEntity> tasksList = taskRepository.findByTechActId(techAct.get());
                            for (TaskEntity t :
                                    tasksList) {
                                taskRepository.updateRequestIdByTaskNumber(request.get(), t.getTaskNumber());
                            }
                        }
                    }

                }
            }

            dBconnection.getC().commit();

            if (!techActView.getSourceItems().isEmpty()) {
                for (String techActSource : techActView.getSourceItems()) {
                    String techActNumber = techActSource.substring(0, techActSource.indexOf(","));
                    System.out.println(techActNumber);
                    Optional<TechActEntity> techAct = techActRepository.findByTechActNumber(techActNumber);
                    if (techAct.isPresent()) {
                        techActRepository.updateParentRequestIdByTechActNumber(null, techAct.get().getTechActNumber());
                        List<TaskEntity> tasksList = taskRepository.findByTechActId(techAct.get());
                        for (TaskEntity t :
                                tasksList) {
                            taskRepository.updateRequestIdByTaskNumber(null, t.getTaskNumber());
                        }
                    }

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

    private ObservableList dataSource(String table, String k) {
        return data(table, "source", k);
    }

    private ObservableList dataTarget(String table, String k) {
        return data(table, "target", k);
    }

    private ObservableList data(String table, String type, String k) {
        if (table.equals("techAct")) {
            if (type.equals("target")) {
                dataSelectTargetTA.clear();
            }
            if (type.equals("source")) {
                dataSelectSourceTA.clear();
            }
        } else if (table.equals("task")) {
            if (type.equals("target")) {
                dataSelectTarget.clear();
            }
            if (type.equals("source")) {
                dataSelectSource.clear();
            }
        }
        try {
            dBconnection.openDB();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                if (table.equals("task")) {

                    if (type.equals("target")) {
                        dataSelectTarget.add(dBconnection.getRs().getString(1) + ", " + dBconnection.getRs().getString(2));
                    }
                    if (type.equals("source")) {
                        dataSelectSource.add(dBconnection.getRs().getString(1) + ", " + dBconnection.getRs().getString(2));
                    }
                } else if (table.equals("techAct")) {
                    if (type.equals("target")) {
                        dataSelectTargetTA.add(dBconnection.getRs().getString(1) + ", " + dBconnection.getRs().getString(2));
                    }
                    if (type.equals("source")) {
                        dataSelectSourceTA.add(dBconnection.getRs().getString(1) + ", " + dBconnection.getRs().getString(2));
                    }
                }
            }

            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        if (table.equals("techAct")) {
            if (type.equals("target")) {
                return dataSelectTargetTA;
            }
            if (type.equals("source")) {
                return dataSelectSourceTA;
            }
        } else if (table.equals("task")) {
            if (type.equals("target")) {
                return dataSelectTarget;
            }
            if (type.equals("source")) {
                return dataSelectSource;
            }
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
        dataSelectSource.clear();
        dataSelectTarget.clear();
        fldSearch.clear();
        requestNum = null;
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }
}
