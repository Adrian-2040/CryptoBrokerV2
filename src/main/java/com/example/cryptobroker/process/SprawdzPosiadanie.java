package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("sprawdzPosiadanie")
public class SprawdzPosiadanie implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        double krypto = (double) execution.getVariable("krypto");
        double kwota = (double) execution.getVariable("kwota");

        System.out.println("Sprawdzam posiadanie: krypto=" + krypto + " BTC, chce sprzedać=" + kwota + " BTC");

        if (krypto < kwota) {
            System.err.println("✗ BRAK KRYPTOWALUT! Posiadane: " + krypto + " BTC, Żądane: " + kwota + " BTC");
            throw new BpmnError("INSUFFICIENT_FUNDS", "Niewystarczające kryptowaluty do sprzedaży");
        }

        System.out.println("✓ Posiadanie wystarczające");
    }
}
