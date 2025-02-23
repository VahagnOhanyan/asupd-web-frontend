package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.*;
import motyrev.code.custom.*;
/*import motyrev.code.custom.table.FixedTableCell;*/
import motyrev.domain.*;
import motyrev.domain.view.TimesheetTaskViewEntity;
import motyrev.domain.view.ViewTimesheetNonProjectIntensityEntity;
import motyrev.domain.view.ViewTimesheetTaskIntensityEntity;
import motyrev.interfaces.impls.CollectionTimeSheet;
import motyrev.objects.TimeSheet;
import motyrev.repo.*;
import motyrev.repo.view.TimesheetTaskViewRepository;
import motyrev.repo.view.ViewTimesheetNonProjectIntensityRepository;
import motyrev.repo.view.ViewTimesheetTaskIntensityRepository;
import net.rgielen.fxweaver.core.FxControllerAndView;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY;
import static javafx.scene.control.TableView.UNCONSTRAINED_RESIZE_POLICY;
import static motyrev.controllers.AlertController.AlertType.INFO;

@Slf4j
@RequiredArgsConstructor
@Component
@Scope("prototype")
@FxmlView("timeSheet.fxml")
public class TimeSheetController implements Controller {
    private final TimesheetTaskViewRepository timesheetTaskViewRepository;
    private final ViewTimesheetTaskIntensityRepository viewTimesheetTaskIntensityRepository;
    private final ViewTimesheetNonProjectIntensityRepository viewTimesheetNonProjectIntensityRepository;
    private final StageTypeRepository stageTypeRepository;
    private final StageRepository stageRepository;
    private final StageNoteRepository stageNoteRepository;
    private final StageDailyRepository stageDailyRepository;
    private final UserRepository userRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final UserStageDailyRepository userStageDailyRepository;
    private final UserStageTypeRepository userStageTypeRepository;
    private final UserStageRepository userStageRepository;
    private final DataSourceTransactionManagerAutoConfiguration dataSourceTransactionManagerAutoConfiguration;
    private final UserStageNoteRepository userStageNoteRepository;
    @FXML
    public Group diffBox;

    @FXML
    public Group totalBox;
    @FXML
    public TextField totalForMonth;
    @FXML
    public ToggleSwitchCustom fixColumns;
    @FXML
    public ScrollBar scrollBar;

    @FXML
    private Button reportTimeSheet;
    @FXML
    private TextField Я_ASUPD;
    @FXML
    private TextField О_ASUPD;
    @FXML
    private TextField Б_ASUPD;
    @FXML
    private TextField Итог_ASUPD;
    @FXML
    private TextField Я;
    @FXML
    private TextField О;
    @FXML
    private TextField Б;
    @FXML
    private TextField Итог;
    @FXML
    private Label userLbl;
    @FXML
    private Label dateLbl;
    @FXML
    private Button editTimeSheet;
    @FXML
    private Button backBtn;
    @FXML
    private Button forwardBtn;
    @FXML
    private Button btnShow;
    @FXML
    private Button btnTask;
    @FXML
    public Button replaceBtn;
    @FXML
    private TextArea noteTxt;
    @FXML
    private TextArea noteTxt2;
    @FXML
    public ComboBox taskBox;
    @FXML
    private ComboBox stageBox;
    @FXML
    private ComboBox monthBox;
    @FXML
    private ComboBox yearBox;
    @FXML
    private Button addBtn;
    @FXML
    private Button changeBtn;
    @FXML
    private Button btnNotes;
    @FXML
    private TableView timeSheetView;
    @FXML
    private TableView fixedTimeSheetView;
    @FXML
    private CheckBox confirmTimeSheetLE;
    @FXML
    private CheckBox confirmTimeSheetDH;
    @FXML
    private CheckBox confirmTimeSheetPM;
    @FXML
    private Label leadLbl;
    @FXML
    private Label depHeadLbl;
    @FXML
    private Label managerLbl;

    private String user;
    private String workNum;
    private String workStage;
    private Integer work;

    private String taskColWidth = "";
    private String stageColWidth = "";
    private String commentColWidth = "";
    private String procStartColWidth = "";
    private String dayColWidth = "";
    private String procEndColWidth = "";
    String currentTask = "";
    String currentStage = "";
    private final FxWeaver fxWeaver;
    String userprofile = System.getenv("USERPROFILE");

    GregorianCalendar date = new GregorianCalendar();
    GregorianCalendar date2 = new GregorianCalendar();

    private CollectionTimeSheet timeSheetList = new CollectionTimeSheet();

    SimpleDateFormat sdf = new SimpleDateFormat("MMMM");
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM");
    SimpleDateFormat sdf3 = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
    SimpleDateFormat sdf4 = new SimpleDateFormat("yyyy");
    SimpleDateFormat sdf5 = new SimpleDateFormat("MM");
    SimpleDateFormat sdf6 = new SimpleDateFormat("dd.MM.yyyy");

    private final DBconnection dBconnection;
    private final CalendarController calendarController;
    private final CalendarRepository calendarRepository;
    private final TaskRepository taskRepository;
    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private ObservableList<ObservableList> specData = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data2 = FXCollections.observableArrayList();
    private ObservableList<ObservableList> data3 = FXCollections.observableArrayList();

    private final AlertController alertController;
    private CommentsController commentsController;
    private ApproveController approveHistoryController;
    private TaskPaneController taskPaneController;


    private final DialogController dialogController;

    String[] stages = {"Работы по бэк-офису", "Отпуск", "Больничный", "Обучение", "IDLE", "", "Отпуск без сохранения з/п"};
    ArrayList<Object> history;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    int columnIndex;
    private boolean result = false;

    private FxControllerAndView<DialogController, Node> dialog;
    private static int count = 0;
    private final YearsRangeRepository yearsRangeRepository;
    private int startYear = 2018;
    private int curYear = LocalDate.now().getYear();
    private int backCount;
    private String css = "";
    private TimeSheetController previousCell;
    public String userIdNumber;
    private List<String> allControllers;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(700);
        stage.setMinWidth(1300);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
        System.out.println("Time Sheet Init");
        FxmlViewAccessController.resolveAccess(anchorPane, null, true);
        noteTxt.setWrapText(true);
        noteTxt2.setWrapText(true);
        replaceBtn.setStyle(null);
        InputStream image = null;
        try {
            image = this.getClass().getResource("/images/replace-icon.png").openStream();
            Image replaceIcon = new Image(image);
            image.close();
            replaceBtn.setGraphic(new ImageView(replaceIcon));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        fixColumns.setOnMouseClicked(e -> {
            fixColumns.switchButton();
            formClear();
            addData(date);
            fixedTimeSheetView.setVisible(fixColumns.isSelected());
            if (fixColumns.isSelected()) {
                timeSheetView.setLayoutX(366);
                anchorPane.setLeftAnchor(timeSheetView, 366.0);
            } else {
                timeSheetView.setLayoutX(15);
                anchorPane.setLeftAnchor(timeSheetView, 15.0);
            }
        });

        taskBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            addBtn.setDisable(true);
            noteTxt.clear();
            noteTxt.setDisable(true);
            if (!taskBox.getSelectionModel().isEmpty() && !newValue.equals(oldValue)) {
                stageBox.getItems().clear();
                if (taskBox.getSelectionModel().getSelectedItem().equals("[Не проектная]")) {
                    stageBox.getItems().setAll(data("SELECT user_stage_type_name FROM public.user_stage_type"));
                } else {
                    stageBox.getItems().setAll(data("SELECT stage_type_name FROM public.stage_type"));
                }

                stageBox.setDisable(false);
            } else if (taskBox.getSelectionModel().isEmpty()) {
                stageBox.getItems().clear();
                stageBox.setDisable(true);
            }
        });

        stageBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!stageBox.getSelectionModel().isEmpty() && !newValue.equals(oldValue)) {
                String task = taskBox.getSelectionModel().getSelectedItem().toString().replaceFirst("\\[", "");
                StringBuilder sb = new StringBuilder();
                String reverse = new StringBuilder().append(task).reverse().toString();
                task = reverse.replaceFirst("\\]", "");
                task = new StringBuilder().append(task).reverse().toString();
                if (!task.equals("[Не проектная]")) {
                    noteTxt.clear();
                    noteTxt.setDisable(false);
                    noteTxt.setText(data("SELECT stn.stage_note_text FROM public.stage_note stn " +
                            "join public.stage s on s.stage_id = stn.stage_id " +
                            "join public.user u on u.user_id = stn.user_id " +
                            "join public.task t on t.task_id = s.task_id " +
                            "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                            "WHERE t.task_number = '" + task + "' AND " +
                            "st.stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "' AND " +
                            "u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                            "stn.stage_note_date = (SELECT max(stgn.stage_note_date) FROM public.stage_note stgn WHERE stgn.stage_note_date < '" +
                            sdf2.format(date.getTime()) + "-" + checkMaximux() + " 23:59:59" + "' AND " +
                            "stgn.stage_id = s.stage_id AND stgn.user_id = u.user_id)").toString().replace("[", "").replace("]", ""));
                    if (noteTxt.getText().equals("null")) {
                        noteTxt.setText("");
                    }
                } else if (taskBox.getSelectionModel().getSelectedItem().equals("[Не проектная]")) {
                    //                    addBtn.setDisable(false);
                    noteTxt.clear();
                    noteTxt.setDisable(false);
                    noteTxt.setText(data("SELECT stn.user_stage_note_text FROM public.user_stage_note stn " +
                            "join public.user_stage s on s.user_stage_id = stn.user_stage_id " +
                            "join public.user u on u.user_id = stn.user_id " +
                            "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                            "WHERE st.user_stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") +
                            "' AND " +
                            "u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                            "stn.user_stage_note_date = (SELECT max(stgn.user_stage_note_date) FROM public.user_stage_note stgn WHERE stgn.user_stage_note_date < '" +
                            sdf2.format(date.getTime()) + "-" + checkMaximux() + " 23:59:59" + "' AND " +
                            "stgn.user_stage_id = s.user_stage_id AND stgn.user_id = u.user_id)").toString().replace("[", "").replace("]", ""));

                    if (noteTxt.getText().equals("null")) {
                        noteTxt.setText("");
                    }
                } else {
                    addBtn.setDisable(false);
                }

                String selected = task;

                for (TimeSheet timeSheet : timeSheetList.getTimesheetlist()) {
                    if (timeSheet.getWork_num().equalsIgnoreCase(selected)) {
                        if (newValue.toString().equals("[" + timeSheet.getWork_stage() + "]")) {

                          /*  infoAlert.setTitle("Не допустимое значение");
                            infoAlert.setHeaderText(null);
                            infoAlert.setContentText("Данный этап уже добавлен в табель");
                            infoAlert.showAndWait();*/

                            noteTxt.clear();
                            noteTxt.setDisable(true);
                            addBtn.setDisable(true);
                            break;
                        }
                    }
                }
            }
        });

        noteTxt.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 4) {
                addBtn.setDisable(false);
            } else {
                addBtn.setDisable(true);
            }
        });


        timeSheetView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!timeSheetView.getSelectionModel().isEmpty()) {
                for (TimeSheet timeSheet : timeSheetList.getTimesheetlist()) {
                    if (timeSheet.equals(timeSheetView.getSelectionModel().getSelectedItem()) & !timeSheet.getWork_num().isEmpty() &
                            !timeSheet.getWork_num().equals("Готово")) {
                        btnNotes.setDisable(false);
                        workNum = timeSheet.getWork_num();
                        workStage = timeSheet.getWork_stage();
                    } else if (timeSheet.equals(timeSheetView.getSelectionModel().getSelectedItem()) &
                            (timeSheet.getWork_num().equals("") || timeSheet.getWork_num().equals("Готово")
                            )) {
                        btnNotes.setDisable(true);
                    }
                }
            }
        });
        confirmTimeSheetLE.pressedProperty().addListener(observable -> {
            if (confirmTimeSheetLE.isSelected()) {
                if (!ContextController.authorities.containsKey("confirmTimeSheetLE") ||
                        (ContextController.authorities.containsKey("confirmTimeSheetLE") && ContextController.authorities.get("confirmTimeSheetLE") != 1)) {
                    setDialogStage("Согласование", null, "Вы действительно хотите отменить согласование с ролью Ведущий специалист?");
                } else {
                    setDialogStage("Согласование", null, "Вы действительно хотите отменить согласование?");
                }
                if (DialogController.result != null && DialogController.result.equals("confirm")) {
                    confirmTimeSheetLE.setSelected(false);
                    leadActionDelete();
                    editState();
                    DialogController.result = null;
                }
            } else {
                if (!ContextController.authorities.containsKey("confirmTimeSheetLE") ||
                        (ContextController.authorities.containsKey("confirmTimeSheetLE") && ContextController.authorities.get("confirmTimeSheetLE") != 1)) {
                    setDialogStage("Согласование", null, "Вы действительно хотите согласовать табель с ролью Ведущий специалист?");

                } else {
                    setDialogStage("Согласование", null, "Вы действительно хотите согласовать табель?");
                }

                if (DialogController.result != null && DialogController.result.equals("confirm")) {
                    confirmTimeSheetLE.setSelected(true);
                    leadActionAdd();
                    editState();
                    DialogController.result = null;
                }
            }
            approveState();
        });

        confirmTimeSheetDH.pressedProperty().addListener(observable -> {
            if (confirmTimeSheetDH.isSelected()) {

                if (!ContextController.authorities.containsKey("confirmTimeSheetDH") ||
                        (ContextController.authorities.containsKey("confirmTimeSheetDH") && ContextController.authorities.get("confirmTimeSheetDH") != 1)) {
                    setDialogStage("Согласование", null, "Вы действительно хотите отменить согласование с ролью Начальник отдела?");

                } else {
                    setDialogStage("Согласование", null, "Вы действительно хотите отменить согласование?");
                }

                if (DialogController.result != null && DialogController.result.equals("confirm")) {
                    confirmTimeSheetDH.setSelected(false);
                    depHeadActionDelete();
                    DialogController.result = null;
                }
            } else {
                if (!ContextController.authorities.containsKey("confirmTimeSheetDH") ||
                        (ContextController.authorities.containsKey("confirmTimeSheetDH") && ContextController.authorities.get("confirmTimeSheetDH") != 1)) {
                    setDialogStage("Согласование", null, "Вы действительно хотите согласовать табель с ролью Начальник отдела?");
                } else {
                    setDialogStage("Согласование", null, "Вы действительно хотите согласовать табель?");
                }
                if (DialogController.result != null && DialogController.result.equals("confirm")) {
                    confirmTimeSheetDH.setSelected(true);
                    depHeadActionAdd();
                    DialogController.result = null;
                }
            }
            approveState();
        });

        confirmTimeSheetPM.pressedProperty().addListener(observable -> {
            if (confirmTimeSheetPM.isSelected()) {
                if (!ContextController.authorities.containsKey("confirmTimeSheetPM") ||
                        (ContextController.authorities.containsKey("confirmTimeSheetPM") && ContextController.authorities.get("confirmTimeSheetPM") != 1)) {
                    setDialogStage("Согласование", null, "Вы действительно хотите отменить согласование с ролью Менеджер проекта?");
                } else {
                    setDialogStage("Согласование", null, "Вы действительно хотите отменить согласование?");

                }
                if (DialogController.result != null && DialogController.result.equals("confirm")) {
                    confirmTimeSheetPM.setSelected(false);
                    managerActionDelete();
                    DialogController.result = null;
                }
            } else {
                if (!ContextController.authorities.containsKey("confirmTimeSheetPM") ||
                        (ContextController.authorities.containsKey("confirmTimeSheetPM") && ContextController.authorities.get("confirmTimeSheetPM") != 1)) {
                    setDialogStage("Согласование", null, "Вы действительно хотите согласовать табель с ролью Менеджер проекта?");
                } else {
                    setDialogStage("Согласование", null, "Вы действительно хотите согласовать табель?");
                }
                if (DialogController.result != null && DialogController.result.equals("confirm")) {
                    confirmTimeSheetPM.setSelected(true);
                    managerActionAdd();
                    DialogController.result = null;
                }
            }
            approveState();
        });

        monthBox.getItems().addAll("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь");
        List<YearsRangeEntity> yearsRange = yearsRangeRepository.findAll();
        curYear = Integer.parseInt(yearsRange.get(0).getYear());
        startYear = Integer.parseInt(yearsRange.get(0).getStartYear());
        for (int i = startYear; i <= curYear; i++) {
            yearBox.getItems().add(String.valueOf(i));

        }
        css = this.getClass().getResource("/css/hideScroll.css").toExternalForm();
        anchorPane.getStylesheets().add(css);
        scrollBar.setMin(0);
        scrollBar.setOrientation(Orientation.VERTICAL);
        scrollBar.valueProperty().addListener((observable, oldValue, newValue) -> {
            fixedTimeSheetView.scrollTo(newValue.intValue());
            timeSheetView.scrollTo(newValue.intValue());
        });


        timeSheetView.getSelectionModel().getSelectedCells().addListener((ListChangeListener<TablePosition>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (TablePosition<?, ?> position : change.getAddedSubList()) {
                        columnIndex = position.getColumn();
                        System.out.println("Selected Column Index: " + columnIndex);
                    }
                }
            }
        });


    }

    public void show(ArrayList<Object> history, int backCount, String title, String s, GregorianCalendar date, List<String> allControllers) {
        System.out.println("user: " + s);
        stage.setTitle(title);
        initTimeSheet(s, date);
        this.allControllers = allControllers;
        allControllers.add(userIdNumber);
        stage.setOnCloseRequest(arg0 -> {
            allControllers.remove(userIdNumber);
            formClear();
        });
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
        fxWeaver.loadController(TimeSheetReportController.class).show(history, backCount, user);
    }

    public void openExportCommentsToExcelWindow(ActionEvent actionEvent) {
        setExportCommentsToExcelStage();
    }

    private void setExportCommentsToExcelStage() {
        fxWeaver.loadController(ExportCommentsToExcelController.class).show(history, backCount, user, date, timeSheetList.getTimesheetlist());
    }

    public void showComments() {
        fxWeaver.loadController(CommentsController.class).show(history, backCount, "Мои комментарии", workNum, workStage, user);
    }

    public void showApproveHistory() {
        fxWeaver.loadController(ApproveController.class).show(history, backCount, "История согласования", user, sdf5.format(date.getTime()), sdf4.format(date.getTime()));

    }

    public void showTaskPane() {
        fxWeaver.loadController(TaskPaneController.class).show(history, backCount, "Выбор задачи", user, this);
    }

    private void replaceState() {
        addBtn.setText("Добавить");
        replaceBtn.setDisable(true);
        taskBox.getSelectionModel().clearSelection();
        taskBox.getItems().clear();
        stageBox.getSelectionModel().clearSelection();
        stageBox.getItems().clear();
        noteTxt.clear();

    }

    private void editState() {
        replaceState();
        editTimeSheet.setText("Редактировать");
        editTimeSheet.setTextFill(Color.BLACK);
        timeSheetView.setEditable(false);
        fixedTimeSheetView.setEditable(false);
        noteTxt.setDisable(true);
        btnTask.setDisable(true);
        stageBox.setDisable(true);
        taskBox.setDisable(true);
    }

    public void initTimeSheet(String user, Calendar calendar) {
        formClear();

        this.user = user;
        userIdNumber = user.substring(0, user.indexOf(","));
        System.out.println("userIdNumber: " + userIdNumber);

        date.set(calendar.get(GregorianCalendar.YEAR), calendar.get(GregorianCalendar.MONTH), calendar.get(GregorianCalendar.DAY_OF_MONTH));

        addData(date);
        // exportToExcelController.initTimeSheetReport(user, date, data);
    }

    public void changeDate(ActionEvent actionEvent) {

        if (!monthBox.getSelectionModel().isEmpty() & !yearBox.getSelectionModel().isEmpty()) {
            formClear();

            date.set(Integer.parseInt(yearBox.getSelectionModel().getSelectedItem().toString()),
                    returnMonth(monthBox.getSelectionModel().getSelectedItem().toString()), 1);

            addData(date);
        } else {
           /* infoAlert.setTitle("Пустое значение");
            infoAlert.setHeaderText(null);
            infoAlert.setContentText("Выберите месяц и год");
            infoAlert.showAndWait();*/
        }
    }

    public void actionChangeDate(ActionEvent actionEvent) {
        Object source = actionEvent.getSource();
        if (!(source instanceof Button)) {
            return;
        }
        Button clickedButton = (Button) source;

        switch (clickedButton.getId()) {
            case "backBtn":
                formClear();

                if (date.get(GregorianCalendar.MONTH) == 0) {
                    date.set(date.get(GregorianCalendar.YEAR) - 1, 11, date.get(GregorianCalendar.DAY_OF_MONTH));
                } else {
                    date.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH) - 1, date.get(GregorianCalendar.DAY_OF_MONTH));
                }
                addData(date);
                break;
            case "forwardBtn":
                formClear();

                if (date.get(GregorianCalendar.MONTH) == 11) {
                    date.set(date.get(GregorianCalendar.YEAR) + 1, 0, date.get(GregorianCalendar.DAY_OF_MONTH));
                } else {
                    date.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH) + 1, date.get(GregorianCalendar.DAY_OF_MONTH));
                }
                addData(date);
                break;
        }
    }

    private void addData(GregorianCalendar date) {

        if (!ContextController.role.equals("Сотрудник")) {
            monthBox.setDisable(false);
            yearBox.setDisable(false);
            btnShow.setDisable(false);
            backBtn.setDisable(false);
            forwardBtn.setDisable(false);
            diffBox.setVisible(true);
            AnchorPane.setBottomAnchor(timeSheetView, 119.0);
            AnchorPane.setBottomAnchor(fixedTimeSheetView, 119.0);
        } else {
            totalBox.setVisible(true);
            AnchorPane.setBottomAnchor(timeSheetView, 56.0);
            AnchorPane.setBottomAnchor(fixedTimeSheetView, 56.0);
        }

        userLbl.setTextFill(Color.BLUE);
        String userNameStart = user.substring(user.indexOf(",") + 2);
        System.out.println(userNameStart);
        userLbl.setText(userNameStart.substring(0, userNameStart.indexOf(",")));
        System.out.println("user.substring: " + user.substring(0, user.indexOf(",")));
        dateLbl.setTextFill(Color.RED);
        dateLbl.setText(sdf.format(date.getTime()) + " " + sdf4.format(date.getTime()));

        System.out.println("Старт работы табеля: " + sdf3.format(new Date()));

        fillCrossTab();

        System.out.println("Crosstab заполнен: " + sdf3.format(new Date()));

        fillCurrentTimeSheet();

        System.out.println("Timesheet заполнен: " + sdf3.format(new Date()));

        fillDiffView();

        approveStatus();

        System.out.println("Статусы заполнены: " + sdf3.format(new Date()));

        approveState();

        System.out.println("Табель загружен: " + sdf3.format(new Date()));
    }

    private void fillDiffView() {

        Я.setText("");
        Я_ASUPD.setText("");
        О.setText("");
        О_ASUPD.setText("");
        Б.setText("");
        Б_ASUPD.setText("");
        Итог.setText("");
        Итог_ASUPD.setText("");

        dBconnection.openDB();
        try {
            System.out.println(sdf6.format(date.getTime()));
            fillFromAsupd("select 'Явка', sum(dw.daily_intensity) from public.task t join public.stage s on s.task_id = t.task_id " +
                    " join public.stage_type st on st.stage_type_id = s.stage_type_id" +
                    " join public.stage_daily sd on sd.stage_id = s.stage_id" +
                    " join public.daily_work dw on dw.daily_work_id = sd.daily_work_id" +
                    " join public.user u on u.user_id = dw.user_id where u.user_id_number = '" + user.substring(0, user.indexOf(",")) +
                    "' and to_char(dw.daily_work_date,'yyyy-MM')= '" + sdf2.format(date.getTime()) + "'");

            fillFromAsupd("select st.user_stage_type_name, sum(dw.daily_intensity) from public.user_stage s\n" +
                    " join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id\n" +
                    " join public.user_stage_daily sd on sd.user_stage_id = s.user_stage_id\n" +
                    " join public.daily_work dw on dw.daily_work_id = sd.daily_work_id\n" +
                    " join public.user u on u.user_id = dw.user_id where u.user_id_number = '" + user.substring(0, user.indexOf(",")) +
                    "' and to_char(dw.daily_work_date,'yyyy-MM')= '" + sdf2.format(date.getTime()) + "'" + " group by st.user_stage_type_name");
            System.out.println(user);
            System.out.println(user.substring(0, user.indexOf(",")));
            fillFrom1C("select worked,hospital,vacation,total from onec where num like '" + '%' + user.substring(0, user.indexOf(",")) +
                    "' and monthyear= '" + sdf6.format(date.getTime()) + "'");
        } catch (Exception e) {
            setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        } finally {
            dBconnection.queryClose();
            dBconnection.closeDB();
        }
        Я_ASUPD.setStyle("-fx-background-color: white");
        Я.setStyle("-fx-background-color: white");
        О_ASUPD.setStyle("-fx-background-color: white");
        О.setStyle("-fx-background-color: white");
        Б_ASUPD.setStyle("-fx-background-color: white");
        Б.setStyle("-fx-background-color: white");
        Итог_ASUPD.setStyle("-fx-background-color: white");
        totalForMonth.setStyle("-fx-background-color: white");
        Итог.setStyle("-fx-background-color: white");
        if (!Я_ASUPD.getText().isEmpty() && !Я.getText().isEmpty()) {
            if (Double.parseDouble(Я_ASUPD.getText()) > Double.parseDouble(Я.getText())) {
                Я_ASUPD.setStyle("-fx-background-color: #F7CAAC");
            } else if (Double.parseDouble(Я_ASUPD.getText()) < Double.parseDouble(Я.getText())) {
                Я_ASUPD.setStyle("-fx-background-color: #B4C6E7");
            } else {
                Я_ASUPD.setStyle("-fx-background-color: white");
            }
        } else {
            Я_ASUPD.setStyle("-fx-background-color: white");
        }
        if (!О_ASUPD.getText().isEmpty() && !О.getText().isEmpty()) {
            if (Double.parseDouble(О_ASUPD.getText()) > Double.parseDouble(О.getText())) {
                О_ASUPD.setStyle("-fx-background-color: #F7CAAC");
            } else if (Double.parseDouble(О_ASUPD.getText()) < Double.parseDouble(О.getText())) {
                О_ASUPD.setStyle("-fx-background-color: #B4C6E7");
            } else {
                О_ASUPD.setStyle("-fx-background-color: white");
            }
        } else {
            О_ASUPD.setStyle("-fx-background-color: white");
        }
        if (!Б_ASUPD.getText().isEmpty() && !Б.getText().isEmpty()) {
            if (Double.parseDouble(Б_ASUPD.getText()) > Double.parseDouble(Б.getText())) {
                Б_ASUPD.setStyle("-fx-background-color: #F7CAAC");
            } else if (Double.parseDouble(Б_ASUPD.getText()) < Double.parseDouble(Б.getText())) {
                Б_ASUPD.setStyle("-fx-background-color: #B4C6E7");
            } else {
                Б_ASUPD.setStyle("-fx-background-color: white");
            }
        } else {
            Б_ASUPD.setStyle("-fx-background-color: white");
        }
        if (!Итог_ASUPD.getText().isEmpty() && !Итог.getText().isEmpty()) {
            if (Double.parseDouble(Итог_ASUPD.getText()) > Double.parseDouble(Итог.getText())) {
                Итог_ASUPD.setStyle("-fx-background-color: #F7CAAC");
            } else if (Double.parseDouble(Итог_ASUPD.getText()) < Double.parseDouble(Итог.getText())) {
                Итог_ASUPD.setStyle("-fx-background-color: #B4C6E7");
            } else {
                Итог_ASUPD.setStyle("-fx-background-color: white");
            }
        } else {
            Итог_ASUPD.setStyle("-fx-background-color: white");
        }
    }

    private void approveStatus() {
        confirmTimeSheetLE.setSelected(false);
        confirmTimeSheetDH.setSelected(false);
        confirmTimeSheetPM.setSelected(false);

        specData.clear();
        specData(
                "SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve, ca.lead_fullname, ca.dep_head_fullname, ca.manager_fullname FROM public.current_approve ca " +
                        "join public.user u on u.user_id = ca.user_id " +
                        "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                        "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        if (specData.size() > 0) {
            if (specData.get(0).get(0).equals("t")) {
                confirmTimeSheetLE.setSelected(true);
            }

            if (specData.get(0).get(1).equals("t")) {
                confirmTimeSheetDH.setSelected(true);
            }

            if (specData.get(0).get(2).equals("t")) {
                confirmTimeSheetPM.setSelected(true);
            }
        }
    }

    private void approveState() {
        leadLbl.setText("");
        leadLbl.setTextFill(Color.DARKBLUE);
        depHeadLbl.setText("");
        depHeadLbl.setTextFill(Color.DARKBLUE);
        managerLbl.setText("");
        managerLbl.setTextFill(Color.DARKBLUE);
        confirmTimeSheetLE.setDisable(true);
        confirmTimeSheetDH.setDisable(true);
        confirmTimeSheetPM.setDisable(true);

        specData.clear();
        specData(
                "SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve, ca.lead_fullname, ca.dep_head_fullname, ca.manager_fullname FROM public.current_approve ca " +
                        "join public.user u on u.user_id = ca.user_id " +
                        "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                        "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        if ((ContextController.authorities.containsKey("confirmTimeSheetLE") && ContextController.authorities.get("confirmTimeSheetLE") == 1) & !confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetLE.setDisable(false);
        } else if ((ContextController.authorities.containsKey("confirmTimeSheetDH") && ContextController.authorities.get("confirmTimeSheetDH") == 1) &
                !confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetLE.setDisable(false);
        } else if ((ContextController.authorities.containsKey("confirmTimeSheetDH") && ContextController.authorities.get("confirmTimeSheetDH") == 1) & confirmTimeSheetLE.isSelected() & !confirmTimeSheetDH.isSelected()) {
            confirmTimeSheetLE.setDisable(false);
            confirmTimeSheetDH.setDisable(false);
        } else if (((ContextController.authorities.containsKey("confirmTimeSheetPM") && ContextController.authorities.get("confirmTimeSheetPM") == 1) | ContextController.role.equalsIgnoreCase("АУП")) & !confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetLE.setDisable(false);
        } else if (((ContextController.authorities.containsKey("confirmTimeSheetPM") && ContextController.authorities.get("confirmTimeSheetPM") == 1) | ContextController.role.equalsIgnoreCase("АУП")) & confirmTimeSheetLE.isSelected() &
                !confirmTimeSheetDH.isSelected()) {
            confirmTimeSheetLE.setDisable(false);
            confirmTimeSheetDH.setDisable(false);
        } else if (((ContextController.authorities.containsKey("confirmTimeSheetPM") &&
                ContextController.authorities.get("confirmTimeSheetPM") == 1) |
                ContextController.role.equalsIgnoreCase("АУП")) & confirmTimeSheetLE.isSelected() &
                confirmTimeSheetDH.isSelected() & !confirmTimeSheetPM.isSelected()) {
            confirmTimeSheetDH.setDisable(false);
            confirmTimeSheetPM.setDisable(false);
        } else if ((ContextController.authorities.containsKey("confirmTimeSheetSuper_user") && ContextController.authorities.get("confirmTimeSheetSuper_user") == 1) & confirmTimeSheetPM.isSelected() & confirmTimeSheetDH.isSelected() & confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetPM.setDisable(false);
        } else if ((ContextController.authorities.containsKey("confirmTimeSheetSuper_user") && ContextController.authorities.get("confirmTimeSheetSuper_user") == 1) & !confirmTimeSheetPM.isSelected() & confirmTimeSheetDH.isSelected() & confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetPM.setDisable(false);
            confirmTimeSheetDH.setDisable(false);

        } else if ((ContextController.authorities.containsKey("confirmTimeSheetSuper_user") && ContextController.authorities.get("confirmTimeSheetSuper_user") == 1) & !confirmTimeSheetPM.isSelected() & !confirmTimeSheetDH.isSelected() & confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetLE.setDisable(false);
            confirmTimeSheetDH.setDisable(false);

        } else if ((ContextController.authorities.containsKey("confirmTimeSheetSuper_user") && ContextController.authorities.get("confirmTimeSheetSuper_user") == 1) & !confirmTimeSheetPM.isSelected() & !confirmTimeSheetDH.isSelected() & !confirmTimeSheetLE.isSelected()) {
            confirmTimeSheetLE.setDisable(false);

        }

        if (confirmTimeSheetLE.isSelected() || (ContextController.authorities.containsKey("editTimeSheet") && ContextController.authorities.get("editTimeSheet") == 4)) {
            editTimeSheet.setDisable(true);
        } else {
            editTimeSheet.setDisable(false);
        }

        if (specData.size() > 0) {
            if (specData.get(0).get(0).equals("t")) {
                if (specData.get(0).get(3) != null) {
                    leadLbl.setText(specData.get(0).get(3).toString());
                } else {
                    leadLbl.setText("Нет");
                }
            }

            if (specData.get(0).get(1).equals("t")) {
                if (specData.get(0).get(4) != null) {
                    depHeadLbl.setText(specData.get(0).get(4).toString());
                } else {
                    depHeadLbl.setText("Нет");
                }
            }

            if (specData.get(0).get(2).equals("t")) {
                if (specData.get(0).get(5) != null) {
                    managerLbl.setText(specData.get(0).get(5).toString());
                } else {
                    managerLbl.setText("Нет");
                }
            }
        }
    }

    private void leadActionAdd() {
        specData.clear();
        specData("SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve FROM public.current_approve ca " +
                "join public.user u on u.user_id = ca.user_id " +
                "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        dBconnection.openDB();
        try {
            if (specData.size() == 0) {
                dBconnection.getStmt().execute("INSERT INTO public.current_approve (user_id, sheet_month, sheet_year, lead_approve, lead_fullname) VALUES " +
                        "((SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "'), '" +
                        sdf5.format(date.getTime()) + "', " +
                        "'" + sdf4.format(date.getTime()) + "', 'true', '" + ContextController.who + "')");
            } else {
                dBconnection.getStmt().execute("UPDATE public.current_approve SET lead_approve = 'true' " +
                        "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                        "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
                dBconnection.getStmt().execute("UPDATE public.current_approve SET lead_fullname = '" + ContextController.who + "' " +
                        "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                        "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
            }
            dBconnection.getC().commit();
            dBconnection.getStmt()
                    .execute("INSERT INTO public.approve_history (edit_user, user_role_id, decision, approver_role, approve_date, current_approve_id) VALUES " +
                            "('" + ContextController.who + "', " +
                            "(SELECT user_role_id FROM public.user_role WHERE user_role_name = '" + ContextController.role + "'), 'Согласовано', " +
                            "'Ведущий специалист', current_timestamp, " +
                            "(SELECT ca.current_approve_id FROM public.current_approve ca " +
                            "join public.user u on u.user_id = ca.user_id " +
                            "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                            "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'))");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
    }

    private void leadActionDelete() {
        specData.clear();
        specData("SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve FROM public.current_approve ca " +
                "join public.user u on u.user_id = ca.user_id " +
                "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        dBconnection.openDB();
        try {
            dBconnection.getStmt().execute("UPDATE public.current_approve SET lead_approve = 'false' " +
                    "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                    "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
            dBconnection.getStmt()
                    .execute("INSERT INTO public.approve_history (edit_user, user_role_id, decision, approver_role, approve_date, current_approve_id) VALUES " +
                            "('" + ContextController.who + "', " +
                            "(SELECT user_role_id FROM public.user_role WHERE user_role_name = '" + ContextController.role + "'), 'Отмена согласования', " +
                            "'Ведущий специалист', current_timestamp, " +
                            "(SELECT ca.current_approve_id FROM public.current_approve ca " +
                            "join public.user u on u.user_id = ca.user_id " +
                            "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                            "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'))");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
    }

    private void depHeadActionAdd() {
        specData.clear();
        specData("SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve FROM public.current_approve ca " +
                "join public.user u on u.user_id = ca.user_id " +
                "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        dBconnection.openDB();
        try {
            if (specData.size() == 0) {
                dBconnection.getStmt()
                        .execute("INSERT INTO public.current_approve (user_id, sheet_month, sheet_year, dep_head_approve, dep_head_fullname) VALUES " +
                                "((SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "'), '" +
                                sdf5.format(date.getTime()) + "', " +
                                "'" + sdf4.format(date.getTime()) + "', 'true', '" + ContextController.who + "')");
            } else {
                dBconnection.getStmt().execute("UPDATE public.current_approve SET dep_head_approve = 'true' " +
                        "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                        "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
                dBconnection.getStmt().execute("UPDATE public.current_approve SET dep_head_fullname = '" + ContextController.who + "' " +
                        "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                        "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
            }
            dBconnection.getC().commit();
            dBconnection.getStmt()
                    .execute("INSERT INTO public.approve_history (edit_user, user_role_id, decision, approver_role, approve_date, current_approve_id) VALUES " +
                            "('" + ContextController.who + "', " +
                            "(SELECT user_role_id FROM public.user_role WHERE user_role_name = '" + ContextController.role + "'), 'Согласовано', " +
                            "'Начальник отдела', current_timestamp, " +
                            "(SELECT ca.current_approve_id FROM public.current_approve ca " +
                            "join public.user u on u.user_id = ca.user_id " +
                            "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                            "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'))");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
    }

    private void depHeadActionDelete() {
        specData.clear();
        specData("SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve FROM public.current_approve ca " +
                "join public.user u on u.user_id = ca.user_id " +
                "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        dBconnection.openDB();
        try {
            dBconnection.getStmt().execute("UPDATE public.current_approve SET dep_head_approve = 'false' " +
                    "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                    "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
            dBconnection.getStmt()
                    .execute("INSERT INTO public.approve_history (edit_user, user_role_id, decision, approver_role, approve_date, current_approve_id) VALUES " +
                            "('" + ContextController.who + "', " +
                            "(SELECT user_role_id FROM public.user_role WHERE user_role_name = '" + ContextController.role + "'), 'Отмена согласования', " +
                            "'Начальник отдела', current_timestamp, " +
                            "(SELECT ca.current_approve_id FROM public.current_approve ca " +
                            "join public.user u on u.user_id = ca.user_id " +
                            "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                            "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'))");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
    }

    private void managerActionAdd() {
        specData.clear();
        specData("SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve FROM public.current_approve ca " +
                "join public.user u on u.user_id = ca.user_id " +
                "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        dBconnection.openDB();
        try {
            if (specData.size() == 0) {
                dBconnection.getStmt()
                        .execute("INSERT INTO public.current_approve (user_id, sheet_month, sheet_year, manager_approve, manager_fullname) VALUES " +
                                "((SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "'), '" +
                                sdf5.format(date.getTime()) + "', " +
                                "'" + sdf4.format(date.getTime()) + "', 'true', '" + ContextController.who + "')");
            } else {
                dBconnection.getStmt().execute("UPDATE public.current_approve SET manager_approve = 'true' " +
                        "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                        "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
                dBconnection.getStmt().execute("UPDATE public.current_approve SET manager_fullname = '" + ContextController.who + "' " +
                        "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                        "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
            }
            dBconnection.getC().commit();
            dBconnection.getStmt()
                    .execute("INSERT INTO public.approve_history (edit_user, user_role_id, decision, approver_role, approve_date, current_approve_id) VALUES " +
                            "('" + ContextController.who + "', " +
                            "(SELECT user_role_id FROM public.user_role WHERE user_role_name = '" + ContextController.role + "'), 'Согласовано', " +
                            "'Менеджер проекта', current_timestamp, " +
                            "(SELECT ca.current_approve_id FROM public.current_approve ca " +
                            "join public.user u on u.user_id = ca.user_id " +
                            "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                            "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'))");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
    }

    private void managerActionDelete() {
        specData.clear();
        specData("SELECT ca.lead_approve, ca.dep_head_approve, ca.manager_approve FROM public.current_approve ca " +
                "join public.user u on u.user_id = ca.user_id " +
                "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

        dBconnection.openDB();
        try {
            dBconnection.getStmt().execute("UPDATE public.current_approve SET manager_approve = 'false' " +
                    "WHERE sheet_month = '" + sdf5.format(date.getTime()) + "' AND sheet_year = '" + sdf4.format(date.getTime()) + "' AND " +
                    "user_id = (SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
            dBconnection.getStmt()
                    .execute("INSERT INTO public.approve_history (edit_user, user_role_id, decision, approver_role, approve_date, current_approve_id) VALUES " +
                            "('" + ContextController.who + "', " +
                            "(SELECT user_role_id FROM public.user_role WHERE user_role_name = '" + ContextController.role + "'), 'Отмена согласования', " +
                            "'Менеджер проекта', current_timestamp, " +
                            "(SELECT ca.current_approve_id FROM public.current_approve ca " +
                            "join public.user u on u.user_id = ca.user_id " +
                            "WHERE ca.sheet_month = '" + sdf5.format(date.getTime()) + "' AND ca.sheet_year = '" + sdf4.format(date.getTime()) +
                            "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "'))");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
    }

    private void fillCurrentTimeSheet() {
        for (ObservableList datum : data) {

            TimeSheet timeSheet = new TimeSheet();

            timeSheet.setWork_num(datum.get(1).toString());
            timeSheet.setWork_stage(datum.get(2).toString());
            timeSheet.setWork_note(checkVal((String) datum.get(3)));
            timeSheet.setDay1(checkVal((String) datum.get(4)));
            timeSheet.setDay2(checkVal((String) datum.get(5)));
            timeSheet.setDay3(checkVal((String) datum.get(6)));
            timeSheet.setDay4(checkVal((String) datum.get(7)));
            timeSheet.setDay5(checkVal((String) datum.get(8)));
            timeSheet.setDay6(checkVal((String) datum.get(9)));
            timeSheet.setDay7(checkVal((String) datum.get(10)));
            timeSheet.setDay8(checkVal((String) datum.get(11)));
            timeSheet.setDay9(checkVal((String) datum.get(12)));
            timeSheet.setDay10(checkVal((String) datum.get(13)));
            timeSheet.setDay11(checkVal((String) datum.get(14)));
            timeSheet.setDay12(checkVal((String) datum.get(15)));
            timeSheet.setDay13(checkVal((String) datum.get(16)));
            timeSheet.setDay14(checkVal((String) datum.get(17)));
            timeSheet.setDay15(checkVal((String) datum.get(18)));
            timeSheet.setDay16(checkVal((String) datum.get(19)));
            timeSheet.setDay17(checkVal((String) datum.get(20)));
            timeSheet.setDay18(checkVal((String) datum.get(21)));
            timeSheet.setDay19(checkVal((String) datum.get(22)));
            timeSheet.setDay20(checkVal((String) datum.get(23)));
            timeSheet.setDay21(checkVal((String) datum.get(24)));
            timeSheet.setDay22(checkVal((String) datum.get(25)));
            timeSheet.setDay23(checkVal((String) datum.get(26)));
            timeSheet.setDay24(checkVal((String) datum.get(27)));
            timeSheet.setDay25(checkVal((String) datum.get(28)));
            timeSheet.setDay26(checkVal((String) datum.get(29)));
            timeSheet.setDay27(checkVal((String) datum.get(30)));
            timeSheet.setDay28(checkVal((String) datum.get(31)));
            timeSheet.setDay29(checkVal((String) datum.get(32)));
            timeSheet.setDay30(checkVal((String) datum.get(33)));
            timeSheet.setDay31(checkVal((String) datum.get(34)));
            timeSheet.setEnd_perc(checkVal((String) datum.get(35)));
            timeSheetList.add(timeSheet);
        }

        if (timeSheetList.getTimesheetlist().size() > 0) {
            tableUpdate();
            sumTimeSheet();
        }
    }

    private String checkVal(String s) {
        if (s != null) {
            return s;
        } else {
            return "";
        }
    }

    private Double checkVal2(String s) {
        if (s != null) {
            return Double.parseDouble(s);
        } else {
            return 0.0;
        }
    }

    private Double checkDoubleVal(String s) {
        if (s != null) {
            return Double.parseDouble(s);
        } else {
            return 0.0;
        }
    }

    public void allowEdit(ActionEvent actionEvent) throws SQLException {
        if (editTimeSheet.getText().equalsIgnoreCase("редактировать")) {
            if (columnIndex == 0 /*&& timeSheetView != null && !timeSheetView.getSelectionModel().getSelectedItem().equals("")*/) {
                replaceBtn.setDisable(false);
            }
            dBconnection.openDB();
            dBconnection.query("SELECT tv.timesheet_view_id, tv.edit_user, date_trunc('second', tv.edit_start) FROM public.timesheet_view tv " +
                    "join public.user u on u.user_id = tv.user_id " +
                    "WHERE u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' " +
                    "AND tv.edit_start < current_timestamp AND edit_end > current_timestamp");
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                data3.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
            if (data3.size() == 0 || data3.get(0).get(1).toString().equals(ContextController.who)) {

                dBconnection.openDB();
                dBconnection.getStmt().execute("INSERT INTO public.timesheet_view (user_id, edit_user, edit_start, edit_end) VALUES " +
                        "((SELECT user_id FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "'), " +
                        "'" + ContextController.who + "', current_timestamp, current_timestamp + interval '3 hours')");
                dBconnection.getC().commit();
                dBconnection.closeDB();

                timeSheetView.setEditable(true);
                fixedTimeSheetView.setEditable(true);
                taskBox.getItems().add("[Не проектная]");
                List<String> taskBoxItems = timesheetTaskViewRepository.findByUserIdNumberAndStatusNameNotIgnoreCase(user.substring(0, user.indexOf(",")), "утверждено").stream().map(TimesheetTaskViewEntity::getTaskNumber).collect(Collectors.toList());
                taskBox.getItems().addAll(taskBoxItems);
               /* taskBox.getItems().addAll(data("SELECT task_number FROM timesheet_task_view " +
                        "WHERE u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND s.status_name != 'утверждено' " +
                        "ORDER BY task_number"));*/
                taskBox.setDisable(false);
                btnTask.setDisable(false);
                taskBox.getSelectionModel().select(0);
                taskBox.getSelectionModel().clearSelection();
                editTimeSheet.setTextFill(Color.RED);
                editTimeSheet.setText("Готово");
            } else {
              /*  infoAlert.setTitle("Табель на редактировании");
                infoAlert.setHeaderText(null);
                infoAlert.setContentText(
                        "В данный момент табель редактирует " + data3.get(0).get(1).toString() + ", редактирование начато " + data3.get(0).get(2).toString());
                infoAlert.showAndWait();*/
            }
        } else {

            dBconnection.openDB();
            dBconnection.getStmt().executeUpdate("DELETE FROM public.timesheet_view WHERE edit_user = '" + ContextController.who + "'");
            dBconnection.getC().commit();
            dBconnection.closeDB();
            replaceBtn.setDisable(true);
            addBtn.setText("Добавить");
            editTimeSheet.setTextFill(Color.BLACK);
            editTimeSheet.setText("Редактировать");
            taskBox.getSelectionModel().select(0);
            taskBox.getSelectionModel().clearSelection();
            taskBox.getItems().clear();
            taskBox.setDisable(true);
            btnTask.setDisable(true);
            stageBox.getItems().clear();
            stageBox.setDisable(true);
            noteTxt.clear();
            noteTxt.setDisable(true);
            addBtn.setDisable(true);
            timeSheetView.setEditable(false);
            fixedTimeSheetView.setEditable(false);
            noteTxt2.setVisible(false);
            changeBtn.setVisible(false);
        }

        data3.clear();
    }

    public void replaceTimeSheet() {
        replaceBtn.setStyle(null);
        String t = addBtn.getText().equals("Добавить") ? "Заменить" : "Добавить";
        addBtn.setText(t);
        if (t.equals("Добавить")) {
            replaceBtn.setStyle(null);
            replaceState();
        } else {
            replaceBtn.setStyle("-fx-background-color: lightblue;");
        }
    }

    private void processTaskTransition() {
        String userIdNumber = user.substring(0, user.indexOf(","));
        boolean isProject = !currentTask.contains("Не проектная");
        boolean isProjectTo = !taskBox.getValue().toString().contains("Не проектная");
        Optional<UserEntity> userEntity = userRepository.findByUserIdNumber(userIdNumber);
        if (userEntity.isPresent()) {
            LocalDate start = LocalDate.parse(sdf2.format(date.getTime()) + "-01");
            LocalDate end = LocalDate.parse(sdf2.format(date.getTime()) + "-" + checkMaximux());
            if (isProjectTo && isProject) {
                processProjectToProject(userEntity.get(), start, end);
            } else if (!isProjectTo && !isProject) {
                processNonProjectToNonProject(userEntity.get(), start, end);
            } else if (isProjectTo) {
                processProjectToNonProject(userEntity.get(), start, end);
            } else {
                processNonProjectToProject(userEntity.get(), start, end);
            }
        }


    }

    private void processProjectToProject(UserEntity user, LocalDate start, LocalDate end) {
        Optional<StageTypeEntity> currentStageTypeOpt = stageTypeRepository.findByStageTypeName(currentStage);
        Optional<TaskEntity> replacingTaskOpt = taskRepository.findByTaskNumber(taskBox.getValue().toString());
        Optional<StageTypeEntity> replacingStageTypeOpt = stageTypeRepository.findByStageTypeName(stageBox.getValue().toString().replace("[", "").replace("]", ""));
        if (replacingTaskOpt.isPresent() && currentStageTypeOpt.isPresent() && replacingStageTypeOpt.isPresent()) {
            Optional<StageEntity> replacingStageOpt = stageRepository.findByTaskIdAndStageTypeId(replacingTaskOpt.get(), replacingStageTypeOpt.get());
            StageEntity replacingStage;
            if (!replacingStageOpt.isPresent()) {
                replacingStage = new StageEntity();
                replacingStage.setStageTypeId(replacingStageTypeOpt.get());
                replacingStage.setStageNote(noteTxt.getText());
                replacingStage.setTaskId(replacingTaskOpt.get());
                stageRepository.save(replacingStage);
            } else {
                replacingStage = replacingStageOpt.get();
            }
            List<ViewTimesheetTaskIntensityEntity> currentTaskIntensityList = viewTimesheetTaskIntensityRepository.findByUserIdNumberIgnoreCaseAndTaskNumberIgnoreCaseAndDailyWorkDateBetween(user.getUserIdNumber(), currentTask, start, end).stream().filter(v -> v.getStageTypeId() == currentStageTypeOpt.get().getStageTypeId()).collect(Collectors.toList());
            for (ViewTimesheetTaskIntensityEntity current : currentTaskIntensityList) {
                Optional<StageDailyEntity> currentStageDailyOpt = stageDailyRepository.findById(current.getStageDailyId());
                if (currentStageDailyOpt.isPresent()) {
                    currentStageDailyOpt.get().setStageId(replacingStage); // now stage daily refer to replacing task stage
                    stageDailyRepository.save(currentStageDailyOpt.get());
                }
                Optional<StageEntity> currentStageOpt = stageRepository.findById(current.getStageId());
                if (currentStageOpt.isPresent()) {
                    List<StageDailyEntity> stageDailyEntities = stageDailyRepository.findByStageId(currentStageOpt.get());
                    if (stageDailyEntities.isEmpty()) {
                        List<StageNoteEntity> currentStageNoteList = stageNoteRepository.findByStageId(currentStageOpt.get());
                        stageNoteRepository.deleteAll(currentStageNoteList);
                        stageRepository.delete(currentStageOpt.get());
                    }
                }
            }
        }
    }

    private void processProjectToNonProject(UserEntity user, LocalDate start, LocalDate end) {
        System.out.println("11111111111111");
        Optional<UserStageTypeEntity> currentUserStageTypeOpt = userStageTypeRepository.findByUserStageTypeName(currentStage);
        Optional<TaskEntity> replacingTaskOpt = taskRepository.findByTaskNumber(taskBox.getValue().toString());
        Optional<StageTypeEntity> replacingStageTypeOpt = stageTypeRepository.findByStageTypeName(stageBox.getValue().toString().replace("[", "").replace("]", ""));
        if (replacingTaskOpt.isPresent() && currentUserStageTypeOpt.isPresent() && replacingStageTypeOpt.isPresent()) {
            Optional<StageEntity> replacingStageOpt = stageRepository.findByTaskIdAndStageTypeId(replacingTaskOpt.get(), replacingStageTypeOpt.get());
            StageEntity replacingStage;
            if (!replacingStageOpt.isPresent()) {
                replacingStage = new StageEntity();
                replacingStage.setStageTypeId(replacingStageTypeOpt.get());
                replacingStage.setStageNote(noteTxt.getText());
                replacingStage.setTaskId(replacingTaskOpt.get());
                stageRepository.save(replacingStage);
            } else {
                replacingStage = replacingStageOpt.get();
            }
            Optional<ViewTimesheetNonProjectIntensityEntity> currentNonProject = viewTimesheetNonProjectIntensityRepository.findByUserIdNumberAndUserStageTypeIdAndDailyWorkDateBetween(user.getUserIdNumber(), currentUserStageTypeOpt.get().getUserStageTypeId(), start, end).stream().findFirst();
            if (currentNonProject.isPresent()) {
                Optional<UserStageEntity> currentUserStage = userStageRepository.findById(currentNonProject.get().getUserStageId());
                if (currentUserStage.isPresent()) {
                    List<UserStageDailyEntity> userStageDailyEntityList = userStageDailyRepository.findByUserStageId(currentUserStage.get()).stream().filter(v -> !v.getDailyWorkId().getDailyWorkDate().toLocalDate().isBefore(start) && !v.getDailyWorkId().getDailyWorkDate().toLocalDate().isAfter(end)).collect(Collectors.toList());
                    for (UserStageDailyEntity userStageDailyEntity : userStageDailyEntityList) {
                        StageDailyEntity stageDailyEntity = new StageDailyEntity();
                        stageDailyEntity.setStageId(replacingStage);
                        stageDailyEntity.setDailyWorkId(userStageDailyEntity.getDailyWorkId());
                        stageDailyRepository.save(stageDailyEntity);
                    }
                    userStageDailyRepository.deleteAll(userStageDailyEntityList);
                    List<UserStageDailyEntity> currentUserStageDailyList = userStageDailyRepository.findByUserStageId(currentUserStage.get());
                    if (currentUserStageDailyList.isEmpty()) {
                        List<UserStageNoteEntity> currentUserStageNoteList = userStageNoteRepository.findByUserStageId(currentUserStage.get());
                        userStageNoteRepository.deleteAll(currentUserStageNoteList);
                        userStageRepository.delete(currentUserStage.get());
                    }

                }
            }

        }

    }

    private void processNonProjectToNonProject(UserEntity user, LocalDate start, LocalDate end) {
        Optional<UserStageTypeEntity> currentUserStageTypeOpt = userStageTypeRepository.findByUserStageTypeName(currentStage);
        Optional<UserStageTypeEntity> replacingUserStageTypeOpt = userStageTypeRepository.findByUserStageTypeName(stageBox.getValue().toString().replace("[", "").replace("]", ""));
        if (replacingUserStageTypeOpt.isPresent() && currentUserStageTypeOpt.isPresent()) {
            Optional<UserStageEntity> replacingUserStageOpt = userStageRepository.findByUserIdAndUserStageTypeId(user, replacingUserStageTypeOpt.get());
            Optional<UserStageEntity> currentUserStageOpt = userStageRepository.findByUserIdAndUserStageTypeId(user, currentUserStageTypeOpt.get());
            if (currentUserStageOpt.isPresent()) {
                UserStageEntity replacingUserStage;
                if (!replacingUserStageOpt.isPresent()) {
                    replacingUserStage = new UserStageEntity();
                    replacingUserStage.setUserStageTypeId(replacingUserStageTypeOpt.get());
                    replacingUserStage.setUserId(user);
                    replacingUserStage.setUserStageNote(noteTxt.getText());
                    userStageRepository.save(replacingUserStage);
                } else {
                    replacingUserStage = replacingUserStageOpt.get();
                }
                List<UserStageDailyEntity> userStageDailyEntityList = userStageDailyRepository.findByUserStageId(currentUserStageOpt.get()).stream().filter(v -> !v.getDailyWorkId().getDailyWorkDate().toLocalDate().isBefore(start) && !v.getDailyWorkId().getDailyWorkDate().toLocalDate().isAfter(end)).collect(Collectors.toList());
                for (UserStageDailyEntity userStageDailyEntity : userStageDailyEntityList) {
                    userStageDailyEntity.setUserStageId(replacingUserStage);
                }
                userStageDailyRepository.saveAll(userStageDailyEntityList);
                userStageDailyEntityList = userStageDailyRepository.findByUserStageId(currentUserStageOpt.get());
                if (userStageDailyEntityList.isEmpty()) {
                    List<UserStageNoteEntity> currentUserStageNoteList = userStageNoteRepository.findByUserStageId(currentUserStageOpt.get());
                    userStageNoteRepository.deleteAll(currentUserStageNoteList);
                    userStageRepository.delete(currentUserStageOpt.get());
                }
            }
        }

    }

    private void processNonProjectToProject(UserEntity user, LocalDate start, LocalDate end) {
        Optional<UserStageTypeEntity> replacingUserStageTypeOpt = userStageTypeRepository.findByUserStageTypeName(stageBox.getValue().toString().replace("[", "").replace("]", ""));
        Optional<TaskEntity> currentTaskOpt = taskRepository.findByTaskNumber(currentTask);
        Optional<StageTypeEntity> currentStageTypeOpt = stageTypeRepository.findByStageTypeName(currentStage);
        if (replacingUserStageTypeOpt.isPresent() && currentTaskOpt.isPresent() && currentStageTypeOpt.isPresent()) {
            Optional<UserStageEntity> replacingUserStageOpt = userStageRepository.findByUserIdAndUserStageTypeId(user, replacingUserStageTypeOpt.get());
            UserStageEntity replacingUserStage;
            if (!replacingUserStageOpt.isPresent()) {
                replacingUserStage = new UserStageEntity();
                replacingUserStage.setUserStageTypeId(replacingUserStageTypeOpt.get());
                replacingUserStage.setUserId(user);
                userStageRepository.save(replacingUserStage);

            } else {
                replacingUserStage = replacingUserStageOpt.get();
            }

            List<ViewTimesheetTaskIntensityEntity> currentTaskIntensityList = viewTimesheetTaskIntensityRepository.findByUserIdNumberIgnoreCaseAndTaskNumberIgnoreCaseAndDailyWorkDateBetween(user.getUserIdNumber(), currentTask, start, end).stream().filter(v -> v.getStageTypeId() == currentStageTypeOpt.get().getStageTypeId()).collect(Collectors.toList());
            for (ViewTimesheetTaskIntensityEntity current : currentTaskIntensityList) {
                Optional<StageDailyEntity> currentStageDailyOpt = stageDailyRepository.findById(current.getStageDailyId());
                if (currentStageDailyOpt.isPresent()) {
                    UserStageDailyEntity userStageDailyEntity = new UserStageDailyEntity();
                    userStageDailyEntity.setUserStageId(replacingUserStage);
                    userStageDailyEntity.setDailyWorkId(currentStageDailyOpt.get().getDailyWorkId());
                    userStageDailyRepository.save(userStageDailyEntity);
                    stageDailyRepository.delete(currentStageDailyOpt.get());
                }
            }
            Optional<StageEntity> currentStageOpt = stageRepository.findByTaskIdAndStageTypeId(currentTaskOpt.get(), currentStageTypeOpt.get());
            if (currentStageOpt.isPresent()) {
                List<StageDailyEntity> currentStageDaily = stageDailyRepository.findByStageId(currentStageOpt.get());
                if (currentStageDaily.isEmpty()) {
                    List<StageNoteEntity> currentStageNoteList = stageNoteRepository.findByStageId(currentStageOpt.get());
                    stageNoteRepository.deleteAll(currentStageNoteList);
                    stageRepository.delete(currentStageOpt.get());
                }
            }

        }
    }


    public void addTimeSheet() {
        try {
            if (addBtn.getText().equals("Заменить")) {
                setDialogStage("", "", "Вы действительно хотите заменить задачу?", DialogController.DialogType.QUESTION);
                if (DialogController.result.equals("confirm")) {
                    processTaskTransition();
                    formClear();
                    addData(date);
                } else {
                    addBtn.setText("Добавить");
                    replaceBtn.setDisable(true);
                    replaceState();
                }
            } else {
                removeSum();
                addBtn.setDisable(true);
                noteTxt.setDisable(true);

                TimeSheet timeSheet = new TimeSheet();
                String task = taskBox.getSelectionModel().getSelectedItem().toString().replaceFirst("\\[", "");
                StringBuilder sb = new StringBuilder();
                String reverse = new StringBuilder().append(task).reverse().toString();
                task = reverse.replaceFirst("\\]", "");
                task = new StringBuilder().append(task).reverse().toString();
                timeSheet.setWork_num(task);
                timeSheet.setWork_stage(stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", ""));
                timeSheet.setWork_note(noteTxt.getText());

                dBconnection.openDB();
                System.out.println("task");
                System.out.println(task);
                if (task.equals("Не проектная")) {
                    try {
                        dBconnection.query("SELECT user_stage_id from public.user_stage us " +
                                "join public.user u on u.user_id = us.user_id " +
                                "join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id " +
                                "WHERE u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' " +
                                "AND ust.user_stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "'");
                        if (!dBconnection.getRs().next()) {
                            dBconnection.getStmt().execute("INSERT INTO public.user_stage (user_id, user_stage_type_id, user_stage_note) " +
                                    "WITH t1 AS (SELECT user_id from public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "'), " +
                                    "t2 AS (SELECT user_stage_type_id FROM public.user_stage_type WHERE user_stage_type_name = '" +
                                    stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "') " +
                                    "SELECT t1.user_id, t2.user_stage_type_id, '" + noteTxt.getText() + "' " +
                                    "FROM t1, t2");

                            System.out.println("В первый заход");
                            dBconnection.getC().commit();
                        }
                    } catch (SQLException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                    }

                    try {
                        dBconnection.getStmt().execute("UPDATE public.user_stage SET user_stage_note = '" + noteTxt.getText() + "' " +
                                "WHERE user_stage_id = (SELECT user_stage_id FROM public.user_stage s " +
                                "join public.user u on u.user_id = s.user_id " +
                                "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                                "WHERE u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                                "st.user_stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "')");

                        dBconnection.getStmt()
                                .execute("INSERT INTO public.user_stage_note (user_stage_note_date, user_stage_note_text, user_stage_id, user_id) VALUES " +
                                        "(current_timestamp, '" + noteTxt.getText() + "', (SELECT user_stage_id FROM public.user_stage s " +
                                        "join public.user u on u.user_id = s.user_id " +
                                        "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                                        "WHERE u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                                        "st.user_stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") +
                                        "'), " +
                                        "(SELECT user_id FROM public.user " +
                                        "WHERE user_fullname = '" + ContextController.who + "'))");

                        System.out.println("Во второй заход");

                        dBconnection.getC().commit();
                    } catch (SQLException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                    }
                } else {
                    try {
                        dBconnection.query("SELECT stage_id from public.stage s " +
                                "join public.task t on t.task_id = s.task_id " +
                                "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                                "WHERE t.task_number = '" + task + "' " +
                                "AND st.stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "'");
                        if (!dBconnection.getRs().next()) {
                            dBconnection.getStmt().execute("INSERT INTO public.stage (task_id, stage_type_id, stage_note) " +
                                    "WITH t1 AS (SELECT task_id from public.task WHERE task_number = '" +
                                    task + "'), " +
                                    "t2 AS (SELECT stage_type_id FROM public.stage_type WHERE stage_type_name = '" +
                                    stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "') " +
                                    "SELECT t1.task_id, t2.stage_type_id, '" + noteTxt.getText() + "' " +
                                    "FROM t1, t2");
                            dBconnection.getC().commit();
                        }
                    } catch (SQLException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                    }

                    try {
                        dBconnection.getStmt().execute("UPDATE public.stage SET stage_note = '" + noteTxt.getText() + "' " +
                                "WHERE stage_id = (SELECT stage_id FROM public.stage s " +
                                "join public.task t on t.task_id = s.task_id " +
                                "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                                "WHERE t.task_number = '" + task + "' AND " +
                                "st.stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "')");

                        dBconnection.getStmt().execute("INSERT INTO public.stage_note (stage_note_date, stage_note_text, stage_id, user_id) VALUES " +
                                "(current_timestamp, '" + noteTxt.getText() + "', (SELECT stage_id FROM public.stage s " +
                                "join public.task t on t.task_id = s.task_id " +
                                "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                                "WHERE t.task_number = '" + task + "' AND " +
                                "st.stage_type_name = '" + stageBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "'), " +
                                "(SELECT user_id FROM public.user " +
                                "WHERE user_fullname = '" + ContextController.who + "'))");

                        dBconnection.getC().commit();
                    } catch (SQLException e) {
                        log.error(e.getMessage());
                        e.printStackTrace();
                    }
                }

                dBconnection.closeDB();

                timeSheetList.add(timeSheet);

                taskBox.getSelectionModel().clearSelection();
                if (timeSheetList.getTimesheetlist().size() == 1) {
                    tableUpdate();
                }

                sumTimeSheet();
            }
        } catch (RuntimeException re) {
            log.error(Arrays.toString(re.getStackTrace()));
            re.printStackTrace();
        }
    }

    private void sumTimeSheet() {

        if (!timeSheetList.getTimesheetlist().get(timeSheetList.getTimesheetlist().size() - 1).getWork_stage().equals("Итого")) {

            try {
                dBconnection.openDB();
                data2.clear();
                dBconnection.query("SELECT * " +
                        "FROM crosstab(" +
                        "'SELECT ''Итого'', dw.day_num, sum(dw.daily_intensity) FROM " +
                        "public.daily_work dw " +
                        "join public.user u on u.user_id = dw.user_id " +
                        "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" +
                        sdf2.format(date.getTime()) + "-" + checkMaximux() + "'' AND u.user_id_number = ''" + user.substring(0, user.indexOf(",")) + "''" +
                        "GROUP BY dw.day_num', " +
                        "'SELECT d from generate_series(1,31) d') " +
                        "AS (task_number text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                        "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                        "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                        "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                        "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                        "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)");
                while (dBconnection.getRs().next()) {
                    ObservableList<String> row = FXCollections.observableArrayList();
                    for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                        //Перебор колонок
                        row.add(dBconnection.getRs().getString(i));
                    }
                    data2.add(row);
                }
                dBconnection.queryClose();
                dBconnection.closeDB();
                Double total2 = 0.0;
                if (data2.size() != 0) {
                    TimeSheet nulTimeSheet = new TimeSheet();
                    timeSheetList.add(nulTimeSheet);

                    TimeSheet timeSheet = new TimeSheet();
                    Double total = 0.0;
                    timeSheet.setWork_stage(data2.get(0).get(0).toString());
                    timeSheet.setDay1(checkVal((String) data2.get(0).get(1)));
                    total += checkDoubleVal((String) data2.get(0).get(1));
                    timeSheet.setDay2(checkVal((String) data2.get(0).get(2)));
                    total += checkDoubleVal((String) data2.get(0).get(2));
                    timeSheet.setDay3(checkVal((String) data2.get(0).get(3)));
                    total += checkDoubleVal((String) data2.get(0).get(3));
                    timeSheet.setDay4(checkVal((String) data2.get(0).get(4)));
                    total += checkDoubleVal((String) data2.get(0).get(4));
                    timeSheet.setDay5(checkVal((String) data2.get(0).get(5)));
                    total += checkDoubleVal((String) data2.get(0).get(5));
                    timeSheet.setDay6(checkVal((String) data2.get(0).get(6)));
                    total += checkDoubleVal((String) data2.get(0).get(6));
                    timeSheet.setDay7(checkVal((String) data2.get(0).get(7)));
                    total += checkDoubleVal((String) data2.get(0).get(7));
                    timeSheet.setDay8(checkVal((String) data2.get(0).get(8)));
                    total += checkDoubleVal((String) data2.get(0).get(8));
                    timeSheet.setDay9(checkVal((String) data2.get(0).get(9)));
                    total += checkDoubleVal((String) data2.get(0).get(9));
                    timeSheet.setDay10(checkVal((String) data2.get(0).get(10)));
                    total += checkDoubleVal((String) data2.get(0).get(10));
                    timeSheet.setDay11(checkVal((String) data2.get(0).get(11)));
                    total += checkDoubleVal((String) data2.get(0).get(11));
                    timeSheet.setDay12(checkVal((String) data2.get(0).get(12)));
                    total += checkDoubleVal((String) data2.get(0).get(12));
                    timeSheet.setDay13(checkVal((String) data2.get(0).get(13)));
                    total += checkDoubleVal((String) data2.get(0).get(13));
                    timeSheet.setDay14(checkVal((String) data2.get(0).get(14)));
                    total += checkDoubleVal((String) data2.get(0).get(14));
                    timeSheet.setDay15(checkVal((String) data2.get(0).get(15)));
                    total += checkDoubleVal((String) data2.get(0).get(15));
                    timeSheet.setDay16(checkVal((String) data2.get(0).get(16)));
                    total += checkDoubleVal((String) data2.get(0).get(16));
                    timeSheet.setDay17(checkVal((String) data2.get(0).get(17)));
                    total += checkDoubleVal((String) data2.get(0).get(17));
                    timeSheet.setDay18(checkVal((String) data2.get(0).get(18)));
                    total += checkDoubleVal((String) data2.get(0).get(18));
                    timeSheet.setDay19(checkVal((String) data2.get(0).get(19)));
                    total += checkDoubleVal((String) data2.get(0).get(19));
                    timeSheet.setDay20(checkVal((String) data2.get(0).get(20)));
                    total += checkDoubleVal((String) data2.get(0).get(20));
                    timeSheet.setDay21(checkVal((String) data2.get(0).get(21)));
                    total += checkDoubleVal((String) data2.get(0).get(21));
                    timeSheet.setDay22(checkVal((String) data2.get(0).get(22)));
                    total += checkDoubleVal((String) data2.get(0).get(22));
                    timeSheet.setDay23(checkVal((String) data2.get(0).get(23)));
                    total += checkDoubleVal((String) data2.get(0).get(23));
                    timeSheet.setDay24(checkVal((String) data2.get(0).get(24)));
                    total += checkDoubleVal((String) data2.get(0).get(24));
                    timeSheet.setDay25(checkVal((String) data2.get(0).get(25)));
                    total += checkDoubleVal((String) data2.get(0).get(25));
                    timeSheet.setDay26(checkVal((String) data2.get(0).get(26)));
                    total += checkDoubleVal((String) data2.get(0).get(26));
                    timeSheet.setDay27(checkVal((String) data2.get(0).get(27)));
                    total += checkDoubleVal((String) data2.get(0).get(27));
                    timeSheet.setDay28(checkVal((String) data2.get(0).get(28)));
                    total += checkDoubleVal((String) data2.get(0).get(28));
                    timeSheet.setDay29(checkVal((String) data2.get(0).get(29)));
                    total += checkDoubleVal((String) data2.get(0).get(29));
                    timeSheet.setDay30(checkVal((String) data2.get(0).get(30)));
                    total += checkDoubleVal((String) data2.get(0).get(30));
                    timeSheet.setDay31(checkVal((String) data2.get(0).get(31)));
                    total += checkDoubleVal((String) data2.get(0).get(31));
                    System.out.println("total: " + total);
                    total2 += total;
                    timeSheet.setEnd_perc(String.valueOf(total2));
                    timeSheetList.add(timeSheet);
                }
                // timeSheetList.getTimesheetlist().get(data2.size()-1).setEnd_perc(String.valueOf(total2));
                fillDiffView();
            } catch (Exception e) {
                setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
                log.error(e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void tableUpdate() {

        InputStream inp;
        Properties props = new Properties();
        System.out.println("userprofile: " + userprofile);
        try {
            inp = new FileInputStream(userprofile + "\\ASUPD\\config\\sheetConfig.ini");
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
        }

        timeSheetView.getSelectionModel().setCellSelectionEnabled(true);
        timeSheetView.getColumns().clear();
        timeSheetView.setColumnResizePolicy(UNCONSTRAINED_RESIZE_POLICY);
        fixedTimeSheetView.getSelectionModel().setCellSelectionEnabled(true);
        fixedTimeSheetView.getColumns().clear();
        fixedTimeSheetView.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        TableColumn tableCol1 = new TableColumn("Задача");
        if (taskColWidth.equals("")) {
            tableCol1.setPrefWidth(200);
        } else {
            tableCol1.setPrefWidth(Double.parseDouble(taskColWidth));
        }
        tableCol1.setCellValueFactory(new PropertyValueFactory<TimeSheet, String>("work_num"));
        tableCol1.setSortable(false);
        tableCol1.widthProperty().addListener((observable, oldValue, newValue) -> {
            taskColWidth = newValue.toString();
        });
        //    if (ContextController.role.equalsIgnoreCase("Super_user") || ContextController.role.equalsIgnoreCase("Admin")) {
           /* tableCol1.setCellFactory(c ->
                    new TableComboBoxCell(timeSheetView, (TableColumn) c, editTimeSheet, "Табель", taskRepository, timesheetTaskViewRepository, viewTimesheetTaskIntensityRepository, dialogController, stageTypeRepository, stageRepository, user.substring(0, user.indexOf(",")), sdf2.format(date.getTime()) + "-01", sdf2.format(date.getTime()) + "-" + checkMaximux()));
        */

        tableCol1.setCellFactory(new Callback<TableColumn, TableCell>() {

            public TableCell call(TableColumn param) {

                return new TableCell<ObservableList, String>() {

                    private final Text newText;

                    {
                        newText = new Text();
                        newText.wrappingWidthProperty().bind(tableCol1.widthProperty());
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
                        int index;
                        System.out.println("index");
                        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
                            System.out.println("index: " + getTableRow().getIndex());
                            index = getTableRow().getIndex();
                            System.out.println(((TimeSheet) timeSheetView.getItems().get(index)).getWork_stage());
                            currentStage = ((TimeSheet) timeSheetView.getItems().get(index)).getWork_stage();
                            System.out.println("currentStage: " + currentStage);
                            currentTask = ((TimeSheet) timeSheetView.getItems().get(index)).getWork_num();
                            System.out.println("currentTask: " + currentTask);

                        }
                        if (selected && !currentTask.isEmpty()) {
                            newText.setFill(Color.WHITE);
                            setGraphic(newText);

                            if (editTimeSheet.getText().equals("Готово")) {
                                replaceBtn.setDisable(false);
                            }
                        } else {
                            if (timeSheetView.getFocusModel().getFocusedCell().getColumn() != 0) {
                                replaceBtn.setDisable(true);
                            }
                            newText.setFill(Color.BLACK);
                            setGraphic(newText);

                        }
                    }
                };
            }
        });
        //      }
        TableColumn tableCol2 = new TableColumn("Этап");
        if (stageColWidth.equals("")) {
            tableCol2.setPrefWidth(160);
        } else {
            tableCol2.setPrefWidth(Double.parseDouble(stageColWidth));
        }
        tableCol2.setCellValueFactory(new PropertyValueFactory<TimeSheet, String>("work_stage"));
        tableCol2.setSortable(false);
        tableCol2.widthProperty().addListener((observable, oldValue, newValue) -> {
            stageColWidth = newValue.toString();
        });

        TableColumn tableCol3 = new TableColumn("Комментарий");
        if (commentColWidth.equals("")) {
            tableCol3.setPrefWidth(300);
        } else {
            tableCol3.setPrefWidth(Double.parseDouble(commentColWidth));
        }
        tableCol3.setCellValueFactory(new PropertyValueFactory<TimeSheet, String>("work_note"));

        tableCol3.widthProperty().addListener((observable, oldValue, newValue) -> {
            commentColWidth = newValue.toString();
        });

        tableCol3.setCellFactory(new Callback<TableColumn, TableCell>() {

            public TableCell call(TableColumn param) {

                return new TableCell<ObservableList, String>() {

                    private final Text newText;

                    {
                        newText = new Text();
                        newText.wrappingWidthProperty().bind(tableCol3.widthProperty());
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

                            if (editTimeSheet.getText().equals("Готово")) {
                                for (TimeSheet timeSheet : timeSheetList.getTimesheetlist()) {
                                    if (timeSheet.equals(timeSheetView.getSelectionModel().getSelectedItem()) & !timeSheet.getWork_num().equals("") &
                                            !timeSheet.getWork_num().equals("Готово") & !timeSheet.getWork_num().equals("Не проектная")) {
                                        noteTxt2.setVisible(true);
                                        changeBtn.setVisible(true);
                                        taskBox.setDisable(true);
                                        btnTask.setDisable(true);
                                        stageBox.setDisable(true);
                                        noteTxt2.setText(data("SELECT stn.stage_note_text FROM public.stage_note stn " +
                                                "join public.stage s on s.stage_id = stn.stage_id " +
                                                "join public.user u on u.user_id = stn.user_id " +
                                                "join public.task t on t.task_id = s.task_id " +
                                                "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                                                "WHERE t.task_number = '" + timeSheet.getWork_num() + "' AND " +
                                                "st.stage_type_name = '" + timeSheet.getWork_stage() + "' AND " +
                                                "u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                                                "stn.stage_note_date = (SELECT max(stgn.stage_note_date) FROM public.stage_note stgn WHERE stgn.stage_note_date < '" +
                                                sdf2.format(date.getTime()) + "-" + checkMaximux() + " 23:59:59" + "' AND " +
                                                "stgn.stage_id = s.stage_id AND stgn.user_id = u.user_id)").toString().replace("[", "").replace("]", ""));

                                        workNum = timeSheet.getWork_num();
                                        workStage = timeSheet.getWork_stage();
                                    } else if (timeSheet.equals(timeSheetView.getSelectionModel().getSelectedItem()) &
                                            timeSheet.getWork_num().equals("Не проектная")) {
                                        noteTxt2.setVisible(true);
                                        changeBtn.setVisible(true);
                                        taskBox.setDisable(true);
                                        btnTask.setDisable(true);
                                        stageBox.setDisable(true);
                                        noteTxt2.setText(data("SELECT stn.user_stage_note_text FROM public.user_stage_note stn " +
                                                "join public.user_stage s on s.user_stage_id = stn.user_stage_id " +
                                                "join public.user u on u.user_id = stn.user_id " +
                                                "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                                                "WHERE st.user_stage_type_name = '" + timeSheet.getWork_stage() + "' AND " +
                                                "u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                                                "stn.user_stage_note_date = (SELECT max(stgn.user_stage_note_date) FROM public.user_stage_note stgn WHERE stgn.user_stage_note_date < '" +
                                                sdf2.format(date.getTime()) + "-" + checkMaximux() + " 23:59:59" + "' AND " +
                                                "stgn.user_stage_id = s.user_stage_id AND stgn.user_id = u.user_id)").toString().replace("[", "")
                                                .replace("]", ""));

                                        workNum = timeSheet.getWork_num();
                                        workStage = timeSheet.getWork_stage();
                                    } else if (timeSheet.equals(timeSheetView.getSelectionModel().getSelectedItem()) &
                                            (timeSheet.getWork_num().equals("") | timeSheet.getWork_num().equals("Готово"))) {
                                        noteTxt2.setVisible(false);
                                        changeBtn.setVisible(false);
                                        taskBox.setDisable(false);
                                        btnTask.setDisable(false);
                                    }
                                }
                            }
                        } else {
                            if (timeSheetView.getFocusModel().getFocusedCell().getColumn() != 2) {
                                noteTxt2.setVisible(false);
                                changeBtn.setVisible(false);
                                if (editTimeSheet.getText().equalsIgnoreCase("Готово")) {
                                    taskBox.setDisable(false);
                                    btnTask.setDisable(false);
                                }
                            }
                            newText.setFill(Color.BLACK);
                            setGraphic(newText);
                        }
                    }
                };
            }
        });
        tableCol3.setSortable(false);

        TableColumn tableCol4 = new TableColumn("%, нач.");
        if (procStartColWidth.equals("")) {
            tableCol4.setPrefWidth(70);
        } else {
            tableCol4.setPrefWidth(Double.parseDouble(procStartColWidth));
        }
        tableCol4.setCellValueFactory(new PropertyValueFactory<TimeSheet, String>("start_perc"));
        /*tableCol4.setCellFactory(column -> EditCell.createStringEditCell());*/
        tableCol4.setStyle("-fx-alignment: CENTER;");
        tableCol4.setSortable(false);

        tableCol4.widthProperty().addListener((observable, oldValue, newValue) -> {
            procStartColWidth = newValue.toString();
        });
        if (fixColumns.isSelected()) {
            fixedTimeSheetView.getColumns().addAll(tableCol1, tableCol2, tableCol3);
            timeSheetView.getColumns().addAll(tableCol4);
        } else {
            timeSheetView.getColumns().addAll(tableCol1, tableCol2, tableCol3, tableCol4);
        }

        List<CalendarEntity> calendarRs = calendarController.getCalendarData();
        CalendarCell.setCalendarData(calendarRs);
        CalendarCell.year = date.get(Calendar.YEAR);

        for (int i = 1; i <= date.getActualMaximum(Calendar.DAY_OF_MONTH); i++) {

            TableColumn tableColumn = new TableColumn("" + i);
            if (dayColWidth.equals("")) {
                tableColumn.setPrefWidth(45);
            } else {
                tableColumn.setPrefWidth(Double.parseDouble(dayColWidth));
            }

            tableColumn.widthProperty().addListener((observable, oldValue, newValue) -> {
                dayColWidth = newValue.toString();
            });

            tableColumn.setCellValueFactory(new PropertyValueFactory<TimeSheet, String>("day" + i));

            if (checkDateForCurrent(i)) {
                if ((checkDate(i) || CalendarCell.createCalendarCell(calendarRepository).checkDateForHoliday(date.get(Calendar.MONTH), i)) &&
                        !CalendarCell.createCalendarCell(calendarRepository).checkDateForWorkday(date.get(Calendar.MONTH), i)) {
                    tableColumn.setCellFactory(column -> {

                        WeekEndCell w = WeekEndCell.createStringEditCell();
                        w.setStyle("-fx-alignment: CENTER;  -fx-background-color:#fce4d6;");
                        w.setOnMouseClicked(e -> {
                            w.setStyle("-fx-alignment: CENTER;  -fx-background-color:#f60d13;");
                        });
                        w.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                            if (!isNowFocused) {
                                w.setStyle("-fx-alignment: CENTER;  -fx-background-color:#fce4d6;");
                            }
                        });
                        return w;
                    });
                } else {
                    tableColumn.setCellFactory(column -> CurrentDateCell.createStringCurrentDateCell());
                }
            } else if (checkDate(i) && !CalendarCell.createCalendarCell(calendarRepository).checkDateForWorkday(date.get(Calendar.MONTH), i)) {
                tableColumn.setCellFactory(column ->
                {
                    WeekEndCell w = WeekEndCell.createStringEditCell();
                    return w;
                });
            } else if (CalendarCell.createCalendarCell(calendarRepository).checkDateForHoliday(date.get(Calendar.MONTH), i) &&
                    !CalendarCell.createCalendarCell(calendarRepository).checkDateForWorkday(date.get(Calendar.MONTH), i)) {
                tableColumn.setCellFactory(column -> {
                    WeekEndCell w = WeekEndCell.createStringEditCell();
                    return w;
                });
            } else {
                tableColumn.setCellFactory(column -> EditCell.createStringEditCell());
            }

            tableColumn.setOnEditCommit(((EventHandler<TableColumn.CellEditEvent<TimeSheet, String>>) event -> {
                if (!timeSheetList.getTimesheetlist().isEmpty()) {
                    if (!timeSheetList.getTimesheetlist().get(timeSheetView.getSelectionModel().getSelectedIndex()).getWork_stage()
                            .equals("Итого") /*& !timeSheetList.getTimesheetlist().get(timeSheetView.getSelectionModel().getSelectedIndex()).getWork_stage().equals("")*/) {
                        removeSum();
                        editCell(event);
                        // tableUpdate();
                        sumTimeSheet();
                        String workNum = event.getRowValue().getWork_num();
                        TimeSheet rowValue = event.getRowValue();
                        double sum = Double.parseDouble(rowValue.getDay1() != null && !rowValue.getDay1().isEmpty() ? rowValue.getDay1() : "0.0") +
                                Double.parseDouble(rowValue.getDay2() != null && !rowValue.getDay2().isEmpty() ? rowValue.getDay2() : "0.0") +
                                Double.parseDouble(rowValue.getDay3() != null && !rowValue.getDay3().isEmpty() ? rowValue.getDay3() : "0.0") +
                                Double.parseDouble(rowValue.getDay4() != null && !rowValue.getDay4().isEmpty() ? rowValue.getDay4() : "0.0") +
                                Double.parseDouble(rowValue.getDay5() != null && !rowValue.getDay5().isEmpty() ? rowValue.getDay5() : "0.0") +
                                Double.parseDouble(rowValue.getDay6() != null && !rowValue.getDay6().isEmpty() ? rowValue.getDay6() : "0.0") +
                                Double.parseDouble(rowValue.getDay7() != null && !rowValue.getDay7().isEmpty() ? rowValue.getDay7() : "0.0") +
                                Double.parseDouble(rowValue.getDay8() != null && !rowValue.getDay8().isEmpty() ? rowValue.getDay8() : "0.0") +
                                Double.parseDouble(rowValue.getDay9() != null && !rowValue.getDay9().isEmpty() ? rowValue.getDay9() : "0.0") +
                                Double.parseDouble(rowValue.getDay10() != null && !rowValue.getDay10().isEmpty() ? rowValue.getDay10() : "0.0") +
                                Double.parseDouble(rowValue.getDay11() != null && !rowValue.getDay11().isEmpty() ? rowValue.getDay11() : "0.0") +
                                Double.parseDouble(rowValue.getDay12() != null && !rowValue.getDay12().isEmpty() ? rowValue.getDay12() : "0.0") +
                                Double.parseDouble(rowValue.getDay13() != null && !rowValue.getDay13().isEmpty() ? rowValue.getDay13() : "0.0") +
                                Double.parseDouble(rowValue.getDay14() != null && !rowValue.getDay14().isEmpty() ? rowValue.getDay14() : "0.0") +
                                Double.parseDouble(rowValue.getDay15() != null && !rowValue.getDay15().isEmpty() ? rowValue.getDay15() : "0.0") +
                                Double.parseDouble(rowValue.getDay16() != null && !rowValue.getDay16().isEmpty() ? rowValue.getDay16() : "0.0") +
                                Double.parseDouble(rowValue.getDay17() != null && !rowValue.getDay17().isEmpty() ? rowValue.getDay17() : "0.0") +
                                Double.parseDouble(rowValue.getDay18() != null && !rowValue.getDay18().isEmpty() ? rowValue.getDay18() : "0.0") +
                                Double.parseDouble(rowValue.getDay19() != null && !rowValue.getDay19().isEmpty() ? rowValue.getDay19() : "0.0") +
                                Double.parseDouble(rowValue.getDay20() != null && !rowValue.getDay20().isEmpty() ? rowValue.getDay20() : "0.0") +
                                Double.parseDouble(rowValue.getDay21() != null && !rowValue.getDay21().isEmpty() ? rowValue.getDay21() : "0.0") +
                                Double.parseDouble(rowValue.getDay22() != null && !rowValue.getDay22().isEmpty() ? rowValue.getDay22() : "0.0") +
                                Double.parseDouble(rowValue.getDay23() != null && !rowValue.getDay23().isEmpty() ? rowValue.getDay23() : "0.0") +
                                Double.parseDouble(rowValue.getDay24() != null && !rowValue.getDay24().isEmpty() ? rowValue.getDay24() : "0.0") +
                                Double.parseDouble(rowValue.getDay25() != null && !rowValue.getDay25().isEmpty() ? rowValue.getDay25() : "0.0") +
                                Double.parseDouble(rowValue.getDay26() != null && !rowValue.getDay26().isEmpty() ? rowValue.getDay26() : "0.0") +
                                Double.parseDouble(rowValue.getDay27() != null && !rowValue.getDay27().isEmpty() ? rowValue.getDay27() : "0.0") +
                                Double.parseDouble(rowValue.getDay28() != null && !rowValue.getDay28().isEmpty() ? rowValue.getDay28() : "0.0") +
                                Double.parseDouble(rowValue.getDay29() != null && !rowValue.getDay29().isEmpty() ? rowValue.getDay29() : "0.0") +
                                Double.parseDouble(rowValue.getDay30() != null && !rowValue.getDay30().isEmpty() ? rowValue.getDay30() : "0.0") +
                                Double.parseDouble(rowValue.getDay31() != null && !rowValue.getDay31().isEmpty() ? rowValue.getDay31() : "0.0");
                        rowValue.setEnd_perc(String.valueOf(sum));
                    }

                }
            }));
            tableColumn.setStyle("-fx-alignment: CENTER;");
            tableColumn.setSortable(false);

            timeSheetView.getColumns().addAll(tableColumn);
        }
        TableColumn tableCol5 = new TableColumn("Итого");
        if (procEndColWidth.equals("")) {
            tableCol5.setPrefWidth(70);
        } else {
            tableCol5.setPrefWidth(Double.parseDouble(procEndColWidth));
        }
        tableCol5.setCellValueFactory(new PropertyValueFactory<TimeSheet, String>("end_perc"));
        tableCol5.setCellFactory(column -> EditCell.createStringEditCell());
        tableCol5.setStyle("-fx-alignment: CENTER;");
        tableCol5.setSortable(false);

        tableCol5.widthProperty().addListener((observable, oldValue, newValue) -> {
            procEndColWidth = newValue.toString();
        });

        timeSheetView.getColumns().addAll(tableCol5);
        //Добавление данных в TableView
        timeSheetView.setItems(timeSheetList.getTimesheetlist());

        if (fixColumns.isSelected()) {
            fixedTimeSheetView.setItems(timeSheetList.getTimesheetlist());
            scrollBar.setVisible(fixedTimeSheetView.getItems().size() > 15);
            if (scrollBar.isVisible()) {
                timeSheetView.getStyleClass().add("without-vertical-scroll");
                fixedTimeSheetView.getStyleClass().add("without-vertical-scroll");
                scrollBar.setMax(fixedTimeSheetView.getItems().size() - 14);
            }
        }
        //timeSheetView.setSelectionModel(null);
    }

    public void savePerspective() {
        File propDir = new File(userprofile + "\\ASUPD\\config");

        if (!propDir.exists()) {
            try {
                propDir.mkdirs();
            } catch (SecurityException se) {

            }
        }

        try {
            Properties properties = new Properties();
            properties.setProperty("task_col_width", taskColWidth);
            properties.setProperty("stage_col_width", stageColWidth);
            properties.setProperty("com_col_width", commentColWidth);
            properties.setProperty("proc_start_col_width", procStartColWidth);
            properties.setProperty("day_col_width", dayColWidth);
            properties.setProperty("proc_end_col_width", procEndColWidth);

            File file = new File(userprofile + "\\ASUPD\\config\\sheetConfig.ini");
            FileOutputStream fileOut = new FileOutputStream(file);
            properties.store(fileOut, "Tabel Perspective");
            fileOut.close();
        } catch (FileNotFoundException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateNote() {
        if (!noteTxt2.getText().equals("")) {

            try {
                dBconnection.openDB();

                if (!workNum.equals("Не проектная")) {

                    dBconnection.getStmt().execute("UPDATE public.stage SET stage_note = '" + noteTxt2.getText() + "' " +
                            "WHERE stage_id = (SELECT s.stage_id FROM public.stage s " +
                            "join public.task t on t.task_id = s.task_id " +
                            "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                            "WHERE st.stage_type_name = '" + workStage + "' AND t.task_number = '" + workNum + "')");

                    dBconnection.getStmt().execute("INSERT INTO public.stage_note (stage_note_date, stage_note_text, stage_id, user_id) VALUES " +
                            "(current_timestamp, '" + noteTxt2.getText() + "', (SELECT stage_id FROM public.stage s " +
                            "join public.task t on t.task_id = s.task_id " +
                            "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                            "WHERE t.task_number = '" + workNum + "' AND " +
                            "st.stage_type_name = '" + workStage + "'), " +
                            "(SELECT user_id FROM public.user " +
                            "WHERE user_fullname = '" + ContextController.who + "'))");
                } else {
                    dBconnection.getStmt().execute("UPDATE public.user_stage SET user_stage_note = '" + noteTxt2.getText() + "' " +
                            "WHERE user_stage_id = (SELECT s.user_stage_id FROM public.user_stage s " +
                            "join public.user u on u.user_id = s.user_id " +
                            "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                            "WHERE st.user_stage_type_name = '" + workStage + "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");

                    dBconnection.getStmt()
                            .execute("INSERT INTO public.user_stage_note (user_stage_note_date, user_stage_note_text, user_stage_id, user_id) VALUES " +
                                    "(current_timestamp, '" + noteTxt2.getText() + "', (SELECT user_stage_id FROM public.user_stage s " +
                                    "join public.user u on u.user_id = s.user_id " +
                                    "join public.user_stage_type st on st.user_stage_type_id = s.user_stage_type_id " +
                                    "WHERE u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "' AND " +
                                    "st.user_stage_type_name = '" + workStage + "'), " +
                                    "(SELECT user_id FROM public.user " +
                                    "WHERE user_fullname = '" + ContextController.who + "'))");
                }
                dBconnection.getC().commit();
                dBconnection.closeDB();

                timeSheetView.getItems().clear();
                timeSheetView.getColumns().clear();
                timeSheetList.getTimesheetlist().clear();

                fixedTimeSheetView.getItems().clear();
                fixedTimeSheetView.getColumns().clear();

                fillCrossTab();

                fillCurrentTimeSheet();
            } catch (SQLException e) {
                log.error(e.getMessage());
                e.printStackTrace();
            }
        } else {
           /* infoAlert.setTitle("Введите комментарий");
            infoAlert.setHeaderText(null);
            infoAlert.setContentText("Комментарий не может быть пустым");
            infoAlert.showAndWait();*/
        }
    }

    public boolean checkDate(int i) {
        System.out.println("checkDate");
        Calendar date2 = date;

        date2.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH), i);
        int dayofweeks = GregorianCalendar.DAY_OF_WEEK;
        if (date2.get(dayofweeks) == GregorianCalendar.SATURDAY
                || date2.get(dayofweeks) == GregorianCalendar.SUNDAY) {
            System.out.println("checkDate true");
            return true;
        } else {
            System.out.println("checkDate false");
            return false;
        }
    }

    public boolean checkDateForCurrent(int i) {
        System.out.println("checkDateForCurrent");
        Calendar date3 = date;

        date3.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH), i);
        GregorianCalendar currentDate = new GregorianCalendar();
        if ((date3.get(GregorianCalendar.DAY_OF_MONTH) == currentDate.get(GregorianCalendar.DAY_OF_MONTH)) &&
                (date3.get(GregorianCalendar.MONTH) == currentDate.get(GregorianCalendar.MONTH)) &&
                (date3.get(GregorianCalendar.YEAR) == currentDate.get(GregorianCalendar.YEAR))) {
            System.out.println("checkDateForCurrent true");
            return true;
        } else {
            System.out.println("checkDateForCurrent false");
            return false;

        }
    }

    private void fillCrossTab() {
        try {
            Double h = 0.0;

            System.out.println("Запрос к базе по задачам: " + sdf3.format(new Date()));

            dBconnection.openDB();
            data.clear();

            System.out.println("База открыта: " + sdf3.format(new Date()));

            dBconnection.query("SELECT * " +
                    "FROM crosstab(" +
                    "'SELECT s.stage_id, t.task_number, st.stage_type_name, stn.stage_note_text, dw.day_num, dw.daily_intensity FROM " +
                    "public.stage s " +
                    "join public.task t on t.task_id = s.task_id " +
                    "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                    "join public.stage_daily sd on sd.stage_id = s.stage_id " +
                    "join public.daily_work dw on dw.daily_work_id = sd.daily_work_id " +
                    "join public.user u on u.user_id = dw.user_id " +
                    "left join public.stage_note stn on stn.stage_id = s.stage_id " +
                    "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" + sdf2.format(date.getTime()) + "-" + checkMaximux() + "'' AND u.user_id_number = ''" + user.substring(0, user.indexOf(",")) + "'' " +
                    "AND (stn.stage_note_id = (SELECT max(stage_note_id) FROM public.stage_note stgn WHERE stgn.user_id = u.user_id AND stgn.stage_id = s.stage_id AND stgn.stage_note_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND stgn.stage_note_date <= ''" + sdf2.format(date.getTime()) + "-" + checkMaximux() + " 23:59:59" + "'') " +
                    "OR NOT EXISTS (SELECT stage_note_id FROM public.stage_note stgn WHERE stgn.stage_note_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND stgn.stage_note_date <= ''" + sdf2.format(date.getTime()) + "-" + checkMaximux() + " 23:59:59" + "'' " +
                    "AND stgn.stage_id = s.stage_id AND stgn.user_id = u.user_id)) " +
                    "ORDER BY t.task_number, s.stage_id', " +
                    "'SELECT d from generate_series(1,31) d') " +
                    "AS (stage_id integer, task_number text, stage_type_name text, stage_note text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                    "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                    "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                    "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                    "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                    "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)");

          /*  dBconnection.query("SELECT * from view_timesheet_view " +
                    "WHERE daily_work_date >= '" + sdf2.format(date.getTime()) + "-01" + "' AND daily_work_date <= '" + sdf2.format(date.getTime()) +
                    "-" + checkMaximux() + "' AND user_id_number = '" + user.substring(0, user.indexOf(",")) + "'");

       */
            System.out.println("Запрос выполнен: " + sdf3.format(new Date()));

            System.out.println("Заполнение ObservableList: " + sdf3.format(new Date()));

            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок

                    if (i > 4 & i <= 35) {
                        h += checkVal2(dBconnection.getRs().getString(i));
                    }
                    //  if (i != 5 && i != 6) {

                    row.add(dBconnection.getRs().getString(i));
                    //    }
                }

                row.add(new DecimalFormat("#0.00").format(h));
                data.add(row);

                h = 0.0;
            }

            System.out.println("Заполнение ObservableList выполнено: " + sdf3.format(new Date()));

            System.out.println("Запрос к базе по пользовательским задачам: " + sdf3.format(new Date()));

            /*dBconnection.query("SELECT * " +
                    "FROM crosstab(" +
                    "'SELECT us.user_stage_id, ''Не проектная'', ust.user_stage_type_name, us.user_stage_note, dw.day_num, dw.daily_intensity FROM " +
                    "public.user_stage us " +
                    "join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id " +
                    "join public.user_stage_daily usd on usd.user_stage_id = us.user_stage_id " +
                    "join public.daily_work dw on dw.daily_work_id = usd.daily_work_id " +
                    "join public.user u on u.user_id = dw.user_id " +
                    "left join public.user_stage_note stn on stn.user_stage_id = us.user_stage_id " +
                    "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + "'' AND u.user_id_number = ''"+ user.substring(0, user.indexOf(",")) +"'' " +
                    "AND (stn.user_stage_note_id = (SELECT max(user_stage_note_id) FROM public.user_stage_note stgn WHERE stgn.user_stage_note_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + " 23:59:59" +"'' " +
                    "AND stgn.user_stage_id = us.user_stage_id AND stgn.user_id = u.user_id) " +
                    "OR NOT EXISTS (SELECT user_stage_note_id FROM public.user_stage_note stgn WHERE stgn.user_stage_note_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + " 23:59:59" +"'' " +
                    "AND stgn.user_stage_id = us.user_stage_id AND stgn.user_id = u.user_id)) " +
                    "ORDER BY us.user_stage_id', " +
                    "'SELECT d from generate_series(1,31) d') " +
                    "AS (user_stage_id integer, user_task text, stage_type_name text, stage_note text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                    "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                    "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                    "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                    "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                    "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)");*/

            dBconnection.query("SELECT * " +
                    "FROM crosstab(" +
                    "'SELECT us.user_stage_id, ''Не проектная'', ust.user_stage_type_name, ''Загр. врем. отключена'', dw.day_num, dw.daily_intensity FROM " +
                    "public.user_stage us " +
                    "join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id " +
                    "join public.user_stage_daily usd on usd.user_stage_id = us.user_stage_id " +
                    "join public.daily_work dw on dw.daily_work_id = usd.daily_work_id " +
                    "join public.user u on u.user_id = dw.user_id " +
                    "left join public.user_stage_note stn on stn.user_stage_id = us.user_stage_id " +
                    "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" + sdf2.format(date.getTime()) +
                    "-" + checkMaximux() + "'' AND u.user_id_number = ''" + user.substring(0, user.indexOf(",")) + "'' " +
                    "ORDER BY us.user_stage_id', " +
                    "'SELECT d from generate_series(1,31) d') " +
                    "AS (user_stage_id integer, user_task text, stage_type_name text, stage_note text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                    "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                    "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                    "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                    "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                    "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)");

            System.out.println("Запрос к базе выполнен: " + sdf3.format(new Date()));

            System.out.println("Дополнение ObservableList: " + sdf3.format(new Date()));

            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок

                    if (i > 4 & i <= 35) {
                        h += checkVal2(dBconnection.getRs().getString(i));
                    }

                    // if (i != 5 && i != 6) {

                    row.add(dBconnection.getRs().getString(i));
                    //  }
                }
                row.add(new DecimalFormat("#0.00").format(h));
                data.add(row);

                h = 0.0;
            }

            System.out.println("Дополнение ObservableList выполнено: " + sdf3.format(new Date()));

            dBconnection.queryClose();
            dBconnection.closeDB();

            System.out.println("Метод завершен, база закрыта: " + sdf3.format(new Date()));
        } catch (Exception e) {
            setAlertStage("Ошибка базы даннных", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private Integer checkMaximux() {
        Calendar myCal = date;
        myCal.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH), 1);
        int max_date = myCal.getActualMaximum(GregorianCalendar.DAY_OF_MONTH);
        return max_date;
    }

    public void editCell(TableColumn.CellEditEvent<TimeSheet, String> event) {
        String replace = event.getNewValue().replace(",", ".");
        String column = "";
        String oldValue = "";
        if (event.getTablePosition().getColumn() > 3 & event.getTablePosition().getColumn() < timeSheetView.getColumns().size()) {
            try {
                if (replace.equals("") || (Double.parseDouble(replace) > 0 && Double.parseDouble(replace) <= 16)) {

                    if (!checkIntensity(column, oldValue, replace, event.getRowValue()))
                        setAlertStage("Списание часов закрыто", null,
                                "Статус задачи 'Утверждена'", INFO, null);
                    else {
                        switch (event.getTablePosition().getColumn()) {
                            case 4:
                                oldValue = event.getRowValue().getDay1();
                                event.getRowValue().setDay1(replace);
                                column = "1";
                                break;
                            case 5:
                                oldValue = event.getRowValue().getDay2();
                                event.getRowValue().setDay2(replace);
                                column = "2";
                                break;
                            case 6:
                                oldValue = event.getRowValue().getDay3();
                                event.getRowValue().setDay3(replace);
                                column = "3";
                                break;
                            case 7:
                                oldValue = event.getRowValue().getDay4();
                                event.getRowValue().setDay4(replace);
                                column = "4";
                                break;
                            case 8:
                                oldValue = event.getRowValue().getDay5();
                                event.getRowValue().setDay5(replace);
                                column = "5";
                                break;
                            case 9:
                                oldValue = event.getRowValue().getDay6();
                                event.getRowValue().setDay6(replace);
                                column = "6";
                                break;
                            case 10:
                                oldValue = event.getRowValue().getDay7();
                                event.getRowValue().setDay7(replace);
                                column = "7";
                                break;
                            case 11:
                                oldValue = event.getRowValue().getDay8();
                                event.getRowValue().setDay8(replace);
                                column = "8";
                                break;
                            case 12:
                                oldValue = event.getRowValue().getDay9();
                                event.getRowValue().setDay9(replace);
                                column = "9";
                                break;
                            case 13:
                                oldValue = event.getRowValue().getDay10();
                                event.getRowValue().setDay10(replace);
                                column = "10";
                                break;
                            case 14:
                                oldValue = event.getRowValue().getDay11();
                                event.getRowValue().setDay11(replace);
                                column = "11";
                                break;
                            case 15:
                                oldValue = event.getRowValue().getDay12();
                                event.getRowValue().setDay12(replace);
                                column = "12";
                                break;
                            case 16:
                                oldValue = event.getRowValue().getDay13();
                                event.getRowValue().setDay13(replace);
                                column = "13";
                                break;
                            case 17:
                                oldValue = event.getRowValue().getDay14();
                                event.getRowValue().setDay14(replace);
                                column = "14";
                                break;
                            case 18:
                                oldValue = event.getRowValue().getDay15();
                                event.getRowValue().setDay15(replace);
                                column = "15";
                                break;
                            case 19:
                                oldValue = event.getRowValue().getDay16();
                                event.getRowValue().setDay16(replace);
                                column = "16";
                                break;
                            case 20:
                                oldValue = event.getRowValue().getDay17();
                                event.getRowValue().setDay17(replace);
                                column = "17";
                                break;
                            case 21:
                                oldValue = event.getRowValue().getDay18();
                                event.getRowValue().setDay18(replace);
                                column = "18";
                                break;
                            case 22:
                                oldValue = event.getRowValue().getDay19();
                                event.getRowValue().setDay19(replace);
                                column = "19";
                                break;
                            case 23:
                                oldValue = event.getRowValue().getDay20();
                                event.getRowValue().setDay20(replace);
                                column = "20";
                                break;
                            case 24:
                                oldValue = event.getRowValue().getDay21();
                                event.getRowValue().setDay21(replace);
                                column = "21";
                                break;
                            case 25:
                                oldValue = event.getRowValue().getDay22();
                                event.getRowValue().setDay22(replace);
                                column = "22";
                                break;
                            case 26:
                                oldValue = event.getRowValue().getDay23();
                                event.getRowValue().setDay23(replace);
                                column = "23";
                                break;
                            case 27:
                                oldValue = event.getRowValue().getDay24();
                                event.getRowValue().setDay24(replace);
                                column = "24";
                                break;
                            case 28:
                                oldValue = event.getRowValue().getDay25();
                                event.getRowValue().setDay25(replace);
                                column = "25";
                                break;
                            case 29:
                                oldValue = event.getRowValue().getDay26();
                                event.getRowValue().setDay26(replace);
                                column = "26";
                                break;
                            case 30:
                                oldValue = event.getRowValue().getDay27();
                                event.getRowValue().setDay27(replace);
                                column = "27";
                                break;
                            case 31:
                                oldValue = event.getRowValue().getDay28();
                                event.getRowValue().setDay28(replace);
                                column = "28";
                                break;
                            case 32:
                                oldValue = event.getRowValue().getDay29();
                                event.getRowValue().setDay29(replace);
                                column = "29";
                                break;
                            case 33:
                                oldValue = event.getRowValue().getDay30();
                                event.getRowValue().setDay30(replace);
                                column = "30";
                                break;
                            case 34:
                                oldValue = event.getRowValue().getDay31();
                                event.getRowValue().setDay31(replace);
                                column = "31";
                                break;
                        }

                        saveIntensity(column, oldValue, replace, event.getRowValue());
                    }
                } else {
              /*      if (!infoAlert.isShowing()) {
                        infoAlert.setTitle("Не допустимое значение");
                        infoAlert.setHeaderText(null);
                        infoAlert.setContentText("Введите число из разрешенного диапазона [0,1-16]");
                        infoAlert.showAndWait();
                    }*/
                }
            } catch (Exception e) {
               /* if (!infoAlert.isShowing()) {
                    infoAlert.setTitle("Не допустимое значение");
                    infoAlert.setHeaderText(null);
                    infoAlert.setContentText("Введите число из разрешенного диапазона [0,1-16], либо выберите строку с данными");
                    infoAlert.showAndWait();
                }*/
            }
        }
    }

    private boolean checkIntensity(String column, String oldValue, String value, TimeSheet timeSheet) {
        boolean found_corresp = true;
        System.out.println(timeSheet.getWork_num());
        if (!timeSheet.getWork_num().equals("Не проектная"))      // - checking the task status
            if (select("SELECT task_number FROM public.task t " +
                    "join public.status s on s.status_id = t.status_id " +
                    "WHERE t.task_number = '" + timeSheet.getWork_num() + "' AND s.status_name != 'утверждено' " +
                    "ORDER BY task_number").size() == 0)
                found_corresp = false;

        return found_corresp;
    }

    private void saveIntensity(String column, String oldValue, String value, TimeSheet timeSheet) {

        String sheetDate = date.get(GregorianCalendar.YEAR) + "-" + (date.get(GregorianCalendar.MONTH) + 1) + "-" + Integer.parseInt(column);

        if (timeSheet.getWork_num().equals("Не проектная")) {
            try {
                if (oldValue.equals("") & !value.equals("")) {
                    dBconnection.openDB();
                    dBconnection.getStmt().execute("WITH t2 AS (INSERT INTO public.daily_work " +
                            "(user_id, daily_work_date, daily_intensity, daily_overtime, day_num) " +
                            "SELECT user_id, '" + sheetDate + "', '" + value + "', '0', '" + Integer.parseInt(column) + "' " +
                            "FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "' RETURNING daily_work_id) " +
                            "INSERT INTO public.user_stage_daily (user_stage_id, daily_work_id) " +
                            "WITH t1 AS (SELECT us.user_stage_id FROM public.user_stage us " +
                            "join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id " +
                            "join public.user u on u.user_id = us.user_id " +
                            "WHERE ust.user_stage_type_name = '" + timeSheet.getWork_stage() + "' AND u.user_id_number = '" +
                            user.substring(0, user.indexOf(",")) + "') " +
                            "SELECT t1.user_stage_id, t2.daily_work_id " +
                            "FROM t1, t2");
                    dBconnection.getC().commit();
                    dBconnection.closeDB();
                } else if (!oldValue.equals("") & value.equals("")) {
                    dBconnection.openDB();
                    dBconnection.getStmt().execute("DELETE FROM public.daily_work " +
                            "WHERE daily_work_id = (SELECT dwk.daily_work_id FROM public.daily_work dwk " +
                            "join public.user_stage_daily usd on usd.daily_work_id = dwk.daily_work_id " +
                            "join public.user_stage us on us.user_stage_id = usd.user_stage_id " +
                            "join public.user u on u.user_id = us.user_id " +
                            "join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id " +
                            "WHERE ust.user_stage_type_name = '" + timeSheet.getWork_stage() + "' AND u.user_id_number = '" +
                            user.substring(0, user.indexOf(",")) + "' " +
                            "AND dwk.daily_work_date = '" + sheetDate + "')");
                    dBconnection.getC().commit();
                    dBconnection.closeDB();
                } else if (!oldValue.equals("") & !value.equals("")) {
                    dBconnection.openDB();
                    dBconnection.getStmt().execute("UPDATE public.daily_work SET daily_intensity = '" + value + "' " +
                            "WHERE daily_work_id = (SELECT dwk.daily_work_id FROM public.daily_work dwk " +
                            "join public.user_stage_daily usd on usd.daily_work_id = dwk.daily_work_id " +
                            "join public.user_stage us on us.user_stage_id = usd.user_stage_id " +
                            "join public.user_stage_type ust on ust.user_stage_type_id = us.user_stage_type_id " +
                            "join public.user u on u.user_id = us.user_id " +
                            "WHERE ust.user_stage_type_name = '" + timeSheet.getWork_stage() + "' AND u.user_id_number = '" +
                            user.substring(0, user.indexOf(",")) + "' " +
                            "AND dwk.daily_work_date = '" + sheetDate + "')");
                    dBconnection.getC().commit();
                    dBconnection.closeDB();
                }
            } catch (SQLException e) {
                log.error(e.getMessage());
                e.printStackTrace();
            }
        } else {
            try {
                if (oldValue.equals("") & !value.equals("")) {
                    dBconnection.openDB();
                    dBconnection.getStmt().execute("WITH t2 AS (INSERT INTO public.daily_work " +
                            "(user_id, daily_work_date, daily_intensity, daily_overtime, day_num) " +
                            "SELECT user_id, '" + sheetDate + "', '" + value + "', '0', '" + Integer.parseInt(column) + "' " +
                            "FROM public.user WHERE user_id_number = '" + user.substring(0, user.indexOf(",")) + "' RETURNING daily_work_id) " +
                            "INSERT INTO public.stage_daily (stage_id, daily_work_id) " +
                            "WITH t1 AS (SELECT s.stage_id FROM public.stage s " +
                            "join public.task t on t.task_id = s.task_id " +
                            "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                            "WHERE t.task_number = '" + timeSheet.getWork_num() + "' AND st.stage_type_name = '" + timeSheet.getWork_stage() + "') " +
                            "SELECT t1.stage_id, t2.daily_work_id " +
                            "FROM t1, t2");
                    dBconnection.getC().commit();
                    dBconnection.closeDB();
                } else if (!oldValue.equals("") & value.equals("")) {
                    dBconnection.openDB();
                    dBconnection.getStmt().execute("DELETE FROM public.daily_work " +
                            "WHERE daily_work_id = (SELECT dwk.daily_work_id FROM public.daily_work dwk " +
                            "join public.stage_daily sd on sd.daily_work_id = dwk.daily_work_id " +
                            "join public.stage s on s.stage_id = sd.stage_id " +
                            "join public.task t on t.task_id = s.task_id " +
                            "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                            "join public.user u on u.user_id = dwk.user_id " +
                            "WHERE t.task_number = '" + timeSheet.getWork_num() + "' AND st.stage_type_name = '" + timeSheet.getWork_stage() + "' " +
                            "AND dwk.daily_work_date = '" + sheetDate + "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
                    dBconnection.getC().commit();
                    dBconnection.closeDB();
                } else if (!oldValue.equals("") & !value.equals("")) {
                    dBconnection.openDB();
                    dBconnection.getStmt().execute("UPDATE public.daily_work SET daily_intensity = '" + value + "' " +
                            "WHERE daily_work_id = (SELECT dwk.daily_work_id FROM public.daily_work dwk " +
                            "join public.stage_daily sd on sd.daily_work_id = dwk.daily_work_id " +
                            "join public.stage s on s.stage_id = sd.stage_id " +
                            "join public.task t on t.task_id = s.task_id " +
                            "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                            "join public.user u on u.user_id = dwk.user_id " +
                            "WHERE t.task_number = '" + timeSheet.getWork_num() + "' AND st.stage_type_name = '" + timeSheet.getWork_stage() + "' " +
                            "AND dwk.daily_work_date = '" + sheetDate + "' AND u.user_id_number = '" + user.substring(0, user.indexOf(",")) + "')");
                    dBconnection.getC().commit();
                    dBconnection.closeDB();
                }
            } catch (SQLException e) {
                log.error(e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void removeSum() {
        if (timeSheetList.getTimesheetlist().size() != 0) {
            if (timeSheetList.getTimesheetlist().get(timeSheetList.getTimesheetlist().size() - 1).getWork_stage().equals("Итого")) {
                timeSheetList.getTimesheetlist().remove(timeSheetList.getTimesheetlist().size() - 2, timeSheetList.getTimesheetlist().size());
            }
        }
    }

    public void chooseTask() {

        taskBox.getSelectionModel().select(taskPaneController.workNum);

        addBtn.setDisable(true);
        noteTxt.clear();
        noteTxt.setDisable(true);
        stageBox.getItems().setAll(data("SELECT stage_type_name FROM public.stage_type"));
        stageBox.setDisable(false);
    }

    public int returnMonth(String month) {
        Integer m = 0;

        switch (month) {
            case "Январь":
                m = 0;
                break;
            case "Февраль":
                m = 1;
                break;
            case "Март":
                m = 2;
                break;
            case "Апрель":
                m = 3;
                break;
            case "Май":
                m = 4;
                break;
            case "Июнь":
                m = 5;
                break;
            case "Июль":
                m = 6;
                break;
            case "Август":
                m = 7;
                break;
            case "Сентябрь":
                m = 8;
                break;
            case "Октябрь":
                m = 9;
                break;
            case "Ноябрь":
                m = 10;
                break;
            case "Декабрь":
                m = 11;
                break;
        }
        return m;
    }

    private ObservableList select(String k) {
        ObservableList ret = FXCollections.observableArrayList();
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
                ret.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
          /*  errorAlert.setTitle("Ошибка data");
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return ret;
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
            setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;
    }

    private ObservableList specData(String k) {
        try {
            dBconnection.openDB();
            specData.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                specData.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            setAlertStage("Ошибка data", "", e.getMessage(), AlertController.AlertType.ERROR, null);
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return specData;
    }

    private void fillFromAsupd(String query) throws SQLException {
        dBconnection.query(query);
        while (dBconnection.getRs().next()) {
            if (О_ASUPD.getText().equals("")) {
                О_ASUPD.setText("0.0");
            }
            if (Я_ASUPD.getText().equals("")) {
                Я_ASUPD.setText("0.0");
            }
            if (Б_ASUPD.getText().equals("")) {
                Б_ASUPD.setText("0.0");
            }
            if (dBconnection.getRs().getString(1).equals(stages[1]) || dBconnection.getRs().getString(1).equals(stages[6])) {
                if (!О_ASUPD.getText().equals("")) {
                    double v = Double.parseDouble(О_ASUPD.getText()) + Double.parseDouble(dBconnection.getRs().getString(2));
                    О_ASUPD.setText(String.valueOf(v));
                }
            } else if (dBconnection.getRs().getString(1).equals(stages[2]) || dBconnection.getRs().getString(1).equals(stages[5])) {
                if (!Б_ASUPD.getText().equals("")) {
                    double v = Double.parseDouble(Б_ASUPD.getText()) + Double.parseDouble(dBconnection.getRs().getString(2));
                    Б_ASUPD.setText(String.valueOf(v));
                }
            } else if (dBconnection.getRs().getString(1).equals("Явка") || dBconnection.getRs().getString(1).equals(stages[3]) ||
                    dBconnection.getRs().getString(1).equals(stages[0]) || dBconnection.getRs().getString(1).equals(stages[4])) {
                if (dBconnection.getRs().getString(2) != null) {
                    if (!Я_ASUPD.getText().equals("")) {
                        double p = Double.parseDouble(Я_ASUPD.getText()) + Double.parseDouble(dBconnection.getRs().getString(2));
                        Я_ASUPD.setText(String.valueOf(p));
                    }
                }
            }
        }
        if (!Я_ASUPD.getText().equals("")) {
            if (!ContextController.role.equals("Сотрудник")) {
                Итог_ASUPD.setText(
                        String.valueOf(Double.parseDouble(Я_ASUPD.getText()) + Double.parseDouble(Б_ASUPD.getText()) + Double.parseDouble(О_ASUPD.getText())));
            } else {
                totalForMonth.setText(
                        String.valueOf(Double.parseDouble(Я_ASUPD.getText()) + Double.parseDouble(Б_ASUPD.getText()) + Double.parseDouble(О_ASUPD.getText())));
            }
        }
    }

    private void fillFrom1C(String query) throws SQLException {
        dBconnection.query(query);
        while (dBconnection.getRs().next()) {
            System.out.println(dBconnection.getRs().getString(1));
            Я.setText(String.valueOf(dBconnection.getRs().getDouble(1)));
            Б.setText(String.valueOf(dBconnection.getRs().getDouble(2)));
            О.setText(String.valueOf(dBconnection.getRs().getDouble(3)));
            Итог.setText(String.valueOf(dBconnection.getRs().getDouble(4)));
        }
    }

    public void formClear() {
        editTimeSheet.setTextFill(Color.BLACK);
        editTimeSheet.setText("Редактировать");
        addBtn.setText("Добавить");
        replaceBtn.setDisable(true);
        replaceBtn.setStyle(null);
        btnNotes.setDisable(true);
        taskBox.getSelectionModel().select(0);
        taskBox.getSelectionModel().clearSelection();
        taskBox.getItems().clear();
        taskBox.setDisable(true);
        btnTask.setDisable(true);
        stageBox.getItems().clear();
        stageBox.setDisable(true);
        noteTxt.clear();
        noteTxt.setDisable(true);
        addBtn.setDisable(true);
        data.clear();
        data2.clear();
        dataSelect.clear();
        specData.clear();
        timeSheetList.clear();
        timeSheetView.setEditable(false);
        fixedTimeSheetView.setEditable(false);
        noteTxt2.setVisible(false);
        changeBtn.setVisible(false);

        taskColWidth = "";
        stageColWidth = "";
        commentColWidth = "";
        procStartColWidth = "";
        dayColWidth = "";
        procEndColWidth = "";

        dBconnection.openDB();
        try {
            dBconnection.getStmt().executeUpdate("DELETE FROM public.timesheet_view WHERE edit_user = '" + ContextController.who + "'");
            dBconnection.getC().commit();
        } catch (SQLException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        dBconnection.closeDB();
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
        stage.hide();

    }

    private void setDialogStage(String title, String header, String content) {
        System.out.println(++count);
        if (count == 1) {
            dialogController.show(title, header, content, DialogController.DialogType.QUESTION);
            count = 0;
        }
    }


}
