package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.domain.*;
import motyrev.interfaces.impls.CollectionUserState;
import motyrev.interfaces.impls.CollectionWorksBook;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hpsf.Decimal;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("timeSheetExportToExcel.fxml")
public class TimeSheetReportController implements Controller {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskPlanRepository taskPlanRepository;
    private final StageRepository stageRepository;
    private final StageDailyRepository stageDailyRepository;
    private final DailyWorkRepository dailyWorkRepository;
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
    private ComboBox periodBox;
    @FXML
    private RadioButton reportSwitch;
    /*@FXML
    private RadioButton reportSwitchForPeriod;*/
    @FXML
    private RadioButton reportSwitchForQuarter;
    @FXML
    private RadioButton reportSwitchForMonth;
    @FXML
    private RadioButton reportSwitchForYear;
    @FXML
    private RadioButton reportSwitchForHalfYear;
    /* @FXML
     private ToggleSwitch approveSwitch;*/
    @FXML
    private DatePicker startDate;
    @FXML
    private DatePicker endDate;

    private String period = null;
    private String contractNumber;
    private String customer;
    private String notApproved = "";

    private static final String SUPER_USER = "Super_user";
    private static final String ADMIN = "Admin";
    private static final String DEPARTMENT_HEAD = "Начальник отдела";
    private static final String LEAD_SPECIALIST = "Ведущий специалист";

    private static final String DATA_ERROR = "Ошибка data";
    private static final String TOTAL = "Итого";

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM");
    SimpleDateFormat sdf3 = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");

    private final AlertController alertController;
    private final DialogController dialogController;

    private final TimeSheetController timeSheetController;

    private ObservableList<ObservableList> dataSelect = FXCollections.observableArrayList();
    private ObservableList<ObservableList> dataProjects = FXCollections.observableArrayList();
    private ObservableList<ObservableList> dataRequests = FXCollections.observableArrayList();
    private ObservableList<ObservableList> dataActivity = FXCollections.observableArrayList();
    private ObservableList<ObservableList> dataActivityReq = FXCollections.observableArrayList();
    private ObservableList<ObservableList> dataApproved = FXCollections.observableArrayList();

    LocalDate firstQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(1), 1);
    LocalDate firstQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(3), 31);
    LocalDate secondQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(4), 1);
    LocalDate secondQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(6), 30);
    LocalDate thirdQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(7), 1);
    LocalDate thirdQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(9), 30);
    LocalDate fourthQuarterStart = LocalDate.of(LocalDate.now().getYear(), Month.of(10), 1);
    LocalDate fourthQuarterEnd = LocalDate.of(LocalDate.now().getYear(), Month.of(12), 31);
    Calendar myCalForDiff = new GregorianCalendar();
    String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
    FileOutputStream fileOut = null;
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    private final DBconnection dBconnection;
    private String user;
    GregorianCalendar startDateCalendar = new GregorianCalendar();
    GregorianCalendar endDateCalendar = new GregorianCalendar();
    GregorianCalendar date = new GregorianCalendar();
    ObservableList<ObservableList> data = FXCollections.observableArrayList();
    @FXML
    public ProgressBar genProgress;

    private final CollectionWorksBook worksBook;
    private final CollectionUserState userState;

    private static final String pattern = "yyyy-MM-dd";
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private String filePath = "";
    private String fileName = "";
    ArrayList<java.sql.Date> dailyWork = new ArrayList<>();
    private final YearsRangeRepository yearsRangeRepository;
    private int startYear = 2018;
    private int curYear = LocalDate.now().getYear();
    private HSSFCellStyle cellStyle2;
    private boolean applicable = false;
    private int sum_intensity;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(200);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        List<YearsRangeEntity> yearsRange = yearsRangeRepository.findAll();
        curYear = Integer.parseInt(yearsRange.get(0).getYear());
        startYear = Integer.parseInt(yearsRange.get(0).getStartYear());
        for (int i = startYear; i <= curYear; i++) {
            yearBox.getItems().add(String.valueOf(i));
        }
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
        reportSwitch.setSelected(true);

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

     /*   reportSwitchForPeriod.selectedProperty().addListener(observable -> {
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
        });*/

        reportSwitchForYear.selectedProperty().addListener(observable -> {
            if (reportSwitchForYear.isSelected()) {
                startDate.setVisible(true);
                startDate.setDisable(true);
                endDate.setVisible(false);
                monthBox.setVisible(false);
                quarterBox.setVisible(false);
                halfyearBox.setVisible(false);
                startDate.setValue(LocalDate.of(LocalDate.now().withYear(curYear).getYear(), Month.of(1), 1));
                yearBox.setVisible(true);
                yearBox.setLayoutX(182.0);
                yearBox.setValue(String.valueOf(LocalDate.now().withYear(curYear).getYear()));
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
                if (LocalDate.now().withYear(curYear).isBefore(LocalDate.of(LocalDate.now().withYear(curYear).getYear(), Month.of(6), 30))) {
                    halfyearBox.setValue("I");
                    startDate.setValue(LocalDate.of(LocalDate.now().withYear(curYear).getYear(), Month.of(1), 1));
                } else {
                    halfyearBox.setValue("II");
                    startDate.setValue(LocalDate.of(LocalDate.now().withYear(curYear).getYear(), Month.of(7), 1));
                }
                yearBox.setVisible(true);
                yearBox.setLayoutX(182.0);
                yearBox.setValue(String.valueOf(LocalDate.now().withYear(curYear).getYear()));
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
                yearBox.setLayoutX(182.0);
                yearBox.setValue(String.valueOf(LocalDate.now().withYear(curYear).getYear()));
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
                yearBox.setLayoutX(182.0);
                yearBox.setValue(String.valueOf(LocalDate.now().withYear(curYear).getYear()));
                startDate.setValue(LocalDate.of(LocalDate.now().withYear(curYear).getYear(), LocalDate.now().withYear(curYear).getMonth(), 1));
                endDate.setValue(LocalDate.now().withYear(curYear));
            }
        });

        monthBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue != null) {
                LocalDate oldLdstart = startDate.getValue();
                LocalDate newLdstart = oldLdstart.withMonth(timeSheetController.returnMonth(newValue) + 1);
                startDate.setValue(newLdstart);
                defineMaxDayOfMonth(newValue);
                checkIfNowIsWithinRange();
            }
        });

        yearBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue != null) {
                LocalDate oldLdstart = startDate.getValue();
                LocalDate newLdstart = oldLdstart.withYear(Integer.parseInt(newValue));
                startDate.setValue(newLdstart);
                if (monthBox.isVisible()) {
                    defineMaxDayOfMonth(monthBox.getValue());
                } else if (halfyearBox.isVisible()) {
                    defineHalfYearRange(halfyearBox.getValue());
                } else if (quarterBox.isVisible()) {
                    defineQuarterRange(quarterBox.getValue());
                } else {

                    LocalDate oldLdend = endDate.getValue();
                    LocalDate newLdend = oldLdend.withYear(Integer.parseInt(newValue)).withMonth(12).withDayOfMonth(31);
                    endDate.setValue(newLdend);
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

        endDate.valueProperty().addListener((observable) -> {
            System.out.println("startDate: " + startDate.getValue() + " endDate: " + endDate.getValue());
            btnGenerate.setDisable(
                    endDate.getValue() == null || (endDate.getValue() != null && endDate.getValue().isAfter(LocalDate.now().withYear(curYear))));
        });
        /**/
        StringConverter converter = new StringConverter<LocalDate>() {
            final DateTimeFormatter dateFormatter =
                    DateTimeFormatter.ofPattern(pattern);

            @Override
            public String toString(LocalDate date) {
                if (date != null) {
                    return dateFormatter.format(date);
                } else {
                    return "";
                }
            }

            @Override
            public LocalDate fromString(String string) {
                if (string != null && !string.isEmpty()) {
                    return LocalDate.parse(string, dateFormatter);
                } else {
                    return null;
                }
            }
        };

        startDate.setConverter(converter);
        endDate.setConverter(converter);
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

    private void defineMaxDayOfMonth(String value) {
        Calendar cal = Calendar.getInstance();
        cal.set(Integer.parseInt(yearBox.getValue()), timeSheetController.returnMonth(value), 1);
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

    public void show(ArrayList<Object> history, int backCount, String user, GregorianCalendar date) {
        formClear();
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        System.out.println("-------------");
        System.out.println("history: " + history);
        System.out.println("backCount: " + backCount);
        System.out.println("-------------");
        addData();
        // stage.setTitle(title);
        this.startDateCalendar = date;
        this.user = user;
        System.out.println("user: " + user);
        //  this.data = data;
        date.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH), date.get(GregorianCalendar.DAY_OF_MONTH));
        stage.show();
        // addData(date);

    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    public void exportToExcel() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        InputStream inp = null;
        Workbook wb = null;
        try {
            inp = Objects.requireNonNull(this.getClass().getResource("/templates/timeSheetReport.xls")).openStream();
            wb = WorkbookFactory.create(inp);
            cellStyle2 = (HSSFCellStyle) wb.createCellStyle();
            // cellStyle2.setDataFormat(wb.createDataFormat().getFormat("0.00"));
            cellStyle2.setAlignment(HorizontalAlignment.CENTER);
            cellStyle2.setBorderBottom(BorderStyle.THIN);
            cellStyle2.setBorderTop(BorderStyle.THIN);
            cellStyle2.setBorderLeft(BorderStyle.THIN);
            cellStyle2.setBorderRight(BorderStyle.THIN);
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        System.out.println("startDate: " + startDate.getValue() + " endDate: " + endDate.getValue());
        startDateCalendar.set(startDate.getValue().getYear(), startDate.getValue().getMonthValue() - 1, startDate.getValue().getDayOfMonth());

        endDateCalendar.set(endDate.getValue().getYear(), endDate.getValue().getMonthValue() - 1, endDate.getValue().getDayOfMonth());

        System.out.println("startDateCalendar: " + startDateCalendar.toString());
        System.out.println("endDateCalendar:" + endDateCalendar.toString());
        int sheetNum = 0;
        date.set(startDateCalendar.get(Calendar.YEAR), startDateCalendar.get(Calendar.MONTH), startDateCalendar.get(Calendar.DATE));
        while (date.before(endDateCalendar) || date.equals(endDateCalendar)) {

            fillCrossTab();
            Sheet sheet;
            if (sheetNum > 0) {

                wb.cloneSheet(0);
                wb.setSheetName(sheetNum + 1, months[date.get(Calendar.MONTH)] + " " + date.get(Calendar.YEAR));
                wb.setSheetOrder(months[date.get(Calendar.MONTH)] + " " + date.get(Calendar.YEAR), sheetNum);

                sheet = wb.getSheetAt(sheetNum);

                int lastRow = wb.getSheetAt(sheetNum).getLastRowNum();
                sheet.removeRow(sheet.getRow(2));
                for (int i = 4; i <= lastRow; i++) {
                    sheet.removeRow(sheet.getRow(i));
                }
            } else {
                sheet = wb.getSheetAt(sheetNum);
                wb.setSheetName(0, months[date.get(Calendar.MONTH)] + " " + date.get(Calendar.YEAR));
            }
            fillReportSheet(sheet, months[date.get(Calendar.MONTH)] + " " + date.get(Calendar.YEAR));
            date.add(Calendar.MONTH, 1);
            System.out.println("date:" + date);
            sheetNum++;
        }

        fillTotal(wb.getSheetAt(sheetNum));

        try {
            if (sdf2.format(startDateCalendar.getTime()).compareTo(sdf2.format(endDateCalendar.getTime())) == 0) {
                fileName = "Табель_" + user.substring(6, user.indexOf(",", 6)) + "_за_" + sdf2.format(endDateCalendar.getTime()) + ".xls";
                fileName = fileName.replaceAll(" ", "_");
                fileOut = new FileOutputStream(
                        path + fileName);
            } else {
                fileName = "Табель_" + user.substring(6, user.indexOf(",", 6)) + "_за_" + sdf2.format(startDateCalendar.getTime()) + "_" +
                        sdf2.format(endDateCalendar.getTime()) + ".xls";
                fileName = fileName.replaceAll(" ", "_");
                fileOut = new FileOutputStream(

                        path + fileName);
            }

            wb.write(fileOut);
            alertController.show(null, null, "Отчёт сохранён в каталоге 'Документы'", AlertController.AlertType.INFO, null);
            fileOut.close();
            wb.close();
            inp.close();
            fileOut.close();
            Desktop desktop = null;
            if (Desktop.isDesktopSupported()) {
                desktop = Desktop.getDesktop();
            }
            if (sdf2.format(startDateCalendar.getTime()).compareTo(sdf2.format(endDateCalendar.getTime())) == 0) {
                filePath = path + "Табель_" + user.substring(6, user.indexOf(",", 6)) + "_за_" + sdf2.format(endDateCalendar.getTime()) + ".xls";
            } else {
                filePath = path + "Табель_" + user.substring(6, user.indexOf(",", 6)) + "_за_" + sdf2.format(startDateCalendar.getTime()) + "_" +
                        sdf2.format(endDateCalendar.getTime()) + ".xls";
            }
            filePath = filePath.replaceAll(" ", "_");
            System.out.println(filePath);
            if (filePath != null) {
                if (desktop != null) {
                    desktop.open(new File(filePath));
                } else {
                    System.out.println("open...........");
                    Runtime.getRuntime().exec("cmd.exe /c start " + filePath);

                }
            }
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }

    }

    private void fillReportSheet(Sheet sheet, String period) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        Row row;
        row = sheet.createRow(1);
        row.createCell(1).setCellValue(user.substring(6, user.indexOf(",", 6)));
        row = sheet.createRow(2);
        row.createCell(1).setCellValue(period);
        for (int i = 1; i <= data.size(); i++) {
            System.out.println(data.get(i - 1));
            int cellNum = 1;
            row = sheet.createRow(i + 3);
            ObservableList rowData = data.get(i - 1);
            row.createCell(0).setCellValue(i);
            for (int j = 0; j < rowData.size(); j++) {
                if (j == 0 || j == 3) {
                    continue;
                }

                if (j > 3) {
                    double v = 0.00;
                    String o = (String) rowData.get(j);
                    System.out.println(o);
                    if (o != null && !o.isEmpty()) {
                        v = Double.parseDouble(o);
                    }
                    row.createCell(cellNum).setCellValue(v);
                    row.getCell(cellNum).setCellStyle(cellStyle2);

                } else {
                    row.createCell(cellNum).setCellValue((String) rowData.get(j));
                }
                cellNum++;
            }
        }
    }

    private void fillTotal(Sheet sheet) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        String effectivity = "";
        String effectivityInd = "";
        ArrayList<String> tasks = new ArrayList<>();
        data.clear();
        dBconnection.openDB();

        dBconnection.query(
                "select r.request_number, t.task_number, '?', '?', sum(dw.daily_intensity), sts.status_name, " +
                        "concat(cus.customer_name, ', ', t.task_number,', ',r.request_number,', ',sts.status_name) " +
                        "from public.task t join public.stage s on s.task_id = t.task_id " +
                        "left join public.request r on r.request_id = t.request_id  " +
                        "left join contract c on c.contract_id = r.contract_id " +
                        "left join customer cus on cus.customer_id = c.customer_id " +
                        "join status sts on sts.status_id = t.status_id " +
                        "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                        "join public.stage_daily sd on sd.stage_id = s.stage_id " +
                        "join public.daily_work dw on dw.daily_work_id = sd.daily_work_id " +
                        "join public.user u on u.user_id = dw.user_id where u.user_id_number ='" + user.substring(0, user.indexOf(",")) + "' " +
                        "and to_char(dw.daily_work_date,'yyyy-MM')>='" + sdf2.format(startDateCalendar.getTime()) + "' " +
                        "and dw.daily_work_date <='" + sdf.format(endDateCalendar.getTime()) + "' " +
                        "group by r.request_number, t.task_number, sts.status_name, cus.customer_name");

        try {
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    if (i == 2) {
                        tasks.add(dBconnection.getRs().getString(i));
                    }
                    if (i == 5) {
                        sum_intensity = (int) Double.parseDouble(dBconnection.getRs().getString(i));
                    }
                    System.out.println(dBconnection.getRs().getString(i));
                    row.add(dBconnection.getRs().getString(i));
                }

                data.add(row);
                System.out.println(data);
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
        int k = 0;
        for (String t : tasks) {
            double plan_out = 0.0;
            dailyWork.clear();
            Optional<TaskEntity> taskOpt = taskRepository.findByTaskNumber(t);
            if (taskOpt.isPresent()) {
                if (taskOpt.get().getHasIndPlan() != null && taskOpt.get().getHasIndPlan()) {
                    Optional<UserEntity> userOpt = userRepository.findByUserIdNumber(user.substring(0, user.indexOf(",")));
                    if (userOpt.isPresent()) {
                        Optional<TaskPlanEntity> taskPlanOpt = taskPlanRepository.findByTaskIdAndUserId(taskOpt.get(), userOpt.get());
                        if (taskPlanOpt.isPresent()) {
                            plan_out = taskPlanOpt.get().getPlanIntensityOut();
                        }
                    }
                }

                List<StageEntity> stageList = stageRepository.findByTaskId(taskOpt.get());
                for (StageEntity stageEntity : stageList) {
                    List<StageDailyEntity> stageDailyEntities = stageDailyRepository.findByStageId(stageEntity);
                    for (StageDailyEntity stageDailyEntity : stageDailyEntities) {
                        Optional<DailyWorkEntity> dw = dailyWorkRepository.findByDailyWorkId(stageDailyEntity.getDailyWorkId().getDailyWorkId());
                        if (dw.isPresent() && dw.get().getDailyIntensity() != 0) {
                            dailyWork.add(dw.get().getDailyWorkDate());
                        }

                    }

                }
                System.out.println("startDate.getValue()");
                System.out.println(startDate.getValue());
                System.out.println("endDate.getValue()");
                System.out.println(endDate.getValue());
                System.out.println("dailyWork.get(0).toLocalDate()");
                System.out.println(dailyWork.get(0).toLocalDate());
                applicable = (dailyWork.isEmpty() || !startDate.getValue().isAfter(dailyWork.get(0).toLocalDate())) &&
                        !endDate.getValue().isBefore(dailyWork.get(dailyWork.size() - 1).toLocalDate());
                System.out.println("applicable");
                System.out.println(applicable);
                if (applicable && taskOpt.get().getHasIndPlan() != null && taskOpt.get().getHasIndPlan()) {
                    if (sum_intensity != 0) {
                        effectivityInd = String.valueOf(plan_out / sum_intensity);
                    } else {
                        effectivityInd = String.valueOf(0);
                    }
                } else {
                    effectivityInd = "N/A";
                }

            }

            dBconnection.query("SELECT round(t.task_tz_intensity/(" +
                    "CASE " +
                    "WHEN t.task_out = false " +
                    "THEN sum(dw.daily_intensity) " +
                    "ELSE t.task_pa_intensity+sum(dw.daily_intensity) " +
                    "END " +
                    "), 1) as intense, t.task_tz_intensity, sum(dw.daily_intensity), t.task_out, t.task_pa_intensity FROM" +
                    " public.stage s" +
                    " join public.task t on t.task_id = s.task_id" +
                    " join public.stage_type st on st.stage_type_id = s.stage_type_id" +
                    " join public.stage_daily sd on sd.stage_id = s.stage_id " +
                    " join public.daily_work dw on dw.daily_work_id = sd.daily_work_id" +
                    " AND t.task_number='" + t + "'" +
                    " group by t.task_number, t.task_tz_intensity, t.task_out, t.task_pa_intensity");
            try {
                while (dBconnection.getRs().next()) {
                    effectivity = dBconnection.getRs().getString(1);

                    System.out.println("effectivity: " + effectivity);
                }
            } catch (SQLException e) {
                log.error(e.getMessage());
                e.printStackTrace();
            }
            data.get(k).set(2, effectivityInd.replace(".", ","));
            data.get(k).set(3, effectivity.replace(".", ","));

            k++;
        }
        dBconnection.closeDB();

        Row row;
        row = sheet.createRow(1);
        row.createCell(1).setCellValue(user.substring(6, user.indexOf(",", 6)));
        row = sheet.createRow(2);
        if (sdf2.format(startDateCalendar.getTime()).compareTo(sdf2.format(endDateCalendar.getTime())) == 0) {
            row.createCell(1).setCellValue(sdf2.format(endDateCalendar.getTime()));
        } else {
            row.createCell(1).setCellValue(sdf2.format(startDateCalendar.getTime()) + " - " + sdf2.format(endDateCalendar.getTime()));
        }

        for (int i = 0; i < data.size(); i++) {
            row = sheet.createRow(i + 5);
            row.createCell(0).setCellValue(i + 1);
            ObservableList rowData = data.get(i);
            for (int j = 0; j < rowData.size(); j++) {

                if (j > 1 && j < 5) {
                    double v = 0.00;
                    String o = (String) rowData.get(j);
                    if (o != null && !o.isEmpty()) {
                        if (o.contains(",")) {
                            String modified = o.replace(',', '.');
                            v = Double.parseDouble(modified);
                            row.createCell(j + 1).setCellValue(v);
                        } else {
                            if(!o.equals("N/A")) {
                                v = Double.parseDouble(o);
                                row.createCell(j + 1).setCellValue(v);
                            }else {
                                row.createCell(j + 1).setCellValue(o);
                            }
                        }

                    }
                    row.getCell(j + 1).setCellStyle(cellStyle2);
                } else {
                    row.createCell(j + 1).setCellValue((String) rowData.get(j));
                }

            }
        }
    }

    private void fillCrossTab() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        try {
            Double h = 0.0;

            dBconnection.openDB();
            data.clear();

            System.out.println("sdf2.format(date.getTime()): " + sdf2.format(date.getTime()));

            /*dBconnection.query("SELECT * " +
                    "FROM crosstab(" +
                    "'SELECT s.stage_id, t.task_number, st.stage_type_name, stn.stage_note_text, dw.day_num, dw.daily_intensity FROM " +
                    "public.stage s " +
                    "join public.task t on t.task_id = s.task_id " +
                    "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                    "join public.stage_daily sd on sd.stage_id = s.stage_id " +
                    "join public.daily_work dw on dw.daily_work_id = sd.daily_work_id " +
                    "join public.user u on u.user_id = dw.user_id " +
                    "left join public.stage_note stn on stn.stage_id = s.stage_id " +
                    "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + "'' AND u.user_id_number = ''"+ user.substring(1, user.indexOf(",")) +"'' " +
                    "AND (stn.stage_note_id = (SELECT max(stage_note_id) FROM public.stage_note stgn WHERE stgn.user_id = u.user_id AND stgn.stage_id = s.stage_id AND stgn.stage_note_date >= ''" + sdf2.format(date.getTime()) + "-01" +"'' AND stgn.stage_note_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + " 23:59:59" +"'') " +
                    "OR NOT EXISTS (SELECT stage_note_id FROM public.stage_note stgn WHERE stgn.stage_note_date >= ''" + sdf2.format(date.getTime()) + "-01" +"'' AND stgn.stage_note_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + " 23:59:59" +"'' " +
                    "AND stgn.stage_id = s.stage_id AND stgn.user_id = u.user_id)) " +
                    "ORDER BY t.task_number, s.stage_id', " +
                    "'SELECT d from generate_series(1,31) d') " +
                    "AS (stage_id integer, task_number text, stage_type_name text, stage_note text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                    "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                    "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                    "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                    "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                    "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)");*/

            dBconnection.query("SELECT * " +
                    "FROM crosstab(" +
                    "'SELECT s.stage_id, t.task_number, st.stage_type_name, ''Загр. врем. отключена'', dw.day_num, sum(dw.daily_intensity) FROM " +
                    "public.stage s " +
                    "join public.task t on t.task_id = s.task_id " +
                    "join public.stage_type st on st.stage_type_id = s.stage_type_id " +
                    "join public.stage_daily sd on sd.stage_id = s.stage_id " +
                    "join public.daily_work dw on dw.daily_work_id = sd.daily_work_id " +
                    "join public.user u on u.user_id = dw.user_id " +
                    "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" + sdf2.format(date.getTime()) +
                    "-" + checkMaximux() + "'' AND u.user_id_number = ''" + user.substring(0, user.indexOf(",")) + "'' " +
                    "GROUP BY t.task_number, s.stage_id, st.stage_type_name, dw.day_num " +
                    "ORDER BY t.task_number, s.stage_id', " +
                    "'SELECT d from generate_series(1,31) d') " +
                    "AS (stage_id integer, task_number text, stage_type_name text, stage_note text, day1 numeric, day2 numeric, day3 numeric, day4 numeric, day5 numeric, " +
                    "day6 numeric, day7 numeric, day8 numeric, day9 numeric, day10 numeric, " +
                    "day11 numeric, day12 numeric, day13 numeric, day14 numeric, day15 numeric, " +
                    "day16 numeric, day17 numeric, day18 numeric, day19 numeric, day20 numeric, " +
                    "day21 numeric, day22 numeric, day23 numeric, day24 numeric, day25 numeric, " +
                    "day26 numeric, day27 numeric, day28 numeric, day29 numeric, day30 numeric, day31 numeric)");

            System.out.println("Запрос выполнен: " + sdf3.format(new Date()));

            System.out.println("Заполнение ObservableList: " + sdf3.format(new Date()));

            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    System.out.println(i);

                    if (i > 4 & i <= 35) {
                        h += checkVal2(dBconnection.getRs().getString(i));
                    }

                    row.add(dBconnection.getRs().getString(i));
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
                    "WHERE dw.daily_work_date >= ''" + sdf2.format(date.getTime()) + "-01" + "'' AND dw.daily_work_date <= ''" + sdf2.format(date.getTime()) +"-"+ checkMaximux() + "'' AND u.user_id_number = ''"+ user.substring(1, user.indexOf(",")) +"'' " +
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

                    row.add(dBconnection.getRs().getString(i));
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
            /*errorAlert.setTitle("Ошибка базы данных");
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private Integer checkMaximux() {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        int max_date = 0;
        Calendar myCal = date;

        myCal.set(date.get(GregorianCalendar.YEAR), date.get(GregorianCalendar.MONTH), 1);
        myCalForDiff.set(endDateCalendar.get(GregorianCalendar.YEAR), endDateCalendar.get(GregorianCalendar.MONTH), 1);
        if (myCal.get(GregorianCalendar.YEAR) == myCalForDiff.get(GregorianCalendar.YEAR) &&
                myCal.get(GregorianCalendar.MONTH) == myCalForDiff.get(GregorianCalendar.MONTH)) {
            max_date = endDateCalendar.get(Calendar.DAY_OF_MONTH);
        } else {
            max_date = myCal.getActualMaximum(GregorianCalendar.DAY_OF_MONTH);
        }
        System.out.println("max_date: " + max_date);
        System.out.println("endDateCalendar.get(Calendar.DAY_OF_MONTH): " + endDateCalendar.get(Calendar.DAY_OF_MONTH));
        return max_date;
    }

    private Double checkVal2(String s) {
        if (s != null) {
            return Double.parseDouble(s);
        } else {
            return 0.0;
        }
    }

    private ObservableList dataSelect(String k) {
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
            /*errorAlert.setTitle(DATA_ERROR);
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataSelect;
    }

    private ObservableList dataProjects(String k) {
        try {
            dBconnection.openDB();
            dataProjects.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataProjects.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
           /* errorAlert.setTitle(DATA_ERROR);
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataProjects;
    }

    private ObservableList dataRequests(String k) {
        try {
            dBconnection.openDB();
            dataRequests.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataRequests.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
           /* errorAlert.setTitle(DATA_ERROR);
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataRequests;
    }

    private ObservableList dataActivity(String k) {
        try {
            dBconnection.openDB();
            dataActivity.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataActivity.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
          /*  errorAlert.setTitle(DATA_ERROR);
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataActivity;
    }

    private ObservableList dataActivityReq(String k) {
        try {
            dBconnection.openDB();
            dataActivityReq.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataActivityReq.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
            /*errorAlert.setTitle(DATA_ERROR);
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataActivityReq;
    }

    private ObservableList dataApproved(String k) {
        try {
            dBconnection.openDB();
            dataApproved.clear();
            dBconnection.query(k);
            while (dBconnection.getRs().next()) {
                ObservableList<String> row = FXCollections.observableArrayList();
                for (int i = 1; i <= dBconnection.getRs().getMetaData().getColumnCount(); i++) {
                    //Перебор колонок
                    row.add(dBconnection.getRs().getString(i));
                }
                dataApproved.add(row);
            }
            dBconnection.queryClose();
            dBconnection.closeDB();
        } catch (Exception e) {
           /* errorAlert.setTitle(DATA_ERROR);
            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();*/
            log.error(e.getMessage());
            e.printStackTrace();
        }
        return dataApproved;
    }

    private String generatePeriod() {
        if (!reportSwitch.isSelected()) {
            period = "dw.daily_work_date >= '" + startDate.getValue() + "' AND dw.daily_work_date <= '" + endDate.getValue() + "'";
        } else {
            period = "dw.daily_work_date = '" + endDate.getValue() + "'";
        }
        return period;
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType
            type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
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
        notApproved = "";
        //   approveSwitch.setSelected(false);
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
