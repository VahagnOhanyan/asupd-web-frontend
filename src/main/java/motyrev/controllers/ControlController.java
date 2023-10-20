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
              /*  case "МП":
                case "НО":
                case "В":*/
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
        return type;
    }
}
