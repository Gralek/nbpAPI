package com.example.nbp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    EditText plnInput;
    Spinner walutySpinner;
    Button przeliczBtn;
    TextView result, date;

    OkHttpClient client = new OkHttpClient();

    String[] waluta = {"USD", "EUR", "GBP"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        plnInput = findViewById(R.id.amountInput);
        walutySpinner = findViewById(R.id.currencySpinner);
        przeliczBtn = findViewById(R.id.convertBtn);
        result = findViewById(R.id.resultText);
        date = findViewById(R.id.dateText);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, waluta);
        walutySpinner.setAdapter(adapter);

        przeliczBtn.setOnClickListener(v -> fetchData());
    }

    private void fetchData() {

        String amountStr = plnInput.getText().toString();

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Podaj kwotę w PLN", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        String selectedCurrency = walutySpinner.getSelectedItem().toString();

        new Thread(() -> {
            try {
                Request request = new Request.Builder()
                        .url("http://api.nbp.pl/api/exchangerates/tables/A/?format=json")
                        .build();

                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    throw new IOException("Błąd API");
                }

                String jsonData = response.body().string();

                JSONArray array = new JSONArray(jsonData);
                JSONObject table = array.getJSONObject(0);

                String date = table.getString("effectiveDate");
                JSONArray rates = table.getJSONArray("rates");

                double kurs = 0;

                for (int i = 0; i < rates.length(); i++) {
                    JSONObject currency = rates.getJSONObject(i);

                    if (currency.getString("code").equals(selectedCurrency)) {
                        kurs = currency.getDouble("mid");
                        break;
                    }
                }

                double result = amount / kurs;

                runOnUiThread(() -> {
                    this.result.setText("PLN: " + amount + "\n" + selectedCurrency + ": " + String.format("%.2f", result));
                    this.date.setText("Data kursu: " + date);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    result.setText("Błąd połączenia!");
                });
            }
        }).start();
    }
}