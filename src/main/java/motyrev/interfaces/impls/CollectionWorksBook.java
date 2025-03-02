package motyrev.interfaces.impls;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.code.dto.resource_report.workbook.CollectionWorkBookUserTaskDto;
import motyrev.code.dto.resource_report.workbook.sum.CollectionWorkBookSumIntensity;
import motyrev.code.dto.resource_report.workbook.sum.SumByUserTaskStagePeriodDto;
import motyrev.code.dto.resource_report.workbook.task.CollectionWorkBookTask;
import motyrev.controllers.ContextController;
import motyrev.domain.*;
import motyrev.domain.mview.TaskIntensity;
import motyrev.interfaces.WorksBook;
import motyrev.objects.Works;
import motyrev.repo.*;
import motyrev.repo.mview.*;
import motyrev.repo.view.*;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static motyrev.controllers.CommonController.handleNull;
import static motyrev.controllers.CommonController.handleNullStr;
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
    private final TaskIntensityRepository taskIntensityRepository;
    private final CollectionWorkBookUserTasksLatestRepository collectionWorkBookUserTasksLatestRepository;
    private final CollectionWorkBookSumIntensityLatestUserRepository collectionWorkBookSumIntensityLatestUserRepository;
    private final CollectionWorkBookSumIntensityLatestLRepository collectionWorkBookSumIntensityLatestLRepository;
    private final CollectionWorkBookSumIntensityLatestSuperRepository collectionWorkBookSumIntensityLatestSuperRepository;
    private final SumByUserTaskStagePeriodLatestRepository sumByUserTaskStagePeriodLatestRepository;
    private final CollectionWorkBookTaskLatestSuperRepository collectionWorkBookTaskLatestSuperRepository;
    private final CollectionWorkBookTaskLatestLRepository collectionWorkBookTaskLatestLRepository;
    private final CollectionWorkBookTaskLatestUserRepository collectionWorkBookTaskLatestUserRepository;
    private final TaskIntensityLatestRepository taskIntensityLatestRepository;

    private String customer;
    private String contract;
    private String request;
    private String designation;
    private String workName;
    private String stage;
    private String project;
    private String status_id;
    private String pa_intensity;
    private String tz_intensity;
    private String outsource;

    @Getter
    private final ObservableList<Works> workslist = FXCollections.observableArrayList();
    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
    SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy'_'HH-mm-ss");

    private final DBconnection dBconnection;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskPlanRepository taskPlanRepository;


    //deprecated since 07.04.2018 in order to import modifying
    public void sheetParsingCollection(File file) {
        try {
            PrintWriter writer = new PrintWriter(file.getAbsolutePath() + sdf2.format(new Date()) + "_" + "parsing.log", String.valueOf(StandardCharsets.UTF_8));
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
                    String intensity = getCellStringValue(row.getCell(7));
                    String overtime = getCellStringValue(row.getCell(8));
                    if (Objects.equals(overtime, "") || Objects.equals(overtime, "N") || Objects.equals(overtime, "N/A")) {
                        overtime = "0";
                    }
                    String sum_intensity = getCellStringValue(row.getCell(9));
                    String workStartDate = getCellStringValue(row.getCell(10));
                    String workEndDatePA = getCellStringValue(row.getCell(11));
                    String workEndDate = getCellStringValue(row.getCell(12));
                    stage = getCellStringValue(row.getCell(13));
                    if (designation.isEmpty() || designation.length() < 4) {
                        if (Objects.equals(stage, "") && customer.isEmpty() && contract.isEmpty() && request.isEmpty()) {
                            writer.println("[" + new Date(System.currentTimeMillis()) + "] ОШИБКА: отсутствуют данные, строка считана не будет");
                            continue;
                        } else {
                            designation = "ОШИБКА";
                        }
                    }
                    if (Objects.requireNonNull(intensity).isEmpty() || intensity.equals("N") || intensity.equals("N/A")) {
                        intensity = "0";
                    }
                    String note = getCellStringValue(row.getCell(14));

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
                        String incomingDate = getCellStringValue(row.getCell(6));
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

                        if (Objects.requireNonNull(incomingDate).equalsIgnoreCase("N/A") || incomingDate.isEmpty()) {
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
            //return;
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
            String id = dBconnection.getRs().getString(1);
            String user_id = dBconnection.getRs().getString(2);
            String year = dBconnection.getRs().getString(3);
            String month = dBconnection.getRs().getString(4);
            designation = dBconnection.getRs().getString(5);
            stage = dBconnection.getRs().getString(6);
            String sheet_id = dBconnection.getRs().getString(18);
            status_id = dBconnection.getRs().getString(17);

            workslist.add(new Works(id, user_id, year, month, designation, stage, sheet_id, status_id));
        }
        dBconnection.queryClose();
        dBconnection.closeDB();
    }

    public void fillActivityReportCollectionDB(Set<String> taskList, LocalDate start, LocalDate end, LocalDate viewStart, String sortBy) throws SQLException {
        workslist.clear();
        System.out.println("fillActivityReportCollectionDB");
        List<CollectionWorkBookUserTaskDto> collection = new ArrayList<>();
        if (sortBy.equals("task_number")) {
            collection = collectionWorkBookUserTaskRepository.findDistinctByTaskNumberInAndDailyWorkDateBetween(taskList, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionWorkBookUserTasksLatestRepository.findDistinctByTaskNumberInAndDailyWorkDateBetween(taskList, viewStart, end).stream().distinct().collect(Collectors.toList()));
        } else if (sortBy.equals("user_fullname")) {
            collection = collectionWorkBookUserTaskRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(who_id, start, end, who_id, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionWorkBookUserTasksLatestRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(who_id, viewStart, end, who_id, start, end).stream().distinct().collect(Collectors.toList()));
        }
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
        Map<String, TaskPlanEntity> taskPlanCache = new HashMap<>();
        Map<String, String> allTimeIntensityCache = new HashMap<>();
        Map<String, String> allTimeIntensityForPeriodCache = new HashMap<>();
        Collection<String> stageTypes = Arrays.asList("ПА", "КЭМ", "Расчет", "Оформление");
        // assuming number starts at 0
        for (CollectionWorkBookUserTaskDto c : collection) {

            number++;
            String num = String.valueOf(number);
            String userId = String.valueOf(c.getUserIdNumber());
            String userFullName = c.getUserFullname();
            String customer = c.getCustomerName();
            String request = c.getRequestNumber();
            String designation = c.getTaskNumber();
            String paIntensity = String.valueOf(c.getTaskPaIntensity());
            String tzIntensity = String.valueOf(c.getTaskTzIntensity());

            // Default plan/intensity values
            String planIntensity = "0.0";
            String planIntensityOut = "0.0";
            String intensity = "0.0";
            String hasIndPlan = "f";

            String allTimeIntensity = "0.0";
            String allTimeIntensityForPeriod = "0.0";

            // Retrieve TaskEntity (with caching)
            TaskEntity taskEntity = taskCache.computeIfAbsent(designation, key ->
                    taskRepository.findByTaskNumber(key).orElse(null)
            );
            System.out.println("taskEntity");
            // Retrieve UserEntity (with caching)
            UserEntity userEntity = userCache.computeIfAbsent(userId, key ->
                    userRepository.findByUserIdNumber(key).orElse(null)
            );
            System.out.println("userEntity");
            // If both task and user exist, try to fetch TaskPlanEntity using a composite key.
            if (taskEntity != null && userEntity != null) {
                String planKey = taskEntity.getTaskId() + ":" + userEntity.getUserId();
                TaskPlanEntity taskPlanEntity = taskPlanCache.computeIfAbsent(planKey, key ->
                        taskPlanRepository.findByTaskIdAndUserId(taskEntity, userEntity).orElse(null)
                );
                if (taskPlanEntity != null) {
                    hasIndPlan = "t";
                    planIntensity = String.valueOf(handleNull(String.valueOf(taskPlanEntity.getPlanIntensity()), "0.0"));
                    planIntensityOut = String.valueOf(handleNull(String.valueOf(taskPlanEntity.getPlanIntensityOut()), "0.0"));
                    intensity = String.valueOf(handleNull(String.valueOf(taskPlanEntity.getFactIntensity()), "0.0"));
                }
                final List<String> stageTypesName = Arrays.asList("Подготовка", "ПА", "КЭМ", "Расчет", "Оформление", "Сопровождение", "Проверка", "Утверждение");
                allTimeIntensity = allTimeIntensityCache.computeIfAbsent(designation, key -> {
                            List<TaskIntensity> taskIntensityList = taskIntensityRepository.findByTaskIdAndStageTypeNameIn(taskEntity.getTaskId(), stageTypesName);
                            return String.valueOf(taskIntensityList.stream().map(TaskIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                                    .reduce(BigDecimal.ZERO, BigDecimal::add));
                        }
                );
                System.out.println("allTimeIntensity");

                allTimeIntensityForPeriod = allTimeIntensityForPeriodCache.computeIfAbsent(designation, key -> {
                            List<TaskIntensity> taskIntensityList = taskIntensityRepository.findByTaskIdAndStageTypeNameInAndDailyWorkDateBetween(taskEntity.getTaskId(), stageTypesName, start, end);
                            return String.valueOf(taskIntensityList.stream().map(TaskIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                                    .reduce(BigDecimal.ZERO, BigDecimal::add));
                        }
                );


            }
            // Use handleNull to set default values when needed
            System.out.println("getTaskUomName");
            String uom = handleNullStr(c.getTaskUomName(), "N/A");
            String uomPlan = String.valueOf(handleNull(String.valueOf(c.getTaskUnitPlan()), "0.0"));
            String uomFact = String.valueOf(handleNull(String.valueOf(c.getTaskUnitFact()), "0.0"));
            String statusId = c.getStatusName();
            String outsource = String.valueOf(c.getTaskOut());
            String project = c.getProjectName();
            String contract = c.getContractNumber();
            // Get stage sums using the prepared statements.
            String stageReceive = getStageSum(designation, userFullName, Collections.singleton("Подготовка"), start, end, viewStart);
            String stageExecute = getStageSum(designation, userFullName, stageTypes, start, end, viewStart);
            String stageEscort = getStageSum(designation, userFullName, Collections.singleton("Сопровождение"), start, end, viewStart);
            String stageCheck = getStageSum(designation, userFullName, Collections.singleton("Проверка"), start, end, viewStart);
            String stageApprove = getStageSum(designation, userFullName, Collections.singleton("Утверждение"), start, end, viewStart);
            // Create and add a new Works object to the works list
            workslist.add(new Works(num, userId, userFullName, customer, contract, request, designation, hasIndPlan,
                    paIntensity, tzIntensity, planIntensity, planIntensityOut, intensity, uom, uomPlan, uomFact,
                    stageReceive, stageExecute, stageEscort, stageCheck, stageApprove, statusId, outsource, project, allTimeIntensity, allTimeIntensityForPeriod));
        }
        System.out.println("fillActivityReportCollectionDB end");

    }


    public void fillPeriodReportCollectionDB(String contractNumber, LocalDate start, LocalDate end, LocalDate viewStart) throws SQLException {
        workslist.clear();
        int number = 1;
        List<CollectionWorkBookTask> collection;
        System.out.println("collectionWorkBookTaskSuperRepository");
        if (isSuperUser || isAdmin || isAUP || isManager) {
            collection = collectionWorkBookTaskSuperRepository.findDistinctByContractNumberAndDailyWorkDateBetween(contractNumber, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionWorkBookTaskLatestSuperRepository.findDistinctByContractNumberAndDailyWorkDateBetween(contractNumber, viewStart, end).stream().distinct().collect(Collectors.toList()));
        } else if (isLeadSpecialist || isDepartmentHead) {
            collection = collectionWorkBookTaskLRepository.findDistinctByContractNumberAndUserIdAndDailyWorkDateBetweenOrContractNumberAndUsUserIdAndDailyWorkDateBetween(contractNumber, who_id, start, end, contractNumber, who_id, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionWorkBookTaskLatestLRepository.findDistinctByContractNumberAndUserIdAndDailyWorkDateBetweenOrContractNumberAndUsUserIdAndDailyWorkDateBetween(contractNumber, who_id, viewStart, end, contractNumber, who_id, start, end).stream().distinct().collect(Collectors.toList()));
        } else {
            collection = collectionWorkBookTaskUserRepository.findDistinctByContractNumberAndUserFullnameAndDailyWorkDateBetween(contractNumber, who, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionWorkBookTaskLatestUserRepository.findDistinctByContractNumberAndUserFullnameAndDailyWorkDateBetween(contractNumber, who, viewStart, end).stream().distinct().collect(Collectors.toList()));

        }

        for (CollectionWorkBookTask c : collection) {
            // Increment the row number
            String num = String.valueOf(number);
            number++;

            // Retrieve base fields from the current record
            customer = c.getCustomerName();
            contract = c.getContractNumber();
            request = c.getRequestNumber();
            designation = c.getTaskNumber();
            pa_intensity = String.valueOf(c.getTaskPaIntensity());
            tz_intensity = String.valueOf(c.getTaskTzIntensity());
            String techAct = c.getTechActNumber();
            // Use handleNull() to set defaults if values are null
            String uom = handleNullStr(c.getTaskUomName(), "N/A");
            String uom_plan = String.valueOf(handleNull(String.valueOf(c.getTaskUnitPlan()), "0.0"));
            String uom_fact = String.valueOf(handleNull(String.valueOf(c.getTaskUnitFact()), "0.0"));

            // Retrieve stage intensities for various stage types, if allowed
            String stage_recieve, stage_execute, stage_escort, stage_check, stage_approve;
            stage_recieve = getStageIntensity(designation, Collections.singleton("Подготовка"), start, end, viewStart);
            // Create a collection for multiple stage types using Arrays.asList
            Collection<String> stageTypes = Arrays.asList("ПА", "КЭМ", "Расчет", "Оформление");
            stage_execute = getStageIntensity(designation, stageTypes, start, end, viewStart);
            stage_escort = getStageIntensity(designation, Collections.singleton("Сопровождение"), start, end, viewStart);
            stage_check = getStageIntensity(designation, Collections.singleton("Проверка"), start, end, viewStart);
            stage_approve = getStageIntensity(designation, Collections.singleton("Утверждение"), start, end, viewStart);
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

    /**
     * Executes a SQL query to retrieve the sum for a specific stage type.
     */
    private String getStageSum(String taskNumber, String userFullName, Collection<String> stageTypes, LocalDate start, LocalDate end, LocalDate viewStart) {
        List<SumByUserTaskStagePeriodDto> sum = sumByUserTaskStagePeriodRepository.findByUserFullnameAndTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(userFullName, taskNumber, stageTypes, start, end);
        //sum.addAll(sumByUserTaskStagePeriodLatestRepository.findByUserFullnameAndTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(userFullName, taskNumber, stageTypes, viewStart, end));
        return String.valueOf(sum.stream().map(SumByUserTaskStagePeriodDto::getSum).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private String getStageIntensity(String taskNumber, Collection<String> stageTypes, LocalDate start, LocalDate end, LocalDate viewStart) {
        List<CollectionWorkBookSumIntensity> optIntensity;
        if (isSuperUser || isAdmin || isAUP || isManager) {
            optIntensity = collectionWorkBookSumIntensitySuperRepository.findByTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(taskNumber, stageTypes, start, end);
            optIntensity.addAll(collectionWorkBookSumIntensityLatestSuperRepository.findByTaskNumberAndStageTypeNameInAndDailyWorkDateBetween(taskNumber, stageTypes, viewStart, end));
            return String.valueOf(optIntensity.stream().map(CollectionWorkBookSumIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else if (isLeadSpecialist || isDepartmentHead) {
            optIntensity = collectionWorkBookSumIntensityLRepository.findByTaskNumberAndStageTypeNameInAndUserIdAndDailyWorkDateBetweenOrTaskNumberAndStageTypeNameInAndUsUserIdAndDailyWorkDateBetween(taskNumber, stageTypes, ContextController.who_id, start, end, taskNumber, stageTypes, ContextController.who_id, start, end);
            optIntensity.addAll(collectionWorkBookSumIntensityLatestLRepository.findByTaskNumberAndStageTypeNameInAndUserIdAndDailyWorkDateBetweenOrTaskNumberAndStageTypeNameInAndUsUserIdAndDailyWorkDateBetween(taskNumber, stageTypes, ContextController.who_id, viewStart, end, taskNumber, stageTypes, ContextController.who_id, viewStart, end));
            return String.valueOf(optIntensity.stream().map(CollectionWorkBookSumIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            optIntensity = collectionWorkBookSumIntensityUserRepository.findByTaskNumberAndStageTypeNameInAndUserFullnameAndDailyWorkDateBetween(taskNumber, stageTypes, ContextController.who, start, end);
            optIntensity.addAll(collectionWorkBookSumIntensityLatestUserRepository.findByTaskNumberAndStageTypeNameInAndUserFullnameAndDailyWorkDateBetween(taskNumber, stageTypes, ContextController.who, viewStart, end));
            return String.valueOf(optIntensity.stream().map(CollectionWorkBookSumIntensity::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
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

}
