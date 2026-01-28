package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Ustawia cenę BTC z formularza manualnego (po błędzie API)
 */
@Component("ustawCeneManualnie")
public class UstawCeneManualnie implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        // Pobierz cenę z formularza User Task
        Object manualPriceObj = execution.getVariable("manualPrice");

        if (manualPriceObj != null) {
            double manualPrice;

            // Konwersja z różnych typów (Long lub Double)
            if (manualPriceObj instanceof Long) {
                manualPrice = ((Long) manualPriceObj).doubleValue();
            } else if (manualPriceObj instanceof Double) {
                manualPrice = (Double) manualPriceObj;
            } else {
                manualPrice = Double.parseDouble(manualPriceObj.toString());
            }

            // Ustaw jako cenaBTC (żeby reszta procesu działała)
            execution.setVariable("cenaBTC", manualPrice);
            execution.setVariable("volatility", 5.0); // Niska zmienność dla ceny manualnej

            System.out.println("✓ Ustawiono ręczną cenę BTC: $" + manualPrice);
        } else {
            // Fallback - ustaw domyślną cenę
            execution.setVariable("cenaBTC", 50000.0);
            execution.setVariable("volatility", 5.0);
            System.out.println("⚠ Brak ceny manualnej, ustawiono domyślną: $50000");
        }
    }
}