package motyrev.controllers;

import java.util.logging.Level;
import java.util.logging.Logger;

public class UncaughtExceptionController implements Thread.UncaughtExceptionHandler {
    private static final Logger LOGGER = Logger.getLogger(UncaughtExceptionController.class.getName());

    @Override
    public void uncaughtException(Thread t, Throwable e) {
        LOGGER.log(Level.SEVERE, "Uncaught exception in thread: " + t.getName(), e);
    }
}
