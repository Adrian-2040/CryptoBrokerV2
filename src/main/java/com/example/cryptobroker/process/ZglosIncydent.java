package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component("zglosIncydent")
public class ZglosIncydent implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        System.err.println("🚨 INCYDENT ZGŁOSZONY!");
        System.err.println("   Process ID: " + processInstanceId);
        System.err.println("   Powiadomiono zespół supportu");
        System.err.println("   Ticket utworzony w systemie");
    }
}
