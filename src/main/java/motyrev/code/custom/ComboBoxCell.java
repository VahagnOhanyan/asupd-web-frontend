package motyrev.code.custom;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import motyrev.controllers.ContextController;
import motyrev.controllers.DialogController;
import motyrev.controllers.MainController;
import motyrev.controllers.TableColumnController;
import motyrev.domain.*;
import motyrev.repo.*;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ComboBoxCell extends TableCell<TableColumnController, String> {

    private final TableView<TableColumnController> dataView;
    private final ComboBox<String> comboBox = new ComboBox<>();
    private final TreeView<String> treeView;
    private final CurrentApproveRepository currentApproveRepository;
    private final ApproveHistoryRepository approveHistoryRepository;
    private final DialogController dialogController;
    private final UserRepository userRepository;
    TableColumn<TableColumnController, String> tableCol;
    GregorianCalendar currentDate = new GregorianCalendar();
    int index;
    String prevNode;
    String role;
    String privilege;
    private final StatusRepository statusRepository;
    private final TaskUomRepository taskUomRepository;
    Map<Integer, Map<String, String>> changesMap;
    Button btnChangesApply;
    Button btnChangesCancel;
    GregorianCalendar date;
    SimpleDateFormat sdf4 = new SimpleDateFormat("yyyy");
    SimpleDateFormat sdf5 = new SimpleDateFormat("MM");
    TableColumnController tableColumnController;
    boolean isEditable = true;
    private double prevColWidth;

    public ComboBoxCell(TreeView<String> treeView, TableView<TableColumnController> dataView, CurrentApproveRepository currentApproveRepository, ApproveHistoryRepository approveHistoryRepository, DialogController dialogController, UserRepository userRepository, Button btnChangesApply, Button btnChangesCancel, Map<Integer, Map<String, String>> changes, TableColumn<TableColumnController, String> tableCol, String prevNode, StatusRepository statusRepository, TaskUomRepository taskUomRepository, GregorianCalendar date) {
        changesMap = changes;
        this.tableCol = tableCol;
        this.prevNode = prevNode;
        this.statusRepository = statusRepository;
        this.taskUomRepository = taskUomRepository;
        this.treeView = treeView;
        this.btnChangesApply = btnChangesApply;
        this.btnChangesCancel = btnChangesCancel;
        this.currentApproveRepository = currentApproveRepository;
        this.approveHistoryRepository = approveHistoryRepository;
        this.dialogController = dialogController;
        this.userRepository = userRepository;
        this.dataView = dataView;
        this.date = date;


    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        setText(item);
        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
            index = getTableRow().getIndex();
        }
      /*  if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            if (tableCol.getText().equals("Статус") || tableCol.getText().equals("Ед. изм. задачи")) {
                //  setPrefWidth(120);
            }
        }*/
        if (prevNode.equals("Табель")) {
            isEditable = false;
            tableColumnController = dataView.getItems().get(index);
            System.out.println("index");
            System.out.println(index);
            String dh = tableColumnController.getНО();
            String l = tableColumnController.getВ();
            String pm = tableColumnController.getМП();
            boolean hasConfirmTimeSheetLE = ContextController.authorities.containsKey("confirmTimeSheetLE") && ContextController.authorities.get("confirmTimeSheetLE") == 1;
            boolean hasConfirmTimeSheetDH = ContextController.authorities.containsKey("confirmTimeSheetDH") && ContextController.authorities.get("confirmTimeSheetDH") == 1;
            boolean hasConfirmTimeSheetPM = ContextController.authorities.containsKey("confirmTimeSheetPM") && ContextController.authorities.get("confirmTimeSheetPM") == 1;
            boolean hasConfirmSuperUser = ContextController.authorities.containsKey("confirmTimeSheetSuper_user") && ContextController.authorities.get("confirmTimeSheetSuper_user") == 1;
            boolean isAUP = ContextController.role.equalsIgnoreCase("АУП");
            System.out.println("dh: " + dh + ", l: " + l + ", pm: " + pm);
            System.out.println("hasConfirmTimeSheetLE: " + hasConfirmTimeSheetLE + ", hasConfirmTimeSheetDH: " + hasConfirmTimeSheetDH + ", hasConfirmTimeSheetPM: " + hasConfirmTimeSheetPM + ", confirmTimeSheetSuper_user: " + hasConfirmSuperUser);
            if ((hasConfirmTimeSheetLE || (hasConfirmTimeSheetDH && l.equals("Нет")) || (hasConfirmTimeSheetPM || isAUP)) && l.equals("Нет")) {
                if (tableCol.getText().equals("В")) {
                    System.out.println("1");
                    isEditable = true;
                }
            }
            if ((hasConfirmTimeSheetDH || hasConfirmTimeSheetPM || isAUP) && l.equals("Да") && dh.equals("Нет")) {
                if (tableCol.getText().equals("В") || tableCol.getText().equals("НО")) {
                    System.out.println("2");
                    isEditable = true;
                }
            }
            if ((hasConfirmTimeSheetPM || isAUP) && l.equals("Да") && dh.equals("Да") && pm.equals("Да")) {
                if (tableCol.getText().equals("МП") || tableCol.getText().equals("НО")) {
                    System.out.println("3");
                    isEditable = true;
                }
            }
            if (hasConfirmSuperUser && l.equals("Да") && dh.equals("Да")) {
                System.out.println("4");
                if (tableCol.getText().equals("В")) {
                    isEditable = true;
                }
                if (tableCol.getText().equals("МП")) {
                    isEditable = pm.equals("Нет");
                }
                if (tableCol.getText().equals("НО")) {
                    isEditable = true;
                }
            }
            if (hasConfirmSuperUser && l.equals("Нет")) {
                if (tableCol.getText().equals("В")) {
                    System.out.println("5");
                    isEditable = true;
                }
            }
            if (tableCol.getText().equals("В")) {
                role = "Ведущий специалист";
                privilege = "LE";
            } else if (tableCol.getText().equals("МП")) {
                role = "Менеджер проекта";
                privilege = "PM";
            } else if (tableCol.getText().equals("НО")) {
                role = "Начальник отдела";
                privilege = "DH";
            }
            if ((tableCol.getText().equals("МП") || tableCol.getText().equals("НО")
                    || tableCol.getText().equals("В")) && tableCol.getText().equals("Нет")
                    && date.before(currentDate)) {
                setStyle("-fx-background-color: #f3bf63;");
            } else {
                setStyle("");
            }
            if (tableCol.getText().startsWith("%")) {
                if (item.startsWith("100")) {
                    setStyle("-fx-background-color: #B4C6E7;");
                } else {
                    setStyle("-fx-background-color: #F7CAAC;");
                }
            }


        }

    }

    @Override
    public void startEdit() {
        super.startEdit();
        System.out.println("start edit");
        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
            index = getTableRow().getIndex();
        }
        prevColWidth = tableCol.getPrefWidth();
        if (prevNode.equals("Табель")) {
            if(isEditable){
                tableCol.setPrefWidth(70);
                comboBox.setPrefWidth(70);
                comboBox.setItems(FXCollections.observableArrayList("Да", "Нет"));
            }

        }
        if (tableCol.getText().equals("Статус")) {
            comboBox.setItems(FXCollections.observableArrayList(statusRepository.findAll().stream().filter(v -> v.getStatusHierarchy() != null).map(StatusEntity::getStatusName).collect(Collectors.toList())));
        }
        if (tableCol.getText().equals("Ед. изм. задачи")) {
            comboBox.setItems(FXCollections.observableArrayList(taskUomRepository.findAll().stream().map(TaskUomEntity::getTaskUomName).collect(Collectors.toList())));
        }
        comboBox.getItems().add(null);

        comboBox.valueProperty().addListener(new ChangeListener<String>() {

            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {

                if (oldValue!=null && newValue!=null && !oldValue.equals(newValue)) {
                    if (prevNode.equals("Табель")) {
                        String user = tableColumnController.getUser_id_number();
                        Optional<UserEntity> userOpt = userRepository.findByUserIdNumber(user);
                        Optional<UserEntity> currentUserOpt = userRepository.findByUserIdNumber(ContextController.userIdNumber);
                        if (userOpt.isPresent() && currentUserOpt.isPresent()) {
                            CurrentApproveEntity currentApproveEntity = null;
                            String action = "согласовать табель";
                            boolean isApproved = true;
                            if (comboBox.getValue().equals("Нет")) {
                                action = "отменить согласование";
                                isApproved = false;
                            }

                            String privilege = "";


                            if (ContextController.authorities.containsKey("confirmTimeSheet" + privilege) && ContextController.authorities.get("confirmTimeSheet" + privilege) == 1) {
                                setDialogStage("Согласование", null, "Вы действительно хотите " + action + " с ролью " + role + "?");
                            } else {
                                setDialogStage("Согласование", null, "Вы действительно хотите " + action + " согласование?");
                            }
                            if (DialogController.result != null && DialogController.result.equals("confirm")) {
                                Optional<CurrentApproveEntity> currentApproveOpt = currentApproveRepository.findByUserIdAndSheetMonthAndSheetYear(userOpt.get(), sdf5.format(date.getTime()), sdf4.format(date.getTime()));
                                if (currentApproveOpt.isPresent()) {
                                    System.out.println();
                                    if (role.equals("Начальник отдела")) {
                                        currentApproveRepository.updateDepHeadApproveBySheetYearAndSheetMonthAndUserId(isApproved, sdf5.format(date.getTime()), sdf4.format(date.getTime()), userOpt.get());
                                    }
                                    if (role.equals("Менеджер проекта")) {
                                        currentApproveRepository.updateManagerApproveBySheetYearAndSheetMonthAndUserId(isApproved, sdf5.format(date.getTime()), sdf4.format(date.getTime()), userOpt.get());

                                    }
                                    if (role.equals("Ведущий специалист")) {
                                        currentApproveRepository.updateLeadApproveBySheetMonthAndSheetYearAndUserId(isApproved, sdf5.format(date.getTime()), sdf4.format(date.getTime()), userOpt.get());

                                    }
                                    currentApproveEntity = currentApproveOpt.get();
                                } else {
                                    currentApproveEntity = new CurrentApproveEntity();
                                    if (role.equals("Начальник отдела")) {
                                        currentApproveEntity.setDepHeadApprove(isApproved);
                                        currentApproveEntity.setDepHeadFullname(ContextController.who);

                                    }
                                    if (role.equals("Менеджер проекта")) {
                                        currentApproveEntity.setManagerApprove(isApproved);
                                        currentApproveEntity.setManagerFullname(ContextController.who);


                                    }
                                    if (role.equals("Ведущий специалист")) {
                                        currentApproveEntity.setLeadApprove(isApproved);
                                        currentApproveEntity.setLeadFullname(ContextController.who);

                                    }
                                    currentApproveEntity.setUserId(userOpt.get());
                                    currentApproveEntity.setSheetYear(sdf4.format(date.getTime()));
                                    currentApproveEntity.setSheetMonth(sdf5.format(date.getTime()));
                                    currentApproveRepository.save(currentApproveEntity);
                                }


                                ApproveHistoryEntity approveHistory = new ApproveHistoryEntity();
                                Timestamp timestamp = Timestamp.valueOf(LocalDateTime.now());
                                approveHistory.setApproveDate(timestamp);
                                approveHistory.setApproverRole(role);
                                approveHistory.setCurrentApproveId(currentApproveEntity);
                                approveHistory.setComputerName(null);
                                approveHistory.setEditUser(ContextController.who);
                                approveHistory.setDecision(isApproved ? "Согласовано" : "Отмена согласования");
                                approveHistory.setUserRoleId(currentUserOpt.get().getUserInfoId().getUserRoleId());
                                approveHistoryRepository.save(approveHistory);
                                DialogController.result = null;
                            } else {
                                cancelEdit();
                            }

                        }
                    }
                    if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                            prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
                        Map<String, String> rowColumns;
                        if (!changesMap.containsKey(index)) {
                            rowColumns = new HashMap<>();
                            changesMap.put(index, rowColumns);
                        } else {
                            rowColumns = changesMap.get(index);
                        }
                        rowColumns.put(tableCol.getText().replace("\n", ""), comboBox.getValue());
                        System.out.println("changesMap: " + changesMap);
                        ArrayList<String> removeList = new ArrayList<>();
                        for (Map.Entry<String, String> column :
                                rowColumns.entrySet()) {
                            boolean contains = false;
                            if (column.getKey().equals("Статус")) {
                                contains = getTableRow().getItem().toString().contains("status_name='" + column.getValue() + "'");
                            }
                            if (contains) {
                                System.out.println("remove status");
                                removeList.add("Статус");
                                continue;
                            }
                            if (column.getKey().equals("Ед. изм. задачи")) {
                                contains = getTableRow().getItem().toString().contains("task_uom_name='" + column.getValue() + "'");
                            }
                            if (contains) {
                                System.out.println("remove task_uom_name");
                                removeList.add("Ед. изм. задачи");
                                continue;
                            }
                        }
                        for (String column :
                                removeList) {
                            rowColumns.remove(column);
                        }
                        removeList.clear();
                        boolean isEmpty = true;
                        for (Map.Entry<Integer, Map<String, String>> kv :
                                changesMap.entrySet()) {
                            if (!kv.getValue().isEmpty()) {
                                isEmpty = false;
                                break;
                            }
                        }

                        if (isEmpty) {
                            System.out.println("isEmpty");
                            treeView.setDisable(false);
                            btnChangesApply.setDisable(true);
                            btnChangesCancel.setDisable(true);
                        } else {
                            treeView.setDisable(true);
                            btnChangesApply.setDisable(false);
                            btnChangesCancel.setDisable(false);
                        }
                    }
                }
            }
        });

        if (comboBox.getValue() == null) {
            comboBox.setValue(getText());
        }
        if(isEditable) {
            setGraphic(comboBox);
            setText(null);
        }

    }

    private void setDialogStage(String title, String header, String content) {
        dialogController.show(title, header, content, DialogController.DialogType.QUESTION);

    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setGraphic(null);
        setText(comboBox.getValue());
        setItem(comboBox.getValue());
        tableCol.setPrefWidth(40);
        // comboBox.setValue(String.valueOf(getItem()));
      /*  setGraphic(comboBox);
        setText(null);*/

    }
}
