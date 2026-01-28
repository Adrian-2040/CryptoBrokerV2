package com.example.cryptobroker.process;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component("pobierzCeneKrypto")
public class PobierzCeneKrypto implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        try {
            String kryptoSymbol = (String) execution.getVariable("kryptoSymbol");
            if (kryptoSymbol == null) {
                kryptoSymbol = "BTC";
            }

            // Wywołanie prawdziwego API CoinGecko (darmowe, bez klucza)
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd";

            String response = restTemplate.getForObject(url, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            double cena = root.get("bitcoin").get("usd").asDouble();

            execution.setVariable("cenaBTC", cena);
            execution.setVariable("volatility", Math.random() * 20); // Symulowana zmienność

            System.out.println("Pobrano cenę BTC z API: $" + cena);

        } catch (Exception e) {
            System.err.println("Błąd API: " + e.getMessage());
            // Rzuć BPMN Error - zostanie złapany przez Boundary Event
            throw new BpmnError("API_FAILURE", "Nie można pobrać ceny z API");
        }
    }
}
