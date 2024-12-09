package motyrev.controllers;

/**
 * todo Document type TableColumnController
 */
public class ControlController {


    private String type = "";

    public ControlController(String prevNode, String columnName) {

        defineColumnType(prevNode, columnName);

    }

    public ControlController() {

    }

    public String defineColumnType(String prevNode, String columnName) {
        if (prevNode.equals("Мои задачи") || prevNode.equals("В работе") || prevNode.equals("Выполнено") || prevNode.equals("Проверено") ||
                prevNode.equals("Утверждено") || prevNode.equals("В ожидании")) {
            switch (columnName) {
                case "Статус":
                case "Ед. изм. задачи":
                    type = "ComboBox";
                    break;
                case "Индивид. план":
                case "Аутсорс":
                    type = "CheckBox";
                    break;
                case "Номер задачи":
                case "Наименование задачи":
                case "Тр-ть план. внешн.":
                case "Тр-ть план. внутр.":
                case "Ед. факт":
                case "Ед. план":
                    type = "TextField";
                    break;
                case "Дата получения":
                    type = "DatePicker";
                    break;
                default:
                    type = "";
            }
        }
 /*       if (prevNode.equals("Табель")) {
            System.out.println("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF");
            switch (columnName) {
                case "В":
                case "МП":
                case "НО":
                    type = "ComboBox";
                    break;
                default:
                    type = "";
            }

        }*/
        System.out.println("type");
        System.out.println(columnName);
        System.out.println(type);
        return type;
    }
}
