package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import motyrev.code.custom.CalendarCell;
import motyrev.code.DBconnection;
import motyrev.domain.YearsRangeEntity;
import motyrev.repo.YearsRangeRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;


@RequiredArgsConstructor
@Component
@FxmlView("calendar.fxml")
public class CalendarController {
    @FXML
    public TextField currentYear;
    @FXML
    public TextField startYear;
    @FXML
    public Button currentYearApply;
    @FXML
    private TableView<Months> calendarView;
    @FXML
    private Label yearLabel;
    private String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
    private ObservableList<Months> list;
    private TableColumn<Months, String>[] tableColumnDays = new TableColumn[31];
    private Calendar c = Calendar.getInstance();
    private Calendar calendar = Calendar.getInstance();
    private final DBconnection dBconnection;
    private static ResultSet res;
    public static final String YEAR = "year";
    public static final String MONTH = "month";
    public static final String DAY = "day";
    public static final String TYPE = "type";
    private Stage stage;
    @FXML
    AnchorPane calendarPane;
    private final YearsRangeRepository
            yearsRangeRepository;
    private static String currentYearValue = String.valueOf(LocalDate.now().getYear());
    private String startYearValue = "2018";
    private final int maxLength = 4;
    private final DialogController dialogController;
    private final AlertController alertController;

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(calendarPane));
        stage.setMinHeight(100);
        stage.setMinWidth(100);
        stage.setResizable(false);
        stage.initModality(Modality.WINDOW_MODAL);

        startYear.textProperty().addListener((ov, oldValue, newValue) -> {
            boolean valid = true;
            if (!newValue.matches("\\d*")) {
                startYear.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (startYear.getText().length() > maxLength) {
                String s = startYear.getText().substring(0, maxLength);
                startYear.setText(s);
            }
            currentYearApply.setDisable(Integer.parseInt(startYearValue) == Integer.parseInt(newValue));
        });

        currentYear.textProperty().addListener((ov, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                currentYear.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (currentYear.getText().length() > maxLength) {
                String s = currentYear.getText().substring(0, maxLength);
                currentYear.setText(s);
            }
            currentYearApply.setDisable(Integer.parseInt(currentYearValue) == Integer.parseInt(newValue));
        });
        List<YearsRangeEntity> years = yearsRangeRepository.findAll();
        if (years.size() > 0) {
            currentYearValue = years.get(0).getYear();
            startYearValue = years.get(0).getStartYear();
            calendar.set(Calendar.YEAR, Integer.parseInt(currentYearValue));
            c.set(Calendar.YEAR, Integer.parseInt(currentYearValue));
        } else {
            YearsRangeEntity y = new YearsRangeEntity();
            y.setYear(currentYearValue);
            y.setStartYear(startYearValue);
            yearsRangeRepository.save(y);
        }
        yearLabel.setText(currentYearValue);
        startYear.setText(startYearValue);
        currentYear.setText(currentYearValue);
        yearLabel.setTextFill(Color.RED);
        calendarView.getSelectionModel().setCellSelectionEnabled(true);
        calendarView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ObservableList<TableColumn<Months, ?>> columns = calendarView.getColumns();
        TableColumn<Months, String> tableColumn = new TableColumn<>("Месяц");
        tableColumn.setCellValueFactory(new PropertyValueFactory<>(MONTH));
        tableColumn.setStyle("-fx-alignment: CENTER;");
        tableColumn.setSortable(false);
        list = getMonthList();
        calendarView.setItems(list);
        columns.add(tableColumn);
        fillCalendar(Integer.parseInt(currentYearValue), "create");
        Collections.addAll(columns, tableColumnDays);
    }

    public void show() {
        stage.showAndWait();
    }

    public ObservableList<Months> getMonthList() {

        Months m1 = new Months(months[0]);
        Months m2 = new Months(months[1]);
        Months m3 = new Months(months[2]);
        Months m4 = new Months(months[3]);
        Months m5 = new Months(months[4]);
        Months m6 = new Months(months[5]);
        Months m7 = new Months(months[6]);
        Months m8 = new Months(months[7]);
        Months m9 = new Months(months[8]);
        Months m10 = new Months(months[9]);
        Months m11 = new Months(months[10]);
        Months m12 = new Months(months[11]);
        return FXCollections.observableArrayList(m1, m2, m3, m4, m5, m6, m7, m8, m9, m10, m11, m12);
    }

    private void fillCalendar(int year, String action) {
        getCalendarData();
        CalendarCell.setRes(res);
        for (int i = 1; i <= tableColumnDays.length; i++) {
            if (action.equals("create")) {
                tableColumnDays[i - 1] = new TableColumn<>("" + i);
                tableColumnDays[i - 1].setSortable(false);
            }
            tableColumnDays[i - 1].setCellValueFactory(new PropertyValueFactory<>("day" + i));
            tableColumnDays[i - 1].setCellFactory(column -> {
                CalendarCell<Months, String> cc = CalendarCell.createCalendarCell();
                cc.setYear(year);
                return cc;
            });
        }

        closeResources();
    }

    ResultSet getCalendarData() {
        dBconnection.openDB();
        try {
            res = dBconnection.getC().prepareStatement("SELECT * FROM public.calendar", ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE)
                    .executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public void updateCalendarCell(CalendarCell<Months, String> cc, ActionEvent event) {
        dBconnection.openDB();
        try {
            res = dBconnection.getC().prepareStatement("SELECT * FROM public.calendar", ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE)
                    .executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        Object source = event.getSource();
        if (!(source instanceof MenuItem)) {
            return;
        }
        MenuItem menuItem = (MenuItem) source;
        calendar.set(cc.getYear(), cc.getIndex(), Integer.parseInt(cc.getItem()));
        int m = cc.getIndex() + 1;
        boolean deleted = false;
        setBeforeFirst();
        if (menuItem.getId().equals("1")) {
            try {
                while (res.next()) {

                    int yyyy = res.getInt(YEAR);
                    int mm = res.getInt(MONTH);
                    int dd = res.getInt(DAY);
                    String type = res.getString(TYPE);
                    if (calendar.get(Calendar.YEAR) == yyyy && calendar.get(Calendar.MONTH) + 1 == mm && calendar.get(Calendar.DAY_OF_MONTH) == dd &&
                            type.equals("workday")) {
                        deleted = true;
                        dBconnection
                                .getStmt().execute(
                                        "DELETE from public.calendar where year = " + yyyy + " and month = " + mm + " and day = " + dd + " and type = " +
                                                "\'" +
                                                type + "\'");
                        dBconnection.getC().commit();
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            if (!deleted) {
                try {
                    dBconnection.getStmt().execute(
                            "INSERT INTO public.calendar (year, month, day, type) VALUES ( " + cc.getYear() + ", " + m + ", " +
                                    Integer.parseInt(cc.getItem()) + ", " + "\'" + "holiday" + "\'" + " )");
                    dBconnection.getC().commit();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (!cc.getStyle().contains("#ddebf7")) {
                cc.setStyle("-fx-alignment: CENTER;  -fx-background-color:#fff2cc;");
            } else {
                cc.setStyle("-fx-alignment: CENTER;  -fx-background-color:#fce4d6;");
            }
        } else if (menuItem.getId().equals("2")) {
            try {
                while (res.next()) {
                    int yyyy = res.getInt(YEAR);
                    int mm = res.getInt(MONTH);
                    int dd = res.getInt(DAY);
                    String type = res.getString(TYPE);
                    if (calendar.get(Calendar.YEAR) == yyyy && calendar.get(Calendar.MONTH) + 1 == mm && calendar.get(Calendar.DAY_OF_MONTH) == dd &&
                            type.equals("holiday")) {
                        deleted = true;
                        dBconnection
                                .getStmt().execute(
                                        "DELETE from public.calendar where year = " + yyyy + " and month = " + mm + " and day = " + dd + " and type = " +
                                                "\'" +
                                                type + "\'");
                        dBconnection.getC().commit();
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            if (!deleted) {
                try {
                    dBconnection.getStmt().execute(
                            "INSERT INTO public.calendar (year, month, day, type) VALUES ( " + cc.getYear() + ", " + m + ", " +
                                    Integer.parseInt(cc.getItem()) + ", " + "\'" + "workday" + "\'" + " )");
                    dBconnection.getC().commit();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (cc.getStyle().contains("#fff2cc")) {
                cc.setStyle("-fx-alignment: CENTER;");
            }
            if (cc.getStyle().contains("#fce4d6")) {
                cc.setStyle("-fx-alignment: CENTER;  -fx-background-color:#ddebf7;");
            }
            closeResources();
        }
    }

    private void setBeforeFirst() {
        try {
            res.beforeFirst();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    void closeResources() {
        dBconnection.closeDB();
    }

    public void actionChangeYear(ActionEvent actionEvent) {
        Object source = actionEvent.getSource();
        if (!(source instanceof Button)) {
            return;
        }
        Button clickedButton = (Button) source;
        if (clickedButton.getId().equals("backBtn")) {
            c.set(c.get(Calendar.YEAR) - 1, 1, 1);
            checkLeapYear(c.get(Calendar.YEAR));
            yearLabel.setText(String.valueOf(c.get(Calendar.YEAR)));
            fillCalendar(c.get(Calendar.YEAR), "");
        } else if (clickedButton.getId().equals("forwardBtn")) {
            c.set(c.get(Calendar.YEAR) + 1, 1, 1);
            checkLeapYear(c.get(Calendar.YEAR));
            yearLabel.setText(String.valueOf(c.get(Calendar.YEAR)));
            fillCalendar(c.get(Calendar.YEAR), "");
        } else if (clickedButton.getId().equals("currentYearApply")) {
            setDialogStage(null, null, "Вы действительно хотите изменить годы учёта?", DialogController.DialogType.WARNING);
            if (DialogController.result.equals("confirm")) {
                if (Integer.parseInt(currentYearValue) > Integer.parseInt(currentYear.getText())) {
                    if (Integer.parseInt(currentYearValue) - Integer.parseInt(currentYear.getText()) > 1) {
                        setAlertStage(null, null, "Вы ввели не корректное значение для конечной даты: значение не должно отличаться от исходного эначения больше чем на единицу", AlertController.AlertType.ERROR, null);
                        currentYear.setText(currentYearValue);
                    }
                }
                if (Integer.parseInt(currentYearValue) < Integer.parseInt(currentYear.getText())) {
                    if (Integer.parseInt(currentYear.getText()) - Integer.parseInt(currentYearValue) > 1) {
                        setAlertStage(null, null, "Вы ввели не корректное значение для конечной даты: значение не должно отличаться от исходного эначения больше чем на единицу", AlertController.AlertType.ERROR, null);
                        currentYear.setText(currentYearValue);
                    }
                }
                if (Integer.parseInt(currentYear.getText()) < Integer.parseInt(startYear.getText())) {
                    setAlertStage(null, null, "Введенные данные не корректны: значение стартовой даты не должно превыщать значение конечной", AlertController.AlertType.ERROR, null);
                    if (Integer.parseInt(currentYearValue) == Integer.parseInt(currentYear.getText())) {
                        startYear.setText(startYearValue);
                    } else {
                        currentYear.setText(currentYearValue);
                    }
                }
                yearsRangeRepository.updateStartYearAndYearBy(startYear.getText(), currentYear.getText());
                currentYearValue = yearsRangeRepository.findAll().get(0).getYear();
                startYearValue = yearsRangeRepository.findAll().get(0).getStartYear();
                currentYearApply.setDisable(true);
            }
        }
    }


    private void checkLeapYear(int year) {
        boolean isNextYearLeap = LocalDate.of(year, 1, 1).isLeapYear();
        Months feb = list.get(1);
        if (isNextYearLeap) {
            feb.days[28] = "29";
        } else {
            feb.days[28] = null;
        }
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);

    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public static class Months {
        private final String[] days;

        public String getDay1() {
            return days[0];
        }

        public String getDay2() {
            return days[1];
        }

        public String getDay3() {
            return days[2];
        }

        public String getDay4() {
            return days[3];
        }

        public String getDay5() {
            return days[4];
        }

        public String getDay6() {
            return days[5];
        }

        public String getDay7() {
            return days[6];
        }

        public String getDay8() {
            return days[7];
        }

        public String getDay9() {
            return days[8];
        }

        public String getDay10() {
            return days[9];
        }

        public String getDay11() {
            return days[10];
        }

        public String getDay12() {
            return days[11];
        }

        public String getDay13() {
            return days[12];
        }

        public String getDay14() {
            return days[13];
        }

        public String getDay15() {
            return days[14];
        }

        public String getDay16() {
            return days[15];
        }

        public String getDay17() {
            return days[16];
        }

        public String getDay18() {
            return days[17];
        }

        public String getDay19() {
            return days[18];
        }

        public String getDay20() {
            return days[19];
        }

        public String getDay21() {
            return days[20];
        }

        public String getDay22() {
            return days[21];
        }

        public String getDay23() {
            return days[22];
        }

        public String getDay24() {
            return days[23];
        }

        public String getDay25() {
            return days[24];
        }

        public String getDay26() {
            return days[25];
        }

        public String getDay27() {
            return days[26];
        }

        public String getDay28() {
            return days[27];
        }

        public String getDay29() {
            return days[28];
        }

        public String getDay30() {
            return days[29];
        }

        public String getDay31() {
            return days[30];
        }

        public String getMonth() {
            return month;
        }

        String month;

        Months(String month) {
            this.month = month;
            int order = returnMonth(month);
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(currentYearValue), order, 1);
            int num = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

            ArrayList<String> daysList = new ArrayList<>();
            for (int j = 1; j <= num; j++) {
                daysList.add(String.valueOf(j));
            }
            days = daysList.toArray(new String[31]);
        }

        private int returnMonth(String month) {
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
}

