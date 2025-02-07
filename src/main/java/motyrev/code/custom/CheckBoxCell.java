package motyrev.code.custom;

import javafx.scene.control.*;
import motyrev.controllers.TableColumnController;

import java.text.SimpleDateFormat;
import java.util.*;

public class CheckBoxCell extends TableCell<TableColumnController, String> {

  //  private final TableView<TableColumnController> dataView;
    boolean firstEdit = true;
    private final CheckBox checkBox = new CheckBox("");
    private final TreeView<String> treeView;
   /* private final CurrentApproveRepository currentApproveRepository;
    private final ApproveHistoryRepository approveHistoryRepository;
    private final DialogController dialogController;
    private final UserRepository userRepository;*/
    TableColumn<TableColumnController, String> tableCol;
    SimpleDateFormat sdf4 = new SimpleDateFormat("yyyy");
    SimpleDateFormat sdf5 = new SimpleDateFormat("MM");
    int index;
    String prevNode;
    Map<Integer, Map<String, String>> changesMap;
    Button btnChangesApply;
    Button btnChangesCancel;
   // GregorianCalendar date;

    public CheckBoxCell(TreeView<String> treeView, Button btnChangesApply, Button btnChangesCancel, Map<Integer, Map<String, String>> changes, TableColumn<TableColumnController, String> tableCol, String prevNode) {
        changesMap = changes;
      //  this.date = date;
        this.tableCol = tableCol;
        this.prevNode = prevNode;
        this.treeView = treeView;
       // this.dataView = dataView;
        this.btnChangesApply = btnChangesApply;
        this.btnChangesCancel = btnChangesCancel;
       /*this.currentApproveRepository = currentApproveRepository;
        this.approveHistoryRepository = approveHistoryRepository;
        this.dialogController = dialogController;
        this.userRepository = userRepository;*/


    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        setText(item);

        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            if (tableCol.getText().equals("Индивид. план")
                    || tableCol.getText().equals("Аутсорс")) {
                setStyle("-fx-alignment: CENTER;");
            }
        } /*else if (prevNode.equals("Табель")) {
            index = getTableRow().getIndex();
           TableColumnController tableColumnController = dataView.getItems().get(index);*/
           /* String dh = tableColumnController.getНО();
            String l = tableColumnController.getВ();
            String pm = tableColumnController.getМП();
            boolean hasConfirmTimeSheetLE = ContextController.authorities.containsKey("confirmTimeSheetLE") && ContextController.authorities.get("confirmTimeSheetLE") == 1;
            boolean hasConfirmTimeSheetDH = ContextController.authorities.containsKey("confirmTimeSheetDH") && ContextController.authorities.get("confirmTimeSheetDH") == 1;
            boolean hasConfirmTimeSheetPM = ContextController.authorities.containsKey("confirmTimeSheetPM") && ContextController.authorities.get("confirmTimeSheetPM") == 1;
            boolean hasConfirmSuperUser = ContextController.authorities.containsKey("confirmTimeSheetSuper_user") && ContextController.authorities.get("confirmTimeSheetSuper_user") == 1;
            boolean isAUP = ContextController.role.equalsIgnoreCase("АУП");

            if ((hasConfirmTimeSheetLE || (hasConfirmTimeSheetDH && l.equals("Нет")) || (hasConfirmTimeSheetPM || isAUP)) && l.equals("Нет")) {
                if (tableCol.getText().equals("В")) {
                    setDisable(false);
                }
            } else if ((hasConfirmTimeSheetDH || hasConfirmTimeSheetPM || isAUP) && l.equals("Да") && dh.equals("Нет")) {
                if (tableCol.getText().equals("В") || tableCol.getText().equals("НО")) {
                    setDisable(false);
                }
            } else if ((hasConfirmTimeSheetPM || isAUP) && l.equals("Да") && dh.equals("Да") && pm.equals("Да")) {
                if (tableCol.getText().equals("МП") || tableCol.getText().equals("НО")) {
                    setDisable(false);
                }
            } else if (hasConfirmSuperUser && l.equals("Да") && dh.equals("Да")) {
                if (tableCol.getText().equals("В")) {
                    setDisable(false);
                }
                if (tableCol.getText().equals("МП")) {
                    setDisable(pm.equals("Нет"));
                }
                if (tableCol.getText().equals("НО")) {
                    setDisable(false);
                }
            } else if (hasConfirmSuperUser && l.equals("Нет")) {
                if (tableCol.getText().equals("В")) {
                    setDisable(false);
                }
            }*/

       //     pressedProperty().addListener(observable -> {

       //     });
     //   }


    }



    @Override
    public void startEdit() {
        super.startEdit();
        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
            index = getTableRow().getIndex();

        }
        checkBox.setOnAction(event -> {
            Map<String, String> rowColumns;
            if (!changesMap.containsKey(index)) {
                rowColumns = new HashMap<>();
                changesMap.put(index, rowColumns);
            } else {
                rowColumns = changesMap.get(index);
            }
            rowColumns.put(tableCol.getText().replace("\n", ""), getValue(checkBox.isSelected()));
            System.out.println("changesMap: " + changesMap);
            ArrayList<String> removeList = new ArrayList<>();
            for (Map.Entry<String, String> column :
                    rowColumns.entrySet()) {
                boolean contains = false;
                if (column.getKey().equals("Индивид. план")) {
                    System.out.println("getTableRow().getItem().toString(): " + getTableRow().getItem().toString());
                    System.out.println("column.getValue(): " + column.getValue());
                    contains = getTableRow().getItem().toString().contains("has_ind_plan='" + column.getValue() + "'") || (column.getValue().equals("f") && getTableRow().getItem().toString().contains("has_ind_plan='null'"));
                }
                if (contains) {
                    System.out.println("remove has_ind_plan");
                    removeList.add("Индивид. план");
                    continue;
                }
                if (column.getKey().equals("Аутсорс")) {
                    contains = getTableRow().getItem().toString().contains("task_out='" + column.getValue() + "'") || (column.getValue().equals("f") && getTableRow().getItem().toString().contains("task_out='null'"));
                }
                if (contains) {
                    System.out.println("remove task_out");
                    removeList.add("Аутсорс");
                    continue;
                }

            }
            System.out.println(removeList);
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

        });
        if (firstEdit) {
            checkBox.setSelected(getBoolean(getText()));
            firstEdit = false;
        }

        setGraphic(checkBox);
        setText(null);
    }

    private String getValue(boolean isSelected) {
        if (isSelected) {
            return "t";
        } else {
            return "f";
        }
    }

    private boolean getBoolean(String isSelected) {
        if (isSelected != null && isSelected.equals("t")) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setGraphic(null);
        setText(getValue(checkBox.isSelected()));
        setItem(getValue(checkBox.isSelected()));
        // comboBox.setValue(String.valueOf(getItem()));
      /*  setGraphic(comboBox);
        setText(null);*/

    }
}
