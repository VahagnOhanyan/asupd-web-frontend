package motyrev.code.service;

import motyrev.controllers.Controller;
import motyrev.controllers.TimeSheetController;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ControllerRegistry {



    private final List<String> controllers = new ArrayList<>();

    public void loadAndRegister(String userIdNumber) {
        controllers.add(userIdNumber);

    }

    public List<String> getControllers() {
        return controllers;
    }

}
