package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.code.OpenFile;
import motyrev.code.custom.TreeCell;
import motyrev.code.custom.*;
import motyrev.code.service.ControllerRegistry;
import motyrev.domain.*;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxControllerAndView;
import net.rgielen.fxweaver.core.FxWeaver;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.*;
import org.controlsfx.control.CheckComboBox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static javafx.scene.control.TableView.UNCONSTRAINED_RESIZE_POLICY;
import static motyrev.controllers.AlertController.AlertType.*;
import static motyrev.controllers.CommonController.*;
import static motyrev.controllers.ContextController.*;
import static motyrev.controllers.FxmlViewAccessController.getTranslatedValue;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("main.fxml")
public class MainController {

    private final RequestViewRepository requestViewRepository;
    private final ControllerRegistry controllerRegistry;
    private final RequestRepository requestRepository;
    /*private final TasksAllPmRepository tasksAllPmRepository;*/
    private final UserSubordinationEntityRepository userSubordinationEntityRepository;
   /* private final TasksAllSuRepository tasksAllSuRepository;
    private final TasksAllUserRepository tasksAllUserRepository;*/


    @Value("${version}")
    String version;

    @FXML
    public ToggleSwitchCustom detailsSwitch;
    @FXML
    public Label detailsSwitchLabel;
    @FXML
    public ToggleSwitchCustom requestDetailsSwitch;
    @FXML
    public Label requestDetailsSwitchLabel;

    @FXML
    public Button backButton;
    @FXML
    public Button forwardButton;
    @FXML
    public ToolBar toolbar;
    @FXML
    public TreeItem rootItem;
    @FXML
    public MenuItem editCalendar;
    @FXML
    public MenuItem fixedTable;
    @FXML
    public MenuItem editAccess;
    private final CurrentApproveRepository currentApproveRepository;
    private final ApproveHistoryRepository approveHistoryRepository;
    private final DialogController dialogController;
    private final AlertController alertController;
    public TreeItem treeItemManagement;
    public TreeItem treeItemTimeSheet;
    public TreeItem treeItemSites;
    public TreeItem treeItemCustomer;
    public TreeItem treeItemEmployees;
    public TreeItem treeItemReferences;
    public TreeItem treeItemPending;
    public TreeItem treeItemApproved;
    public TreeItem treeItemReviewed;
    public TreeItem treeItemDone;
    public TreeItem treeItemInWork;
    public TreeItem treeItemContracts;
    public TreeItem treeItemRequests;

    public TreeItem treeItemTechActs;
    public TreeItem treeItemMyProjects;
    public TreeItem treeItemMyTasks;
    @FXML
    public Label inDetailsLabel;
    @FXML
    public Button btnPlan;
    @FXML
    public Button btnChangesApply;
    @FXML
    public Button btnChangesCancel;
    /* @FXML
     public Button btnChangesApplyTs;
     @FXML
     public Button btnChangesCancelTs;*/
    private final StageRepository stageRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final StageDailyRepository stageDailyRepository;
    private final TaskRepository taskRepository;
    private List<String> columnList = new ArrayList<>();
    @FXML
    public VBox mainVBox;
    private final CalendarController calendarController;
    GregorianCalendar date = new GregorianCalendar();
    GregorianCalendar date2 = new GregorianCalendar();
    GregorianCalendar current = new GregorianCalendar();
    SimpleDateFormat sdf = new SimpleDateFormat("MMMM");
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM");
    SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
    SimpleDateFormat sdf4 = new SimpleDateFormat("yyyy");
    SimpleDateFormat sdf5 = new SimpleDateFormat("MM");
    SimpleDateFormat sdf6 = new SimpleDateFormat("dd.MM.yyyy");
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    FxControllerAndView<AlertController, VBox> alertDialog;

    //основные массивы заполнения данных
    private ObservableList<TableColumnController> data = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> dataSelect = FXCollections.observableArrayList();

    //массивы заполнения филтров перспективы задач
    private ObservableList<ObservableList<String>> customers = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> contracts = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> projects = FXCollections.observableArrayList();
    private ObservableList<ObservableList<String>> techActs = FXCollections.observableArrayList();

    //ключи основной фильтрации
    private ObservableList<ObservableList<String>> filterKeys = FXCollections.observableArrayList();

    //массивы основной фильтрации
    private ObservableList<TableColumnController> backupList = FXCollections.observableArrayList();
    private final ObservableList<TableColumnController> filteredBackup = FXCollections.observableArrayList();

    //ключи фильтрации перспективы задач
    private ObservableList taskfilterKeys = FXCollections.observableArrayList();

    private Stage mainStage;

    private String prevNode = "";
    private String searchNode = "";
    private String sql = "";
    private String tableColName = "";
    private String tableColNameRus = "";
    private String workNumber;
    private ArrayList<String> workNumberArray;
    private String workName;
    private String workId;
    private String exemp;
    private String root;

    private Integer count;
    Map<Integer, Map<String, String>> changes = new HashMap<>();
/*    List<TasksAllPm> tasksListPm = new ArrayList<>();
    List<TasksAllSu> tasksListSu = new ArrayList<>();
    List<TasksAllUser> tasksListUser = new ArrayList<>();*/
    /* ArrayList<Integer> nodeChanges = new ArrayList<>();*/
    @FXML
    private TableView<TableColumnController> dataView;
    @FXML
    private TreeView<String> treeView;
    @FXML
    private Label lblQty;
    @FXML
    private Label systemLabel;
    @FXML
    private TextField fldSearch;
    @FXML
    private ToolBar sheetTools;
    @FXML
    private ToolBar emplTools;
    @FXML
    private ToolBar requestTools;
    @FXML
    private ComboBox taskStatusBox;
    @FXML
    private CheckComboBox<String> siteFilterBox;
    @FXML
    private CheckComboBox<String> roleFilterBox;
    @FXML
    private CheckComboBox<String> stateFilterBox;
    @FXML
    private CheckComboBox<String> customerFilterBox;
    @FXML
    private CheckComboBox<String> contractFilterBox;
    @FXML
    private CheckComboBox<String> projectFilterBox;
    @FXML
    public Label requestFilterLabel;
    @FXML
    public CheckComboBox<String> requestFilterBox;
    @FXML
    private CheckComboBox<String> techActFilterBox;
    private List<ContractEntity> contractList;
    private List<RequestEntity> requestList;
    List<ContractProjectEntity> projectList;
    @FXML
    private ToggleSwitchCustom inDetails;
    @FXML
    public ToggleSwitchCustom assignedToCurrentUser;
    @FXML
    public Label assignedToCurrentUserLabel;
    @FXML
    private Button backBtn;
    @FXML
    private Button forwardBtn;
    @FXML
    private ComboBox<String> yearBox;
    @FXML
    private ComboBox<String> monthBox;
    @FXML
    private Button editButton;
    @FXML
    private Button assignButton;
    @FXML
    private Button viewButton;
    @FXML
    private Button deleteButton;
    @FXML
    public Button cloneButton;
    @FXML
    private MenuButton mBtnCreate;
    @FXML
    private MenuButton mBtnReports;
    @FXML
    private MenuItem menuAccess;
    @FXML
    private MenuItem menuClose;
    @FXML
    private MenuItem menuChangePass;
    @FXML
    private Label stateLabel;
    @FXML
    private Label siteFilterLabel;
    @FXML
    private Label roleFilterLabel;

    MenuItem menuEditRow = new MenuItem("Редактировать запись");

    private final DBconnection dBconnection;
    private final FxWeaver fxWeaver;
    private final YearsRangeRepository yearsRangeRepository;
    private final StatusRepository statusRepository;
    private final TaskUomRepository taskUomRepository;
    private final TaskRepositoryCustom taskRepositoryCustom;
    String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
    List<CalendarEntity> resultSet;
    ArrayList<Integer> holidays = new ArrayList();
    ArrayList<Integer> workdays = new ArrayList();
    private static final DecimalFormat df = new DecimalFormat("0.0");
    private Stage stage;
    private final TimeSheetController timeSheetController2;
    private final UserInfoRepository userInfoRepository;
    private final UserRepository userRepository;
    private final CalendarRepository calendarRepository;
    private int startYear = 2018;
    private int curYear = LocalDate.now().getYear();
    private String tableColType = "";
    private final TaskPlanRepository taskPlanRepository;
    private final TaskExecutorRepository taskExecutorRepository;

    private final CustomerRepository customerRepository;
    private final ContractRepository contractRepository;
    private final ContractProjectRepository contractProjectRepository;
    private final TechActRepository techActRepository;
    private ObservableList<String> customerFilterKeys;
    private ObservableList<String> contractFilterKeys;
    private ObservableList<String> requestFilterKeys;
    private Map<String, String> contractListCustomer;
    private Map<String, List<String>> contractListRequest;
    private List<String> projectListCustomer;
    private List<String> projectListContract;
    ArrayList<Object> history = new ArrayList<>();
    private int backCount = 1;
    private boolean isBack = false;
    private boolean isForward = false;
    private String filePath;
    private HSSFCellStyle cellStyle15;
    //   private List<String> requestListProject;
    private Map<String, String> requestCustomerMap;
    private String tasksStatus = "";

    @FXML
   /* private void initialize() {
        stage = new Stage();
        stage.setTitle("АСУ ПД " + version);
        stage.setMinHeight(600);
        stage.setMinWidth(800);
        stage.setScene(new Scene(mainVBox));
        stage.initModality(Modality.WINDOW_MODAL);
        FxmlViewAccessController.resolveAccess(mainVBox, null, true);
        monthBox.getItems().addAll(months);
        List<YearsRangeEntity> yearsRange = yearsRangeRepository.findAll();
        curYear = Integer.parseInt(yearsRange.get(0).getYear());
        startYear = Integer.parseInt(yearsRange.get(0).getStartYear());
        for (int i = startYear; i <= curYear; i++) {
            yearBox.getItems().add(String.valueOf(i));
        }
        date.set(Calendar.YEAR, curYear);
        current.set(Calendar.YEAR, curYear);
        if (role.equalsIgnoreCase("super_user")) {
            editAccess.setVisible(true);
            editAccess.setDisable(false);
            editCalendar.setVisible(true);
            editCalendar.setDisable(false);
        } else {
            editAccess.setVisible(false);
            editCalendar.setVisible(false);
        }
        inDetails.setOnMouseClicked(e -> {
            inDetails.switchButton();
            holidays.clear();
            workdays.clear();
            defineToolBarVisibility(inDetails.isSelected());
            if (inDetails.isSelected()) {

                yearBox.getItems().clear();
                List<YearsRangeEntity> yr = yearsRangeRepository.findAll();
                curYear = Integer.parseInt(yr.get(0).getYear());
                startYear = Integer.parseInt(yr.get(0).getStartYear());
                for (int i = startYear; i <= curYear; i++) {
                    yearBox.getItems().add(String.valueOf(i));
                }
                yearBox.setValue(String.valueOf(curYear));
                monthBox.setValue(months[LocalDate.now().withYear(curYear).getMonth().ordinal()]);
                System.out.println("yearBox.getValue(): " + yearBox.getValue());
                yearBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                    date.set(Integer.parseInt(newValue),
                            date.get(Calendar.MONTH),
                            date.getActualMaximum(Calendar.MONTH));
                    tableShowContent("Табель", true);
                });
                monthBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                    date.set(date.get(Calendar.YEAR), timeSheetController2.returnMonth(newValue), date.getActualMaximum(Calendar.MONTH));
                    tableShowContent("Табель", true);
                });
                monthBox.setValue(months[LocalDate.now().withYear(curYear).getMonth().ordinal()]);
            }


            tableShowContent("Табель", true);
        });

        assignedToCurrentUser.setOnMouseClicked(e -> {
            assignedToCurrentUser.switchButton();
            if (assignedToCurrentUser.isSelected()) {
                Optional<UserEntity> user = userRepository.findByUserIdNumber(ContextController.userIdNumber);
                if (user.isPresent()) {
                    List<String> taskList = taskExecutorRepository.findByUserId(user.get()).stream().map(v -> v.getTaskId().getTaskNumber()).collect(Collectors.toList());
                    List<TableColumnController> filteredList = backupList.stream().filter(v -> taskList.contains(v.getTask_number())).collect(Collectors.toList());
                    dataView.getItems().clear();
                    dataView.getItems().addAll(filteredList);
                }
            } else {
                actionFilter();
            }
        });
        detailsSwitch.setSelected(false);
        detailsSwitch.setOnMouseClicked(e -> {
            detailsSwitch.switchButton();
            actionFilter();

        });
        requestDetailsSwitch.setSelected(false);
        requestDetailsSwitch.setOnMouseClicked(e -> {
            requestDetailsSwitch.switchButton();
            actionFilter();

        });
        treeView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!isBack && !isForward) {
                history.add(newValue);
            }
            isBack = false;
            isForward = false;
            backButton.setDisable(backCount == history.size());
            fldSearch.clear();
            assignedToCurrentUser.setVisible(false);
            assignedToCurrentUserLabel.setVisible(false);
            systemLabel.setTextFill(Color.RED);
            systemLabel.setText("Фильтр не применен");
            if (newValue.getValue().contains("Табель")) {
                inDetails.setVisible(true);
                inDetailsLabel.setVisible(true);
            } else {
                inDetails.setVisible(false);
                inDetailsLabel.setVisible(false);
            }
            if (newValue.getValue().contains("Мои задачи") || newValue.getValue().contains("В работе") || newValue.getValue().contains("Выполнено") ||
                    newValue.getValue().contains("Проверено") || newValue.getValue().contains("Утверждено") || newValue.getValue().contains("В ожидании")) {
                sheetTools.setVisible(true);
                assignedToCurrentUser.setVisible(true);
                assignedToCurrentUserLabel.setVisible(true);
                customerFilterBox.getCheckModel().clearChecks();
                requestFilterBox.getCheckModel().clearChecks();
                contractFilterBox.getCheckModel().clearChecks();
                projectFilterBox.getCheckModel().clearChecks();
                techActFilterBox.getCheckModel().clearChecks();
                taskStatusBox.getItems().clear();
                customerFilterBox.getItems().clear();
                requestFilterBox.getItems().clear();
                contractFilterBox.getItems().clear();
                projectFilterBox.getItems().clear();
                techActFilterBox.getItems().clear();
                customers.clear();
                contracts.clear();
                projects.clear();
                techActs.clear();
                taskStatusBox.getItems().addAll(data("SELECT status_name FROM public.status s " +
                        "join public.status_type st on st.status_type_id = s.status_type " +
                        "WHERE st.status_type_name = 'tasks'"));
                List<String> customerList = customerRepository.findAll().stream()
                        .map(CustomerEntity::getCustomerName).sorted().collect(Collectors.toList());
                customerFilterBox.getItems().addAll(customerList);

                contractList = contractRepository.findAll();
                contractListCustomer = contractList.stream().collect(Collectors.toMap(ContractEntity::getContractNumber, v -> v.getCustomerId().getCustomerName()));
                contractFilterBox.getItems().addAll(contractList.stream().map(ContractEntity::getContractNumber).sorted().collect(Collectors.toList()));

               // requestFilterBox.getItems().addAll(customerList);

                requestList = requestRepository.findAll();
                contractListRequest = requestList.stream()
                        .collect(Collectors.groupingBy(
                                RequestEntity::getRequestNumber,
                                Collectors.mapping(
                                        v -> v.getContractId().getContractNumber(),
                                        Collectors.toList()
                                )
                        ));
                requestFilterBox.getItems().addAll(requestList.stream().map(RequestEntity::getRequestNumber).collect(Collectors.toSet()));

                projectList = contractProjectRepository.findAll();

                projectListCustomer = projectList.stream().map(v -> v.getProjectId().getProjectName() + "," + v.getContractId().getCustomerId().getCustomerName()).collect(Collectors.toList());
                projectListContract = projectList.stream().map(v -> v.getProjectId().getProjectName() + "," + v.getContractId().getContractNumber()).collect(Collectors.toList());
                requestCustomerMap = taskRepository.findByProjectIdIn(
                                projectList.stream()
                                        .map(ContractProjectEntity::getProjectId)
                                        .collect(Collectors.toList())
                        ).stream()
                        .filter(task -> task.getRequestId() != null &&
                                task.getRequestId().getContractId() != null &&
                                task.getRequestId().getContractId().getCustomerId() != null)
                        .collect(Collectors.toMap(
                                task -> task.getRequestId().getRequestNumber(),
                                task -> task.getRequestId().getContractId().getCustomerId().getCustomerName(),
                                (existing, replacement) -> existing
                        ));
                //requestContractMap =
                projectFilterBox.getItems().addAll(projectList.stream().map(v -> v.getProjectId().getProjectName()).sorted().collect(Collectors.toList()));
                techActFilterBox.getItems().addAll(techActRepository.findAll().stream().map(TechActEntity::getTechActNumber).collect(Collectors.toSet()));

            } else {
                sheetTools.setVisible(false);
            }
            if (newValue.getValue().contains("Заявки")) {
                requestTools.setVisible(true);
            } else {
                requestTools.setVisible(false);
            }
            if (newValue.getValue().contains("Сотрудники") || newValue.getValue().contains("Табель")) {
                if (newValue.getValue().contains("Табель")) {
                    defineToolBarVisibility(inDetails.isSelected());
                }
                if (newValue.getValue().contains("Сотрудники")) {
                    defineToolBarVisibility(false);
                }
                emplTools.setVisible(true);

                siteFilterBox.getCheckModel().clearChecks();
                roleFilterBox.getCheckModel().clearChecks();
                stateFilterBox.getCheckModel().clearChecks();

                siteFilterBox.getItems().clear();
                roleFilterBox.getItems().clear();
                stateFilterBox.getItems().clear();

                siteFilterBox.getItems().addAll(data("SELECT site_name FROM public.site ORDER BY site_id"));
                roleFilterBox.getItems().addAll(data(
                        "SELECT user_role_name FROM public.user_role WHERE user_role_name != 'Super_user' AND user_role_name != 'Admin' ORDER BY user_role_name"));

                if (role.equalsIgnoreCase("ауп")) {
                    stateFilterBox.getItems().addAll(data("SELECT user_activity_name FROM public.user_activity where user_activity_id != 2 ORDER BY user_activity_id"));

                } else {
                    stateFilterBox.getItems().addAll(data("SELECT user_activity_name FROM public.user_activity ORDER BY user_activity_id"));

                }
                if (newValue.getValue().contains("Табель")) {
                    stateFilterBox.setVisible(false);
                    stateLabel.setVisible(false);
                } else {
                    stateFilterBox.setVisible(true);
                    stateLabel.setVisible(true);
                }
            } else {
                emplTools.setVisible(false);
            }
            dataView.getSelectionModel().clearSelection();
            checkEditAccesses(newValue.getValue());
            tableShowContent(newValue.getValue(), false);


        });
        customerFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            customerFilterKeys = customerFilterBox.getCheckModel().getCheckedItems();
            contractFilterBox.getItems().clear();
            requestFilterBox.getItems().clear();
            projectFilterBox.getItems().clear();
            contractFilterKeys = null;
            if (!customerFilterKeys.isEmpty()) {
                contractFilterBox.getItems().addAll(contractListCustomer.entrySet().stream().filter(v -> customerFilterKeys.contains(v.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet()));
                System.out.println(projectListCustomer);
                projectFilterBox.getItems().addAll(projectListCustomer.stream().filter(v -> customerFilterKeys.contains(v.substring(v.indexOf(",") + 1)))
                        .map(v -> v.substring(0, v.indexOf(","))).collect(Collectors.toSet()));
                Set<String> filteredRequestNumbers = requestList.stream()
                        .filter(request -> {
                            boolean contractMatches = contractFilterKeys == null || contractFilterKeys.isEmpty() ||
                                    contractFilterKeys.contains(request.getContractId().getContractNumber());
                            System.out.println("contractMatches");
                            System.out.println(contractMatches);
                            boolean customerMatches = customerFilterKeys.contains(requestCustomerMap.get(request.getRequestNumber()));
                            System.out.println("customerMatches");
                            System.out.println(customerMatches);
                            return contractMatches && customerMatches;
                        })
                        .map(RequestEntity::getRequestNumber)
                        .collect(Collectors.toSet());

                requestFilterBox.getItems().addAll(filteredRequestNumbers);
            } else {

                contractFilterBox.getItems().addAll(contractList.stream().map(ContractEntity::getContractNumber).collect(Collectors.toSet()));
                projectFilterBox.getItems().addAll(projectList.stream().map(v -> v.getProjectId().getProjectName()).collect(Collectors.toSet()));
                System.out.println("requestList");
                System.out.println(requestList);
                requestFilterBox.getItems().addAll(requestList.stream().filter(v -> contractFilterKeys == null || contractFilterKeys.isEmpty() || contractFilterKeys.contains(v.getContractId().getContractNumber())).map(RequestEntity::getRequestNumber).collect(Collectors.toSet()));

            }
            contractFilterBox.autosize();
            projectFilterBox.autosize();
            requestFilterBox.autosize();

        });
        requestFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {

            requestFilterKeys = requestFilterBox.getCheckModel().getCheckedItems();

            //  projectFilterBox.getItems().clear();
            if (contractFilterKeys.isEmpty()) {
                if (!requestFilterKeys.isEmpty()) {
                    contractFilterBox.getItems().addAll(
                            contractListRequest.entrySet().stream()
                                    .filter(entry -> requestFilterKeys.contains(entry.getKey()))
                                    .flatMap(entry -> entry.getValue().stream()) // flatten List<String>
                                    .collect(Collectors.toSet())
                    );
                } else {
                    contractFilterBox.getItems().addAll(contractList.stream().map(ContractEntity::getContractNumber).collect(Collectors.toSet()));
                }
            }
            contractFilterBox.autosize();
            //   projectFilterBox.autosize();

        });
        contractFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            contractFilterKeys = contractFilterBox.getCheckModel().getCheckedItems();
            requestFilterBox.getItems().clear();
            projectFilterBox.getItems().clear();
            requestFilterKeys = null;
            if (!contractFilterKeys.isEmpty()) {
                projectFilterBox.getItems().addAll(projectListContract.stream().filter(v -> contractFilterKeys.contains(v.substring(v.indexOf(",") + 1)))
                        .map(v -> v.substring(0, v.indexOf(","))).collect(Collectors.toSet()));
                requestFilterBox.getItems().addAll(requestList.stream().filter(v -> (contractFilterKeys.isEmpty() || contractFilterKeys.contains(v.getContractId().getContractNumber()) && (customerFilterKeys == null || customerFilterKeys.isEmpty() || requestCustomerMap.entrySet().stream().filter(v1 -> customerFilterKeys.contains(v1.getValue())).map(Map.Entry::getKey).collect(Collectors.toList()).contains(v.getRequestNumber())))).map(RequestEntity::getRequestNumber).collect(Collectors.toSet()));
            } else {
                projectFilterBox.getItems().addAll(projectList.stream().map(v -> v.getProjectId().getProjectName()).collect(Collectors.toSet()));
                requestFilterBox.getItems().addAll(requestCustomerMap.entrySet().stream().filter(v -> customerFilterKeys == null || customerFilterKeys.isEmpty() || customerFilterKeys.contains(v.getValue())).map(Map.Entry::getKey).collect(Collectors.toList()));

            }
            projectFilterBox.autosize();
            requestFilterBox.autosize();

        });
// Called when customer filter changes
       *//* customerFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            customerFilterKeys = customerFilterBox.getCheckModel().getCheckedItems();
            clearAllFilters();

            if (!customerFilterKeys.isEmpty()) {
                updateContractBoxByCustomer();
                updateProjectBoxByCustomer();
                updateRequestBoxByCustomerAndContract();
            } else {
                resetContractBox();
                resetProjectBox();
                resetRequestBox();
            }

            autosizeAll();
        });

// Called when request filter changes
        requestFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            requestFilterKeys = requestFilterBox.getCheckModel().getCheckedItems();

           // contractFilterBox.getItems().clear();

            if (contractFilterKeys.isEmpty()) {
                if (!requestFilterKeys.isEmpty()) {
                    contractFilterBox.getItems().addAll(
                            contractListRequest.entrySet().stream()
                                    .filter(entry -> requestFilterKeys.contains(entry.getKey()))
                                    .flatMap(entry -> entry.getValue().stream())
                                    .collect(Collectors.toSet())
                    );
                } else {
                    resetContractBox();
                }
            }

            contractFilterBox.autosize();
        });

// Called when contract filter changes
        contractFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            contractFilterKeys = contractFilterBox.getCheckModel().getCheckedItems();

            requestFilterBox.getItems().clear();
            projectFilterBox.getItems().clear();

            if (!contractFilterKeys.isEmpty()) {
                updateProjectBoxByContract();
                updateRequestBoxByContractAndCustomer();
            } else {
                resetProjectBox();
                updateRequestBoxByCustomer();
            }

            projectFilterBox.autosize();
            requestFilterBox.autosize();
        });*//*

        data.addListener((ListChangeListener) c -> lblQty.setText("Количество записей: " + data.size()));

        dataView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!dataView.getSelectionModel().isEmpty()) {
                checkEditAccesses(prevNode);
                if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                        prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
                    workNumberArray = new ArrayList<>();
                    dataView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
                    for (int j = 0; j <= dataView.getSelectionModel().getSelectedItems().size() - 1; j++) {
                        for (int i = 0; i <= data.size() - 1; i++) {
                            if (data.get(i) == dataView.getSelectionModel().getSelectedItems().get(j)) {
                                workNumberArray.add(data.get(i).getTask_number());
                                workNumber = data.get(i).getTask_number();
                                if (data.get(i).getHas_ind_plan() != null && data.get(i).getHas_ind_plan().equalsIgnoreCase("t")) {
                                    btnPlan.setDisable(false);
                                } else {
                                    btnPlan.setDisable(true);
                                }
                                exemp = data.get(i).getTask_id();
                                break;
                            }
                        }
                    }
                }

                if (prevNode.equals("Заказчики") || prevNode.equals("Мои проекты") || prevNode.equals("Сотрудники") || prevNode.equals("Площадки") ||
                        prevNode.equals("Контракты") || prevNode.equals("Заявки") || prevNode.equals("ТехАкты")) {
                    dataView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

                    for (int i = 0; i <= data.size() - 1; i++) {
                        if (data.get(i) == dataView.getSelectionModel().getSelectedItem()) {
                            if (prevNode.equals("Сотрудники")) {
                                exemp = data.get(i).getUser_id_number();
                            } else if (prevNode.equals("Заказчики")) {
                                exemp = data.get(i).getCustomer_id();
                            } else if (prevNode.equals("Заявки")) {
                                exemp = data.get(i).getRequest_id();
                            } else if (prevNode.equals("ТехАкты")) {
                                exemp = data.get(i).getTech_act_id();
                            } else if (prevNode.equals("Площадки")) {
                                exemp = data.get(i).getSite_id();
                            } else if (prevNode.equals("Мои проекты")) {
                                exemp = data.get(i).getProject_id();
                            } else if (prevNode.equals("Контракты")) {
                                exemp = data.get(i).getContract_id();
                            }

                            System.out.println("exemp: " + exemp);
                        }
                    }
                }
            } else {
                btnPlan.setDisable(true);
            }
        });
       *//* dataView.setOnMouseEntered(event -> {
            Object src = event.getSource();
            if (!(src instanceof TableView)) {
                return;
            }
            if (prevNode.equals("Сотрудники")) {
            setToolTipStage();
        });*//*
        dataView.setOnMouseClicked(event -> {
            Object src = event.getSource();
            if (!(src instanceof TableView)) {
                return;
            }
          *//*  if (event.getClickCount() == 1) {
                if (prevNode.equals("Сотрудники")) {
                    setToolTipStage();
                }
            }*//*
            if (event.getClickCount() == 2) {
                if (prevNode.equals("Мои проекты") || prevNode.equals("Сотрудники") || prevNode.equals("Мои задачи") || prevNode.equals("В работе") ||
                        prevNode.equals("Выполнено") || prevNode.equals("Проверено") || prevNode.equals("Утверждено") || prevNode.equals("В ожидании") ||
                        prevNode.equals("Заявки") || prevNode.equals("ТехАкты")) {
                    for (String key : authorities.keySet()) {
                        if (getTranslatedValue(prevNode) != null && key.contains(getTranslatedValue(prevNode)) && key.startsWith("assign")) {
                            int accessType = authorities.get(key);
                            if (accessType == 1) {
                                editObjectLinks();
                                break;
                            }
                        }
                    }
                } else if (prevNode.equals("Табель")) {
                    for (String key : authorities.keySet()) {
                        if (getTranslatedValue(prevNode) != null && key.contains(getTranslatedValue(prevNode)) && key.startsWith("view")) {
                            int accessType = authorities.get(key);
                            if (accessType == 1) {
                                editObjectLinks();
                                break;
                            }
                        }
                    }

                } else {
                    editObjectLinks();
                }
            }
        });

        fldSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                dataView.getItems().clear();
                searchNode = prevNode;
                prevNode = "";
                tableShowContent(searchNode, false);
            }
        });

        fldSearch.setOnKeyPressed(e -> {
            if (e.getCode().equals(KeyCode.ENTER)) {
                actionSearch();
            }
        });

        menuEditRow.setOnAction((ActionEvent event) -> {
            if (prevNode.equals("Заказчики")) {
                setCustomerStage("Изменить");
            }
        });

        sheetTools.setVisible(false);
        emplTools.setVisible(false);

        root = who + " (" + role + ")";
        rootItem.setValue(root);

        InputStream image = null;
        try {

            image = this.getClass().getResource("/images/newObject.png").openStream();
            Image createImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/edit.png").openStream();
            Image editImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/links.png").openStream();
            Image linksImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/report.png").openStream();
            Image reportImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/view.png").openStream();
            Image viewImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/delete.png").openStream();
            Image deleteImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/duplicate.png").openStream();
            Image duplicateImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/project.png").openStream();
            Image projectImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/clock.png").openStream();
            Image clockImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/folder.png").openStream();
            Image folderImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/inwork.png").openStream();
            Image inworkImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/folderFull.png").openStream();
            Image folderFullImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/complete.png").openStream();
            Image completeImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/checked.png").openStream();
            Image checkedImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/approved.png").openStream();
            Image approvedImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/timed.png").openStream();
            Image timedImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/tweak.png").openStream();
            Image tweakImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/user.png").openStream();
            Image rootImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/back.png").openStream();
            Image backImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/forward.png").openStream();
            Image forwardImage = new Image(image);
            image.close();
            rootItem.setGraphic(new ImageView(rootImage));
            treeItemManagement.graphicProperty().setValue(new ImageView(projectImage));
            treeItemTimeSheet.graphicProperty().setValue(new ImageView(clockImage));
            treeItemSites.graphicProperty().setValue(new ImageView(folderImage));
            treeItemCustomer.graphicProperty().setValue(new ImageView(folderImage));
            treeItemEmployees.graphicProperty().setValue(new ImageView(folderImage));
            treeItemReferences.graphicProperty().setValue(new ImageView(tweakImage));
            treeItemPending.graphicProperty().setValue(new ImageView(timedImage));
            treeItemApproved.graphicProperty().setValue(new ImageView(approvedImage));
            treeItemReviewed.graphicProperty().setValue(new ImageView(checkedImage));
            treeItemDone.graphicProperty().setValue(new ImageView(completeImage));
            treeItemInWork.graphicProperty().setValue(new ImageView(folderFullImage));
            treeItemContracts.graphicProperty().setValue(new ImageView(folderImage));
            treeItemRequests.graphicProperty().setValue(new ImageView(folderImage));
            treeItemTechActs.graphicProperty().setValue(new ImageView(folderImage));
            treeItemMyProjects.graphicProperty().setValue(new ImageView(folderImage));
            treeItemMyTasks.graphicProperty().setValue(new ImageView(inworkImage));
            mBtnCreate.graphicProperty().setValue(new ImageView(createImage));


            assignButton.graphicProperty().setValue(new ImageView(linksImage));
            mBtnReports.graphicProperty().setValue(new ImageView(reportImage));
            viewButton.graphicProperty().setValue(new ImageView(viewImage));
            deleteButton.setTooltip(new Tooltip("Удалить"));
            deleteButton.graphicProperty().setValue(new ImageView(deleteImage));
            editButton.setTooltip(new Tooltip("Редактировать"));
            editButton.graphicProperty().setValue(new ImageView(editImage));
            cloneButton.setTooltip(new Tooltip("Клонировать"));
            cloneButton.graphicProperty().setValue(new ImageView(duplicateImage));
            backButton.setTooltip(new Tooltip("Назад"));
            backButton.graphicProperty().setValue(new ImageView(backImage));
            forwardButton.setTooltip(new Tooltip("Вперёд"));
            forwardButton.graphicProperty().setValue(new ImageView(forwardImage));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }*/

    private void clearAllFilters() {
        contractFilterBox.getItems().clear();
        requestFilterBox.getItems().clear();
        projectFilterBox.getItems().clear();
    }

    private void autosizeAll() {
        contractFilterBox.autosize();
        requestFilterBox.autosize();
        projectFilterBox.autosize();
    }

    private void resetContractBox() {
        contractFilterBox.getItems().addAll(
                contractList.stream()
                        .map(ContractEntity::getContractNumber)
                        .collect(Collectors.toSet())
        );
    }

    private void resetProjectBox() {
        projectFilterBox.getItems().addAll(
                projectList.stream()
                        .map(p -> p.getProjectId().getProjectName())
                        .collect(Collectors.toSet())
        );
    }

    private void resetRequestBox() {
        requestFilterBox.getItems().addAll(
                requestList.stream()
                        .filter(request -> contractFilterKeys == null || contractFilterKeys.isEmpty()
                                || contractFilterKeys.contains(request.getContractId().getContractNumber()))
                        .map(RequestEntity::getRequestNumber)
                        .collect(Collectors.toSet())
        );
    }

    private void updateContractBoxByCustomer() {
        contractFilterBox.getItems().addAll(
                contractListCustomer.entrySet().stream()
                        .filter(entry -> customerFilterKeys.contains(entry.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toSet())
        );
    }

    private void updateProjectBoxByCustomer() {
        projectFilterBox.getItems().addAll(
                projectListCustomer.stream()
                        .filter(v -> customerFilterKeys.contains(v.substring(v.indexOf(",") + 1)))
                        .map(v -> v.substring(0, v.indexOf(",")))
                        .collect(Collectors.toSet())
        );
    }

    private void updateRequestBoxByCustomerAndContract() {
        Set<String> filteredRequestNumbers = requestList.stream()
                .filter(request -> {
                    boolean contractMatches = contractFilterKeys == null || contractFilterKeys.isEmpty()
                            || contractFilterKeys.contains(request.getContractId().getContractNumber());

                    boolean customerMatches = customerFilterKeys.contains(requestCustomerMap.get(request.getRequestNumber()));

                    return contractMatches && customerMatches;
                })
                .map(RequestEntity::getRequestNumber)
                .collect(Collectors.toSet());

        requestFilterBox.getItems().addAll(filteredRequestNumbers);
    }

    private void updateProjectBoxByContract() {
        projectFilterBox.getItems().addAll(
                projectListContract.stream()
                        .filter(v -> contractFilterKeys.contains(v.substring(v.indexOf(",") + 1)))
                        .map(v -> v.substring(0, v.indexOf(",")))
                        .collect(Collectors.toSet())
        );
    }

    private void updateRequestBoxByContractAndCustomer() {
        requestFilterBox.getItems().addAll(
                requestList.stream()
                        .filter(request -> {
                            boolean contractMatches = contractFilterKeys.contains(request.getContractId().getContractNumber());

                            boolean customerMatches = customerFilterKeys == null || customerFilterKeys.isEmpty()
                                    || customerFilterKeys.contains(requestCustomerMap.get(request.getRequestNumber()));

                            return contractMatches && customerMatches;
                        })
                        .map(RequestEntity::getRequestNumber)
                        .collect(Collectors.toSet())
        );
    }

    private void updateRequestBoxByCustomer() {
        requestFilterBox.getItems().addAll(
                requestCustomerMap.entrySet().stream()
                        .filter(entry -> customerFilterKeys == null || customerFilterKeys.isEmpty()
                                || customerFilterKeys.contains(entry.getValue()))
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList())
        );
    }

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setTitle("АСУ ПД " + version);
        stage.setMinHeight(600);
        stage.setMinWidth(800);
        stage.setScene(new Scene(mainVBox));
        stage.initModality(Modality.WINDOW_MODAL);
        FxmlViewAccessController.resolveAccess(mainVBox, null, true);
        monthBox.getItems().addAll(months);
        List<YearsRangeEntity> yearsRange = yearsRangeRepository.findAll();
        curYear = Integer.parseInt(yearsRange.get(0).getYear());
        startYear = Integer.parseInt(yearsRange.get(0).getStartYear());
        for (int i = startYear; i <= curYear; i++) {
            yearBox.getItems().add(String.valueOf(i));
        }
        date.set(Calendar.YEAR, curYear);
        current.set(Calendar.YEAR, curYear);
        if (role.equalsIgnoreCase("super_user")) {
            editAccess.setVisible(true);
            editAccess.setDisable(false);
            editCalendar.setVisible(true);
            editCalendar.setDisable(false);
        } else {
            editAccess.setVisible(false);
            editCalendar.setVisible(false);
        }
        inDetails.setOnMouseClicked(e -> {
            inDetails.switchButton();
            holidays.clear();
            workdays.clear();
            defineToolBarVisibility(inDetails.isSelected());
            if (inDetails.isSelected()) {

                yearBox.getItems().clear();
                List<YearsRangeEntity> yr = yearsRangeRepository.findAll();
                curYear = Integer.parseInt(yr.get(0).getYear());
                startYear = Integer.parseInt(yr.get(0).getStartYear());
                for (int i = startYear; i <= curYear; i++) {
                    yearBox.getItems().add(String.valueOf(i));
                }
                yearBox.setValue(String.valueOf(curYear));
                monthBox.setValue(months[LocalDate.now().withYear(curYear).getMonth().ordinal()]);
                System.out.println("yearBox.getValue(): " + yearBox.getValue());
                yearBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                    date.set(Integer.parseInt(newValue),
                            date.get(Calendar.MONTH),
                            date.getActualMaximum(Calendar.MONTH));
                    tableShowContent("Табель", true);
                });
                monthBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                    date.set(date.get(Calendar.YEAR), timeSheetController2.returnMonth(newValue), date.getActualMaximum(Calendar.MONTH));
                    tableShowContent("Табель", true);
                });
                monthBox.setValue(months[LocalDate.now().withYear(curYear).getMonth().ordinal()]);
            }


            tableShowContent("Табель", true);
        });

        assignedToCurrentUser.setOnMouseClicked(e -> {
            assignedToCurrentUser.switchButton();
            if (assignedToCurrentUser.isSelected()) {
                Optional<UserEntity> user = userRepository.findByUserIdNumber(ContextController.userIdNumber);
                if (user.isPresent()) {
                    List<String> taskList = taskExecutorRepository.findByUserId(user.get()).stream().map(v -> v.getTaskId().getTaskNumber()).collect(Collectors.toList());
                    List<TableColumnController> filteredList = backupList.stream().filter(v -> taskList.contains(v.getTask_number())).collect(Collectors.toList());
                    dataView.getItems().clear();
                    dataView.getItems().addAll(filteredList);
                }
            } else {
                actionFilter();
            }
        });
        detailsSwitch.setSelected(false);
        detailsSwitch.setOnMouseClicked(e -> {
            detailsSwitch.switchButton();
            actionFilter();

        });
        requestDetailsSwitch.setSelected(false);
        requestDetailsSwitch.setOnMouseClicked(e -> {
            requestDetailsSwitch.switchButton();
            actionFilter();

        });
        treeView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!isBack && !isForward) {
                history.add(newValue);
            }
            isBack = false;
            isForward = false;
            backButton.setDisable(backCount == history.size());
            fldSearch.clear();
            assignedToCurrentUser.setVisible(false);
            assignedToCurrentUserLabel.setVisible(false);
            systemLabel.setTextFill(Color.RED);
            systemLabel.setText("Фильтр не применен");
            if (newValue.getValue().contains("Табель")) {
                inDetails.setVisible(true);
                inDetailsLabel.setVisible(true);
            } else {
                inDetails.setVisible(false);
                inDetailsLabel.setVisible(false);
            }
            if (newValue.getValue().contains("Мои задачи") || newValue.getValue().contains("В работе") || newValue.getValue().contains("Выполнено") ||
                    newValue.getValue().contains("Проверено") || newValue.getValue().contains("Утверждено") || newValue.getValue().contains("В ожидании")) {
                sheetTools.setVisible(true);
                assignedToCurrentUser.setVisible(true);
                assignedToCurrentUserLabel.setVisible(true);
                customerFilterBox.getCheckModel().clearChecks();
                requestFilterBox.getCheckModel().clearChecks();
                contractFilterBox.getCheckModel().clearChecks();
                projectFilterBox.getCheckModel().clearChecks();
                techActFilterBox.getCheckModel().clearChecks();
                taskStatusBox.getItems().clear();
                customerFilterBox.getItems().clear();
                requestFilterBox.getItems().clear();
                contractFilterBox.getItems().clear();
                projectFilterBox.getItems().clear();
                techActFilterBox.getItems().clear();
                customers.clear();
                contracts.clear();
                projects.clear();
                techActs.clear();
                taskStatusBox.getItems().addAll(data("SELECT status_name FROM public.status s " +
                        "join public.status_type st on st.status_type_id = s.status_type " +
                        "WHERE st.status_type_name = 'tasks'"));
                List<String> customerList = customerRepository.findAll().stream()
                        .map(CustomerEntity::getCustomerName).sorted().collect(Collectors.toList());
                customerFilterBox.getItems().addAll(customerList);

                contractList = contractRepository.findAll();
                contractListCustomer = contractList.stream().collect(Collectors.toMap(ContractEntity::getContractNumber, v -> v.getCustomerId().getCustomerName()));
                contractFilterBox.getItems().addAll(contractList.stream().map(ContractEntity::getContractNumber).sorted().collect(Collectors.toList()));

                // requestFilterBox.getItems().addAll(customerList);

                requestList = requestRepository.findAll();
                contractListRequest = requestList.stream()
                        .collect(Collectors.groupingBy(
                                RequestEntity::getRequestNumber,
                                Collectors.mapping(
                                        v -> v.getContractId().getContractNumber(),
                                        Collectors.toList()
                                )
                        ));
                requestFilterBox.getItems().addAll(requestList.stream().map(RequestEntity::getRequestNumber).collect(Collectors.toSet()));

                projectList = contractProjectRepository.findAll();

                projectListCustomer = projectList.stream().map(v -> v.getProjectId().getProjectName() + "," + v.getContractId().getCustomerId().getCustomerName()).collect(Collectors.toList());
                projectListContract = projectList.stream().map(v -> v.getProjectId().getProjectName() + "," + v.getContractId().getContractNumber()).collect(Collectors.toList());
                requestCustomerMap = taskRepository.findByProjectIdIn(
                                projectList.stream()
                                        .map(ContractProjectEntity::getProjectId)
                                        .collect(Collectors.toList())
                        ).stream()
                        .filter(task -> task.getRequestId() != null &&
                                task.getRequestId().getContractId() != null &&
                                task.getRequestId().getContractId().getCustomerId() != null)
                        .collect(Collectors.toMap(
                                task -> task.getRequestId().getRequestNumber(),
                                task -> task.getRequestId().getContractId().getCustomerId().getCustomerName(),
                                (existing, replacement) -> existing
                        ));
                //requestContractMap =
                projectFilterBox.getItems().addAll(projectList.stream().map(v -> v.getProjectId().getProjectName()).sorted().collect(Collectors.toList()));
                techActFilterBox.getItems().addAll(techActRepository.findAll().stream().map(TechActEntity::getTechActNumber).collect(Collectors.toSet()));

            } else {
                sheetTools.setVisible(false);
            }
            if (newValue.getValue().contains("Заявки")) {
                requestTools.setVisible(true);
            } else {
                requestTools.setVisible(false);
            }
            if (newValue.getValue().contains("Сотрудники") || newValue.getValue().contains("Табель")) {
                if (newValue.getValue().contains("Табель")) {
                    defineToolBarVisibility(inDetails.isSelected());
                }
                if (newValue.getValue().contains("Сотрудники")) {
                    defineToolBarVisibility(false);
                }
                emplTools.setVisible(true);

                siteFilterBox.getCheckModel().clearChecks();
                roleFilterBox.getCheckModel().clearChecks();
                stateFilterBox.getCheckModel().clearChecks();

                siteFilterBox.getItems().clear();
                roleFilterBox.getItems().clear();
                stateFilterBox.getItems().clear();

                siteFilterBox.getItems().addAll(data("SELECT site_name FROM public.site ORDER BY site_id"));
                roleFilterBox.getItems().addAll(data(
                        "SELECT user_role_name FROM public.user_role WHERE user_role_name != 'Super_user' AND user_role_name != 'Admin' ORDER BY user_role_name"));

                if (role.equalsIgnoreCase("ауп")) {
                    stateFilterBox.getItems().addAll(data("SELECT user_activity_name FROM public.user_activity where user_activity_id != 2 ORDER BY user_activity_id"));

                } else {
                    stateFilterBox.getItems().addAll(data("SELECT user_activity_name FROM public.user_activity ORDER BY user_activity_id"));

                }
                if (newValue.getValue().contains("Табель")) {
                    stateFilterBox.setVisible(false);
                    stateLabel.setVisible(false);
                } else {
                    stateFilterBox.setVisible(true);
                    stateLabel.setVisible(true);
                }
            } else {
                emplTools.setVisible(false);
            }
            dataView.getSelectionModel().clearSelection();
            checkEditAccesses(newValue.getValue());
            tableShowContent(newValue.getValue(), false);


        });
        customerFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            customerFilterKeys = customerFilterBox.getCheckModel().getCheckedItems();
            contractFilterBox.getItems().clear();
            requestFilterBox.getItems().clear();
            projectFilterBox.getItems().clear();
            contractFilterKeys = null;
            if (!customerFilterKeys.isEmpty()) {
                contractFilterBox.getItems().addAll(contractListCustomer.entrySet().stream().filter(v -> customerFilterKeys.contains(v.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet()));
                System.out.println(projectListCustomer);
                projectFilterBox.getItems().addAll(projectListCustomer.stream().filter(v -> customerFilterKeys.contains(v.substring(v.indexOf(",") + 1)))
                        .map(v -> v.substring(0, v.indexOf(","))).collect(Collectors.toSet()));
                Set<String> filteredRequestNumbers = requestList.stream()
                        .filter(request -> {
                            boolean contractMatches = contractFilterKeys == null || contractFilterKeys.isEmpty() ||
                                    contractFilterKeys.contains(request.getContractId().getContractNumber());
                            System.out.println("contractMatches");
                            System.out.println(contractMatches);
                            boolean customerMatches = customerFilterKeys.contains(requestCustomerMap.get(request.getRequestNumber()));
                            System.out.println("customerMatches");
                            System.out.println(customerMatches);
                            return contractMatches && customerMatches;
                        })
                        .map(RequestEntity::getRequestNumber)
                        .collect(Collectors.toSet());

                requestFilterBox.getItems().addAll(filteredRequestNumbers);
            } else {

                contractFilterBox.getItems().addAll(contractList.stream().map(ContractEntity::getContractNumber).collect(Collectors.toSet()));
                projectFilterBox.getItems().addAll(projectList.stream().map(v -> v.getProjectId().getProjectName()).collect(Collectors.toSet()));
                System.out.println("requestList");
                System.out.println(requestList);
                requestFilterBox.getItems().addAll(requestList.stream().filter(v -> contractFilterKeys == null || contractFilterKeys.isEmpty() || contractFilterKeys.contains(v.getContractId().getContractNumber())).map(RequestEntity::getRequestNumber).collect(Collectors.toSet()));

            }
            contractFilterBox.autosize();
            projectFilterBox.autosize();
            requestFilterBox.autosize();

        });
        requestFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {

            requestFilterKeys = requestFilterBox.getCheckModel().getCheckedItems();

            //  projectFilterBox.getItems().clear();
            if (contractFilterKeys.isEmpty()) {
                if (!requestFilterKeys.isEmpty()) {
                    contractFilterBox.getItems().addAll(
                            contractListRequest.entrySet().stream()
                                    .filter(entry -> requestFilterKeys.contains(entry.getKey()))
                                    .flatMap(entry -> entry.getValue().stream()) // flatten List<String>
                                    .collect(Collectors.toSet())
                    );
                } else {
                    contractFilterBox.getItems().addAll(contractList.stream().map(ContractEntity::getContractNumber).collect(Collectors.toSet()));
                }
            }
            contractFilterBox.autosize();
            //   projectFilterBox.autosize();

        });
        contractFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            contractFilterKeys = contractFilterBox.getCheckModel().getCheckedItems();
            requestFilterBox.getItems().clear();
            projectFilterBox.getItems().clear();
            requestFilterKeys = null;
            if (!contractFilterKeys.isEmpty()) {
                projectFilterBox.getItems().addAll(projectListContract.stream().filter(v -> contractFilterKeys.contains(v.substring(v.indexOf(",") + 1)))
                        .map(v -> v.substring(0, v.indexOf(","))).collect(Collectors.toSet()));
                requestFilterBox.getItems().addAll(requestList.stream().filter(v -> (contractFilterKeys.isEmpty() || contractFilterKeys.contains(v.getContractId().getContractNumber()) && (customerFilterKeys == null || customerFilterKeys.isEmpty() || requestCustomerMap.entrySet().stream().filter(v1 -> customerFilterKeys.contains(v1.getValue())).map(Map.Entry::getKey).collect(Collectors.toList()).contains(v.getRequestNumber())))).map(RequestEntity::getRequestNumber).collect(Collectors.toSet()));
            } else {
                projectFilterBox.getItems().addAll(projectList.stream().map(v -> v.getProjectId().getProjectName()).collect(Collectors.toSet()));
                requestFilterBox.getItems().addAll(requestCustomerMap.entrySet().stream().filter(v -> customerFilterKeys == null || customerFilterKeys.isEmpty() || customerFilterKeys.contains(v.getValue())).map(Map.Entry::getKey).collect(Collectors.toList()));

            }
            projectFilterBox.autosize();
            requestFilterBox.autosize();

        });
// Called when customer filter changes
       /* customerFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            customerFilterKeys = customerFilterBox.getCheckModel().getCheckedItems();
            clearAllFilters();

            if (!customerFilterKeys.isEmpty()) {
                updateContractBoxByCustomer();
                updateProjectBoxByCustomer();
                updateRequestBoxByCustomerAndContract();
            } else {
                resetContractBox();
                resetProjectBox();
                resetRequestBox();
            }

            autosizeAll();
        });

// Called when request filter changes
        requestFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            requestFilterKeys = requestFilterBox.getCheckModel().getCheckedItems();

           // contractFilterBox.getItems().clear();

            if (contractFilterKeys.isEmpty()) {
                if (!requestFilterKeys.isEmpty()) {
                    contractFilterBox.getItems().addAll(
                            contractListRequest.entrySet().stream()
                                    .filter(entry -> requestFilterKeys.contains(entry.getKey()))
                                    .flatMap(entry -> entry.getValue().stream())
                                    .collect(Collectors.toSet())
                    );
                } else {
                    resetContractBox();
                }
            }

            contractFilterBox.autosize();
        });

// Called when contract filter changes
        contractFilterBox.getCheckModel().getCheckedItems().addListener((ListChangeListener<String>) c -> {
            contractFilterKeys = contractFilterBox.getCheckModel().getCheckedItems();

            requestFilterBox.getItems().clear();
            projectFilterBox.getItems().clear();

            if (!contractFilterKeys.isEmpty()) {
                updateProjectBoxByContract();
                updateRequestBoxByContractAndCustomer();
            } else {
                resetProjectBox();
                updateRequestBoxByCustomer();
            }

            projectFilterBox.autosize();
            requestFilterBox.autosize();
        });*/

        data.addListener((ListChangeListener) c -> lblQty.setText("Количество записей: " + data.size()));

        dataView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!dataView.getSelectionModel().isEmpty()) {
                checkEditAccesses(prevNode);
                if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                        prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
                    workNumberArray = new ArrayList<>();
                    dataView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
                    for (int j = 0; j <= dataView.getSelectionModel().getSelectedItems().size() - 1; j++) {
                        for (int i = 0; i <= data.size() - 1; i++) {
                            if (data.get(i) == dataView.getSelectionModel().getSelectedItems().get(j)) {
                                workNumberArray.add(data.get(i).getTask_number());
                                workNumber = data.get(i).getTask_number();
                                if (data.get(i).getHas_ind_plan() != null && data.get(i).getHas_ind_plan().equalsIgnoreCase("t")) {
                                    btnPlan.setDisable(false);
                                } else {
                                    btnPlan.setDisable(true);
                                }
                                exemp = data.get(i).getTask_id();
                                break;
                            }
                        }
                    }
                }

                if (prevNode.equals("Заказчики") || prevNode.equals("Мои проекты") || prevNode.equals("Сотрудники") || prevNode.equals("Площадки") ||
                        prevNode.equals("Контракты") || prevNode.equals("Заявки") || prevNode.equals("ТехАкты")) {
                    dataView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

                    for (int i = 0; i <= data.size() - 1; i++) {
                        if (data.get(i) == dataView.getSelectionModel().getSelectedItem()) {
                            if (prevNode.equals("Сотрудники")) {
                                exemp = data.get(i).getUser_id_number();
                            } else if (prevNode.equals("Заказчики")) {
                                exemp = data.get(i).getCustomer_id();
                            } else if (prevNode.equals("Заявки")) {
                                exemp = data.get(i).getRequest_id();
                            } else if (prevNode.equals("ТехАкты")) {
                                exemp = data.get(i).getTech_act_id();
                            } else if (prevNode.equals("Площадки")) {
                                exemp = data.get(i).getSite_id();
                            } else if (prevNode.equals("Мои проекты")) {
                                exemp = data.get(i).getProject_id();
                            } else if (prevNode.equals("Контракты")) {
                                exemp = data.get(i).getContract_id();
                            }

                            System.out.println("exemp: " + exemp);
                        }
                    }
                }
            } else {
                btnPlan.setDisable(true);
            }
        });
       /* dataView.setOnMouseEntered(event -> {
            Object src = event.getSource();
            if (!(src instanceof TableView)) {
                return;
            }
            if (prevNode.equals("Сотрудники")) {
            setToolTipStage();
        });*/
        dataView.setOnMouseClicked(event -> {
            Object src = event.getSource();
            if (!(src instanceof TableView)) {
                return;
            }
          /*  if (event.getClickCount() == 1) {
                if (prevNode.equals("Сотрудники")) {
                    setToolTipStage();
                }
            }*/
            if (event.getClickCount() == 2) {
                if (prevNode.equals("Мои проекты") || prevNode.equals("Сотрудники") || prevNode.equals("Мои задачи") || prevNode.equals("В работе") ||
                        prevNode.equals("Выполнено") || prevNode.equals("Проверено") || prevNode.equals("Утверждено") || prevNode.equals("В ожидании") ||
                        prevNode.equals("Заявки") || prevNode.equals("ТехАкты")) {
                    for (String key : authorities.keySet()) {
                        if (getTranslatedValue(prevNode) != null && key.contains(getTranslatedValue(prevNode)) && key.startsWith("assign")) {
                            int accessType = authorities.get(key);
                            if (accessType == 1) {
                                editObjectLinks();
                                break;
                            }
                        }
                    }
                } else if (prevNode.equals("Табель")) {
                    for (String key : authorities.keySet()) {
                        if (getTranslatedValue(prevNode) != null && key.contains(getTranslatedValue(prevNode)) && key.startsWith("view")) {
                            int accessType = authorities.get(key);
                            if (accessType == 1) {
                                editObjectLinks();
                                break;
                            }
                        }
                    }

                } else {
                    editObjectLinks();
                }
            }
        });

        fldSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                dataView.getItems().clear();
                searchNode = prevNode;
                prevNode = "";
                tableShowContent(searchNode, false);
            }
        });

        fldSearch.setOnKeyPressed(e -> {
            if (e.getCode().equals(KeyCode.ENTER)) {
                actionSearch();
            }
        });

        menuEditRow.setOnAction((ActionEvent event) -> {
            if (prevNode.equals("Заказчики")) {
                setCustomerStage("Изменить");
            }
        });

        sheetTools.setVisible(false);
        emplTools.setVisible(false);

        root = who + " (" + role + ")";
        rootItem.setValue(root);

        InputStream image = null;
        try {

            image = this.getClass().getResource("/images/newObject.png").openStream();
            Image createImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/edit.png").openStream();
            Image editImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/links.png").openStream();
            Image linksImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/report.png").openStream();
            Image reportImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/view.png").openStream();
            Image viewImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/delete.png").openStream();
            Image deleteImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/duplicate.png").openStream();
            Image duplicateImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/project.png").openStream();
            Image projectImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/clock.png").openStream();
            Image clockImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/folder.png").openStream();
            Image folderImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/inwork.png").openStream();
            Image inworkImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/folderFull.png").openStream();
            Image folderFullImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/complete.png").openStream();
            Image completeImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/checked.png").openStream();
            Image checkedImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/approved.png").openStream();
            Image approvedImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/timed.png").openStream();
            Image timedImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/tweak.png").openStream();
            Image tweakImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/user.png").openStream();
            Image rootImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/back.png").openStream();
            Image backImage = new Image(image);
            image.close();
            image = this.getClass().getResource("/images/forward.png").openStream();
            Image forwardImage = new Image(image);
            image.close();
            rootItem.setGraphic(new ImageView(rootImage));
            treeItemManagement.graphicProperty().setValue(new ImageView(projectImage));
            treeItemTimeSheet.graphicProperty().setValue(new ImageView(clockImage));
            treeItemSites.graphicProperty().setValue(new ImageView(folderImage));
            treeItemCustomer.graphicProperty().setValue(new ImageView(folderImage));
            treeItemEmployees.graphicProperty().setValue(new ImageView(folderImage));
            treeItemReferences.graphicProperty().setValue(new ImageView(tweakImage));
            treeItemPending.graphicProperty().setValue(new ImageView(timedImage));
            treeItemApproved.graphicProperty().setValue(new ImageView(approvedImage));
            treeItemReviewed.graphicProperty().setValue(new ImageView(checkedImage));
            treeItemDone.graphicProperty().setValue(new ImageView(completeImage));
            treeItemInWork.graphicProperty().setValue(new ImageView(folderFullImage));
            treeItemContracts.graphicProperty().setValue(new ImageView(folderImage));
            treeItemRequests.graphicProperty().setValue(new ImageView(folderImage));
            treeItemTechActs.graphicProperty().setValue(new ImageView(folderImage));
            treeItemMyProjects.graphicProperty().setValue(new ImageView(folderImage));
            treeItemMyTasks.graphicProperty().setValue(new ImageView(inworkImage));
            mBtnCreate.graphicProperty().setValue(new ImageView(createImage));


            assignButton.graphicProperty().setValue(new ImageView(linksImage));
            mBtnReports.graphicProperty().setValue(new ImageView(reportImage));
            viewButton.graphicProperty().setValue(new ImageView(viewImage));
            deleteButton.setTooltip(new Tooltip("Удалить"));
            deleteButton.graphicProperty().setValue(new ImageView(deleteImage));
            editButton.setTooltip(new Tooltip("Редактировать"));
            editButton.graphicProperty().setValue(new ImageView(editImage));
            cloneButton.setTooltip(new Tooltip("Клонировать"));
            cloneButton.graphicProperty().setValue(new ImageView(duplicateImage));
            backButton.setTooltip(new Tooltip("Назад"));
            backButton.graphicProperty().setValue(new ImageView(backImage));
            forwardButton.setTooltip(new Tooltip("Вперёд"));
            forwardButton.graphicProperty().setValue(new ImageView(forwardImage));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private void defineToolBarVisibility(boolean isVisible) {
        yearBox.setVisible(isVisible);
        monthBox.setVisible(isVisible);
        backBtn.setVisible(isVisible);
        forwardBtn.setVisible(isVisible);
       /* siteFilterBox.setVisible(!isVisible);
        siteFilterLabel.setVisible(!isVisible);
        roleFilterBox.setVisible(!isVisible);
        roleFilterLabel.setVisible(!isVisible);*/
    }

   /* private void fillTaskListPm(List<TasksAllPm> tasksListPm) throws SQLException, IllegalAccessException {
        System.out.println("fillTaskList start");
        int y = 0;
        System.out.println("tasksListPm.size()");
        System.out.println(tasksListPm.size());
        for (TasksAllPm task : tasksListPm) {
            TableColumnController columnController = new TableColumnController();
            Class<? extends TasksAllPm> taskClass = task.getClass();
            Field[] fields = taskClass.getDeclaredFields();

            int fieldIndex = 0;
            for (Field field : fields) {
                field.setAccessible(true);
                String columnName = field.getName();


                // Get field value, default to empty string if null
                String value = Objects.toString(field.get(task), "");

                // Set values starting from the 4th field
                if (fieldIndex >= 1) {
                    if (fieldIndex == 1) {
                        columnController = new TableColumnController(columnName, value);
                    } else {
                        columnController.setTableColValue(columnName, value);
                    }
                    // Add column name to list only once, on first iteration
                    if (y == 1) {
                        columnList.add(camelToSnake(columnName));
                    }

                }
                fieldIndex++;
            }

            data.add(columnController);
            y++;
        }

        dataView.setItems(data);

    }*/

    /*private void fillTaskListSu(List<TasksAllSu> tasksListSu) throws SQLException, IllegalAccessException {
        int y = 0;
        for (TasksAllSu task : tasksListSu) {
            TableColumnController columnController = new TableColumnController();
            Class<? extends TasksAllSu> taskClass = task.getClass();
            Field[] fields = taskClass.getDeclaredFields();

            int fieldIndex = 0;
            for (Field field : fields) {
                field.setAccessible(true);
                String columnName = field.getName();

                // Get field value, default to empty string if null
                String value = Objects.toString(field.get(task), "");

                // Set values starting from the 4th field
                if (fieldIndex >= 1) {
                    if (fieldIndex == 1) {
                        columnController = new TableColumnController(columnName, value);
                    } else {
                        columnController.setTableColValue(columnName, value);
                    }
                    // Add column name to list only once, on first iteration
                    if (y == 1) {
                        columnList.add(camelToSnake(columnName));
                    }

                }
                fieldIndex++;
            }

            data.add(columnController);
            y++;
        }

        dataView.setItems(data);

    }*/

   /* private void fillTaskListUser(List<TasksAllUser> tasksListUser) throws SQLException, IllegalAccessException {
        int y = 0;
        for (TasksAllUser task : tasksListUser) {
            TableColumnController columnController = new TableColumnController();
            Class<? extends TasksAllUser> taskClass = task.getClass();
            Field[] fields = taskClass.getDeclaredFields();

            int fieldIndex = 0;
            for (Field field : fields) {
                field.setAccessible(true);
                String columnName = field.getName();

                // Get field value, default to empty string if null
                String value = Objects.toString(field.get(task), "");

                // Set values starting from the 4th field
                if (fieldIndex >= 3) {
                    if (fieldIndex == 3) {
                        columnController = new TableColumnController(columnName, value);
                    } else {
                        columnController.setTableColValue(columnName, value);
                    }
                    // Add column name to list only once, on first iteration
                    if (y == 1) {
                        columnList.add(camelToSnake(columnName));
                    }

                }
                fieldIndex++;
            }

            data.add(columnController);
            y++;
        }

        dataView.setItems(data);

    }*/

    public static String camelToSnake(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }

        StringBuilder snakeCase = new StringBuilder();
        for (int i = 0; i < camelCase.length(); i++) {
            char c = camelCase.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) {
                    snakeCase.append('_');
                }
                snakeCase.append(Character.toLowerCase(c));
            } else {
                snakeCase.append(c);
            }
        }
        return snakeCase.toString();
    }

    private void fillTableColumnList(int columnSize) throws SQLException {
        int count = 0;
        boolean added = false;
        List<RequestViewEntity> tasksList = null;
        if (prevNode.contains("Заявки")) {
            if (requestDetailsSwitch.isSelected()) {
                tasksList = requestViewRepository.findAll().stream().filter(v -> v.getRequestId() != null).collect(Collectors.toList());
            }
        }
        Map<String, String> sumIntensity = null;
        //    if (detailsSwitch.isSelected()) {
        sumIntensity = taskRepositoryCustom.getSumIntensity();
        //  }
        while (dBconnection.getRs().next()) {
            double sumIntensityTechAct = 0.0;
            double sumIntensityTz = 0.0;
            int passedWorkDays = 0;
            int filledWorkDays = 0;
            String userIdNumber = "";
            double sum = 0.0;
            TableColumnController c = null;
            String taskId = "";

            boolean hasIndPlan = false;
            for (int i = 1; i <= columnSize; i++) {

                String value = dBconnection.getRs().getString(i);
                String column = dBconnection.getRs().getMetaData().getColumnName(i);
                if (column.equals("task_id")) {
                    taskId = value;
                    System.out.println("taskId: " + taskId);
                }
                if (prevNode.equalsIgnoreCase("ТехАкты")) {
                    if (column.equals("tech_act_id")) {
                        Optional<TechActEntity> techActEntity = techActRepository.findById(Integer.valueOf(value));
                        if (techActEntity.isPresent()) {

                            List<TaskEntity> taskList = taskRepository.findByTechActId(techActEntity.get());
                            if (!techActEntity.get().getInherited()) {
                                sumIntensityTz = techActEntity.get().getIntensityTz() == null ? 0.0 : techActEntity.get().getIntensityTz();
                            } else {
                                sumIntensityTz = taskList.stream().map(TaskEntity::getTaskTzIntensity).reduce(0.0, Double::sum);
                            }
                            List<TaskEntity> techActList = taskRepository.findByTechActId(techActEntity.get());
                            for (TaskEntity task : techActList) {
                                sumIntensityTechAct = Double.parseDouble(sumIntensity.getOrDefault(String.valueOf(task.getTaskId()), "0.0")) + sumIntensityTechAct;
                            }

                        }


                    }
                }
                if (prevNode.contains("Мои задачи") || prevNode.contains("В работе") || prevNode.contains("Выполнено") ||
                        prevNode.contains("Проверено") || prevNode.contains("Утверждено") || prevNode.contains("В ожидании")) {

                    if (column.equals("intensity") || column.equals("start_date") || column.equals("outsource")) {
                        if (!detailsSwitch.isSelected()) {
                            continue;
                        } else {
                            if (column.equals("intensity")) {
                                System.out.println("sumIntensity: " + sumIntensity);
                                value = sumIntensity.getOrDefault(taskId, "0.0");

                            }
                        }
                    }
                } else if (prevNode.equalsIgnoreCase("ТехАкты")) {
                    if (column.equals("intensity")) {
                        value = String.valueOf(sumIntensityTechAct);
                    }
                    if (column.equals("intensity_tz")) {
                        value = String.valueOf(sumIntensityTz);
                    }
                }
                if (count == 0) {
                    columnList.add(column);

                    if (prevNode.contains("Заявки")) {
                        if (column.equals("request_description")) {
                            if (requestDetailsSwitch.isSelected() && !added) {
                                columnList.add("task_tz_intensity");
                                columnList.add("sum");
                                columnList.add("outsource");
                                columnList.add("total_sum");
                                columnList.add("effect");
                                added = true;
                            }
                        }
                    }
                }

                if (i == 1) {
                    c = new TableColumnController(column, value);
                    userIdNumber = value;
                } else {
                    c.setTableColValue(column, value);
                }

                if (prevNode.contains("Заявки")) {
                    if (requestDetailsSwitch.isSelected()) {
                        if (column.equals("request_id")) {
                            final String requestId = value;
                            double s = 0.0;
                            double tz = 0.0;
                            double out = 0.0;
                            double effect;
                            List<RequestViewEntity> tasksListByRequestId = tasksList.stream().filter(v -> v.getRequestId().intValue() == Integer.valueOf(requestId).intValue()).collect(Collectors.toList());
                            if (!tasksListByRequestId.isEmpty()) {
                                for (RequestViewEntity requestViewEntity : tasksListByRequestId) {
                                    if (requestViewEntity.getSum() != null) {
                                        s = requestViewEntity.getSum().doubleValue() + s;

                                    }
                                    if (requestViewEntity.getTaskPaIntensity() != null) {
                                        out = requestViewEntity.getOutsource().doubleValue() + out;
                                    }
                                    if (requestViewEntity.getTaskTzIntensity() != null) {
                                        tz = requestViewEntity.getTaskTzIntensity().doubleValue() + tz;
                                    }
                                    /*if (requestViewEntity.getEffect() != null) {
                                        effect = requestViewEntity.getEffect().doubleValue() + effect;
                                    }*/
                                }
                                if (s + out != 0.0) {
                                    effect = tz / (s + out);
                                } else {
                                    effect = 0.0;
                                }
                            } else {
                                s = 0.0;
                                out = 0.0;
                                tz = 0.0;
                                effect = 0.0;
                            }
                            c.setTableColValue("task_tz_intensity", String.format("%.2f", tz));
                            c.setTableColValue("sum", String.format("%.2f", s));
                            c.setTableColValue("outsource", String.format("%.2f", out));
                            c.setTableColValue("total_sum", String.format("%.2f", s + out));
                            c.setTableColValue("effect", String.format("%.2f", effect));


                        }


                    }
                }


                if (inDetails.isSelected() && prevNode.equalsIgnoreCase("Табель")) {
                    if (i > 9) {
                        if (value != null && !value.isEmpty()) {
                            sum += Double.parseDouble(value);
                        }
                        if (date.getActualMaximum(Calendar.DAY_OF_MONTH) >= (i - 9)) {
                            date.set(Calendar.DAY_OF_MONTH, i - 9);
                            if (date.before(current)) {
                                if (!holidays.contains(i - 9) && date.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
                                        date.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                                    passedWorkDays++;
                                    if (value != null && !value.isEmpty()) {
                                        filledWorkDays++;
                                    }
                                }
                            }
                        } else {
                            break;
                        }
                    }
                }

            }
            if (inDetails.isSelected() && prevNode.equalsIgnoreCase("Табель")) {
                c.setTableColValue("Итого", String.valueOf(sum));
                if (!userIdNumber.isEmpty()) {
                    System.out.println("userIdNumber");
                    System.out.println(userIdNumber);
                    Optional<UserEntity> user = userRepository.findByUserIdNumber(userIdNumber);
                    if (user.isPresent()) {
                        int m = date.get(Calendar.MONTH) + 1;
                        String month = m < 10 ? "0" + m : "" + m;
                        System.out.println("user: ");
                        System.out.println(user.get().getUserId());
                        System.out.println("month: ");
                        System.out.println(month);
                        System.out.println("date: ");
                        System.out.println(date.get(Calendar.YEAR));
                        Optional<CurrentApproveEntity> curApprove = currentApproveRepository.findByUserIdAndSheetMonthAndSheetYear(user.get(), month, String.valueOf(date.get(Calendar.YEAR)));

                        if (curApprove.isPresent()) {
                            c.setTableColValue("МП", String.valueOf(curApprove.get().isManagerApprove()).equals("true") ? "Да" : "Нет");
                            c.setTableColValue("НО", String.valueOf(curApprove.get().isDepHeadApprove()).equals("true") ? "Да" : "Нет");
                            c.setTableColValue("В", String.valueOf(curApprove.get().isLeadApprove()).equals("true") ? "Да" : "Нет");
                        } else {
                            c.setTableColValue("МП", "Нет");
                            c.setTableColValue("НО", "Нет");
                            c.setTableColValue("В", "Нет");
                        }


                    }
                }

                if (filledWorkDays == 0) {
                    c.setTableColValue("percentage", "0 %");
                } else {
                    double percentage = (double) passedWorkDays / filledWorkDays;
                    c.setTableColValue("percentage", df.format(100 / percentage) + " %");
                }
            }
            data.add(c);
            ++count;
        }

        if (inDetails.isSelected() && prevNode.equalsIgnoreCase("Табель")) {
            List<String> tempColumnList = new ArrayList<>();
            List<String> tempColumnListEnd = new ArrayList<>();
            int i = 1;
            for (String s : columnList) {
                if (i > 5 && i < 10) {
                    tempColumnListEnd.add(s);
                } else {
                    tempColumnList.add(s);
                }
                i++;
            }
            tempColumnList.addAll(tempColumnListEnd);
            columnList = tempColumnList;
        }
        dBconnection.queryClose();
        dBconnection.closeDB();
        //Добавление данных в TableView
        dataView.setItems(data);

    }

    private void checkEditAccesses(String nodeName) {
        if (!dataView.getSelectionModel().isEmpty()) {
            for (String key : authorities.keySet()) {
                if (key.startsWith("view" + getTranslatedValue(nodeName))) {
                    if (nodeName.equals("Заявки") ||
                            nodeName.equals("ТехАкты") ||
                            nodeName.equals("Табель") ||
                            nodeName.equals("Мои задачи") ||
                            nodeName.equals("В работе") ||
                            nodeName.equals("Сотрудники")) {
                        int accessType = authorities.get(key);
                        if (accessType == 4) {
                            viewButton.setDisable(true);
                        } else if (accessType == 1) {
                            viewButton.setDisable(false);
                        }
                    }
                } else if (key.startsWith("edit" + getTranslatedValue(nodeName))) {
                    int accessType = authorities.get(key);


                    if (accessType == 4) {
                        editButton.setDisable(true);
                    } else if (accessType == 1) {
                        editButton.setDisable(false);
                    }
                } else if (key.startsWith("delete" + getTranslatedValue(nodeName))) {
                    int accessType = authorities.get(key);
                    if (accessType == 4) {
                        deleteButton.setDisable(true);
                    } else if (accessType == 1) {
                        deleteButton.setDisable(false);
                    }
                } else if (key.startsWith("assign" + getTranslatedValue(nodeName))) {
                    int accessType = authorities.get(key);
                    if (accessType == 4) {
                        assignButton.setDisable(true);
                    } else if (accessType == 1) {
                        assignButton.setDisable(false);
                    }
                } else if (key.startsWith("create" + getTranslatedValue(nodeName))) {
                    if (nodeName.contains("Мои задачи") || nodeName.contains("В работе") || nodeName.contains("Выполнено") ||
                            nodeName.contains("Проверено") || nodeName.contains("Утверждено") || nodeName.contains("В ожидании")) {
                        int accessType = authorities.get(key);
                        if (accessType == 4) {
                            cloneButton.setDisable(true);
                        } else if (accessType == 1) {
                            cloneButton.setDisable(false);
                        }
                    } else {
                        cloneButton.setDisable(true);
                    }
                }

            }
        } else {
            viewButton.setDisable(true);
            editButton.setDisable(true);
            cloneButton.setDisable(true);
            deleteButton.setDisable(true);
            assignButton.setDisable(true);
        }
    }


    private List<CalendarEntity> getCalendarData() {
        List<CalendarEntity> byYearAndMonth = calendarRepository.findByYearAndMonth(Integer.parseInt(yearBox.getValue()), timeSheetController2.returnMonth(monthBox.getValue()) + 1);
        return byYearAndMonth;
    }


    private void editObjectLinks() {
        if (prevNode.equals("Табель")) {
            setTimeSheetStage();
        } else if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            setExecutorStage();
        } else if (prevNode.equals("Мои проекты")) {
            setProjectAccessStage();
        } else if (prevNode.equals("Сотрудники")) {
            setUserAccessStage();
        } else if (prevNode.equals("ТехАкты")) {
            setTechActLinkStage();
        } else if (prevNode.equals("Заявки")) {
            if (!dataView.getSelectionModel().getSelectedItem().toString().contains("Согласовано")) {
                setRequestLinkStage();
            } else {
                setAlertStage("Ошибка доступа", null,
                        "Недостаточно прав для выполнения действия", INFO, null);
            }
        } else {
            setAlertStage("Нет подходящих объектов", null,
                    "В данной перспективе связи не доступны", INFO, null);
        }
    }


    public void actionButtonPressed(ActionEvent actionEvent) throws SQLException {
        Object source = actionEvent.getSource();
        if (!(source instanceof Button)) {
            return;
        }
        Button clickedButton = (Button) source;

        if (!clickedButton.getId().equals("backButton") &&
                !clickedButton.getId().equals("forwardButton") && backCount > 1) {
            backCount++;
        }
        String node = "";


        switch (clickedButton.getId()) {
            case "backButton":
                backCount++;
                System.out.println("-------------");
                System.out.println("history: " + history);
                System.out.println("backCount: " + backCount);
                System.out.println("-------------");
                if (history.get(history.size() - backCount) instanceof Controller) {
                    Controller c = (Controller) history.get(history.size() - backCount);
                    c.showThis();
                }

                isBack = true;
                if (history.get(history.size() - backCount) instanceof TreeItem) {
                    if (((String) ((TreeItem) history.get(history.size() - backCount)).getValue()).equalsIgnoreCase(treeView.getSelectionModel().getSelectedItem().getValue())) {
                        backCount++;
                    }
                    treeView.getSelectionModel().select((TreeItem) history.get(history.size() - backCount));
                }

                backButton.setDisable(backCount == history.size());
                forwardButton.setDisable(backCount == 1);
                break;
            case "forwardButton":
                backCount--;
                System.out.println("-------------");
                System.out.println("history: " + history);
                System.out.println("backCount: " + backCount);
                System.out.println("-------------");

                isForward = true;
                if (history.get(history.size() - backCount) instanceof Controller) {
                    Controller c = (Controller) history.get(history.size() - backCount);
                    c.showThis();
                }
                if (history.get(history.size() - backCount) instanceof TreeItem) {
                    treeView.getSelectionModel().select((TreeItem) history.get(history.size() - backCount));
                }
                forwardButton.setDisable(backCount == 1);
                break;
            case "btnPlan":
                setTaskPlanStage("План по задаче");
                break;
            case "btnOpenSheet":
                setSheetStage();
                break;
            case "cloneButton":
                if (prevNode.contains("Мои задачи") || prevNode.contains("В работе") || prevNode.contains("Выполнено") ||
                        prevNode.contains("Проверено") || prevNode.contains("Утверждено") || prevNode.contains("В ожидании")) {
                    setTaskStage("Клонировать");
                }
                break;
            case "editButton":
                if (prevNode.equals("Контракты")) {
                    setContractStage("Изменить");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("Заказчики")) {
                    setCustomerStage("Изиенить");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("Площадки")) {
                    setSiteStage("Изиенить");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("Сотрудники")) {
                    setUserStage("Редактировать сотрудника", exemp, "edit");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                        prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
                    setTaskStage("Изменить");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equalsIgnoreCase("Табель")) {
                    setTimeSheetStage();
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("Заявки")) {
                    setRequestStage("Изменить");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("ТехАкты")) {
                    setTechActStage("Изменить");
                    clearSelectedItemAndUpdateView();
                } else if (prevNode.equals("Мои проекты")) {
                    setProjectStage("Изменить");
                    clearSelectedItemAndUpdateView();
                }
                break;
            case "btnChangesCancel":
            case "btnChangesCancelTs":
                setDialogStage("", "", "Вы действительно хотите сбросить внесённый изменения?", DialogController.DialogType.QUESTION);
                if (DialogController.result.equals("confirm")) {
                    treeView.setDisable(false);
                    btnChangesCancel.setDisable(true);
                    btnChangesApply.setDisable(true);
                    changes.clear();
                    node = prevNode;
                    prevNode = "";
                    tableShowContent(node, false);
                    actionSearch();
                    actionFilter();
                }

                break;
            case "btnChangesApply":
            case "btnChangesApplyTs":
                boolean hasError = false;
                setDialogStage("", "", "Вы действительно хотите сохранить внесённый изменения?", DialogController.DialogType.QUESTION);
                if (DialogController.result.equals("confirm")) {
                    String taskNumber;
                    for (Map.Entry<Integer, Map<String, String>> kv :
                            changes.entrySet()) {
                        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
                            taskNumber = dataView.getItems().get(kv.getKey()).getTask_number();
                            if (kv.getValue().containsKey("Номер задачи")) {
                                for (Map.Entry<String, String> kv2 :
                                        kv.getValue().entrySet()) {
                                    if (kv2.getKey().equals("Номер задачи")) {
                                        taskNumber = kv2.getValue();
                                        System.out.println("new task number: " + taskNumber);
                                        if (!taskRepository.existsByTaskNumber(taskNumber)) {
                                            taskRepository.updateTaskNumberByTaskNumber(taskNumber, dataView.getItems().get(kv.getKey()).getTask_number());
                                        } else {
                                            setAlertStage("Ошибка сохранения", null,
                                                    "Задача с номером " + taskNumber + " уже существует", ERROR, null);
                                            hasError = true;
                                        }
                                    }
                                }
                            }
                            if (!hasError) {
                                Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNumber);
                                if (task.isPresent()) {
                                    for (Map.Entry<String, String> column :
                                            kv.getValue().entrySet()) {
                                        if (column.getKey().equals("Статус")) {
                                            Optional<StatusEntity> status = statusRepository.findByStatusName(column.getValue());
                                            status.ifPresent(statusEntity -> taskRepository.updateStatusIdByTaskNumber(statusEntity, task.get().getTaskNumber()));
                                        }
                                        if (column.getKey().equals("Ед. изм. задачи")) {
                                            Optional<TaskUomEntity> taskUom = taskUomRepository.findByTaskUomName(column.getValue());
                                            taskUom.ifPresent(taskUomEntity -> taskRepository.updateTaskUomIdByTaskNumber(taskUomEntity, task.get().getTaskNumber()));
                                        }
                                        if (column.getKey().equals("Индивид. план")) {
                                            taskRepository.updateHasIndPlanByTaskNumber(getBoolean(column.getValue()), task.get().getTaskNumber());
                                  /*  List<TaskExecutorEntity> taskExecutorsEntities = taskExecutorRepository.findByTaskId(task.get());
                                    if (column.getValue().equals("t")) {
                                        for (TaskExecutorEntity taskExecutor :
                                                taskExecutorsEntities) {
                                            TaskPlanEntity taskPlan = new TaskPlanEntity();
                                            Optional<UserEntity> user = userRepository.findByUserId(taskExecutor.getUserId().getUserId());
                                            if (user.isPresent()) {
                                                taskPlan.setUserId(user.get());
                                                taskPlan.setTaskId(task.get());
                                                taskPlan.setPlanIntensity(0.0);
                                                taskPlan.setFactIntensity(0.0);
                                                taskPlan.setDateStart(Date.valueOf(LocalDate.now()));
                                                taskPlanRepository.save(taskPlan);
                                            }
                                        }
                                    } else {
                                        for (TaskExecutorEntity taskExecutor :
                                                taskExecutorsEntities) {
                                            Optional<UserEntity> user = userRepository.findByUserId(taskExecutor.getUserId().getUserId());
                                            if (user.isPresent()) {
                                                Optional<TaskPlanEntity> taskPlan = taskPlanRepository.findByTaskIdAndUserId(task.get(), user.get());
                                                taskPlan.ifPresent(taskPlanRepository::delete);
                                            }

                                        }
                                    }*/
                                        }
                                        if (column.getKey().equals("Аутсорс")) {
                                            taskRepository.updateTaskOutByTaskNumber(getBoolean(column.getValue()), task.get().getTaskNumber());
                                        }
                                        if (column.getKey().equals("Наименование задачи")) {
                                            taskRepository.updateTaskNameByTaskNumber(column.getValue(), task.get().getTaskNumber());
                                        }
                                        if (column.getKey().equals("Тр-ть план. внешн.")) {
                                            taskRepository.updateTaskTzIntensityByTaskNumber(Double.valueOf(column.getValue()), task.get().getTaskNumber());
                                        }
                                        if (column.getKey().equals("Тр-ть план. внутр.")) {
                                            taskRepository.updateTaskPaIntensityByTaskNumber(Double.valueOf(column.getValue()), task.get().getTaskNumber());
                                        }
                                        if (column.getKey().equals("Ед. факт")) {
                                            taskRepository.updateTaskUnitFactByTaskNumber(Double.valueOf(column.getValue()), task.get().getTaskNumber());
                                        }
                                        if (column.getKey().equals("Ед. план")) {
                                            taskRepository.updateTaskUnitPlanByTaskNumber(Double.valueOf(column.getValue()), task.get().getTaskNumber());
                                        } else if (column.getKey().equals("Дата получения")) {
                                            taskRepository.updateTaskIncomeDateByTaskNumber(Date.valueOf(column.getValue()), task.get().getTaskNumber());
                                        }
                                    }
                                }
                            }
                        } else if (prevNode.equals("Табель")) {

                        }
                    }
                    if (!hasError) {
                        btnChangesCancel.setDisable(true);
                        //  btnChangesCancelTs.setDisable(true);
                        btnChangesApply.setDisable(true);
                        //  btnChangesApplyTs.setDisable(true);
                        treeView.setDisable(false);
                        changes.clear();
                        node = prevNode;
                        prevNode = "";
                        tableShowContent(node, false);
                        actionSearch();
                        actionFilter();
                    }

                }

               /* if (role.equalsIgnoreCase("ауп") || role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("super_user") ||
                        role.equalsIgnoreCase("Менеджер проекта") || role.equalsIgnoreCase("Начальник отдела")) {
                    if (!dataView.getSelectionModel().isEmpty() & !taskStatusBox.getSelectionModel().isEmpty()) {
                        dBconnection.openDB();
                        dBconnection.getStmt().executeUpdate("UPDATE public.task SET status_id = " +
                                "(SELECT s.status_id FROM public.status s " +
                                "join public.status_type st on st.status_type_id = s.status_type " +
                                "WHERE st.status_type_name = 'tasks' AND s.status_name = '" +
                                taskStatusBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "') " +
                                "WHERE task_number = '" + workNumber + "'");
                        dBconnection.getC().commit();
                        dBconnection.closeDB();
                    } else if (taskStatusBox.getSelectionModel().isEmpty() & !dataView.getSelectionModel().isEmpty()) {
                        setAlertStage("Ошибка выбора", null,
                                "Выберите статус", INFO, null);

                    } else if (dataView.getSelectionModel().isEmpty() & !taskStatusBox.getSelectionModel().isEmpty()) {
                        setAlertStage("Ошибка выбора", null,
                                "Выберите задачу", INFO, null);
                    } else {
                        setAlertStage("Ошибка выбора", null,
                                "Не выбраны данные для изменения статуса", INFO, null);
                    }
                    node = prevNode;
                    prevNode = "";
                    tableShowContent(node, false);
                } else {
                    setAlertStage("Ошибка доступа", null,
                            "Недостаточно прав для выполнения действия", INFO, null);

                }*/
           /*     int i = 0;
                for (TableColumnController t :
                        dataView.getItems()) {
                    int rowHash = calculateTableRowHash(t);
                    if (nodeChanges.get(i) != rowHash) {
                        hasChange = true;
                    }
                    i++;
                }*/

                break;
            case "assignButton":
                editObjectLinks();
                break;
            case "viewButton":
                if (prevNode.equals("Заявки")) {
                    setRequestViewStage();
                } else if (prevNode.equals("Табель")) {
                    setTimeSheetStage();
                } else if (prevNode.equals("Мои задачи") || prevNode.equals("В работе")) {
                    setTaskViewStage();
                } else if (prevNode.equals("Сотрудники")) {
                    setUserViewStage();
                }
                break;
            case "deleteButton":
                if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                        prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
                    deleteItem(workNumber, "task");
                } else if (prevNode.equals("Мои проекты")) {
                    deleteItem(exemp, "project");
                } else if (prevNode.equals("Заявки")) {
                    deleteItem(exemp, "request");
                } else if (prevNode.equals("Сотрудники")) {
                    deleteItem(exemp, "user");
                }
                break;
            case "btnStatusChange":
                if (role.equalsIgnoreCase("ауп") || role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("super_user") ||
                        role.equalsIgnoreCase("Менеджер проекта") || role.equalsIgnoreCase("Начальник отдела")) {
                    if (!dataView.getSelectionModel().isEmpty() & !taskStatusBox.getSelectionModel().isEmpty()) {
                        dBconnection.openDB();
                        dBconnection.getStmt().executeUpdate("UPDATE public.task SET status_id = " +
                                "(SELECT s.status_id FROM public.status s " +
                                "join public.status_type st on st.status_type_id = s.status_type " +
                                "WHERE st.status_type_name = 'tasks' AND s.status_name = '" +
                                taskStatusBox.getSelectionModel().getSelectedItem().toString().replace("[", "").replace("]", "") + "') " +
                                "WHERE task_number = '" + workNumber + "'");
                        dBconnection.getC().commit();
                        dBconnection.closeDB();
                    } else if (taskStatusBox.getSelectionModel().isEmpty() & !dataView.getSelectionModel().isEmpty()) {
                        setAlertStage("Ошибка выбора", null,
                                "Выберите статус", INFO, null);

                    } else if (dataView.getSelectionModel().isEmpty() & !taskStatusBox.getSelectionModel().isEmpty()) {
                        setAlertStage("Ошибка выбора", null,
                                "Выберите задачу", INFO, null);
                    } else {
                        setAlertStage("Ошибка выбора", null,
                                "Не выбраны данные для изменения статуса", INFO, null);
                    }
                    node = prevNode;
                    prevNode = "";
                    tableShowContent(node, false);
                } else {
                    setAlertStage("Ошибка доступа", null,
                            "Недостаточно прав для выполнения действия", INFO, null);

                }
                break;
        }

    }

    private boolean getBoolean(String isSelected) {
        if (isSelected != null && isSelected.equals("t")) {
            return true;
        } else {
            return false;
        }
    }

    public void actionMenuItemPressed(ActionEvent actionEvent) {

        Object source = actionEvent.getSource();
        if (!(source instanceof MenuItem)) {
            return;
        }

        MenuItem clickedMenuItem = (MenuItem) source;

        switch (clickedMenuItem.getId()) {
            case "editCalendar":
                setCalendarStage();
                break;
            case "editAccess":
                setAccessStage();
                break;
            case "menuClose":
                System.exit(0);
                break;
            case "createProject":
                setProjectStage("Добавить");
                break;
            case "createTask":
                setTaskStage("Добавить");
                break;
            case "menuPeriodReport":
                setPeriodReportStage("Добавить");
                break;
            case "reportResource":
                setResourceReportStage("Добавить");
                break;
            case "reportEff":
                effectivityReportDetail();
                break;
            case "reportAsupd1c":
                importOneCReportDetail();
                break;
            case "createCustomer":
                setCustomerStage("Добавить заказчика");
                break;
            case "createSite":
                setSiteStage("Добавить площадку");
                break;
            case "createEmployee":
                setUserStage("Добавить сотрудника", "", "create");
                break;
            case "createContract":
                setContractStage("Добавить контракт");
                break;
            case "createRequest":
                setRequestStage("Добавить заявку");
                break;
            case "createTechAct":
                setTechActStage("Добавить ТехАкт");
                break;
            case "menuAccess":
                setAccessToolStage();
                break;
            case "menuChangePass":
                setPassChangeStage("Изменить пароль");
                break;
        }
    }

    public void actionMenuAbout(ActionEvent actionEvent) {
        setAlertStage("О программе", "АСУ ПД, 2018-" + yearsRangeRepository.findAll().get(0).getYear() + " г.", version, INFO, null);
    }

    public void actionMenuWhatsNew(ActionEvent actionEvent) {
        OpenFile.openFile("whatsNew");
    }

    public void actionMenuHelp(ActionEvent actionEvent) {
        OpenFile.openFile("help");

    }

    private void setPeriodReportStage(String title) {
        fxWeaver.loadController(PeriodReportController.class).show(history, backCount, title);
    }

    private void setResourceReportStage(String title) {
        fxWeaver.loadController(ResourceReportController.class).show(history, backCount, title);
    }

    private void setSheetStage() {
        fxWeaver.loadController(SheetController.class).show(history, backCount, "", prevNode, workId);
        updateTableView();
    }


    private void setTimeSheetStage() {
        List<String> allControllers = controllerRegistry.getControllers();
        if (allControllers.isEmpty() || !allControllers.contains(dataView.getSelectionModel().getSelectedItem().getUser_id_number())) {
            fxWeaver.loadController(TimeSheetController.class).show(history, backCount, "Табель учета рабочего времени", dataView.getSelectionModel().getSelectedItem().getUser_id_number() + ", " + dataView.getSelectionModel().getSelectedItem().getUser_fullname() + ", " +
                    dataView.getSelectionModel().getSelectedItem().getUser_role_name(), date, allControllers);
        }
    }

    private void setExecutorStage() {
        fxWeaver.loadController(ExecutorController.class).show(history, backCount, "Исполнители", workNumberArray);
    }

    private void setCustomerStage(String title) {
        fxWeaver.loadController(CustomerController.class).show(history, backCount, title, exemp);
    }

    private void setCalendarStage() {
        fxWeaver.loadController(CalendarController.class).show(history, backCount);
        date.set(Calendar.YEAR, Integer.parseInt(yearsRangeRepository.findAll().get(0).getYear()));
        current.set(Calendar.YEAR, Integer.parseInt(yearsRangeRepository.findAll().get(0).getYear()));
    }

   /* private void setFixedTableStage() {
        fxWeaver.loadController(FixedTableController.class).show();
    }*/

    private void setAccessStage() {
        fxWeaver.loadController(AccessController.class).show(history, backCount, "", "");
    }

    private void effectivityReportDetail() {
        fxWeaver.loadController(EffectivityReportController.class).show(history, backCount, "Отчет по эффективности");
    }

    private void importOneCReportDetail() {
        fxWeaver.loadController(OneCReportController.class).show(history, backCount, "Отчёт табелей АСУ ПД vs 1С");
    }

    private void setSiteStage(String title) {
        fxWeaver.loadController(SiteController.class).show(history, backCount, title, exemp);
        // updateTableView();
    }

    private void setUserStage(String title, String idNumber, String type) {
        fxWeaver.loadController(UserController.class).show(history, backCount, title, idNumber, type);
        //updateTableView();
    }

    private void setTaskStage(String title) {
        fxWeaver.loadController(TaskController.class).show(history, backCount, title, exemp);
        updateTableView();
    }

    private void setTaskPlanStage(String title) {
        fxWeaver.loadController(TaskPlanController.class).show(history, backCount, title, workNumber);
        //clearSelectedItemAndUpdateView();
    }

    private void setProjectStage(String title) {
        fxWeaver.loadController(ProjectController.class).show(history, backCount, title, exemp);
    }

    private void setContractStage(String title) {
        fxWeaver.loadController(ContractController.class).show(history, backCount, title, exemp);
    }

    private void setRequestStage(String title) {
        fxWeaver.loadController(RequestController.class).show(history, backCount, title, exemp);
    }

    private void setTechActStage(String title) {
        fxWeaver.loadController(TechActController.class).show(history, backCount, title, exemp);
    }

    private void setProjectAccessStage() {
        fxWeaver.loadController(ProjectAccessController.class).show(history, backCount, "Доступ к проекту", exemp);

    }

    private void setUserAccessStage() {
        fxWeaver.loadController(UserAccessController.class).show(history, backCount, "Подчиненность сотрудников", exemp);

    }

    private void setAccessToolStage() {
        fxWeaver.loadController(AccessToolController.class).show(history, backCount, "Изменить права доступа");
    }

    private void setRequestLinkStage() {
        fxWeaver.loadController(RequestLinkController.class).show(history, backCount, "Привязка задач", exemp);
        //  clearSelectedItemAndUpdateView();
    }

    private void setTechActLinkStage() {
        fxWeaver.loadController(TechActLinkController.class).show(history, backCount, "Привязка задач", "", exemp);
        //  clearSelectedItemAndUpdateView();
    }

    private void setPassChangeStage(String title) {
        fxWeaver.loadController(PassChangeController.class).show(history, backCount, title);
    }

    private void setRequestViewStage() {
        fxWeaver.loadController(RequestViewController.class).show(history, backCount, "Перспектива 'Заявка'", exemp);
        //  clearSelectedItemAndUpdateView();
    }

    private void setTaskViewStage() {
        fxWeaver.loadController(TaskViewController.class).show(history, backCount, "Перспектива 'Задача'", workNumber);
        //   clearSelectedItemAndUpdateView();
    }

    private void setUserViewStage() {
        fxWeaver.loadController(UserViewController.class).show(history, backCount, "Перспектива 'Сотрудник'", exemp);
        //  clearSelectedItemAndUpdateView();
    }

    private void clearSelectedItemAndUpdateView() {
        int rowIndex = dataView.getSelectionModel().getSelectedIndex();
        System.out.println("rowIndex: " + rowIndex);
        if (rowIndex >= 0) {
            updateTableView();
            dataView.getSelectionModel().clearAndSelect(rowIndex);
        }


    }

    private void updateTableView() {
        prevNode = "";
        tableShowContent(treeView.getSelectionModel().getSelectedItem().getValue(), false);

        if (treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("Сотрудники")) {
            if (!siteFilterBox.getCheckModel().isEmpty() || !roleFilterBox.getCheckModel().isEmpty() || !stateFilterBox.getCheckModel().isEmpty()) {
                actionFilter();
            } else if (!fldSearch.getText().equalsIgnoreCase("")) {
                actionSearch();
            }
        } else if (treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("Мои задачи") ||
                treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("В работе") ||
                treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("Выполнено") ||
                treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("Проверено") ||
                treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("Утверждено") ||
                treeView.getSelectionModel().getSelectedItem().getValue().equalsIgnoreCase("В ожидании")) {

            if (!customerFilterBox.getCheckModel().isEmpty() || !contractFilterBox.getCheckModel().isEmpty() || !projectFilterBox.getCheckModel().isEmpty() || !techActFilterBox.getCheckModel().isEmpty()) {
                actionFilter();
            } else if (!fldSearch.getText().equalsIgnoreCase("")) {
                actionSearch();
            }
        }
    }

    private void tableShowContent(String nodeName, boolean isNewRequest) {
        if (nodeName != prevNode || isNewRequest) {

            if (!nodeName.equals(who)) {
                prevNode = nodeName;

                /*dataView.getContextMenu().hide();*/

                if (nodeName.equalsIgnoreCase(root)) {
                    sql = "";
                }
                if (nodeName.equals("Табель") && inDetails.isSelected()) {
                    holidays.clear();
                    workdays.clear();
                    resultSet = getCalendarData();

                    for (CalendarEntity c :
                            resultSet) {
                        String type = c.getType();
                        int d = c.getDay();
                        if (type.equals("holiday")) {
                            holidays.add(d);
                        } else {
                            workdays.add(d);
                        }
                    }
                    for (CalendarEntity c :
                            resultSet) {
                        String type = c.getType();
                        int d = c.getDay();
                        if (type.equals("holiday")) {
                            holidays.add(d);
                        } else {
                            workdays.add(d);
                        }
                    }

                }
                switch (nodeName) {
                    case "Менеджмент":
                        sql = "";
                        break;
                    case "Мои проекты":
                        if (role.equalsIgnoreCase("ауп") || role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("super_user")) {
                            sql = "SELECT p.project_id, cr.customer_name, c.contract_number, p.project_name FROM public.project p " +
                                    "join public.contract_project cp on cp.project_id = p.project_id " +
                                    "join public.contract c on c.contract_id = cp.contract_id " +
                                    "join public.customer cr on cr.customer_id = p.customer_id " +
                                    "ORDER BY cr.customer_name, c.contract_number, p.project_name";
                            /* "select * from projects_super_user";*/
                        } else if (role.equalsIgnoreCase("Менеджер проекта")) {
                            sql = "SELECT p.project_id, cr.customer_name, c.contract_number, p.project_name FROM public.project p " +
                                    "join public.contract_project cp on cp.project_id = p.project_id " +
                                    "join public.contract c on c.contract_id = cp.contract_id " +
                                    "join public.customer cr on cr.customer_id = p.customer_id " +
                                    "join public.project_manager pm on pm.project_id = p.project_id " +
                                    "join public.user u on u.user_id = pm.user_id " +
                                    "WHERE u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                    "ORDER BY cr.customer_name, c.contract_number, p.project_name";
                        } else {
                            sql = "SELECT p.project_id, cr.customer_name, c.contract_number, p.project_name FROM public.project p " +
                                    "join public.contract_project cp on cp.project_id = p.project_id " +
                                    "join public.contract c on c.contract_id = cp.contract_id " +
                                    "join public.customer cr on cr.customer_id = p.customer_id " +
                                    "join public.project_manager pm on pm.project_id = p.project_id " +
                                    "join public.user u on u.user_id = pm.user_id " +
                                    "WHERE u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                    "ORDER BY cr.customer_name, c.contract_number, p.project_name";
                        }
                        break;
                    case "Мои задачи":
                        //sql = "мои задачи";
                        // tasksStatus = "";
                        if (role.equalsIgnoreCase("ауп") || role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("super_user")) {
                            sql =
                                    "SELECT t.task_id, cr.customer_name, c.contract_number, p.project_name, " +
                                            "r.request_number, ta.tech_act_number, t.task_number, t.task_name, " +
                                            "t.task_income_date, sum(dw.daily_intensity) as intensity, " +
                                            "(CASE WHEN t.task_out = false THEN 0 " +
                                            "ELSE t.task_pa_intensity " +
                                            "END) outsource, " +
                                            "min(dw.daily_work_date) as start_date, max(dw.daily_work_date) as end_date, t.task_pa_intensity, " +
                                            "t.task_tz_intensity, " +
                                            "tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, " +
                                            "s.status_name, t.has_ind_plan " +
                                            "FROM public.task t " +
                                            "join public.project p on p.project_id = t.project_id " +
                                            "left join public.request r on r.request_id = t.request_id " +
                                            "join public.customer cr on cr.customer_id = p.customer_id " +
                                            "join public.contract_project cp on cp.project_id = p.project_id " +
                                            "join public.contract c on c.contract_id = cp.contract_id " +
                                            "left join public.stage st on st.task_id  = t.task_id " +
                                            "left join public.stage_daily sd on sd.stage_id = st.stage_id " +
                                            "left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id " +
                                            "join public.status s on s.status_id = t.status_id " +
                                            "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                                            "left join public.tech_act ta on ta.tech_act_id = t.tech_act_id " +
                                            "GROUP BY t.task_id, cr.customer_name, c.contract_number, p.project_name, " +
                                            "r.request_number, ta.tech_act_number, t.task_number, t.task_name, " +
                                            "t.task_income_date, t.task_pa_intensity, t.task_tz_intensity, " +
                                            "tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, " +
                                            "s.status_name, t.has_ind_plan " +
                                            "ORDER BY cr.customer_name, c.contract_number, p.project_name, t.task_number";
                        } else if (role.equalsIgnoreCase("Менеджер проекта")) {
                            sql =
                                    "SELECT t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, " +
                                            "sum(dw.daily_intensity) as intensity, " +
                                            "(CASE WHEN t.task_out = false THEN 0 " +
                                            "ELSE t.task_pa_intensity " +
                                            "END) outsource, " +
                                            "min(dw.daily_work_date) as start_date, max(dw.daily_work_date) as end_date, t.task_pa_intensity, " +
                                            "t.task_tz_intensity, " +
                                            "tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, " +
                                            "s.status_name, t.has_ind_plan FROM public.task t " +
                                            "join public.project p on p.project_id = t.project_id " +
                                            "left join public.request r on r.request_id = t.request_id " +
                                            "join public.customer cr on cr.customer_id = p.customer_id " +
                                            "join public.contract_project cp on cp.project_id = p.project_id " +
                                            "join public.contract c on c.contract_id = cp.contract_id " +
                                            "join public.status s on s.status_id = t.status_id " +
                                            "left join public.stage st on st.task_id  = t.task_id " +
                                            "left join public.stage_daily sd on sd.stage_id = st.stage_id " +
                                            "left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id " +
                                            "left join public.project_manager pm on pm.project_id = p.project_id " +
                                            "left join public.user u on u.user_id = pm.user_id " +
                                            "left join public.task_executor te on te.task_id = t.task_id " +
                                            "left join public.user ute on ute.user_id = te.user_id " +
                                            "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                                            "left join public.tech_act ta on ta.tech_act_id = t.tech_act_id " +
                                            "WHERE u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                                            "') OR ute.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                                            "') OR ute.user_id IN (SELECT us_su.user_sub_id FROM public.user_subordination us_su " +
                                            "join public.user usr on usr.user_id = us_su.user_id WHERE usr.user_fullname = '" + who + "') " +
                                            "OR t.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                                            "join public.user usr on usr.user_id = us.user_id WHERE user_fullname = '" + who + "') " +
                                            "GROUP BY t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, t.task_pa_intensity, " +
                                            "t.task_tz_intensity, tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, s.status_name " +
                                            "ORDER BY cr.customer_name, c.contract_number, p.project_name, t.task_number";
                        } else {
                            sql =
                                    "SELECT t.task_id, cr.customer_name, ta.tech_act_number, t.task_number, t.task_name, " +
                                            "sum(dw.daily_intensity) as intensity, " +
                                            "(CASE WHEN t.task_out = false THEN 0 " +
                                            "ELSE t.task_pa_intensity " +
                                            "END) outsource, " +
                                            "min(dw.daily_work_date) as start_date, " +
                                            "max(dw.daily_work_date) as end_date, t.task_pa_intensity, " +
                                            "tu.task_uom_name, " +
                                            "t.task_unit_plan, t.task_unit_fact, t.task_income_date, " +
                                            "s.status_name, t.has_ind_plan FROM public.task t " +
                                            "join public.project p on p.project_id = t.project_id " +
                                            "left join public.request r on r.request_id = t.request_id " +
                                            "join public.customer cr on cr.customer_id = p.customer_id " +
                                            "join public.contract_project cp on cp.project_id = p.project_id " +
                                            "join public.contract c on c.contract_id = cp.contract_id " +
                                            "join public.status s on s.status_id = t.status_id " +
                                            "left join public.stage st on st.task_id  = t.task_id " +
                                            "left join public.stage_daily sd on sd.stage_id = st.stage_id " +
                                            "left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id " +
                                            "left join public.task_executor te on te.task_id = t.task_id " +
                                            "left join public.user u on u.user_id = te.user_id " +
                                            "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                                            "left join public.tech_act ta on ta.tech_act_id = t.tech_act_id " +
                                            "WHERE t.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                            "OR u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                            "OR u.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                                            "join public.user usr on usr.user_id = us.user_id WHERE user_fullname = '" + who + "') " +
                                            "OR t.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                                            "join public.user usr on usr.user_id = us.user_id WHERE user_fullname = '" + who + "') " +
                                            "GROUP BY t.task_id, cr.customer_name, ta.tech_act_number, t.task_number, t.task_name, " +
                                            "t.task_pa_intensity, tu.task_uom_name, t.task_unit_plan, t.task_income_date, " +
                                            "s.status_name, t.has_ind_plan " +
                                            "ORDER BY cr.customer_name, t.task_number";
                        }
                        break;
                    case "В работе":
                        worksGen("в работе");
                        break;
                    case "Выполнено":
                        worksGen("выполнено");
                        break;
                    case "Проверено":
                        worksGen("проверено");
                        break;
                    case "Утверждено":
                        worksGen("утверждено");
                        break;
                    case "В ожидании":
                        worksGen("в ожидании");
                        break;
                    case "Заказчики":
                        sql = "SELECT * FROM public.customer ORDER BY customer_name";
                        break;
                    case "Площадки":
                        sql = "SELECT * FROM public.site ORDER BY site_id";
                        break;
                    case "Контракты":
                        if (role.equalsIgnoreCase("Super_user") || role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("АУП")) {
                            sql = "SELECT ct.contract_id, cr.customer_name, ct.contract_number, ct.contract_name FROM public.contract ct " +
                                    "join public.customer cr on cr.customer_id = ct.customer_id " +
                                    "ORDER BY cr.customer_name, ct.contract_number";
                        } else if (role.equalsIgnoreCase("Менеджер проекта")) {
                            sql = "SELECT ct.contract_id, cr.customer_name, ct.contract_number, ct.contract_name FROM public.contract ct " +
                                    "join public.customer cr on cr.customer_id = ct.customer_id " +
                                    "join public.contract_project cp on cp.contract_id = ct.contract_id " +
                                    "join public.project p on p.project_id = cp.project_id " +
                                    "join public.project_manager pm on pm.project_id = p.project_id " +
                                    "join public.user u on u.user_id = pm.user_id " +
                                    "WHERE u.user_fullname = '" + who + "' " +
                                    "GROUP BY ct.contract_id, cr.customer_name, ct.contract_number, ct.contract_name " +
                                    "ORDER BY cr.customer_name, ct.contract_number";
                        } else {
                            sql = "SELECT ct.contract_id, cr.customer_name, ct.contract_number, ct.contract_name FROM public.contract ct " +
                                    "join public.customer cr on cr.customer_id = ct.customer_id " +
                                    "ORDER BY cr.customer_name, ct.contract_number";
                        }
                        break;
                    case "Заявки":
                        if (role.equalsIgnoreCase("Super_user") || role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("АУП")) {
                            sql = "SELECT r.request_id, cr.customer_name, ct.contract_number, r.request_number, r.request_description, " +
                                    "(CASE WHEN min(s.status_hierarchy) = 1 THEN 'в ожидании' " +
                                    "WHEN min(s.status_hierarchy) = 2 THEN 'в работе' " +
                                    "WHEN min(s.status_hierarchy) = 3 THEN 'выполнено' " +
                                    "WHEN min(s.status_hierarchy) = 4 THEN 'проверено' " +
                                    "WHEN min(s.status_hierarchy) = 5 THEN 'утверждено' " +
                                    "ELSE 'задачи не назначены' " +
                                    "END) task_state, " +
                                    "(CASE WHEN ra.mp_create = 'true' THEN 'Создано' " +
                                    "ELSE '-' " +
                                    "END) МП, " +
                                    "(CASE WHEN ra.aup_approve = 'true' THEN 'Согласовано' " +
                                    "ELSE '-' " +
                                    "END) АУП, " +
                                    "(CASE WHEN ra.customer_approve = 'true' THEN 'Утверждено' " +
                                    "ELSE '-' " +
                                    "END) Заказчик " +
                                    "FROM public.request r " +
                                    "join public.contract ct on ct.contract_id = r.contract_id " +
                                    "join public.customer cr on cr.customer_id = ct.customer_id " +
                                    "left join public.task t on t.request_id = r.request_id " +
                                    "left join public.status s on s.status_id = t.status_id " +
                                    "left join public.request_approve ra on ra.request_id = r.request_id " +
                                    "left join public.request_view rv on t.task_number = rv.task_number " +
                                    "GROUP BY r.request_id, cr.customer_name, ct.contract_number, r.request_number, ra.mp_create, ra.aup_approve, ra.customer_approve " +
                                    "ORDER BY cr.customer_name, ct.contract_number, r.request_number";
                        } else if (role.equalsIgnoreCase("Менеджер проекта")) {
                            sql = "SELECT r.request_id, cr.customer_name, ct.contract_number, r.request_number, r.request_description, " +
                                    "(CASE WHEN min(s.status_hierarchy) = 1 THEN 'в ожидании' " +
                                    "WHEN min(s.status_hierarchy) = 2 THEN 'в работе' " +
                                    "WHEN min(s.status_hierarchy) = 3 THEN 'выполнено' " +
                                    "WHEN min(s.status_hierarchy) = 4 THEN 'проверено' " +
                                    "WHEN min(s.status_hierarchy) = 5 THEN 'утверждено' " +
                                    "ELSE 'задачи не назначены' " +
                                    "END) task_state, " +
                                    "(CASE WHEN ra.mp_create = 'true' THEN 'Создано' " +
                                    "ELSE '-' " +
                                    "END) МП, " +
                                    "(CASE WHEN ra.aup_approve = 'true' THEN 'Согласовано' " +
                                    "ELSE '-' " +
                                    "END) АУП, " +
                                    "(CASE WHEN ra.customer_approve = 'true' THEN 'Утверждено' " +
                                    "ELSE '-' " +
                                    "END) Заказчик " +
                                    "FROM public.request r " +
                                    "join public.contract ct on ct.contract_id = r.contract_id " +
                                    "join public.customer cr on cr.customer_id = ct.customer_id " +
                                    "left join public.task t on t.request_id = r.request_id " +
                                    "left join public.status s on s.status_id = t.status_id " +
                                    "left join public.request_approve ra on ra.request_id = r.request_id " +
                                    "join public.contract_project cp on cp.contract_id = ct.contract_id " +
                                    "join public.project p on p.project_id = cp.project_id " +
                                    "join public.project_manager pm on pm.project_id = p.project_id " +
                                    "join public.user u on u.user_id = pm.user_id " +
                                    "WHERE u.user_fullname = '" + who + "' " +
                                    "GROUP BY r.request_id, cr.customer_name, ct.contract_number, r.request_number, r.request_description, ra.mp_create, ra.aup_approve, ra.customer_approve " +
                                    "ORDER BY cr.customer_name, ct.contract_number, r.request_number";
                        } else {
                            sql = "SELECT r.request_id, cr.customer_name, ct.contract_number, r.request_number, r.request_description, " +
                                    "(CASE WHEN min(s.status_hierarchy) = 1 THEN 'в ожидании' " +
                                    "WHEN min(s.status_hierarchy) = 2 THEN 'в работе' " +
                                    "WHEN min(s.status_hierarchy) = 3 THEN 'выполнено' " +
                                    "WHEN min(s.status_hierarchy) = 4 THEN 'проверено' " +
                                    "WHEN min(s.status_hierarchy) = 5 THEN 'утверждено' " +
                                    "ELSE 'задачи не назначены' " +
                                    "END) task_state, " +
                                    "(CASE WHEN ra.mp_create = 'true' THEN 'Создано' " +
                                    "ELSE '-' " +
                                    "END) МП, " +
                                    "(CASE WHEN ra.aup_approve = 'true' THEN 'Согласовано' " +
                                    "ELSE '-' " +
                                    "END) АУП, " +
                                    "(CASE WHEN ra.customer_approve = 'true' THEN 'Утверждено' " +
                                    "ELSE '-' " +
                                    "END) Заказчик " +
                                    "FROM public.request r " +
                                    "join public.contract ct on ct.contract_id = r.contract_id " +
                                    "join public.customer cr on cr.customer_id = ct.customer_id " +
                                    "left join public.task t on t.request_id = r.request_id " +
                                    "left join public.status s on s.status_id = t.status_id " +
                                    "left join public.request_approve ra on ra.request_id = r.request_id " +
                                    "join public.contract_project cp on cp.contract_id = ct.contract_id " +
                                    "join public.project p on p.project_id = cp.project_id " +
                                    "join public.project_manager pm on pm.project_id = p.project_id " +
                                    "join public.user u on u.user_id = pm.user_id " +
                                    "WHERE u.user_fullname = '" + who + "' " +
                                    "GROUP BY r.request_id, cr.customer_name, ct.contract_number, r.request_number, r.request_description, ra.mp_create, ra.aup_approve, ra.customer_approve " +
                                    "ORDER BY cr.customer_name, ct.contract_number, r.request_number";
                        }
                        break;

                    case "ТехАкты":
                        sql = "SELECT ta.tech_act_id, cr.customer_name, ct.contract_number, r.request_number, ta.tech_act_number,  ta.tech_act_description, ta.period_start,\n" +
                                "ta.period_end, s.status_name, ta.approved, ta.intensity, ta.intensity_tz\n" +
                                "FROM public.tech_act ta\n" +
                                "left join public.request r on ta.parent_request_id = r.request_id\n" +
                                "left join public.task t on t.request_id = r.request_id\n" +
                                "left join public.status s on s.status_id = ta.status_id\n" +
                                "left join public.contract ct on ct.contract_id = ta.parent_contract_id\n" +
                                "left join public.customer cr on cr.customer_id = ct.customer_id\n" +
                                "GROUP BY ta.tech_act_id, cr.customer_name, ct.contract_number, r.request_number , ta.tech_act_number, ta.tech_act_description, ta.period_start,\n" +
                                "ta.period_end, s.status_name, ta.approved, ta.intensity, ta.intensity_tz\n" +
                                "ORDER BY cr.customer_name, ct.contract_number, r.request_number, ta.tech_act_number";

                        break;
                    case "Компания":
                        sql = "";
                        break;
                    case "Сотрудники":
                        if (role.equalsIgnoreCase("Super_user") || role.equalsIgnoreCase("Admin")) {
                            sql =
                                    "SELECT u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, s.site_name, ur.user_role_name, ua.user_activity_name FROM public.user u " +
                                            "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                            "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                            "left join public.site s on s.site_id = u.site_id " +
                                            "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                            "WHERE u.user_fullname != 'super_user' " +
                                            "ORDER BY u.user_fullname";
                        } else if (role.equalsIgnoreCase("АУП")) {
                            sql =
                                    "SELECT u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, s.site_name, ur.user_role_name, ua.user_activity_name FROM public.user u " +
                                            "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                            "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                            "left join public.site s on s.site_id = u.site_id " +
                                            "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                            "WHERE u.user_fullname != 'super_user' AND ua.user_activity_id != 2 " +
                                            "ORDER BY u.user_fullname";
                        } else if (role.equalsIgnoreCase("Менеджер проекта")) {
                            sql =
                                    "SELECT u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, s.site_name, ur.user_role_name, ua.user_activity_name " +
                                            "FROM public.user u " +
                                            "left join public.user_subordination us on us.user_sub_id = u.user_id " +
                                            "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                            "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                            "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                            "left join public.site s on s.site_id = u.site_id " +
                                            "WHERE (us.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                                            "') OR u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "')) " +
                                            "GROUP BY u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, ur.user_role_name, s.site_name, ua.user_activity_name " +
                                            "ORDER BY u.user_fullname";
                        } else if (role.equalsIgnoreCase("Начальник отдела") || role.equalsIgnoreCase("Ведущий специалист") || role.equalsIgnoreCase("Сотрудник")) {
                            sql =
                                    "SELECT u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, s.site_name, ur.user_role_name, ua.user_activity_name FROM public.user u " +
                                            "left join public.user_subordination us on us.user_sub_id = u.user_id " +
                                            "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                            "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                            "left join public.site s on s.site_id = u.site_id " +
                                            "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                            "WHERE us.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                                            "') OR u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                            "GROUP BY u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, ur.user_role_name, s.site_name, ua.user_activity_name " +
                                            "ORDER BY u.user_fullname";
                        } else {
                            sql =
                                    "SELECT u.user_id_number, u.user_fullname, u.user_tel, u.user_adress, u.user_email, s.site_name, ur.user_role_name, ua.user_activity_name FROM public.user u " +
                                            "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                            "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                            "left join public.site s on s.site_id = u.site_id " +
                                            "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                            "WHERE u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                            "ORDER BY u.user_fullname";
                        }
                        break;
                    case "Табель":
                        if (role.equalsIgnoreCase("Super_user") || role.equalsIgnoreCase("Admin")) {
                            if (!inDetails.isSelected()) {
                                sql = "SELECT u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name FROM public.user u " +
                                        "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                        "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                        "left join public.site s on s.site_id = u.site_id " +
                                        "WHERE user_fullname != 'super_user' " +
                                        "ORDER BY user_fullname";
                            } else {
                                /*sql = "SELECT user_id_number, user_fullname, site_name, user_role_name, percentage, \"Итого\", \"В\", \"НО\", \"МП\",\n" +
                                        "             day1, day2, day3, day4, day5, day6, day7, day8, day9, day10, day11, day12, day13, day14,\n" + "             day15, day16, day17, day18, day19, day20, day21, day22, day23, day24, day25, day26, day27, day28, day29,\n" +
                                        "             day30, day31 FROM my_timesheet_detailed_super_user " +
                                        "WHERE daily_work_date = '" + sdf2.format(date.getTime()) + "'";*/
                                sql = "SELECT * FROM crosstab(" +
                                        "'SELECT u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, ''percentage'', ''Итого'', ''В'',''НО'',''МП'',dw.day_num, sum(dw.daily_intensity) " +
                                        "FROM " +
                                        "public.user u " +
                                        "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                        "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                        "left join public.site s on s.site_id = u.site_id " +
                                        "left join (select * from public.daily_work " +
                                        "where to_char(daily_work_date,''yyyy-MM'') = ''" + sdf2.format(date.getTime()) + "'') " +
                                        "as dw on u.user_id = dw.user_id " +
                                        "where u.user_id_number  != ''1'' " +
                                        "GROUP BY u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, dw.daily_work_date, dw.day_num " +
                                        "ORDER BY u.user_fullname, dw.daily_work_date', " +
                                        "'SELECT d from generate_series(1,31) d') " +
                                        "AS (user_id_number text, user_fullname text, site_name text, user_role_name text, percentage text,  Итого text, В text, НО text, МП text," +
                                        "day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                                        "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                                        "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                                        "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                                        "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                                        "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)";
                            }
                        } else if (role.equalsIgnoreCase("АУП")) {
                            if (!inDetails.isSelected()) {
                                sql = "SELECT u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name FROM public.user u " +
                                        "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                        "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                        "left join public.site s on s.site_id = u.site_id " +
                                        "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                        "WHERE user_fullname != 'super_user' AND ua.user_activity_id != 2 " +
                                        "ORDER BY user_fullname";
                            } else {
                                sql = "SELECT * FROM crosstab(" +
                                        "'SELECT u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, ''percentage'', ''Итого'', ''В'',''НО'',''МП'',dw.day_num, sum(dw.daily_intensity) FROM " +
                                        "public.user u " +
                                        "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                        "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                        "left join public.site s on s.site_id = u.site_id " +
                                        "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                        "left join (select * from public.daily_work " +
                                        "where to_char(daily_work_date,''yyyy-MM'') = ''" + sdf2.format(date.getTime()) + "'') " +
                                        "as dw on u.user_id = dw.user_id " +
                                        "where ua.user_activity_id != 2 " +
                                        "and u.user_id_number != ''1'' " +
                                        "GROUP BY u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, dw.daily_work_date, dw.day_num " +
                                        "ORDER BY u.user_fullname, dw.daily_work_date', " +
                                        "'SELECT d from generate_series(1,31) d') " +
                                        "AS (user_id_number text, user_fullname text, site_name text, user_role_name text, percentage text,  Итого text, В text, НО text, МП text," +
                                        "day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                                        "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                                        "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                                        "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                                        "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                                        "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)";
                            }
                        } else if (role.equalsIgnoreCase("Сотрудник")) {
                            if (!inDetails.isSelected()) {
                                sql = "SELECT u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name FROM public.user u " +
                                        "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                        "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                        "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                        "left join public.site s on s.site_id = u.site_id " +
                                        "WHERE u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                                        "ORDER BY u.user_fullname";
                            } else {
                                sql =
                                        "SELECT * FROM crosstab('select u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, ''percentage'', " +
                                                "''Итого'', ''В'',''НО'',''МП'',dw.day_num, sum(dw.daily_intensity) FROM public.user u" +
                                                " left join public.user_activity ua on ua.user_activity_id = u.user_activity_id" +
                                                " join public.user_info ui on ui.user_info_id = u.user_info_id" +
                                                " join public.user_role ur on ur.user_role_id = ui.user_role_id" +
                                                " left join public.site s on s.site_id = u.site_id" +
                                                " left join (select * from public.daily_work" +
                                                " where to_char(daily_work_date,''yyyy-MM'') = ''" + sdf2.format(date.getTime()) + "'')" +
                                                " as dw on u.user_id = dw.user_id" +
                                                " WHERE u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = ''" + who + "'')" +
                                                " AND (ua.user_activity_name != ''Уволен'' OR ua.user_activity_name IS NULL)" +
                                                " GROUP BY u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, dw.day_num, ur.user_role_name" +
                                                " ORDER BY u.user_fullname'," +
                                                "'SELECT d from generate_series(1,31) d')" +
                                                " AS (user_id_number text, user_fullname text, site_name text, user_role_name text, percentage text,Итого text, В text, НО text, МП text," +
                                                " day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric," +
                                                " day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric," +
                                                " day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric," +
                                                " day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric," +
                                                " day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric," +
                                                " day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)";
                            }
                        } else {
                            if (!inDetails.isSelected()) {
                                sql = "SELECT u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name FROM public.user u " +
                                        "left join public.user_subordination us on us.user_sub_id = u.user_id " +
                                        "left join public.user_activity ua on ua.user_activity_id = u.user_activity_id " +
                                        "join public.user_info ui on ui.user_info_id = u.user_info_id " +
                                        "join public.user_role ur on ur.user_role_id = ui.user_role_id " +
                                        "left join public.site s on s.site_id = u.site_id " +
                                        "WHERE (us.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                                        "') OR u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                                        "')) AND (ua.user_activity_name != 'Уволен' OR ua.user_activity_name IS NULL) " +
                                        "GROUP BY u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name " +
                                        "ORDER BY u.user_fullname";
                            } else {
                                sql =
                                        "SELECT * FROM crosstab('select u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, ''percentage'', " +
                                                "''Итого'', ''В'',''НО'',''МП'',dw.day_num, sum(dw.daily_intensity) FROM public.user u" +
                                                " left join public.user_subordination us on us.user_sub_id = u.user_id" +
                                                " left join public.user_activity ua on ua.user_activity_id = u.user_activity_id" +
                                                " join public.user_info ui on ui.user_info_id = u.user_info_id" +
                                                " join public.user_role ur on ur.user_role_id = ui.user_role_id" +
                                                " left join public.site s on s.site_id = u.site_id " +
                                                " left join (select * from public.daily_work" +
                                                " where to_char(daily_work_date,''yyyy-MM'') = ''" + sdf2.format(date.getTime()) + "'')" +
                                                " as dw on u.user_id = dw.user_id" +
                                                " WHERE us.user_id = (SELECT user_id FROM public.user WHERE user_fullname = ''" + who + "'')" +
                                                " AND (ua.user_activity_name != ''Уволен'' OR ua.user_activity_name IS NULL)" +
                                                " GROUP BY u.user_id_number, u.user_fullname, s.site_name, ur.user_role_name, dw.day_num, ur.user_role_name" +
                                                " ORDER BY u.user_fullname'," +
                                                "'SELECT d from generate_series(1,31) d')" +
                                                " AS (user_id_number text, user_fullname text, site_name text, user_role_name text, percentage text,Итого text, В text, НО text, МП text," +
                                                " day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric," +
                                                " day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric," +
                                                " day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric," +
                                                " day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric," +
                                                " day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric," +
                                                " day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)";
                            }
                        }
                        break;
                    case "Справочники":
                        sql = "";
                        break;
                }
                dataView.getItems().clear();
                if (!sql.equals("")) {
                    //   System.out.println(sql);
                    actionFilter();
                } else {
                    dataView.getColumns().clear();

                }
            }
        }
    }

   /* private void worksGen(String status) {
        //tasksStatus = status;
    }*/
    private void worksGen(String status) {
        if (role.equalsIgnoreCase("ауп") || role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("super_user")) {
            sql =
                    "SELECT t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, " +
                            "sum(dw.daily_intensity) as intensity, " +
                            "(CASE WHEN t.task_out = false THEN 0 " +
                            "ELSE t.task_pa_intensity " +
                            "END) outsource, " +
                            "min(dw.daily_work_date) as start_date, max(dw.daily_work_date) as end_date, t.task_pa_intensity, " +
                            "t.task_tz_intensity, tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, " +
                            "s.status_name, t.has_ind_plan FROM public.task t " +
                            "join public.project p on p.project_id = t.project_id " +
                            "left join public.request r on r.request_id = t.request_id " +
                            "join public.customer cr on cr.customer_id = p.customer_id " +
                            "join public.contract_project cp on cp.project_id = p.project_id " +
                            "join public.contract c on c.contract_id = cp.contract_id " +
                            "join public.status s on s.status_id = t.status_id " +
                            "left join public.stage stg on stg.task_id  = t.task_id " +
                            "left join public.stage_daily sd on sd.stage_id = stg.stage_id " +
                            "left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id " +
                            "join public.status_type st on st.status_type_id = s.status_type " +
                            "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                            "left join public.tech_act ta on ta.tech_act_id = t.tech_act_id " +
                            "WHERE s.status_name = '" + status + "' " +
                            "GROUP BY t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, t.task_pa_intensity, " +
                            "t.task_tz_intensity, tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, " +
                            "s.status_name, t.has_ind_plan " +
                            "ORDER BY cr.customer_name, c.contract_number, p.project_name, t.task_number";
        } else if (role.equalsIgnoreCase("Менеджер проекта")) {
            sql =
                    "SELECT t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, " +
                            "sum(dw.daily_intensity) as intensity, " +
                            "(CASE WHEN t.task_out = false THEN 0 " +
                            "ELSE t.task_pa_intensity " +
                            "END) outsource, " +
                            "min(dw.daily_work_date) as start_date, max(dw.daily_work_date) as end_date, t.task_pa_intensity, " +
                            "t.task_tz_intensity, tu.task_uom_name, " +
                            "t.task_unit_plan, t.task_unit_fact, t.task_out, s.status_name, t.has_ind_plan FROM public.task t " +
                            "join public.project p on p.project_id = t.project_id " +
                            "left join public.request r on r.request_id = t.request_id " +
                            "join public.customer cr on cr.customer_id = p.customer_id " +
                            "join public.contract_project cp on cp.project_id = p.project_id " +
                            "join public.contract c on c.contract_id = cp.contract_id " +
                            "join public.status s on s.status_id = t.status_id " +
                            "left join public.stage st on st.task_id  = t.task_id " +
                            "left join public.stage_daily sd on sd.stage_id = st.stage_id " +
                            "left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id " +
                            "left join public.project_manager pm on pm.project_id = p.project_id " +
                            "left join public.user u on u.user_id = pm.user_id " +
                            "left join public.task_executor te on te.task_id = t.task_id " +
                            "left join public.user ute on ute.user_id = te.user_id " +
                            "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                            "left join public.tech_act ta on ta.tech_act_id = t.tech_act_id " +
                            "WHERE (u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                            "') OR ute.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who +
                            "') OR ute.user_id IN (SELECT us_su.user_sub_id " +
                            "FROM public.user_subordination us_su " +
                            "join public.user usr on usr.user_id = us_su.user_id WHERE usr.user_fullname = '" + who + "') " +
                            "OR t.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                            "join public.user usr on usr.user_id = us.user_id WHERE user_fullname = '" + who + "')) " +
                            "AND s.status_name = '" + status + "' " +
                            "GROUP BY t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, t.task_pa_intensity, " +
                            "t.task_tz_intensity, tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, s.status_name, t.has_ind_plan " +
                            "ORDER BY cr.customer_name, c.contract_number, p.project_name, t.task_number";
        } else {
            sql =
                    "SELECT t.task_id, cr.customer_name, ta.tech_act_number, t.task_number, t.task_name, " +
                            "sum(dw.daily_intensity) as intensity, " +
                            "(CASE WHEN t.task_out = false THEN 0 " +
                            "ELSE t.task_pa_intensity " +
                            "END) outsource, " +
                            "min(dw.daily_work_date) as start_date, max(dw.daily_work_date) as end_date, t.task_pa_intensity, " +
                            "tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_income_date, " +
                            "s.status_name, t.has_ind_plan FROM public.task t " +
                            "join public.project p on p.project_id = t.project_id " +
                            "left join public.request r on r.request_id = t.request_id " +
                            "join public.customer cr on cr.customer_id = p.customer_id " +
                            "join public.contract_project cp on cp.project_id = p.project_id " +
                            "join public.contract c on c.contract_id = cp.contract_id " +
                            "join public.status s on s.status_id = t.status_id " +
                            "join public.status_type st on st.status_type_id = s.status_type " +
                            "left join public.stage stg on stg.task_id  = t.task_id " +
                            "left join public.stage_daily sd on sd.stage_id = stg.stage_id " +
                            "left join public.daily_work dw on sd.daily_work_id = dw.daily_work_id " +
                            "left join public.task_executor te on te.task_id = t.task_id " +
                            "left join public.user u on u.user_id = te.user_id " +
                            "left join public.task_uom tu on tu.task_uom_id = t.task_uom_id " +
                            "left join public.tech_act ta on ta.tech_act_id = t.tech_act_id " +
                            "WHERE (t.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                            "OR u.user_id = (SELECT user_id FROM public.user WHERE user_fullname = '" + who + "') " +
                            "OR u.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                            "join public.user usr on usr.user_id = us.user_id WHERE user_fullname = '" + who + "') " +
                            "OR t.user_id IN (SELECT us.user_sub_id FROM public.user_subordination us " +
                            "join public.user usr on usr.user_id = us.user_id WHERE user_fullname = '" + who + "')) " +
                            "AND s.status_name = '" + status + "' " +
                            "GROUP BY t.task_id, cr.customer_name, c.contract_number, p.project_name, r.request_number, " +
                            "ta.tech_act_number, t.task_number, t.task_name, t.task_income_date, t.task_pa_intensity, " +
                            "t.task_tz_intensity, tu.task_uom_name, t.task_unit_plan, t.task_unit_fact, t.task_out, s.status_name, t.has_ind_plan " +
                            "ORDER BY cr.customer_name, c.contract_number, p.project_name, t.task_number";
        }
    }
    private void tableGenerator(String sql) {
        dataView.setEditable(true);
        dataView.getSelectionModel().clearSelection();
        dataView.getColumns().clear();
        dataView.setColumnResizePolicy(UNCONSTRAINED_RESIZE_POLICY);
        data.clear();


       /* if (sql.equals("мои задачи")) {
            columnList.clear();
            ObservableList<TableColumn<TableColumnController, ?>> columns = dataView.getColumns();
            columns.clear();
            if (isManager) {
                System.out.println("isManager");
                tasksListPm = tasksAllPmRepository.findTasksByUserId(who_id);
                ArrayList<TasksAllPm> list = new ArrayList<>(tasksListPm);
                System.out.println(list.stream().map(TasksAllPm::getTaskId));
                System.out.println("tasksListPm");
                System.out.println(tasksListPm);
                try {
                    fillTaskListPm(new ArrayList<>(tasksListPm));
                } catch (SQLException | IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            *//*    Optional<UserEntity> userOpt = userRepository.findByUserId(who_id);
                if (userOpt.isPresent()) {
                    Set<Integer> userSubList = userSubordinationEntityRepository.findByUserId(userOpt.get()).stream().map(v -> v.getUserSubId().getUserId()).collect(Collectors.toSet());
                    try {
                        fillTaskListPm(tasksListPm.stream().filter(v -> userSubList.contains(v.getTaskUserId() == null ? "" : v.getTaskUserId()) || userSubList.contains(v.getUteUserId() == null ? "" : v.getUteUserId()) || (v.getUserId() != null && v.getUserId().equals(who_id))).filter(v -> tasksStatus.isEmpty() || v.getStatusName().equals(tasksStatus)).distinct().collect(Collectors.toList()));
                    } catch (SQLException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }*//*

            }
            if (isAUP || isAdmin || isSuperUser) {
                System.out.println("isAUP || isAdmin || isSuperUser");
                if (tasksListSu.isEmpty()) {
                    tasksListSu = tasksAllSuRepository.findAll();
                }
                try {
                    fillTaskListSu(tasksListSu.stream().filter(v -> tasksStatus.isEmpty() || v.getStatusName().equals(tasksStatus)).distinct().collect(Collectors.toList()));
                } catch (SQLException | IllegalAccessException e) {
                    throw new RuntimeException(e);
                }

            }
            if (isUser) {
                System.out.println("isUser");
                if (tasksListUser.isEmpty()) {
                    tasksListUser = tasksAllUserRepository.findAll();
                }
                Optional<UserEntity> userOpt = userRepository.findByUserId(who_id);
                if (userOpt.isPresent()) {
                    Set<Integer> userSubList = userSubordinationEntityRepository.findByUserId(userOpt.get()).stream().map(v -> v.getUserSubId().getUserId()).collect(Collectors.toSet());
                    try {
                        fillTaskListUser(tasksListUser.stream().filter(v -> userSubList.contains(v.getTUserId() == null ? "" : v.getTUserId()) || userSubList.contains(v.getUteUserId() == null ? "" : v.getUteUserId()) || (v.getTUserId() != null && v.getTUserId().equals(who_id)) || (v.getUteUserId() != null && v.getUteUserId().equals(who_id))).filter(v -> tasksStatus.isEmpty() || v.getStatusName().equals(tasksStatus)).distinct().collect(Collectors.toList()));
                    } catch (SQLException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }

            }

            TableColumn<TableColumnController, String>[] tableColumns = new TableColumn[columnList.size()];
            TableColumnController tcc = new TableColumnController();
            ControlController cc = new ControlController();
            System.out.println("columnList");
            System.out.println(columnList);
            for (int i = 1; i <= columnList.size(); i++) {
                tableColName = columnList.get(i - 1);
                tableColNameRus = tcc.generateColName(tableColName);
                tableColType = cc.defineColumnType(prevNode, tableColNameRus);
                System.out.println("tableColName");
                System.out.println(tableColName);
                tableColumns[i - 1] = new TableColumn<>(tableColNameRus);
                tableColumns[i - 1].setCellValueFactory(new PropertyValueFactory<>(columnList.get(i - 1)));
                if (tableColType.equals("ComboBox")) {
                    System.out.println("ComboBox 1");
                    tableColumns[i - 1].setCellFactory(c ->
                            new ComboBoxCell(treeView, dataView, currentApproveRepository, approveHistoryRepository, dialogController, userRepository, btnChangesApply, btnChangesCancel, changes, c, prevNode, statusRepository, taskUomRepository, date));
                } else if (tableColType.equals("DatePicker")) {
                    tableColumns[i - 1].setCellFactory(c -> new DatePickerCell(treeView, btnChangesApply, btnChangesCancel, changes, c, prevNode, alertController));
                } else if (tableColType.equals("CheckBox")) {
                    tableColumns[i - 1].setCellFactory(c -> new CheckBoxCell(treeView, btnChangesApply, btnChangesCancel, changes, c, prevNode));
                } else if (tableColType.equals("TextField")) {
                    tableColumns[i - 1].setCellFactory(c -> new TextFieldCell(treeView, btnChangesApply, btnChangesCancel, changes, c, prevNode, taskRepository));
                } else {
                    tableColumns[i - 1].setCellFactory(c -> new TreeCell<>(c, prevNode));
                }
            }
            dataView.setRowFactory(row -> new TableRow<TableColumnController>() {

                @Override
                public void updateItem(TableColumnController item, boolean empty) {
                    super.updateItem(item, empty);
                    if (item == null || empty) {
                        setStyle("");
                    } else {
                        if (item.toString().contains("утверждено")) {
                            setStyle("-fx-background-color: lightgreen;");
                        } else if (item.toString().contains("в ожидании")) {
                            setStyle("-fx-background-color: orange;");
                        } else if (item.toString().contains("проверено")) {
                            setStyle("-fx-background-color: turquoise;");
                        } else if (item.toString().contains("выполнено")) {
                            setStyle("-fx-background-color: powderblue;");
                        } else if (item.toString().contains("Уволен")) {
                            setStyle("-fx-background-color: LAVENDERBLUSH;");
                        } else {
                            setStyle("");
                        }
                    }
                }

                @Override
                public void updateSelected(boolean selected) {
                    super.updateSelected(selected);
                    try {
                        if (selected) {
                            setStyle("");
                        } else {
                            if (getItem().toString().contains("утверждено")) {
                                setStyle("-fx-background-color: lightgreen;");
                            } else if (getItem().toString().contains("в ожидании")) {
                                setStyle("-fx-background-color: orange;");
                            } else if (getItem().toString().contains("проверено")) {
                                setStyle("-fx-background-color: turquoise;");
                            } else if (getItem().toString().contains("выполнено")) {
                                setStyle("-fx-background-color: powderblue;");
                            } else if (getItem().toString().contains("Уволен")) {
                                setStyle("-fx-background-color: LAVENDERBLUSH;");
                            } else {
                                setStyle("");
                            }
                        }
                    } catch (NullPointerException nle) {

                    }
                }
            });

            if (!columnList.isEmpty()) {
                Collections.addAll(columns, tableColumns);
            }

        } else {*/
            dBconnection.openDB();
            dBconnection.query(sql);

            try {
                TableColumnController tcc = new TableColumnController();
                ControlController cc = new ControlController();
                ObservableList<TableColumn<TableColumnController, ?>> columns = dataView.getColumns();
                columnList.clear();
                columns.clear();
                int columnSize = 0;
                columnSize = dBconnection.getRs().getMetaData().getColumnCount();

                if (inDetails.isSelected() && prevNode.equalsIgnoreCase("Табель")) {
                    columnSize = date.getActualMaximum(Calendar.DAY_OF_MONTH) + 9;
                }

                fillTableColumnList(columnSize);
                if (inDetails.isSelected() && prevNode.equalsIgnoreCase("Табель")) {
                    resultSet = calendarRepository.findAll();
                    CalendarCell.setCalendarData(resultSet);
                    CalendarCell.year = date.get(Calendar.YEAR);
                }
                TableColumn<TableColumnController, String>[] tableColumns = new TableColumn[columnList.size()];
                for (int i = 1; i <= columnList.size(); i++) {
                    tableColName = columnList.get(i - 1);
                    tableColNameRus = tcc.generateColName(tableColName);
                    tableColType = cc.defineColumnType(prevNode, tableColNameRus);
                    if (tableColNameRus.startsWith("Дата") || tableColNameRus.startsWith("Тр-ть") || tableColNameRus.startsWith("Ед.") ||
                            tableColNameRus.contains("затраты")) {
                        tableColNameRus = tableColNameRus.replaceAll(" ", " \n");
                    }
                    tableColumns[i - 1] = new TableColumn<>(tableColNameRus);
                    tableColumns[i - 1].setCellValueFactory(new PropertyValueFactory<>(columnList.get(i - 1)));
                    if (tableColType.equals("ComboBox")) {
                        System.out.println("ComboBox 1");
                        tableColumns[i - 1].setCellFactory(c ->
                                new ComboBoxCell(treeView, dataView, currentApproveRepository, approveHistoryRepository, dialogController, userRepository, btnChangesApply, btnChangesCancel, changes, c, prevNode, statusRepository, taskUomRepository, date));
                    } else if (tableColType.equals("DatePicker")) {
                        tableColumns[i - 1].setCellFactory(c -> new DatePickerCell(treeView, btnChangesApply, btnChangesCancel, changes, c, prevNode, alertController));
                    } else if (tableColType.equals("CheckBox")) {
                        tableColumns[i - 1].setCellFactory(c -> new CheckBoxCell(treeView, btnChangesApply, btnChangesCancel, changes, c, prevNode));
                    } else if (tableColType.equals("TextField")) {
                        tableColumns[i - 1].setCellFactory(c -> new TextFieldCell(treeView, btnChangesApply, btnChangesCancel, changes, c, prevNode, taskRepository));
                    } else {
                        tableColumns[i - 1].setCellFactory(c -> new TreeCell<>(c, prevNode));
                    }

                    if (inDetails.isSelected() && prevNode.equalsIgnoreCase("Табель")) {
                        if (tableColNameRus.equals("Площадка") || tableColNameRus.equals("Роль")) {
                            tableColumns[i - 1].setVisible(false);
                        }
                        if (i > columnSize - 3) {
                            // tableColumns[i - 1].setCellFactory(c -> new TreeCell<>(c, prevNode, date));
                        }
                        if (i == 5) {
                            tableColumns[i - 1].setCellFactory(c -> new TreeCell<>(c, prevNode));
                        }
                        if (i > 5 && i < columnSize - 3) {
                            timeSheetController2.date = date;
                            int d = i - 5;

                            if (timeSheetController2.checkDateForCurrent(d)) {
                                if ((timeSheetController2.checkDate(d) || CalendarCell.createCalendarCell(calendarRepository).checkDateForHoliday(date.get(Calendar.MONTH), d)) &&
                                        !CalendarCell.createCalendarCell(calendarRepository).checkDateForWorkday(date.get(Calendar.MONTH), d)) {
                                    tableColumns[i - 1].setCellFactory(column -> {

                                        WeekEndCell w = WeekEndCell.createStringEditCell();
                                        w.setStyle("-fx-alignment: CENTER;  -fx-background-color:#fce4d6;");
                                        return w;
                                    });
                                } else {
                                    tableColumns[i - 1].setCellFactory(column -> CurrentDateCell.createStringCurrentDateCell());
                                }
                            } else if (timeSheetController2.checkDate(d) && !CalendarCell.createCalendarCell(calendarRepository).checkDateForWorkday(date.get(Calendar.MONTH), d)) {
                                tableColumns[i - 1].setCellFactory(column ->
                                {
                                    WeekEndCell w = WeekEndCell.createStringEditCell();
                                    return w;
                                });
                            } else if (CalendarCell.createCalendarCell(calendarRepository).checkDateForHoliday(date.get(Calendar.MONTH), d) &&
                                    !CalendarCell.createCalendarCell(calendarRepository).checkDateForWorkday(date.get(Calendar.MONTH), d)) {
                                tableColumns[i - 1].setCellFactory(column -> {
                                    WeekEndCell w = WeekEndCell.createStringEditCell();
                                    return w;
                                });
                            } else {
                                tableColumns[i - 1].setCellFactory(column -> EditCell.createStringEditCell());
                            }
                        }
                    }
                    dataView.setRowFactory(row -> new TableRow<TableColumnController>() {

                        @Override
                        public void updateItem(TableColumnController item, boolean empty) {
                            super.updateItem(item, empty);
                            if (item == null || empty) {
                                setStyle("");
                            } else {
                                if (item.toString().contains("утверждено")) {
                                    setStyle("-fx-background-color: lightgreen;");
                                } else if (item.toString().contains("в ожидании")) {
                                    setStyle("-fx-background-color: orange;");
                                } else if (item.toString().contains("проверено")) {
                                    setStyle("-fx-background-color: turquoise;");
                                } else if (item.toString().contains("выполнено")) {
                                    setStyle("-fx-background-color: powderblue;");
                                } else if (item.toString().contains("Уволен")) {
                                    setStyle("-fx-background-color: LAVENDERBLUSH;");
                                } else {
                                    setStyle("");
                                }
                            }
                        }

                        @Override
                        public void updateSelected(boolean selected) {
                            super.updateSelected(selected);
                            try {
                                if (selected) {
                                    setStyle("");
                                } else {
                                    if (getItem().toString().contains("утверждено")) {
                                        setStyle("-fx-background-color: lightgreen;");
                                    } else if (getItem().toString().contains("в ожидании")) {
                                        setStyle("-fx-background-color: orange;");
                                    } else if (getItem().toString().contains("проверено")) {
                                        setStyle("-fx-background-color: turquoise;");
                                    } else if (getItem().toString().contains("выполнено")) {
                                        setStyle("-fx-background-color: powderblue;");
                                    } else if (getItem().toString().contains("Уволен")) {
                                        setStyle("-fx-background-color: LAVENDERBLUSH;");
                                    } else {
                                        setStyle("");
                                    }
                                }
                            } catch (NullPointerException nle) {

                            }
                        }
                    });

                }
                if (!columnList.isEmpty()) {
                    Collections.addAll(columns, tableColumns);
                }
            } catch (Exception e) {
                log.error(e.getMessage());
                e.printStackTrace();
            }
            dBconnection.closeDB();
     //   }
    }

    public void actionChangeDate(ActionEvent actionEvent) {
        Object source = actionEvent.getSource();
        if (!(source instanceof Button)) {
            return;
        }
        Button clickedButton = (Button) source;

        switch (clickedButton.getId()) {
            case "backBtn":
                System.out.println("1");
                if (date.get(GregorianCalendar.MONTH) == Calendar.JANUARY) {
                    System.out.println("2");
                    date.set(date.get(GregorianCalendar.YEAR) - 1, Calendar.DECEMBER, 1);
                    System.out.println(date.get(GregorianCalendar.YEAR));
                } else {
                    System.out.println("3");
                    date.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH) - 1, 1);
                }
                System.out.println("date.get(GregorianCalendar.YEAR)");
                System.out.println(date.get(GregorianCalendar.YEAR));
                yearBox.setValue(String.valueOf(date.get(GregorianCalendar.YEAR)));
                monthBox.setValue(months[date.get(GregorianCalendar.MONTH)]);


                //tableShowContent("Табель", true);
                break;
            case "forwardBtn":
                if (date.get(GregorianCalendar.MONTH) == Calendar.DECEMBER) {
                    date.set(date.get(GregorianCalendar.YEAR) + 1, Calendar.JANUARY, 1);
                } else {
                    date.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH) + 1, 1);
                }
                yearBox.setValue(String.valueOf(date.get(GregorianCalendar.YEAR)));
                monthBox.setValue(months[date.get(GregorianCalendar.MONTH)]);

                //tableShowContent("Табель", true);
                break;
        }
    }

    // генерация русскоязычных названий колонок таблицы

    public void actionSearch() {
        backupList.clear();
        data.clear();
        if (!sql.equals("")) {
            tableGenerator(sql);
            backupList.addAll(data);
            dataView.getItems().clear();
            for (TableColumnController t : backupList) {
                if (t.toString().toLowerCase().contains(fldSearch.getText().toLowerCase())) {
                    dataView.getItems().add(t);
                }
            }
        }
    }

    public void actionFilter() {
        backupList.clear();
        filteredBackup.clear();
        tableGenerator(sql);
        backupList.addAll(data);
        dataView.getItems().clear();
        boolean contains = false;
        systemLabel.setText("Текущий фильтр");
        systemLabel.setTextFill(Color.RED);

        if (prevNode.equalsIgnoreCase("Сотрудники") || prevNode.equalsIgnoreCase("Табель")) {

            if (!siteFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(siteFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    for (ObservableList siteFilter : filterKeys) {
                        if (t.toString().contains(siteFilter.toString().replace("[", "").replace("]", ""))) {
                            contains = true;
                        }
                    }

                    if (!contains) {
                        filteredBackup.add(t);
                    }

                    contains = false;
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " + siteFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }

            if (!roleFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(roleFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    for (ObservableList roleFilter : filterKeys) {
                        if (t.toString().contains(roleFilter.toString().replace("[", "").replace("]", ""))) {
                            contains = true;
                        }
                    }

                    if (!contains) {
                        filteredBackup.add(t);
                    }

                    contains = false;
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " + roleFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }

            if (!stateFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(stateFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    for (ObservableList stateFilter : filterKeys) {
                        if (t.toString().contains(stateFilter.toString().replace("[", "").replace("]", ""))) {
                            contains = true;
                        }
                    }

                    if (!contains) {
                        filteredBackup.add(t);
                    }

                    contains = false;
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " + stateFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }
        }

        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            if (!customerFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(customerFilterBox.getCheckModel().getCheckedItems());
                for (TableColumnController t : backupList) {
                    contains = false;
                    for (ObservableList<String> siteFilter : filterKeys) {
                        if (siteFilter.contains(t.getCustomer_name())) {
                            contains = true;
                        }
                    }
                    if (!contains) {
                        filteredBackup.add(t);
                    }
                }
                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " +
                                customerFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }

            if (!contractFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(contractFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    contains = false;
                    for (ObservableList<String> siteFilter : filterKeys) {
                        if (siteFilter.contains(t.getContract_number())) {
                            contains = true;
                        }
                    }

                    if (!contains) {
                        filteredBackup.add(t);
                    }
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " +
                                contractFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }
            if (!requestFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(requestFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    contains = false;
                    for (ObservableList<String> siteFilter : filterKeys) {
                        if (siteFilter.contains(t.getRequest_number())) {
                            contains = true;
                        }
                    }

                    if (!contains) {
                        filteredBackup.add(t);
                    }
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " +
                                requestFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }
            if (!projectFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(projectFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    contains = false;
                    for (ObservableList<String> siteFilter : filterKeys) {
                        if (siteFilter.contains(t.getProject_name())) {
                            contains = true;
                        }
                    }
                    if (!contains) {
                        filteredBackup.add(t);
                    }
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " +
                                projectFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }

            if (!techActFilterBox.getCheckModel().getCheckedItems().isEmpty()) {

                filterKeys.clear();
                filterKeys.addAll(techActFilterBox.getCheckModel().getCheckedItems());

                for (TableColumnController t : backupList) {
                    contains = false;
                    for (ObservableList<String> siteFilter : filterKeys) {
                        if (siteFilter.contains(t.getTech_act_number())) {
                            contains = true;
                        }
                    }

                    if (!contains) {
                        filteredBackup.add(t);
                    }
                }

                backupList.removeAll(filteredBackup);
                filteredBackup.clear();

                systemLabel.setText(
                        systemLabel.getText() + " / " +
                                techActFilterBox.getCheckModel().getCheckedItems().toString().replace("[", "").replace("]", ""));
            }

            if (assignedToCurrentUser.isSelected()) {
                Optional<UserEntity> user = userRepository.findByUserIdNumber(ContextController.userIdNumber);
                if (user.isPresent()) {
                    List<String> taskList = taskExecutorRepository.findByUserId(user.get()).stream().map(v -> v.getTaskId().getTaskNumber()).collect(Collectors.toList());
                    backupList = backupList.stream().filter(v -> taskList.contains(v.getTask_number())).collect(Collectors.collectingAndThen(Collectors.toList(), FXCollections::observableArrayList));

                }

            }
        }
        dataView.getItems().addAll(backupList);
        if (prevNode.equalsIgnoreCase("Сотрудники")) {
            for (int i = 0; i < dataView.getItems().size(); i++) {
                Optional<UserEntity> u = userRepository.findByUserIdNumber(dataView.getItems().get(i).getUser_id_number());
                if (u.isPresent()) {
                    boolean hasIndividualPrivilege = AccessController.checkIfUserHasIndividualPrivilege(u.get().getUserInfoId());
                    if (hasIndividualPrivilege) {
                        dataView.getItems().get(i).setTableColValue("user_role_name", "* " + dataView.getItems().get(i).getUser_role_name());
                    }

                }


            }

        }
    }

    public void export() {
        try (Workbook wb = new HSSFWorkbook()) {
            TableColumnController tcc = new TableColumnController();
            Sheet sheet = wb.createSheet("Задачи");
            cellStyle15 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                    VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.PALE_BLUE, true);
            // Create header
            String[] headers;
            if (!detailsSwitch.isSelected()) {
                headers = new String[]{
                        "task_id", "customer_name", "contract_number", "project_name", "request_number",
                        "tech_act_number", "task_number", "task_name", "task_income_date", "end_date",
                        "task_pa_intensity", "task_tz_intensity", "task_uom_name", "task_unit_plan",
                        "task_unit_fact", "task_out", "status_name", "has_ind_plan"
                };
            } else {
                headers = new String[]{
                        "task_id", "customer_name", "contract_number", "project_name", "request_number",
                        "tech_act_number", "task_number", "task_name", "task_income_date", "intensity",
                        "outsource", "start_date", "end_date", "task_pa_intensity", "task_tz_intensity",
                        "task_uom_name", "task_unit_plan", "task_unit_fact", "task_out", "status_name", "has_ind_plan"
                };
            }
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                tableColNameRus = new TableColumnController().generateColName(headers[i]);
                setCellValueAndStyle(headerRow, i, tableColNameRus, cellStyle15);

            }

            // Fill data
            int rowNum = 1;
            for (TableColumnController item : backupList) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(handleNullStr(item.getTask_id(), ""));
                row.createCell(1).setCellValue(handleNullStr(item.getCustomer_name(), ""));
                row.createCell(2).setCellValue(handleNullStr(item.getContract_number(), ""));
                row.createCell(3).setCellValue(handleNullStr(item.getProject_name(), ""));
                row.createCell(4).setCellValue(handleNullStr(item.getRequest_number(), ""));
                row.createCell(5).setCellValue(handleNullStr(item.getTech_act_number(), ""));
                row.createCell(6).setCellValue(handleNullStr(item.getTask_number(), ""));
                row.createCell(7).setCellValue(handleNullStr(item.getTask_name(), ""));
                row.createCell(8).setCellValue(handleNullStr(item.getTask_income_date(), ""));
                if (detailsSwitch.isSelected()) {
                    row.createCell(9).setCellValue(handleNull(item.getIntensity(), "0.0"));
                    row.createCell(10).setCellValue(handleNull(item.getOutsource(), "0.0"));
                    row.createCell(11).setCellValue(handleNullStr(item.getStart_date(), ""));
                    row.createCell(12).setCellValue(handleNullStr(item.getEnd_date(), ""));
                    row.createCell(13).setCellValue(handleNull(item.getTask_pa_intensity(), "0.0"));
                    row.createCell(14).setCellValue(handleNull(item.getTask_tz_intensity(), "0.0"));
                    row.createCell(15).setCellValue(handleNullStr(item.getTask_uom_name(), ""));
                    row.createCell(16).setCellValue(handleNull(item.getTask_unit_plan(), "0.0"));
                    row.createCell(17).setCellValue(handleNull(item.getTask_unit_fact(), "0.0"));
                    row.createCell(18).setCellValue(handleNullStr(item.getTask_out(), "false"));
                    row.createCell(19).setCellValue(handleNullStr(item.getStatus_name(), ""));
                    row.createCell(20).setCellValue(handleNullStr(item.getHas_ind_plan(), "false"));
                } else {
                    row.createCell(9).setCellValue(handleNullStr(item.getEnd_date(), ""));
                    row.createCell(10).setCellValue(handleNull(item.getTask_pa_intensity(), "0.0"));
                    row.createCell(11).setCellValue(handleNull(item.getTask_tz_intensity(), "0.0"));
                    row.createCell(12).setCellValue(handleNullStr(item.getTask_uom_name(), ""));
                    row.createCell(13).setCellValue(handleNull(item.getTask_unit_plan(), "0.0"));
                    row.createCell(14).setCellValue(handleNull(item.getTask_unit_fact(), "0.0"));
                    row.createCell(15).setCellValue(handleNullStr(item.getTask_out(), "false"));
                    row.createCell(16).setCellValue(handleNullStr(item.getStatus_name(), ""));
                    row.createCell(17).setCellValue(handleNullStr(item.getHas_ind_plan(), "false"));
                }

            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            filePath = path + "tasks_" + String.join("_", who.trim().split("\\s+")) + "_" + sdf3.format(new java.util.Date()) + ".xls";
            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                wb.write(fileOut);
            }

            System.out.println("Excel file was created successfully!");
            openFile(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public HSSFCellStyle createCellStyle(Workbook wb, short format, HorizontalAlignment alignment, VerticalAlignment verticalAlignment, BorderStyle borderStyle, IndexedColors fillColor, boolean wrapText) {
        String f = "";
        if (format == 49) {
            f = "@";
        } else if (format == 2) {
            f = "0.00";
        } else if (format == 9) {
            f = "0.0%";
        }
        HSSFCellStyle cellStyle = (HSSFCellStyle) wb.createCellStyle();
        cellStyle.setDataFormat(wb.createDataFormat().getFormat(f));
        cellStyle.setAlignment(alignment);
        cellStyle.setVerticalAlignment(verticalAlignment);
        cellStyle.setBorderBottom(borderStyle);
        cellStyle.setBorderTop(borderStyle);
        cellStyle.setBorderLeft(borderStyle);
        cellStyle.setBorderRight(borderStyle);
        cellStyle.setWrapText(wrapText);

        if (fillColor != null) {
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cellStyle.setFillForegroundColor(fillColor.getIndex());
        }

        return cellStyle;
    }

    public void actionEmplFilterClear() {
        if (prevNode.equalsIgnoreCase("Сотрудники") || prevNode.equalsIgnoreCase("Табель")) {
            siteFilterBox.getCheckModel().clearChecks();
            roleFilterBox.getCheckModel().clearChecks();
            stateFilterBox.getCheckModel().clearChecks();
        }

        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            customerFilterBox.getCheckModel().clearChecks();
            contractFilterBox.getCheckModel().clearChecks();
            projectFilterBox.getCheckModel().clearChecks();
            techActFilterBox.getCheckModel().clearChecks();
            requestFilterBox.getCheckModel().clearChecks();
        }
        actionFilter();
    }

    public void deleteItem(String itemID, String elementType) {
        setDialogStage("Подтвердите выбор", null, "Вы хотите выполнить удаление?", DialogController.DialogType.QUESTION);


        if (DialogController.result.equals("confirm")) {

            if (elementType.equals("task")) {
                dBconnection.openDB();
                try {
                    dBconnection.getStmt().executeUpdate("DELETE FROM public.task WHERE task_number = '" + itemID + "'");
                    dBconnection.getC().commit();
                    setAlertStage("Действие выполнено", "Удаление задачи", "Выбранная задача была удалена из системы.", INFO, null);
                    updateTableView();
                } catch (SQLException throwables) {
                    setAlertStage("Ошибка удаления данных", "В системе присутствуют связанные данные.",
                            "Возможно на задачу назначены исполнители или списаны часы.", WARN, null);

                    dBconnection.closeDB();
                    return;
                }
            }
            if (elementType.equals("project")) {
                if (data("SELECT t.*  FROM public.task t where t.project_id = " + itemID).size() > 0)
                    setAlertStage("Ошибка удаления данных", "В системе присутствуют связанные данные.",
                            "В системе присутствуют задачи, связанные с данным проектом.", WARN, null);
                else {
                    dBconnection.openDB();
                    try {
                        dBconnection.getStmt().executeUpdate("DELETE FROM public.contract_project WHERE project_id = " + itemID);
                        dBconnection.getStmt().executeUpdate("DELETE FROM public.project_manager WHERE project_id = " + itemID);
                        dBconnection.getStmt().executeUpdate("DELETE FROM public.project WHERE project_id = " + itemID);
                        dBconnection.getC().commit();
                        setAlertStage("Действие выполнено", "Удаление проекта", "Выбранный проект был удалён из системы.", INFO, null);
                        updateTableView();
                        dBconnection.closeDB();
                    } catch (SQLException throwables) {
                        setAlertStage("Ошибка удаления данных", "В системе присутствуют связанные данные.",
                                "В системе присутствуют задачи, связанные с данным проектом.", WARN, null);

                        throwables.printStackTrace();
                        dBconnection.closeDB();
                        return;
                    }
                }
            }
            if (elementType.equals("request")) {
                if (data("SELECT t.*  FROM public.task t where t.request_id = " + itemID).size() > 0)
                    setAlertStage("Ошибка удаления данных", "В системе присутствуют связанные данные.",
                            "В системе присутствуют задачи, связанные с данной заявкой.", WARN, null);
                else {
                    dBconnection.openDB();
                    try {
                        dBconnection.getStmt().executeUpdate("DELETE FROM public.request WHERE request_id = " + itemID);
                        dBconnection.getC().commit();
                        setAlertStage("Действие выполнено", "Удаление заявки", "Выбранная заявка была удалена из системы.", INFO, null);
                        updateTableView();
                        dBconnection.closeDB();
                    } catch (SQLException throwables) {
                        setAlertStage("Ошибка удаления данных", "В системе присутствуют связанные данные.",
                                "В системе присутствуют задачи, связанные с данной заявкой.", WARN, null);

                        throwables.printStackTrace();
                        dBconnection.closeDB();
                        return;
                    }
                }
            }
            if (elementType.equals("user")) {
                //if( data("SELECT t.*  FROM public.task t where t.request_id = "+itemID).size() > 0 )
                //    setAlertStage("Ошибка удаления данных", "В системе присутствуют связанные данные.",
                //            "В системе присутствуют задачи, связанные с данной заявкой.", WARN, null);
                //else {
                dBconnection.openDB();
                try {
                    dBconnection.getStmt().executeUpdate("DELETE FROM public.user WHERE user_id_number = '" + itemID + "'");
                    dBconnection.getC().commit();
                    setAlertStage("Действие выполнено", "Удаление пользователя", "Выбраннаый пользователь был удалён из системы.", INFO, null);
                    updateTableView();
                    dBconnection.closeDB();
                } catch (SQLException throwables) {
                    setAlertStage("Ошибка удаления данных", "Объект содержит связи. Удаление невозможно",
                            " Связанные объекты : " + throwables.getMessage(), WARN, null);

                    throwables.printStackTrace();
                    dBconnection.closeDB();
                    return;
                }
                //}
            }

            dBconnection.closeDB();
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
        } catch (Exception e) {
            setAlertStage("Ошибка data", null,
                    e.getMessage(), ERROR, null);
        }
        dBconnection.closeDB();
        return dataSelect;
    }

    private ObservableList filteredFill(ObservableList list, String k) {
        try {
            dBconnection.openDB();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                list.add(row);
            }
            dBconnection.queryClose();
        } catch (Exception e) {
            setAlertStage("Ошибка data", null,
                    e.getMessage(), ERROR, null);
        }
        dBconnection.closeDB();
        return list;
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType
            type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setCellValueAndStyle(Row row, int cellIndex, Object value, CellStyle style) {
        // Create the cell in the specified column
        Cell cell = row.createCell(cellIndex);

        // Set the cell's value based on the object's type
        if (value != null) {
            if (value instanceof Number) {
                cell.setCellValue(((Number) value).doubleValue());
            } else {
                cell.setCellValue(value.toString());
            }
        } else {
            cell.setCellValue("");
        }
        cell.setCellStyle(style);

    }

    public void show() {
        stage.show();
    }
}

