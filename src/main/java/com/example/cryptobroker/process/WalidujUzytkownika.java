package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("walidujUzytkownika")
public class WalidujUzytkownika implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String userId = (String) execution.getVariable("userId");

        if (userId == null || userId.trim().isEmpty()) {
            System.err.println("BŁĄD: Brak userId!");
            throw new BpmnError("VALIDATION_ERROR", "userId nie może być pusty");
        }

        // Symulacja sprawdzenia w bazie
        if (userId.equals("banned_user")) {
            throw new BpmnError("VALIDATION_ERROR", "Użytkownik zbanowany");
        }

        // Ustaw poziom użytkownika dla DMN
        String userLevel = "ADVANCED"; // Można to pobierać z bazy
        execution.setVariable("userLevel", userLevel);
        execution.setVariable("emailUser", userId + "@crypto.com");

        System.out.println("✓ Użytkownik " + userId + " zwalidowany (poziom: " + userLevel + ")");
    }
}
