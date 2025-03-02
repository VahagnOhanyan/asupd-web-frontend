package motyrev.interfaces.impls;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.dto.resource_report.userstate.*;
import motyrev.controllers.ContextController;
import motyrev.interfaces.UserStateInterface;
import motyrev.objects.UserState;
import motyrev.repo.mview.*;
import motyrev.repo.view.*;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static motyrev.controllers.ContextController.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class CollectionUserState implements UserStateInterface, Serializable {
    private final CollectionUserStateSumRequestUserRepository collectionUserStateSumRequestUserRepository;
    private final CollectionUserStateSumProjectUserRepository collectionUserStateSumProjectUserRepository;

    private final NonProjectIntensityRepository nonProjectIntensityRepository;
    private final CollectionUserStateSumProjectPmRepository collectionUserStateSumProjectPmRepository;
    private final CollectionUserStateUsersPmRepository collectionUserStateUsersPmRepository;
    private final CollectionUserStateSumIntensitySuperRepository collectionUserStateSumIntensitySuperRepository;
    private final CollectionUserStateSumRequestPmRepository collectionUserStateSumRequestPmRepository;
    private final CollectionUserStateUsersSuperRepository collectionUserStateUsersSuperRepository;
    private final CollectionUserStateUsersLRepository collectionUserStateUsersLRepository;
    private final CollectionUserStateUsersUserRepository collectionUserStateUsersUserRepository;
    private final CollectionUserStateUsersLatestSuperRepository collectionUserStateUsersLatestSuperRepository;
    private final CollectionUserStateUsersLatestPmRepository collectionUserStateUsersLatestPmRepository;
    private final CollectionUserStateUsersLatestLRepository collectionUserStateUsersLatestLRepository;
    private final CollectionUserStateUsersLatestUserRepository collectionUserStateUsersLatestUserRepository;
    private final CollectionUserStateSumProjectLatestPmRepository collectionUserStateSumProjectLatestPmRepository;
    private final CollectionUserStateSumRequestLatestPmRepository collectionUserStateSumRequestLatestPmRepository;
    private final CollectionUserStateSumProjectLatestUserRepository collectionUserStateSumProjectLatestUserRepository;
    private final CollectionUserStateSumRequestLatestUserRepository collectionUserStateSumRequestLatestUserRepository;
    private final NonProjectIntensityLatestRepository nonProjectIntensityLatestRepository;
    private final CollectionUserStateSumIntensityLatestSuperRepository collectionUserStateSumIntensityLatestSuperRepository;

    private String user_fio;
    private String stage_adm;
    private String stage_idle;
    private String stage_otpusk;
    private String stage_boln;
    private String stage_study;
    private String stage_project;
    private String stage_request;

    @Getter
    private final ObservableList<UserState> userstatelist = FXCollections.observableArrayList();

    public void fillNonProjectActivitiesForUserReportCollectionDB(String user_id, LocalDate start, LocalDate end, LocalDate viewStart) throws SQLException {
        System.out.println("fillNonProjectActivitiesForUserReportCollectionDB");
        userstatelist.clear();
        stage_adm = getStageSum(user_id, "Работы по бэк-офису", start, end, viewStart);
        stage_otpusk = getStageSum(user_id, "Отпуск", start, end, viewStart);
        stage_boln = getStageSum(user_id, "Больничный", start, end, viewStart);
        stage_study = getStageSum(user_id, "Обучение", start, end, viewStart);
        stage_idle = getStageSum(user_id, "IDLE", start, end, viewStart);
        if (stage_project == null) {
            stage_project = "0";
        }
        if (stage_request == null) {
            stage_request = "0";
        }
        userstatelist.add(new UserState(user_id, user_fio, stage_adm, stage_idle, stage_otpusk, stage_boln, stage_study, stage_project, stage_request));
    }

    private String getStageSum(String userId, String stageType, LocalDate start, LocalDate end, LocalDate viewStart) {
        List<NonProjectIntensityDto> nonProjectList = nonProjectIntensityRepository.findDistinctByUserIdNumberAndUserStageTypeNameInAndDailyWorkDateBetween(userId, Collections.singleton(stageType), start, end);
        //nonProjectList.addAll(nonProjectIntensityLatestRepository.findDistinctByUserIdNumberAndUserStageTypeNameInAndDailyWorkDateBetween(userId, Collections.singleton(stageType), viewStart, end));
        return String.valueOf(nonProjectList.stream()
                .map(NonProjectIntensityDto::getSum).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public void fillUserResourceReportCollectionDB(LocalDate start, LocalDate end, LocalDate viewStart) throws SQLException {
        userstatelist.clear();
        // Retrieve the collection
        List<CollectionUserStateUsers> collection;
        if (isSuperUser || isAdmin || isAUP) {
            collection = collectionUserStateUsersSuperRepository.findDistinctByDailyWorkDateBetween(start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionUserStateUsersLatestSuperRepository.findDistinctByDailyWorkDateBetween(viewStart, end).stream().distinct().collect(Collectors.toList()));
        } else if (isManager) {
            collection = collectionUserStateUsersPmRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end).stream().distinct().sorted(Comparator.comparing(CollectionUserStateUsers::getUserFullname)).collect(Collectors.toList());
            collection.addAll(collectionUserStateUsersLatestPmRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, viewStart, end).stream().distinct().sorted(Comparator.comparing(CollectionUserStateUsers::getUserFullname)).collect(Collectors.toList()));
        } else if (isDepartmentHead || isLeadSpecialist) {
            collection = collectionUserStateUsersLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end, ContextController.who_id, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionUserStateUsersLatestLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(ContextController.who_id, viewStart, end, ContextController.who_id, start, end).stream().distinct().collect(Collectors.toList()));
        } else {
            collection = collectionUserStateUsersUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end).stream().distinct().collect(Collectors.toList());
            collection.addAll(collectionUserStateUsersLatestUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, viewStart, end).stream().distinct().collect(Collectors.toList()));

        }


        // Create the constant list of stage type names for project/request intensity
        List<String> stageTypeNames = Arrays.asList(
                "Подготовка", "ПА", "КЭМ", "Расчет",
                "Оформление", "Сопровождение", "Проверка", "Утверждение"
        );

        // Determine once if the current role is "Менеджер проекта"

        for (CollectionUserStateUsers c : collection) {
            // Retrieve basic user information
            String user_id = c.getUserIdNumber();
            user_fio = c.getUserFullname();
            // Get stage intensities for individual stage types
            stage_adm = getStageIntensity(user_id, Collections.singleton("Работы по бэк-офису"), start, end, viewStart);
            stage_otpusk = getStageIntensity(user_id, Collections.singleton("Отпуск"), start, end, viewStart);
            stage_boln = getStageIntensity(user_id, Collections.singleton("Больничный"), start, end, viewStart);
            stage_study = getStageIntensity(user_id, Collections.singleton("Обучение"), start, end, viewStart);
            stage_idle = getStageIntensity(user_id, Collections.singleton("IDLE"), start, end, viewStart);
            // For Менеджер проекта, retrieve project and request intensities
            List<CollectionUserStateSumProject> projectIntensity;
            List<CollectionUserStateSumRequest> requestIntensity;
            // ignore null values if any
            if (isManager) {
                projectIntensity = collectionUserStateSumProjectPmRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(user_id, stageTypeNames, start, end, ContextController.who_id);
                projectIntensity.addAll(collectionUserStateSumProjectLatestPmRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(user_id, stageTypeNames, viewStart, end, ContextController.who_id));
                requestIntensity = collectionUserStateSumRequestPmRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(user_id, stageTypeNames, start, end, ContextController.who_id);
                requestIntensity.addAll(collectionUserStateSumRequestLatestPmRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetweenAndUserId(user_id, stageTypeNames, viewStart, end, ContextController.who_id));
            } else {
                projectIntensity = collectionUserStateSumProjectUserRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(user_id, stageTypeNames, start, end);
                projectIntensity.addAll(collectionUserStateSumProjectLatestUserRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(user_id, stageTypeNames, viewStart, end));
                requestIntensity = collectionUserStateSumRequestUserRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(user_id, stageTypeNames, start, end);
                requestIntensity.addAll(collectionUserStateSumRequestLatestUserRepository.findByUserIdNumberAndStageTypeNameInAndDailyWorkDateBetween(user_id, stageTypeNames, viewStart, end));
            }
            stage_project = String.valueOf(projectIntensity.stream().map(CollectionUserStateSumProject::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            stage_request = String.valueOf(requestIntensity.stream().map(CollectionUserStateSumRequest::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                    .reduce(BigDecimal.ZERO, BigDecimal::add));

            // Set default values if any intensity is null
            if (stage_adm == null) stage_adm = "0";
            if (stage_otpusk == null) stage_otpusk = "0";
            if (stage_boln == null) stage_boln = "0";
            if (stage_study == null) stage_study = "0";
            if (stage_idle == null) stage_idle = "0";
            if (stage_project == null) stage_project = "0";
            if (stage_request == null) stage_request = "0";
            userstatelist.add(new UserState(user_id, user_fio, stage_adm, stage_idle, stage_otpusk, stage_boln, stage_study, stage_project, stage_request));
        }
    }

    private String getStageIntensity(String user_id, Collection<String> stageTypes, LocalDate start, LocalDate end, LocalDate viewStart) {
        List<CollectionUserStateSumIntensitySuperDto> optIntensity =
                collectionUserStateSumIntensitySuperRepository.findByUserIdNumberAndUserStageTypeNameAndDailyWorkDateBetween(user_id, stageTypes, start, end);
        optIntensity.addAll(collectionUserStateSumIntensityLatestSuperRepository.findByUserIdNumberAndUserStageTypeNameAndDailyWorkDateBetween(user_id, stageTypes, viewStart, end));
        return String.valueOf(optIntensity.stream().map(CollectionUserStateSumIntensitySuperDto::getTotalIntensity).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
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
