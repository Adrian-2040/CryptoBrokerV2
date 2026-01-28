package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("wykonajSprzedaz")
public class WykonajSprzedaz implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String userId = (String) execution.getVariable("userId");
        double kwota = (double) execution.getVariable("kwota");
        double cenaBTC = (double) execution.getVariable("cenaBTC");
        double saldo = (double) execution.getVariable("saldo");
        double krypto = (double) execution.getVariable("krypto");

        double zysk = kwota * cenaBTC;
        double noweSaldo = saldo + zysk;
        double noweKrypto = krypto - kwota;

        // Aktualizuj zmienne
        execution.setVariable("saldo", noweSaldo);
        execution.setVariable("krypto", noweKrypto);
        execution.setVariable("wartoscTransakcji", zysk);

        System.out.println("✓ SPRZEDAŻ WYKONANA:");
        System.out.println("  - Sprzedano: " + kwota + " BTC");
        System.out.println("  - Cena: $" + cenaBTC);
        System.out.println("  - Zysk: $" + zysk);
        System.out.println("  - Nowe saldo: $" + noweSaldo);
        System.out.println("  - Nowe krypto: " + noweKrypto + " BTC");
    }
}
