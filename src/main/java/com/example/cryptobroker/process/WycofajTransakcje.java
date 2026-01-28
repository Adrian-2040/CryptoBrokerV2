package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("wycofajTransakcje")
public class WycofajTransakcje implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        System.out.println("🔄 ROLLBACK: Wycofuję transakcję...");
        System.out.println("   - Przywracam poprzednie saldo");
        System.out.println("   - Anuluje zmiany w portfelu");
        System.out.println("   - Usuwam wpis z historii");
    }
}
