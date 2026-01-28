package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("sprawdzSrodki")
public class SprawdzSrodki implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        double saldo = (double) execution.getVariable("saldo");
        double kwota = (double) execution.getVariable("kwota");
        double cenaBTC = (double) execution.getVariable("cenaBTC");

        double potrzebneSrodki = kwota * cenaBTC;

        System.out.println("Sprawdzam środki: saldo=" + saldo + ", potrzebne=" + potrzebneSrodki);

        if (saldo < potrzebneSrodki) {
            System.err.println("✗ BRAK ŚRODKÓW! Potrzeba: $" + potrzebneSrodki + ", Dostępne: $" + saldo);
            throw new BpmnError("INSUFFICIENT_FUNDS", "Niewystarczające środki na koncie");
        }

        System.out.println("✓ Środki wystarczające");
        execution.setVariable("potrzebneSrodki", potrzebneSrodki);
    }
}