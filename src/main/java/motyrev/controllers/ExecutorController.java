package motyrev.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.domain.TaskEntity;
import motyrev.domain.TaskExecutorEntity;
import motyrev.domain.TaskPlanEntity;
import motyrev.domain.UserEntity;
import motyrev.repo.TaskExecutorRepository;
import motyrev.repo.TaskPlanRepository;
import motyrev.repo.TaskRepository;
import motyrev.repo.UserRepository;
import net.rgielen.fxweaver.core.FxmlView;
import org.controlsfx.control.ListSelectionView;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Component
@FxmlView("taskExecutor.fxml")

public class ExecutorController implements Controller {

    @FXML
    private Button btnSave;
    @FXML
    private ListSelectionView executorView;
    @FXML
    private Label lblTask;
    @FXML
    private TextField fldSearch;

    ArrayList<String> taskNumArray = null;

    List<String> commonExecutorsString = null;
    List<String> executorsString = null;
    List<TaskExecutorEntity> taskExecutorsEntities = null;
    private Stage stage;
    @FXML
    public AnchorPane anchorPane;
    private final UserRepository userRepository;
    private final TaskExecutorRepository taskExecutorRepository;
    private final TaskRepository taskRepository;
    private String taskNum = "";
    private final AlertController alertController;
    ObservableList<String> executorList = FXCollections.observableArrayList();
    private final TaskPlanRepository taskPlanRepository;

    @FXML
    private void initialize() {

        stage = new Stage();
        stage.setScene(new Scene(anchorPane));
        stage.setMinHeight(400);
        stage.setMinWidth(800);
        stage.setResizable(true);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setOnCloseRequest(arg0 -> formClear());
        executorView.setSourceHeader(new Label("Сотрудники"));
        executorView.setTargetHeader(new Label("Исполнители"));
/*        executorView.getSourceItems().addListener((ListChangeListener) c -> {
            while (c.next()) {
                if (c.wasAdded()) {
                    System.out.println("Added: " + c.getAddedSubList());
                    for (int i = 0; i <= executorView.getSourceItems().size() - 1; i++) {
                        if (executorView.getSourceItems().get(i) instanceof TaskExecutorEntity) {
                            TaskExecutorEntity executorInfo = (TaskExecutorEntity) executorView.getSourceItems().get(i);
                            System.out.println(executorInfo);
                            Optional<UserEntity> userEntity = userRepository.findByUserId(executorInfo.getUserId().getUserId());
                            if (userEntity.isPresent()) {
                                String userInfo = userEntity.get().getUserIdNumber() + ", " + userEntity.get().getUserFullname();
                                executorView.getSourceItems().set(i, userInfo);
                            }

                        }
                    }
                }

            }
        });
        executorView.getTargetItems().addListener((ListChangeListener) c -> {
            while (c.next()) {
                if (c.wasAdded()) {
                    System.out.println("Added: " + c.getAddedSubList());
                    for (int i = 0; i <= executorView.getTargetItems().size() - 1; i++) {
                        if (executorView.getTargetItems().get(i) instanceof String) {
                            String userInfo = (String) executorView.getTargetItems().get(i);
                            System.out.println(userInfo);
                            Optional<TaskEntity> taskEntity = taskRepository.findByTaskNumber(taskNum);
                            Optional<UserEntity> userEntity = userRepository.findByUserIdNumber(userInfo.substring(0, userInfo.indexOf(",")));
                            if (userEntity.isPresent() && taskEntity.isPresent()) {
                                TaskExecutorEntity taskExecutor = new TaskExecutorEntity();
                                taskExecutor.setUserId(userEntity.get());
                                taskExecutor.setTaskId(taskEntity.get());
                                taskExecutor.setActiveFrom(Timestamp.valueOf(LocalDateTime.now()));
                                executorView.getTargetItems().set(i, taskExecutor);
                            }

                        }
                    }
                }

            }
        });*/
        fldSearch.textProperty().addListener((observable, oldValue, newValue) ->
                executorView.getSourceItems().setAll(filterList(executorList, newValue))

        );

    }

    private ObservableList<String> filterList(ObservableList<String> list, String searchText) {
        ObservableList<String> filteredList = FXCollections.observableArrayList();
        if (searchText.trim().isEmpty()) {
            return list;
        }
        for (String l : list) {
            if (l.toLowerCase().contains(searchText.toLowerCase())) {
                filteredList.add(l);

            }
        }
        return filteredList;
    }

    public void show(ArrayList<Object> history, int backCount, String title, ArrayList<String> workNumberArray) {
        formClear();
        addData(workNumberArray);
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

    public void addData(ArrayList<String> taskNumArray) {
        this.taskNumArray = taskNumArray;
        if (taskNumArray.size() == 1) {
            taskNum = taskNumArray.get(0);
        }
        ArrayList<TaskExecutorEntity> allExecutors = new ArrayList<>();
        ArrayList<String> allExecutorsString = new ArrayList<>();
        if (taskNumArray.size() == 1) {
            lblTask.setText("Задача: " + taskNumArray);
            System.out.println("taskNum: " + taskNum);
            Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNum);
            if (task.isPresent()) {
                taskExecutorsEntities = taskExecutorRepository.findByTaskId(task.get());
                allExecutors.addAll(taskExecutorsEntities);
            }
            executorsString = allExecutors.stream().map(t -> t.getUserId().getUserIdNumber() + ", " + t.getUserId().getUserFullname()).collect(Collectors.toList());
            for (String c :
                    executorsString) {
                System.out.println("executors: " + c);
                executorView.getTargetItems().add(c);
            }
            List<String> allUsers = userRepository.findAll().stream().filter(v -> !v.getUserFullname().equals("super_user")).sorted(Comparator.comparing(UserEntity::getUserFullname)).map(u -> u.getUserIdNumber() + ", " + u.getUserFullname()).collect(Collectors.toList());
            allUsers.removeAll(executorsString);
            for (String u :
                    allUsers) {
                executorView.getSourceItems().add(u);
                executorList.add(u);
            }
        }

        if (taskNumArray.size() > 1) {
            lblTask.setText("Задачи: " + taskNumArray);
            executorView.setTargetHeader(new Label("Общие исполнители"));
            for (String taskNum :
                    taskNumArray) {
                Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNum);
                if (task.isPresent()) {
                    List<String> taskExecutors = taskExecutorRepository.findByTaskId(task.get()).stream().map(t -> t.getUserId().getUserIdNumber() + ", " + t.getUserId().getUserFullname()).collect(Collectors.toList());
                    allExecutorsString.addAll(taskExecutors);
                }
            }
            commonExecutorsString = allExecutorsString.stream().filter(executor -> Collections.frequency(allExecutorsString, executor) == taskNumArray.size()).distinct().collect(Collectors.toList());
            System.out.println("allExecutorsString: " + allExecutorsString);
            System.out.println("commonExecutorsString: " + commonExecutorsString);
            for (String ex :
                    commonExecutorsString) {
                executorView.getTargetItems().add(ex);

            }
            List<String> allUsers = userRepository.findAll().stream().filter(v -> !v.getUserFullname().equals("super_user")).sorted(Comparator.comparing(UserEntity::getUserFullname)).map(u -> u.getUserIdNumber() + ", " + u.getUserFullname()).collect(Collectors.toList());
            allUsers.removeAll(commonExecutorsString);
            for (String u :
                    allUsers) {
                executorView.getSourceItems().add(u);
                executorList.add(u);
            }

        }
    }

    public void saveData(ActionEvent actionEvent) {
        Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionController());
        if (taskNumArray.size() > 1) {
            commonExecutorsString.removeAll(executorView.getTargetItems());
            for (int i = 0; i <= commonExecutorsString.size() - 1; i++) {
                System.out.println("commonExecutor: " + commonExecutorsString.get(i).substring(0, commonExecutorsString.get(i).indexOf(",")));
                for (String taskNum :
                        taskNumArray) {
                    Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNum);
                    if (task.isPresent()) {
                        System.out.println("task is present: " + task.get().getTaskNumber());
                        Optional<UserEntity> user = userRepository.findByUserIdNumber(commonExecutorsString.get(i).substring(0, commonExecutorsString.get(i).indexOf(",")));
                        if (user.isPresent()) {
                            System.out.println("user is present: " + user.get().getUserFullname());
                            Optional<TaskExecutorEntity> taskExecutor = taskExecutorRepository.findByTaskIdAndUserId(task.get(), user.get());
                            if (taskExecutor.isPresent()) {
                                System.out.println("taskExecutor is present: " + taskExecutor.get().getTaskExecutorId());
                                taskExecutorRepository.delete(taskExecutor.get());
                                System.out.println("1 deleted: " + taskExecutor.get().getUserId().getUserFullname());
                            }

                        }

                    }

                }
            }
        } else {
            Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNum);
            if (task.isPresent()) {
                List<TaskExecutorEntity> taskExecutors = taskExecutorRepository.findByTaskId(task.get());
                for (TaskExecutorEntity t :
                        taskExecutors) {
                    taskExecutorRepository.delete(t);
                    System.out.println("2 deleted: " + t.getUserId().getUserFullname());
                }
            }
        }
        if (taskNumArray.size() > 1) {
            if (executorView.getTargetItems().size() != 0) {
                for (Object executor : executorView.getTargetItems()) {
                    if (executor instanceof String) {
                        String taskExecutor = (String) executor;
                        System.out.println("executor: " + executor);
                        for (String taskNum :
                                taskNumArray) {
                            Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNum);
                            if (task.isPresent()) {
                                System.out.println("task: " + task.get().getTaskNumber());
                                Optional<UserEntity> user = userRepository.findByUserIdNumber(taskExecutor.substring(0, taskExecutor.indexOf(",")));
                                user.ifPresent(userId -> {
                                    System.out.println("user: " + user.get().getUserFullname());
                                    Optional<TaskExecutorEntity> taskEx = taskExecutorRepository.findByTaskIdAndUserId(task.get(), user.get());
                                    if (!taskEx.isPresent()) {
                                        TaskExecutorEntity taskExecutorEntity = new TaskExecutorEntity();
                                        taskExecutorEntity.setUserId(userId);
                                        taskExecutorEntity.setTaskId(task.get());
                                        taskExecutorEntity.setActiveFrom(Timestamp.valueOf(LocalDateTime.now()));
                                        taskExecutorRepository.save(taskExecutorEntity);
                                        Optional<TaskPlanEntity> taskPlanOpt = taskPlanRepository.findByTaskIdAndUserId(task.get(), userId);
                                        if (!taskPlanOpt.isPresent()) {
                                            TaskPlanEntity taskPlan = new TaskPlanEntity();
                                            taskPlan.setUserId(userId);
                                            taskPlan.setTaskId(task.get());
                                            taskPlan.setPlanIntensity(0.0);
                                            taskPlan.setPlanIntensityOut(0.0);
                                            taskPlan.setFactIntensity(0.0);
                                            taskPlan.setDateStart(Date.valueOf(LocalDate.now()));
                                            taskPlan.setIsCurrentExecutor(true);
                                            taskPlanRepository.save(taskPlan);
                                            System.out.println("saved");
                                        }
                                    }

                                });

                            }
                        }
                    }
                }

            }
        } else {
            if (executorView.getTargetItems().size() != 0) {
                for (Object executor : executorView.getTargetItems()) {
                    if (executor instanceof String) {
                        String taskExecutor = (String) executor;
                        System.out.println("executor: " + executor);
                        Optional<TaskEntity> task = taskRepository.findByTaskNumber(taskNum);
                        if (task.isPresent()) {
                            System.out.println("task: " + task.get().getTaskNumber());
                            Optional<UserEntity> user = userRepository.findByUserIdNumber(taskExecutor.substring(0, taskExecutor.indexOf(",")));
                            user.ifPresent(userId -> {
                                System.out.println("user: " + user.get().getUserFullname());
                                TaskExecutorEntity taskExecutorEntity = new TaskExecutorEntity();
                                taskExecutorEntity.setUserId(userId);
                                taskExecutorEntity.setTaskId(task.get());
                                taskExecutorEntity.setActiveFrom(Timestamp.valueOf(LocalDateTime.now()));
                                taskExecutorRepository.save(taskExecutorEntity);
                                Optional<TaskPlanEntity> taskPlanOpt = taskPlanRepository.findByTaskIdAndUserId(task.get(), userId);
                                if (!taskPlanOpt.isPresent()) {
                                    TaskPlanEntity taskPlan = new TaskPlanEntity();
                                    taskPlan.setUserId(userId);
                                    taskPlan.setTaskId(task.get());
                                    taskPlan.setPlanIntensity(0.0);
                                    taskPlan.setPlanIntensityOut(0.0);
                                    taskPlan.setFactIntensity(0.0);
                                    taskPlan.setDateStart(Date.valueOf(LocalDate.now()));
                                    taskPlan.setIsCurrentExecutor(true);
                                    taskPlanRepository.save(taskPlan);
                                    System.out.println("saved");
                                }


                            });

                        }

                    }
                }

            }
        }
        actionClose(actionEvent);
    }

    private void setAlertStage(String title, String header, String content, AlertController.AlertType type, GridPane expContent) {
        alertController.show(title, header, content, type, expContent);
    }

    public void formClear() {
        executorView.getTargetItems().clear();
        executorView.getSourceItems().clear();
        executorList.clear();
        fldSearch.clear();
        taskNumArray = null;
    }

    public void actionClose(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.hide();
        formClear();
    }
}
