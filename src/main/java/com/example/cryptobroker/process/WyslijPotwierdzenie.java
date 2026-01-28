package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("wyslijPotwierdzenie")
public class WyslijPotwierdzenie implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String email = (String) execution.getVariable("emailUser");
        String akcja = (String) execution.getVariable("akcja");
        double kwota = (double) execution.getVariable("kwota");
        double prowizja = (double) execution.getVariable("prowizja");

        System.out.println("📧 WYSYŁAM EMAIL DO: " + email);
        System.out.println("   Temat: Potwierdzenie transakcji " + akcja);
        System.out.println("   Kwota: " + kwota + " BTC");
        System.out.println("   Prowizja: " + prowizja + "%");
        System.out.println("   Status: SUKCES");
    }
}