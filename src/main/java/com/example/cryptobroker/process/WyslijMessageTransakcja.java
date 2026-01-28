package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("wyslijMessageTransakcja")
public class WyslijMessageTransakcja implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String userId = (String) execution.getVariable("userId");
        System.out.println("📨 Wysłano message event: TransactionComplete dla " + userId);
    }
}
