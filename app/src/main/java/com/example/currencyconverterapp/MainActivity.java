package com.example.currencyconverterapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText amountInput;
    Spinner currencySpinner;
    Button convertButton, clearButton;
    TextView exchangeRateText, convertedAmountText;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        amountInput = findViewById(R.id.amountInput);
        currencySpinner = findViewById(R.id.currencySpinner);
        convertButton = findViewById(R.id.convertButton);
        clearButton = findViewById(R.id.clearButton);
        exchangeRateText = findViewById(R.id.exchangeRateText);
        convertedAmountText = findViewById(R.id.convertedAmountText);
        progressBar = findViewById(R.id.progressBar);

        String[] currencies = {"EUR", "GBP"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                currencies
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        currencySpinner.setAdapter(adapter);

        convertButton.setOnClickListener(v -> {

            String input = amountInput.getText().toString().trim();

            if (input.isEmpty()) {
                amountInput.setError("Please enter an amount");
                return;
            }

            double amount;

            try {
                amount = Double.parseDouble(input);

                if (Double.isNaN(amount) ||
                        Double.isInfinite(amount) ||
                        amount <= 0) {

                    amountInput.setError("Enter a valid positive amount");
                    return;
                }

            } catch (NumberFormatException e) {
                amountInput.setError("Invalid amount");
                return;
            }

            String currency =
                    currencySpinner.getSelectedItem().toString();

            fetchExchangeRate(amount, currency);
        });

        clearButton.setOnClickListener(v -> {

            amountInput.setText("");
            exchangeRateText.setText("Exchange Rate: --");
            convertedAmountText.setText("Converted Amount: --");

            progressBar.setVisibility(View.GONE);

            Toast.makeText(
                    MainActivity.this,
                    "Fields cleared",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    private void fetchExchangeRate(double amount, String currency) {

        progressBar.setVisibility(View.VISIBLE);
        convertButton.setEnabled(false);

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(
                        "https://open.er-api.com/v6/latest/USD"
                );

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new Exception("Server connection failed");
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                connection.getInputStream()
                        )
                );

                StringBuilder response = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject jsonObject =
                        new JSONObject(response.toString());

                if (!jsonObject.getString("result").equals("success")) {
                    throw new Exception("API request failed");
                }

                JSONObject rates =
                        jsonObject.getJSONObject("rates");

                if (!rates.has(currency)) {
                    throw new Exception("Currency not available");
                }

                double exchangeRate = rates.getDouble(currency);

                if (exchangeRate <= 0 ||
                        Double.isNaN(exchangeRate) ||
                        Double.isInfinite(exchangeRate)) {
                    throw new Exception("Invalid exchange rate");
                }

                currencyConversion conversion =
                        new currencyConversion(
                                amount,
                                currency,
                                exchangeRate
                        );

                runOnUiThread(() -> {

                    progressBar.setVisibility(View.GONE);
                    convertButton.setEnabled(true);

                    exchangeRateText.setText(
                            String.format(
                                    Locale.US,
                                    "Exchange Rate: 1 USD = %.4f %s",
                                    conversion.getExchangeRate(),
                                    conversion.getTargetCurrency()
                            )
                    );

                    convertedAmountText.setText(
                            String.format(
                                    Locale.US,
                                    "Converted Amount: %.2f %s",
                                    conversion.getConvertedAmount(),
                                    conversion.getTargetCurrency()
                            )
                    );

                    Toast.makeText(
                            MainActivity.this,
                            "Conversion successful!",
                            Toast.LENGTH_SHORT
                    ).show();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    progressBar.setVisibility(View.GONE);
                    convertButton.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }
}
