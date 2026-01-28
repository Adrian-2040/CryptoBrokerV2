package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Zapis transakcji (symulowany)
 */
@Component("zapiszTransakcje")
public class ZapiszTransakcje implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {

        System.out.println("Transakcja zapisana w systemie");
    }
}