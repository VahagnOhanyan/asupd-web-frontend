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
import motyrev.domain.RequestEntity;
import motyrev.domain.StatusEntity;
import motyrev.domain.TaskEntity;
import motyrev.domain.TechActEntity;
import motyrev.repo.RequestRepository;
import motyrev.repo.StatusRepository;
import motyrev.repo.TaskRepository;
import motyrev.repo.TechActRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Component
@FxmlView("techAct.fxml")
public class TechActController {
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
    private ComboBox<String> requestBox;
    @FXML
    private TextField txtTechAct;
    @FXML
    private TextArea txtTechActDesc;
    String id = "";
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final RequestRepository requestRepository;
    private final TechActRepository techActRepository;
    RequestEntity requestEntity;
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
        requestBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!requestBox.getSelectionModel().isEmpty()) {
                String requestId = requestBox.getValue().substring(0, requestBox.getValue().indexOf(","));
                Optional<RequestEntity> request = requestRepository.findById(Integer.valueOf(requestId));
                request.ifPresent(entity -> requestEntity = entity);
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
        TechActEntity techAct = techActRepository.findByTechActId(Integer.parseInt(techActId));
        List<TaskEntity> taskList = taskRepository.findByTechActId(techAct);
        double sum = taskList.stream().map(TaskEntity::getTaskPaIntensity).reduce(0.0, Double::sum);
        intensity.setText(String.valueOf(sum));
        techAct.setIntensity(sum);
    }

    public void show(String title, String exemp) {
        formClear();
        statusBox.getItems().addAll(statusRepository.findAll().stream().filter(e -> e.getStatusHierarchy() != null).map(StatusEntity::getStatusName).collect(Collectors.toList()));
        if (title.contains("Добавить")) {
            addData();
        } else {
            setData(exemp);
        }
        btnSave.setText(title);
        stage.setTitle(title);
        stage.showAndWait();
    }

    public void addData() {
        requestBox.getItems().addAll(requestRepository.findAll().stream().map(v -> v.getRequestId() + ", " + v.getRequestNumber()).collect(Collectors.toList()));

    }

    public void saveData(ActionEvent actionEvent) {
        TechActEntity techAct = null;
        if (btnSave.getText().contains("Добавить")) {
            techAct = new TechActEntity();
            techAct.setTechActNumber(txtTechAct.getText());
            techAct.setParentRequestId(requestEntity);
            techAct.setTechActName(requestEntity.getRequestNumber());
        } else {
            techAct = techActRepository.findByTechActId(Integer.parseInt(id));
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
        requestBox.setDisable(true);
        txtTechAct.setDisable(false);
        txtTechActDesc.setDisable(false);
        periodStart.setDisable(false);
        periodEnd.setDisable(false);
        approvedDate.setDisable(false);
        statusBox.setDisable(false);
        intensity.setDisable(false);
        inheritedSwitch.setDisable(false);

        TechActEntity techAct = techActRepository.findByTechActId(Integer.parseInt(id));

        txtTechAct.setText(techAct.getTechActNumber());
        txtTechActDesc.setText(techAct.getTechActDescription());
        if (techAct.getStart() != null) {
            periodStart.setValue(techAct.getStart().toLocalDate());
        }
        if (techAct.getEnd() != null) {
            periodEnd.setValue(techAct.getEnd().toLocalDate());
        }
        if (techAct.getApproved() != null) {
            approvedDate.setValue(techAct.getApproved().toLocalDate());
        }
        if (techAct.getParentRequestId() != null) {
            requestBox.setValue(techAct.getParentRequestId().getRequestNumber());
        }
        if (techAct.getStatusId() != null) {
            statusBox.setValue(techAct.getStatusId().getStatusName());
        }
        if (techAct.getInherited() != null) {
            inheritedSwitch.setSelected(techAct.getInherited());
            intensity.setDisable(inheritedSwitch.isSelected());
        }
        if (techAct.getIntensity() != null) {
            intensity.setText(String.valueOf(techAct.getIntensity()));
        }
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        txtTechAct.clear();
        txtTechActDesc.clear();
        btnSave.setDisable(true);
        requestBox.getSelectionModel().clearSelection();
        requestBox.getItems().clear();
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
