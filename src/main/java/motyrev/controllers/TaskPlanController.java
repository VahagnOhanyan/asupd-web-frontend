package motyrev.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.domain.*;
import motyrev.repo.*;
import net.rgielen.fxweaver.core.FxmlView;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

import static java.util.stream.Collectors.*;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("taskPlan.fxml")
public class TaskPlanController implements Controller {
    private final ResourceReportController resourceReportController;
    @FXML
    public TableView<TaskPlanEntity> executorView;
    @FXML
    public TableView<TaskPlanEntity> currentExecutorView;
    @FXML
    public TextField plan_intensity_total;
    @FXML
    public TextField plan_intensity_out_total;
    @FXML
    public TextField fact_intensity_total;

    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final DialogController dialogController;
    private final AlertController alertController;
    private final TaskExecutorRepository taskExecutorRepository;
    private final TaskRepository taskRepository;
    private final TaskPlanRepository taskPlanRepository;
    private final StageRepository stageRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final StageDailyRepository stageDailyRepository;
    private final UserRepository userRepository;
    private boolean isRemoved = false;
    double count_execute = 0;
    TaskPlanEntity taskPlanEntity = new TaskPlanEntity();
    UserEntity u = new UserEntity();

    @FXML
    private void initialize() {
        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(700);
        stage.setMinWidth(700);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
    }

    public void show(ArrayList<Object> history, int backCount, String title, String exemp) {
        stage.setResizable(true);
        addData(exemp);
        stage.setTitle(title);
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

    public void addData(String exemp) {
        isRemoved = false;
        TableColumn<TaskPlanEntity, String> executor = new TableColumn<>("Бывшие исполнители");
        TableColumn<TaskPlanEntity, String> currentExecutor = new TableColumn<>("Текущие исполнители");
        executor.setPrefWidth(250);
        currentExecutor.setPrefWidth(250);

        TableColumn<TaskPlanEntity, String> plan_intensity = new TableColumn<>("План Внутренний");
        TableColumn<TaskPlanEntity, String> plan_intensity_curEx = new TableColumn<>("План Внутренний");
        plan_intensity.setPrefWidth(150);
        plan_intensity_curEx.setPrefWidth(150);

        TableColumn<TaskPlanEntity, String> plan_intensity_out = new TableColumn<>("План Внешний");
        TableColumn<TaskPlanEntity, String> plan_intensity_out_curEx = new TableColumn<>("План Внешний");
        plan_intensity_out.setPrefWidth(150);
        plan_intensity_out_curEx.setPrefWidth(150);

        TableColumn<TaskPlanEntity, String> fact_intensity = new TableColumn<>("Факт");
        TableColumn<TaskPlanEntity, String> fact_intensity_curEx = new TableColumn<>("Факт");
        fact_intensity.setPrefWidth(125);
        fact_intensity_curEx.setPrefWidth(125);
        executorView.setEditable(true);
        executorView.autosize();
        currentExecutorView.setEditable(true);
        currentExecutorView.autosize();

        plan_intensity.setEditable(true);
        plan_intensity_curEx.setEditable(true);
        plan_intensity_out.setEditable(true);
        plan_intensity_out_curEx.setEditable(true);

        currentExecutorView.getColumns().addAll(currentExecutor, plan_intensity_curEx, plan_intensity_out_curEx, fact_intensity_curEx);
        executorView.getColumns().addAll(executor, plan_intensity, plan_intensity_out, fact_intensity);

        plan_intensity.setCellFactory(TextFieldTableCell.forTableColumn());
        plan_intensity_curEx.setCellFactory(TextFieldTableCell.forTableColumn());
        plan_intensity_out.setCellFactory(TextFieldTableCell.forTableColumn());
        plan_intensity_out_curEx.setCellFactory(TextFieldTableCell.forTableColumn());


        plan_intensity.setOnEditCommit(event -> {
            TaskPlanEntity taskPlan = event.getRowValue();
            taskPlanRepository.updatePlanIntensityByTaskPlanId(Double.valueOf(event.getNewValue()), taskPlan.getTaskPlanId());
            List<TaskPlanEntity> taskPlanEntityList = taskPlanRepository.findByTaskId(taskPlan.getTaskId());
            List<TaskPlanEntity> sortedExecutorList = taskPlanEntityList.stream().filter(v -> v.getIsCurrentExecutor() == null || !v.getIsCurrentExecutor()).sorted(Comparator.comparing(v -> v.getUserId().getUserFullname())).collect(toList());
            executorView.setItems(FXCollections.observableArrayList(sortedExecutorList));
            plan_intensity_total.setText(String.valueOf(taskPlanEntityList.stream().map(TaskPlanEntity::getPlanIntensity).reduce(0.0, Double::sum)));
            taskRepository.updateTaskPaIntensityByTaskNumber(Double.parseDouble(plan_intensity_total.getText()), exemp);
        });
        plan_intensity_out.setOnEditCommit(event -> {
            TaskPlanEntity taskPlan = event.getRowValue();
            taskPlanRepository.updatePlanIntensityOutByTaskPlanId(Double.valueOf(event.getNewValue()), taskPlan.getTaskPlanId());
            List<TaskPlanEntity> taskPlanEntityList = taskPlanRepository.findByTaskId(taskPlan.getTaskId());
            List<TaskPlanEntity> sortedExecutorList = taskPlanEntityList.stream().filter(v -> v.getIsCurrentExecutor() == null || !v.getIsCurrentExecutor()).sorted(Comparator.comparing(v -> v.getUserId().getUserFullname())).collect(toList());
            executorView.setItems(FXCollections.observableArrayList(sortedExecutorList));
            plan_intensity_out_total.setText(String.valueOf(taskPlanEntityList.stream().map(TaskPlanEntity::getPlanIntensityOut).reduce(0.0, Double::sum)));
            taskRepository.updateTaskTzIntensityByTaskNumber(Double.valueOf(plan_intensity_out_total.getText()), exemp);
        });
        plan_intensity_curEx.setOnEditCommit(event -> {
            Optional<TaskEntity> task = taskRepository.findByTaskNumber(exemp);
            if (task.isPresent()) {
                TaskPlanEntity taskPlan = event.getRowValue();
                if (!taskPlan.getUserId().getUserFullname().equals("Аутсорс")) {
                    taskPlanRepository.updatePlanIntensityByTaskPlanId(Double.valueOf(event.getNewValue()), taskPlan.getTaskPlanId());
                    List<TaskPlanEntity> taskPlanEntityList = taskPlanRepository.findByTaskId(taskPlan.getTaskId());
                    List<TaskPlanEntity> sortedCurrentExecutorList = taskPlanEntityList.stream().filter(v -> v.getIsCurrentExecutor() != null && v.getIsCurrentExecutor()).sorted(Comparator.comparing(v -> v.getUserId().getUserFullname())).collect(toList());
                    if (task.get().getTaskOut() != null && task.get().getTaskOut()) {
                        /*u.setUserFullname("Аутсорс");
                        taskPlanEntity.setUserId(u);
                        taskPlanEntity.setPlanIntensity(task.get().getTaskPaIntensity());
                        taskPlanEntity.setPlanIntensityOut(task.get().getTaskTzIntensity());
                        taskPlanEntity.setFactIntensity(count_execute);
                        taskPlanEntity.setUserId(u);
                        sortedCurrentExecutorList.add(taskPlanEntity);
                        currentExecutorView.setItems(FXCollections.observableArrayList(sortedCurrentExecutorList));*/

                    } else {
                        currentExecutorView.setItems(FXCollections.observableArrayList(sortedCurrentExecutorList));
                        plan_intensity_total.setText(String.valueOf(taskPlanEntityList.stream().map(TaskPlanEntity::getPlanIntensity).reduce(0.0, Double::sum)));
                        taskRepository.updateTaskPaIntensityByTaskNumber(Double.parseDouble(plan_intensity_total.getText()), exemp);

                    }
                } else {
                    plan_intensity_total.setText(String.valueOf(Double.valueOf(event.getNewValue())));
                    taskRepository.updateTaskPaIntensityByTaskNumber(Double.valueOf(event.getNewValue()), exemp);
                }
            }
        });
        plan_intensity_out_curEx.setOnEditCommit(event -> {
            Optional<TaskEntity> task = taskRepository.findByTaskNumber(exemp);
            if (task.isPresent()) {
                TaskPlanEntity taskPlan = event.getRowValue();
                if (!taskPlan.getUserId().getUserFullname().equals("Аутсорс")) {
                    taskPlanRepository.updatePlanIntensityOutByTaskPlanId(Double.valueOf(event.getNewValue()), taskPlan.getTaskPlanId());
                    List<TaskPlanEntity> taskPlanEntityList = taskPlanRepository.findByTaskId(taskPlan.getTaskId());
                    List<TaskPlanEntity> sortedCurrentExecutorList = taskPlanEntityList.stream().filter(v -> v.getIsCurrentExecutor() != null && v.getIsCurrentExecutor()).sorted(Comparator.comparing(v -> v.getUserId().getUserFullname())).collect(toList());
                    if (task.get().getTaskOut() != null && task.get().getTaskOut()) {
                       /* u.setUserFullname("Аутсорс");
                        taskPlanEntity.setUserId(u);
                        taskPlanEntity.setPlanIntensity(task.get().getTaskPaIntensity());
                        taskPlanEntity.setPlanIntensityOut(task.get().getTaskTzIntensity());
                        taskPlanEntity.setFactIntensity(count_execute);
                        taskPlanEntity.setUserId(u);
                        sortedCurrentExecutorList.add(taskPlanEntity);
                        currentExecutorView.setItems(FXCollections.observableArrayList(sortedCurrentExecutorList));*/
                    } else {
                        currentExecutorView.setItems(FXCollections.observableArrayList(sortedCurrentExecutorList));
                        plan_intensity_out_total.setText(String.valueOf(taskPlanEntityList.stream().map(TaskPlanEntity::getPlanIntensityOut).reduce(0.0, Double::sum)));
                        taskRepository.updateTaskTzIntensityByTaskNumber(Double.parseDouble(plan_intensity_out_total.getText()), exemp);
                    }

                } else {
                    plan_intensity_out_total.setText(String.valueOf(Double.valueOf(event.getNewValue())));
                    taskRepository.updateTaskTzIntensityByTaskNumber(Double.valueOf(event.getNewValue()), exemp);

                }
            }
        });

        List<DailyWorkEntity> dailyWorkEntityList = new ArrayList<>();
        Optional<TaskEntity> task = taskRepository.findByTaskNumber(exemp);
        if (task.isPresent()) {

            List<TaskExecutorEntity> taskExecutorEntities = taskExecutorRepository.findByTaskId(task.get());
            List<TaskPlanEntity> currentExecutorsInTaskPlan = taskPlanRepository.findByTaskIdAndIsCurrentExecutor(task.get(), true);
            List<TaskPlanEntity> taskPlanForRemove = currentExecutorsInTaskPlan.stream().filter(v -> !taskExecutorEntities.stream().map(v1 -> v1.getUserId().getUserIdNumber()).collect(toList()).contains(v.getUserId().getUserIdNumber())).collect(toList());
            //removeAll(taskExecutorEntities.stream().map(TaskExecutorEntity::getUserId).collect(toList()));
            for (TaskPlanEntity ce :
                    taskPlanForRemove) {
                System.out.println("delete: " + ce.getUserId().getUserFullname());
                taskPlanRepository.delete(ce);
                isRemoved = true;
            }
            for (TaskExecutorEntity tee :
                    taskExecutorEntities) {
                Optional<TaskPlanEntity> taskPlan = taskPlanRepository.findByTaskIdAndUserId(task.get(), tee.getUserId());
                if (!taskPlan.isPresent()) {
                    TaskPlanEntity taskPlanEntity = new TaskPlanEntity();
                    taskPlanEntity.setUserId(tee.getUserId());
                    taskPlanEntity.setTaskId(task.get());
                    taskPlanEntity.setPlanIntensity(0.0);
                    taskPlanEntity.setPlanIntensityOut(0.0);
                    taskPlanEntity.setFactIntensity(0.0);
                    taskPlanEntity.setDateStart(Date.valueOf(LocalDate.now()));
                    taskPlanEntity.setIsCurrentExecutor(true);
                    taskPlanRepository.save(taskPlanEntity);
                }
            }

            //   if (task.get().getMigrated() == null || !task.get().getMigrated() || isRemoved) {

            List<StageEntity> stageEntityList = stageRepository.findByTaskId(task.get());
            for (StageEntity se :
                    stageEntityList) {

                List<StageDailyEntity> stageDailyEntityList = stageDailyRepository.findByStageId(se);
                for (StageDailyEntity sde :
                        stageDailyEntityList) {

                    Optional<DailyWorkEntity> dailyWorkEntity = dailyWorkRepository.findByDailyWorkId(sde.getDailyWorkId().getDailyWorkId());
                    if (dailyWorkEntity.isPresent()) {
                        if (se.getStageTypeId().getStageTypeName().equals("Подготовка")) {
                            count_execute += dailyWorkEntity.get().getDailyIntensity();
                        }
                    }
                    dailyWorkEntity.ifPresent(dailyWorkEntityList::add);
                }
            }
            Map<String, Double> sumIntensityByUser = dailyWorkEntityList.stream().collect(groupingBy(k -> k.getUserId().getUserIdNumber(), summingDouble(DailyWorkEntity::getDailyIntensity)));
            for (Map.Entry<String, Double> i :
                    sumIntensityByUser.entrySet()) {
                if (i.getValue() > 0.0) {
                    Optional<UserEntity> user = userRepository.findByUserIdNumber(i.getKey());
                    if (user.isPresent()) {
                        Optional<TaskPlanEntity> taskPlan = taskPlanRepository.findByTaskIdAndUserId(task.get(), user.get());
                        if (!taskPlan.isPresent()) {
                            TaskPlanEntity taskPlanEntity = new TaskPlanEntity();
                            taskPlanEntity.setUserId(user.get());
                            taskPlanEntity.setTaskId(task.get());
                            taskPlanEntity.setPlanIntensity(0.0);
                            taskPlanEntity.setPlanIntensityOut(0.0);
                            taskPlanEntity.setFactIntensity(i.getValue());
                            taskPlanEntity.setDateStart(Date.valueOf(LocalDate.now()));
                            taskPlanEntity.setIsCurrentExecutor(false);
                            taskPlanRepository.save(taskPlanEntity);
                        } else {
                            taskPlanRepository.updateFactIntensityByTaskPlanId(i.getValue(), taskPlan.get().getTaskPlanId());
                        }

                    }
                }
            }
            dailyWorkEntityList.clear();
            sumIntensityByUser.clear();
            taskRepository.updateMigratedByTaskId(true, task.get().getTaskId());

            //     }
            List<TaskPlanEntity> taskPlanList = taskPlanRepository.findByTaskId(task.get());
            double sumPlan = taskPlanList.stream().map(TaskPlanEntity::getFactIntensity).reduce(0.0, Double::sum);
            fact_intensity_total.setText(String.valueOf(sumPlan));
            plan_intensity_total.setText(String.valueOf(taskPlanList.stream().map(TaskPlanEntity::getPlanIntensity).reduce(0.0, Double::sum)));
            plan_intensity_out_total.setText(String.valueOf(taskPlanList.stream().map(TaskPlanEntity::getPlanIntensityOut).reduce(0.0, Double::sum)));
            taskRepository.updateTaskTzIntensityByTaskNumber(Double.valueOf(plan_intensity_out_total.getText()), exemp);
            taskRepository.updateTaskPaIntensityByTaskNumber(Double.valueOf(plan_intensity_total.getText()), exemp);
            executor.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUserId().getUserFullname()));
            currentExecutor.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUserId().getUserFullname()));
            plan_intensity.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getPlanIntensity())));
            plan_intensity_curEx.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getPlanIntensity())));
            plan_intensity_out.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getPlanIntensityOut())));
            plan_intensity_out_curEx.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getPlanIntensityOut())));

            fact_intensity.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getFactIntensity())));
            fact_intensity_curEx.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getFactIntensity())));
            List<TaskPlanEntity> sortedExecutorList = taskPlanRepository.findByTaskId(task.get())
                    .stream()
                    .filter(v -> v.getIsCurrentExecutor() == null || !v.getIsCurrentExecutor())
                    .sorted(Comparator.comparing(v -> v.getUserId().getUserFullname()))
                    .collect(toList());

            List<TaskPlanEntity> sortedCurrentExecutorList = taskPlanRepository.findByTaskId(task.get()).stream().filter(v -> v.getIsCurrentExecutor() != null && v.getIsCurrentExecutor()).sorted(Comparator.comparing(v -> v.getUserId().getUserFullname())).collect(toList());
            if (task.get().getTaskOut() != null && task.get().getTaskOut()) {
                plan_intensity_total.setText(String.valueOf(task.get().getTaskPaIntensity()));
                plan_intensity_out_total.setText(String.valueOf(task.get().getTaskTzIntensity()));
              /*  u.setUserFullname("Аутсорс");
                taskPlanEntity.setUserId(u);
                taskPlanEntity.setPlanIntensity(task.get().getTaskPaIntensity());
                taskPlanEntity.setPlanIntensityOut(task.get().getTaskTzIntensity());
                taskPlanEntity.setFactIntensity(count_execute);
                taskPlanEntity.setUserId(u);
                sortedCurrentExecutorList.add(taskPlanEntity);*/
            }
            executorView.setItems(FXCollections.observableArrayList(sortedExecutorList));
            currentExecutorView.setItems(FXCollections.observableArrayList(sortedCurrentExecutorList));


        }
    }

    private void setDialogStage(String title, String header, String content, DialogController.DialogType
            dialogType) {

        dialogController.show(title, header, content, dialogType);


    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType
            type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    private void formClear() {
        executorView.getColumns().clear();
        currentExecutorView.getColumns().clear();
        executorView.getItems().clear();
        currentExecutorView.getItems().clear();

    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        formClear();
        stage.hide();
    }

}
