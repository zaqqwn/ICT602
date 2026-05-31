package com.example.petrolcostcalculator;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {

    private Spinner spinnerPetrolType;
    private Spinner spinnerEligibility;
    private EditText edtPetrolPrice;
    private EditText edtFuelUsage;

    private TextView txtTotalCost;
    private TextView txtBudiRebate;
    private TextView txtTotalSaving;
    private TextView txtNote;
    private TextView txtGithubUrl;

    private LinearLayout homeSection;
    private LinearLayout aboutSection;

    private Button btnHome;
    private Button btnAbout;
    private Button btnCalculate;
    private Button btnClear;

    private static final double BUDI_SUBSIDY_RATE = 1.99;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        connectViews();
        setupSpinners();
        setupNavigation();
        setupButtons();
        setupGithubLink();
    }

    private void connectViews() {
        spinnerPetrolType = findViewById(R.id.spinnerPetrolType);
        spinnerEligibility = findViewById(R.id.spinnerEligibility);

        edtPetrolPrice = findViewById(R.id.edtPetrolPrice);
        edtFuelUsage = findViewById(R.id.edtFuelUsage);

        txtTotalCost = findViewById(R.id.txtTotalCost);
        txtBudiRebate = findViewById(R.id.txtBudiRebate);
        txtTotalSaving = findViewById(R.id.txtTotalSaving);
        txtNote = findViewById(R.id.txtNote);
        txtGithubUrl = findViewById(R.id.txtGithubUrl);

        homeSection = findViewById(R.id.homeSection);
        aboutSection = findViewById(R.id.aboutSection);

        btnHome = findViewById(R.id.btnHome);
        btnAbout = findViewById(R.id.btnAbout);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnClear = findViewById(R.id.btnClear);
    }

    private void setupSpinners() {
        String[] petrolTypes = {"RON95", "RON97", "Diesel"};

        ArrayAdapter<String> petrolAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                petrolTypes
        );

        petrolAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPetrolType.setAdapter(petrolAdapter);

        String[] eligibilityOptions = {"Yes", "No"};

        ArrayAdapter<String> eligibilityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                eligibilityOptions
        );

        eligibilityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEligibility.setAdapter(eligibilityAdapter);
    }

    private void setupNavigation() {
        btnHome.setOnClickListener(v -> {
            homeSection.setVisibility(View.VISIBLE);
            aboutSection.setVisibility(View.GONE);
        });

        btnAbout.setOnClickListener(v -> {
            homeSection.setVisibility(View.GONE);
            aboutSection.setVisibility(View.VISIBLE);
        });
    }

    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> calculatePetrolCost());
        btnClear.setOnClickListener(v -> clearFields());
    }

    private void setupGithubLink() {
        txtGithubUrl.setOnClickListener(v -> {
            String url = txtGithubUrl.getText().toString().trim();

            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                Toast.makeText(this, "Invalid GitHub URL.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });
    }

    private void calculatePetrolCost() {
        String petrolType = spinnerPetrolType.getSelectedItem().toString();
        String eligibility = spinnerEligibility.getSelectedItem().toString();

        String priceText = edtPetrolPrice.getText().toString().trim();
        String usageText = edtFuelUsage.getText().toString().trim();

        if (priceText.isEmpty()) {
            Toast.makeText(this, "Please enter petrol price per liter.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (usageText.isEmpty()) {
            Toast.makeText(this, "Please enter fuel usage in liters.", Toast.LENGTH_SHORT).show();
            return;
        }

        double petrolPrice;
        double fuelUsage;

        try {
            petrolPrice = Double.parseDouble(priceText);
            fuelUsage = Double.parseDouble(usageText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (petrolPrice <= 0) {
            Toast.makeText(this, "Petrol price must be more than 0.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fuelUsage <= 0) {
            Toast.makeText(this, "Fuel usage must be more than 0.", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalPetrolCost = fuelUsage * petrolPrice;
        double budiRebate = 0.0;

        if (petrolType.equals("RON95") && eligibility.equals("Yes")) {
            budiRebate = fuelUsage * BUDI_SUBSIDY_RATE;
        }

        /*
         The assignment sample uses:
         Total Saving = Total Petrol Cost - BUDI Rebate

         This value is also the final payable amount after rebate.
        */
        double totalSaving = totalPetrolCost - budiRebate;
        double finalPayableAmount = totalPetrolCost - budiRebate;

        txtTotalCost.setText(String.format(Locale.getDefault(),
                "Total Petrol Cost: RM%.2f", totalPetrolCost));

        txtBudiRebate.setText(String.format(Locale.getDefault(),
                "BUDI Rebate: RM%.2f", budiRebate));

        txtTotalSaving.setText(String.format(Locale.getDefault(),
                "Total Saving: RM%.2f", totalSaving));

        if (!petrolType.equals("RON95")) {
            txtNote.setText("Note: BUDI MADANI rebate is only applied for eligible RON95 users.");
        } else if (eligibility.equals("No")) {
            txtNote.setText("Note: User is not eligible for BUDI MADANI rebate.");
        } else {
            txtNote.setText("Note: BUDI MADANI rebate applied at RM1.99 per liter for RON95.");
        }
    }

    private void clearFields() {
        edtPetrolPrice.setText("");
        edtFuelUsage.setText("");

        spinnerPetrolType.setSelection(0);
        spinnerEligibility.setSelection(0);

        txtTotalCost.setText("Total Petrol Cost: RM0.00");
        txtBudiRebate.setText("BUDI Rebate: RM0.00");
        txtTotalSaving.setText("Total Saving: RM0.00");
        txtNote.setText("");
    }
}