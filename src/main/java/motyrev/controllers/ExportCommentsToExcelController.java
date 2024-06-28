/*
 * Copyright (c) 2008-2022
 * LANIT
 * All rights reserved.
 *
 * This product and related documentation are protected by copyright and
 * distributed under licenses restricting its use, copying, distribution, and
 * decompilation. No part of this product or related documentation may be
 * reproduced in any form by any means without prior written authorization of
 * LANIT and its licensors, if any.
 *
 * $
 */
package motyrev.controllers;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import motyrev.domain.*;
import motyrev.objects.TimeSheet;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.*;
import static motyrev.controllers.AlertController.AlertType.INFO;

/**
 * todo Document type ExportToExcelController
 */
@RequiredArgsConstructor
@Component
@FxmlView("exportCommentsToExcel.fxml")
public class ExportCommentsToExcelController implements Controller {
    private final StageTypeRepository stageTypeRepository;
    private String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};

    private final StageRepository stageRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final StageDailyRepository stageDailyRepository;
    @FXML
    public TableView<Item> tableView;
    @FXML
    public Button exportComments;
    FileOutputStream fileOut = null;
    private String filePath;
    String path = System.getProperty("user.home") + File.separator + "Documents" + File.separator;
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
    SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM");
    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
    SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss");
    SimpleDateFormat sdf4 = new SimpleDateFormat("dd.MM.yyyy");
    private int rowCounter = 3;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    InputStream inp = null;
    Workbook wb = null;
    private String idNumber;
    private ObservableList<Item> source;
    private GregorianCalendar date;
    private String user;
    private final TaskRepository taskRepository;
    private final StageNoteRepository stageNoteRepository;
    private final UserRepository userRepository;
    UserEntity userEntity;
    private Row row;
    private Sheet sheet;
    private final UserStageDailyRepository userStageDailyRepository;
    private final UserStageRepository userStageRepository;
    private final UserStageNoteRepository userStageNoteRepository;
    private final UserStageTypeRepository userStageTypeRepository;
    private final AlertController alertController;
    private double sum = 0.0;
    HSSFCellStyle cellStyleRight;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setTitle("Выгрузка комментариев");
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(100);
        stage.setMinWidth(100);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);

    }

    public void show(ArrayList<Object> history, int backCount, String user, GregorianCalendar date, ObservableList<TimeSheet> timesheetlist) {
        this.date = date;
        System.out.println("date: " + date);
        this.user = user.substring(0, user.indexOf(","));
        Optional<UserEntity> userEntityOpt = userRepository.findByUserIdNumber(this.user);
        userEntityOpt.ifPresent(entity -> userEntity = entity);
        System.out.println("user: " + this.user);
        if (history != null) {
            history.add(history.size() - backCount + 1, this);
        }
        List<String> tasks = timesheetlist.stream()
                .filter(v -> v.getWork_num() != null && !Objects.equals(v.getWork_num(), "") && !v.getWork_num().equals("Не проектная"))
                .map(v -> v.getWork_num() + ":" + v.getWork_stage())
                .collect(Collectors.toList());
        List<String> tasksNonProject = timesheetlist.stream()
                .filter(v -> v.getWork_num().equals("Не проектная"))
                .map(v -> v.getWork_num() + ":" + v.getWork_stage())
                .collect(Collectors.toList());
        addData(tasks, tasksNonProject);
        sum = 0.0;
        stage.show();
    }

    private void addData(List<String> tasks, List<String> tasksNonProject) {
        List<Item> taskItems = new ArrayList<>();
        for (String task : tasks) {
            taskItems.add(new Item(task.substring(0, task.indexOf(":")), task.substring(task.indexOf(":") + 1)));
        }
        for (String task : tasksNonProject) {

            taskItems.add(new Item(task.substring(0, task.indexOf(":")), task.substring(task.indexOf(":") + 1)));

        }
        List<Item> taskItemsSorted = taskItems.stream().sorted(customComparator).sorted().collect(Collectors.toList());
        fillTable(FXCollections.observableArrayList(taskItemsSorted));
    }

    Comparator<Item> customComparator = (s1, s2) -> {
        int o = defineOrder(s1.getDetails());
        int o2 = defineOrder(s2.getDetails());
        return Integer.compare(o, o2);
    };

    private int defineOrder(String s) {
        int order = 0;
        switch (s) {
            case "Подготовка":
                order = 1;
                break;
            case "ПА":
                order = 2;
                break;
            case "КЭМ":
                order = 3;
                break;
            case "Расчет":
                order = 4;
                break;
            case "Оформление":
                order = 5;
                break;
            case "Проверка":
                order = 6;
                break;
            case "Утверждение":
                order = 7;
            case "Сопровождение":
                order = 8;
        }
        return order;
    }

    @Override
    public void showThis() {
        stage.showAndWait();
    }

    private void fillTable(ObservableList<Item> source) {
        this.source = source;
        formClear();
        for (Item item : source) {
            item.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
                System.out.println(item.getName() + " selected: " + newValue);
                exportComments.setDisable(!item.isSelected());
            });

        }
        TableColumn<Item, String> col = new TableColumn<>("Задача");
        col.setPrefWidth(250);
        TableColumn<Item, String> col2 = new TableColumn<>("Детали");
        col2.setPrefWidth(150);
        TableColumn<Item, Boolean> col3 = new TableColumn<>("");
        col3.setPrefWidth(60);
        CheckBox checkBox = new CheckBox("");
        checkBox.setOnAction(event -> {
            for (Item item : source) {
                item.selected.set(checkBox.isSelected());
            }
            exportComments.setDisable(!checkBox.isSelected());
        });

        col3.setGraphic(checkBox);
        tableView.getColumns().addAll(col, col2, col3);
        col.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getName()));
        col2.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getDetails()));
        col3.setCellValueFactory(v -> v.getValue().selectedProperty());
        col3.setEditable(true);
        tableView.setEditable(true);
        col3.setCellFactory(CheckBoxTableCell.forTableColumn(col3));
        col2.setCellFactory(TextFieldTableCell.forTableColumn());
        col.setCellFactory(TextFieldTableCell.forTableColumn());
        tableView.setItems(FXCollections.observableArrayList(source));


    }

    public void exportCommentsToExcel() {
        rowCounter = 3;
        sum = 0.0;
        try {
            inp = Objects.requireNonNull(this.getClass().getResource("/templates/comments.xls")).openStream();
            wb = WorkbookFactory.create(inp);
        } catch (IOException e) {
            e.printStackTrace();
        }
        HSSFCellStyle cellStyleGrey = (HSSFCellStyle) wb.createCellStyle();
        cellStyleRight = (HSSFCellStyle) wb.createCellStyle();
        cellStyleRight.setAlignment(HorizontalAlignment.RIGHT);
        cellStyleGrey.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyleGrey.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        sheet = wb.getSheetAt(0);
        wb.setSheetName(0, "Комментарии");
        Row userRow = sheet.createRow(0);
        if (userEntity != null) {
            userRow.createCell(0).setCellValue("Дата выгрузки: " + sdf.format(new GregorianCalendar().getTime()));
            userRow.createCell(1).setCellValue("Дата табеля: " + sdf4.format(date.getTime()));
            userRow.createCell(2).setCellValue("ФИО: " + userEntity.getUserFullname());
            Row rowHead = sheet.createRow(1);
            fillHeadRow(rowHead);
            for (Item item : source) {
                System.out.println("item: " + item.name);
                if (item.isSelected()) {
                    System.out.println("selected item: " + item.name);
                    if (item.getName().equals("Не проектная")) {
                        UserStageTypeEntity stageType = userStageTypeRepository.findByUserStageTypeName(item.getDetails());
                        Optional<UserStageEntity> stageOpt = userStageRepository.findByUserIdAndUserStageTypeId(userEntity, stageType);
                        if (stageOpt.isPresent()) {
                            UserStageEntity stage = stageOpt.get();
                            List<UserStageNoteEntity> stageNoteList = userStageNoteRepository.findByUserStageId(stage);
                            Map<String, Double> stageDateMap = userStageDailyRepository.findByUserStageId(stage)
                                    .stream()
                                    .filter(v -> sdf1.format(v.getDailyWorkId().getDailyWorkDate()).equals(sdf1.format(date.getTime())))
                                    .collect(groupingBy(v -> sdf4.format(v.getDailyWorkId().getDailyWorkDate()), summingDouble(v -> v.getDailyWorkId().getDailyIntensity())));
                           /* Map<String, Double> stageDateMap = stageDateMap0.entrySet()
                                    .stream()
                                    .sorted(Map.Entry.comparingByKey()).collect(Collectors.toMap(
                                            Map.Entry::getKey,
                                            Map.Entry::getValue,
                                            (e1, e2) -> e1, // Merge function to handle key collisions
                                            LinkedHashMap::new // Collecting into a LinkedHashMap to maintain order
                                    ));*/
                            System.out.println(stageDateMap);
                            Map<String, String> stageNoteDateMap = stageNoteList.stream().filter(v -> sdf1.format(v.getUserStageNoteDate()).equals(sdf1.format(date.getTime()))).collect(groupingBy(v -> sdf4.format(v.getUserStageNoteDate()), Collectors.mapping(v -> v.getUserStageNoteText() + ":::" + sdf.format(v.getUserStageNoteDate()), Collectors.joining("#%#"))));
                            /*Map<String, String> stageNoteDateMap = stageNoteDateMap0.entrySet()
                                    .stream()
                                    .sorted(Map.Entry.comparingByKey()).collect(Collectors.toMap(
                                            Map.Entry::getKey,
                                            Map.Entry::getValue,
                                            (e1, e2) -> e1, // Merge function to handle key collisions
                                            LinkedHashMap::new // Collecting into a LinkedHashMap to maintain order
                                    ));*/
                            Map<String, String> commentDataList = new HashMap<>();
                            for (Map.Entry<String, String> entry : stageNoteDateMap.entrySet()) {
                                String[] split = entry.getValue().split("#%#");
                                for (String s : split) {
                                    String date = s.substring(s.indexOf(":::") + 3);
                                    String comment = s.substring(0, s.indexOf(":::"));
                                    commentDataList.putIfAbsent(comment, date);
                                }

                            }

                            for (Map.Entry<String, Double> entry : stageDateMap.entrySet()) {
                                // String taskNum = item.getName();
                                // String taskName = task.getTaskName();
                                String stageName = item.getDetails();
                                String comment = "";
                                String commentDate = "";
                                String hours = String.valueOf(entry.getValue());
                                if (hours == null) {
                                    hours = "0.0";
                                }
                                if (stageNoteDateMap.containsKey(entry.getKey())) {

                                    int count = 0;
                                    for (Map.Entry<String, String> cd : commentDataList.entrySet()) {
                                        row = sheet.createRow(rowCounter);
                                        rowCounter++;
                                        count++;
                                        if (count > 1) {
                                            hours = "-";
                                        }
                                        comment = cd.getKey();
                                        commentDate = cd.getValue();
                                        fillExcellByComments(entry.getKey(), "Непроектная задача", stageName,
                                                stageName, hours,
                                                comment, commentDate,
                                                userEntity.getUserFullname());
                                    }
                                    continue;
                                }
                                row = sheet.createRow(rowCounter);
                                rowCounter++;
                                System.out.println("333");
                                fillExcellByComments(entry.getKey(), "Непроектная задача", stageName,
                                        stageName, hours,
                                        comment, commentDate,
                                        userEntity.getUserFullname());
                            }


                        }


                        //   }


                    } else {


                        Optional<TaskEntity> taskOpt = taskRepository.findByTaskNumber(item.getName());
                        if (taskOpt.isPresent()) {
                            TaskEntity task = taskOpt.get();
                            StageTypeEntity stageType = stageTypeRepository.findByStageTypeName(item.getDetails());
                            System.out.println(stageType.getStageTypeName());
                            System.out.println(stageType.getStageTypeId());

                            Optional<StageEntity> stageOpt = stageRepository.findByTaskIdAndStageTypeId(task, stageType);
                            if (stageOpt.isPresent()) {
                                System.out.println("stage: ");
                                System.out.println(stageOpt.get().getStageId());
                                StageEntity stage = stageOpt.get();
                                List<StageNoteEntity> stageNoteList = stageNoteRepository.findByStageId(stage);
                                System.out.println("stageNoteList");
                                for (StageNoteEntity stageNoteEntity : stageNoteList) {
                                    System.out.println(stageNoteEntity.getStageNoteText());
                                }

                                Map<String, Double> stageDateMap = stageDailyRepository.findByStageId(stage).stream().filter(v -> v.getDailyWorkId().getUserId().equals(userEntity)).filter(v -> sdf1.format(v.getDailyWorkId().getDailyWorkDate()).equals(sdf1.format(date.getTime()))).collect(groupingBy(v -> sdf4.format(v.getDailyWorkId().getDailyWorkDate()), summingDouble(v -> v.getDailyWorkId().getDailyIntensity())));
                                System.out.println("stageDateMap");
                                System.out.println(stageDateMap);
                                Map<String, String> stageNoteDateMap = stageNoteList.stream().filter(v -> v.getUserId().equals(userEntity)).filter(v -> sdf1.format(v.getStageNoteDate()).equals(sdf1.format(date.getTime()))).collect(groupingBy(v -> sdf4.format(v.getStageNoteDate()), Collectors.mapping(v -> v.getStageNoteText() + ":::" + sdf.format(v.getStageNoteDate()), Collectors.joining("#%#"))));

                                System.out.println("stageNoteDateMap");
                                System.out.println(stageNoteDateMap);
                                Map<String, String> commentDataList = new HashMap<>();
                                for (Map.Entry<String, String> entry : stageNoteDateMap.entrySet()) {
                                    String[] split = entry.getValue().split("#%#");
                                    for (String s : split) {
                                        String date = s.substring(s.indexOf(":::") + 3);
                                        String comment = s.substring(0, s.indexOf(":::"));
                                        commentDataList.putIfAbsent(comment, date);
                                    }

                                }
                                System.out.println("commentDataList");
                                System.out.println(commentDataList);
                                for (Map.Entry<String, Double> entry : stageDateMap.entrySet()) {
                                    String taskNum = item.getName();
                                    String taskName = task.getTaskName();
                                    String stageName = item.getDetails();
                                    String comment = "";
                                    String commentDate = "";
                                    String hours = String.valueOf(entry.getValue());
                                    if (hours == null) {
                                        hours = "0.0";
                                    }

                                    if (stageNoteDateMap.containsKey(entry.getKey())) {

                                        int count = 0;
                                        for (Map.Entry<String, String> cd : commentDataList.entrySet()) {
                                            row = sheet.createRow(rowCounter);

                                            count++;
                                            if (count > 1) {
                                                hours = "-";
                                                sheet.getRow(rowCounter).setRowStyle(cellStyleGrey);
                                            }
                                            rowCounter++;
                                            comment = cd.getKey();
                                            commentDate = cd.getValue();
                                            fillExcellByComments(entry.getKey(), taskNum, taskName,
                                                    stageName, hours,
                                                    comment, commentDate,
                                                    userEntity.getUserFullname());
                                            stageNoteDateMap.remove(entry.getKey());
                                        }
                                        continue;
                                    }

                                    row = sheet.createRow(rowCounter);
                                    rowCounter++;

                                    fillExcellByComments(entry.getKey(), taskNum, taskName,
                                            stageName, hours,
                                            comment, commentDate,
                                            userEntity.getUserFullname());
                                }
                                row = sheet.createRow(rowCounter);
                                for (Map.Entry<String, String> entry : commentDataList.entrySet()) {
                                    fillExcellByComments(entry.getValue().substring(0, 10), task.getTaskNumber(), task.getTaskName(),
                                            stage.getStageTypeId().getStageTypeName(), "0.0",
                                            entry.getKey(), entry.getValue(),
                                            userEntity.getUserFullname());
                                }
                            }

                        }


                    }


                }
            }
        }

        List<Row> rows = new ArrayList<>();
        int columnToSortBy = 0;
        int rowCounter = 1;
        for (Row row : sheet) {
            if (rowCounter > 2) {
                rows.add(row);
            }
            rowCounter++;
        }
        rows.sort(stageComparator);
        rows.sort(taskComparator);
        rows.sort((row1, row2) -> {

            Cell cell1 = row1.getCell(columnToSortBy);
            Cell cell2 = row2.getCell(columnToSortBy);

            String cell1Value = getCellValueAsString(cell1);
            String cell2Value = getCellValueAsString(cell2);
            System.out.println("cell1Value");
            System.out.println(cell1Value);
            System.out.println("cell2Value");
            System.out.println(cell2Value);
            return cell1Value.compareTo(cell2Value);
        });
        rowCounter++;
        row = sheet.createRow(rowCounter);
        fillTotal();

        try {
            filePath = path + "Комментарии_" + userEntity.getUserSurname() + "_" + userEntity.getUserName() + "_" + userEntity.getUserMidname() + "_" + sdf1.format(date.getTime()) + "_" + sdf2.format(new Date()) + ".xls";
            fileOut = new FileOutputStream(filePath);
            for (int i = 0; i < rows.size(); i++) {
                Row oldRow = rows.get(i);
                Row newRow = sheet.createRow(i + 3);
                copyRow(oldRow, newRow, cellStyleRight);
            }
            wb.write(fileOut);
            setAlertStage(null, null, "Файл успешно выгружен", INFO, null);

            try {
                Desktop desktop = null;
                if (Desktop.isDesktopSupported()) {
                    desktop = Desktop.getDesktop();
                }

                if (desktop != null && desktop.isSupported(Desktop.Action.OPEN)) {
                    desktop.open(new File(filePath));
                } else {
                    // Fallback for macOS or other operating systems
                    String os = System.getProperty("os.name").toLowerCase();
                    if (os.contains("mac")) {
                        System.setProperty("java.awt.headless", "false");
                        Runtime.getRuntime().exec("open " + filePath);
                    } else if (os.contains("win")) {
                        Runtime.getRuntime().exec("cmd /c start " + filePath);
                    } else {
                        // For Unix or Linux, you can use the 'xdg-open' command
                        Runtime.getRuntime().exec("xdg-open " + filePath);
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                fileOut.close();
                wb.close();
                inp.close();
            }
        } catch (
                Exception ex) {
            ex.printStackTrace();
        }

    }

    Comparator<Row> stageComparator = (row1, row2) -> {
        int o = defineOrder(row1.getCell(3).getStringCellValue());
        int o2 = defineOrder(row2.getCell(3).getStringCellValue());
        return Integer.compare(o, o2);
    };
    Comparator<Row> taskComparator = (row1, row2) -> {
        String o = row1.getCell(1).getStringCellValue();
        String o2 = row2.getCell(1).getStringCellValue();
        return o.compareToIgnoreCase(o2);
    };

    private void fillTotal() {
        row.createCell(3).setCellValue("Сумма");
        row.createCell(4).setCellValue(sum);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);
    }


    private void fillExcellByComments(String workDate, String taskNumber, String taskName,
                                      String stage, String hours, String stageNoteText,
                                      String stageNoteDate, String userFullname) {


        row.createCell(0).setCellValue(workDate);
        row.getCell(0).setCellStyle(cellStyleRight);
        row.createCell(1).setCellValue(taskNumber);
        row.createCell(2).setCellValue(taskName);
        row.createCell(3).setCellValue(stage);
        if (!hours.equals("-")) {
            double h = Double.parseDouble(hours);
            sum = h + sum;
            row.createCell(4).setCellValue(h);
        } else {
            row.createCell(4).setCellValue(hours);
            row.createCell(4).setCellStyle(cellStyleRight);
        }

        row.createCell(5).setCellValue(stageNoteText);
       /* try {
            if (!stageNoteDate.isEmpty()) {
                Date commentDate = sdf3.parse(stageNoteDate);
                System.out.println(commentDate);
                stageNoteDate = sdf.format(commentDate);
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }*/
        row.createCell(6).setCellValue(stageNoteDate);
        row.createCell(7).setCellValue(userFullname);
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);
        sheet.autoSizeColumn(5);
        sheet.autoSizeColumn(6);
        sheet.autoSizeColumn(7);

    }


    private void fillHeadRow(Row rowHead) {

        rowHead.createCell(0).setCellValue("Дата");
        rowHead.createCell(1).setCellValue("Задача");
        rowHead.createCell(2).setCellValue("Наименование задачи");
        rowHead.createCell(3).setCellValue("Этап");
        rowHead.createCell(4).setCellValue("Часы");
        rowHead.createCell(5).setCellValue("Комментарий");
        rowHead.createCell(6).setCellValue("Дата, Время комментария");
        rowHead.createCell(7).setCellValue("Автор комментария");

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        sheet.autoSizeColumn(3);
        sheet.autoSizeColumn(4);
        sheet.autoSizeColumn(5);
        sheet.autoSizeColumn(6);
        sheet.autoSizeColumn(7);


    }

    private static void copyRow(Row sourceRow, Row targetRow, HSSFCellStyle cellStyleRight) {
        for (int i = 0; i < sourceRow.getLastCellNum(); i++) {
            Cell newCell = targetRow.createCell(i);
            Cell oldCell = sourceRow.getCell(i);
            if (i == 0) {
                newCell.setCellStyle(cellStyleRight);
            }

            if (oldCell != null) {
                switch (oldCell.getCellType()) {
                    case STRING:
                        newCell.setCellValue(oldCell.getStringCellValue());
                        break;
                    case NUMERIC:
                        newCell.setCellValue(oldCell.getNumericCellValue());
                        break;
                    case BOOLEAN:
                        newCell.setCellValue(oldCell.getBooleanCellValue());
                        break;
                    case FORMULA:
                        newCell.setCellFormula(oldCell.getCellFormula());
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }

    private void formClear() {
        tableView.getColumns().clear();
        tableView.getItems().clear();
    }

    private static class Item implements Comparable {
        private final SimpleBooleanProperty selected;


        @Getter
        private final String name;


        @Getter
        private final String details;

        public Item(String name, String details) {
            this.selected = new SimpleBooleanProperty(false);
            this.name = name;
            this.details = details;
        }

        public javafx.beans.property.BooleanProperty selectedProperty() {
            return selected;
        }

        public boolean isSelected() {
            return selected.get();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Item item = (Item) o;
            return Objects.equals(name, item.name);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(name);
        }

        @Override
        public int compareTo(Object o) {
            if (o instanceof Item) {
                return name.compareTo(((Item) o).name);
            }
            return 0;
        }
    }
}
