package motyrev.code.custom;

import javafx.collections.FXCollections;
import javafx.scene.control.*;
import motyrev.controllers.DialogController;
import motyrev.domain.*;
import motyrev.domain.mview.TimesheetTaskViewEntity;
import motyrev.domain.mview.ViewTimesheetTaskIntensityEntity;
import motyrev.objects.TimeSheet;
import motyrev.repo.*;
import motyrev.repo.mview.TimesheetTaskViewRepository;
import motyrev.repo.mview.ViewTimesheetTaskIntensityRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TableComboBoxCell extends TableCell<String, String> {
    private final TaskRepository taskRepository;
    private final TimesheetTaskViewRepository timesheetTaskViewRepository;
    private final ViewTimesheetTaskIntensityRepository viewTimesheetTaskIntensityRepository;
    private final StageRepository stageRepository;
    private final StageTypeRepository stageTypeRepository;
    private final DialogController dialogController;
    private final ComboBox<String> comboBox = new ComboBox<>();
    TableColumn tableCol;
    TableView tableView;
    String prevNode;
    String user;
    String dailyStart;
    String dailyEnd;
    private int index;


    public TableComboBoxCell(TableView tableView, TableColumn c, Button editTimeSheet, String prevNode, TaskRepository taskRepository, TimesheetTaskViewRepository timesheetTaskViewRepository, ViewTimesheetTaskIntensityRepository viewTimesheetTaskIntensityRepository, DialogController dialogController, StageTypeRepository stageTypeRepository, StageRepository stageRepository, String user, String dailyStart, String dailyEnd) {
        this.timesheetTaskViewRepository = timesheetTaskViewRepository;
        this.viewTimesheetTaskIntensityRepository = viewTimesheetTaskIntensityRepository;
        this.taskRepository = taskRepository;
        this.stageRepository = stageRepository;
        this.stageTypeRepository = stageTypeRepository;
        this.dialogController = dialogController;
        this.tableCol = c;
        this.tableView = tableView;
        this.prevNode = prevNode;
        this.user = user;
        this.dailyStart = dailyStart;
        this.dailyEnd = dailyEnd;

    }


    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        System.out.println("updateItem");
        setText(item);
    }

    @Override
    public void startEdit() {
        super.startEdit();
        System.out.println("start edit");
        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
            index = getTableRow().getIndex();
        }
        if (prevNode.equals("Табель")) {
            comboBox.setItems(FXCollections.observableArrayList(timesheetTaskViewRepository.findAll().stream().filter(v -> v.getTaskNumber() != null).map(TimesheetTaskViewEntity::getTaskNumber).collect(Collectors.toList())));
        }
        comboBox.setValue(getText());
        setGraphic(comboBox);
        comboBox.setOnAction(event -> {
            System.out.println(((TimeSheet) tableView.getItems().get(index)).getWork_stage());
            String stage = ((TimeSheet) tableView.getItems().get(index)).getWork_stage();
            Optional<StageTypeEntity> byStageTypeName = stageTypeRepository.findByStageTypeName(stage);

            if (byStageTypeName.isPresent()) {
               int stageType = byStageTypeName.get().getStageTypeId();
                if (comboBox.getSelectionModel().getSelectedItem() != null) {
                    System.out.println("set on action");
                    Optional<TaskEntity> taskPrevious = taskRepository.findByTaskNumber(getItem());
                    Optional<TaskEntity> task = taskRepository.findByTaskNumber(comboBox.getValue());
                    if (task.isPresent() && taskPrevious.isPresent()) {
                        setDialogStage("", "", "Вы действительно хотите заменить задачу?", DialogController.DialogType.QUESTION);
                        if (DialogController.result.equals("confirm")) {
                            LocalDate ds = LocalDate.parse(dailyStart);
                            LocalDate de = LocalDate.parse(dailyEnd);
                            List<Integer> stageList = viewTimesheetTaskIntensityRepository.findByUserIdNumberIgnoreCaseAndTaskNumberIgnoreCaseAndDailyWorkDateBetween(user, taskPrevious.get().getTaskNumber(), ds, de).stream().filter(v -> v.getStageTypeId() == stageType).map(ViewTimesheetTaskIntensityEntity::getStageId).collect(Collectors.toList());
                            for (int i : stageList) {
                                Optional<StageEntity> stageEntityOpt = stageRepository.findById(i);
                                if (stageEntityOpt.isPresent()) {
                                    System.out.println("exists");
                                    stageRepository.updateTaskIdByStageId(task.get(), stageEntityOpt.get().getStageId());
                                }

                            }
                        } else {
                            cancelEdit();
                        }
                    }
                }
            }
        });
    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        System.out.println("cancelEdit");
        setGraphic(null);
        setText(getItem());
        setItem(getItem());
        System.out.println("getItem() 2");
        System.out.println(getItem());
        comboBox.setOnAction(null);

    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

}
