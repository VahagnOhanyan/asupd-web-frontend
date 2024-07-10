package motyrev.controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.collections.ListChangeListener;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.code.custom.DateEditingCell;
import motyrev.domain.YearsRangeEntity;
import motyrev.repo.YearsRangeRepository;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static javafx.scene.control.TableView.UNCONSTRAINED_RESIZE_POLICY;
import static motyrev.controllers.AlertController.AlertType.WARN;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("userView.fxml")
public class UserViewController implements Controller {
    private final FxWeaver fxWeaver;
    @FXML
    private TextField txtTabel;
    @FXML
    private TextField txtRole;
    @FXML
    private TextField txtSite;
    @FXML
    private TextField txtSurname;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtMidname;
    @FXML
    private TextField txtTel;
    @FXML
    private TextField txtAdress;
    @FXML
    private TextField txtEmail;
    @FXML
    private DatePicker userStartDate;
    @FXML
    private DatePicker userEndDate;
    @FXML
    private RadioButton actulTask;
    @FXML
    private RadioButton snytTask;

    @FXML
    private TableView taskView;

    @FXML
    private TableView subordinatesView;
    @FXML
    private TableView bossesView;

    @FXML
    private ComboBox<ComboLine> customerBox;
    @FXML
    private ComboBox<ComboLine> contractBox;
    @FXML
    private ComboBox<ComboLine> projectBox;
    @FXML
    private ComboBox<ComboLine> taskBox;

    @FXML
    private TitledPane shortViewPane;

    private final DialogController dialogController;
    private final AlertController alertController;

    private String sql = "";
    private String sqlSum = "";
    private String tableColName;

    private String taskColWidth = "";
    private String stageColWidth = "";
    private String commentColWidth = "";
    private String procStartColWidth = "";
    private String dayColWidth = "";
    private String procEndColWidth = "";
    String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
    int year;
    String month;
    private final DBconnection dBconnection;
    ArrayList<Object> history;
    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();
    private ObservableList<ObservableList> bossesdata = FXCollections.observableArrayList();
    private ObservableList<ObservableList> subordinatesdata = FXCollections.observableArrayList();
    @FXML
    private String userId_number;

    // - массивы заполнения филтров перспективы задач
    private ObservableList<ObservableList> customers = FXCollections.observableArrayList();
    private ObservableList<ObservableList> contracts = FXCollections.observableArrayList();
    private ObservableList<ObservableList> projects = FXCollections.observableArrayList();
    private ObservableList<ObservableList> tasks = FXCollections.observableArrayList();

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;

    private int curYear = 0;
    private int startYear = 2018;
    private boolean actTask;
    private int backCount;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(700);
        stage.setMinWidth(1300);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);

        ToggleGroup toggleGroup = new ToggleGroup();
        actulTask.setToggleGroup(toggleGroup);
        snytTask.setToggleGroup(toggleGroup);
        actulTask.setSelected(true);
        //  actTask = true;

        actulTask.selectedProperty().addListener(observable -> {
            if (actulTask.isSelected()) {
                actTask = true;
                //  mode = "showByUsers";
                tasksTableUpdate();
            }
        });
        snytTask.selectedProperty().addListener(observable -> {
            if (snytTask.isSelected()) {
                actTask = false;
                tasksTableUpdate();
            }
        });


        shortViewPane.setExpanded(true);

        dataSelect.clear();
        year = LocalDate.now().withYear(curYear).getYear();
        month = months[LocalDate.now().withYear(curYear).getMonth().ordinal()];
       /* shortViewPane.setOnMouseClicked(event -> {
            Object src = event.getSource();
            if (src instanceof TableView){
                if (event.getClickCount() == 2) {
                    String task = specData.get(((TableView) src).getSelectionModel().getSelectedIndex()).get(0);
                    setTaskViewStage(task);
                }
            }
        });
*/
        EventHandler<ActionEvent> customerEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                ObservableList<UserViewController.ComboLine> values_p = FXCollections.observableArrayList();
                for (ObservableList<String> project : projects)
                    if (project.get(1).equals(customerBox.getValue().getValue()))
                        values_p.add(new UserViewController.ComboLine(project.get(0), project.get(1)));
                projectBox.setItems(values_p);

                ObservableList<UserViewController.ComboLine> values_c = FXCollections.observableArrayList();
                for (ObservableList<String> contract : contracts)
                    if (contract.get(2).equals(customerBox.getValue().getId()))
                        values_c.add(new UserViewController.ComboLine(contract.get(0), contract.get(1)));
                contractBox.setItems(values_c);
            }
        };
        customerBox.setOnAction(customerEvent);
        customerBox.setConverter(new StringConverter<UserViewController.ComboLine>() {
            @Override
            public String toString(UserViewController.ComboLine object) {
                return object.getValue();
            }

            @Override
            public UserViewController.ComboLine fromString(String string) {
                return customerBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });

        EventHandler<ActionEvent> contractEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                ObservableList<UserViewController.ComboLine> values_p = FXCollections.observableArrayList();
                for (ObservableList<String> project : projects)
                    if (project.get(2).equals(contractBox.getValue().getValue()))
                        values_p.add(new UserViewController.ComboLine(project.get(0), project.get(1)));
                projectBox.setItems(values_p);
            }
        };
        contractBox.setOnAction(contractEvent);
        contractBox.setConverter(new StringConverter<UserViewController.ComboLine>() {
            @Override
            public String toString(UserViewController.ComboLine object) {
                return object.getValue();
            }

            @Override
            public UserViewController.ComboLine fromString(String string) {
                return contractBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });

        EventHandler<ActionEvent> projectEvent = new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                ObservableList<UserViewController.ComboLine> values_t = FXCollections.observableArrayList();
                for (ObservableList<String> task : tasks)
                    if (task.get(2).equals(projectBox.getValue().getId()))
                        values_t.add(new UserViewController.ComboLine(task.get(0), task.get(1)));
                taskBox.setItems(values_t);
            }
        };
        projectBox.setOnAction(projectEvent);
        projectBox.setConverter(new StringConverter<UserViewController.ComboLine>() {
            @Override
            public String toString(UserViewController.ComboLine object) {
                return object.getValue();
            }

            @Override
            public UserViewController.ComboLine fromString(String string) {
                return projectBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });

        taskBox.setConverter(new StringConverter<UserViewController.ComboLine>() {
            @Override
            public String toString(UserViewController.ComboLine object) {
                return object.getValue();
            }

            @Override
            public UserViewController.ComboLine fromString(String string) {
                return taskBox.getItems().stream().filter(ap ->
                        ap.getValue().equals(string)).findFirst().orElse(null);
            }
        });

    }

    private void setTaskViewStage(String task) {
        fxWeaver.loadController(TaskViewController.class).show(history, backCount, "Перспектива 'Задача'", task);
    }

    public void show(ArrayList<Object> history, int backCount, String title, String userId_number) {
        this.backCount = backCount;
        initTaskView(userId_number);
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

    public void initTaskView(String userId_number) {

        formClear();
        actTask = true;

        this.userId_number = userId_number;

        data("SELECT u.user_id_number, u.user_surname, u.user_name, u.user_midname, u.user_tel, u.user_adress, u.user_email, ui.user_login, ui.user_pass, ur.user_role_name, s.site_name, ua.user_activity_name FROM public.user u " +
                "left join public.user_info ui on ui.user_info_id = u.user_info_id " +
                "left join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                "left join public.site s on s.site_id = u.site_id " +
                "left join public.user_activity ua on u.user_activity_id = ua.user_activity_id " +
                "WHERE u.user_id_number = '" + this.userId_number + "'");

        txtTabel.setText(dataSelect.get(0).get(0).toString());
        txtSurname.setText(dataSelect.get(0).get(1).toString());

        if (dataSelect.get(0).get(2) != null) {
            txtName.setText(dataSelect.get(0).get(2).toString());
        } else {
            txtName.setText("");
        }

        if (dataSelect.get(0).get(3) != null) {
            txtMidname.setText(dataSelect.get(0).get(3).toString());
        } else {
            txtMidname.setText("");
        }

        txtTel.setText(dataSelect.get(0).get(4).toString());
        txtAdress.setText(dataSelect.get(0).get(5).toString());
        txtEmail.setText(dataSelect.get(0).get(6).toString());

        if (dataSelect.get(0).get(9) != null) {
            txtRole.setText(dataSelect.get(0).get(9).toString());
        } else {
            txtRole.setText("");
        }

        if (dataSelect.get(0).get(10) != null) {
            txtSite.setText(dataSelect.get(0).get(10).toString());
        } else {
            txtSite.setText("");
        }


        data("Select MAX(dw.daily_work_date), MIN(dw.daily_work_date) from public.daily_work dw " +
                "join public.user u on u.user_id = dw.user_id " +
                "WHERE u.user_id_number = '" + this.userId_number + "'");
        //System.out.print(dataSelect.get(0).get(0).toString());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (dataSelect.size() > 0 && null != dataSelect.get(0).get(1)) {
            LocalDate localDate = LocalDate.parse((String) dataSelect.get(0).get(1), formatter);
            userStartDate.setValue(localDate);
        }

        if (dataSelect.size() > 0 && null != dataSelect.get(0).get(0)) {
            LocalDate localDate = LocalDate.parse((String) dataSelect.get(0).get(0), formatter);
            userEndDate.setValue(localDate);
        }


        customers.clear();
        contracts.clear();
        projects.clear();
        tasks.clear();
        customers.addAll(data("SELECT cr.customer_id, cr.customer_name FROM public.customer cr ORDER BY cr.customer_name"));
        contracts.addAll(data("SELECT c.contract_id, c.contract_number, c.customer_id FROM public.contract c ORDER BY c.contract_number"));
        projects.addAll(data("SELECT p.project_id, p.project_name , c.contract_number FROM public.project p " +
                "join public.contract_project cp on cp.project_id = p.project_id " +
                "join public.contract c on c.contract_id = cp.contract_id " +
                "ORDER BY p.project_name, c.contract_number"));
        tasks.addAll(data("SELECT t.task_id, t.task_number, t.project_id FROM public.task t order by t.task_number"));


        for (ObservableList<String> customer : customers)
            customerBox.getItems().add(new ComboLine(customer.get(0), customer.get(1)));

        for (ObservableList<String> contract : contracts)
            contractBox.getItems().add(new ComboLine(contract.get(0), contract.get(1)));

        for (ObservableList<String> project : projects)
            projectBox.getItems().add(new ComboLine(project.get(0), project.get(1)));

        for (ObservableList<String> task : tasks)
            taskBox.getItems().add(new ComboLine(task.get(0), task.get(1)));


        tasksTableUpdate();


        bossesTableUpdate();
        subordinatesTableUpdate();

    }

    private void tasksTableUpdate() {

        /*        InputStream inp;
        Properties props = new Properties();

        try {
            inp = new FileInputStream(userprofile + "\\ASUPD\\config\\taskViewConfig.ini");
            props.load(inp);
            if (props.getProperty("task_col_width") != null) {
                taskColWidth = props.getProperty("task_col_width");
            }
            if (props.getProperty("stage_col_width") != null) {
                stageColWidth = props.getProperty("stage_col_width");
            }
            if (props.getProperty("com_col_width") != null) {
                commentColWidth = props.getProperty("com_col_width");
            }
            if (props.getProperty("proc_start_col_width") != null) {
                procStartColWidth = props.getProperty("proc_start_col_width");
            }
            if (props.getProperty("day_col_width") != null) {
                dayColWidth = props.getProperty("day_col_width");
            }
            if (props.getProperty("proc_end_col_width") != null) {
                procEndColWidth = props.getProperty("proc_end_col_width");
            }

        } catch (IOException e) {
           log.error(e.getMessage());
e.printStackTrace();
        }*/

        data.clear();
        sql = "";
        if (actTask) {

            sql = "SELECT row_number() OVER(ORDER BY t.task_number), t.task_number, p.project_name, " +
                    "to_char(min(dw_user.daily_work_date), 'DD.MM.YYYY') min_start, to_char(max(dw_user.daily_work_date), 'DD.MM.YYYY') max_start, " +
                    "s.status_name, " +
                    "sum(dw_user.daily_intensity) sum_user, " +
                    "sum(dw.daily_intensity), " +
                    "(CASE WHEN t.task_out = false THEN 0 ELSE t.task_pa_intensity END) outsource, " +
                    "round(t.task_tz_intensity/nullif(t.task_pa_intensity, 0), 2) KaPe " +
                    " FROM public.task t " +
                    "join public.project p on p.project_id = t.project_id " +
                    "join public.status s on s.status_id = t.status_id " +
                    "join public.task_executor te on t.task_id = te.task_id " +
                    "join public.user u on te.user_id = u.user_id " +
                    "left join public.stage st on st.task_id = t.task_id " +
                    "left join public.stage_daily sd on sd.stage_id = st.stage_id " +
                    "left join public.daily_work dw on dw.daily_work_id = sd.daily_work_id " +
                    "left join public.daily_work dw_user on (dw_user.daily_work_id = sd.daily_work_id and dw_user.user_id = u.user_id) " +
                    "WHERE u.user_id_number = '" + this.userId_number + "'" +
                    "GROUP BY t.task_number, p.project_name, s.status_name, t.task_unit_plan, t.task_unit_fact, t.task_pa_intensity, t.task_tz_intensity, t.req_date_start, t.req_date_end, t.task_out " +
                    "ORDER BY t.task_number";

        }

        if (!actTask) {


            sql = "SELECT row_number() OVER(ORDER BY t.task_number), t.task_number, p.project_name, " +
                    "to_char(min(dw_user.daily_work_date), 'DD.MM.YYYY') min_start, to_char(max(dw_user.daily_work_date), 'DD.MM.YYYY') max_start, " +
                    "s.status_name, " +
                    "sum(dw_user.daily_intensity) sum_user, " +
                    "  (select sum(dw1.daily_intensity) from  public.daily_work dw1  " +
                    "    join public.stage_daily sd1 on sd1.daily_work_id=dw1.daily_work_id  " +
                    "    join public.stage st1 on st1.stage_id= sd1.stage_id   " +
                    "    join public.task t1 on t1.task_id = st1.task_id  " +
                    "     where t1.task_id = t.task_id) sum,  " +

                    "(CASE WHEN t.task_out = false THEN 0 ELSE t.task_pa_intensity END) outsource, " +
                    "round(t.task_tz_intensity/nullif(t.task_pa_intensity, 0), 2) KaPe " +
                    " FROM public.task t " +
                    "join public.project p on p.project_id = t.project_id " +
                    "join public.status s on s.status_id = t.status_id " +

                    "join public.stage st on st.task_id = t.task_id " +
                    "join public.stage_daily sd on sd.stage_id = st.stage_id " +
                    "join public.daily_work dw on dw.daily_work_id = sd.daily_work_id " +
                    "join public.user u on dw.user_id = u.user_id " +
                    "join public.daily_work dw_user on (dw_user.daily_work_id = sd.daily_work_id and dw_user.user_id = u.user_id) " +
                    "WHERE u.user_id_number = '" + this.userId_number + "'" + " and  ( (select count(*) from public.task_executor te where te.user_id = u.user_id and te.task_id = t.task_id ) =0 ) " +
                    "GROUP BY t.task_id, t.task_number, p.project_name, s.status_name, t.task_unit_plan, t.task_unit_fact, t.task_pa_intensity, t.task_tz_intensity, t.req_date_start, t.req_date_end, t.task_out " +
                    "ORDER BY t.task_number";

        }


        dBconnection.openDB();
        dBconnection.query(sql);

        //taskView.getSelectionModel().setCellSelectionEnabled(true);
        //taskView.setEditable(true);
        taskView.getItems().clear();
        taskView.getColumns().clear();
        taskView.setColumnResizePolicy(UNCONSTRAINED_RESIZE_POLICY);

        try {
            for (int i = 0; i < dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                final int j = i;

                tableColName = dBconnection.getRs().getMetaData().getColumnName(i + 1);
                generateColName(dBconnection.getRs().getMetaData().getColumnName(i + 1));
                TableColumn tableColumn = new TableColumn(tableColName);
                tableColumn.setEditable(false);
                tableColumn.setCellValueFactory(
                        (Callback<TableColumn.CellDataFeatures<ObservableList, String>, ObservableValue<String>>) param -> new SimpleStringProperty(
                                (String) param.getValue().get(j)));


               /*
                if (dBconnection.getRs().getMetaData().getColumnName(i + 1).equals("task_name")) {
                    tableColumn.setPrefWidth(200);
                    tableColumn.setCellFactory(new Callback<TableColumn, TableCell>() {

                        public TableCell call(TableColumn param) {

                            return new TableCell<ObservableList, String>() {

                                private final Text newText;

                                {
                                    newText = new Text();
                                    newText.wrappingWidthProperty().bind(tableColumn.widthProperty());
                                }

                                @Override
                                public void updateItem(String item, boolean empty) {
                                    super.updateItem(item, empty);

                                    setPrefHeight(Control.USE_COMPUTED_SIZE);

                                    if (empty || item == null) {
                                        newText.setText("");
                                        setGraphic(newText);
                                        setStyle("");
                                    } else {
                                        newText.setText(item);
                                        setGraphic(newText);
                                    }
                                }

                                @Override
                                public void updateSelected(boolean selected) {
                                    super.updateSelected(selected);

                                    if (selected) {
                                        newText.setFill(Color.WHITE);
                                        setGraphic(newText);
                                    } else {
                                        newText.setFill(Color.BLACK);
                                        setGraphic(newText);
                                    }
                                }
                            };
                        }
                    });
                } else if (dBconnection.getRs().getMetaData().getColumnName(i + 1).equals("status_name")) {
                    tableColumn.setCellFactory(new Callback<TableColumn, TableCell>() {

                        public TableCell call(TableColumn param) {

                            return new TableCell<ObservableList, String>() {

                                @Override
                                public void updateItem(String item, boolean empty) {
                                    super.updateItem(item, empty);

                                    setPrefHeight(Control.USE_COMPUTED_SIZE);

                                    if (item == null || empty) {

                                    } else {
                                        setText(item);
                                        setTextFill(Color.BLACK);
                                        if (item.toString().contains("утверждено")) {
                                            setStyle("-fx-background-color: lightgreen;-fx-alignment: CENTER;");
                                        } else if (item.toString().contains("в ожидании")) {
                                            setStyle("-fx-background-color: orange;-fx-alignment: CENTER;");
                                        } else if (item.toString().contains("проверено")) {
                                            setStyle("-fx-background-color: turquoise;-fx-alignment: CENTER;");
                                        } else if (item.toString().contains("выполнено")) {
                                            setStyle("-fx-background-color: powderblue;-fx-alignment: CENTER;");
                                        } else if (item.toString().contains("Уволен")) {
                                            setStyle("-fx-background-color: LAVENDERBLUSH;-fx-alignment: CENTER;");
                                        } else {
                                            setStyle("-fx-alignment: CENTER;");
                                        }
                                    }
                                }

                                @Override
                                public void updateSelected(boolean selected) {
                                    super.updateSelected(selected);
                                    try {

                                        if (selected) {
                                            setText(getItem());
                                            setStyle("-fx-alignment: CENTER;");
                                            setTextFill(Color.WHITE);
                                        } else {
                                            setText(getItem());
                                            setTextFill(Color.BLACK);
                                            if (getItem().contains("утверждено")) {
                                                setStyle("-fx-background-color: lightgreen;-fx-alignment: CENTER;");
                                            } else if (getItem().contains("в ожидании")) {
                                                setStyle("-fx-background-color: orange;-fx-alignment: CENTER;");
                                            } else if (getItem().contains("проверено")) {
                                                setStyle("-fx-background-color: turquoise;-fx-alignment: CENTER;");
                                            } else if (getItem().contains("выполнено")) {
                                                setStyle("-fx-background-color: powderblue;-fx-alignment: CENTER;");
                                            } else if (getItem().contains("Уволен")) {
                                                setStyle("-fx-background-color: LAVENDERBLUSH;-fx-alignment: CENTER;");
                                            } else {
                                                setStyle("-fx-alignment: CENTER;");
                                            }
                                        }
                                    } catch (NullPointerException nle) {

                                    }
                                }
                            };
                        }
                    });
                } else     */
                tableColumn.setStyle("-fx-alignment: CENTER;");


                tableColumn.setOnEditCommit(((EventHandler<TableColumn.CellEditEvent<ObservableList, String>>) event -> {
                    //editCell(event);
                }));

                taskView.getColumns().add(tableColumn);
            }

            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    row.add(dBconnection.getRs().getString(i));
                }
                data.add(row);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }

        dBconnection.queryClose();
        dBconnection.closeDB();

        //taskView.getItems().clear();
        //Добавление данных в TableView
        taskView.setItems(data);
        taskView.setOnMouseClicked(event -> {
            Object src = event.getSource();
            if (src instanceof TableView) {
                if (event.getClickCount() == 2) {
                    String workNumber = (String) data.get(((TableView) src).getSelectionModel().getSelectedIndex()).get(1);
                    System.out.println("workNumber: " + workNumber);
                    setTaskViewStage(workNumber);
                }
            }
        });
    }

    public void cancelAppointment(ActionEvent actionEvent) {

        setDialogStage("Подтвердите выбор", null, "Вы хотите отменить назначение?", DialogController.DialogType.QUESTION);


        if (DialogController.result.equals("confirm")) {

            ObservableList selectedCells = taskView.getSelectionModel().getSelectedCells();
            if (selectedCells.size() > 0) {
                String task_number = data.get(taskView.getSelectionModel().getSelectedIndex()).get(1).toString();

                dBconnection.openDB();
                try {
                    dBconnection.getStmt().executeUpdate("DELETE FROM public.task_executor WHERE " +
                            "task_id = (SELECT task_id FROM public.task WHERE task_number = '" + task_number + "') " +
                            "and  user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + this.userId_number + "')");

                    dBconnection.getC().commit();
                } catch (SQLException e) {
                    log.error(e.getMessage());
                    e.printStackTrace();
                    dBconnection.closeDB();
                    return;
                }
                dBconnection.closeDB();

                tasksTableUpdate();
            }
        }
    }

    public void assign(ActionEvent actionEvent) {
        if (null == taskBox.getSelectionModel().getSelectedItem()) {
            setAlertStage("Ошибка ввода данных", null,
                    "Выберите задачу!", WARN, null);
        } else {

            setDialogStage("Подтвердите выбор", null, "Вы хотите назначить на задачу?", DialogController.DialogType.QUESTION);


            if (DialogController.result.equals("confirm")) {

                if (null != taskBox.getSelectionModel().getSelectedItem()) {
                    dBconnection.openDB();    //uomBox.getSelectionModel().getSelectedItem()
                    try {
                        dBconnection.getStmt().executeUpdate("INSERT INTO public.task_executor (task_id, user_id) VALUES " +
                                "(" + taskBox.getSelectionModel().getSelectedItem().getId() + ", " +
                                " (SELECT user_id FROM public.user WHERE user_id_number = '" + this.userId_number + "') )");

                        dBconnection.getC().commit();
                    } catch (SQLException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                        dBconnection.closeDB();
                        return;
                    }
                    dBconnection.closeDB();

                    tasksTableUpdate();
                }
            }
        }
    }


    private void subordinatesTableUpdate() {
        subordinatesdata.clear();

        sql = "select u_sub.user_fullname subord from public.user u " +
                "join public.user_subordination us on us.user_id = u.user_id " +
                "join public.user u_sub on u_sub.user_id = us.user_sub_id " +
                "where u.user_id_number = '" + this.userId_number + "'";

        dBconnection.openDB();
        dBconnection.query(sql);

        subordinatesView.getColumns().clear();
        subordinatesView.setColumnResizePolicy(UNCONSTRAINED_RESIZE_POLICY);

        try {
            for (int i = 0; i < dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                final int j = i;
                tableColName = dBconnection.getRs().getMetaData().getColumnName(i + 1);
                generateColName(dBconnection.getRs().getMetaData().getColumnName(i + 1));
                TableColumn tableColumn = new TableColumn(tableColName);
                tableColumn.setEditable(false);
                tableColumn.setCellValueFactory(
                        (Callback<TableColumn.CellDataFeatures<ObservableList, String>, ObservableValue<String>>) param -> new SimpleStringProperty(
                                (String) param.getValue().get(j)));

                tableColumn.setStyle("-fx-alignment: CENTER;");
                tableColumn.setOnEditCommit(((EventHandler<TableColumn.CellEditEvent<ObservableList, String>>) event -> {
                    //editCell(event);
                }));
                subordinatesView.getColumns().addAll(tableColumn);
            }

            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    row.add(dBconnection.getRs().getString(i));
                }
                subordinatesdata.add(row);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }

        dBconnection.queryClose();
        dBconnection.closeDB();
        //Добавление данных в TableView
        subordinatesView.setItems(subordinatesdata);

    }

    private void bossesTableUpdate() {
        bossesdata.clear();

        sql = "select u_boss.user_fullname boss from public.user u " +
                "join public.user_subordination us on us.user_sub_id = u.user_id " +
                "join public.user u_boss on u_boss.user_id = us.user_id " +
                "where u.user_id_number = '" + this.userId_number + "'";


        dBconnection.openDB();
        dBconnection.query(sql);

        bossesView.getColumns().clear();
        bossesView.setColumnResizePolicy(UNCONSTRAINED_RESIZE_POLICY);

        try {
            for (int i = 0; i < dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                final int j = i;
                tableColName = dBconnection.getRs().getMetaData().getColumnName(i + 1);
                generateColName(dBconnection.getRs().getMetaData().getColumnName(i + 1));
                TableColumn tableColumn = new TableColumn(tableColName);
                tableColumn.setEditable(false);
                tableColumn.setCellValueFactory(
                        (Callback<TableColumn.CellDataFeatures<ObservableList, String>, ObservableValue<String>>) param -> new SimpleStringProperty(
                                (String) param.getValue().get(j)));

                tableColumn.setStyle("-fx-alignment: CENTER;");
                tableColumn.setOnEditCommit(((EventHandler<TableColumn.CellEditEvent<ObservableList, String>>) event -> {
                    //editCell(event);
                }));
                bossesView.getColumns().addAll(tableColumn);
            }

            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    row.add(dBconnection.getRs().getString(i));
                }
                bossesdata.add(row);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }

        dBconnection.queryClose();
        dBconnection.closeDB();
        //Добавление данных в TableView
        bossesView.setItems(bossesdata);

    }

    // генерация русскоязычных названий колонок таблицы
    private void generateColName(String bdColName) {
        if (bdColName.startsWith("day")) {
            tableColName = bdColName.substring(3);
        }
        switch (bdColName) {
            case "task_name":
                tableColName = "Наименование задачи";
                break;
            case "user_fullname":
                tableColName = "ФИО";
                break;
            case "executor":
                tableColName = "Исполнитель";
                break;
            case "task_number":
                tableColName = "Номер задачи";
                break;
            case "stage_type_name":
                tableColName = "Этап";
                break;
            case "row_number":
                tableColName = "№ п/п";
                break;
            case "project_name":
                tableColName = "Проект";
                break;
            case "req_start":
                tableColName = "Дата нач. план";
                break;
            case "req_end":
                tableColName = "Дата заверш. план";
                break;
            case "min_start":
                tableColName = "Дата нач. факт";
                break;
            case "max_start":
                tableColName = "Дата заверш. факт";
                break;
            case "delta_start":
                tableColName = "Δ нач.";
                break;
            case "delta_end":
                tableColName = "Δ заверш.";
                break;
            case "status_name":
                tableColName = "Статус";
                break;
            case "vip":
                tableColName = "%, вып.";
                break;
            case "kape":
                tableColName = "Кп";
                break;
            case "effect":
                tableColName = "Эффективность";
                break;
            case "delta":
                tableColName = "Δ, ч";
                break;
            case "task_unit_plan":
                tableColName = "Ед. план";
                break;
            case "task_unit_fact":
                tableColName = "Ед. факт";
                break;
            case "task_pa_intensity":
                tableColName = "Тр-ть план. внутр.";
                break;
            case "task_tz_intensity":
                tableColName = "Тр-ть план. внешн.";
                break;
            case "sum_user":
                tableColName = "Сумма сотрудника общ. ч";
                break;
            case "sum":
                tableColName = "Задача сумма общ. ч";
                break;
            case "sum_period":
                tableColName = "Сумма сотрудника период ч";
                break;
            case "subord":
                tableColName = "Подчинённые";
                break;
            case "boss":
                tableColName = "Начальники";
                break;
            case "outsource":
                tableColName = "Аутсорс";
                break;
        }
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
         /*   errorAlert.setTitle("Ошибка data");
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;
    }


    public void formClear() {
        shortViewPane.setExpanded(true);
        taskView.getItems().clear();
        txtTabel.clear();
        data.clear();
        dataSelect.clear();


        taskColWidth = "";
        stageColWidth = "";
        commentColWidth = "";
        procStartColWidth = "";
        dayColWidth = "";
        procEndColWidth = "";
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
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
}