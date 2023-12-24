package motyrev.code.custom;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import motyrev.controllers.TableColumnController;
import motyrev.domain.StatusEntity;
import motyrev.repo.StatusRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class TextFieldCell extends TableCell<TableColumnController, String> {


    private final TextField textField = new TextField();
    private final TreeView<String> treeView;

    TableColumn<TableColumnController, String> tableCol;
    int index;
    String prevNode;
    Map<Integer, Map<String, String>> changesMap;
    Button btnChangesApply;
    Button btnChangesCancel;

    public TextFieldCell(TreeView<String> treeView, Button btnChangesApply, Button btnChangesCancel,
                         Map<Integer, Map<String, String>> changes, TableColumn<TableColumnController,
            String> tableCol, String prevNode) {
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
            if (tableCol.getText().equals("Статус")) {
                setPrefWidth(120);
            } else {
                setStyle("-fx-alignment: LEFT;");
            }
        }

    }

    @Override
    public void startEdit() {
        super.startEdit();
        if (getTableRow() != null && getTableRow().getIndex() >= 0) {
            index = getTableRow().getIndex();

        }
        textField.textProperty().addListener(event -> {
            Map<String, String> rowColumns;
            if (!changesMap.containsKey(index)) {
                rowColumns = new HashMap<>();
                changesMap.put(index, rowColumns);
            } else {
                rowColumns = changesMap.get(index);
            }
            rowColumns.put(tableCol.getText(), textField.getText());
            System.out.println("changesMap: " + changesMap);
            ArrayList<String> removeList = new ArrayList<>();
            for (Map.Entry<String, String> column :
                    rowColumns.entrySet()) {
                boolean contains = false;
                if (column.getKey().equals("Номер задачи")) {
                    contains = getTableRow().getItem().toString().contains("task_number='" + column.getValue() + "'");
                }
                if (contains) {
                    System.out.println("remove task_number");
                    removeList.add("Номер задачи");
                    continue;
                }
                if (column.getKey().equals("Наименование задачи")) {
                    contains = getTableRow().getItem().toString().contains("task_name='" + column.getValue() + "'");
                }
                if (contains) {
                    System.out.println("remove task_name");
                    removeList.add("Наименование задачи");
                    continue;
                }
                if (column.getKey().equals("Тр-ть план. внешн.")) {
                    contains = getTableRow().getItem().toString().contains("task_tz_intensity='" + column.getValue() + "'");
                }
                if (contains) {
                    System.out.println("remove task_tz_intensity");
                    removeList.add("Тр-ть план. внешн.");
                    continue;
                }
                if (column.getKey().equals("Тр-ть план. внутр.")) {
                    contains = getTableRow().getItem().toString().contains("task_pa_intensity='" + column.getValue() + "'");
                }
                if (contains) {
                    System.out.println("remove task_pa_intensity");
                    removeList.add("Тр-ть план. внутр.");
                    continue;
                }
                if (column.getKey().equals("Ед. факт")) {
                    contains = getTableRow().getItem().toString().contains("task_unit_fact='" + column.getValue() + "'");
                }
                if (contains) {
                    System.out.println("remove task_unit_fact");
                    removeList.add("Ед. факт");
                    continue;
                }
                if (column.getKey().equals("Ед. план")) {
                    contains = getTableRow().getItem().toString().contains("task_unit_plan='" + column.getValue() + "'");
                }
                if (contains) {
                    System.out.println("remove task_unit_plan");
                    removeList.add("Ед. план");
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

        });
        if (textField.getText().equals("")) {
            textField.setText(getText());
        }

        setGraphic(textField);
        textField.setAlignment(Pos.CENTER_LEFT);
        if (tableCol.getText().equals("Тр-ть план. внешн.") || tableCol.getText().equals("Тр-ть план. внутр.") ||
                tableCol.getText().equals("Ед. факт") || tableCol.getText().equals("Ед. план")) {

            textField.textProperty().addListener((ov, oldValue, newValue) -> {
                if (!newValue.matches("^\\d*\\.?\\d*$")) {
                    textField.setText(newValue.replaceAll("[^\\d.?]", ""));
                }

            });
        }
        setText(null);

    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setGraphic(null);
        setText(textField.getText());
        setItem(textField.getText());
        // comboBox.setValue(String.valueOf(getItem()));
      /*  setGraphic(comboBox);
        setText(null);*/

    }
}
