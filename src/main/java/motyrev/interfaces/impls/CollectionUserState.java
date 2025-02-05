package motyrev.interfaces.impls;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.DBconnection;
import motyrev.code.dto.*;
import motyrev.controllers.ContextController;
import motyrev.controllers.MainController;
import motyrev.domain.*;
import motyrev.interfaces.UserStateInterface;
import motyrev.objects.UserState;
import motyrev.repo.*;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class CollectionUserState implements UserStateInterface, Serializable {

    private final NonProjectIntensityRepository nonProjectIntensityRepository;
    private final CollectionUserStatePmUsersPmRepository collectionUserStatePmUsersPmRepository;
    private final CollectionUserStateUsersPmRepository collectionUserStateUsersPmRepository;
    private final CollectionUserStateSumIntensitySuperRepository collectionUserStateSumIntensitySuperRepository;
    private final CollectionUserStatePmUsersRequestPmRepository collectionUserStatePmUsersRequestPmRepository;
    private String user_id;
    private String user_fio;
    private String stage_adm;
    private String stage_idle;
    private String stage_otpusk;
    private String stage_boln;
    private String stage_study;
    private String stage_project;
    private String stage_request;

    @Getter
    private ObservableList<UserState> userstatelist = FXCollections.observableArrayList();

    /* Alert infoAlert = new Alert(Alert.AlertType.INFORMATION);*/

    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
    SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy'_'HH-mm-ss");

    private PrintWriter writer;

    public void fillNonProjectActivitiesForUserReportCollectionDB(String user_id, LocalDate start, LocalDate end, String period) throws SQLException {
        userstatelist.clear();
        System.out.println("fillNonProjectActivitiesForUserReportCollectionDB start");
        stage_adm = getStageSum(user_id, "Работы по бэк-офису", start, end);
        System.out.println("stage_adm");
        stage_otpusk = getStageSum(user_id, "Отпуск", start, end);
        System.out.println("stage_otpusk");
        stage_boln = getStageSum(user_id, "Больничный", start, end);
        System.out.println("stage_boln");
        stage_study = getStageSum(user_id, "Обучение", start, end);
        System.out.println("stage_study");
        stage_idle = getStageSum(user_id, "IDLE", start, end);
        System.out.println("stage_idle");
        if (stage_project == null) {
            stage_project = "0";
        }
        if (stage_request == null) {
            stage_request = "0";
        }
        userstatelist.add(new UserState(user_id, user_fio, stage_adm, stage_idle, stage_otpusk, stage_boln, stage_study, stage_project, stage_request));
        System.out.println("fillNonProjectActivitiesForUserReportCollectionDB end");
    }

    private String getStageSum(String userId, String stageType, LocalDate start, LocalDate end) {
        System.out.println(userId);
        System.out.println(stageType);
        System.out.println(start);
        System.out.println(end);
        return String.valueOf(nonProjectIntensityRepository
                .findDistinctByUserIdNumberAndUserStageTypeNameInAndDailyWorkDateBetween(userId, Collections.singleton(stageType), start, end).stream()
                .map(NonProjectIntensityDto::getSum).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public void fillUserResourceReportCollectionDB(String period, LocalDate start, LocalDate end) throws SQLException {
        System.out.println("fillUserResourceReportCollectionDB start");
        userstatelist.clear();
        // Retrieve the collection
        // Retrieve the collection once
        List<CollectionUserStateUsersPmDto> collection = collectionUserStateUsersPmRepository
                .findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(
                        ContextController.who_id, start, end,
                        ContextController.who_id, start, end);
        System.out.println("s");
        // Create the constant list of stage type names for project/request intensity
        List<String> stageTypeNames = Arrays.asList(
                "Подготовка", "ПА", "КЭМ", "Расчет",
                "Оформление", "Сопровождение", "Проверка", "Утверждение"
        );

        // Determine once if the current role is "Менеджер проекта"
        boolean isManager = MainController.role.equalsIgnoreCase("Менеджер проекта");

        for (CollectionUserStateUsersPmDto c : collection) {
            // Retrieve basic user information
            user_id = c.getUserIdNumber();
            user_fio = c.getUserFullname();
            System.out.println("s1");
            // Get stage intensities for individual stage types
            stage_adm = getStageIntensity(user_id, Collections.singleton("Работы по бэк-офису"), start, end);
            System.out.println("s2");
            stage_otpusk = getStageIntensity(user_id, Collections.singleton("Отпуск"), start, end);
            System.out.println("s3");
            stage_boln = getStageIntensity(user_id, Collections.singleton("Больничный"), start, end);
            System.out.println("s4");
            stage_study = getStageIntensity(user_id, Collections.singleton("Обучение"), start, end);
            System.out.println("s5");
            stage_idle = getStageIntensity(user_id, Collections.singleton("IDLE"), start, end);
            System.out.println("s6");
            // For Менеджер проекта, retrieve project and request intensities
            if (isManager) {
                System.out.println(user_id);
                List<CollectionUserStatePmUsersPmDto> projectIntensity =
                        collectionUserStatePmUsersPmRepository.findDistinctByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(
                                user_id, stageTypeNames, start, end, ContextController.who_id);
                stage_project = String.valueOf(projectIntensity.stream().map(CollectionUserStatePmUsersPmDto::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                System.out.println("s7");
                List<CollectionUserStatePmUsersRequestPmDto> requestIntensity =
                        collectionUserStatePmUsersRequestPmRepository.findDistinctByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(
                                user_id, stageTypeNames, start, end, ContextController.who_id);
                System.out.println("s8");
                stage_request = String.valueOf(requestIntensity.stream().map(CollectionUserStatePmUsersRequestPmDto::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
            }

            // Set default values if any intensity is null
            if (stage_adm == null) stage_adm = "0";
            if (stage_otpusk == null) stage_otpusk = "0";
            if (stage_boln == null) stage_boln = "0";
            if (stage_study == null) stage_study = "0";
            if (stage_idle == null) stage_idle = "0";
            if (stage_project == null) stage_project = "0";
            if (stage_request == null) stage_request = "0";
            System.out.println("s9");
            userstatelist.add(new UserState(user_id, user_fio, stage_adm, stage_idle, stage_otpusk, stage_boln, stage_study, stage_project, stage_request));
        }
    }

    private String getStageIntensity(String user_id, Collection<String> stageTypes, LocalDate start, LocalDate end) {
        List<CollectionUserStateSumIntensitySuperDto> optIntensity =
                collectionUserStateSumIntensitySuperRepository.findDistinctByUserIdNumberAndUserStageTypeNameAndDailyWorkDateBetween(user_id, stageTypes, start, end);
        return String.valueOf(optIntensity.stream().map(CollectionUserStateSumIntensitySuperDto::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private String handleNull(String value, String defaultValue) {
        return (value == null || value.trim().isEmpty()) ? defaultValue : value;
    }

    public void clear() {
        userstatelist.clear();
    }

    @Override
    public void add(UserState userState) {

    }

    @Override
    public void delete(UserState userState) {

    }

}
