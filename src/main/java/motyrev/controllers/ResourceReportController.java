package motyrev.controllers;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.custom.ToggleSwitchCustom;
import motyrev.code.dto.resource_report.rra.ResourceReportApproved;
import motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActive;
import motyrev.code.dto.resource_report.rract.ResourceReportActivityAbstract;
import motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqAbstract;
import motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomer;
import motyrev.code.dto.resource_report.rrp.ResourceReportProject;
import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.code.service.MaterializedViewService;
import motyrev.domain.MaterializedViewUpdate;
import motyrev.domain.TaskEntity;
import motyrev.domain.TaskPlanEntity;
import motyrev.domain.YearsRangeEntity;
import motyrev.interfaces.impls.CollectionUserState;
import motyrev.interfaces.impls.CollectionWorksBook;
import motyrev.objects.UserState;
import motyrev.objects.Works;
import motyrev.repo.MaterializedViewUpdateRepository;
import motyrev.repo.TaskRepository;
import motyrev.repo.YearsRangeRepository;
import motyrev.repo.mview.*;
import motyrev.repo.view.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static motyrev.controllers.CommonController.*;
import static motyrev.controllers.ContextController.*;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("resourceReport.fxml")
public class ResourceReportController implements Controller {


    // =========================================================================
    // Dependencies (Repositories, Controllers, etc.)
    // =========================================================================
    private final ResourceReportApprovedActiveSuperRepository resourceReportApprovedActiveSuperRepository;
    private final ResourceReportApprovedSuperRepository resourceReportApprovedSuperRepository;
    private final ResourceReportActivityPmRepository resourceReportActivityPmRepository;
    private final ResourceReportActivityReqPmRepository resourceReportActivityReqPmRepository;
    private final ResourceReportProjectPmRepository resourceReportProjectPmRepository;
    private final ResourceReportRequestPmRepository resourceReportRequestPmRepository;
    private final ResourceReportApprovedPmRepository resourceReportApprovedPmRepository;
    private final ResourceReportApprovedActivePmRepository resourceReportApprovedActivePmRepository;
    private final YearsRangeRepository yearsRangeRepository;
    private final AlertController alertController;
    private final CollectionWorksBook worksBook;
    private final CollectionUserState userState;
    private final TimeSheetController timeSheetController;
    private final ResourceReportContractCustomerPmRepository resourceReportContractCustomerPmRepository;
    private final ResourceReportContractCustomerSuperRepository resourceReportContractCustomerSuperRepository;
    private final ResourceReportProjectSuperRepository resourceReportProjectSuperRepository;
    private final ResourceReportRequestSuperRepository resourceReportRequestSuperRepository;
    private final ResourceReportContractCustomerLRepository resourceReportContractCustomerLRepository;
    private final ResourceReportProjectLRepository resourceReportProjectLRepository;
    private final ResourceReportRequestLRepository resourceReportRequestLRepository;
    private final ResourceReportContractCustomerUserRepository resourceReportContractCustomerUserRepository;
    private final ResourceReportProjectUserRepository resourceReportProjectUserRepository;
    private final ResourceReportRequestUserRepository resourceReportRequestUserRepository;
    private final ResourceReportApprovedLRepository resourceReportApprovedLRepository;
    private final ResourceReportApprovedActiveLRepository resourceReportApprovedActiveLRepository;
    private final ResourceReportActivityRepository resourceReportActivityRepository;
    private final ResourceReportActivityReqRepository resourceReportActivityReqRepository;
    private final ResourceReportContractCustomerLatestPmRepository resourceReportContractCustomerLatestPmRepository;
    private final ResourceReportProjectLatestPmRepository resourceReportProjectLatestPmRepository;
    private final ResourceReportRequestLatestPmRepository resourceReportRequestLatestPmRepository;
    private final ResourceReportContractCustomerLatestSuperRepository resourceReportContractCustomerLatestSuperRepository;
    private final ResourceReportProjectLatestSuperRepository resourceReportProjectLatestSuperRepository;
    private final ResourceReportRequestLatestSuperRepository resourceReportRequestLatestSuperRepository;
    private final ResourceReportContractCustomerLatestLRepository resourceReportContractCustomerLatestLRepository;
    private final ResourceReportProjectLatestLRepository resourceReportProjectLatestLRepository;
    private final ResourceReportRequestLatestLRepository resourceReportRequestLatestLRepository;
    private final ResourceReportActivityLatestPmRepository resourceReportActivityLatestPmRepository;
    private final ResourceReportActivityReqLatestPmRepository resourceReportActivityReqLatestPmRepository;
    private final ResourceReportActivityLatestRepository resourceReportActivityLatestRepository;
    private final ResourceReportActivityReqLatestRepository resourceReportActivityReqLatestRepository;
    private final ResourceReportContractCustomerLatestUserRepository resourceReportContractCustomerLatestUserRepository;
    private final ResourceReportProjectLatestUserRepository resourceReportProjectLatestUserRepository;
    private final ResourceReportRequestLatestUserRepository resourceReportRequestLatestUserRepository;
    private final TaskRepository taskRepository;
    private final MaterializedViewService materializedViewService;
    private final MaterializedViewUpdateRepository materializedViewUpdateRepository;
    Map<String, TaskEntity> taskCache = new HashMap<>();


    // =========================================================================
    // FXML UI Controls
    // =========================================================================
    @FXML
    private AnchorPane anchorPane;
    @FXML
    private ComboBox<String> yearBox;
    @FXML
    private ComboBox<String> halfyearBox;
    @FXML
    private ComboBox<String> quarterBox;
    @FXML
    private ComboBox<String> monthBox;
    @FXML
    private Button btnGenerate;
    @FXML
    private RadioButton reportSwitch;
    @FXML
    private RadioButton reportSwitchForPeriod;
    @FXML
    private RadioButton reportSwitchForQuarter;
    @FXML
    private RadioButton reportSwitchForMonth;
    @FXML
    private RadioButton reportSwitchForYear;
    @FXML
    private RadioButton reportSwitchForHalfYear;
    @FXML
    private ToggleSwitchCustom approveSwitch;
    @FXML
    private DatePicker startDate;
    @FXML
    private DatePicker endDate;
    @FXML
    private Label txtLabel;
    @FXML
    private ProgressBar genProgress;

    // =========================================================================
    // Stage (Window) Reference
    // =========================================================================
    private Stage stage;

    // =========================================================================
    // Constants
    // =========================================================================

    private static final String TOTAL = "Итого";
    private static final String TEMPLATE = "/templates/actualResReport_template.xls";
    private static final String BASE_PATH = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    // =========================================================================
    // Formatters and Date Fields
    // =========================================================================
    private final DateTimeFormatter sdf = DateTimeFormatter.ofPattern("yyyy");
    private final DateTimeFormatter sdf2 = DateTimeFormatter.ofPattern("MM");
    private int curYear = LocalDate.now().getYear();
    // Quarters for the current year
    private LocalDate firstQuarterStart = LocalDate.of(curYear, Month.JANUARY, 1);
    private LocalDate firstQuarterEnd = LocalDate.of(curYear, Month.MARCH, 31);
    private LocalDate secondQuarterStart = LocalDate.of(curYear, Month.APRIL, 1);
    private LocalDate secondQuarterEnd = LocalDate.of(curYear, Month.JUNE, 30);
    private LocalDate thirdQuarterStart = LocalDate.of(curYear, Month.JULY, 1);
    private LocalDate thirdQuarterEnd = LocalDate.of(curYear, Month.SEPTEMBER, 30);
    private LocalDate fourthQuarterStart = LocalDate.of(curYear, Month.OCTOBER, 1);
    private LocalDate fourthQuarterEnd = LocalDate.of(curYear, Month.DECEMBER, 31);
    // =========================================================================
    // Other Fields
    // =========================================================================
    private String contractNumber;
    private String customer;
    private String previousUserFullName;
    private String previousUserId;
    private Sheet originalSheet;
    // Cell Styles (for Apache POI, for example)
    private HSSFCellStyle cellStyle, cellStyle1, cellStyle2, cellStyle3, cellStyle4,
            cellStyle5, cellStyle6, cellStyle8, cellStyle9, cellStyle10, cellStyle11, cellStyle12, cellStyle13,
            cellStyle14, cellStyle15, cellStyle16, cellStyle17, cellStyle18, cellStyle19;

    // =========================================================================
    // Data Lists (for report data, etc.)
    // =========================================================================
    private List<ResourceReportContractCustomer> dataSelect = new ArrayList<>();
    private List<ResourceReportProject> dataProjects = new ArrayList<>();
    private List<ResourceReportRequest> dataRequests = new ArrayList<>();

    private List<ResourceReportApproved> dataApproved = new ArrayList<>();
    private List<ResourceReportApprovedActive> dataApprovedActive = new ArrayList<>();

    // =========================================================================
    double sumIntensityInd = 0.0;
    double countPaIntensity = 0.0;
    double countTzIntensity = 0.0;
    double countReceive = 0.0;
    double countExecute = 0.0;
    double countEscort = 0.0;
    double countCheck = 0.0;
    double countApprove = 0.0;
    double countSpent = 0.0;
    double countSpentOfApproved = 0.0;
    double countSpentOfApprovedInd = 0.0;
    double delta = 0.0;
    double planIntensityOut = 0.0;
    double planIntensity = 0.0;
    double countFullFact = 0.0;
    double countFullOutsource = 0.0;
    double countFullDelta = 0.0;
    double countAdm = 0.0;
    double count_idle = 0.0;
    double countBoln = 0.0;
    double countStudy = 0.0;
    double countOtpusk = 0.0;
    private double weight = 0.0;
    private double weightInd = 0.0;
    boolean applicable = false;
    boolean hasIndPlan = false;
    Set<String> taskList = new HashSet<>();

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
        // Initialize year box from repository data.
        List<YearsRangeEntity> yearsRange = yearsRangeRepository.findAll();
        curYear = Integer.parseInt(yearsRange.get(0).getYear());
        int startYear = Integer.parseInt(yearsRange.get(0).getStartYear());
        for (int i = startYear; i <= curYear; i++) {
            yearBox.getItems().add(String.valueOf(i));
        }
        // Update quarter boundaries to current year.
        firstQuarterStart = firstQuarterStart.withYear(curYear);
        firstQuarterEnd = firstQuarterEnd.withYear(curYear);
        secondQuarterStart = secondQuarterStart.withYear(curYear);
        secondQuarterEnd = secondQuarterEnd.withYear(curYear);
        thirdQuarterStart = thirdQuarterStart.withYear(curYear);
        thirdQuarterEnd = thirdQuarterEnd.withYear(curYear);
        fourthQuarterStart = fourthQuarterStart.withYear(curYear);
        fourthQuarterEnd = fourthQuarterEnd.withYear(curYear);

        halfyearBox.getItems().addAll("I", "II");
        quarterBox.getItems().addAll("I", "II", "III", "IV");
        String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
        monthBox.getItems().addAll(months);

        // Set up default states for report type switches.
        reportSwitch.setSelected(true);
        approveSwitch.setOnMouseClicked(e -> approveSwitch.switchButton());
        setupReportSwitchListeners(months);
        //setupDateConverters();
        // =========================================================================
    }

    public void generateResourceReport() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        txtLabel.setText("Ожидайте!");
        Task<Integer> taskResourceCalculate = new Task<Integer>() {
            @Override
            protected Integer call() throws Exception {
                btnGenerate.setDisable(true);
                double size = 6 + dataSelect.size();
                double counter = 0;
                LocalDate start = startDate.getValue();
                LocalDate end = endDate.getValue();
                LocalDate viewStart = startDate.getValue();
                int userId = who_id;
                Optional<MaterializedViewUpdate> mvOpt;
                if (isSuperUser || isAdmin || isAUP) {
                    mvOpt = materializedViewUpdateRepository.findByMaterializedViews("refresh_materialized_views_super");
                } else if (isManager) {
                    mvOpt = materializedViewUpdateRepository.findByMaterializedViews("refresh_materialized_views_pm");
                } else if (isDepartmentHead || isLeadSpecialist) {
                    mvOpt = materializedViewUpdateRepository.findByMaterializedViews("refresh_materialized_views_ls");
                } else {
                    mvOpt = materializedViewUpdateRepository.findByMaterializedViews("refresh_materialized_views_user");
                }
                if (mvOpt.isPresent()) {
                    OffsetDateTime updateDate = mvOpt.get().getUpdateDate();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String formattedDate = updateDate.format(formatter);
                    viewStart = LocalDate.parse(formattedDate, formatter);

                }
                System.out.println("viewStart: " + viewStart);
                if (isSuperUser || isAdmin || isAUP) {
                    dataSelect = resourceReportContractCustomerSuperRepository.findDistinctByDailyWorkDateBetween(start, end);
                    dataSelect.addAll(resourceReportContractCustomerLatestSuperRepository.findDistinctByDailyWorkDateBetween(viewStart, end));
                    dataProjects = resourceReportProjectSuperRepository.findDistinctByDailyWorkDateBetween(start, end);
                    dataProjects.addAll(resourceReportProjectLatestSuperRepository.findDistinctByDailyWorkDateBetween(viewStart, end));
                    dataRequests = resourceReportRequestSuperRepository.findDistinctByDailyWorkDateBetween(start, end);
                    dataRequests.addAll(resourceReportRequestLatestSuperRepository.findDistinctByDailyWorkDateBetween(viewStart, end));
                } else if (isManager) {
                    dataSelect = resourceReportContractCustomerPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(start, end, userId);
                    dataSelect.addAll(resourceReportContractCustomerLatestPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(viewStart, end, userId));
                    dataProjects = resourceReportProjectPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(start, end, userId);
                    dataProjects.addAll(resourceReportProjectLatestPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(viewStart, end, userId));
                    dataRequests = resourceReportRequestPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(start, end, userId);
                    dataRequests.addAll(resourceReportRequestLatestPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(viewStart, end, userId));
                } else if (isDepartmentHead || isLeadSpecialist) {
                    dataSelect = resourceReportContractCustomerLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, start, end, userId, start, end);
                    dataSelect.addAll(resourceReportContractCustomerLatestLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, viewStart, end, userId, start, end));
                    dataProjects = resourceReportProjectLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, start, end, userId, start, end);
                    dataProjects.addAll(resourceReportProjectLatestLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, viewStart, end, userId, start, end));
                    dataRequests = resourceReportRequestLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, start, end, userId, start, end);
                    dataRequests.addAll(resourceReportRequestLatestLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, viewStart, end, userId, start, end));
                } else {
                    dataSelect = resourceReportContractCustomerUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, start, end);
                    dataSelect.addAll(resourceReportContractCustomerLatestUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, viewStart, end));
                    dataProjects = resourceReportProjectUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, start, end);
                    dataProjects.addAll(resourceReportProjectLatestUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, viewStart, end));
                    dataRequests = resourceReportRequestUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, start, end);
                    dataRequests.addAll(resourceReportRequestLatestUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, viewStart, end));

                }
                counter = getCounter(counter, size);

                try (InputStream inp = getClass().getResourceAsStream(TEMPLATE)) {
                    Workbook wb = WorkbookFactory.create(Objects.requireNonNull(inp));
                    // Remove unnecessary sheets (keeping the first 5)
                    removeExtraSheets(wb);
                    // Clear data rows in each sheet
                    clearDataRows(wb);
                    // Process only sheets at index 1 and 2
                    cleanHeaderRows(wb, new int[]{1, 2});

                    Sheet sheet = wb.getSheetAt(0);
                    originalSheet = wb.getSheetAt(5);
                    initializeCellStyles(wb);

                    // Set the sheet name based on the selected report type
                    wb.setSheetName(0, generateSheetName());

                    System.out.println("Report generating");
                    // Report generating
                    materializedViewService.refreshMaterializedView("task_intensity");
                    materializedViewService.refreshMaterializedView("non_project_intensity");
                    materializedViewService.refreshMaterializedView("sum_by_user_task_stage_period");
                  //  materializedViewService.refreshMaterializedView("collection_user_state_sum_intensity_super");
                    generateUserActivityReport(wb, viewStart);
                    System.out.println("generateUserActivityReport");
                    counter = getCounter(counter, size);
                    generateTaskActivityReport(wb, viewStart);
                    System.out.println("generateTaskActivityReport");
                    counter = getCounter(counter, size);
                    generatePeriodReport(wb, sheet, viewStart);
                    System.out.println("generatePeriodReport");
                    counter = getCounter(counter, size);
                    wb.removeSheetAt(wb.getSheetIndex(originalSheet));
                    getDataActivity(wb, viewStart);
                    System.out.println("generateUserReport");
                    counter = getCounter(counter, size);

                    String filePath = BASE_PATH + generateFileName();

                    // Save the report
                    try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                        wb.write(fileOut);
                    } catch (IOException e) {
                        log.error("Error saving file: {}", filePath, e);

                    }
                    counter = getCounter(counter, size);
                    Platform.runLater(() -> {
                        txtLabel.setText("");

                        if (approveSwitch.isSelected()) {
                            getDataApproved();
                            alertController.show("Пустые табели", null, "По следующим сотрудникам не все данные заполнены в системе.\n\nДля просмотра деталей разверните форму ниже:", AlertController.AlertType.WARN, null);
                        }

                        alertController.show(null, null, "Отчёт сохранён в каталоге 'Документы'", AlertController.AlertType.INFO, null);
                        openFile(filePath);
                        txtLabel.setText("");
                        formClear();
                    });
                    return 0;
                }
            }

            private double getCounter(double counter, double size) throws InterruptedException {
                counter++;
                updateProgress(counter, size);
                Thread.sleep(20);
                return counter;
            }
        };

        genProgress.progressProperty().bind(taskResourceCalculate.progressProperty());
        new Thread(taskResourceCalculate).start();

    }

    private void generateUserActivityReport(Workbook wb, LocalDate viewStart) {
        int ui = 3;
        resetProperties();
        String currentUserId = "";
        previousUserId = "";
        weight = 0.0;
        weightInd = 0.0;
        boolean isOutsourced = false;
        try {
            worksBook.fillActivityReportCollectionDB(null, startDate.getValue(), endDate.getValue(), viewStart, "user_fullname");
        } catch (SQLException e) {
            log.error(e.getMessage());
        }

        Sheet nextSheet = wb.getSheetAt(4);
        for (Works work : worksBook.getWorkslist()) {
            TaskEntity task = taskCache.computeIfAbsent(work.getDesignation(), key ->
                    taskRepository.findByTaskNumber(key).orElse(null)
            );

            if (task != null) {

                System.out.println("work");
                currentUserId = String.format("%04d", Integer.parseInt(work.getUser_id()));
                if (previousUserId.isEmpty()) {
                    previousUserId = String.format("%04d", Integer.parseInt(work.getUser_id()));
                    previousUserFullName = work.getUser_fullname();
                }
                if (!currentUserId.equalsIgnoreCase(previousUserId) && !previousUserId.isEmpty()) {
                    try {
                        userState.fillNonProjectActivitiesForUserReportCollectionDB(previousUserId, startDate.getValue(), endDate.getValue(), viewStart);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    int userNumber = Integer.parseInt(previousUserId);
                    String formattedUserId = String.format("%04d", userNumber);

                    Map<String, Double> nonProjectActivities = getStringDoubleMap();
                    // Iterate through non-project activities and create rows dynamically
                    for (Map.Entry<String, Double> entry : nonProjectActivities.entrySet()) {
                        createRowWithValues(nextSheet, ui++, formattedUserId, previousUserFullName, entry.getKey(), entry.getValue());
                    }
                    // Add totals and reset counters
                    addUserTasksTotal(isOutsourced, nextSheet, ui, nonProjectActivities.get("Работы по бэк-офису"),
                            nonProjectActivities.get("Больничный"), nonProjectActivities.get("Отпуск"),
                            nonProjectActivities.get("Обучение"), nonProjectActivities.get("IDLE"),
                            countSpent, countReceive, countExecute, countEscort, countCheck, countApprove,
                            String.valueOf(countPaIntensity), String.valueOf(countTzIntensity));
                    // Reset counters
                    resetProperties();

                    // Update previous user info
                    previousUserId = currentUserId;
                    previousUserFullName = work.getUser_fullname();

                    ui += 2; // Adjust index
                }
                System.out.println("rowTask");
                Row rowTask = nextSheet.createRow(ui);

                // Column 1: Num
                setCellValueAndStyle(rowTask, 1, Integer.parseInt(work.getNum()), cellStyle);

                // Column 2: User ID (formatted to 4 digits)
                int userId = Integer.parseInt(work.getUser_id());
                setCellValueAndStyle(rowTask, 2, String.format("%04d", userId), cellStyle);

                // Column 3: User Fullname
                setCellValueAndStyle(rowTask, 3, work.getUser_fullname(), cellStyle5);

                // Column 4: Designation
                setCellValueAndStyle(rowTask, 4, work.getDesignation(), cellStyle5);
                taskList.add(work.getDesignation());

                // Column 5: Stage Receive
                double stageReceive = handleNull(work.getStage_recieve(), "0.0");
                setCellValueAndStyle(rowTask, 5, stageReceive, cellStyle2);

                // Column 6: Stage Execute with conditional styling based on PA Intensity
                double stageExecute = handleNull(work.getStage_execute(), "0.0");
                double paIntensity = handleNull(String.valueOf(task.getTaskPaIntensity()), "0.0");
                double tzIntensity = handleNull(String.valueOf(task.getTaskTzIntensity()), "0.0");
                Cell cell6 = rowTask.createCell(6);
                cell6.setCellValue(stageExecute);
                cell6.setCellStyle((paIntensity - stageExecute) >= 0 ? cellStyle2 : cellStyle13);
                // Column 7: Outsource / PA Intensity
                isOutsourced = task.getTaskOut() != null && task.getTaskOut();
                if (!isOutsourced) {
                    setCellValueAndStyle(rowTask, 7, "-", cellStyle3);
                } else {
                    setCellValueAndStyle(rowTask, 7, paIntensity, cellStyle2);
                }
                System.out.println("stageEscort");
                // Column 8: Stage Escort
                double stageEscort = handleNull(work.getStage_escort(), "0.0");
                setCellValueAndStyle(rowTask, 8, stageEscort, cellStyle2);

                // Column 9: Stage Check
                double stageCheck = handleNull(work.getStage_check(), "0.0");
                setCellValueAndStyle(rowTask, 9, stageCheck, cellStyle2);

                // Column 10: Stage Approve
                double stageApprove = handleNull(work.getStage_approve(), "0.0");
                setCellValueAndStyle(rowTask, 10, stageApprove, cellStyle2);

                // Column 11: Status ID with conditional styling
                String statusId = task.getStatusId().getStatusName();
                Cell cell11 = rowTask.createCell(11);

                cell11.setCellValue(statusId);
                switch (statusId) {
                    case "утверждено":
                        cell11.setCellStyle(cellStyle8);
                        break;
                    case "в работе":
                        cell11.setCellStyle(cellStyle9);
                        break;
                    case "проверено":
                        cell11.setCellStyle(cellStyle11);
                        break;
                    case "выполнено":
                        cell11.setCellStyle(cellStyle10);
                        break;
                    case "в ожидании":
                        cell11.setCellStyle(cellStyle12);
                        break;
                }
                // Column 12: UOM and UOM Plan
                double uomPlan = handleNull(String.valueOf(task.getTaskUnitPlan()), "0.0");
                System.out.println("uomPlan: " + uomPlan);
                String uomValue = (task.getTaskUomId() != null ? task.getTaskUomId().getTaskUomName() : "N/A") + ": " + uomPlan;
                System.out.println("uomValue: " + uomValue);
                setCellValueAndStyle(rowTask, 12, uomValue, cellStyle2);

                // Column 13: UOM Fact

                double uomFact = handleNull(String.valueOf(task.getTaskUnitFact()), "0.0");
                System.out.println("uomFact: " + uomFact);
                setCellValueAndStyle(rowTask, 13, uomFact, cellStyle2);
                System.out.println("13");
                // Column 14: Ratio of UOM Fact to UOM Plan
                double ratio = (uomPlan > 0.0) ? uomFact / uomPlan : 0;
                System.out.println("ratio: " + ratio);
                setCellValueAndStyle(rowTask, 14, ratio, cellStyle17);

                hasIndPlan = task.getHasIndPlan() != null && task.getHasIndPlan();
                //hasIndPlan = "t".equals(work.getHas_ind_plan());
                System.out.println("hasIndPlan: " + hasIndPlan);
                applicable = isTaskInApplicableStatus(statusId);
                // Compute total task intensity based on outsourcing.
                double totalTaskIntensity;
                double intensityRatioInd;

                totalTaskIntensity = isOutsourced
                        ? handleNull(String.valueOf(Double.parseDouble(work.getAll_time_intensity()) + paIntensity), "0.0")
                        : handleNull(work.getAll_time_intensity(), "0.0");

                // Set column 15 and 16
                if (hasIndPlan) {
                    // Set plan intensity values even though the sum is computed differently.
                    planIntensity = handleNull(work.getPlan_intensity(), "0.0");
                    setCellValueAndStyle(rowTask, 15, planIntensity, cellStyle2);
                    planIntensityOut = handleNull(work.getPlan_intensity_out(), "0.0");
                    setCellValueAndStyle(rowTask, 16, planIntensityOut, cellStyle2);
                } else {
                    setCellValueAndStyle(rowTask, 15, "-", cellStyle3);
                    setCellValueAndStyle(rowTask, 16, "-", cellStyle3);
                    //   taskWoIndPlanExists = true;
                }


                // Set column 17
                sumIntensityInd = stageReceive + stageExecute + stageEscort + stageCheck + stageApprove;
                setCellValueAndStyle(rowTask, 17, sumIntensityInd, cellStyle2);

                if (applicable) {
                    // Column 19: Ratio
                    double intensityRatio = (totalTaskIntensity != 0.0) ? tzIntensity / totalTaskIntensity : totalTaskIntensity;
                    weight += intensityRatio * sumIntensityInd;
                    countSpentOfApproved += sumIntensityInd;
                    Cell intensityCell = rowTask.createCell(19);
                    intensityCell.setCellValue(intensityRatio);
                    setCellStyleConditionally(rowTask, 19, intensityRatio, cellStyle16, cellStyle13, cellStyle2);
                } else {
                    setCellValueAndStyle(rowTask, 19, "-", cellStyle3);
                    // nonApplicableTaskExists = true;
                }

                // Set columns 18 and 20 (Ratio and Delta) based on whether an individual plan exists.
                if (hasIndPlan && applicable) {
                    // Compute Ratio: avoid division-by-zero.
                    intensityRatioInd = (sumIntensityInd != 0.0) ? planIntensityOut / sumIntensityInd : sumIntensityInd;
                    Cell intensityIndCell = rowTask.createCell(18);
                    intensityIndCell.setCellValue(intensityRatioInd);
                    setCellStyleConditionally(rowTask, 18, intensityRatioInd, cellStyle16, cellStyle13, cellStyle2);
                    weightInd += intensityRatioInd * sumIntensityInd;
                    countSpentOfApprovedInd += sumIntensityInd;
                    // Compute Delta.
                    delta = planIntensityOut - sumIntensityInd;
                    Cell deltaCell = rowTask.createCell(20);
                    deltaCell.setCellValue(delta);
                    deltaCell.setCellStyle(delta > 0 ? cellStyle2 : cellStyle6);
                } else {

                    // No applicable or No individual plan exists
                    setCellValueAndStyle(rowTask, 18, "-", cellStyle3);
                    setCellValueAndStyle(rowTask, 20, "-", cellStyle3);

                }

                //  Task total intensity
                countSpent += sumIntensityInd;

                // Set the remaining cells for customer, contract, request, and project.
                setCellValueAndStyle(rowTask, 21, work.getCustomer(), cellStyle5);
                setCellValueAndStyle(rowTask, 22, work.getContract(), cellStyle5);
                setCellValueAndStyle(rowTask, 23, work.getRequest(), cellStyle5);
                setCellValueAndStyle(rowTask, 24, work.getProject(), cellStyle5);

                // Update intensity counts if an individual plan exists.
                // if (hasIndPlan) {
                countPaIntensity += paIntensity;
                countTzIntensity += tzIntensity;
                // }
                countReceive += handleNull(work.getStage_recieve(), "0.0");
                countExecute += handleNull(work.getStage_execute(), "0.0");
                countEscort += handleNull(work.getStage_escort(), "0.0");
                countCheck += handleNull(work.getStage_check(), "0.0");
                countApprove += handleNull(work.getStage_approve(), "0.0");
                ui++;

            }
        }
        if (!worksBook.getWorkslist().isEmpty()) {
            try {
                userState.fillNonProjectActivitiesForUserReportCollectionDB(currentUserId, startDate.getValue(), endDate.getValue(), viewStart);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Map<String, Double> nonProjectActivities = getStringDoubleMap();

            // Iterate through non-project activities and create rows dynamically
            for (Map.Entry<String, Double> entry : nonProjectActivities.entrySet()) {
                createRowWithValues(nextSheet, ui++, previousUserId, previousUserFullName, entry.getKey(), entry.getValue());
            }
            addUserTasksTotal(isOutsourced, nextSheet, ui, nonProjectActivities.get("Работы по бэк-офису"),
                    nonProjectActivities.get("Больничный"), nonProjectActivities.get("Отпуск"),
                    nonProjectActivities.get("Обучение"), nonProjectActivities.get("IDLE"), countSpent, countReceive, countExecute, countEscort, countCheck,
                    countApprove, String.valueOf(countPaIntensity), String.valueOf(countTzIntensity));
        }
    }


    private void generateTaskActivityReport(Workbook wb, LocalDate viewStart) {
        try {
            worksBook.fillActivityReportCollectionDB(taskList, startDate.getValue(), endDate.getValue(), viewStart, "task_number");
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        Sheet nextSheet = wb.getSheetAt(3);
        int ti = 3;
        resetStagesValues();
        double sumIntensityInd;
        double countPaIntensity = 0;
        double countTzIntensity = 0;
        double planIntensityOut = 0.0;
        double planIntensity;
        double delta;
        boolean applicable = false;
        boolean hasIndPlan;
        boolean isOutsourced = false;
        double percentageForPeriod = 0.0;
        String status = "";
        String uom = "";
        double uomFact = 0.0;
        double uomPlan = 0.0;
        String customerValue = "";
        String contractValue = "";
        String requestValue = "";
        String projectValue = "";
        String previousTaskName = "";
        String currentTaskName;
        double totalTaskIntensityForPeriod = 0.0;
        TaskEntity task = null;
        for (Works work : worksBook.getWorkslist()) {
            currentTaskName = work.getDesignation();
            if (previousTaskName.isEmpty()) {
                previousTaskName = work.getDesignation();
                task = taskCache.computeIfAbsent(previousTaskName, key ->
                        taskRepository.findByTaskNumber(key).orElse(null)
                );

            }
            if (!currentTaskName.equalsIgnoreCase(previousTaskName) && !previousTaskName.isEmpty()) {
                addTaskTotal(percentageForPeriod, isOutsourced, status, uom, uomFact, uomPlan, customerValue, contractValue, requestValue, projectValue, nextSheet, ti, totalTaskIntensityForPeriod, countReceive, countExecute, countEscort, countCheck,
                        countApprove, String.valueOf(countPaIntensity), String.valueOf(countTzIntensity), applicable);
                resetStagesValues();
                previousTaskName = currentTaskName;
                task = taskCache.computeIfAbsent(previousTaskName, key ->
                        taskRepository.findByTaskNumber(key).orElse(null)
                );
                ++ti;
                ++ti;
            }
            if (task != null) {
                Row rowTask = nextSheet.createRow(ti);
                System.out.println("nextSheet");
                /* Column 1: Num */
                setCellValueAndStyle(rowTask, 1, work.getNum(), cellStyle);
                System.out.println("num");
                /* Column 2: Designation */
                setCellValueAndStyle(rowTask, 2, work.getDesignation(), cellStyle5);
                System.out.println("Designation");
                // Column 3: User Full Name
                setCellValueAndStyle(rowTask, 3, work.getUser_fullname(), cellStyle5);
                System.out.println("Fullname");
                // Column 4: User ID (formatted to 4 digits)
                System.out.println(work.getUser_id());
                String userNumber = work.getUser_id();
                System.out.println("userNumber");
                String userNumberStr = userNumber.matches("^\\D.*")
                        ? userNumber
                        : String.format("%04d", Integer.parseInt(userNumber));
                System.out.println("userNumberStr");
                setCellValueAndStyle(rowTask, 4, userNumberStr, cellStyle);

                // Column 5: Stage Receive
                double stageReceive = handleNull(work.getStage_recieve(), "0.0");
                setCellValueAndStyle(rowTask, 5, stageReceive, cellStyle2);

                // Column 6: Stage Execute with conditional styling
                double stageExecute = handleNull(work.getStage_execute(), "0.0");
                double paIntensity = handleNull(work.getPa_intensity(), "0.0");
                double tzIntensity = handleNull(work.getTz_intensity(), "0.0");
                Cell cell6 = rowTask.createCell(6);
                cell6.setCellValue(stageExecute);
                cell6.setCellStyle((paIntensity - stageExecute) >= 0 ? cellStyle2 : cellStyle13);
                System.out.println("isOutsourced");
                // Column 7: Outsource / PA Intensity
                isOutsourced = task.getTaskOut() != null && task.getTaskOut();
                if (!isOutsourced) {
                    setCellValueAndStyle(rowTask, 7, "-", cellStyle3);
                } else {
                    setCellValueAndStyle(rowTask, 7, work.getPa_intensity(), cellStyle2);
                }

                // Column 8: Stage Escort
                double stageEscort = handleNull(work.getStage_escort(), "0.0");
                setCellValueAndStyle(rowTask, 8, stageEscort, cellStyle2);

                // Column 9: Stage Check
                double stageCheck = handleNull(work.getStage_check(), "0.0");
                setCellValueAndStyle(rowTask, 9, stageCheck, cellStyle2);

                // Column 10: Stage Approve
                double stageApprove = handleNull(work.getStage_approve(), "0.0");
                setCellValueAndStyle(rowTask, 10, stageApprove, cellStyle2);

                // Column 11: Status ID with conditional styling
                status = task.getStatusId().getStatusName();
                System.out.println("status");
                Cell cell11 = rowTask.createCell(11);
                cell11.setCellValue(status);
                switch (status) {
                    case "утверждено":
                        cell11.setCellStyle(cellStyle8);
                        break;
                    case "в работе":
                        cell11.setCellStyle(cellStyle9);
                        break;
                    case "проверено":
                        cell11.setCellStyle(cellStyle11);
                        break;
                    case "выполнено":
                        cell11.setCellStyle(cellStyle10);
                        break;
                    case "в ожидании":
                        cell11.setCellStyle(cellStyle12);
                        break;
                }
                System.out.println("uom");
                // Store UOM values for later use
                // Column 12: UOM and UOM Plan
                uomPlan = handleNull(String.valueOf(task.getTaskUnitPlan()), "0.0");
                String uomValue = (task.getTaskUomId() != null ? task.getTaskUomId().getTaskUomName() : "N/A") + ": " + uomPlan;
                setCellValueAndStyle(rowTask, 12, uomValue, cellStyle2);
                // Column 13: UOM Fact
                uomFact = handleNull(String.valueOf(task.getTaskUnitFact()), "0.0");
                setCellValueAndStyle(rowTask, 13, uomFact, cellStyle2);
                System.out.println("ratio");
                // Column 14: Ratio of UOM Fact to UOM Plan (guarding against division by zero)
                double ratio = (uomPlan > 0) ? uomFact / uomPlan : 0;
                setCellValueAndStyle(rowTask, 14, ratio, cellStyle17);


                hasIndPlan = task.getHasIndPlan() != null && task.getHasIndPlan();
                applicable = isTaskInApplicableStatus(status);
                System.out.println("applicable");
                // Compute total task intensity based on outsourcing.
                double totalTaskIntensity = isOutsourced
                        ? handleNull(String.valueOf(Double.parseDouble(work.getAll_time_intensity()) + paIntensity), "0.0")
                        : handleNull(work.getAll_time_intensity(), "0.0");
                System.out.println("totalTaskIntensity");
                totalTaskIntensityForPeriod = isOutsourced
                        ? handleNull(String.valueOf(Double.parseDouble(work.getAll_time_intensity_for_period()) + paIntensity), "0.0")
                        : handleNull(work.getAll_time_intensity_for_period(), "0.0");
                System.out.println("totalTaskIntensityForPeriod");
                if (totalTaskIntensityForPeriod != 0.0) {
                    percentageForPeriod = (100 / (totalTaskIntensity / totalTaskIntensityForPeriod)) / 100;
                } else {
                    percentageForPeriod = 0.0;
                }
                // Set column 15 and 16
                System.out.println("hasIndPlan");
                if (hasIndPlan) {
                    // Set plan intensity values even though the sum is computed differently.
                    planIntensity = handleNull(work.getPlan_intensity(), "0.0");
                    setCellValueAndStyle(rowTask, 15, planIntensity, cellStyle2);
                    planIntensityOut = handleNull(work.getPlan_intensity_out(), "0.0");
                    setCellValueAndStyle(rowTask, 16, planIntensityOut, cellStyle2);
                } else {
                    setCellValueAndStyle(rowTask, 15, "-", cellStyle3);
                    setCellValueAndStyle(rowTask, 16, "-", cellStyle3);
                }

                // Set column 17
                sumIntensityInd = stageReceive + stageExecute + stageEscort + stageCheck + stageApprove;
                setCellValueAndStyle(rowTask, 17, sumIntensityInd, cellStyle2);
                System.out.println("hasIndPlan && applicable");
                // Set columns 19 and 20 (Ratio and Delta) based on whether an individual plan exists.
                if (hasIndPlan && applicable) {
                    System.out.println("intensityRatioInd");
                    // Compute Ratio: avoid division-by-zero.
                    double intensityRatioInd = (sumIntensityInd != 0.0) ? planIntensityOut / sumIntensityInd : sumIntensityInd;
                    Cell intensityIndCell = rowTask.createCell(18);
                    intensityIndCell.setCellValue(intensityRatioInd);
                    setCellStyleConditionally(rowTask, 18, intensityRatioInd, cellStyle16, cellStyle13, cellStyle2);
                    System.out.println("rowTask");
                    // Compute Delta.
                    delta = planIntensityOut - sumIntensityInd;
                    Cell deltaCell = rowTask.createCell(19);
                    deltaCell.setCellValue(delta);
                    deltaCell.setCellStyle(delta > 0 ? cellStyle2 : cellStyle6);
                } else {
                    // No applicable and No individual plan exists.
                    setCellValueAndStyle(rowTask, 18, "-", cellStyle3);
                    setCellValueAndStyle(rowTask, 19, "-", cellStyle3);
                }

                countPaIntensity = paIntensity;
                countTzIntensity = tzIntensity;
                setCellValueAndStyle(rowTask, 20, percentageForPeriod, cellStyle17);

                // Process columns 21 to 24: Customer, Contract, Request, and Project.
                setCellValueAndStyle(rowTask, 21, work.getCustomer(), cellStyle5);
                setCellValueAndStyle(rowTask, 22, work.getContract(), cellStyle5);
                setCellValueAndStyle(rowTask, 23, work.getRequest(), cellStyle5);
                setCellValueAndStyle(rowTask, 24, work.getProject(), cellStyle5);

                // Store values in variables for further processing if needed.
                customerValue = work.getCustomer();
                contractValue = work.getContract();
                requestValue = work.getRequest();
                projectValue = work.getProject();

                countReceive += handleNull(work.getStage_recieve(), "0.0");
                countExecute += handleNull(work.getStage_execute(), "0.0");
                countEscort += handleNull(work.getStage_escort(), "0.0");
                countCheck += handleNull(work.getStage_check(), "0.0");
                countApprove += handleNull(work.getStage_approve(), "0.0");
                ti++;

            }
        }
        if (!worksBook.getWorkslist().isEmpty()) {
            addTaskTotal(percentageForPeriod, isOutsourced, status, uom, uomFact, uomPlan, customerValue, contractValue, requestValue, projectValue, nextSheet, ti, totalTaskIntensityForPeriod, countReceive, countExecute, countEscort, countCheck,
                    countApprove, String.valueOf(countPaIntensity), String.valueOf(countTzIntensity), applicable);
        }
    }


    private void addUserTasksTotal(boolean isOutsource, Sheet sheet, int row, double adm, double boln, double otpusk, double study, double idle,
                                   double countSpent, double countReceive, double countExecute, double countEscort,
                                   double countCheck, double countApprove, String pa, String tz) {

        Row taskRow = sheet.createRow(row);

        // Basic Information
        setCellValueAndStyle(taskRow, 2, previousUserId, cellStyle);
        setCellValueAndStyle(taskRow, 3, previousUserFullName, cellStyle5);
        setCellValueAndStyle(taskRow, 4, "TOTAL", cellStyle);
        setCellValueAndStyle(taskRow, 5, countReceive, cellStyle2);
        setCellValueAndStyle(taskRow, 6, countExecute, cellStyle2);
        if (!isOutsource) {
            setCellValueAndStyle(taskRow, 7, "-", cellStyle3);
        } else {
            setCellValueAndStyle(taskRow, 7, pa, cellStyle2);
        }
        setCellValueAndStyle(taskRow, 7, 0, cellStyle2);
        setCellValueAndStyle(taskRow, 8, countEscort, cellStyle2);
        setCellValueAndStyle(taskRow, 9, countCheck, cellStyle2);
        setCellValueAndStyle(taskRow, 10, countApprove, cellStyle2);

        // Placeholder Cells ("-") for columns 11-14
        for (int col = 11; col <= 14; col++) {
            setCellValueAndStyle(taskRow, col, "-", cellStyle3);
        }

        // PA & TZ Intensity
  /*      setCellValueAndStyle(taskRow, 15, Double.parseDouble(pa), cellStyle2);
        setCellValueAndStyle(taskRow, 16, Double.parseDouble(tz), cellStyle2);*/
        setCellValueAndStyle(taskRow, 15, "-", cellStyle3);
        setCellValueAndStyle(taskRow, 16, "-", cellStyle3);
        setCellValueAndStyle(taskRow, 17, countSpent + adm + boln + otpusk + idle + study, cellStyle2);
        double average = countSpent != 0.0 ? weightInd / countSpentOfApprovedInd : 0.0;
        setCellValueAndStyle(taskRow, 18, average, getIntensityCellStyle(average, countSpentOfApprovedInd, cellStyle16, cellStyle13, cellStyle2));
        double delta = Double.parseDouble(tz) - countSpent;
        average = countSpent != 0.0 ? weight / countSpentOfApproved : 0.0;
        // Set Intensity Ratio and Delta
        setCellValueAndStyle(taskRow, 19, average, getIntensityCellStyle(average, countSpentOfApproved, cellStyle16, cellStyle13, cellStyle2));
        setCellValueAndStyle(taskRow, 20, delta, cellStyle2);
    }

    private void addTaskTotal(double percentageForPeriod, boolean isOutsource,
                              String status, String uom, double uomFact, double uomPlan, String customerValue,
                              String contractValue, String requestValue, String projectValue, Sheet sheet, int row,
                              double countSpent, double countReceive, double countExecute, double countEscort, double countCheck,
                              double countApprove, String pa, String tz, boolean applicable) {
        System.out.println("TaskTotal");
        Row taskRow = sheet.createRow(row);

        // Basic Information
        setCellValueAndStyle(taskRow, 4, "TOTAL", cellStyle);
        setCellValueAndStyle(taskRow, 5, countReceive, cellStyle2);
        setCellValueAndStyle(taskRow, 6, countExecute, cellStyle2);
        if (!isOutsource) {
            setCellValueAndStyle(taskRow, 7, "-", cellStyle3);
        } else {
            setCellValueAndStyle(taskRow, 7, pa, cellStyle2);
        }
        setCellValueAndStyle(taskRow, 8, countEscort, cellStyle2);
        setCellValueAndStyle(taskRow, 9, countCheck, cellStyle2);
        setCellValueAndStyle(taskRow, 10, countApprove, cellStyle2);

        // Status
        setCellValueAndStyle(taskRow, 11, status, getStatusCellStyle(status, cellStyle8, cellStyle9, cellStyle11, cellStyle10, cellStyle12));

        // UOM Calculations
        try {
            double uomRatio = (uomPlan > 0) ? uomFact / uomPlan : 0;
            setCellValueAndStyle(taskRow, 12, uom + ": " + uomPlan, cellStyle2);
            setCellValueAndStyle(taskRow, 13, uomFact, cellStyle2);
            setCellValueAndStyle(taskRow, 14, uomRatio, cellStyle17);

            // PA & TZ Intensity
            setCellValueAndStyle(taskRow, 15, Double.parseDouble(pa), cellStyle2);
            setCellValueAndStyle(taskRow, 16, Double.parseDouble(tz), cellStyle2);
            setCellValueAndStyle(taskRow, 17, countSpent, cellStyle2);
        } catch (NumberFormatException e) {
            log.error(e.getMessage());
        }
        if (applicable) {
            double tzValue = Double.parseDouble(tz);
            double intensityRatio = (countSpent != 0.0) ? tzValue / countSpent : countSpent;
            double delta = tzValue - countSpent;
            System.out.println("applicable");
            // Set Intensity Ratio and Delta
            setCellValueAndStyle(taskRow, 18, intensityRatio, getIntensityCellStyle(intensityRatio, countSpent, cellStyle16, cellStyle13, cellStyle2));
            setCellValueAndStyle(taskRow, 19, delta, cellStyle2);
        } else {
            // Not Applicable (-)
            setCellValueAndStyle(taskRow, 18, "-", cellStyle3);
            setCellValueAndStyle(taskRow, 19, "-", cellStyle3);
        }
        setCellValueAndStyle(taskRow, 20, percentageForPeriod, cellStyle17);
        // Customer, Contract, Request, and Project Values
        setCellValueAndStyle(taskRow, 21, customerValue, cellStyle5);
        setCellValueAndStyle(taskRow, 22, contractValue, cellStyle5);
        setCellValueAndStyle(taskRow, 23, requestValue, cellStyle5);
        setCellValueAndStyle(taskRow, 24, projectValue, cellStyle5);
    }

    private void resetStagesValues() {
        countReceive = 0;
        countExecute = 0;
        countEscort = 0;
        countCheck = 0;
        countApprove = 0;
    }

    private void generatePeriodReport(Workbook wb, Sheet sheet, LocalDate viewStart) {
        // Contracts
        int j = 2;
        int startRow = 3;

        for (ResourceReportContractCustomer resourceReportContractCustomer : dataSelect) {
            contractNumber = resourceReportContractCustomer.getContractNumber();
            customer = resourceReportContractCustomer.getCustomerName();
            Sheet nextSheet = wb.cloneSheet(wb.getSheetIndex(originalSheet));
            wb.setSheetName(wb.getSheetIndex(nextSheet), contractNumber.replace("/", "-"));


            int i = 3;
            resetStagesValues();
            resetCounts();
            double countOutsource = 0;
            double countDelta = 0;


            try {
                worksBook.fillPeriodReportCollectionDB(contractNumber, startDate.getValue(), endDate.getValue(), viewStart);
            } catch (SQLException e) {
                log.error(e.getMessage());
            }

            for (Works work : worksBook.getWorkslist()) {
                Row row = nextSheet.createRow(i);
                // Integer & String values
                int num = Integer.parseInt(work.getNum());
                String outsource = work.getOutsource();
                String statusId = work.getStatus_id();
                String uomText = work.getUom() + ": " + work.getUom_plan();
                // Parsed Double values
                double paIntensity = handleNull(work.getPa_intensity(), "0.0");
                double tzIntensity = handleNull(work.getTz_intensity(), "0.0");
                double stageReceive = handleNull(work.getStage_recieve(), "0.0");
                double stageExecute = handleNull(work.getStage_execute(), "0.0");
                double stageEscort = handleNull(work.getStage_escort(), "0.0");
                double stageCheck = handleNull(work.getStage_check(), "0.0");
                double stageApprove = handleNull(work.getStage_approve(), "0.0");
                double uomP = handleNull(work.getUom_plan(), "0.0");
                double uomF = handleNull(work.getUom_fact(), "0.0");
                // Set values and styles
                setCellValueAndStyle(row, 1, num, cellStyle);
                setCellValueAndStyle(row, 2, work.getCustomer(), cellStyle);
                setCellValueAndStyle(row, 3, work.getContract(), cellStyle);
                setCellValueAndStyle(row, 4, work.getRequest(), cellStyle);
                setCellValueAndStyle(row, 5, work.getTechAct(), cellStyle5);
                setCellValueAndStyle(row, 6, work.getDesignation(), cellStyle5);
                setCellValueAndStyle(row, 7, stageReceive, cellStyle2);
                setCellValueAndStyle(row, 8, stageExecute, (paIntensity - stageExecute) >= 0 ? cellStyle2 : cellStyle13);
                setCellValueAndStyle(row, 10, stageEscort, cellStyle2);
                setCellValueAndStyle(row, 11, stageCheck, cellStyle2);
                setCellValueAndStyle(row, 12, stageApprove, cellStyle2);
                setCellValueAndStyle(row, 14, uomText, cellStyle2);
                setCellValueAndStyle(row, 15, uomF, cellStyle2);
                setCellValueAndStyle(row, 16, uomP > 0 ? uomF / uomP : 0, cellStyle17);
                setCellValueAndStyle(row, 17, paIntensity, cellStyle2);
                setCellValueAndStyle(row, 18, tzIntensity, cellStyle2);
                // Calculate outsourcing
                boolean isOutsourced = "t".equals(work.getOutsource());
                if (!isOutsourced) {
                    setCellValueAndStyle(row, 9, "-", cellStyle3);
                } else {
                    setCellValueAndStyle(row, 9, paIntensity, cellStyle2);
                    countOutsource += paIntensity;
                }

                // Calculate sum intensity
                double sum_intensity = /*outsource.equals("f") ?*/ stageReceive + stageExecute + stageEscort + stageCheck + stageApprove + paIntensity;
                //  : stageReceive + paIntensity + stageEscort + stageCheck + stageApprove;

                setCellValueAndStyle(row, 19, sum_intensity, cellStyle2);

                // Set ratio & style
                double intensityRatio = (sum_intensity != 0) ? tzIntensity / sum_intensity : 0;
                setCellValueAndStyle(row, 20, intensityRatio, intensityRatio >= 1 ? cellStyle16 :
                        (intensityRatio > 0 ? cellStyle13 : cellStyle2));

                // Calculate delta
                double delta = tzIntensity - sum_intensity;
                setCellValueAndStyle(row, 21, delta, delta > 0 ? cellStyle2 : cellStyle6);

                // Status ID Styling using Map
                Map<String, CellStyle> statusStyles = new HashMap<>();
                statusStyles.put("утверждено", cellStyle8);
                statusStyles.put("в работе", cellStyle9);
                statusStyles.put("проверено", cellStyle11);
                statusStyles.put("выполнено", cellStyle10);
                statusStyles.put("в ожидании", cellStyle12);

                CellStyle statusStyle = statusStyles.getOrDefault(statusId, cellStyle);
                setCellValueAndStyle(row, 13, statusId, statusStyle);

                // Update counts
                countPaIntensity += paIntensity;
                countTzIntensity += tzIntensity;
                countReceive += stageReceive;
                countExecute += stageExecute;
                countEscort += stageEscort;
                countCheck += stageCheck;
                countApprove += stageApprove;
                countSpent += sum_intensity;
                countDelta += delta;

                i++;
            }
            Row row = nextSheet.createRow(i + 1);


            // Set total text
            setCellValueAndStyle(row, 6, "TOTAL", cellStyle);
            // Set numeric values
            String formula = getSumFormula(startRow, row.getRowNum() - 1, 7);
            setCellValueAndStyleAndFormula(row, 7, countReceive, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 8);
            setCellValueAndStyleAndFormula(row, 8, countExecute, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 9);
            setCellValueAndStyleAndFormula(row, 9, countOutsource, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 10);
            setCellValueAndStyleAndFormula(row, 10, countEscort, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 11);
            setCellValueAndStyleAndFormula(row, 11, countCheck, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 12);
            setCellValueAndStyleAndFormula(row, 12, countApprove, cellStyle2, formula);

            // Set placeholders for columns 13 to 16
            for (int col = 13; col <= 16; col++) {
                setCellValueAndStyle(row, col, "-", cellStyle3);
            }

            formula = getSumFormula(startRow, row.getRowNum() - 1, 17);
            setCellValueAndStyleAndFormula(row, 17, countPaIntensity, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 18);
            setCellValueAndStyleAndFormula(row, 18, countTzIntensity, cellStyle2, formula);
            formula = getSumFormula(startRow, row.getRowNum() - 1, 19);
            setCellValueAndStyleAndFormula(row, 19, countSpent, cellStyle2, formula);

            // Calculate intensity ratio
            double intensityRatio = (countSpent != 0) ? countTzIntensity / countSpent : 0;

            if (countSpent != 0) {
                formula = getKFormula(row, 20);
                setCellValueAndStyleAndFormula(row, 20, intensityRatio, getIntensityCellStyle(intensityRatio, countSpent, cellStyle16, cellStyle13, cellStyle2), formula);
            } else {
                setCellValueAndStyle(row, 20, intensityRatio, getIntensityCellStyle(intensityRatio, countSpent, cellStyle16, cellStyle13, cellStyle2));

            }
            // Set delta value
            formula = getDeltaFormula(row, 19);
            setCellValueAndStyleAndFormula(row, 21, countDelta, cellStyle2, formula);

            // --------------------------------------------------
            // First Sheet
            Row firstSheetRow = sheet.createRow(j);

            // Create HashMap for cell values
            HashMap<Integer, Object> cellValues = getIntegerObjectHashMap(j, countOutsource, countDelta);
            // Create HashMap for styles
            HashMap<Integer, CellStyle> cellStyles = new HashMap<>();
            cellStyles.put(1, cellStyle);
            cellStyles.put(2, cellStyle5);
            cellStyles.put(3, cellStyle5);
            cellStyles.put(4, cellStyle2);
            cellStyles.put(5, cellStyle2);
            cellStyles.put(6, cellStyle2);
            cellStyles.put(7, cellStyle2);
            cellStyles.put(8, cellStyle2);
            cellStyles.put(9, cellStyle);
            cellStyles.put(10, cellStyle2);
            cellStyles.put(11, cellStyle2);
            cellStyles.put(12, cellStyle2);
            cellStyles.put(13, cellStyle2);
            cellStyles.put(15, cellStyle2);

            // Loop through the maps and set values
            for (Integer col : cellValues.keySet()) {
                setCellValueAndStyle(firstSheetRow, col, cellValues.get(col), cellStyles.get(col));
            }

            j++;

            countFullFact += countSpent;
            countFullOutsource += countOutsource;
            countFullDelta += countDelta;

        }
        // Then create the rows:
        createSummaryRow(sheet, j + 1, "Работы по бэк-офису", countAdm, cellStyle14, cellStyle2);
        createSummaryRow(sheet, j + 2, "Больничный", countBoln, cellStyle14, cellStyle2);
        createSummaryRow(sheet, j + 3, "Обучение", countStudy, cellStyle14, cellStyle2);
        createSummaryRow(sheet, j + 4, "Отпуск", countOtpusk, cellStyle14, cellStyle2);
        createSummaryRow(sheet, j + 5, "IDLE", count_idle, cellStyle14, cellStyle2);
        Row total = sheet.createRow(j + 7);
        setCellValueAndStyle(total, 11, TOTAL, cellStyle14);
        setCellValueAndStyle(total, 12, countFullFact, cellStyle2);
        setCellValueAndStyle(total, 13, countFullOutsource, cellStyle2);
        setCellValueAndStyle(total, 15, countFullDelta, cellStyle2);


        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);
        sheet.autoSizeColumn(5);
        sheet.autoSizeColumn(6);
        sheet.autoSizeColumn(7);
        sheet.autoSizeColumn(8);
        sheet.autoSizeColumn(9);
        sheet.autoSizeColumn(10);
        sheet.autoSizeColumn(11);
        sheet.autoSizeColumn(12);
        sheet.autoSizeColumn(13);
        sheet.autoSizeColumn(15);
    }

    private static String getSumFormula(int startRow, int endRow, int cellIndex) {
        // Convert the indices to A1-style references
        String startCellRef = new CellReference(startRow, cellIndex).formatAsString();
        String endCellRef = new CellReference(endRow, cellIndex).formatAsString();

        // Construct the formula string
        return "SUBTOTAL(9," + startCellRef + ":" + endCellRef + ")";
    }

    private static String getKFormula(Row row, int cellIndex) {
        String columnLetter1 = CellReference.convertNumToColString(cellIndex - 1);
        String columnLetter2 = CellReference.convertNumToColString(cellIndex - 2);
        return columnLetter2 + (row.getRowNum() + 1) + "/" + columnLetter1 + (row.getRowNum() + 1);
    }

    private static String getDeltaFormula(Row row, int cellIndex) {
        String columnLetter1 = CellReference.convertNumToColString(cellIndex);
        String columnLetter2 = CellReference.convertNumToColString(cellIndex - 1);
        return columnLetter2 + (row.getRowNum() + 1) + "-" + columnLetter1 + (row.getRowNum() + 1);
    }


    private HashMap<Integer, Object> getIntegerObjectHashMap(int j, double countOutsource, double countDelta) {
        HashMap<Integer, Object> cellValues = new HashMap<>();
        cellValues.put(1, j - 1);
        cellValues.put(2, customer);
        cellValues.put(3, contractNumber);
        cellValues.put(4, countReceive);
        cellValues.put(5, countExecute);
        cellValues.put(6, countEscort);
        cellValues.put(7, countCheck);
        cellValues.put(8, countApprove);
        cellValues.put(9, "-");
        cellValues.put(10, countPaIntensity);
        cellValues.put(11, countTzIntensity);
        cellValues.put(12, countSpent);
        cellValues.put(13, countOutsource);
        cellValues.put(15, countDelta);
        return cellValues;
    }

    private void resetCounts() {
        countPaIntensity = 0;
        countTzIntensity = 0;
        countSpent = 0;

    }

    private void getDataActivity(Workbook wb, LocalDate viewStart) {
        System.out.println("fillUserResourceReportCollectionDB");
        try {
            userState.fillUserResourceReportCollectionDB(startDate.getValue(), endDate.getValue(), viewStart);
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
        List<ResourceReportActivityAbstract> dataActivity;
        List<ResourceReportActivityReqAbstract> dataActivityReq;
        Map<ResourceReportActivityAbstract, Double> dataActivityTotal = new TreeMap<>();
        Map<ResourceReportActivityReqAbstract, Double> dataActivityReqTotal = new TreeMap<>();
        if (isManager) {
            dataActivity = resourceReportActivityPmRepository.findByUserIdAndDailyWorkDateBetween(who_id, startDate.getValue(), endDate.getValue());
            dataActivity.addAll(resourceReportActivityLatestPmRepository.findByUserIdAndDailyWorkDateBetween(who_id, viewStart, endDate.getValue()));
            dataActivityReq = resourceReportActivityReqPmRepository.findByUserIdAndDailyWorkDateBetween(who_id, startDate.getValue(), endDate.getValue());
            dataActivityReq.addAll(resourceReportActivityReqLatestPmRepository.findByUserIdAndDailyWorkDateBetween(who_id, viewStart, endDate.getValue()));
        } else {
            dataActivity = resourceReportActivityRepository.findByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
            dataActivity.addAll(resourceReportActivityLatestRepository.findByDailyWorkDateBetween(viewStart, endDate.getValue()));
            dataActivityReq = resourceReportActivityReqRepository.findByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
            dataActivityReq.addAll(resourceReportActivityReqLatestRepository.findByDailyWorkDateBetween(viewStart, endDate.getValue()));
        }
        for (ResourceReportActivityAbstract resourceReportActivityAbstract : dataActivity) {
            dataActivityTotal.computeIfPresent(resourceReportActivityAbstract, (key, oldValue) -> oldValue + resourceReportActivityAbstract.getTotalIntensity().doubleValue());
            dataActivityTotal.putIfAbsent(resourceReportActivityAbstract, resourceReportActivityAbstract.getTotalIntensity().doubleValue());
        }
        for (ResourceReportActivityReqAbstract resourceReportActivityReqAbstract : dataActivityReq) {
            dataActivityReqTotal.computeIfPresent(resourceReportActivityReqAbstract, (key, oldValue) -> oldValue + resourceReportActivityReqAbstract.getTotalIntensity().doubleValue());
            dataActivityReqTotal.putIfAbsent(resourceReportActivityReqAbstract, resourceReportActivityReqAbstract.getTotalIntensity().doubleValue());
        }
        System.out.println("dataActivityTotal: " + dataActivityTotal);
        System.out.println("dataActivityReqTotal: " + dataActivityReqTotal);


        // Активность по проектам --- заголовки проектов

        Sheet userSheet = wb.getSheetAt(1);
        Row rowHead = userSheet.getRow(1);

        int i = 1;
        int p = 2;
        int o = 0;
        int r = 0;

        // Process dataProjects header cells on rowHead.
        for (int z = 0; z < dataProjects.size(); z++) {
            String headerValue = dataProjects.get(z).getCustomerName() + "\n " +
                    dataProjects.get(z).getContractNumber() + "\n" +
                    dataProjects.get(z).getProjectName();
            setCellValueAndStyle(rowHead, z + 4, headerValue, cellStyle15);
            o = z; // 'o' will be the index of the last processed project.
        }
        // Set additional header cells for rowHead.
        setCellValueAndStyle(rowHead, o + 5, "Проектная\nработа", cellStyle15);
        setCellValueAndStyle(rowHead, o + 6, "Работы по бек-\nофису", cellStyle15);
        setCellValueAndStyle(rowHead, o + 7, "Больничный", cellStyle15);
        setCellValueAndStyle(rowHead, o + 8, "Обучение", cellStyle15);
        setCellValueAndStyle(rowHead, o + 9, "Отпуск", cellStyle15);
        setCellValueAndStyle(rowHead, o + 10, "IDLE", cellStyle15);
        setCellValueAndStyle(rowHead, o + 11, TOTAL, cellStyle15);

        // Активность по заявкам --- заголовки заявок

        Sheet reqSheet = wb.getSheetAt(2);
        Row rowReqHead = reqSheet.getRow(1);

        // Process dataRequests header cells on rowReqHead.
        dataRequests = dataRequests.stream().filter(v -> dataActivityReq.stream().map(ResourceReportActivityReqAbstract::getRequestId).anyMatch(requestId -> requestId.equals(v.getRequestId()))).collect(Collectors.toList());
        for (int y = 0; y < dataRequests.size(); y++) {
            String headerValue = dataRequests.get(y).getCustomerName() + "\n" +
                    dataRequests.get(y).getContractNumber() + "\n" +
                    dataRequests.get(y).getRequestNumber();
            setCellValueAndStyle(rowReqHead, y + 4, headerValue, cellStyle15);
            r = y; // 'r' will be the index of the last processed request.
        }


        setCellValueAndStyle(rowReqHead, r + 5, TOTAL, cellStyle15);
        for (UserState userState : userState.getUserstatelist()) {
            // Активность по проектам
            Row row = userSheet.createRow(p);
            setCellValueAndStyle(row, 1, i, cellStyle);
            setCellValueAndStyle(row, 2, userState.getUser_id(), cellStyle);
            setCellValueAndStyle(row, 3, userState.getUser_fio(), cellStyle5);
            for (int l = 0; l < dataProjects.size(); l++) {
                boolean found = false;
                for (Map.Entry<ResourceReportActivityAbstract, Double> resourceReportActivity : dataActivityTotal.entrySet()) {
                    boolean isUserMatch = resourceReportActivity.getKey().getUserIdNumber().equals(userState.getUser_id());
                    boolean isProjectMatch = resourceReportActivity.getKey().getProjectId().equals(dataProjects.get(l).getProjectId());
                    if (isUserMatch && isProjectMatch) {
                        double intensity = handleNull(String.valueOf(resourceReportActivity.getValue()), "0.0");
                        setCellValueAndStyle(row, l + 4, intensity, cellStyle16);
                        found = true;
                        break;
                    }

                }
                // If no matching dataActivity was found, set a default value
                if (!found) {
                    setCellValueAndStyle(row, l + 4, 0.0, cellStyle2);
                }

                // project stage sum
            }
            setCellValueAndStyle(row, o + 5, handleNull(userState.getStage_project(), "0.0"), cellStyle2);

            // non project stage sum
            setCellValueAndStyle(row, o + 6, handleNull(userState.getStage_adm(), "0.0"), cellStyle2);
            setCellValueAndStyle(row, o + 7, handleNull(userState.getStage_boln(), "0.0"), cellStyle2);
            setCellValueAndStyle(row, o + 8, handleNull(userState.getStage_study(), "0.0"), cellStyle2);
            setCellValueAndStyle(row, o + 9, handleNull(userState.getStage_otpusk(), "0.0"), cellStyle2);
            setCellValueAndStyle(row, o + 10, handleNull(userState.getStage_idle(), "0.0"), cellStyle2);

            // Calculate the total of all stages for the project row and set its cell
            double totalStages = handleNull(userState.getStage_project(), "0.0")
                    + handleNull(userState.getStage_adm(), "0.0")
                    + handleNull(userState.getStage_boln(), "0.0")
                    + handleNull(userState.getStage_study(), "0.0")
                    + handleNull(userState.getStage_otpusk(), "0.0")
                    + handleNull(userState.getStage_idle(), "0.0");
            setCellValueAndStyle(row, o + 11, totalStages, cellStyle2);

            // Активность по заявкам
            Row rowReq = reqSheet.createRow(p);
            setCellValueAndStyle(rowReq, 1, i, cellStyle);
            setCellValueAndStyle(rowReq, 2, userState.getUser_id(), cellStyle);
            setCellValueAndStyle(rowReq, 3, userState.getUser_fio(), cellStyle5);
            for (int l = 0; l < dataRequests.size(); l++) {
                boolean found = false;
                // Search through dataActivityReq for a matching user and request
                for (Map.Entry<ResourceReportActivityReqAbstract, Double> resourceReportActivityReq : dataActivityReqTotal.entrySet()) {
                    boolean isUserMatch = resourceReportActivityReq.getKey().getUserIdNumber().equals(userState.getUser_id());
                    boolean isRequestMatch = resourceReportActivityReq.getKey().getRequestId().toString().equals(
                            dataRequests.get(l).getRequestId().toString());
                    if (isUserMatch && isRequestMatch) {
                        double intensity = handleNull(String.valueOf(resourceReportActivityReq.getValue()), "0.0");
                        setCellValueAndStyle(rowReq, l + 4, intensity, cellStyle16);
                        found = true;
                        break;
                    }
                }
                // If no matching dataActivityReq was found, set a default value
                if (!found) {
                    setCellValueAndStyle(rowReq, l + 4, 0.0, cellStyle2);
                }
                // request stage sum and total
            }
            setCellValueAndStyle(rowReq, r + 5, handleNull(userState.getStage_request(), "0.0"), cellStyle2);

            p++;
            i++;

        }
        dataActivity.clear();
        dataActivityReq.clear();
        Row project = userSheet.createRow(p + 1);
        Row request = reqSheet.createRow(p + 1);

        for (int k = 0; k < dataProjects.size() + 7; k++) {
            String formula = getSumFormula(3, project.getRowNum() - 1, k + 4);
            setCellValueAndStyleAndFormula(project, k + 4, "-", cellStyle2, formula);
            userSheet.autoSizeColumn(k + 4);
        }


        for (int k = 0; k < dataRequests.size() + 1; k++) {
            String formula = getSumFormula(3, request.getRowNum() - 1, k + 4);
            setCellValueAndStyleAndFormula(request, k + 4, "-", cellStyle2, formula);
            reqSheet.autoSizeColumn(k + 4);
        }

        userSheet.autoSizeColumn(1);
        userSheet.autoSizeColumn(2);
        userSheet.autoSizeColumn(3);
        userSheet.autoSizeColumn(o + 5);
        userSheet.autoSizeColumn(o + 6);
        userSheet.autoSizeColumn(o + 7);
        userSheet.autoSizeColumn(o + 8);
        userSheet.autoSizeColumn(o + 9);
        userSheet.autoSizeColumn(o + 10);
        userSheet.autoSizeColumn(o + 11);

        reqSheet.autoSizeColumn(1);
        reqSheet.autoSizeColumn(2);
        reqSheet.autoSizeColumn(3);

    }

    private void getDataApproved() {
        if (isSuperUser || isAdmin || isAUP) {
            dataApproved = resourceReportApprovedSuperRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
        } else if (isManager) {
            dataApproved = resourceReportApprovedPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(startDate.getValue(), endDate.getValue(), who_id);
        } else if (isDepartmentHead || isLeadSpecialist) {
            dataApproved = resourceReportApprovedLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(who_id, startDate.getValue(), endDate.getValue(), who_id, startDate.getValue(), endDate.getValue());
        }

        StringBuilder notApprovedBuilder = new StringBuilder();

        for (ResourceReportApproved data : dataApproved) {
            if (data.getSheetMonth() == null
                    || !data.getLeadApprove()
                    || !data.getDepHeadApprove()
                    || !data.getManagerApprove()) {
                notApprovedBuilder.append("\n")
                        .append(data.getUserFullname())
                        .append(" за ")
                        .append(data.getWorkMonthYear());
            }
        }

        String notApproved = notApprovedBuilder.toString();

        TextArea textArea = new TextArea(notApproved);
        textArea.setEditable(false);
        textArea.setWrapText(true);

        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);

        GridPane expContent = new GridPane();
        expContent.setMaxWidth(Double.MAX_VALUE);
        expContent.add(textArea, 0, 1);
        alertController.show("Неутвержденные данные", null, "В отчете присутствуют данные, не проверенные ответственным руководителем. Отчет будет открыт после закрытия данного окна.\n\nДля просмотра деталей разверните форму ниже:", AlertController.AlertType.WARN, expContent);
        notApproved = "";
        textArea.setText("");

        if (isSuperUser || isAdmin || isAUP) {
            dataApprovedActive = resourceReportApprovedActiveSuperRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
        } else if (isManager) {
            dataApprovedActive = resourceReportApprovedActivePmRepository.findDistinctByDailyWorkDateBetweenAndUserId(startDate.getValue(), endDate.getValue(), who_id);
        } else if (isDepartmentHead || isLeadSpecialist) {
            dataApprovedActive = resourceReportApprovedActiveLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(who_id, startDate.getValue(), endDate.getValue(), who_id, startDate.getValue(), endDate.getValue());
        }

        String userTabels = "";

        for (int k = 0; k < dataApprovedActive.size(); k++) {
            if (!sdf.format(startDate.getValue()).equals(sdf.format(endDate.getValue()))) {
                if (dataApprovedActive.get(k).getWorkYear().equals(sdf.format(startDate.getValue()))) {

                    if (!userTabels.contains(dataApprovedActive.get(k).getUserFullname())) {
                        // Start the string with the user's full name.
                        StringBuilder userTablesBuilder = new StringBuilder(dataApprovedActive.get(k).getUserFullname());

                        // Get the start month from the startDate.
                        int startMonth = Integer.parseInt(sdf2.format(startDate.getValue()));

                        // Append each month from startMonth to December as a two-digit number.
                        for (int i1 = startMonth; i1 <= 12; i1++) {
                            userTablesBuilder.append(String.format(",%02d", i1));
                        }

                        // Convert the builder to a String and perform the replacement.
                        userTabels = userTablesBuilder.toString().replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                    } else {
                        userTabels = userTabels.replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                    }

                    if (k != dataApprovedActive.size() - 1) {
                        if (!dataApprovedActive.get(k).getUserFullname().equals(dataApprovedActive.get(k + 1).getUserFullname()) |
                                !dataApprovedActive.get(k).getWorkYear().equals(dataApprovedActive.get(k + 1).getWorkYear())) {
                            notApproved =
                                    (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                        }
                    } else {
                        notApproved = (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                    }
                } else if (dataApprovedActive.get(k).getWorkYear().equals(sdf.format(endDate.getValue()))) {
                    if (!userTabels.contains(dataApprovedActive.get(k).getUserFullname())) {
                        // Start with the user's full name.
                        StringBuilder userTablesBuilder = new StringBuilder(dataApprovedActive.get(k).getUserFullname());

                        // Parse the end month from the endDate.
                        int endMonth = Integer.parseInt(sdf2.format(endDate.getValue()));

                        // Loop from 1 up to the end month, appending each month formatted as two digits.
                        for (int i1 = 1; i1 <= endMonth; i1++) {
                            userTablesBuilder.append(String.format(",%02d", i1));
                        }

                        // Convert to a string and replace the work month with a comma.
                        userTabels = userTablesBuilder.toString().replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                    } else {
                        userTabels = userTabels.replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                    }

                    if (k != dataApprovedActive.size() - 1) {
                        if (!dataApprovedActive.get(k).getUserFullname().equals(dataApprovedActive.get(k + 1).getUserFullname()) |
                                !dataApprovedActive.get(k).getWorkYear().equals(dataApprovedActive.get(k + 1).getWorkYear())) {
                            notApproved =
                                    (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                        }
                    } else {
                        notApproved = (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                    }
                } else {
                    if (!userTabels.contains(dataApprovedActive.get(k).getUserFullname())) {
                        // Start with the user's full name.
                        StringBuilder userTablesBuilder = new StringBuilder(dataApprovedActive.get(k).getUserFullname());

                        // Append all months from 1 to 12 as two-digit numbers.
                        for (int u = 1; u <= 12; u++) {
                            userTablesBuilder.append(String.format(",%02d", u));
                        }

                        // Replace the work month with a comma.
                        userTabels = userTablesBuilder.toString().replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                    } else {
                        userTabels = userTabels.replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                    }

                    if (k != dataApprovedActive.size() - 1) {
                        if (!dataApprovedActive.get(k).getUserFullname().equals(dataApprovedActive.get(k + 1).getUserFullname()) |
                                !dataApprovedActive.get(k).getWorkYear().equals(dataApprovedActive.get(k + 1).getWorkYear())) {
                            notApproved =
                                    (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                        }
                    } else {
                        notApproved = (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                    }
                }
            } else {
                if (!userTabels.contains(dataApprovedActive.get(k).getUserFullname())) {
                    // Initialize with the user's full name.
                    StringBuilder userTablesBuilder = new StringBuilder(dataApprovedActive.get(k).getUserFullname());

                    // Parse start and end months from the dates.
                    int startMonth = Integer.parseInt(sdf2.format(startDate.getValue()));
                    int endMonth = Integer.parseInt(sdf2.format(endDate.getValue()));

                    // Append each month, formatted as a two-digit number.
                    for (int month = startMonth; month <= endMonth; month++) {
                        userTablesBuilder.append(String.format(",%02d", month));
                    }

                    // Replace the work month string with a comma.
                    userTabels = userTablesBuilder.toString().replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                } else {
                    userTabels = userTabels.replace(dataApprovedActive.get(k).getWorkMonth(), ",");
                }

                if (k != dataApprovedActive.size() - 1) {
                    if (!dataApprovedActive.get(k).getUserFullname().equals(dataApprovedActive.get(k + 1).getUserFullname()) |
                            !dataApprovedActive.get(k).getWorkYear().equals(dataApprovedActive.get(k + 1).getWorkYear())) {
                        notApproved = (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                    }
                } else {
                    notApproved = (notApproved + userTabels + "." + dataApprovedActive.get(k).getWorkYear() + "\n").replace(",,", "");
                }
            }
        }

        for (ResourceReportApprovedActive data : dataApprovedActive) {
            if (notApproved.contains(data.getUserFullname() + "." + sdf.format(startDate.getValue()))) {
                notApproved = notApproved.replace(data.getUserFullname() + "." + sdf.format(startDate.getValue()) + "\n", "");
            }

            if (notApproved.contains(data.getUserFullname() + "." + sdf.format(endDate.getValue()))) {
                notApproved = notApproved.replace(data.getUserFullname() + "." + sdf.format(endDate.getValue()) + "\n", "");
            }

            if (notApproved.contains(data.getUserFullname() + ",")) {
                notApproved = notApproved.replace(data.getUserFullname() + ",", data.getUserFullname() + " за ");
            }
        }

        textArea.setText(notApproved);
    }


    private Map<String, Double> getStringDoubleMap() {
        Map<String, Double> nonProjectActivities = new HashMap<>();
        nonProjectActivities.put("Работы по бэк-офису", handleNull(userState.getUserstatelist().get(0).getStage_adm(), "0.0"));
        nonProjectActivities.put("Больничный", handleNull(userState.getUserstatelist().get(0).getStage_boln(), "0.0"));
        nonProjectActivities.put("Обучение", handleNull(userState.getUserstatelist().get(0).getStage_study(), "0.0"));
        nonProjectActivities.put("Отпуск", handleNull(userState.getUserstatelist().get(0).getStage_otpusk(), "0.0"));
        nonProjectActivities.put("IDLE", handleNull(userState.getUserstatelist().get(0).getStage_idle(), "0.0"));
        return nonProjectActivities;
    }

    //Task
    private boolean isTaskInApplicableStatus(String status) {
        return status.equalsIgnoreCase("утверждено");
    }

    //Cells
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

    public HSSFCellStyle createCellStyleBlur(Workbook wb, short format, HorizontalAlignment alignment, VerticalAlignment verticalAlignment, BorderStyle borderStyle, IndexedColors fillColor, boolean wrapText) {
        HSSFCellStyle cellStyle = createCellStyle(wb, format, alignment, verticalAlignment, borderStyle, fillColor, wrapText);
        Font font = wb.createFont();
        font.setColor(IndexedColors.GREY_25_PERCENT.getIndex());
        cellStyle.setFont(font);
        return cellStyle;
    }

    private void createSummaryRow(Sheet sheet, int rowIndex, String label, double value, CellStyle labelStyle, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        setCellValueAndStyle(row, 11, label, labelStyle);
        setCellValueAndStyle(row, 12, value, valueStyle);
        setCellValueAndStyle(row, 15, 0 - value, valueStyle);
    }

    private void setCellStyleConditionally(Row row, int cellIndex, double intensityRatio, CellStyle styleGreaterEqualOne, CellStyle styleBetweenZeroOne, CellStyle styleZero) {
        if (intensityRatio >= 1) {
            row.getCell(cellIndex).setCellStyle(styleGreaterEqualOne);
        } else if (intensityRatio > 0) {
            row.getCell(cellIndex).setCellStyle(styleBetweenZeroOne);
        } else {
            row.getCell(cellIndex).setCellStyle(styleZero);
        }
    }

    /* Sets a cell value and applies a style*/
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

    /* Sets a cell value, applies a style and a formula*/
    private void setCellValueAndStyleAndFormula(Row row, int cellIndex, Object value, CellStyle style, String formula) {
        Cell cell = row.createCell(cellIndex);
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
        if (!formula.isEmpty()) {
            cell.setCellFormula(formula);
        }
    }

    private void initializeCellStyles(Workbook wb) {
        cellStyle = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle1 = createCellStyleBlur(wb, (short) 2, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle2 = createCellStyle(wb, (short) 2, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle3 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_YELLOW, false);
        cellStyle4 = createCellStyle(wb, (short) 2, HorizontalAlignment.RIGHT,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle5 = createCellStyle(wb, (short) 49, HorizontalAlignment.LEFT,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle6 = createCellStyle(wb, (short) 2, HorizontalAlignment.RIGHT,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_ORANGE, false);
        cellStyle8 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_GREEN, false);
        cellStyle9 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_YELLOW, false);
        cellStyle10 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_CORNFLOWER_BLUE, false);
        cellStyle11 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_TURQUOISE, false);
        cellStyle12 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.ORANGE, false);
        cellStyle13 = createCellStyle(wb, (short) 2, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_ORANGE, false);
        cellStyle14 = createCellStyle(wb, (short) 49, HorizontalAlignment.RIGHT,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle15 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.PALE_BLUE, true);
        cellStyle16 = createCellStyle(wb, (short) 2, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_GREEN, false);
        cellStyle17 = createCellStyle(wb, (short) 9, HorizontalAlignment.CENTER,
                VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle18 = createCellStyle(wb, (short) 49, HorizontalAlignment.LEFT,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.PALE_BLUE, true);
        cellStyle19 = createCellStyle(wb, (short) 2, HorizontalAlignment.RIGHT,
                VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.PALE_BLUE, false);
    }

    /*   Determines the appropriate cell style based on intensity ratio conditions*/
    private CellStyle getIntensityCellStyle(double ratio, double spent, CellStyle styleGreaterEqualOne, CellStyle styleBetweenZeroOne, CellStyle styleZero) {
        if (spent == 0 || ratio == 0) return styleZero;
        return (ratio >= 1) ? styleGreaterEqualOne : styleBetweenZeroOne;
    }

    //  Determines the appropriate cell style based on status.
    private CellStyle getStatusCellStyle(String status, CellStyle approved, CellStyle inProgress, CellStyle checked, CellStyle completed, CellStyle pending) {
        switch (status) {
            case "утверждено":
                return approved;
            case "в работе":
                return inProgress;
            case "проверено":
                return checked;
            case "выполнено":
                return completed;
            case "в ожидании":
                return pending;
            default:
                return approved; // Default to approved if unknown status
        }
    }

    private void createRowWithValues(Sheet sheet, int rowIndex, String userId, String userFullName, String activity, double value) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(2).setCellValue(userId);
        row.getCell(2).setCellStyle(cellStyle);
        row.createCell(3).setCellValue(userFullName);
        row.getCell(3).setCellStyle(cellStyle5);
        row.createCell(4).setCellValue(activity);
        row.getCell(4).setCellStyle(cellStyle18);
        row.createCell(17).setCellValue(value);
        row.getCell(17).setCellStyle(cellStyle19);
    }


    private String generateFileName() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String timeStamp = LocalDateTime.now().format(dtf);

        if (reportSwitch.isSelected()) {
            return "Ресурсный_отчет_на_" + endDate.getValue() + "_" + timeStamp + ".xls";
        } else if (reportSwitchForYear.isSelected()) {
            return "Ресурсный_отчет_на_" + yearBox.getValue() + "_год_" + timeStamp + ".xls";
        } else if (reportSwitchForHalfYear.isSelected()) {
            return "Ресурсный_отчет_на_" + halfyearBox.getValue() + "_полугодие_" + yearBox.getValue() + "_года_" + timeStamp + ".xls";
        } else if (reportSwitchForQuarter.isSelected()) {
            return "Ресурсный_отчет_на_" + quarterBox.getValue() + "_квартал_" + yearBox.getValue() + "_года_" + timeStamp + ".xls";
        } else if (reportSwitchForMonth.isSelected()) {
            return "Ресурсный_отчет_на_" + monthBox.getValue() + "_" + yearBox.getValue() + "_года_" + timeStamp + ".xls";
        } else if (reportSwitchForPeriod.isSelected()) {
            return "Ресурсный_отчет_c_" + startDate.getValue() + "_по_" + endDate.getValue() + "_" + timeStamp + ".xls";
        } else {
            throw new IllegalArgumentException("No report type selected");
        }
    }

    private String generateSheetName() {
        if (reportSwitch.isSelected()) {
            return String.valueOf(endDate.getValue());
        } else if (reportSwitchForYear.isSelected()) {
            return yearBox.getValue() + " год";
        } else if (reportSwitchForHalfYear.isSelected()) {
            return halfyearBox.getValue() + " полугодие " + yearBox.getValue() + " года";
        } else if (reportSwitchForQuarter.isSelected()) {
            return quarterBox.getValue() + " квартал " + yearBox.getValue() + " года";
        } else if (reportSwitchForMonth.isSelected()) {
            return monthBox.getValue() + " " + yearBox.getValue() + " года";
        } else if (reportSwitchForPeriod.isSelected()) {
            return startDate.getValue() + " по " + endDate.getValue();
        }
        return "Ресурсный отчет"; // Default name if no switch is selected
    }

    // Sheet

    private void removeExtraSheets(Workbook wb) {
        for (int i = wb.getNumberOfSheets() - 1; i > 5; i--) {
            wb.removeSheetAt(i);
        }
    }

    private void clearDataRows(Workbook wb) {
        for (Sheet sheet : wb) {
            int lastRowNum = sheet.getLastRowNum();
            for (int i = lastRowNum; i > 2; i--) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }
        }
    }

    private void cleanHeaderRows(Workbook wb, int[] sheetIndexes) {
        for (int j : sheetIndexes) {
            Sheet sheet = wb.getSheetAt(j);
            Row header = sheet.getRow(1);
            if (header == null) continue;
            short numberOfCells = header.getLastCellNum();
            for (int cellIndex = 0; cellIndex < numberOfCells; cellIndex++) {
                Cell cell = header.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null && !cell.toString().matches("№ п/п|Табельный номер|ФИО")) {
                    header.removeCell(cell);
                }
            }
        }
    }

    //Switch

    // Helper to set up report switch listeners.
    private void setupReportSwitchListeners(String[] months) {
        reportSwitch.selectedProperty().addListener(observable -> {
            if (reportSwitch.isSelected()) {
                startDate.setVisible(true);
                startDate.setDisable(true);
                monthBox.setVisible(false);
                quarterBox.setVisible(false);
                halfyearBox.setVisible(false);
                yearBox.setVisible(false);
                endDate.setVisible(true);
                startDate.setValue(LocalDate.of(2018, 1, 1));
                endDate.setValue(LocalDate.now().withYear(curYear));
            }
        });
        reportSwitchForPeriod.selectedProperty().addListener(observable -> {
            if (reportSwitchForPeriod.isSelected()) {
                monthBox.setVisible(false);
                quarterBox.setVisible(false);
                halfyearBox.setVisible(false);
                yearBox.setVisible(false);
                startDate.setVisible(true);
                startDate.setDisable(false);
                endDate.setVisible(true);
                endDate.setPromptText("по");
                startDate.setValue(LocalDate.now().withYear(curYear));
                endDate.setValue(LocalDate.now().withYear(curYear));
            }
        });
        reportSwitchForYear.selectedProperty().addListener(observable -> {
            if (reportSwitchForYear.isSelected()) {
                startDate.setVisible(true);
                startDate.setDisable(true);
                endDate.setVisible(false);
                monthBox.setVisible(false);
                quarterBox.setVisible(false);
                halfyearBox.setVisible(false);
                startDate.setValue(LocalDate.of(curYear, Month.JANUARY, 1));
                yearBox.setVisible(true);
                yearBox.setValue(String.valueOf(curYear));
                endDate.setValue(LocalDate.now().withYear(curYear));
            }
        });
        reportSwitchForHalfYear.selectedProperty().addListener(observable -> {
            if (reportSwitchForHalfYear.isSelected()) {
                startDate.setVisible(false);
                endDate.setVisible(false);
                monthBox.setVisible(false);
                quarterBox.setVisible(false);
                halfyearBox.setVisible(true);
                if (LocalDate.now().withYear(curYear).isBefore(LocalDate.of(curYear, Month.JUNE, 30))) {
                    halfyearBox.setValue("I");
                    startDate.setValue(LocalDate.of(curYear, Month.JANUARY, 1));
                } else {
                    halfyearBox.setValue("II");
                    startDate.setValue(LocalDate.of(curYear, Month.JULY, 1));
                }
                yearBox.setVisible(true);
                yearBox.setValue(String.valueOf(curYear));
                endDate.setValue(LocalDate.now().withYear(curYear));
            }
        });
        reportSwitchForQuarter.selectedProperty().addListener(observable -> {
            if (reportSwitchForQuarter.isSelected()) {
                startDate.setVisible(false);
                endDate.setVisible(false);
                monthBox.setVisible(false);
                halfyearBox.setVisible(false);
                quarterBox.setVisible(true);
                if (LocalDate.now().withYear(curYear).isBefore(secondQuarterStart)) {
                    quarterBox.setValue("I");
                    startDate.setValue(firstQuarterStart);
                } else if (LocalDate.now().withYear(curYear).isBefore(thirdQuarterStart)) {
                    quarterBox.setValue("II");
                    startDate.setValue(secondQuarterStart);
                } else if (LocalDate.now().withYear(curYear).isBefore(fourthQuarterStart)) {
                    quarterBox.setValue("III");
                    startDate.setValue(thirdQuarterStart);
                } else {
                    quarterBox.setValue("IV");
                    startDate.setValue(fourthQuarterStart);
                }
                endDate.setValue(LocalDate.now().withYear(curYear));
                yearBox.setVisible(true);
                yearBox.setValue(String.valueOf(curYear));
            }
        });
        reportSwitchForMonth.selectedProperty().addListener(observable -> {
            if (reportSwitchForMonth.isSelected()) {
                startDate.setVisible(false);
                endDate.setVisible(false);
                quarterBox.setVisible(false);
                halfyearBox.setVisible(false);
                monthBox.setVisible(true);
                monthBox.setValue(months[LocalDate.now().withYear(curYear).getMonth().ordinal()]);
                yearBox.setVisible(true);
                yearBox.setValue(String.valueOf(curYear));
                startDate.setValue(LocalDate.of(curYear, LocalDate.now().withYear(curYear).getMonth(), 1));
                endDate.setValue(LocalDate.now().withYear(curYear));
            }
        });
        monthBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue != null) {
                LocalDate oldStart = startDate.getValue();
                LocalDate newStart = oldStart.withMonth(timeSheetController.returnMonth(newValue) + 1);
                startDate.setValue(newStart);
                defineMaxDayOfMonth(newValue);
                checkIfNowIsWithinRange();
            }
        });
        yearBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue != null) {
                LocalDate oldStart = startDate.getValue();
                LocalDate newStart = oldStart.withYear(Integer.parseInt(newValue));
                startDate.setValue(newStart);
                if (monthBox.isVisible()) {
                    defineMaxDayOfMonth(monthBox.getValue());
                } else if (halfyearBox.isVisible()) {
                    defineHalfYearRange(halfyearBox.getValue());
                } else if (quarterBox.isVisible()) {
                    defineQuarterRange(quarterBox.getValue());
                } else {
                    LocalDate oldEnd = endDate.getValue();
                    LocalDate newEnd = oldEnd.withYear(Integer.parseInt(newValue)).withMonth(12).withDayOfMonth(31);
                    endDate.setValue(newEnd);
                }
                checkIfNowIsWithinRange();
            }
        });
        halfyearBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue != null) {
                defineHalfYearRange(newValue);
                checkIfNowIsWithinRange();
            }
        });
        quarterBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue != null) {
                defineQuarterRange(newValue);
                checkIfNowIsWithinRange();
            }
        });
        endDate.valueProperty().addListener(observable -> btnGenerate.setDisable(
                endDate.getValue() == null || endDate.getValue().isAfter(LocalDate.now().withYear(curYear))));

    }

    private void defineQuarterRange(String value) {
        if (value.equals("I")) {
            startDate.setValue(firstQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(firstQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
        if (value.equals("II")) {
            startDate.setValue(secondQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(secondQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
        if (value.equals("III")) {
            startDate.setValue(thirdQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(thirdQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
        if (value.equals("IV")) {
            startDate.setValue(fourthQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(fourthQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
    }

    private void defineHalfYearRange(String value) {
        if (value.equals("I")) {
            startDate.setValue(firstQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(secondQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
        if (value.equals("II")) {
            startDate.setValue(thirdQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(fourthQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
    }

    @SuppressWarnings("MagicConstant")
    private void defineMaxDayOfMonth(String value) {
        Calendar cal = Calendar.getInstance();
        cal.set(Integer.parseInt(yearBox.getValue()), returnMonth(value), 1);
        int res = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        endDate.setValue(LocalDate.of(Integer.parseInt(yearBox.getValue()), timeSheetController.returnMonth(value) + 1, res));
    }

    private void checkIfNowIsWithinRange() {
        if (LocalDate.now().withYear(curYear).isAfter(startDate.getValue()) && LocalDate.now().withYear(curYear).isBefore(endDate.getValue())) {
            endDate.setValue(LocalDate.now().withYear(curYear));
        }
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void show(ArrayList<Object> history, int backCount, String title) {
        addData();
        stage.setTitle(title);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        stage.showAndWait();
    }

    public void addData() {
        formClear();
        startDate.setValue(LocalDate.of(2018, 1, 1));
        endDate.setValue(LocalDate.now().withYear(curYear));
    }

    private void resetProperties() {
        sumIntensityInd = 0.0;
        delta = 0.0;
        weight = 0.0;
        weightInd = 0.0;
        planIntensityOut = 0.0;
        planIntensity = 0.0;
        countPaIntensity = 0;
        countTzIntensity = 0;
        countReceive = 0;
        countExecute = 0;
        countEscort = 0;
        countCheck = 0;
        countApprove = 0;
        countSpent = 0;
        countSpentOfApproved = 0;
        countSpentOfApprovedInd = 0;
        applicable = false;
        hasIndPlan = false;

    }

    private void formClear() {
        dataProjects.clear();
        dataSelect.clear();
        dataApproved.clear();
        btnGenerate.setDisable(true);
        reportSwitch.setSelected(true);
        startDate.setVisible(true);
        startDate.setDisable(true);
        contractNumber = null;
        customer = null;
        txtLabel.setText("");
        approveSwitch.setSelected(false);
        startDate.setValue(null);
        endDate.setValue(null);
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }
}
