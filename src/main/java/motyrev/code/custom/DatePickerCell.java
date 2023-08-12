package motyrev.code.custom;

import javafx.collections.FXCollections;
import javafx.scene.control.*;
import motyrev.controllers.TableColumnController;
import motyrev.domain.StatusEntity;
import motyrev.domain.TaskEntity;
import motyrev.repo.StatusRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DatePickerCell extends TableCell<TableColumnController, String> {


    private final DatePicker datePicker = new DatePicker();
    private final TreeView<String> treeView;

    TableColumn<TableColumnController, String> tableCol;
    int index;
    String prevNode;
    Map<Integer, Map<String, String>> changesMap;
    Button btnChangesApply;
    Button btnChangesCancel;

    public DatePickerCell(TreeView<String> treeView, Button btnChangesApply, Button btnChangesCancel, Map<Integer, Map<String, String>> changes, TableColumn<TableColumnController, String> tableCol, String prevNode) {
        changesMap = changes;
        this.tableCol = tableCol;
        this.prevNode = prevNode;
        this.treeView = treeView;
        this.btnChangesApply = btnChangesApply;
        this.btnChangesCancel = btnChangesCancel;


    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        setText(item);
        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            if (tableCol.getText().equals("Дата получения")) {
                setPrefWidth(120);
            } else {
                setStyle("-fx-alignment: CENTER;");
            }
        }

    }

    @Override
    public void startEdit() {
        super.startEdit();
        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
            index = getTableRow().getIndex();

        }
        datePicker.setOnAction(event -> {
            Map<String, String> rowColumns;
            if (!changesMap.containsKey(index)) {
                rowColumns = new HashMap<>();
                changesMap.put(index, rowColumns);
            } else {
                rowColumns = changesMap.get(index);
            }
            rowColumns.put(tableCol.getText(), String.valueOf(datePicker.getValue()));
            System.out.println("changesMap: " + changesMap);
            boolean contains = false;
            for (Map.Entry<String, String> column :
                    rowColumns.entrySet()) {
                if (column.getKey().equals("Дата получения")) {
                    contains = getTableRow().getItem().toString().contains("task_income_date='" + column.getValue() + "'");
                }
            }
            if (contains) {
                System.out.println("remove date");
                rowColumns.remove("Дата получения");
            }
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
        if (datePicker.getValue() == null) {
            datePicker.setValue(LocalDate.parse(getText()));
        }
        setGraphic(datePicker);
        setText(null);
    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setGraphic(null);
        setText(String.valueOf(datePicker.getValue()));
        setItem(String.valueOf(datePicker.getValue()));
        // comboBox.setValue(String.valueOf(getItem()));
      /*  setGraphic(comboBox);
        setText(null);*/

    }
}
