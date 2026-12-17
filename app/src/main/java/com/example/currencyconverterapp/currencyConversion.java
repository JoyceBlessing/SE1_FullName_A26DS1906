package com.example.currencyconverterapp;

import java.util.Locale;

public class currencyConversion {


    private double amount;
    private String targetCurrency;
    private double exchangeRate;
    private double convertedAmount;

    public currencyConversion(double amount,
                              String targetCurrency,
                              double exchangeRate) {

        this.amount = amount;
        this.targetCurrency = targetCurrency;
        this.exchangeRate = exchangeRate;

        this.convertedAmount = amount * exchangeRate;
    }

    public double getAmount() {
        return amount;
    }

    public String getTargetCurrency() {
        return targetCurrency;
    }

    public double getExchangeRate() {
        return exchangeRate;
    }

    public double getConvertedAmount() {
        return convertedAmount;
    }

    public String getFormattedResult() {

        return String.format(
                Locale.US,
                "%.2f USD = %.2f %s",
                amount,
                convertedAmount,
                targetCurrency
        );
    }
}
