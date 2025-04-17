package motyrev.controllers;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.dto.time_sheet_report.CrossTabTimeSheetNonProjectExportDto;
import motyrev.code.dto.time_sheet_report.CrossTabTimeSheetProjectExportDto;
import motyrev.code.dto.time_sheet_report.TimeSheetExportFullInfoDto;
import motyrev.domain.*;
import motyrev.domain.view.IntensityRatio;
import motyrev.repo.*;
import motyrev.repo.view.CrossTabTimeSheetNonProjectExportRepository;
import motyrev.repo.view.CrossTabTimeSheetProjectExportRepository;
import motyrev.repo.view.IntensityRatioRepository;
import motyrev.repo.view.TimeSheetExportFullInfoRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static motyrev.controllers.CommonController.openFile;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("timeSheetExportToExcel.fxml")
public class TimeSheetReportController implements Controller {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskPlanRepository taskPlanRepository;
    private final CrossTabTimeSheetProjectExportRepository crossTabTimeSheetProjectExportRepository;
    private final CrossTabTimeSheetNonProjectExportRepository crossTabTimeSheetNonProjectExportRepository;
    private final TimeSheetExportFullInfoRepository timeSheetExportFullInfoRepository;
    private final IntensityRatioRepository intensityRatioRepository;
    @FXML
    public ProgressBar genProgress;
    @FXML
    private ComboBox<String> yearBox;
    @FXML
    private ComboBox<String> halfYearBox;
    @FXML
    private ComboBox<String> quarterBox;
    @FXML
    private ComboBox<String> monthBox;
    @FXML
    private Button btnGenerate;
    @FXML
    private RadioButton reportSwitch;
    @FXML
    private RadioButton reportSwitchForQuarter;
    @FXML
    private RadioButton reportSwitchForMonth;
    @FXML
    private RadioButton reportSwitchForYear;
    @FXML
    private RadioButton reportSwitchForHalfYear;
    @FXML
    private DatePicker startDate;
    @FXML
    private DatePicker endDate;
    @FXML
    private Label txtLabel;

    private final AlertController alertController;
    private HSSFCellStyle cellStyle2, cellStyle3, cellStyle5;


    LocalDate firstQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(1), 1);
    LocalDate firstQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(3), 31);
    LocalDate secondQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(4), 1);
    LocalDate secondQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(6), 30);
    LocalDate thirdQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(7), 1);
    LocalDate thirdQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(9), 30);
    LocalDate fourthQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(10), 1);
    LocalDate fourthQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(12), 31);
    String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    private String user;
    private static final String pattern = "yyyy-MM-dd";
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final YearsRangeRepository yearsRangeRepository;
    private int lastAvailableYear = LocalDate.now().getYear();
    LocalDate monthStart = LocalDate.now();
    LocalDate monthEnd = LocalDate.now();

    public void exportToExcel() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        long monthsBetween = ChronoUnit.MONTHS.between(startDate.getValue(), endDate.getValue());
        final String resourcePath = "/templates/timeSheetReport.xls";
        txtLabel.setText("Ожидайте!");
        Task<Integer> taskResourceCalculate = new Task<Integer>() {
            @Override
            protected Integer call() throws Exception {
                double counter = 0;
                // Use try-with-resources to manage InputStream and Workbook cleanup
                try (InputStream inp = Objects.requireNonNull(getClass().getResourceAsStream(resourcePath)); Workbook wb = WorkbookFactory.create(inp)) {
                    initializeCellStyles(wb);
                    // Initialize cell style
                    cellStyle2 = (HSSFCellStyle) wb.createCellStyle();
                    cellStyle2.setDataFormat(wb.createDataFormat().getFormat("0.00"));
                    cellStyle2.setAlignment(HorizontalAlignment.CENTER);
                    cellStyle2.setBorderBottom(BorderStyle.THIN);
                    cellStyle2.setBorderTop(BorderStyle.THIN);
                    cellStyle2.setBorderLeft(BorderStyle.THIN);
                    cellStyle2.setBorderRight(BorderStyle.THIN);

                    LocalDate start = startDate.getValue();
                    LocalDate end = endDate.getValue();
                    int sheetNum = 0;
                    Sheet sheet;
                    while (start.isBefore(end)) {
                        counter = getCounter(counter, monthsBetween);
                        String sheetName = months[start.getMonthValue() - 1] + " " + start.getYear();
                        if (sheetNum == 0) {
                            // Use the existing first sheet
                            wb.setSheetName(0, sheetName);
                            sheet = wb.getSheetAt(0);
                        } else {
                            // Clone the first sheet for subsequent months
                            Sheet sheetCloned = wb.cloneSheet(0);
                            int sheetClonedIndex = wb.getSheetIndex(sheetCloned);
                            wb.setSheetName(sheetClonedIndex, sheetName);
                            wb.setSheetOrder(sheetName, sheetNum);
                            sheet = sheetCloned;
                            // Clean up extra rows (adjust indices as needed)
                            int lastRow = sheet.getLastRowNum();
                            sheet.removeRow(sheet.getRow(2));
                            for (int i = 4; i <= lastRow; i++) {
                                sheet.removeRow(sheet.getRow(i));
                            }
                        }
                        System.out.println("monthStart: " + monthStart);
                        System.out.println("monthEnd: " + monthEnd);
                        YearMonth yearMonth = YearMonth.from(start);
                        monthStart = yearMonth.atDay(1);
                        monthEnd = yearMonth.atEndOfMonth();
                        sheetNum++;
                        fillReportSheet(sheet, sheetName);
                        start = start.plusMonths(1);

                    }

                    // Add total summary sheet (assuming sheet at index sheetNum exists/was created)
                    fillTotal(wb.getSheetAt(sheetNum));

                    // Build the file name (extracting the username and date range)
                    String userName = user.substring(6, user.indexOf(",", 6));
                    String dateRange = startDate.getValue().format(formatter).equals(endDate.getValue().format(formatter)) ? startDate.getValue().format(formatter) : startDate.getValue().format(formatter) + " - " + endDate.getValue().format(formatter);

                    // Get the current timestamp in the format "yyyyMMdd_HHmmss"
                    String timestamp = sdf.format(new Date());
                    String fileName = String.format("Табель_%s_за_%s_%s.xls", userName, dateRange, timestamp).replaceAll(" ", "_");
                    String filePath = path + fileName;

                    // Write the workbook to file using try-with-resources
                    try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                        wb.write(fileOut);
                    }
                    Platform.runLater(() -> {
                        alertController.show(null, null, "Отчёт сохранён в каталоге 'Документы'", AlertController.AlertType.INFO, null);
                        openFile(filePath);
                        txtLabel.setText("");
                        formClear();
                    });

                }

                //counter = getCounter(counter, monthsBetween);
                return 0;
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


    private void fillReportSheet(Sheet sheet, String period) throws RuntimeException {
        // Set header rows
        String userName = user.substring(6, user.indexOf(",", 6));
        Row headerRow = sheet.createRow(1);
        headerRow.createCell(1).setCellValue(userName);

        headerRow = sheet.createRow(2);
        headerRow.createCell(1).setCellValue(period);
        String userId = user.substring(0, user.indexOf(","));

        System.out.println(monthStart + ": " + monthEnd);
        List<CrossTabTimeSheetProjectExportDto> dataProject = crossTabTimeSheetProjectExportRepository.findByUserIdNumberAndDailyWorkDateBetween(userId, monthStart, monthEnd);
        List<CrossTabTimeSheetNonProjectExportDto> dataNonProject = crossTabTimeSheetNonProjectExportRepository.findByUserIdNumberAndDailyWorkDateBetween(userId, monthStart, monthEnd);
       /* Map<CrossTabTimeSheetProjectExportDto, CrossTabTimeSheetProjectExportDto> dataProjectMap = new HashMap<>();
        for (CrossTabTimeSheetProjectExportDto crossTabTimeSheetProjectExport : dataProject) {
            dataProjectMap.computeIfPresent(crossTabTimeSheetProjectExport, (key, oldValue) -> {
                for (int j = 1; j <= 31; j++) {
                    try {
                        BigDecimal value = (BigDecimal) crossTabTimeSheetProjectExport.getClass().getMethod("getDay" + j).invoke(crossTabTimeSheetProjectExport);
                        double val = (value != null) ? value.doubleValue() : 0.0;
                        if (val != 0.0) {
                            oldValue.getClass().getMethod("setDay" + j, BigDecimal.class).invoke(oldValue, new BigDecimal(val));
                        }

                    } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }
                }
                return oldValue;
            });
            dataProjectMap.putIfAbsent(crossTabTimeSheetProjectExport, crossTabTimeSheetProjectExport);
        }
        int i = 1;
        for (Map.Entry<CrossTabTimeSheetProjectExportDto, CrossTabTimeSheetProjectExportDto> e : dataProjectMap.entrySet()) {
            Row row = sheet.createRow(3 + i);
            row.createCell(0).setCellValue(i++);
            setCellValueAndStyle(row, 1, e.getValue().getTaskNumber(), cellStyle5);
            setCellValueAndStyle(row, 2, e.getValue().getStageTypeName(), cellStyle5);
            for (int j = 1; j <= 31; j++) {
                try {
                    BigDecimal value = (BigDecimal) e.getValue().getClass().getMethod("getDay" + j).invoke(e.getValue());
                    double val = (value != null) ? value.doubleValue() : 0.0;
                    setCellValueAndStyle(row, 2 + j, val, cellStyle2);
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException re) {
                    throw new RuntimeException(re);
                }
            }
            setCellValueAndStyle(row, row.getLastCellNum(), e.getValue().sumAllDays(), cellStyle2);

        }
        Map<CrossTabTimeSheetNonProjectExportDto, CrossTabTimeSheetNonProjectExportDto> dataNonProjectMap = new HashMap<>();
        for (CrossTabTimeSheetNonProjectExportDto crossTabTimeSheetNonProjectExportDto : dataNonProject) {
            dataNonProjectMap.computeIfPresent(crossTabTimeSheetNonProjectExportDto, (key, oldValue) -> {
                for (int j = 1; j <= 31; j++) {
                    try {
                        BigDecimal value = (BigDecimal) crossTabTimeSheetNonProjectExportDto.getClass().getMethod("getDay" + j).invoke(crossTabTimeSheetNonProjectExportDto);
                        double val = (value != null) ? value.doubleValue() : 0.0;
                        if (val != 0.0) {
                            oldValue.getClass().getMethod("setDay" + j, BigDecimal.class).invoke(oldValue, new BigDecimal(val));
                        }

                    } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException re) {
                        throw new RuntimeException(re);
                    }
                }
                return oldValue;
            });
            dataNonProjectMap.putIfAbsent(crossTabTimeSheetNonProjectExportDto, crossTabTimeSheetNonProjectExportDto);
        }

        for (Map.Entry<CrossTabTimeSheetProjectExportDto, CrossTabTimeSheetProjectExportDto> e : dataProjectMap.entrySet()) {
            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            row.createCell(0).setCellValue(i++);
            setCellValueAndStyle(row, 1, e.getValue().getTaskNumber(), cellStyle5);
            setCellValueAndStyle(row, 2, e.getValue().getStageTypeName(), cellStyle5);
            for (int j = 1; j <= 31; j++) {
                try {
                    BigDecimal value = (BigDecimal) e.getValue().getClass().getMethod("getDay" + j).invoke(e.getValue());
                    double val = (value != null) ? value.doubleValue() : 0.0;
                    setCellValueAndStyle(row, 2 + j, val, cellStyle2);
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException re) {
                    throw new RuntimeException(re);
                }
            }
            setCellValueAndStyle(row, row.getLastCellNum(), e.getValue().sumAllDays(), cellStyle2);

        }
*/
        int i = 1;
        double total = 0.0;
        Row row = null;
        Set<String> taskAndStage = new TreeSet<>();
        for (CrossTabTimeSheetProjectExportDto crossTabTimeSheetProjectExport : dataProject) {
            if (!taskAndStage.contains(crossTabTimeSheetProjectExport.getTaskNumber() + ":" + crossTabTimeSheetProjectExport.getStageTypeName())) {
                if (row != null) {
                    setCellValueAndStyle(row, row.getLastCellNum(), total, cellStyle2);
                }
                row = sheet.createRow(3 + i);
                row.createCell(0).setCellValue(i++);
                setCellValueAndStyle(row, 1, crossTabTimeSheetProjectExport.getTaskNumber(), cellStyle5);
                setCellValueAndStyle(row, 2, crossTabTimeSheetProjectExport.getStageTypeName(), cellStyle5);
                taskAndStage.add(crossTabTimeSheetProjectExport.getTaskNumber() + ":" + crossTabTimeSheetProjectExport.getStageTypeName());
                total = 0.0;
            }

            for (int j = 1; j <= 31; j++) {
                try {
                    BigDecimal value = (BigDecimal) crossTabTimeSheetProjectExport.getClass().getMethod("getDay" + j).invoke(crossTabTimeSheetProjectExport);
                    double val = (value != null) ? value.doubleValue() : 0.0;
                    total += val;
                    if (val != 0.0) {
                        setCellValueAndStyle(row, 2 + j, value, cellStyle2);
                    } else {
                        if (row.getCell(2 + j) == null) {
                            setCellValueAndStyle(row, 2 + j, 0.0, cellStyle2);
                        }
                    }
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
            }


        }
        if (row != null) {
            setCellValueAndStyle(row, row.getLastCellNum(), total, cellStyle2);
        }
        taskAndStage.clear();
        row = null;
        Set<String> type = new TreeSet<>();
        for (CrossTabTimeSheetNonProjectExportDto crossTabTimeSheetNonProjectExport : dataNonProject) {
            if (!type.contains(crossTabTimeSheetNonProjectExport.getStageTypeName())) {
                if (row != null) {
                    setCellValueAndStyle(row, row.getLastCellNum(), total, cellStyle2);
                }
                row = sheet.createRow(sheet.getLastRowNum() + 1);
                row.createCell(0).setCellValue(i++);
                setCellValueAndStyle(row, 1, crossTabTimeSheetNonProjectExport.getUserTask(), cellStyle5);
                setCellValueAndStyle(row, 2, crossTabTimeSheetNonProjectExport.getStageTypeName(), cellStyle5);
                type.add(crossTabTimeSheetNonProjectExport.getStageTypeName());
                total = 0.0;
            }
            for (int j = 1; j <= 31; j++) {
                try {
                    BigDecimal value = (BigDecimal) crossTabTimeSheetNonProjectExport.getClass().getMethod("getDay" + j).invoke(crossTabTimeSheetNonProjectExport);
                    double val = (value != null) ? value.doubleValue() : 0.0;
                    total += val;
                    if (val != 0.0) {
                        setCellValueAndStyle(row, 2 + j, value, cellStyle2);
                    } else {
                        if (row.getCell(2 + j) == null) {
                            setCellValueAndStyle(row, 2 + j, 0.0, cellStyle2);
                        }
                    }
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        if (row != null) {
            setCellValueAndStyle(row, row.getLastCellNum(), total, cellStyle2);
        }
        type.clear();

    }

    /*    private <T> double fillRowWithValues(Row row, T record, CellStyle cellStyle2) {
            double total = 0.0;
            for (int j = 1; j <= 31; j++) {
                try {
                    BigDecimal value = (BigDecimal) record.getClass().getMethod("getDay" + j).invoke(record);
                    double val = (value != null) ? value.doubleValue() : 0.0;
                    total += val;
                    if (val != 0.0) {
                        setCellValueAndStyle(row, 2 + j, value, cellStyle2);
                    } else {
                        if (row.getCell(2 + j) == null) {
                            setCellValueAndStyle(row, 2 + j, 0.0, cellStyle2);
                        }
                    }
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    throw new RuntimeException("Error processing day values", e);
                }
            }
            return total;
        }*/
    private void fillTotal(Sheet sheet) {
        System.out.println("fillTotal");
        Row headerRow = sheet.createRow(1);
        headerRow.createCell(1).setCellValue(user.substring(6, user.indexOf(",", 6)));

        headerRow = sheet.createRow(2);
        headerRow.createCell(1).setCellValue(startDate.getValue().format(formatter).equals(endDate.getValue().format(formatter)) ? endDate.getValue().format(formatter) : startDate.getValue().format(formatter) + " - " + endDate.getValue().format(formatter));

        String userId = user.substring(0, user.indexOf(","));
        Map<TimeSheetExportFullInfoDto, Double> groupedDataTotal = new TreeMap<>();
        List<TimeSheetExportFullInfoDto> dataTotal = timeSheetExportFullInfoRepository.findByUserIdNumberAndDailyWorkDateBetween(userId, startDate.getValue(), endDate.getValue());
        for (TimeSheetExportFullInfoDto timeSheetExportFullInfoDto : dataTotal) {
            groupedDataTotal.computeIfPresent(timeSheetExportFullInfoDto, (key, oldValue) -> oldValue + timeSheetExportFullInfoDto.getTotalIntensity().doubleValue());
            groupedDataTotal.putIfAbsent(timeSheetExportFullInfoDto, timeSheetExportFullInfoDto.getTotalIntensity().doubleValue());
        }


        System.out.println(groupedDataTotal);
        int i = 1;
        for (Map.Entry<TimeSheetExportFullInfoDto, Double> e : groupedDataTotal.entrySet()) {

            Row row = sheet.createRow(3 + i);
            row.createCell(0).setCellValue(i++);
            setCellValueAndStyle(row, 1, e.getKey().getRequestNumber(), cellStyle5);

            String taskNumber = e.getKey().getTaskNumber();
            setCellValueAndStyle(row, 2, taskNumber, cellStyle5);

            double planOut = getPlannedIntensity(taskNumber);
            //  boolean applicable = isTaskApplicable(taskNumber);
            boolean applicable = isTaskInApplicableStatus(e.getKey().getStatusName());
            double sum_intensity = e.getValue();
            if (applicable && planOut > 0 && sum_intensity > 0) {
                setCellValueAndStyle(row, 3, planOut / fetchIntensity(taskNumber), cellStyle2);
            } else {
                setCellValueAndStyle(row, 3, "-", cellStyle3);
            }
            if (applicable) {
                setCellValueAndStyle(row, 4, fetchEffectivity(taskNumber), cellStyle2);
            } else {
                setCellValueAndStyle(row, 4, "-", cellStyle3);
            }

            setCellValueAndStyle(row, 5, sum_intensity, cellStyle2);
            setCellValueAndStyle(row, 6, e.getKey().getStatusName(), cellStyle5);
            setCellValueAndStyle(row, 7, e.getKey().getFullInfo(), cellStyle5);
        }

    }

    private double getPlannedIntensity(String taskNumber) {
        return taskRepository.findByTaskNumber(taskNumber).filter(task -> Boolean.TRUE.equals(task.getHasIndPlan())).flatMap(task -> userRepository.findByUserIdNumber(user.substring(0, user.indexOf(","))).flatMap(user -> taskPlanRepository.findByTaskIdAndUserId(task, user))).map(TaskPlanEntity::getPlanIntensityOut).orElse(0.0);
    }

    private boolean isTaskInApplicableStatus(String status) {
        return status.equalsIgnoreCase("утверждено");
    }

    private double fetchEffectivity(String taskNumber) {
        System.out.println("fetchEffectivity");
        Optional<IntensityRatio> ratio = intensityRatioRepository.findByTaskNumber(taskNumber);
        return ratio.map(intensityRatio -> intensityRatio.getIntensityRatio().doubleValue()).orElse(0.0);
    }

    private double fetchIntensity(String taskNumber) {
        System.out.println("fetchIntensity");
        Optional<IntensityRatio> ratio = intensityRatioRepository.findByTaskNumber(taskNumber);
        return ratio.map(intensityRatio -> intensityRatio.getSum().doubleValue()).orElse(0.0);

    }

    private void formClear() {
        btnGenerate.setDisable(true);
        reportSwitch.setSelected(true);
        startDate.setVisible(true);
        startDate.setDisable(true);
    /*    startDate.setValue(null);
        endDate.setValue(null);*/
        txtLabel.setText("");
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }

    @FXML
    private void initialize() {
        setupStage();
        initializeYearData();
        initializeQuarterDates();
        setupComboBoxes();
        setupDateListeners();
        setupReportSwitchListeners();

        setupConverters();
    }

    private void setupStage() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);
    }

    private void initializeYearData() {
        List<YearsRangeEntity> yearsRange = yearsRangeRepository.findAll();
        lastAvailableYear = Integer.parseInt(yearsRange.get(0).getYear());
        int startYear = Integer.parseInt(yearsRange.get(0).getStartYear());

        for (int i = startYear; i <= lastAvailableYear; i++) {
            yearBox.getItems().add(String.valueOf(i));
        }
    }

    private void initializeQuarterDates() {
        firstQuarterStart = firstQuarterStart.withYear(lastAvailableYear);
        firstQuarterEnd = firstQuarterEnd.withYear(lastAvailableYear);
        secondQuarterStart = secondQuarterStart.withYear(lastAvailableYear);
        secondQuarterEnd = secondQuarterEnd.withYear(lastAvailableYear);
        thirdQuarterStart = thirdQuarterStart.withYear(lastAvailableYear);
        thirdQuarterEnd = thirdQuarterEnd.withYear(lastAvailableYear);
        fourthQuarterStart = fourthQuarterStart.withYear(lastAvailableYear);
        fourthQuarterEnd = fourthQuarterEnd.withYear(lastAvailableYear);
    }

    private void setupComboBoxes() {
        halfYearBox.getItems().addAll("I", "II");
        quarterBox.getItems().addAll("I", "II", "III", "IV");
        monthBox.getItems().addAll("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь");
    }

    private void setupReportSwitchListeners() {
        reportSwitch.selectedProperty().addListener(observable -> configureReportSwitch());
        reportSwitchForYear.selectedProperty().addListener(observable -> configureYearSwitch());
        reportSwitchForHalfYear.selectedProperty().addListener(observable -> configureHalfYearSwitch());
        reportSwitchForQuarter.selectedProperty().addListener(observable -> configureQuarterSwitch());
        reportSwitchForMonth.selectedProperty().addListener(observable -> configureMonthSwitch());
    }

    private void configureReportSwitch() {
        System.out.println("configureReportSwitch");
        boolean selected = reportSwitch.isSelected();
        startDate.setVisible(selected);
        startDate.setDisable(selected);
        monthBox.setVisible(false);
        quarterBox.setVisible(false);
        halfYearBox.setVisible(false);
        yearBox.setVisible(false);
        endDate.setVisible(selected);

        if (selected) {
            startDate.setValue(LocalDate.of(2018, 1, 1));
            endDate.setValue(LocalDate.now().withYear(lastAvailableYear));
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void configureYearSwitch() {
        System.out.println("configureYearSwitch");
        boolean selected = reportSwitchForYear.isSelected();
        startDate.setVisible(selected);
        startDate.setDisable(selected);
        endDate.setVisible(false);
        monthBox.setVisible(false);
        quarterBox.setVisible(false);
        halfYearBox.setVisible(false);

        if (selected) {
            startDate.setValue(LocalDate.of(lastAvailableYear, 1, 1));
            yearBox.setVisible(true);
            yearBox.setLayoutX(182.0);
            yearBox.setValue(String.valueOf(lastAvailableYear));
            endDate.setValue(LocalDate.now().withYear(lastAvailableYear));
            defineYearRange(yearBox.getValue());
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void configureHalfYearSwitch() {
        System.out.println("configureHalfYearSwitch");
        boolean selected = reportSwitchForHalfYear.isSelected();
        startDate.setVisible(false);
        endDate.setVisible(false);
        monthBox.setVisible(false);
        quarterBox.setVisible(false);
        halfYearBox.setVisible(selected);
        yearBox.setVisible(selected);
        yearBox.setLayoutX(182.0);
        yearBox.setValue(String.valueOf(endDate.getValue().getYear()));

        if (selected) {
            halfYearBox.setValue(LocalDate.now().getMonthValue() <= 6 ? "I" : "II");
            defineHalfYearRange(halfYearBox.getValue());
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void configureQuarterSwitch() {
        System.out.println("configureQuarterSwitch");
        boolean selected = reportSwitchForQuarter.isSelected();
        startDate.setVisible(false);
        endDate.setVisible(false);
        monthBox.setVisible(false);
        halfYearBox.setVisible(false);
        quarterBox.setVisible(selected);
        yearBox.setVisible(selected);
        yearBox.setLayoutX(182.0);
        yearBox.setValue(String.valueOf(endDate.getValue().getYear()));

        if (selected) {
            quarterBox.setValue(LocalDate.now().getMonthValue() <= 3 ? "I" : LocalDate.now().getMonthValue() <= 6 ? "II" : LocalDate.now().getMonthValue() <= 9 ? "III" : "IV");
            defineQuarterRange(quarterBox.getValue());
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void configureMonthSwitch() {
        System.out.println("configureMonthSwitch");
        boolean selected = reportSwitchForMonth.isSelected();
        startDate.setVisible(false);
        endDate.setVisible(false);
        quarterBox.setVisible(false);
        halfYearBox.setVisible(false);
        monthBox.setVisible(selected);
        yearBox.setVisible(selected);
        yearBox.setLayoutX(182.0);
        yearBox.setValue(String.valueOf(endDate.getValue().getYear()));

        if (selected) {
            monthBox.setValue(monthBox.getItems().get(LocalDate.now().getMonthValue() - 1));
            defineMonthRange(monthBox.getValue());
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void setupDateListeners() {
        monthBox.valueProperty().addListener((observable, oldValue, newValue) -> defineMonthRange(newValue));
        yearBox.valueProperty().addListener((observable, oldValue, newValue) -> defineYearRange(newValue));
        halfYearBox.valueProperty().addListener((observable, oldValue, newValue) -> defineHalfYearRange(newValue));
        quarterBox.valueProperty().addListener((observable, oldValue, newValue) -> defineQuarterRange(newValue));
        endDate.valueProperty().addListener(observable -> validateGenerateButton());
    }

    private void defineMonthRange(String newValue) {
        System.out.println("defineMonthRange");
        startDate.setValue(startDate.getValue().withMonth(returnMonth(newValue) + 1));
        defineMaxDayOfMonth(newValue);
        //checkIfNowIsWithinRange();
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void defineYearRange(String newValue) {
        System.out.println("defineYearRange");
        startDate.setValue(startDate.getValue().withYear(Integer.parseInt(newValue)));
        endDate.setValue(endDate.getValue().withYear(Integer.parseInt(newValue)));
        if (reportSwitchForYear.isSelected()) {
            endDate.setValue(endDate.getValue().withMonth(12).withDayOfMonth(31));
        }

        //  checkIfNowIsWithinRange();
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }


    private void defineQuarterRange(String value) {
        System.out.println("defineQuarterRange");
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
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void defineHalfYearRange(String value) {
        System.out.println("defineHalfYearRange");
        if (value.equals("I")) {
            startDate.setValue(firstQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(secondQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
        if (value.equals("II")) {
            startDate.setValue(thirdQuarterStart.withYear(Integer.parseInt(yearBox.getValue())));
            endDate.setValue(fourthQuarterEnd.withYear(Integer.parseInt(yearBox.getValue())));
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    @SuppressWarnings("MagicConstant")
    private void defineMaxDayOfMonth(String value) {
        System.out.println("defineMaxDayOfMonth");
        Calendar cal = Calendar.getInstance();
        cal.set(Integer.parseInt(yearBox.getValue()), returnMonth(value), 1);
        int res = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        endDate.setValue(LocalDate.of(Integer.parseInt(yearBox.getValue()), returnMonth(value) + 1, res));
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void checkIfNowIsWithinRange() {
        System.out.println("checkIfNowIsWithinRange");
        if (LocalDate.now().withYear(lastAvailableYear).isAfter(startDate.getValue()) && LocalDate.now().withYear(lastAvailableYear).isBefore(endDate.getValue())) {
            endDate.setValue(LocalDate.now().withYear(lastAvailableYear));
        }
        System.out.println("startDate: " + startDate.getValue());
        System.out.println("endDate: " + endDate.getValue());
    }

    private void validateGenerateButton() {
        btnGenerate.setDisable(endDate.getValue() == null);
    }

    private void setupConverters() {
        StringConverter<LocalDate> converter = new StringConverter<LocalDate>() {
            final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(pattern);

            @Override
            public String toString(LocalDate date) {
                return date != null ? dateFormatter.format(date) : "";
            }


            @Override
            public LocalDate fromString(String string) {
                return (string != null && !string.isEmpty()) ? LocalDate.parse(string, dateFormatter) : null;
            }
        };

        startDate.setConverter(converter);
        endDate.setConverter(converter);
    }


    public void show(ArrayList<Object> history, int backCount, String user) {
        formClear();
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        addData();
        this.user = user;
        System.out.println("user: " + user);
        stage.show();

    }

    public void addData() {
        formClear();
        startDate.setValue(LocalDate.of(2018, 1, 1));
        endDate.setValue(LocalDate.now().withYear(lastAvailableYear));
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    private void initializeCellStyles(Workbook wb) {
        cellStyle2 = createCellStyle(wb, (short) 2, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, BorderStyle.THIN, null, false);
        cellStyle3 = createCellStyle(wb, (short) 49, HorizontalAlignment.CENTER, VerticalAlignment.CENTER, BorderStyle.THIN, IndexedColors.LIGHT_YELLOW, false);
        cellStyle5 = createCellStyle(wb, (short) 49, HorizontalAlignment.LEFT, VerticalAlignment.CENTER, BorderStyle.THIN, null, false);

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
}
