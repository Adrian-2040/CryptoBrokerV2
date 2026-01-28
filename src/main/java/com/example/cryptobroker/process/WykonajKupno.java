package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("wykonajKupno")
public class WykonajKupno implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String userId = (String) execution.getVariable("userId");
        double kwota = (double) execution.getVariable("kwota");
        double cenaBTC = (double) execution.getVariable("cenaBTC");
        double saldo = (double) execution.getVariable("saldo");
        double krypto = (double) execution.getVariable("krypto");

        double koszt = kwota * cenaBTC;
        double noweSaldo = saldo - koszt;
        double noweKrypto = krypto + kwota;

        // Aktualizuj zmienne
        execution.setVariable("saldo", noweSaldo);
        execution.setVariable("krypto", noweKrypto);
        execution.setVariable("wartoscTransakcji", koszt);

        System.out.println("✓ KUPNO WYKONANE:");
        System.out.println("  - Kupiono: " + kwota + " BTC");
        System.out.println("  - Cena: $" + cenaBTC);
        System.out.println("  - Koszt: $" + koszt);
        System.out.println("  - Nowe saldo: $" + noweSaldo);
        System.out.println("  - Nowe krypto: " + noweKrypto + " BTC");
    }
}
