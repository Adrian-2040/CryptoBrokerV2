package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("powiadomAdmin")
public class PowiadomAdmin implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        System.out.println("👨‍💼 ADMIN POWIADOMIONY o błędzie systemu");
        System.out.println("   Email wysłany do: admin@cryptobroker.com");
    }
}
