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
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import javax.persistence.PersistenceException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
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
    public TextField intensityTz;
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
    TechActEntity techAct;
    TechActEntity techActOrigin;

    @FXML
    private void initialize() {
        stage = new Stage();

        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setOnCloseRequest(arg0 -> formClear());

        inheritedSwitch.setOnMouseClicked(e -> {
            inheritedSwitch.switchButton();
            intensityTz.setDisable(inheritedSwitch.isSelected());
            if (inheritedSwitch.isSelected()) {
                if (!id.isEmpty()) {
                    calculateIntensityFromTasks();
                }
            } else {
                if (!id.isEmpty()) {
                    System.out.println(techActOrigin.getIntensityTz());
                    intensityTz.setText(techActOrigin.getIntensityTz() == null ? "0.0" : String.valueOf(techActOrigin.getIntensityTz()));
                    techAct.setIntensityTz(Double.valueOf(intensityTz.getText()));
                }
            }
        });
        intensityTz.textProperty().addListener((ov, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.matches("\\d*")) {
                    intensityTz.setText(newValue.replaceAll("[^\\d.?]", ""));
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
            if (newValue.isEmpty()) {
                txtTechActDesc.setDisable(true);
                btnSave.setDisable(true);
            } else {
                txtTechActDesc.setDisable(false);
                approvedDate.setDisable(false);
                periodStart.setDisable(false);
                periodEnd.setDisable(false);
                statusBox.setDisable(false);
                inheritedSwitch.setDisable(false);
                intensityTz.setDisable(false);
                btnSave.setDisable(false);
            }
        });

        txtTechActDesc.setWrapText(true);
    }

    private void calculateIntensityFromTasks() {
        List<TaskEntity> taskList = taskRepository.findByTechActId(techAct);
        double sum = taskList.stream().map(TaskEntity::getTaskTzIntensity).reduce(0.0, Double::sum);
        intensityTz.setText(String.valueOf(sum));
        techAct.setIntensityTz(sum);
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        formClear();
        statusBox.getItems().addAll(statusRepository.findAll().stream().filter(e -> e.getStatusHierarchy() != null).map(StatusEntity::getStatusName).collect(Collectors.toList()));
        if (title.contains("Добавить")) {
            addData();
        } else {
            setData(exemp);
        }
        btnSave.setText("Добавить");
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

    public void addData() {
        techAct = new TechActEntity();
        contractBox.getItems().addAll(contractRepository.findAll().stream().map(v -> v.getContractId() + ", " + v.getContractNumber()).sorted(Comparator.comparing(e -> e.substring(e.indexOf(",")))).collect(Collectors.toList()));

    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        boolean exists = techActRepository.existsByTechActNumberIgnoreCase(txtTechAct.getText());
        if (exists) {
            setAlertStage("Ошибка ввода", "", "Технический акт с таким номером уже существует", AlertController.AlertType.ERROR, null);
            return;
        }
        if (btnSave.getText().contains("Добавить")) {
            techAct = new TechActEntity();
            techAct.setParentContractId(contractEntity);
            techAct.setTechActName(contractEntity.getContractNumber());
        }

        techAct.setTechActNumber(txtTechAct.getText());
        Optional<StatusEntity> status = statusRepository.findByStatusName(statusBox.getValue());
        status.ifPresent(statusEntity -> techAct.setStatusId(statusEntity));
        techAct.setTechActDescription(txtTechActDesc.getText());
        if (periodEnd != null && periodStart != null && periodEnd.getValue() != null && periodStart.getValue() != null) {
            int comparison = periodEnd.getValue().compareTo(periodStart.getValue());
            if (comparison < 0) {
                setAlertStage("Ошибка ввода", null, "Вы ввели не корректное значения для периода: дата начала периода не должна превышать дату конца периода", AlertController.AlertType.ERROR, null);
            }
            if (approvedDate != null) {
                LocalDate approved = approvedDate.getValue();
                if (approved != null) {
                    techAct.setApproved(Date.valueOf(approved));
                }
            }
        }
        techAct.setInherited(inheritedSwitch.isSelected());
        techAct.setIntensityTz(intensityTz.getText() == null ? 0.0 : Double.parseDouble(intensityTz.getText()));

        try {
            techActRepository.save(techAct);
        } catch (DataIntegrityViolationException e) {
            // Handle database constraint violations (e.g., duplicate key)
            log.error("Database constraint violation: {}", e.getMessage());
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            return;
        } catch (OptimisticLockingFailureException e) {
            // Handle concurrent modification issues
            log.error("Optimistic locking failure: {}", e.getMessage());
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            return;
        } catch (PersistenceException e) {
            // Handle other persistence-related errors
            log.error("Persistence error: {}", e.getMessage());
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            return;
        } catch (Exception e) {
            // Catch any other unexpected errors
            log.error("Unexpected error: {}", e.getMessage());
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);
            return;
        }
        actionClose(actionEvent);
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
        intensityTz.setDisable(false);
        inheritedSwitch.setDisable(false);

        Optional<TechActEntity> techActOpt = techActRepository.findById(Integer.parseInt(id));
        Optional<TechActEntity> techActOptOrigin = techActRepository.findById(Integer.parseInt(id));

        if (techActOpt.isPresent() && techActOptOrigin.isPresent()) {
            techActOrigin = techActOptOrigin.get();
            techAct = techActOpt.get();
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
            if (techAct.getParentContractId() != null) {
                contractBox.setValue(techAct.getParentContractId().getContractNumber());
            }
            if (techAct.getStatusId() != null) {
                statusBox.setValue(techAct.getStatusId().getStatusName());
            }
            if (techAct.getInherited() != null) {
                inheritedSwitch.setSelected(techAct.getInherited());
                intensityTz.setDisable(inheritedSwitch.isSelected());
            }
            if (techAct.getIntensityTz() != null) {
                intensityTz.setText(String.valueOf(techAct.getIntensityTz()));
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
        intensityTz.setText(null);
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
