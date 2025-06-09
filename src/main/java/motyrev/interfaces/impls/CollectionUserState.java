package motyrev.interfaces.impls;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import motyrev.code.dto.resource_report.userstate.CollectionUserStateUsers;
import motyrev.code.dto.resource_report.userstate.NonProjectIntensityDto;
import motyrev.controllers.ContextController;
import motyrev.interfaces.UserStateInterface;
import motyrev.objects.UserState;
import motyrev.repo.m_view.NonProjectIntensityRepository;
import motyrev.repo.view.CollectionUserStateUsersLRepository;
import motyrev.repo.view.CollectionUserStateUsersPmRepository;
import motyrev.repo.view.CollectionUserStateUsersSuperRepository;
import motyrev.repo.view.CollectionUserStateUsersUserRepository;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static motyrev.controllers.ContextController.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class CollectionUserState implements UserStateInterface, Serializable {
    private final NonProjectIntensityRepository nonProjectIntensityRepository;
    private final CollectionUserStateUsersPmRepository collectionUserStateUsersPmRepository;
    private final CollectionUserStateUsersSuperRepository collectionUserStateUsersSuperRepository;
    private final CollectionUserStateUsersLRepository collectionUserStateUsersLRepository;
    private final CollectionUserStateUsersUserRepository collectionUserStateUsersUserRepository;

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

    public void fillNonProjectActivitiesForUserReportCollectionDB(String user_id, LocalDate start, LocalDate end) throws SQLException {
        System.out.println("fillNonProjectActivitiesForUserReportCollectionDB");
        userstatelist.clear();
        stage_adm = getStageSum(user_id, "Работы по бэк-офису", start, end);
        stage_otpusk = getStageSum(user_id, "Отпуск", start, end);
        stage_boln = getStageSum(user_id, "Больничный", start, end);
        stage_study = getStageSum(user_id, "Обучение", start, end);
        stage_idle = getStageSum(user_id, "IDLE", start, end);
        if (stage_project == null) {
            stage_project = "0";
        }
        if (stage_request == null) {
            stage_request = "0";
        }
        userstatelist.add(new UserState(user_id, user_fio, stage_adm, stage_idle, stage_otpusk, stage_boln, stage_study, stage_project, stage_request));
    }

    private String getStageSum(String userId, String stageType, LocalDate start, LocalDate end) {
        List<NonProjectIntensityDto> nonProjectList = nonProjectIntensityRepository.findByUserIdNumberAndUserStageTypeNameInAndDailyWorkDateBetween(userId, Collections.singleton(stageType), start, end);
        return String.valueOf(nonProjectList.stream()
                .map(NonProjectIntensityDto::getSum).filter(Objects::nonNull)             // ignore null values if any
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public void fillUserResourceReportCollectionDB(LocalDate start, LocalDate end) throws SQLException {
        userstatelist.clear();
        System.out.println("user role: ");
        System.out.println(isManager);
        System.out.println(isLeadSpecialist);
        System.out.println(isSuperUser);
        System.out.println(isDepartmentHead);
        System.out.println(isAUP);
        System.out.println(isAdmin);
        // Retrieve the collection
        List<CollectionUserStateUsers> collection;
        if (isSuperUser || isAdmin || isAUP) {
            System.out.println("ContextController.who_id");
            System.out.println(ContextController.who_id);
            System.out.println(start.toString());
            System.out.println(end.toString());
            collection = collectionUserStateUsersSuperRepository.findDistinctByDailyWorkDateBetween(start, end).stream().distinct().collect(Collectors.toList());
        } else if (isManager) {
            System.out.println("ContextController.who_id");
            System.out.println(ContextController.who_id);
            System.out.println(start.toString());
            System.out.println(end.toString());
            collection = collectionUserStateUsersPmRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end).stream().distinct().sorted(Comparator.comparing(CollectionUserStateUsers::getUserFullname)).collect(Collectors.toList());
        } else if (isDepartmentHead || isLeadSpecialist) {
            System.out.println("ContextController.who_id");
            System.out.println(ContextController.who_id);
            System.out.println(start.toString());
            System.out.println(end.toString());
            collection = collectionUserStateUsersLRepository.findDistinctByUserIdAndDailyWorkDateBetweenOrUsUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end, ContextController.who_id, start, end).stream().distinct().collect(Collectors.toList());
        } else {
            collection = collectionUserStateUsersUserRepository.findDistinctByUserIdAndDailyWorkDateBetween(ContextController.who_id, start, end).stream().distinct().collect(Collectors.toList());

        }

        for (CollectionUserStateUsers c : collection) {
            // Retrieve basic user information
            String user_id = c.getUserIdNumber();
            user_fio = c.getUserFullname();
            // Get stage intensities for individual stage types
            stage_adm = getStageSum(user_id, "Работы по бэк-офису", start, end);
            stage_otpusk = getStageSum(user_id, "Отпуск", start, end);
            stage_boln = getStageSum(user_id, "Больничный", start, end);
            stage_study = getStageSum(user_id, "Обучение", start, end);
            stage_idle = getStageSum(user_id, "IDLE", start, end);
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
