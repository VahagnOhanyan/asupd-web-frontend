package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.custom.ToggleSwitchCustom;
import motyrev.domain.*;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import motyrev.code.DBconnection;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.time.LocalDate.parse;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("task.fxml")
public class TaskController implements Controller {
    @FXML
    public ComboBox statusBox;
    @FXML
    public Label statusLabel;
    @FXML
    public Label countLabel;
    @FXML
    public Spinner<Integer> countSpinner;
    public ToggleSwitchCustom indPlanSwitch;
    @FXML
    private Button btnSave;
    @FXML
    private ComboBox<ComboLine> customerBox;
    @FXML
    private ComboBox<ComboLine> contractBox;
    @FXML
    private ComboBox<ComboLine> projectBox;
    @FXML
    private ComboBox uomBox;
    @FXML
    private TextField txtTask;
    @FXML
    private TextField txtPA;
    @FXML
    private TextField txtTZ;
    @FXML
    private TextField txt_uom_plan;
    @FXML
    private TextField txt_uom_fact;
    @FXML
    private DatePicker taskDate;
    @FXML
    private TextArea txtAreaName;
    @FXML
    private TextArea txtAreaDesc;
    @FXML
    private ToggleSwitchCustom outCheck;
    private Boolean out = false;
    private String exemp = null;


    private final DialogController dialogController;
    private final AlertController alertController;

    LocalDate taskCurrentDate = null;

    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();

    //массивы заполнения филтров перспективы задач
    private ObservableList<ObservableList> customers = FXCollections.observableArrayList();
    private ObservableList<ObservableList> contracts = FXCollections.observableArrayList();
    private ObservableList<ObservableList> projects = FXCollections.observableArrayList();

    private final DBconnection dBconnection;

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final TaskRepository taskRepository;
    private final TaskUomRepository taskUomRepository;
    private final ProjectRepository projectRepository;
    private final ContractRepository contractRepository;
    private final CustomerRepository customerRepository;
    private final ContractProjectRepository contractProjectRepository;
    private final StatusRepository statusRepository;
    private int amount = 1;
    private final TaskExecutorRepository taskExecutorRepository;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        txtAreaName.setWrapText(true);
        txtAreaDesc.setWrapText(true);


        projectBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!projectBox.getSelectionModel().isEmpty()) {
                txtTask.setDisable(false);
            } else {
                txtTask.setDisable(true);
            }

        });

        uomBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!uomBox.getSelectionModel().isEmpty()) {
                txt_uom_plan.setDisable(false);
                txt_uom_fact.setDisable(false);
            } else {
                txt_uom_plan.setDisable(true);
                txt_uom_fact.setDisable(true);
            }

        });
        statusBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!statusBox.getSelectionModel().isEmpty()) {
                btnSave.setDisable(false);
            } else {
                btnSave.setDisable(true);
            }

        });
        countSpinner.valueProperty().addListener((observable, oldValue, newValue) -> {
            amount = newValue;
        });

        EventHandler<ActionEvent> customerEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                ObservableList<ComboLine> values_p = FXCollections.observableArrayList();
                for (ObservableList<String> project : projects)
                    if (null != customerBox.getValue() && project.get(1).equals(customerBox.getValue().getValue()))
                        values_p.add(new ComboLine(project.get(0), project.get(1) + " / " + project.get(2) + " / " + project.get(3)));
                projectBox.setItems(values_p);

                ObservableList<ComboLine> values_c = FXCollections.observableArrayList();
                for (ObservableList<String> contract : contracts)
                    if (null != customerBox.getValue() && contract.get(2).equals(customerBox.getValue().getId()))
                        values_c.add(new ComboLine(contract.get(0), contract.get(1)));
                contractBox.setItems(values_c);
                projectBox.getSelectionModel().select(null);
            }
        };
        customerBox.setOnAction(customerEvent);
        customerBox.setConverter(new StringConverter<ComboLine>() {
            @Override
            public String toString(ComboLine object) {
                return object.getValue();
            }

            @Override
            public ComboLine fromString(String string) {
                return customerBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });

        EventHandler<ActionEvent> contractEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                ObservableList<ComboLine> values_p = FXCollections.observableArrayList();
                for (ObservableList<String> project : projects)
                    if (null != contractBox.getValue() && project.get(2).equals(contractBox.getValue().getValue()))
                        values_p.add(new ComboLine(project.get(0), project.get(1) + " / " + project.get(2) + " / " + project.get(3)));
                projectBox.setItems(values_p);
                projectBox.getSelectionModel().select(null);
            }
        };
        contractBox.setOnAction(contractEvent);
        contractBox.setConverter(new StringConverter<ComboLine>() {
            @Override
            public String toString(ComboLine object) {
                return object.getValue();
            }

            @Override
            public ComboLine fromString(String string) {
                return contractBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });


        projectBox.setConverter(new StringConverter<ComboLine>() {
            @Override
            public String toString(ComboLine object) {
                return object.getValue();
            }

            @Override
            public ComboLine fromString(String string) {
                return projectBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });

        txtPA.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & txtPA.getText().equalsIgnoreCase("")) {
                txtPA.setText("0");
            }
        });

        txtTZ.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & txtTZ.getText().equalsIgnoreCase("")) {
                txtTZ.setText("0");
            }
        });

        txt_uom_plan.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & txt_uom_plan.getText().equalsIgnoreCase("")) {
                txt_uom_plan.setText("0");
            }
        });

        txt_uom_fact.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & txt_uom_fact.getText().equalsIgnoreCase("")) {
                txt_uom_fact.setText("0");
            }
        });

        uomBox.disableProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & !uomBox.getSelectionModel().isEmpty()) {
                txt_uom_plan.setDisable(false);
                txt_uom_fact.setDisable(false);
            } else {
                txt_uom_plan.setDisable(true);
                txt_uom_fact.setDisable(true);
            }

        });

        txtTask.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                txtAreaName.setDisable(true);
                txtAreaDesc.setDisable(true);
                btnSave.setDisable(true);
            } else {
                txtAreaName.setDisable(false);
                txtAreaDesc.setDisable(false);
            }
        });
        txtAreaName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                taskDate.setDisable(true);
                txtPA.setDisable(true);
                txtTZ.setDisable(true);
                outCheck.setDisable(true);
                uomBox.setDisable(true);
            } else {
                taskDate.setDisable(false);
                txtPA.setDisable(false);
                txtTZ.setDisable(false);
                outCheck.setDisable(false);
                uomBox.setDisable(indPlanSwitch.isSelected());
            }
        });

        txtAreaName.disableProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & !txtAreaName.getText().equals("")) {
                taskDate.setDisable(false);
                txtPA.setDisable(false);
                txtTZ.setDisable(false);
                outCheck.setDisable(false);
                uomBox.setDisable(indPlanSwitch.isSelected());
            } else {
                taskDate.setDisable(true);
                txtPA.setDisable(true);
                txtTZ.setDisable(true);
                outCheck.setDisable(true);
                uomBox.setDisable(true);
            }
        });

        outCheck.setOnMouseClicked(e -> {
            outCheck.switchButton();
            System.out.println("outCheck.isSelected(): " + outCheck.isSelected());
            if (outCheck.isSelected()) {
                out = true;
            } else {
                out = false;
            }
        });
        indPlanSwitch.setOnMouseClicked(e -> {
            indPlanSwitch.switchButton();
            txtTZ.setDisable(indPlanSwitch.isSelected());
            txtPA.setDisable(indPlanSwitch.isSelected());
            txt_uom_plan.setDisable(indPlanSwitch.isSelected());
            txt_uom_fact.setDisable(indPlanSwitch.isSelected());
            uomBox.setDisable(indPlanSwitch.isSelected());


        });
        taskDate.valueProperty().addListener(observable -> {
            btnSave.setDisable(false);
        });

        taskDate.disableProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue & taskDate.getValue() != null) {
                btnSave.setDisable(false);
            } else {
                btnSave.setDisable(true);
            }
        });

    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        formClear();

        customers.clear();
        contracts.clear();
        projects.clear();
        if (ContextController.role.equalsIgnoreCase("Super_user") || ContextController.role.equalsIgnoreCase("Admin") || ContextController.role.equalsIgnoreCase("АУП")) {
            customers.addAll(data("SELECT cr.customer_id, cr.customer_name FROM public.customer cr ORDER BY cr.customer_name"));
            contracts.addAll(data("SELECT c.contract_id, c.contract_number, c.customer_id FROM public.contract c ORDER BY c.contract_number"));
            projects.addAll(data("SELECT p.project_id, cr.customer_name, c.contract_number, p.project_name FROM public.project p " +
                    "join public.customer cr on cr.customer_id = p.customer_id " +
                    "join public.contract_project cp on cp.project_id = p.project_id " +
                    "join public.contract c on c.contract_id = cp.contract_id " +
                    "ORDER BY cr.customer_name, c.contract_number, p.project_name"));
        } else {
            projects.addAll(data("SELECT p.project_id, cr.customer_name, c.contract_number, p.project_name, c.contract_id, cr.customer_id FROM public.project p " +
                    "join public.customer cr on cr.customer_id = p.customer_id " +
                    "join public.contract_project cp on cp.project_id = p.project_id " +
                    "join public.contract c on c.contract_id = cp.contract_id " +
                    "join public.project_manager pm on pm.project_id = p.project_id " +
                    "join public.user u on u.user_id = pm.user_id " +
                    "WHERE u.user_fullname = '" + ContextController.who + "' " +
                    "ORDER BY cr.customer_name, c.contract_number, p.project_name"));

            for (ObservableList<String> project : projects) {
                ObservableList<String> line = FXCollections.observableArrayList();
                line.add(project.get(5));
                line.add(project.get(1));
                customers.add(line);
            }
            Collection customers_distinct = customers.stream()
                    .filter(distinctByKey(p -> p.get(0)))
                    .collect(Collectors.toList());
            customers.clear();
            customers.addAll(customers_distinct);

            for (ObservableList<String> project : projects) {
                ObservableList<String> line = FXCollections.observableArrayList();
                line.add(project.get(4));
                line.add(project.get(2));
                line.add(project.get(5));
                contracts.add(line);
            }
            Collection contracts_distinct = contracts.stream()
                    .filter(distinctByKey(p -> p.get(0)))
                    .collect(Collectors.toList());
            contracts.clear();
            contracts.addAll(contracts_distinct);
        }
        for (ObservableList<String> customer : customers)
            customerBox.getItems().add(new ComboLine(customer.get(0), customer.get(1)));

        for (ObservableList<String> contract : contracts)
            contractBox.getItems().add(new ComboLine(contract.get(0), contract.get(1)));

        for (ObservableList<String> project : projects)
            projectBox.getItems().add(new ComboLine(project.get(0), project.get(1) + " / " + project.get(2) + " / " + project.get(3)));


        if (title.contains("Добавить")) {
            addData();
        } else {
            setData(exemp, title);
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

    public void addData() {

        uomBox.getItems().addAll(data("SELECT task_uom_name FROM public.task_uom " +
                "ORDER BY task_uom_id"));
    }

    public void setData(String exemp, String title) {
        //formClear();
        this.exemp = exemp;

        uomBox.getItems().addAll(data("SELECT task_uom_name FROM public.task_uom " +
                "ORDER BY task_uom_id"));

        dataEdit("SELECT t.task_number, t.task_name, t.task_description, t.task_income_date, t.task_pa_intensity, t.task_tz_intensity, t.task_out, tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.project_id, t.status_id, t.has_ind_plan FROM public.task t " +
                "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                "WHERE task_id = '" + exemp + "'");

        projectBox.setDisable(false);
        txtTask.setDisable(false);
        txtAreaName.setDisable(false);
        txtAreaDesc.setDisable(false);
        taskDate.setDisable(false);
        outCheck.setDisable(false);
        txtPA.setDisable(false);
        txtTZ.setDisable(false);
        btnSave.setDisable(false);

        if (title.equals("Изменить")) {
            statusLabel.setVisible(false);
            statusBox.setVisible(false);
            countLabel.setVisible(false);
            countSpinner.setVisible(false);
            btnSave.setText("Изменить");
        } else {
            amount = 1;
            countLabel.setVisible(true);
            countSpinner.setVisible(true);


            statusLabel.setVisible(true);
            statusBox.getItems().addAll(statusRepository.findAll().stream().filter(s -> s.getStatusHierarchy() != null).map(StatusEntity::getStatusName).collect(Collectors.toList()));
            Optional<StatusEntity> status = statusRepository.findByStatusHierarchy(2);
            status.ifPresent(statusEntity -> statusBox.setValue(statusEntity.getStatusName()));
            btnSave.setText("Клонировать");
        }
        /*Optional<ProjectEntity> project = projectRepository.findById(Integer.valueOf(data.get(0).get(10).toString()));
        project.ifPresent(projectEntity -> {
            Optional<CustomerEntity> customer = customerRepository.findById(project.get().getCustomerId().getCustomerId());
            if (customer.isPresent()) {
                ContractProjectEntity contractProject = contractProjectRepository.findByProjectId(project.get());
                ContractEntity contract = contractProject.getContractId();
                
                projectBox.setValue("[" + projectEntity.getProjectId() + "," + customer.get().getCustomerName() + ", " + contract.getContractNumber() + ", " + projectEntity.getProjectName() + "]");
                txtTask.setDisable(false);
            }

        });*/

        for (ObservableList<String> project : projects)
            if (project.get(0).equals(data.get(0).get(10)))
                projectBox.getSelectionModel().select(new ComboLine(project.get(0), project.get(1) + " / " + project.get(2) + " / " + project.get(3)));

        txtTask.setText(data.get(0).get(0).toString());
        txtAreaName.setText(data.get(0).get(1).toString());
        txtAreaDesc.setText(data.get(0).get(2).toString());
        taskCurrentDate = parse(data.get(0).get(3).toString());
        taskDate.setValue(taskCurrentDate);

        txtPA.setText(data.get(0).get(4).toString());
        txtTZ.setText(data.get(0).get(5).toString());

        if (data.get(0).get(6).toString().equalsIgnoreCase("t")) {
            out = true;
            outCheck.setSelected(true);
        } else {
            out = false;
            outCheck.setSelected(false);
        }

        if (data.get(0).get(12) != null && data.get(0).get(12).toString().equalsIgnoreCase("t")) {
            indPlanSwitch.setSelected(true);

        } else {
            indPlanSwitch.setSelected(false);
        }


        if (!(data.get(0).get(7) == null)) {
            uomBox.getSelectionModel().select("[" + data.get(0).get(7).toString() + "]");
        }

        if (!(data.get(0).get(8) == null)) {
            txt_uom_plan.setText(data.get(0).get(8).toString());
        } else {
            txt_uom_plan.setText("0");
        }

        if (!(data.get(0).get(9) == null)) {
            txt_uom_fact.setText(data.get(0).get(9).toString());
        } else {
            txt_uom_fact.setText("0");
        }

        txt_uom_plan.setDisable(false);
        txt_uom_fact.setDisable(false);
        txtTZ.setDisable(indPlanSwitch.isSelected());
        txtPA.setDisable(indPlanSwitch.isSelected());
        txt_uom_plan.setDisable(indPlanSwitch.isSelected());
        txt_uom_fact.setDisable(indPlanSwitch.isSelected());
        uomBox.setDisable(indPlanSwitch.isSelected());
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        dBconnection.openDB();
        try {
            if (btnSave.getText().equals("Добавить")) {
                if (uomBox.getSelectionModel().isEmpty()) {
                    System.out.println("taskName: " + txtAreaName.getText());
                    String taskName = txtAreaName.getText().replaceAll("'", "''");
                    dBconnection.getStmt().execute("INSERT INTO public.task (task_number, task_name, task_description, status_id, task_income_date, project_id, task_pa_intensity, task_tz_intensity, task_out, has_ind_plan, user_id, create_date) VALUES " +
                            "('" + txtTask.getText().replace("Т", "T") + "', '" + taskName + "', '" + txtAreaDesc.getText() + "', " +
                            "(SELECT status_id FROM public.status s " +
                            "join public.status_type st on st.status_type_id = s.status_type " +
                            "WHERE s.status_name = 'в работе' AND st.status_type_name = 'tasks'), " +
                            "'" + taskDate.getValue() + "', " +
                            "'" + projectBox.getSelectionModel().getSelectedItem().getId() + "', " +
                            "'" + txtPA.getText() + "', '" + txtTZ.getText() + "', '" + out + "', " +
                            "'" + indPlanSwitch.isSelected() + "', " +
                            "'" + ContextController.who_id + "'," +
                            " CURRENT_DATE " + ")");
                } else {
                    dBconnection.getStmt().execute("INSERT INTO public.task (task_number, task_name, task_description, status_id, task_income_date, project_id, task_pa_intensity, task_tz_intensity, task_out, task_uom_id, task_unit_plan, task_unit_fact, has_ind_plan, user_id, create_date) VALUES " +
                            "('" + txtTask.getText().replace("Т", "T") + "', '" + txtAreaName.getText() + "', '" + txtAreaDesc.getText() + "', " +
                            "(SELECT status_id FROM public.status s " +
                            "join public.status_type st on st.status_type_id = s.status_type " +
                            "WHERE s.status_name = 'в работе' AND st.status_type_name = 'tasks'), " +
                            "'" + taskDate.getValue() + "', " +
                            "'" + projectBox.getSelectionModel().getSelectedItem().getId() + "', " +
                            "'" + txtPA.getText() + "', '" + txtTZ.getText() + "', '" + out + "', " +
                            "(SELECT task_uom_id FROM public.task_uom WHERE task_uom_name = '" + uomBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "'), " +
                            "'" + txt_uom_plan.getText() + "', " +
                            "'" + txt_uom_fact.getText() + "', " +
                            "'" + indPlanSwitch.isSelected() + "', " +
                            "'" + ContextController.who_id + "'," +
                            " CURRENT_DATE " + ")");
                }

                dBconnection.getC().commit();

            }
            else if (btnSave.getText().equals("Изменить")) {

                setDialogStage("Подтвердите выбор", null, "Вы действительно хотите изменить параметры задачи? Это приведет к изменениям во всех связанных структурах системы.", DialogController.DialogType.QUESTION);


                if (DialogController.result.equals("confirm")) {

                    if (!projectBox.getSelectionModel().isEmpty()) {
                        dBconnection.getStmt().executeUpdate("UPDATE public.task SET project_id = '" + projectBox.getSelectionModel().getSelectedItem().getId() + "' " +
                                "WHERE task_id = '" + exemp + "'");
                    }

                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_number = '" + txtTask.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_name = '" + txtAreaName.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_description = '" + txtAreaDesc.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_income_date = '" + taskDate.getValue() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_pa_intensity = '" + txtPA.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_tz_intensity = '" + txtTZ.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_out = '" + out + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET has_ind_plan = '" + indPlanSwitch.isSelected() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    if (!uomBox.getSelectionModel().isEmpty()) {
                        dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_uom_id = " +
                                "(SELECT task_uom_id FROM public.task_uom WHERE task_uom_name = '" + uomBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "') " +
                                "WHERE task_id = '" + exemp + "'");
                    }
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_unit_plan = '" + txt_uom_plan.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");
                    dBconnection.getStmt().executeUpdate("UPDATE public.task SET task_unit_fact = '" + txt_uom_fact.getText() + "' " +
                            "WHERE task_id = '" + exemp + "'");

                    dBconnection.getC().commit();
                }
            }
            else if(btnSave.getText().equals("Клонировать")){
                System.out.println("Клонировать");
                String newTasks = amount > 1 ? amount + " новых задач" : amount + " новую задачу";
                newTasks = amount == 2 || amount == 3 || amount == 4 ? amount + " новые задачи" : newTasks;
                setDialogStage("Подтвердите выбор", null, "Вы действительно хотите создать " + newTasks + " с текущими параметрами?", DialogController.DialogType.QUESTION);
                if (DialogController.result.equals("confirm")) {
                    Optional<TaskEntity> cloningTask = taskRepository.findById(Integer.valueOf(exemp));
                    if (cloningTask.isPresent()) {
                        List<TaskExecutorEntity> executors = taskExecutorRepository.findByTaskId(cloningTask.get());

                        for (int i = 1; i <= amount; i++) {
                            TaskEntity task = new TaskEntity();
                            Optional<ProjectEntity> project = projectRepository.findById(Integer.valueOf(projectBox.getSelectionModel().getSelectedItem().getId()));
                            if (project.isPresent()) {
                                task.setProjectId(project.get());
                                if (uomBox.getSelectionModel().getSelectedItem() != null) {
                                    Optional<TaskUomEntity> taskUom = taskUomRepository.getByTaskUomName(uomBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", ""));
                                    taskUom.ifPresent(task::setTaskUomId);
                                }
                                long count = taskRepository.findByTaskNumberStartsWith(txtTask.getText()).size();
                                task.setTaskNumber(txtTask.getText() + "(" + count + ")");
                                task.setTaskName(txtAreaName.getText());
                                task.setTaskDescription(txtAreaDesc.getText());
                                task.setTaskIncomeDate(Date.valueOf(taskDate.getValue()));
                                task.setTaskPaIntensity(Double.valueOf(txtPA.getText()));
                                task.setTaskTzIntensity(Double.valueOf(txtTZ.getText()));
                                task.setTaskUnitPlan(Double.valueOf(txt_uom_plan.getText()));
                                task.setTaskUnitFact(Double.valueOf(txt_uom_fact.getText()));
                                /// task.setUserId(Integer.valueOf(ContextController.userIdNumber));
                                task.setUserId(Integer.valueOf(ContextController.who_id));
                                task.setCreateDate(new Date(System.currentTimeMillis()));
                                task.setTaskOut(out);
                                Optional<StatusEntity> status = statusRepository.findByStatusName(statusBox.getValue().toString());
                                status.ifPresent(task::setStatusId);
                                task.setHasIndPlan(indPlanSwitch.isSelected());
                                taskRepository.save(task);
                                Optional<TaskEntity> clonedTask = taskRepository.findByTaskNumber(txtTask.getText() + "(" + count + ")");
                                if (clonedTask.isPresent()) {
                                    for (TaskExecutorEntity executor :
                                            executors) {
                                        TaskExecutorEntity ex = new TaskExecutorEntity();
                                        ex.setTaskId(clonedTask.get());
                                        ex.setUserId(executor.getUserId());
                                        taskExecutorRepository.save(ex);

                                    }
                                }
                            }
                        }
                    }
                } else {
                    return;
                }


            }
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
            setAlertStage("Ошибка", null, "Задача уже существует или произошла ошибка базы данных", AlertController.AlertType.ERROR, null);
            dBconnection.closeDB();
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
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);

            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;
    }

    private ObservableList dataEdit(String k) {
        try {
            dBconnection.openDB();
            data.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                data.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка базы данных", "", "База данных недоступна или произошла ошибка SQL", AlertController.AlertType.ERROR, null);

            log.error(e.getMessage());
            e.printStackTrace();
        }
        return data;
    }


    private void formClear() {
        data.clear();
        dataSelect.clear();
        txtTask.clear();
        txtTask.setDisable(true);
        btnSave.setDisable(true);
        btnSave.setText("Добавить");
        customerBox.getItems().clear();
        customerBox.setDisable(false);
        contractBox.getItems().clear();
        contractBox.setDisable(false);
        projectBox.getItems().clear();
        projectBox.setDisable(false);
        uomBox.getItems().clear();
        uomBox.setDisable(true);
        txtAreaName.clear();
        txtAreaName.setDisable(true);
        txtAreaDesc.clear();
        txtAreaDesc.setDisable(true);
        txtPA.setDisable(true);
        txtPA.setText("0");
        txtTZ.setDisable(true);
        txtTZ.setText("0");
        txt_uom_plan.setDisable(true);
        txt_uom_plan.setText("0");
        txt_uom_fact.setDisable(true);
        txt_uom_fact.setText("0");
        taskDate.setDisable(true);
        taskDate.setValue(null);
        outCheck.setDisable(true);
        outCheck.setSelected(false);
        out = false;
        taskCurrentDate = null;
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);
    }


    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        formClear();
        stage.hide();
    }

    public class ComboLine {
        private String id;
        private String value;

        public ComboLine(String id, String value) {
            this.id = id;
            this.value = value;
        }

        public String getId() {
            return id;
        }

        public String getValue() {
            return value;
        }
    }

    public static <T> Predicate<T> distinctByKey(
            Function<? super T, ?> keyExtractor) {

        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

}
