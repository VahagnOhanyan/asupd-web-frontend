package motyrev.controllers;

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
import motyrev.code.custom.ToggleSwitchCustom;
import motyrev.domain.ContractEntity;
import motyrev.domain.StatusEntity;
import motyrev.domain.TaskEntity;
import motyrev.domain.TechActEntity;
import motyrev.repo.ContractRepository;
import motyrev.repo.StatusRepository;
import motyrev.repo.TaskRepository;
import motyrev.repo.TechActRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Component
@FxmlView("techAct.fxml")
public class TechActController implements Controller {
    @FXML
    public DatePicker periodStart;
    @FXML
    public DatePicker periodEnd;
    @FXML
    public DatePicker approvedDate;
    @FXML
    public ToggleSwitchCustom inheritedSwitch;
    @FXML
    public ComboBox<String> statusBox;
    @FXML
    public TextField intensity;
    @FXML
    private Button btnSave;
    @FXML
    private ComboBox<String> contractBox;
    @FXML
    private TextField txtTechAct;
    @FXML
    private TextArea txtTechActDesc;
    String id = "";
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final ContractRepository contractRepository;
    private final TechActRepository techActRepository;
    ContractEntity contractEntity;
    private final StatusRepository statusRepository;
    private final TaskRepository taskRepository;
    private final AlertController alertController;


    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setOnCloseRequest(arg0 -> formClear());

        inheritedSwitch.setOnMouseClicked(e -> {
            inheritedSwitch.switchButton();
            intensity.setDisable(inheritedSwitch.isSelected());
            if (inheritedSwitch.isSelected()) {
                if (!id.equals("")) {
                    calculateIntensityFromTasks(id);
                }
            }
        });
        intensity.textProperty().addListener((ov, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.matches("\\d*")) {
                    intensity.setText(newValue.replaceAll("[^\\d.?]", ""));
                }
            }
        });
        contractBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!contractBox.getSelectionModel().isEmpty()) {
                String contractId = contractBox.getValue().substring(0, contractBox.getValue().indexOf(","));
                Optional<ContractEntity> contract = contractRepository.findById(Integer.valueOf(contractId));
                contract.ifPresent(entity -> contractEntity = entity);
                txtTechAct.setDisable(false);

            }

        });

        txtTechAct.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                txtTechActDesc.setDisable(true);
                btnSave.setDisable(true);
            } else {
                txtTechActDesc.setDisable(false);
                approvedDate.setDisable(false);
                periodStart.setDisable(false);
                periodEnd.setDisable(false);
                statusBox.setDisable(false);
                inheritedSwitch.setDisable(false);
                intensity.setDisable(false);
                btnSave.setDisable(false);
            }
        });

        txtTechActDesc.setWrapText(true);
    }

    private void calculateIntensityFromTasks(String techActId) {
        Optional<TechActEntity> techAct = techActRepository.findById(Integer.parseInt(techActId));
        if (techAct.isPresent()) {
            List<TaskEntity> taskList = taskRepository.findByTechActId(techAct.get());
            double sum = taskList.stream().map(TaskEntity::getTaskTzIntensity).reduce(0.0, Double::sum);
            intensity.setText(String.valueOf(sum));
            techAct.get().setIntensity(sum);
        }
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        formClear();
        statusBox.getItems().addAll(statusRepository.findAll().stream().filter(e -> e.getStatusHierarchy() != null).map(StatusEntity::getStatusName).collect(Collectors.toList()));
        if (title.contains("Добавить")) {
            addData();
        } else {
            setData(exemp);
        }
        btnSave.setText(title);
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

    public void addData() {
        contractBox.getItems().addAll(contractRepository.findAll().stream().map(v -> v.getContractId() + ", " + v.getContractNumber()).sorted(Comparator.comparing(e -> e.substring(e.indexOf(",")))).collect(Collectors.toList()));

    }

    public void saveData(ActionEvent actionEvent) {
        TechActEntity techAct = null;
        if (btnSave.getText().contains("Добавить")) {
            techAct = new TechActEntity();
            techAct.setTechActNumber(txtTechAct.getText());
            techAct.setParentContractId(contractEntity);
            techAct.setTechActName(contractEntity.getContractNumber());
        } else {
            Optional<TechActEntity> techActOpt = techActRepository.findById(Integer.parseInt(id));
            if (techActOpt.isPresent()) {
                techAct = techActOpt.get();
            }
        }
        Optional<StatusEntity> status = statusRepository.findByStatusName(statusBox.getValue());
        if (status.isPresent()) {
            techAct.setStatusId(status.get());
        }
        techAct.setTechActDescription(txtTechActDesc.getText());
        LocalDate start = periodStart.getValue();
        if (start != null) {
            techAct.setStart(Date.valueOf(start));
        }
        LocalDate end = periodEnd.getValue();
        if (end != null) {
            techAct.setEnd(Date.valueOf(end));
        }
        int comparison = periodEnd.getValue().compareTo(periodStart.getValue());
        if (comparison < 0) {
            setAlertStage(null, null, "Вы ввели не корректное значения для периода: дата начала периода не должна превышать дату конца периода", AlertController.AlertType.ERROR, null);

        } else {
            LocalDate approved = approvedDate.getValue();
            if (approved != null) {
                techAct.setApproved(Date.valueOf(approved));
            }
            techAct.setInherited(inheritedSwitch.isSelected());
            if (intensity.getText() != null) {
                techAct.setIntensity(Double.valueOf(intensity.getText()));
            }

            techActRepository.save(techAct);

            actionClose(actionEvent);
        }
    }

    public void setData(String id) {
        this.id = id;
        contractBox.setDisable(true);
        txtTechAct.setDisable(false);
        txtTechActDesc.setDisable(false);
        periodStart.setDisable(false);
        periodEnd.setDisable(false);
        approvedDate.setDisable(false);
        statusBox.setDisable(false);
        intensity.setDisable(false);
        inheritedSwitch.setDisable(false);

        Optional<TechActEntity> techAct = techActRepository.findById(Integer.parseInt(id));
        if (techAct.isPresent()) {
            txtTechAct.setText(techAct.get().getTechActNumber());
            txtTechActDesc.setText(techAct.get().getTechActDescription());
            if (techAct.get().getStart() != null) {
                periodStart.setValue(techAct.get().getStart().toLocalDate());
            }
            if (techAct.get().getEnd() != null) {
                periodEnd.setValue(techAct.get().getEnd().toLocalDate());
            }
            if (techAct.get().getApproved() != null) {
                approvedDate.setValue(techAct.get().getApproved().toLocalDate());
            }
            if (techAct.get().getParentContractId() != null) {
                contractBox.setValue(techAct.get().getParentContractId().getContractNumber());
            }
            if (techAct.get().getStatusId() != null) {
                statusBox.setValue(techAct.get().getStatusId().getStatusName());
            }
            if (techAct.get().getInherited() != null) {
                inheritedSwitch.setSelected(techAct.get().getInherited());
                intensity.setDisable(inheritedSwitch.isSelected());
            }
            if (techAct.get().getIntensity() != null) {
                intensity.setText(String.valueOf(techAct.get().getIntensity()));
            }
        }
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        txtTechAct.clear();
        txtTechActDesc.clear();
        btnSave.setDisable(true);
        contractBox.getSelectionModel().clearSelection();
        contractBox.getItems().clear();
        periodStart.setValue(null);
        periodEnd.setValue(null);
        approvedDate.setValue(null);
        intensity.setText(null);
        inheritedSwitch.setSelected(false);
        id = "";

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        formClear();
        stage.hide();
    }

}
