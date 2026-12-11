package com.example.unitconverter;

import android.os.Bundle;
import android.content.res.Configuration;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.text.DecimalFormat;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private Spinner categorySpinner, fromSpinner, toSpinner;
    private EditText inputValue;
    private Button convertButton, clearButton;
    private TextView resultText, swapButton, themeToggle;

    private final String[] categories = {
            "Length", "Mass", "Temperature", "Currency"
    };

    private final String[] lengthUnits = {
            "Meter", "Kilometer", "Centimeter", "Millimeter",
            "Mile", "Yard", "Foot", "Inch"
    };

    private final String[] weightUnits = {
            "Kilogram", "Gram", "Milligram",
            "Pound", "Ounce", "Tonne"
    };

    private final String[] temperatureUnits = {
            "Celsius", "Fahrenheit", "Kelvin"
    };

    private final String[] currencyUnits = {
            "USD", "EUR", "GBP", "CHF", "CAD", "ALL"
    };

    private final HashMap<String, Double> currencyRates = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        categorySpinner = findViewById(R.id.categorySpinner);
        fromSpinner = findViewById(R.id.fromSpinner);
        toSpinner = findViewById(R.id.toSpinner);

        inputValue = findViewById(R.id.inputValue);

        convertButton = findViewById(R.id.convertButton);
        clearButton = findViewById(R.id.clearButton);

        resultText = findViewById(R.id.resultText);
        swapButton = findViewById(R.id.swapButton);
        themeToggle = findViewById(R.id.themeToggle);

        currencyRates.put("USD", 1.0);
        currencyRates.put("EUR", 0.92);
        currencyRates.put("GBP", 0.79);
        currencyRates.put("CHF", 0.88);
        currencyRates.put("CAD", 1.36);
        currencyRates.put("ALL", 92.0);

        setupCategorySpinner();
        setupButtons();
        setupThemeToggle();
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateUnitSpinners(categories[position]);
                        resultText.setText("Your result will appear here");
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void updateUnitSpinners(String category) {

        String[] units;

        switch (category) {
            case "Mass":
                units = weightUnits;
                break;

            case "Temperature":
                units = temperatureUnits;
                break;

            case "Currency":
                units = currencyUnits;
                break;

            default:
                units = lengthUnits;
                break;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                units
        );

        adapter.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        fromSpinner.setAdapter(adapter);
        toSpinner.setAdapter(adapter);

        if (units.length > 1) {
            toSpinner.setSelection(1);
        }
    }

    private void setupButtons() {

        convertButton.setOnClickListener(v -> performConversion());

        clearButton.setOnClickListener(v -> {
            inputValue.setText("");
            resultText.setText("Your result will appear here");
        });

        swapButton.setOnClickListener(v -> {
            int fromPosition = fromSpinner.getSelectedItemPosition();
            int toPosition = toSpinner.getSelectedItemPosition();

            fromSpinner.setSelection(toPosition);
            toSpinner.setSelection(fromPosition);

            if (!inputValue.getText().toString().trim().isEmpty()) {
                performConversion();
            }
        });
    }

    private void performConversion() {

        String input = inputValue.getText().toString().trim();

        if (input.isEmpty()) {
            inputValue.setError("Please enter a value");
            return;
        }

        try {
            double value = Double.parseDouble(input);

            if (Double.isNaN(value) || Double.isInfinite(value)) {
                inputValue.setError("Please enter a valid number");
                return;
            }

            String category = categorySpinner.getSelectedItem().toString();
            String from = fromSpinner.getSelectedItem().toString();
            String to = toSpinner.getSelectedItem().toString();

            double result = convertValue(value, category, from, to);

            DecimalFormat formatter = new DecimalFormat("#,##0.######");

            resultText.setText(
                    formatter.format(value) + " " + from
                            + " = " + formatter.format(result) + " " + to
            );

        } catch (NumberFormatException e) {
            inputValue.setError("Please enter a valid number");
        }
    }

    private double convertValue(
            double value,
            String category,
            String from,
            String to) {

        if (from.equals(to)) {
            return value;
        }

        switch (category) {

            case "Length":
                return convertUsingBase(
                        value, from, to, getLengthFactors()
                );

            case "Mass":
                return convertUsingBase(
                        value, from, to, getWeightFactors()
                );

            case "Temperature":
                return convertTemperature(value, from, to);

            case "Currency":
                return value / currencyRates.get(from)
                        * currencyRates.get(to);

            default:
                return value;
        }
    }

    private HashMap<String, Double> getLengthFactors() {

        HashMap<String, Double> factors = new HashMap<>();

        factors.put("Meter", 1.0);
        factors.put("Kilometer", 1000.0);
        factors.put("Centimeter", 0.01);
        factors.put("Millimeter", 0.001);
        factors.put("Mile", 1609.344);
        factors.put("Yard", 0.9144);
        factors.put("Foot", 0.3048);
        factors.put("Inch", 0.0254);

        return factors;
    }

    private HashMap<String, Double> getWeightFactors() {

        HashMap<String, Double> factors = new HashMap<>();

        factors.put("Kilogram", 1.0);
        factors.put("Gram", 0.001);
        factors.put("Milligram", 0.000001);
        factors.put("Pound", 0.45359237);
        factors.put("Ounce", 0.028349523125);
        factors.put("Tonne", 1000.0);

        return factors;
    }
    private double convertUsingBase(
            double value,
            String from,
            String to,
            HashMap<String, Double> factors) {

        double baseValue = value * factors.get(from);

        return baseValue / factors.get(to);
    }

    private double convertTemperature(
            double value,
            String from,
            String to) {

        double celsius;

        switch (from) {
            case "Fahrenheit":
                celsius = (value - 32) * 5 / 9;
                break;

            case "Kelvin":
                celsius = value - 273.15;
                break;

            default:
                celsius = value;
                break;
        }

        switch (to) {
            case "Fahrenheit":
                return (celsius * 9 / 5) + 32;

            case "Kelvin":
                return celsius + 273.15;

            default:
                return celsius;
        }
    }


    private void setupThemeToggle() {

        updateThemeIcon();

        themeToggle.setOnClickListener(v -> {

            int currentNightMode =
                    getResources().getConfiguration().uiMode
                            & Configuration.UI_MODE_NIGHT_MASK;

            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                );
            } else {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                );
            }
        });
    }

    private void updateThemeIcon() {

        int currentNightMode =
                getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;

        if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            themeToggle.setText("☀");
        } else {
            themeToggle.setText("☾");
        }
    }

}
