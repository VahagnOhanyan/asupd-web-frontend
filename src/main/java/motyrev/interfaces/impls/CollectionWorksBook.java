package motyrev.interfaces.impls;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensity;
import motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTask;
import motyrev.code.dto.resource_report.workbook.CollectionWorkBookUserTaskDto;
import motyrev.code.dto.resource_report.workbook.sum.SumByUserTaskStagePeriodDto;
import motyrev.controllers.ContextController;
import motyrev.domain.*;
import motyrev.repo.*;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import motyrev.code.DBconnection;
import motyrev.interfaces.WorksBook;
import motyrev.objects.Works;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static motyrev.controllers.ContextController.*;


@Slf4j
@RequiredArgsConstructor
@Component
public class CollectionWorksBook implements WorksBook, Serializable {
    private final CollectionWorkBookSumIntensitySuperRepository collectionWorkBookSumIntensitySuperRepository;
    private final CollectionWorkBookTaskSuperRepository collectionWorkBookTaskSuperRepository;
    private final CollectionWorkBookUserTaskRepository collectionWorkBookUserTaskRepository;
    private final SumByUserTaskStagePeriodRepository sumByUserTaskStagePeriodRepository;
    private final CollectionWorkBookTaskLRepository collectionWorkBookTaskLRepository;
    private final CollectionWorkBookTaskUserRepository collectionWorkBookTaskUserRepository;
    private final CollectionWorkBookSumIntensityLRepository collectionWorkBookSumIntensityLRepository;
    private final CollectionWorkBookSumIntensityUserRepository collectionWorkBookSumIntensityUserRepository;
    private String id;
    private String user_id;
    private String year;
    private String month;
    private String num;

    private String userFullName;
    private String plan_intensity;
    private String plan_intensity_out;

    private String customer;
    private String contract;
    private String request;
    private String techAct;
    private String designation;
    private String workName;
    private String intensity;
    private String overtime;
    private String sum_intensity;
    private String workStartDate;
    private String workEndDatePA;
    private String workEndDate;
    private String stage;
    private String note;
    private String project;
    private String incomingDate;
    private String sheet_id;
    private String status_id;
    private String pa_intensity;
    private String tz_intensity;
    private String uom;
    private String uom_plan;
    private String uom_fact;
    private String stage_recieve;
    private String stage_execute;
    private String stage_escort;
    private String stage_check;
    private String stage_approve;
    private String outsource;

    @Getter
    private ObservableList<Works> workslist = FXCollections.observableArrayList();
    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
    SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy'_'HH-mm-ss");

    private PrintWriter writer;

    private final DBconnection dBconnection;
    private final TaskRepository taskRepository;
    private final StageRepository stageRepository;
    private final StageDailyRepository stageDailyRepository;
    private final DailyWorkRepository dailyWorkRepository;
    private final StageTypeRepository stageTypeRepository;
    private final UserRepository userRepository;
    private final TaskPlanRepository taskPlanRepository;
    private final TechActRepository techActRepository;
    private final ContractRepository contractRepository;
    private ResultSet rs;


    //deprecated since 07.04.2018 in order to import modifying
    public void sheetParsingCollection(File file) {
        try {
            writer = new PrintWriter(file.getAbsolutePath() + sdf2.format(new Date()) + "_" + "parsing.log", String.valueOf(StandardCharsets.UTF_8));
            writer.println("[" + new Date(System.currentTimeMillis()) + "] файл " + file.getName() + ". Инициализация чтения.");
            FileInputStream fis = new FileInputStream(file);
            /*XSSFWorkbook wb = new XSSFWorkbook(fis);
            XSSFSheet sheet = wb.getSheetAt(2);
            Iterator< Row > it = sheet.iterator();*/
            HSSFWorkbook wb = new HSSFWorkbook(fis);
            HSSFSheet sheet = wb.getSheetAt(0);
            Iterator<Row> it = sheet.iterator();
            writer.println("[" + new Date(System.currentTimeMillis()) + "] файл " + file.getName() + ". Чтение начато успешно.");
            while (it.hasNext()) {
                HSSFRow row = (HSSFRow) it.next();
                if (row.getRowNum() > 2) {
                        /*Iterator <Cell> cellIterator = row.cellIterator();
                        while (cellIterator.hasNext()) {
                            XSSFCell cell = (XSSFCell) cellIterator.next();

                        }*/
                    writer.println("[" + new Date(System.currentTimeMillis()) + "] строка " + row.getRowNum() + " файла " + file.getName() + ". Начато чтение.");
                    customer = getCellStringValue(row.getCell(2));
                    contract = getCellStringValue(row.getCell(3));
                    request = getCellStringValue(row.getCell(4));
                    designation = getCellStringValue(row.getCell(5));
                    workName = getCellStringValue(row.getCell(6));
                    intensity = getCellStringValue(row.getCell(7));
                    overtime = getCellStringValue(row.getCell(8));
                    if (Objects.equals(overtime, "") || Objects.equals(overtime, "N") || Objects.equals(overtime, "N/A")) {
                        overtime = "0";
                    }
                    sum_intensity = getCellStringValue(row.getCell(9));
                    workStartDate = getCellStringValue(row.getCell(10));
                    workEndDatePA = getCellStringValue(row.getCell(11));
                    workEndDate = getCellStringValue(row.getCell(12));
                    stage = getCellStringValue(row.getCell(13));
                    if (designation.isEmpty() || designation.length() < 4) {
                        if (Objects.equals(stage, "") && customer.isEmpty() && contract.isEmpty() && request.isEmpty()) {
                            writer.println("[" + new Date(System.currentTimeMillis()) + "] ОШИБКА: отсутствуют данные, строка считана не будет");
                            continue;
                        } else {
                            designation = "ОШИБКА";
                        }
                    }
                    if (intensity.isEmpty() || intensity.equals("N") || intensity.equals("N/A")) {
                        intensity = "0";
                    }
                    note = getCellStringValue(row.getCell(14));

                    workslist.add(new Works(customer, contract, request, designation, workName, intensity, overtime, sum_intensity, workStartDate, workEndDatePA, workEndDate, stage, note));
                    writer.println("[" + new Date(System.currentTimeMillis()) + "] чтение строки " + row.getRowNum() + " файла " + file.getName() + " завершено");


                }
            }
            writer.println("[" + new Date(System.currentTimeMillis()) + "] Чтение файла " + file.getName() + " завершено");
            fis.close();
            wb.close();
            writer.close();

        } catch (FileNotFoundException e) {
            log.error(e.getMessage());
        /*    infoAlert.setTitle("Файл не найден");
            infoAlert.setHeaderText(null);
            infoAlert.setContentText("В директории с программой не найден excel файл с показаниями, попробуйте указать путь к файлу или заполнить показания вручную");
            infoAlert.showAndWait();*/
        } catch (IOException | NullPointerException e) {
            log.error(e.getMessage());
        }
    }

    public void dictDataParsingCollection(File file) {
        try {
            FileInputStream fis = new FileInputStream(file);

            HSSFWorkbook wb = new HSSFWorkbook(fis);
//            HSSFSheet sheet = wb.getSheetAt(0);
//            Iterator< Row > it = sheet.iterator();
            Iterator<Sheet> sht = wb.iterator();

            while (sht.hasNext()) {
                for (Row cells : sht.next()) {
                    HSSFRow row = (HSSFRow) cells;
                    if (row.getRowNum() > 2) {
                        customer = getCellStringValue(row.getCell(1));
                        contract = getCellStringValue(row.getCell(2));
                        project = getCellStringValue(row.getCell(3));
                        request = getCellStringValue(row.getCell(4));
                        incomingDate = getCellStringValue(row.getCell(6));
                        designation = Objects.requireNonNull(getCellStringValue(row.getCell(7))).replace("Т", "T");

                        if (customer.isEmpty() & contract.isEmpty() & designation.isEmpty()) {
                            continue;
                        }

                        workName = getCellStringValue(row.getCell(8));
                        outsource = Objects.requireNonNull(getCellStringValue(row.getCell(10))).replace(" ", "");

                        if (outsource.equalsIgnoreCase("ереван") || outsource.equalsIgnoreCase("рига")) {
                            outsource = "true";
                        } else {
                            outsource = "false";
                        }

                        pa_intensity = getCellStringValue(row.getCell(14));

                        if (incomingDate.equalsIgnoreCase("N/A") || incomingDate.isEmpty()) {
                            incomingDate = "";
                        }
                        if (Objects.equals(pa_intensity, "") || Objects.equals(pa_intensity, "N") || Objects.equals(pa_intensity, "N/A")) {
                            pa_intensity = "0";
                        }
                        tz_intensity = getCellStringValue(row.getCell(15));
                        if (Objects.equals(tz_intensity, "") || Objects.requireNonNull(tz_intensity).equals("N") || tz_intensity.equals("N/A")) {
                            tz_intensity = "0";
                        }

                        status_id = Objects.requireNonNull(getCellStringValue(row.getCell(23))).toLowerCase();

                        if (status_id.isEmpty()) {
                            status_id = "в работе";
                        }

                        workslist.add(new Works(customer, contract, project, request, incomingDate, designation, workName, pa_intensity, tz_intensity, status_id, outsource));


                    }
                }
            }
            fis.close();
            wb.close();

        } catch (FileNotFoundException e) {
            log.error(e.getMessage());
            /*    infoAlert.setTitle("Файл не найден");
                infoAlert.setHeaderText(null);
                infoAlert.setContentText("В директории с программой не найден excel файл с показаниями, попробуйте указать путь к файлу или заполнить показания вручную");
                infoAlert.showAndWait();*/
            return;
        } catch (IOException | NullPointerException e) {
            log.error(e.getMessage());
        }
    }

    public void fillCollectionDB() throws SQLException {
        dBconnection.openDB();
        dBconnection.query("SELECT * FROM public.parsing_sheet WHERE status_id != " +
                "(SELECT s.status_id FROM public.status s " +
                "join public.status_type st on st.status_type_id = s.status_type " +
                "WHERE s.status_name = 'declined' AND st.status_type_name = 'incoming_works') " +
                "AND status_id != " +
                "(SELECT s.status_id FROM public.status s " +
                "join public.status_type st on st.status_type_id = s.status_type " +
                "WHERE s.status_name = 'approved' AND st.status_type_name = 'incoming_works')");
        while (dBconnection.getRs().next()) {
            id = dBconnection.getRs().getString(1);
            user_id = dBconnection.getRs().getString(2);
            year = dBconnection.getRs().getString(3);
            month = dBconnection.getRs().getString(4);
            designation = dBconnection.getRs().getString(5);
            stage = dBconnection.getRs().getString(6);
            sheet_id = dBconnection.getRs().getString(18);
            status_id = dBconnection.getRs().getString(17);

            workslist.add(new Works(id, user_id, year, month, designation, stage, sheet_id, status_id));
        }
        dBconnection.queryClose();
        dBconnection.closeDB();
    }

    public void fillActivityReportCollectionDB(LocalDate start, LocalDate end, String sortBy) throws SQLException {
        workslist.clear();
        List<CollectionWorkBookUserTaskDto> collection = collectionWorkBookUserTaskRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end, ContextController.who_id, start, end).stream().distinct().collect(Collectors.toList());
        if (sortBy.equals("task_number")) {
            collection = collection.stream()
                    .sorted(Comparator.comparing(CollectionWorkBookUserTaskDto::getTaskNumber))
                    .collect(Collectors.toList());
        } else if (sortBy.equals("user_fullname")) {
            collection = collection.stream()
                    .sorted(Comparator.comparing(CollectionWorkBookUserTaskDto::getUserFullname))
                    .collect(Collectors.toList());
        }

        int number = 0;
        // Caches to avoid duplicate lookups
        Map<String, TaskEntity> taskCache = new HashMap<>();
        Map<String, UserEntity> userCache = new HashMap<>();
        // Composite key: taskId + ":" + userId
        Map<String, TaskPlanEntity> taskPlanCache = new HashMap<>();
        Collection<String> stageTypes = Arrays.asList("ПА", "КЭМ", "Расчет", "Оформление");
        // assuming number starts at 0
        for (CollectionWorkBookUserTaskDto c : collection) {

            number++;
            String num = String.valueOf(number);
            String userId = String.valueOf(c.getUserIdNumber());
            String userFullName = c.getUserFullname();
            System.out.println("userFullName: " + userFullName);
            String customer = c.getCustomerName();
            String request = c.getRequestNumber();
            String designation = c.getTaskNumber();
            String paIntensity = String.valueOf(c.getTaskPaIntensity());
            String tzIntensity = String.valueOf(c.getTaskTzIntensity());

            // Default plan/intensity values
            String planIntensity = "0.0";
            String planIntensityOut = "0.0";
            String intensity = "0.0";
            // Retrieve TaskEntity (with caching)
            TaskEntity taskEntity = taskCache.computeIfAbsent(designation, key ->
                    taskRepository.findByTaskNumber(key).orElse(null)
            );
            // Retrieve UserEntity (with caching)
            UserEntity userEntity = userCache.computeIfAbsent(userId, key ->
                    userRepository.findByUserIdNumber(key).orElse(null)
            );
            // If both task and user exist, try to fetch TaskPlanEntity using a composite key.
            if (taskEntity != null && userEntity != null) {
                String planKey = taskEntity.getTaskId() + ":" + userEntity.getUserId();
                TaskPlanEntity taskPlanEntity = taskPlanCache.computeIfAbsent(planKey, key ->
                        taskPlanRepository.findByTaskIdAndUserId(taskEntity, userEntity).orElse(null)
                );
                if (taskPlanEntity != null) {
                    planIntensity = String.valueOf(taskPlanEntity.getPlanIntensity());
                    planIntensityOut = String.valueOf(taskPlanEntity.getPlanIntensityOut());
                    intensity = String.valueOf(taskPlanEntity.getFactIntensity());
                }
            }
            // Use handleNull to set default values when needed
            String uom = handleNull(c.getTaskUomName(), "N/A");
            String uomPlan = handleNull(String.valueOf(c.getTaskUnitPlan()), "0.0");
            String uomFact = handleNull(String.valueOf(c.getTaskUnitFact()), "0.0");
            String statusId = c.getStatusName();
            String outsource = String.valueOf(c.getTaskOut());
            String project = c.getProjectName();
            String contract = c.getContractNumber();
            // Get stage sums using the prepared statements.
            String stageReceive = getStageSum(designation, userFullName, Collections.singleton("Подготовка"), start, end);
            String stageExecute = getStageSum(designation, userFullName, stageTypes, start, end);
            String stageEscort = getStageSum(designation, userFullName, Collections.singleton("Сопровождение"), start, end);
            String stageCheck = getStageSum(designation, userFullName, Collections.singleton("Проверка"), start, end);
            String stageApprove = getStageSum(designation, userFullName, Collections.singleton("Утверждение"), start, end);
            // Create and add a new Works object to the works list
            workslist.add(new Works(num, userId, userFullName, customer, contract, request, designation,
                    paIntensity, tzIntensity, planIntensity, planIntensityOut, intensity, uom, uomPlan, uomFact,
                    stageReceive, stageExecute, stageEscort, stageCheck, stageApprove, statusId, outsource, project));
        }

    }


    public void fillPeriodReportCollectionDB(String contractNumber, LocalDate start, LocalDate end) throws SQLException {
        workslist.clear();
        int number = 1;
        List<CollectionWorkBookTask> collection;
        System.out.println("collectionWorkBookTaskSuperRepository");
        if (isSuperUser || isAdmin || isAUP || isManager) {
            collection = collectionWorkBookTaskSuperRepository.findDistinctByContractNumberAndDailyWorkDateBetween(contractNumber, start, end).stream().distinct().collect(Collectors.toList());
        } else if (isLeadSpecialist || isDepartmentHead) {
            collection = collectionWorkBookTaskLRepository.findDistinctByContractNumberAndUserIdAndDailyWorkDateBetweenOrContractNumberAndUsUserIdAndDailyWorkDateBetween(contractNumber, who_id, start, end, contractNumber, who_id, start, end).stream().distinct().collect(Collectors.toList());
        } else {
            collection = collectionWorkBookTaskUserRepository.findDistinctByContractNumberAndUserFullnameAndDailyWorkDateBetween(contractNumber, who, start, end).stream().distinct().collect(Collectors.toList());

        }

        for (CollectionWorkBookTask c : collection) {
            // Increment the row number
            num = String.valueOf(number);
            number++;

            // Retrieve base fields from the current record
            customer = c.getCustomerName();
            contract = c.getContractNumber();
            request = c.getRequestNumber();
            designation = c.getTaskNumber();
            pa_intensity = String.valueOf(c.getTaskPaIntensity());
            tz_intensity = String.valueOf(c.getTaskTzIntensity());
            techAct = c.getTechActNumber();
            // Use handleNull() to set defaults if values are null
            String uom = handleNull(c.getTaskUomName(), "N/A");
            String uom_plan = handleNull(String.valueOf(c.getTaskUnitPlan()), "0.0");
            String uom_fact = handleNull(String.valueOf(c.getTaskUnitFact()), "0.0");

            // Retrieve stage intensities for various stage types, if allowed
            String stage_recieve = "0", stage_execute = "0", stage_escort = "0", stage_check = "0", stage_approve = "0";
            stage_recieve = getStageIntensity(designation, Collections.singleton("Подготовка"), start, end);
            // Create a collection for multiple stage types using Arrays.asList
            Collection<String> stageTypes = Arrays.asList("ПА", "КЭМ", "Расчет", "Оформление");
            stage_execute = getStageIntensity(designation, stageTypes, start, end);
            stage_escort = getStageIntensity(designation, Collections.singleton("Сопровождение"), start, end);
            stage_check = getStageIntensity(designation, Collections.singleton("Проверка"), start, end);
            stage_approve = getStageIntensity(designation, Collections.singleton("Утверждение"), start, end);
            status_id = c.getStatusName();
            outsource = String.valueOf(c.getTaskOut());
            project = c.getProjectName();

            // Add a new Works object to the list
            workslist.add(new Works(num, customer, contract, request, techAct, designation, pa_intensity, tz_intensity,
                    uom, uom_plan, uom_fact, stage_recieve, stage_execute, stage_escort, stage_check, stage_approve,
                    status_id, outsource, project));
        }


    }

    private String getCellStringValue(HSSFCell cell) {
        String cellValue = "";
        try {
            if (!(cell == null)) {
                switch (cell.getCellType()) {
                    case NUMERIC:
                        if (DateUtil.isCellDateFormatted(cell)) {
                            cellValue = sdf.format(cell.getDateCellValue());
                        } else {
                            cellValue = "" + (int) cell.getNumericCellValue();
                        }
                        break;
                    case STRING:
                        cellValue = cell.getStringCellValue();
                        break;
                    case BLANK:
                        cellValue = "";
                        break;
                    case FORMULA:
                        cellValue = "" + (int) cell.getNumericCellValue();
                        break;
                }
            }
            return cellValue;
        } catch (NullPointerException e) {
            log.error(e.getMessage());
            return null;
        }
    }


    @Override
    public void add(Works work) {
        workslist.add(work);
    }

    @Override
    public void delete(Works work) {
        workslist.remove(work);
    }

    public void clear() {
        workslist.clear();
    }

    /**
     * Executes a SQL query to retrieve the sum for a specific stage type.
     */
    private String getStageSum(String taskNumber, String userFullName, Collection<String> stageTypes, LocalDate start, LocalDate end) {
        List<SumByUserTaskStagePeriodDto> sum = sumByUserTaskStagePeriodRepository.findDistinctByUserFullnameAndTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(userFullName, taskNumber, stageTypes, start, end);
        return String.valueOf(sum.stream().map(SumByUserTaskStagePeriodDto::getSum).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /**
     * Handles null values by returning a default replacement.
     */
    private String handleNull(String value, String defaultValue) {
        return (value == null || value.trim().isEmpty()) ? defaultValue : value;
    }

    // Checks if the current role is one of the allowed roles.
    private boolean isUserInAllowedRoles(String role) {
        return role.equalsIgnoreCase("Super_user") ||
                role.equalsIgnoreCase("Admin") ||
                role.equalsIgnoreCase("АУП") ||
                role.equalsIgnoreCase("Менеджер проекта");
    }


    // Queries the repository for the total intensity and returns it as a String,
    // or "0" if no record is found.
    private String getStageIntensity(String taskNumber, Collection<String> stageTypes, LocalDate start, LocalDate end) {
        System.out.println("getStageIntensity");
        List<CollectionWorkBookSumIntensity> optIntensity = new ArrayList<>();
        if (isSuperUser || isAdmin || isAUP || isManager) {
            optIntensity =
                    collectionWorkBookSumIntensitySuperRepository
                            .findDistinctByTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(taskNumber, stageTypes, start, end);
            return String.valueOf(optIntensity.stream().map(CollectionWorkBookSumIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else if (isLeadSpecialist || isDepartmentHead) {
            optIntensity =
                    collectionWorkBookSumIntensityLRepository.findDistinctByTaskNumberAndStageTypeNameInAndUserIdAndDailyWorkDateBetweenOrTaskNumberAndStageTypeNameInAndUsUserIdAndDailyWorkDateBetween(taskNumber, stageTypes, ContextController.who_id, start, end, taskNumber, stageTypes, ContextController.who_id, start, end);
            return String.valueOf(optIntensity.stream().map(CollectionWorkBookSumIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            optIntensity =
                    collectionWorkBookSumIntensityUserRepository.findDistinctByTaskNumberAndStageTypeNameInAndUserFullnameAndDailyWorkDateBetween(taskNumber, stageTypes, ContextController.who, start, end);
            return String.valueOf(optIntensity.stream().map(CollectionWorkBookSumIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        }


    }

}
