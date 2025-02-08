package motyrev.controllers;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.custom.ToggleSwitchCustom;
import motyrev.code.dto.resource_report.TaskWorkDateDto;
import motyrev.code.dto.resource_report.rra.ResourceReportApproved;
import motyrev.code.dto.resource_report.rraa.ResourceReportApprovedActive;
import motyrev.code.dto.resource_report.rract.ResourceReportActivityAbstract;
import motyrev.code.dto.resource_report.rractr.ResourceReportActivityReqAbstract;
import motyrev.code.dto.resource_report.rrcc.ResourceReportContractCustomer;
import motyrev.code.dto.resource_report.rrccpa.ResourceReportCustomerContractProjectActivity;
import motyrev.code.dto.resource_report.rrccpar.ResourceReportCustomerContractProjectActivityReq;
import motyrev.code.dto.resource_report.rrp.ResourceReportProject;
import motyrev.code.dto.resource_report.rrr.ResourceReportRequest;
import motyrev.domain.TaskEntity;
import motyrev.domain.YearsRangeEntity;
import motyrev.interfaces.impls.CollectionUserState;
import motyrev.interfaces.impls.CollectionWorksBook;
import motyrev.objects.UserState;
import motyrev.objects.Works;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

import static motyrev.controllers.ContextController.*;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("resourceReport.fxml")
public class ResourceReportControllerModified implements Controller {
    private final ResourceReportApprovedActiveSuperRepository resourceReportApprovedActiveSuperRepository;


    // =========================================================================
    // Dependencies (Repositories, Controllers, etc.)
    // =========================================================================
    private final ResourceReportApprovedSuperRepository resourceReportApprovedSuperRepository;
    private final ResourceReportActivityPmRepository resourceReportActivityPmRepository;
    private final ResourceReportActivityReqPmRepository resourceReportActivityReqPmRepository;
    private final ResourceReportProjectPmRepository resourceReportProjectPmRepository;
    private final ResourceReportRequestPmRepository resourceReportRequestPmRepository;
    private final ResourceReportApprovedPmRepository resourceReportApprovedPmRepository;
    private final ResourceReportApprovedActivePmRepository resourceReportApprovedActivePmRepository;
    private final ResourceReportCustomerContractProjectActivityPmRepository resourceReportCustomerContractProjectActivityPmRepository;
    private final ResourceReportCustomerContractProjectActivityReqPmRepository resourceReportCustomerContractProjectActivityReqPmRepository;
    private final YearsRangeRepository yearsRangeRepository;
    private final AlertController alertController;
    private final CollectionWorksBook worksBook;
    private final CollectionUserState userState;
    private final TimeSheetController timeSheetController;
    private final TaskRepository taskRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final StageRepository stageRepository;
    private final StageDailyRepository stageDailyRepository;
    private final ResourceReportContractCustomerPmRepository resourceReportContractCustomerPmRepository;
    private final TaskWorkDateRepository taskWorkDateRepository;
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
    private final ResourceReportCustomerContractProjectActivitySuperRepository resourceReportCustomerContractProjectActivitySuperRepository;
    private final ResourceReportCustomerContractProjectActivityLRepository resourceReportCustomerContractProjectActivityLRepository;
    private final ResourceReportCustomerContractProjectActivityReqSuperRepository resourceReportCustomerContractProjectActivityReqSuperRepository;
    private final ResourceReportCustomerContractProjectActivityReqLRepository resourceReportCustomerContractProjectActivityReqLRepository;
    private final ResourceReportCustomerContractProjectActivityUserRepository resourceReportCustomerContractProjectActivityUserRepository;
    private final ResourceReportCustomerContractProjectActivityReqUserRepository resourceReportCustomerContractProjectActivityReqUserRepository;
    private final ResourceReportActivityRepository resourceReportActivityRepository;
    private final ResourceReportActivityReqRepository resourceReportActivityReqRepository;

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

    private static final String AUP = "АУП";
    private static final String DATA_ERROR = "Ошибка data";
    private static final String TOTAL = "Итого";
    private static final String TEMPLATE = "/templates/actualResReport_template.xls";
    private static final String BASE_PATH = System.getProperty("user.home")
            + File.separator + "Documents" + File.separator;
    private static final String PATTERN = "yyyy-MM-dd";

    // =========================================================================
    // Formatters and Date Fields
    // =========================================================================
    private final DateTimeFormatter sdf = DateTimeFormatter.ofPattern("yyyy");
    private final DateTimeFormatter sdf2 = DateTimeFormatter.ofPattern("MM");
    private static final String pattern = "yyyy-MM-dd";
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
    private String period = null;
    private String contractNumber;
    private String customer;
    private String previousUserFullName;
    private String previousUserId;

    // For daily work tracking (if needed)
    private List<LocalDate> taskWorkDates = new ArrayList<>();
    private Sheet originalSheet;

    // Cell Styles (for Apache POI, for example)
    private HSSFCellStyle cellStyle, cellStyle2, cellStyle3, cellStyle4,
            cellStyle5, cellStyle6, cellStyle8, cellStyle9, cellStyle10, cellStyle11, cellStyle12, cellStyle13,
            cellStyle14, cellStyle15, cellStyle16, cellStyle17, cellStyle18, cellStyle19;


    // =========================================================================
    // Data Lists (for report data, etc.)
    // =========================================================================
    private List<ResourceReportContractCustomer> dataSelect = new ArrayList<>();
    private List<ResourceReportProject> dataProjects = new ArrayList<>();
    private List<ResourceReportRequest> dataRequests = new ArrayList<>();
    private List<ResourceReportActivityAbstract> dataActivity = new ArrayList<>();
    private List<ResourceReportActivityReqAbstract> dataActivityReq = new ArrayList<>();
    private List<ResourceReportApproved> dataApproved = new ArrayList<>();
    private List<ResourceReportApprovedActive> dataApprovedActive = new ArrayList<>();
    private List<ResourceReportCustomerContractProjectActivity> dataActivityCCP = new ArrayList<>();
    private List<ResourceReportCustomerContractProjectActivityReq> dataActivityCCPReq = new ArrayList<>();

    int j = 2;
    double count_full_fact = 0;
    double count_full_outsource = 0;
    double count_full_delta = 0;
    double count_project = 0;
    double count_adm = 0;
    double count_idle = 0;
    double count_boln = 0;
    double count_study = 0;
    double count_otpusk = 0;
    double count_request = 0;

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
        setupDateConverters();
        // =========================================================================
    }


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

    // Setup date converters for the DatePickers.
    private void setupDateConverters() {
        StringConverter<LocalDate> converter = new StringConverter<LocalDate>() {
            final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(PATTERN);

            @Override
            public String toString(LocalDate date) {
                return (date != null) ? dateFormatter.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                return (string != null && !string.isEmpty()) ? LocalDate.parse(string, dateFormatter) : null;
            }
        };
        startDate.setConverter(converter);
        endDate.setConverter(converter);
    }


    public void show(ArrayList<Object> history, int backCount, String title) {
        addData();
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

    public void addData() {
        formClear();
        startDate.setValue(LocalDate.of(2018, 1, 1));
        endDate.setValue(LocalDate.now().withYear(curYear));
    }

    public void generateResourceReport(ActionEvent actionEvent) {

        txtLabel.setText("Ожидайте!");
        Task<Integer> taskResourceCalculate = new Task<Integer>() {
            @Override
            protected Integer call() throws Exception {
                btnGenerate.setDisable(true);
                double size = 6 + dataSelect.size();
                double counter = 0;
                LocalDate start = startDate.getValue();
                LocalDate end = endDate.getValue();
                int userId = ContextController.who_id;
                if (isSuperUser || isAdmin || isAUP) {
                    dataSelect = resourceReportContractCustomerSuperRepository.findDistinctByDailyWorkDateBetween(start, end).stream().distinct().collect(Collectors.toList());
                    dataProjects = resourceReportProjectSuperRepository.findDistinctByDailyWorkDateBetween(start, end).stream().distinct().collect(Collectors.toList());
                    dataRequests = resourceReportRequestSuperRepository.findDistinctByDailyWorkDateBetween(start, end).stream().distinct().collect(Collectors.toList());
                } else if (isManager) {
                    dataSelect = resourceReportContractCustomerPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(start, end, userId).stream().distinct().collect(Collectors.toList());
                    dataProjects = resourceReportProjectPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(start, end, userId).stream().distinct().collect(Collectors.toList());
                    dataRequests = resourceReportRequestPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(start, end, userId).stream().distinct().collect(Collectors.toList());
                } else if (isDepartmentHead || isLeadSpecialist) {
                    dataSelect = resourceReportContractCustomerLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, start, end, userId, start, end).stream().distinct().collect(Collectors.toList());
                    dataProjects = resourceReportProjectLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, start, end, userId, start, end).stream().distinct().collect(Collectors.toList());
                    dataRequests = resourceReportRequestLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(userId, start, end, userId, start, end).stream().distinct().collect(Collectors.toList());
                } else {
                    dataSelect = resourceReportContractCustomerUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, start, end).stream().distinct().collect(Collectors.toList());
                    dataProjects = resourceReportProjectUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, start, end).stream().distinct().collect(Collectors.toList());
                    dataRequests = resourceReportRequestUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(userId, start, end).stream().distinct().collect(Collectors.toList());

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

                    // Report generating
                    generateUserActivityReport(wb);
                    System.out.println("generateUserActivityReport");
                    counter = getCounter(counter, size);
                    generateTaskActivityReport(wb);
                    System.out.println("generateTaskActivityReport");
                    counter = getCounter(counter, size);
                    generatePeriodReport(wb, sheet);
                    System.out.println("generatePeriodReport");
                    counter = getCounter(counter, size);
                    wb.removeSheetAt(wb.getSheetIndex(originalSheet));
                    generateUserReport(wb, sheet);
                    System.out.println("generateUserReport");
                    counter = getCounter(counter, size);

                    String filePath = BASE_PATH + generateFileName();

                    // Save the report
                    try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                        wb.write(fileOut);
                    } catch (IOException e) {
                        log.error("Error saving file: {}", filePath, e);

                    }

                    Platform.runLater(() -> {
                        txtLabel.setText("");

                        if (approveSwitch.isSelected()) {
                            getDataApproved();
//                            alertController.show("Пустые табели", null, "По следующим сотрудникам не все данные заполнены в системе.\n\nДля просмотра деталей разверните форму ниже:", AlertController.AlertType.WARN, expContent);
                        }

                        alertController.show(null, null, "Отчёт сохранён в каталоге 'Документы'", AlertController.AlertType.INFO, null);
                        openFile(filePath);
                        txtLabel.setText("");
                        formClear();
                    });
                    counter = getCounter(counter, size);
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

    private void getDataApproved() {
        if (isSuperUser || isAdmin || isAUP) {
            dataApproved = resourceReportApprovedSuperRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
        } else if (isManager) {
            dataApproved = resourceReportApprovedPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(startDate.getValue(), endDate.getValue(), ContextController.who_id);
        } else if (isDepartmentHead || isLeadSpecialist) {
            dataApproved = resourceReportApprovedLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue(), ContextController.who_id, startDate.getValue(), endDate.getValue());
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
            dataApprovedActive = resourceReportApprovedActivePmRepository.findDistinctByDailyWorkDateBetweenAndUserId(startDate.getValue(), endDate.getValue(), ContextController.who_id);
        } else if (isDepartmentHead || isLeadSpecialist) {
            dataApprovedActive = resourceReportApprovedActiveLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue(), ContextController.who_id, startDate.getValue(), endDate.getValue());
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

    private void getDataActivityCCP(Sheet userSheet, Sheet reqSheet, Sheet sheet, int o, int r, int p) {

        if (isSuperUser || isAdmin || isAUP) {
            dataActivityCCP = resourceReportCustomerContractProjectActivitySuperRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
            dataActivityCCPReq = resourceReportCustomerContractProjectActivityReqSuperRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
        } else if (isManager) {
            dataActivityCCP = resourceReportCustomerContractProjectActivityPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(startDate.getValue(), endDate.getValue(), ContextController.who_id);
            dataActivityCCPReq = resourceReportCustomerContractProjectActivityReqPmRepository.findDistinctByDailyWorkDateBetweenAndUserId(startDate.getValue(), endDate.getValue(), ContextController.who_id);
        } else if (isDepartmentHead || isLeadSpecialist) {
            dataActivityCCP = resourceReportCustomerContractProjectActivityLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue(), ContextController.who_id, startDate.getValue(), endDate.getValue());
            dataActivityCCPReq = resourceReportCustomerContractProjectActivityReqLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUserIdUsAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue(), ContextController.who_id, startDate.getValue(), endDate.getValue());
        } else {
            dataActivityCCP = resourceReportCustomerContractProjectActivityUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue());
            dataActivityCCPReq = resourceReportCustomerContractProjectActivityReqUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue());
        }
        Row project = userSheet.createRow(p + 1);
        Row request = reqSheet.createRow(p + 1);


        for (int k = 0; k < dataProjects.size(); k++) {
            // Set a default value
            setCell(project, k + 4, "-", cellStyle2);
            for (ResourceReportCustomerContractProjectActivity data : dataActivityCCP) {
                if (data.getProjectId().equals(dataProjects.get(k).getProjectId())) {
                    double intensity = Double.parseDouble(handleNull(data.getTotalIntensity().toString(), "0.0"));
                    setCell(project, k + 4, intensity, cellStyle2);
                    break;
                }
            }
            userSheet.autoSizeColumn(k + 4);
        }


        for (int k = 0; k < dataRequests.size(); k++) {
            // Set a default value
            setCell(request, k + 4, "-", cellStyle2);

            for (ResourceReportCustomerContractProjectActivityReq data : dataActivityCCPReq) {
                if (data.getRequestId().equals(dataRequests.get(k).getRequestId())) {
                    double intensity = Double.parseDouble(handleNull(data.getTotalIntensity().toString(), "0.0"));
                    setCell(request, k + 4, intensity, cellStyle2);
                    break;
                }
            }

            reqSheet.autoSizeColumn(k + 4);
        }

        // For the 'project' row:
        setCell(project, o + 5, count_project, cellStyle2);
        setCell(project, o + 6, count_adm, cellStyle2);
        setCell(project, o + 7, count_boln, cellStyle2);
        setCell(project, o + 8, count_study, cellStyle2);
        setCell(project, o + 9, count_otpusk, cellStyle2);
        setCell(project, o + 10, count_idle, cellStyle2);
        double totalProject = count_project + count_adm + count_idle + count_boln + count_study + count_otpusk;
        setCell(project, o + 11, totalProject, cellStyle2);

        // For the 'request' row, depending on dataRequests:
        if (!dataRequests.isEmpty()) {
            setCell(request, r + 5, count_request, cellStyle2);
        } else {
            setCell(request, r + 4, count_request, cellStyle2);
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
        if (!dataRequests.isEmpty()) {
            reqSheet.autoSizeColumn(r + 5);
        } else {
            reqSheet.autoSizeColumn(r + 4);
        }

        // Then create the rows:
        createSummaryRow(sheet, j + 1, "Работы по бэк-офису", count_adm, cellStyle14, cellStyle4);
        createSummaryRow(sheet, j + 2, "Больничный", count_boln, cellStyle14, cellStyle4);
        createSummaryRow(sheet, j + 3, "Обучение", count_study, cellStyle14, cellStyle4);
        createSummaryRow(sheet, j + 4, "Отпуск", count_otpusk, cellStyle14, cellStyle4);
        createSummaryRow(sheet, j + 5, "IDLE", count_idle, cellStyle14, cellStyle4);
        Row total = sheet.createRow(j + 7);
        setCell(total, 11, TOTAL, cellStyle14);
        setCell(total, 12, count_full_fact, cellStyle4);
        setCell(total, 13, count_full_outsource, cellStyle4);
        setCell(total, 15, count_full_delta, cellStyle4);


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

    private void getDataActivity(Sheet userSheet, Sheet reqSheet, Sheet sheet, int o, int r, int p, int i) {

        if (isManager) {
            dataActivity = resourceReportActivityPmRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrPmUserIdAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue(), ContextController.who_id, startDate.getValue(), endDate.getValue());
            dataActivityReq = resourceReportActivityReqPmRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrPmUserIdAndDailyWorkDateBetween(ContextController.who_id, startDate.getValue(), endDate.getValue(), ContextController.who_id, startDate.getValue(), endDate.getValue());
        } else {
            dataActivity = resourceReportActivityRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
            dataActivityReq = resourceReportActivityReqRepository.findDistinctByDailyWorkDateBetween(startDate.getValue(), endDate.getValue());
        }
        for (UserState userState : userState.getUserstatelist()) {
            Row row = userSheet.createRow(p);
            Row rowReq = reqSheet.createRow(p);

            for (int l = 0; l < dataProjects.size(); l++) {

                for (int f = 0; f < dataActivity.size(); f++) {
                    if (dataActivity.get(f).getUserIdNumber().equals(userState.getUser_id()) &
                            dataActivity.get(f).getProjectId().toString().equals(dataProjects.get(l).getProjectId().toString())) {
                        row.createCell(l + 4).setCellValue(Double.parseDouble(handleNull(dataActivity.get(f).getTotalIntensity().toString(), "0.0")));
                        row.getCell(l + 4).setCellStyle(cellStyle16);
                        break;
                    } else if (f == dataActivity.size() - 1) {
                        row.createCell(l + 4).setCellValue("-");
                        row.getCell(l + 4).setCellStyle(cellStyle2);
                    }
                }
            }
            // Process each request for the row 'rowReq'
            for (int l = 0; l < dataRequests.size(); l++) {
                boolean found = false;
                // Search through dataActivityReq for a matching user and request
                for (ResourceReportActivityReqAbstract resourceReportActivityReq : dataActivityReq) {
                    boolean isUserMatch = resourceReportActivityReq.getUserIdNumber().equals(userState.getUser_id());
                    boolean isRequestMatch = resourceReportActivityReq.getRequestId().toString().equals(
                            dataRequests.get(l).getRequestId().toString());
                    if (isUserMatch && isRequestMatch) {
                        double dailyWork = Double.parseDouble(handleNull(resourceReportActivityReq.getTotalIntensity().toString(), "0.0"));
                        setCellValueAndStyle(rowReq, l + 4, dailyWork, cellStyle16);
                        found = true;
                        break;
                    }
                }
                // If no matching dataActivityReq was found, set a default value
                if (!found) {
                    setCellValueAndStyle(rowReq, l + 4, "-", cellStyle2);
                }
            }

            // Set values for the 'row'
            setCellValueAndStyle(row, 1, i, cellStyle);
            setCellValueAndStyle(row, 2, userState.getUser_id(), cellStyle4);
            setCellValueAndStyle(row, 3, userState.getUser_fio(), cellStyle5);

            // Set values for the 'rowReq'
            setCellValueAndStyle(rowReq, 1, i, cellStyle);
            setCellValueAndStyle(rowReq, 2, userState.getUser_id(), cellStyle4);
            setCellValueAndStyle(rowReq, 3, userState.getUser_fio(), cellStyle5);

            // Set stage values for project/request columns
            setCellValueAndStyle(row, o + 5, Double.parseDouble(handleNull(userState.getStage_project(), "0.0")), cellStyle2);
            if (!dataRequests.isEmpty()) {
                setCellValueAndStyle(rowReq, r + 5, Double.parseDouble(handleNull(userState.getStage_request(), "0.0")), cellStyle2);
            } else {
                setCellValueAndStyle(rowReq, r + 4, Double.parseDouble(handleNull(userState.getStage_request(), "0.0")), cellStyle2);
            }

            // Set additional stage values for the 'row'
            setCellValueAndStyle(row, o + 6, Double.parseDouble(handleNull(userState.getStage_adm(), "0.0")), cellStyle2);
            setCellValueAndStyle(row, o + 7, Double.parseDouble(handleNull(userState.getStage_boln(), "0.0")), cellStyle2);
            setCellValueAndStyle(row, o + 8, Double.parseDouble(handleNull(userState.getStage_study(), "0.0")), cellStyle2);
            setCellValueAndStyle(row, o + 9, Double.parseDouble(handleNull(userState.getStage_otpusk(), "0.0")), cellStyle2);
            setCellValueAndStyle(row, o + 10, Double.parseDouble(handleNull(userState.getStage_idle(), "0.0")), cellStyle2);

            // Calculate the total of all stages for the project row and set its cell
            double totalStages = Double.parseDouble(handleNull(userState.getStage_project(), "0.0"))
                    + Double.parseDouble(handleNull(userState.getStage_adm(), "0.0"))
                    + Double.parseDouble(handleNull(userState.getStage_boln(), "0.0"))
                    + Double.parseDouble(handleNull(userState.getStage_study(), "0.0"))
                    + Double.parseDouble(handleNull(userState.getStage_otpusk(), "0.0"))
                    + Double.parseDouble(handleNull(userState.getStage_idle(), "0.0"));
            setCellValueAndStyle(row, o + 11, totalStages, cellStyle2);


            p++;

            count_project += Double.parseDouble(handleNull(userState.getStage_project(), "0.0"));
            count_adm += Double.parseDouble(handleNull(userState.getStage_adm(), "0.0"));
            count_idle += Double.parseDouble(handleNull(userState.getStage_idle(), "0.0"));
            count_boln += Double.parseDouble(handleNull(userState.getStage_boln(), "0.0"));
            count_study += Double.parseDouble(handleNull(userState.getStage_study(), "0.0"));
            count_otpusk += Double.parseDouble(handleNull(userState.getStage_otpusk(), "0.0"));
            count_request += Double.parseDouble(handleNull(userState.getStage_request(), "0.0"));

            i++;

        }
        count_full_fact += count_adm + count_idle + count_boln + count_study + count_otpusk;
        count_full_delta += -count_adm - count_idle - count_boln - count_study - count_otpusk;
        dataActivity.clear();
        dataActivityReq.clear();
        getDataActivityCCP(userSheet, reqSheet, sheet, o, r, p);
    }

    private void generateUserReport(Workbook wb, Sheet sheet) {
        System.out.println("fillUserResourceReportCollectionDB");
        try {
            userState.fillUserResourceReportCollectionDB(startDate.getValue(), endDate.getValue());
        } catch (SQLException e) {
            log.error(e.getMessage());
        }


        Sheet userSheet = wb.getSheetAt(1);
        Sheet reqSheet = wb.getSheetAt(2);

        Row rowHead = userSheet.getRow(1);
        Row rowReqHead = reqSheet.getRow(1);
        int i = 1;
        int p = 2;
        int o = 0;
        int r = 0;
        // Process dataProjects header cells on rowHead.
        for (int z = 0; z < dataProjects.size(); z++) {
            String headerValue = dataProjects.get(z).getCustomerName() + " " +
                    dataProjects.get(z).getContractNumber() + " " +
                    dataProjects.get(z).getProjectName();
            setCellValueAndStyle(rowHead, z + 4, headerValue, cellStyle15);
            o = z; // 'o' will be the index of the last processed project.
        }
        // Process dataRequests header cells on rowReqHead.
        for (int y = 0; y < dataRequests.size(); y++) {
            String headerValue = dataRequests.get(y).getCustomerName() + " " +
                    dataRequests.get(y).getContractNumber() + " " +
                    dataRequests.get(y).getRequestNumber();
            setCellValueAndStyle(rowReqHead, y + 4, headerValue, cellStyle15);
            r = y; // 'r' will be the index of the last processed request.
        }

        // Set additional header cells for rowHead.
        setCellValueAndStyle(rowHead, o + 5, "Проектная\nработа", cellStyle15);
        setCellValueAndStyle(rowHead, o + 6, "Работы по бек-\nофису", cellStyle15);
        setCellValueAndStyle(rowHead, o + 7, "Больничный", cellStyle15);
        setCellValueAndStyle(rowHead, o + 8, "Обучение", cellStyle15);
        setCellValueAndStyle(rowHead, o + 9, "Отпуск", cellStyle15);
        setCellValueAndStyle(rowHead, o + 10, "IDLE", cellStyle15);
        setCellValueAndStyle(rowHead, o + 11, TOTAL, cellStyle15);

        // Set additional header cell for rowReqHead based on whether dataRequests is empty.
        if (!dataRequests.isEmpty()) {
            setCellValueAndStyle(rowReqHead, r + 5, TOTAL, cellStyle15);
        } else {
            setCellValueAndStyle(rowReqHead, r + 4, TOTAL, cellStyle15);
        }


        getDataActivity(userSheet, reqSheet, sheet, o, r, p, i);

    }

    private void generatePeriodReport(Workbook wb, Sheet sheet) {
        System.out.println("generatePeriodReport start");
        for (ResourceReportContractCustomer resourceReportContractCustomer : dataSelect) {
            System.out.println("collection");
            contractNumber = resourceReportContractCustomer.getContractNumber();
            customer = resourceReportContractCustomer.getCustomerName();
            Sheet nextSheet = wb.cloneSheet(wb.getSheetIndex(originalSheet));
            wb.setSheetName(wb.getSheetIndex(nextSheet), contractNumber.replace("/", "-"));


            int i = 3;

            double count_pa_intensity = 0;
            double count_tz_intensity = 0;
            double count_recieve = 0;
            double count_execute = 0;
            double count_escort = 0;
            double count_check = 0;
            double count_approve = 0;
            double count_spent = 0;
            double count_outsource = 0;
            double count_delta = 0;

            try {
                System.out.println("fillPeriodReportCollectionDB");
                worksBook.fillPeriodReportCollectionDB(contractNumber, startDate.getValue(), endDate.getValue());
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
                double paIntensity = Double.parseDouble(handleNull(work.getPa_intensity(), "0.0"));
                double tzIntensity = Double.parseDouble(handleNull(work.getTz_intensity(), "0.0"));
                double stageReceive = Double.parseDouble(handleNull(work.getStage_recieve(), "0.0"));
                double stageExecute = Double.parseDouble(handleNull(work.getStage_execute(), "0.0"));
                double stageEscort = Double.parseDouble(handleNull(work.getStage_escort(), "0.0"));
                double stageCheck = Double.parseDouble(handleNull(work.getStage_check(), "0.0"));
                double stageApprove = Double.parseDouble(handleNull(work.getStage_approve(), "0.0"));
                double uomP = Double.parseDouble(handleNull(handleNull(String.valueOf(work.getUom_plan()), "0.0"), "0.0"));
                double uomF = Double.parseDouble(handleNull(handleNull(String.valueOf(work.getUom_fact()), "0.0"), "0.0"));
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
                setCellValueAndStyle(row, 17, paIntensity, cellStyle4);
                setCellValueAndStyle(row, 18, tzIntensity, cellStyle4);
                // Calculate outsourcing
                if (outsource.equals("f")) {
                    setCellValueAndStyle(row, 9, "-", cellStyle3);
                } else {
                    setCellValueAndStyle(row, 9, paIntensity, cellStyle3);
                    count_outsource += paIntensity;
                }
                // Calculate sum intensity
                double sum_intensity = outsource.equals("f")
                        ? stageReceive + stageExecute + stageEscort + stageCheck + stageApprove
                        : stageReceive + stageEscort + stageCheck + stageApprove;

                count_spent += sum_intensity;
                setCellValueAndStyle(row, 19, sum_intensity, cellStyle4);

                // Set ratio & style
                double intensityRatio = (sum_intensity != 0) ? tzIntensity / sum_intensity : 0;
                setCellValueAndStyle(row, 20, intensityRatio, intensityRatio >= 1 ? cellStyle16 :
                        (intensityRatio > 0 ? cellStyle13 : cellStyle2));

                // Calculate delta
                double delta = tzIntensity - sum_intensity;
                setCellValueAndStyle(row, 21, delta, delta > 0 ? cellStyle4 : cellStyle6);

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
                count_pa_intensity += paIntensity;
                count_tz_intensity += tzIntensity;
                count_recieve += stageReceive;
                count_execute += stageExecute;
                count_escort += stageEscort;
                count_check += stageCheck;
                count_approve += stageApprove;
                count_spent += sum_intensity;
                count_delta += delta;

                i++;
            }
            Row row = nextSheet.createRow(i + 1);
            // Set total text
            setCellValueAndStyle(row, 6, "TOTAL", cellStyle);
            // Set numeric values
            setCellValueAndStyle(row, 7, count_recieve, cellStyle2);
            setCellValueAndStyle(row, 8, count_execute, cellStyle2);
            setCellValueAndStyle(row, 9, count_outsource, cellStyle2);
            setCellValueAndStyle(row, 10, count_escort, cellStyle2);
            setCellValueAndStyle(row, 11, count_check, cellStyle2);
            setCellValueAndStyle(row, 12, count_approve, cellStyle2);

            // Set placeholders for columns 13 to 16
            for (int col = 13; col <= 16; col++) {
                setCellValueAndStyle(row, col, "-", cellStyle);
            }
            // Set intensity values
            setCellValueAndStyle(row, 17, count_pa_intensity, cellStyle4);
            setCellValueAndStyle(row, 18, count_tz_intensity, cellStyle4);
            setCellValueAndStyle(row, 19, count_spent, cellStyle4);

            // Calculate intensity ratio
            double intensityRatio = (count_spent != 0) ? count_tz_intensity / count_spent : 0;
            setCellValueAndStyle(row, 20, intensityRatio, getIntensityCellStyle(intensityRatio, count_spent, cellStyle16, cellStyle13, cellStyle2));

            // Set delta value
            setCellValueAndStyle(row, 21, count_delta, cellStyle4);
            Row firstSheetRow = sheet.createRow(j);

            // Create HashMap for cell values
            HashMap<Integer, Object> cellValues = new HashMap<>();
            cellValues.put(1, j - 1);
            cellValues.put(2, customer);
            cellValues.put(3, contractNumber);
            cellValues.put(4, count_recieve);
            cellValues.put(5, count_execute);
            cellValues.put(6, count_escort);
            cellValues.put(7, count_check);
            cellValues.put(8, count_approve);
            cellValues.put(9, "-");
            cellValues.put(10, count_pa_intensity);
            cellValues.put(11, count_tz_intensity);
            cellValues.put(12, count_spent);
            cellValues.put(13, count_outsource);
            cellValues.put(15, count_delta);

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
            cellStyles.put(10, cellStyle4);
            cellStyles.put(11, cellStyle4);
            cellStyles.put(12, cellStyle4);
            cellStyles.put(13, cellStyle4);
            cellStyles.put(15, cellStyle4);

            // Loop through the maps and set values
            for (Integer col : cellValues.keySet()) {
                setCellValueAndStyle(firstSheetRow, col, cellValues.get(col), cellStyles.get(col));
            }

            j++;

            count_full_fact += count_spent;
            count_full_outsource += count_outsource;
            count_full_delta += count_delta;

        }
    }

    private void generateTaskActivityReport(Workbook wb) {
        try {
            worksBook.fillActivityReportCollectionDB(startDate.getValue(), endDate.getValue(), "task_number");
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        Sheet nextSheet = wb.getSheetAt(3);
        int ti = 3;
        double sum_intensity;
        double count_pa_intensity = 0;
        double count_tz_intensity = 0;
        double count_recieve = 0;
        double count_execute = 0;
        double count_escort = 0;
        double count_check = 0;
        double count_approve = 0;
        double count_spent = 0;
        double delta;
        boolean applicable = false;
        boolean hasIndPlan;
        double count_outsource = 0;
        String status = "";
        String uom = "";
        String uomFact = "";
        String uomPlan = "";
        String customerValue = "";
        String contractValue = "";
        String requestValue = "";
        String projectValue = "";
        String previousTaskName = "";
        String currentTaskName;
        hasIndPlan = false;
        Optional<TaskEntity> task = Optional.empty();
        for (Works work : worksBook.getWorkslist()) {
            currentTaskName = work.getDesignation();
            if (previousTaskName.isEmpty()) {
                previousTaskName = work.getDesignation();
            }
            if (!currentTaskName.equalsIgnoreCase(previousTaskName) && !previousTaskName.isEmpty()) {
                addTotalUser(status, uom, uomFact, uomPlan, customerValue, contractValue, requestValue, projectValue, nextSheet, ti, 0.0, 0.0, 0.0, 0.0, 0.0, count_spent, count_recieve, count_execute, count_escort, count_check,
                        count_approve, String.valueOf(count_pa_intensity), String.valueOf(count_tz_intensity),
                        cellStyle, cellStyle2, cellStyle4, cellStyle5, cellStyle13, cellStyle16, cellStyle17, cellStyle12, cellStyle11, cellStyle10, cellStyle9, cellStyle8, applicable);
                count_pa_intensity = 0;
                count_tz_intensity = 0;
                count_recieve = 0;
                count_execute = 0;
                count_escort = 0;
                count_check = 0;
                count_approve = 0;
                count_spent = 0;
                count_outsource = 0;
                applicable = false;
                hasIndPlan = false;
                task = Optional.empty();
                previousTaskName = currentTaskName;
                ++ti;
                ++ti;
            }
            Row rowTask = nextSheet.createRow(ti);

            /* Column 1: Num */
            setCellValueAndStyle(rowTask, 1, Integer.parseInt(work.getNum()), cellStyle);

            /* Column 2: Designation */
            setCellValueAndStyle(rowTask, 2, work.getDesignation(), cellStyle5);

            // Column 3: User Fullname
            setCellValueAndStyle(rowTask, 3, work.getUser_fullname(), cellStyle5);

            // Column 4: User ID (formatted to 4 digits)
            int userNumber = Integer.parseInt(work.getUser_id());
            String userNumberStr = String.format("%04d", userNumber);
            setCellValueAndStyle(rowTask, 4, userNumberStr, cellStyle);

            // Column 5: Stage Receive
            double stageReceive = Double.parseDouble(handleNull(work.getStage_recieve(), "0.0"));
            setCellValueAndStyle(rowTask, 5, stageReceive, cellStyle2);

            // Column 6: Stage Execute with conditional styling
            double stageExecute = Double.parseDouble(handleNull(work.getStage_execute(), "0.0"));
            double paIntensity = Double.parseDouble(handleNull(work.getPa_intensity(), "0.0"));
            Cell cell6 = rowTask.createCell(6);
            cell6.setCellValue(stageExecute);
            cell6.setCellStyle((paIntensity - stageExecute) >= 0 ? cellStyle2 : cellStyle13);

            // Column 7: Outsource / PA Intensity
            if (work.getOutsource().equals("f")) {
                setCellValueAndStyle(rowTask, 7, "-", cellStyle3);
            } else {
                setCellValueAndStyle(rowTask, 7, work.getPa_intensity(), cellStyle3);
                count_outsource += paIntensity;
            }

            // Column 8: Stage Escort
            double stageEscort = Double.parseDouble(handleNull(work.getStage_escort(), "0.0"));
            setCellValueAndStyle(rowTask, 8, stageEscort, cellStyle2);

            // Column 9: Stage Check
            double stageCheck = Double.parseDouble(handleNull(work.getStage_check(), "0.0"));
            setCellValueAndStyle(rowTask, 9, stageCheck, cellStyle2);

            // Column 10: Stage Approve
            double stageApprove = Double.parseDouble(handleNull(work.getStage_approve(), "0.0"));
            setCellValueAndStyle(rowTask, 10, stageApprove, cellStyle2);

            // Column 11: Status ID with conditional styling
            status = work.getStatus_id();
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

            // Store UOM values for later use
            uom = work.getUom();             // e.g., "kg"
            String uomPlanStr = work.getUom_plan();   // e.g., "100.0"
            String uomFactStr = work.getUom_fact();   // e.g., "90.0"

            // Column 12: UOM and UOM Plan (formatted as "uom: plan")
            double dUomPlan = 0;
            try {
                dUomPlan = Double.parseDouble(handleNull(uomPlanStr, "0.0"));
            } catch (NumberFormatException e) {
                // Optionally log the error or leave dUomPlan as 0
            }
            setCellValueAndStyle(rowTask, 12, uom + ": " + dUomPlan, cellStyle2);

            // Column 13: UOM Fact
            double dUomFact = 0;
            try {
                dUomFact = Double.parseDouble(handleNull(uomFactStr, "0.0"));
            } catch (NumberFormatException e) {
                log.error(e.getMessage());
            }
            setCellValueAndStyle(rowTask, 13, dUomFact, cellStyle2);

            // Column 14: Ratio of UOM Fact to UOM Plan (guarding against division by zero)
            double ratio = (dUomPlan > 0) ? dUomFact / dUomPlan : 0;
            setCellValueAndStyle(rowTask, 14, ratio, cellStyle17);

            // Column 15: Plan Intensity (if available)
            if (work.getPlan_intensity() != null) {
                double planIntensity = Double.parseDouble(handleNull(work.getPlan_intensity(), "0.0"));
                setCellValueAndStyle(rowTask, 15, planIntensity, cellStyle4);
            }

            // Column 16: Plan Intensity Out (if available)
            if (work.getPlan_intensity() != null) {
                double planIntensityOut = Double.parseDouble(handleNull(work.getPlan_intensity_out(), "0.0"));
                setCellValueAndStyle(rowTask, 16, planIntensityOut, cellStyle4);
            }

            // Column 17: Sum Intensity calculation and cumulative count update
            if (work.getOutsource().equals("f")) {
                sum_intensity = stageReceive + stageExecute + stageEscort + stageCheck + stageApprove;
            } else {
                // When not outsourcing, using paIntensity instead of stageExecute.
                sum_intensity = stageReceive + paIntensity + stageEscort + stageCheck + stageApprove;
            }
            count_spent += sum_intensity;
            setCellValueAndStyle(rowTask, 17, sum_intensity, cellStyle4);

            if (task.equals(Optional.empty())) {
                task = taskRepository.findByTaskNumber(work.getDesignation());

                if (task.isPresent()) {
                    TaskEntity t = task.get();
                    hasIndPlan = Boolean.TRUE.equals(t.getHasIndPlan()); // Avoids NullPointerException

                    if (isTaskInApplicableStatus(t)) {
                        taskWorkDates.clear();
                        // Collect daily work dates with intensity > 0
                        taskWorkDates = taskWorkDateRepository.findByTaskId(t.getTaskId()).stream().map(TaskWorkDateDto::getDailyWorkDate).sorted().collect(Collectors.toList());
                        applicable = isTaskApplicable(taskWorkDates, startDate.getValue(), endDate.getValue());
                        taskWorkDates.clear();
                    }
                }

            }

            // Process columns 18 and 19 (Intensity Ratio and Delta)
            if (applicable && hasIndPlan) {
                double planIntensityOut = Double.parseDouble(handleNull(work.getPlan_intensity_out(), "0.0"));
                double intensityRatio = (sum_intensity != 0) ? planIntensityOut / sum_intensity : 0.0;

                // Set cell 18: Intensity Ratio and apply conditional style.
                rowTask.createCell(18).setCellValue(intensityRatio);
                setCellStyleConditionally(rowTask, 18, intensityRatio, cellStyle16, cellStyle13, cellStyle2);

                // Set cell 19: Delta (planIntensityOut - sum_intensity) with style based on sign.
                delta = planIntensityOut - sum_intensity;
                rowTask.createCell(19).setCellValue(delta);
                rowTask.getCell(19).setCellStyle(delta > 0 ? cellStyle4 : cellStyle6);
            } else {
                // If applicable but no individual plan exists, set both cells to 0.0.
                if (applicable) {
                    setCellValueAndStyle(rowTask, 18, 0.0, cellStyle6);
                    setCellValueAndStyle(rowTask, 19, 0.0, cellStyle6);
                } else {
                    // When not applicable, set both cells to "N/A" with the standard style.
                    String na = "N/A";
                    setCellValueAndStyle(rowTask, 18, na, cellStyle5);
                    setCellValueAndStyle(rowTask, 19, na, cellStyle5);
                }
            }

            // Process columns 20 to 23: Customer, Contract, Request, and Project.
            setCellValueAndStyle(rowTask, 20, work.getCustomer(), cellStyle5);
            setCellValueAndStyle(rowTask, 21, work.getContract(), cellStyle5);
            setCellValueAndStyle(rowTask, 22, work.getRequest(), cellStyle5);
            setCellValueAndStyle(rowTask, 23, work.getProject(), cellStyle5);

            // Store values in variables for further processing if needed.
            customerValue = work.getCustomer();
            contractValue = work.getContract();
            requestValue = work.getRequest();
            projectValue = work.getProject();

            // If applicable, update cumulative intensity counts.
            if (applicable) {
                count_pa_intensity = Double.parseDouble(handleNull(work.getPa_intensity(), "0.0"));
                count_tz_intensity = Double.parseDouble(handleNull(work.getTz_intensity(), "0.0"));
            }
            count_recieve += Double.parseDouble(handleNull(work.getStage_recieve(), "0.0"));
            count_execute += Double.parseDouble(handleNull(work.getStage_execute(), "0.0"));
            count_escort += Double.parseDouble(handleNull(work.getStage_escort(), "0.0"));
            count_check += Double.parseDouble(handleNull(work.getStage_check(), "0.0"));
            count_approve += Double.parseDouble(handleNull(work.getStage_approve(), "0.0"));
            ti++;

        }
        if (!worksBook.getWorkslist().isEmpty()) {
            addTotalUser(status, uom, uomFact, uomPlan, customerValue, contractValue, requestValue, projectValue, nextSheet, ti, 0.0, 0.0, 0.0, 0.0, 0.0, count_spent, count_recieve, count_execute, count_escort, count_check,
                    count_approve, String.valueOf(count_pa_intensity), String.valueOf(count_tz_intensity),
                    cellStyle, cellStyle2, cellStyle4, cellStyle5, cellStyle13, cellStyle16, cellStyle17, cellStyle12, cellStyle11, cellStyle10, cellStyle9, cellStyle8, applicable);
        }
    }

    private void generateUserActivityReport(Workbook wb) {
        int ui = 3;
        double sum_intensity;
        double count_pa_intensity = 0;
        double count_tz_intensity = 0;
        double count_recieve = 0;
        double count_execute = 0;
        double count_escort = 0;
        double count_check = 0;
        double count_approve = 0;
        double count_spent = 0;
        double delta;
        boolean applicable = false;
        boolean hasIndPlan;
        double count_outsource = 0;
        String currentUserId = "";
        previousUserId = "";
        Optional<TaskEntity> task;
        try {
            worksBook.fillActivityReportCollectionDB(startDate.getValue(), endDate.getValue(), "user_fullname");
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
        Sheet nextSheet = wb.getSheetAt(4);
        for (Works work : worksBook.getWorkslist()) {
            task = Optional.empty();
            applicable = false;
            hasIndPlan = false;
            currentUserId = String.format("%04d", Integer.parseInt(work.getUser_id()));
            if (previousUserId.isEmpty()) {
                previousUserId = String.format("%04d", Integer.parseInt(work.getUser_id()));
                previousUserFullName = work.getUser_fullname();
            }
            if (!currentUserId.equalsIgnoreCase(previousUserId) && !previousUserId.isEmpty()) {
                try {
                    userState.fillNonProjectActivitiesForUserReportCollectionDB(previousUserId, startDate.getValue(), endDate.getValue());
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
                addTotal(nextSheet, ui, nonProjectActivities.get("Работы по бэк-офису"),
                        nonProjectActivities.get("Больничный"), nonProjectActivities.get("Отпуск"),
                        nonProjectActivities.get("Обучение"), nonProjectActivities.get("IDLE"),
                        count_spent, count_recieve, count_execute, count_escort, count_check,
                        count_approve, String.valueOf(count_pa_intensity), String.valueOf(count_tz_intensity),
                        cellStyle, cellStyle2, cellStyle4, cellStyle5, cellStyle13, cellStyle16, applicable);
                // Reset counters
                count_pa_intensity = 0;
                count_tz_intensity = 0;
                count_recieve = 0;
                count_execute = 0;
                count_escort = 0;
                count_check = 0;
                count_approve = 0;
                count_spent = 0;

                // Update previous user info
                previousUserId = currentUserId;
                previousUserFullName = work.getUser_fullname();
                task = Optional.empty();

                ui += 2; // Adjust index
            }
            System.out.println("row");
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

            // Column 5: Stage Receive
            double stageReceive = Double.parseDouble(handleNull(work.getStage_recieve(), "0.0"));
            setCellValueAndStyle(rowTask, 5, stageReceive, cellStyle2);

            // Column 6: Stage Execute with conditional styling based on PA Intensity
            double stageExecute = Double.parseDouble(handleNull(work.getStage_execute(), "0.0"));
            double paIntensity = Double.parseDouble(handleNull(work.getPa_intensity(), "0.0"));
            Cell cell6 = rowTask.createCell(6);
            cell6.setCellValue(stageExecute);
            cell6.setCellStyle((paIntensity - stageExecute) >= 0 ? cellStyle2 : cellStyle13);

            // Column 7: Outsource / PA Intensity
            if (work.getOutsource().equals("f")) {
                setCellValueAndStyle(rowTask, 7, "-", cellStyle3);
            } else {
                setCellValueAndStyle(rowTask, 7, work.getPa_intensity(), cellStyle3);
                count_outsource = paIntensity;
            }

            // Column 8: Stage Escort
            double stageEscort = Double.parseDouble(handleNull(work.getStage_escort(), "0.0"));
            setCellValueAndStyle(rowTask, 8, stageEscort, cellStyle2);

            // Column 9: Stage Check
            double stageCheck = Double.parseDouble(handleNull(work.getStage_check(), "0.0"));
            setCellValueAndStyle(rowTask, 9, stageCheck, cellStyle2);

            // Column 10: Stage Approve
            double stageApprove = Double.parseDouble(handleNull(work.getStage_approve(), "0.0"));
            setCellValueAndStyle(rowTask, 10, stageApprove, cellStyle2);

            // Column 11: Status ID with conditional styling
            String statusId = work.getStatus_id();
            Cell cell11 = rowTask.createCell(11);
            cell11.setCellValue(statusId);
            System.out.println("statusid: " + statusId);
            switch (statusId) {
                case "утверждено":
                    cell11.setCellStyle(cellStyle8);
                    break;
                case "в работе":
                    System.out.println("case в работе");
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
            System.out.println("uomPlan");
            // Column 12: UOM and UOM Plan
            // For example: "kg: 100.0" if work.getUom() returns "kg" and work.getUom_plan() is "100.0"
            System.out.println(work.getUom_plan());
            String s = handleNull(work.getUom_plan(), "0.0");
            System.out.println(s);
            double uomPlan = Double.parseDouble(handleNull(work.getUom_plan(), "0.0"));
            System.out.println("uomPlan 2");
            String uomValue = work.getUom() + ": " + uomPlan;
            setCellValueAndStyle(rowTask, 12, uomValue, cellStyle2);

            // Column 13: UOM Fact
            double uomFact = Double.parseDouble(handleNull(work.getUom_fact(), "0.0"));
            setCellValueAndStyle(rowTask, 13, uomFact, cellStyle2);

            // Column 14: Ratio of UOM Fact to UOM Plan
            double ratio = (uomPlan > 0.0) ? uomFact / uomPlan : 0;
            setCellValueAndStyle(rowTask, 14, ratio, cellStyle17);

            // Column 15: Plan Intensity (if not null)
            if (work.getPlan_intensity() != null) {
                double planIntensity = Double.parseDouble(handleNull(work.getPlan_intensity(), "0.0"));
                setCellValueAndStyle(rowTask, 15, planIntensity, cellStyle4);
            }

            // Column 16: Plan Intensity Out (if not null)
            if (work.getPlan_intensity_out() != null) {
                double planIntensityOut = Double.parseDouble(handleNull(work.getPlan_intensity_out(), "0.0"));
                setCellValueAndStyle(rowTask, 16, planIntensityOut, cellStyle4);
            }

            // Compute sum_intensity and update count_spent based on outsource flag

            if (work.getOutsource().equals("f")) {
                sum_intensity = stageReceive + stageExecute + stageEscort + stageCheck + stageApprove;
            } else {
                // When not outsourcing, use PA Intensity instead of Stage Execute.
                sum_intensity = stageReceive + paIntensity + stageEscort + stageCheck + stageApprove;
            }
            count_spent += sum_intensity;

            // Column 17: Sum Intensity
            setCellValueAndStyle(rowTask, 17, sum_intensity, cellStyle4);
            if (task.equals(Optional.empty())) {
                task = taskRepository.findByTaskNumber(work.getDesignation());

                if (task.isPresent()) {
                    TaskEntity t = task.get();
                    hasIndPlan = Boolean.TRUE.equals(t.getHasIndPlan()); // Avoids NullPointerException

                    if (isTaskInApplicableStatus(t)) {
                        taskWorkDates.clear();
                        taskWorkDates = taskWorkDateRepository.findByTaskId(t.getTaskId()).stream().map(TaskWorkDateDto::getDailyWorkDate).sorted().collect(Collectors.toList());
                        applicable = isTaskApplicable(taskWorkDates, startDate.getValue(), endDate.getValue());
                        taskWorkDates.clear();
                    }
                }

            }
            if (applicable) {
                if (hasIndPlan) {
                    double planIntensityOut = Double.parseDouble(handleNull(work.getPlan_intensity_out(), "0.0"));
                    double intensityRatio = (sum_intensity != 0) ? planIntensityOut / sum_intensity : 0.0;

                    // Set cell values and styles for intensity ratio and delta
                    // Assuming setCellStyleConditionally is still needed for intensity ratio
                    Cell intensityCell = rowTask.createCell(18);
                    intensityCell.setCellValue(intensityRatio);
                    setCellStyleConditionally(rowTask, 18, intensityRatio, cellStyle16, cellStyle13, cellStyle2);

                    delta = planIntensityOut - sum_intensity;
                    Cell deltaCell = rowTask.createCell(19);
                    deltaCell.setCellValue(delta);
                    deltaCell.setCellStyle(delta > 0 ? cellStyle4 : cellStyle6);
                } else {
                    setCellValueAndStyle(rowTask, 18, 0.0, cellStyle6);
                    setCellValueAndStyle(rowTask, 19, 0.0, cellStyle6);
                }
            } else {
                setCellValueAndStyle(rowTask, 18, "N/A", cellStyle5);
                setCellValueAndStyle(rowTask, 19, "N/A", cellStyle5);
            }

            // Set the remaining cells for customer, contract, request, and project.
            setCellValueAndStyle(rowTask, 20, work.getCustomer(), cellStyle5);
            setCellValueAndStyle(rowTask, 21, work.getContract(), cellStyle5);
            setCellValueAndStyle(rowTask, 22, work.getRequest(), cellStyle5);
            setCellValueAndStyle(rowTask, 23, work.getProject(), cellStyle5);

            // Update intensity counts if an individual plan exists.
            if (hasIndPlan) {
                count_pa_intensity += Double.parseDouble(handleNull(work.getPlan_intensity(), "0.0"));
                count_tz_intensity += Double.parseDouble(handleNull(work.getPlan_intensity_out(), "0.0"));
            }
            count_recieve += Double.parseDouble(handleNull(work.getStage_recieve(), "0.0"));
            count_execute += Double.parseDouble(handleNull(work.getStage_execute(), "0.0"));
            count_escort += Double.parseDouble(handleNull(work.getStage_escort(), "0.0"));
            count_check += Double.parseDouble(handleNull(work.getStage_check(), "0.0"));
            count_approve += Double.parseDouble(handleNull(work.getStage_approve(), "0.0"));
            ui++;

        }

        if (!worksBook.getWorkslist().isEmpty()) {
            try {
                userState.fillNonProjectActivitiesForUserReportCollectionDB(currentUserId, startDate.getValue(), endDate.getValue());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Map<String, Double> nonProjectActivities = getStringDoubleMap();

            // Iterate through non-project activities and create rows dynamically
            for (Map.Entry<String, Double> entry : nonProjectActivities.entrySet()) {
                createRowWithValues(nextSheet, ui++, previousUserId, previousUserFullName, entry.getKey(), entry.getValue());
            }

            ++ui;
            addTotal(nextSheet, ui, nonProjectActivities.get("Работы по бэк-офису"),
                    nonProjectActivities.get("Больничный"), nonProjectActivities.get("Отпуск"),
                    nonProjectActivities.get("Обучение"), nonProjectActivities.get("IDLE"), count_spent, count_recieve, count_execute, count_escort, count_check,
                    count_approve, String.valueOf(count_pa_intensity), String.valueOf(count_tz_intensity), cellStyle, cellStyle2,
                    cellStyle4, cellStyle5, cellStyle13, cellStyle16, applicable);
        }
    }

    private Map<String, Double> getStringDoubleMap() {
        Map<String, Double> nonProjectActivities = new HashMap<>();
        nonProjectActivities.put("Работы по бэк-офису", Double.parseDouble(handleNull(userState.getUserstatelist().get(0).getStage_adm(), "0.0")));
        nonProjectActivities.put("Больничный", Double.parseDouble(handleNull(userState.getUserstatelist().get(0).getStage_boln(), "0.0")));
        nonProjectActivities.put("Обучение", Double.parseDouble(handleNull(userState.getUserstatelist().get(0).getStage_study(), "0.0")));
        nonProjectActivities.put("Отпуск", Double.parseDouble(handleNull(userState.getUserstatelist().get(0).getStage_otpusk(), "0.0")));
        nonProjectActivities.put("IDLE", Double.parseDouble(handleNull(userState.getUserstatelist().get(0).getStage_idle(), "0.0")));
        return nonProjectActivities;
    }

    private void addTotal(Sheet sheet, int row, double adm, double boln, double otpusk, double study, double idle,
                          double count_spent, double count_recieve, double count_execute, double count_escort,
                          double count_check, double count_approve, String pa, String tz,
                          HSSFCellStyle cellStyle, HSSFCellStyle cellStyle2, HSSFCellStyle cellStyle4,
                          HSSFCellStyle cellStyle5, HSSFCellStyle cellStyle13, HSSFCellStyle cellStyle16, boolean applicable) {

        Row taskRow = sheet.createRow(row);

        // Basic Information
        setCellValueAndStyle(taskRow, 2, previousUserId, cellStyle);
        setCellValueAndStyle(taskRow, 3, previousUserFullName, cellStyle5);
        setCellValueAndStyle(taskRow, 4, "TOTAL", cellStyle);
        setCellValueAndStyle(taskRow, 5, count_recieve, cellStyle2);
        setCellValueAndStyle(taskRow, 6, count_execute, cellStyle2);
        setCellValueAndStyle(taskRow, 8, count_escort, cellStyle2);
        setCellValueAndStyle(taskRow, 9, count_check, cellStyle2);
        setCellValueAndStyle(taskRow, 10, count_approve, cellStyle2);

        // Placeholder Cells ("-") for columns 10-13
        for (int col = 11; col <= 14; col++) {
            setCellValueAndStyle(taskRow, col, "-", cellStyle);
        }

        // PA & TZ Intensity
        setCellValueAndStyle(taskRow, 15, Double.parseDouble(handleNull(pa, "0.0")), cellStyle4);
        setCellValueAndStyle(taskRow, 16, Double.parseDouble(handleNull(tz, "0.0")), cellStyle4);
        setCellValueAndStyle(taskRow, 17, count_spent + adm + boln + otpusk + idle + study, cellStyle4);

        if (applicable) {
            double tzValue = Double.parseDouble(handleNull(tz, "0.0"));
            double intensityRatio = (count_spent != 0) ? tzValue / count_spent : 0;
            double delta = tzValue - count_spent;

            // Set Intensity Ratio and Delta
            setCellValueAndStyle(taskRow, 18, intensityRatio, getIntensityCellStyle(intensityRatio, count_spent, cellStyle16, cellStyle13, cellStyle2));
            setCellValueAndStyle(taskRow, 19, delta, cellStyle4);
        } else {
            // Not Applicable (N/A)
            setCellValueAndStyle(taskRow, 18, "N/A", cellStyle5);
            setCellValueAndStyle(taskRow, 19, "N/A", cellStyle5);
        }
    }

    private void addTotalUser(
            String status, String uom, String uomFact, String uomPlan, String customerValue,
            String contractValue, String requestValue, String projectValue, Sheet sheet, int row,
            double adm, double boln, double otpusk, double study, double idle, double count_spent,
            double count_recieve, double count_execute, double count_escort, double count_check,
            double count_approve, String pa, String tz,
            HSSFCellStyle cellStyle, HSSFCellStyle cellStyle2, HSSFCellStyle cellStyle4,
            HSSFCellStyle cellStyle5, HSSFCellStyle cellStyle13, HSSFCellStyle cellStyle16,
            HSSFCellStyle cellStyle17, HSSFCellStyle cellStyle12, HSSFCellStyle cellStyle11,
            HSSFCellStyle cellStyle10, HSSFCellStyle cellStyle9, HSSFCellStyle cellStyle8, boolean applicable) {

        Row taskRow = sheet.createRow(row);

        // Basic Information
        setCellValueAndStyle(taskRow, 4, "TOTAL", cellStyle);
        setCellValueAndStyle(taskRow, 5, count_recieve, cellStyle2);
        setCellValueAndStyle(taskRow, 6, count_execute, cellStyle2);
        setCellValueAndStyle(taskRow, 8, count_escort, cellStyle2);
        setCellValueAndStyle(taskRow, 9, count_check, cellStyle2);
        setCellValueAndStyle(taskRow, 10, count_approve, cellStyle2);

        // Status
        setCellValueAndStyle(taskRow, 11, status, getStatusCellStyle(status, cellStyle8, cellStyle9, cellStyle11, cellStyle10, cellStyle12));

        // UOM Calculations
        double uomPlanValue;
        double uomFactValue;
        try {
            uomPlanValue = Double.parseDouble(handleNull(uomPlan, "0.0"));
            uomFactValue = Double.parseDouble(handleNull(uomFact, "0.0"));
            double uomRatio = (uomPlanValue > 0) ? uomFactValue / uomPlanValue : 0;
            setCellValueAndStyle(taskRow, 12, uom + ": " + uomPlanValue, cellStyle2);
            setCellValueAndStyle(taskRow, 13, uomFactValue, cellStyle2);
            setCellValueAndStyle(taskRow, 14, uomRatio, cellStyle17);

            // PA & TZ Intensity
            setCellValueAndStyle(taskRow, 15, Double.parseDouble(handleNull(pa, "0.0")), cellStyle4);
            setCellValueAndStyle(taskRow, 16, Double.parseDouble(handleNull(tz, "0.0")), cellStyle4);
            setCellValueAndStyle(taskRow, 17, count_spent + adm + boln + otpusk + idle + study, cellStyle4);
        } catch (NumberFormatException e) {
            log.error(e.getMessage());

        }
        if (applicable) {
            double tzValue = Double.parseDouble(handleNull(tz, "0.0"));
            double intensityRatio = (count_spent != 0) ? tzValue / count_spent : 0;
            double delta = tzValue - count_spent;

            // Set Intensity Ratio and Delta
            setCellValueAndStyle(taskRow, 18, intensityRatio, getIntensityCellStyle(intensityRatio, count_spent, cellStyle16, cellStyle13, cellStyle2));
            setCellValueAndStyle(taskRow, 19, delta, cellStyle4);
        } else {
            // Not Applicable (N/A)
            setNACellValue(taskRow, 18, cellStyle5);
            setNACellValue(taskRow, 19, cellStyle5);
        }

        // Customer, Contract, Request, and Project Values
        setCellValueAndStyle(taskRow, 20, customerValue, cellStyle5);
        setCellValueAndStyle(taskRow, 21, contractValue, cellStyle5);
        setCellValueAndStyle(taskRow, 22, requestValue, cellStyle5);
        setCellValueAndStyle(taskRow, 23, projectValue, cellStyle5);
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

    /* Sets a cell value to "N/A"  and applies a style.*/
    private void setNACellValue(Row row, int cellIndex, CellStyle style) {
        setCellValueAndStyle(row, cellIndex, "N/A", style);
    }

    private void formClear() {
        dataProjects.clear();
        dataSelect.clear();
        dataActivity.clear();
        dataApproved.clear();
        btnGenerate.setDisable(true);
        reportSwitch.setSelected(true);
        startDate.setVisible(true);
        startDate.setDisable(true);
        period = null;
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

    private boolean isTaskInApplicableStatus(TaskEntity task) {
        int statusHierarchy = task.getStatusId().getStatusHierarchy();
        return statusHierarchy == 3 || statusHierarchy == 4 || statusHierarchy == 5;
    }


    private boolean isTaskApplicable(List<LocalDate> taskWorkDates, LocalDate start, LocalDate end) {
        return !taskWorkDates.isEmpty() &&
                !start.isAfter(taskWorkDates.get(0)) &&
                !end.isBefore(taskWorkDates.get(taskWorkDates.size() - 1));
    }

    private void setCellStyleConditionally(Row row, int cellIndex, double intensityRatio,
                                           CellStyle styleGreaterEqualOne, CellStyle styleBetweenZeroOne, CellStyle styleZero) {
        if (intensityRatio >= 1) {
            row.getCell(cellIndex).setCellStyle(styleGreaterEqualOne);
        } else if (intensityRatio > 0) {
            row.getCell(cellIndex).setCellStyle(styleBetweenZeroOne);
        } else {
            row.getCell(cellIndex).setCellStyle(styleZero);
        }
    }

    public HSSFCellStyle createCellStyle(Workbook wb, short format, HorizontalAlignment alignment,
                                         VerticalAlignment verticalAlignment, BorderStyle borderStyle,
                                         IndexedColors fillColor, boolean wrapText) {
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

    private void createRowWithValues(Sheet sheet, int rowIndex, String userId, String userFullName, String activity, double value) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(2).setCellValue(userId);
        row.getCell(2).setCellStyle(cellStyle);
        row.createCell(3).setCellValue(userFullName);
        row.getCell(3).setCellStyle(cellStyle5);
        row.createCell(4).setCellValue(activity);
        row.getCell(4).setCellStyle(cellStyle18);
        row.createCell(16).setCellValue(value);
        row.getCell(16).setCellStyle(cellStyle19);
    }

    private static void openFile(String filePath) {
        try {
            File file = new File(filePath);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            } else {
                Runtime.getRuntime().exec("cmd /c start " + filePath);
            }
        } catch (IOException e) {
            log.error("Error opening file: {}", filePath, e);
        }
    }

    private String generateFileName() {
        if (reportSwitch.isSelected()) {
            return "Ресурсный_отчет_на_" + endDate.getValue() + ".xls";
        } else if (reportSwitchForYear.isSelected()) {
            return "Ресурсный_отчет_на_" + yearBox.getValue() + "_год.xls";
        } else if (reportSwitchForHalfYear.isSelected()) {
            return "Ресурсный_отчет_на_" + halfyearBox.getValue() + "_полугодие_" + yearBox.getValue() + "_года.xls";
        } else if (reportSwitchForQuarter.isSelected()) {
            return "Ресурсный_отчет_на_" + quarterBox.getValue() + "_квартал_" + yearBox.getValue() + "_года.xls";
        } else if (reportSwitchForMonth.isSelected()) {
            return "Ресурсный_отчет_на_" + monthBox.getValue() + "_" + yearBox.getValue() + "_года.xls";
        } else if (reportSwitchForPeriod.isSelected()) {
            return "Ресурсный_отчет_c_" + startDate.getValue() + "_по_" + endDate.getValue() + ".xls";
        } else {
            throw new IllegalArgumentException("No report type selected");
        }
    }

    private String generateSheetName() {
        if (reportSwitch.isSelected()) {
            return "Ресурсный отчет за " + endDate.getValue();
        } else if (reportSwitchForYear.isSelected()) {
            return "Ресурсный отчет за " + yearBox.getValue() + " год";
        } else if (reportSwitchForHalfYear.isSelected()) {
            return "Ресурсный отчет за " + halfyearBox.getValue() + " полугодие " + yearBox.getValue() + " года";
        } else if (reportSwitchForQuarter.isSelected()) {
            return "Ресурсный отчет за " + quarterBox.getValue() + " квартал " + yearBox.getValue() + " года";
        } else if (reportSwitchForMonth.isSelected()) {
            return "Ресурсный отчет за " + monthBox.getValue() + " " + yearBox.getValue() + " года";
        } else if (reportSwitchForPeriod.isSelected()) {
            return "Ресурсный отчет c " + startDate.getValue() + " по " + endDate.getValue();
        }
        return "Ресурсный отчет"; // Default name if no switch is selected
    }

    /* Sets a cell value and applies a style*/
    private void setCellValueAndStyle(Row row, int cellIndex, Object value, CellStyle style) {
        System.out.println("cellIndex: " + cellIndex + ", " + value + ", " + style);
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
        System.out.println("cellIndex: " + cellIndex + ", " + value + ", " + style.toString());
    }

    /*   Determines the appropriate cell style based on intensity ratio conditions*/
    private CellStyle getIntensityCellStyle(double ratio, double spent, CellStyle styleGreaterEqualOne, CellStyle styleBetweenZeroOne, CellStyle styleZero) {
        if (spent == 0 || ratio == 0) return styleZero;
        return (ratio >= 1) ? styleGreaterEqualOne : styleBetweenZeroOne;
    }

    /**
     * Creates a cell at the given index in the row, sets its value and style.
     */
    private void setCell(Row row, int cellIndex, Object value, CellStyle style) {
        Cell cell = row.createCell(cellIndex);
        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(String.valueOf(value));
        }
        cell.setCellStyle(style);
    }

    private void createSummaryRow(Sheet sheet, int rowIndex, String label, double value, CellStyle labelStyle, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        setCell(row, 11, label, labelStyle);
        setCell(row, 12, value, valueStyle);
        setCell(row, 15, 0 - value, valueStyle);
    }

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

    private void initializeCellStyles(Workbook wb) {
        cellStyle = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER,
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

    private String handleNull(String value, String defaultValue) {
        System.out.println(value);
        return (value == null || value.equals("null") || value.trim().isEmpty()) ? defaultValue : value;
    }

    public int returnMonth(String month) {
        switch (month) {
            case "Январь":
                return Calendar.JANUARY;     // Calendar.JANUARY == 0
            case "Февраль":
                return Calendar.FEBRUARY;    // Calendar.FEBRUARY == 1
            case "Март":
                return Calendar.MARCH;       // Calendar.MARCH == 2
            case "Апрель":
                return Calendar.APRIL;       // Calendar.APRIL == 3
            case "Май":
                return Calendar.MAY;         // Calendar.MAY == 4
            case "Июнь":
                return Calendar.JUNE;        // Calendar.JUNE == 5
            case "Июль":
                return Calendar.JULY;        // Calendar.JULY == 6
            case "Август":
                return Calendar.AUGUST;      // Calendar.AUGUST == 7
            case "Сентябрь":
                return Calendar.SEPTEMBER;   // Calendar.SEPTEMBER == 8
            case "Октябрь":
                return Calendar.OCTOBER;     // Calendar.OCTOBER == 9
            case "Ноябрь":
                return Calendar.NOVEMBER;    // Calendar.NOVEMBER == 10
            case "Декабрь":
                return Calendar.DECEMBER;    // Calendar.DECEMBER == 11
            default:
                throw new IllegalArgumentException("Invalid month: " + month);
        }
    }

}
