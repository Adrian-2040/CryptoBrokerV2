package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Symulacja portfela użytkownika
 */
@Component("sprawdzPortfel")
public class SprawdzPortfel implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {

        // Symulowane dane
        execution.setVariable("saldo", 100000.0);
        execution.setVariable("krypto", 1.5);

        System.out.println("Portfel sprawdzony: saldo=100000, krypto=1.5");
    }
}