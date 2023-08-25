package motyrev.code.custom;

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;
import motyrev.code.DBconnection;
import motyrev.controllers.AlertController;
import motyrev.controllers.CalendarController;
import motyrev.controllers.DialogController;
import motyrev.domain.CalendarEntity;
import motyrev.repo.CalendarRepository;
import motyrev.repo.YearsRangeRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Optional;

public class CalendarCell<S, T> extends TableCell<S, T> {


    private final CalendarRepository calendarRepository;

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        CalendarCell.year = year;
    }

    public static int year = LocalDate.now().getYear();

    private static List<CalendarEntity> calendarData = null;

    public static void setCalendarData(List<CalendarEntity> calendarData) {
        CalendarCell.calendarData = calendarData;
    }

    private CalendarCell(CalendarRepository calendarRepository) {
        this.calendarRepository = calendarRepository;
    }

    public static <S> CalendarCell<S, String> createCalendarCell(CalendarRepository calendarRepository) {
        return new CalendarCell<>(calendarRepository);
    }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        setText((String) item);
        if (item != null) {
            int monthOrder = getIndex();
            if (monthOrder >= 0 && monthOrder <= 11) {
                if (checkDateForCurrent(monthOrder, Integer.parseInt((String) item))) {
                    setContentDisplay(ContentDisplay.TEXT_ONLY);
                    setStyle("-fx-alignment: CENTER;  -fx-background-color:#ddebf7;");
                    if ((checkDateForWeekEnd(monthOrder, Integer.parseInt((String) item)) &&
                            !checkDateForWorkday(monthOrder, Integer.parseInt((String) item))) ||
                            (checkDateForHoliday(monthOrder, Integer.parseInt((String) item)) &&
                                    !checkDateForWorkday(monthOrder, Integer.parseInt((String) item)))) {
                        setStyle("-fx-alignment: CENTER;  -fx-background-color:#fce4d6;");
                    }
                } else if ((checkDateForWeekEnd(monthOrder, Integer.parseInt((String) item)) &&
                        !checkDateForWorkday(monthOrder, Integer.parseInt((String) item))) ||
                        (checkDateForHoliday(monthOrder, Integer.parseInt((String) item)) &&
                                !checkDateForWorkday(monthOrder, Integer.parseInt((String) item)))) {
                    setContentDisplay(ContentDisplay.TEXT_ONLY);
                    setStyle("-fx-alignment: CENTER;  -fx-background-color:#fff2cc;");
                } else {
                    setContentDisplay(ContentDisplay.TEXT_ONLY);
                    setStyle("-fx-alignment: CENTER;");
                }
            }

            ContextMenu cm1 = new ContextMenu();
            ContextMenu cm2 = new ContextMenu();
            MenuItem mi1 = new MenuItem("Установить нерабочим днём");
            mi1.setId("1");
            MenuItem mi2 = new MenuItem("Установить рабочим днём");
            mi2.setId("2");
            cm1.getItems().add(mi1);
            cm2.getItems().add(mi2);
            mi1.setOnAction(event -> {
                Optional<CalendarEntity> calendarEntity = calendarRepository.findByYearAndMonthAndDayAndType(getYear(), getIndex() + 1, Integer.parseInt(String.valueOf(getItem())), "workday");
                if (calendarEntity.isPresent()) {
                    calendarRepository.delete(calendarEntity.get());
                } else {
                    Optional<CalendarEntity> holiday = calendarRepository.findByYearAndMonthAndDayAndType(getYear(), getIndex() + 1, Integer.parseInt(String.valueOf(getItem())), "holiday");
                    if (!holiday.isPresent()) {
                        CalendarEntity calendarHd = new CalendarEntity();
                        calendarHd.setYear(getYear());
                        calendarHd.setMonth(getIndex() + 1);
                        calendarHd.setDay(Integer.parseInt(String.valueOf(getItem())));
                        calendarHd.setType("holiday");
                        calendarRepository.save(calendarHd);
                    }
                }
                if (!getStyle().contains("#ddebf7")) {
                    setStyle("-fx-alignment: CENTER;  -fx-background-color:#fff2cc;");
                } else {
                    setStyle("-fx-alignment: CENTER;  -fx-background-color:#fce4d6;");
                }

            });
            mi2.setOnAction(event -> {
                Optional<CalendarEntity> calendarEntity = calendarRepository.findByYearAndMonthAndDayAndType(getYear(), getIndex() + 1, Integer.parseInt(String.valueOf(getItem())), "holiday");
                if (calendarEntity.isPresent()) {
                    calendarRepository.delete(calendarEntity.get());
                } else {
                    Optional<CalendarEntity> workday = calendarRepository.findByYearAndMonthAndDayAndType(getYear(), getIndex() + 1, Integer.parseInt(String.valueOf(getItem())), "workday");
                    if (!workday.isPresent()) {
                        CalendarEntity calendarWd = new CalendarEntity();
                        calendarWd.setYear(getYear());
                        calendarWd.setMonth(getIndex() + 1);
                        calendarWd.setDay(Integer.parseInt(String.valueOf(getItem())));
                        calendarWd.setType("workday");
                        calendarRepository.save(calendarWd);
                    }

                }
                if (getStyle().contains("#fff2cc")) {
                    setStyle("-fx-alignment: CENTER;");
                }
                if (getStyle().contains("#fce4d6")) {
                    setStyle("-fx-alignment: CENTER;  -fx-background-color:#ddebf7;");
                }
            });
            this.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    if (this.getStyle().contains("#fff2cc;") || this.getStyle().contains("#fce4d6;")) {
                        cm2.show(this, event.getScreenX(), event.getScreenY());
                    }
                    if (this.getStyle().equals("-fx-alignment: CENTER;") || this.getStyle().contains("#ddebf7;")) {
                        cm1.show(this, event.getScreenX(), event.getScreenY());
                    }
                    event.consume();
                }
            });
        }
    }

    private static boolean checkDateForWeekEnd(int month, int day) {
        Calendar date = Calendar.getInstance();
        date.set(year, month, day);
        int dayofweeks = Calendar.DAY_OF_WEEK;
        return date.get(dayofweeks) == Calendar.SATURDAY
                || date.get(dayofweeks) == Calendar.SUNDAY;
    }

    public boolean checkDateForHoliday(int month, int day) {
        for (CalendarEntity c :
                calendarData) {
            System.out.println("holiday: " + c);
            int yyyy = c.getYear();
            int mm = c.getMonth() - 1;
            int dd = c.getDay();
            String type = c.getType();
            if (year == yyyy && month == mm && dd == day && type.equals("holiday")) {
                return true;
            }

        }

        return false;
    }

    public boolean checkDateForWorkday(int month, int day) {
        for (CalendarEntity c :
                calendarData) {
            int yyyy = c.getYear();
            int mm = c.getMonth() - 1;
            int dd = c.getDay();
            String type = c.getType();
            if (year == yyyy && month == mm && dd == day && type.equals("workday")) {
                return true;
            }

        }

        return false;
    }


    private boolean checkDateForCurrent(int month, int day) {
        Calendar date = Calendar.getInstance();
        date.set(year, month, day);
        GregorianCalendar currentDate = new GregorianCalendar();
        return date.get(Calendar.DAY_OF_MONTH) == currentDate.get(Calendar.DAY_OF_MONTH) &&
                date.get(Calendar.MONTH) == currentDate.get(Calendar.MONTH) && date.get(Calendar.YEAR) == currentDate.get(Calendar.YEAR);
    }


}