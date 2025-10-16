package com.example.tb_application;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Button;
import android.app.AlertDialog;
import android.widget.TextView;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

public class ActivityPlanTrip extends AppCompatActivity {
    private final Map<String, Double> tripActivities = new LinkedHashMap<>();
    private boolean[] selectedActivities;
    private final List<String> selectedActivitiesList = new ArrayList<>();
    public Button selectActivitiesButton;
    private TextView selectedActivitiesText;
    private TextView totalBudgetTextView;
    private static final String PrEFS_NAME = "TripPrefs";
    private static final String KEY_TRIP_COUNT= "trip_count";
    public SharedPreferences prefs;
    private  int  previousTrips = 0;

    public TextView discountTextView;

    public Button SubmitTripButton;

    private double lastSubtotal=0;
    private double lastDiscount=0;
    private double lastTotal =0;


    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_plan_trip);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs= getSharedPreferences(PrEFS_NAME, Context.MODE_PRIVATE);
        previousTrips = prefs.getInt(KEY_TRIP_COUNT,0);



        TextInputEditText startDateEditText = findViewById(R.id.inputStartDate);
        TextInputEditText endDateEditText = findViewById(R.id.inputEndDate);

        discountTextView = findViewById(R.id.discountView);

        SubmitTripButton= findViewById(R.id.submitTripButton);
        SubmitTripButton.setOnClickListener(v->
        {
            previousTrips++;

            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(KEY_TRIP_COUNT,previousTrips);
            editor.apply();

            launchBudgetSummary(lastSubtotal, lastDiscount,lastTotal);
        });

        startDateEditText.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Start Date").build();
            datePicker.show(getSupportFragmentManager(), "MATERIAL_DATE_PICKER");
            datePicker.addOnPositiveButtonClickListener(selection ->
                    startDateEditText.setText(datePicker.getHeaderText())
            );
        });

        endDateEditText.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select End Date").build();
            datePicker.show(getSupportFragmentManager(), "MATERIAL_DATE_PICKER");
            datePicker.addOnPositiveButtonClickListener(selection ->
                    endDateEditText.setText(datePicker.getHeaderText())
            );
        });

        LinearLayout expenseContainer = findViewById(R.id.expensesContainer);
        Button addExpenseButton = findViewById(R.id.addExpenseButton);

        addExpenseButton.setOnClickListener(v -> {
            LinearLayout expenseRow = new LinearLayout(this);
            expenseRow.setOrientation(LinearLayout.HORIZONTAL);
            expenseRow.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            expenseRow.setPadding(0, 10, 0, 10);

            //The expense name input
            TextInputLayout nameInputLayout = new TextInputLayout(this);
            nameInputLayout.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            nameInputLayout.setHint("Expense Name");
            TextInputEditText nameEdittext = new TextInputEditText(this);
            nameEdittext.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            nameEdittext.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            nameInputLayout.addView(nameEdittext);

            //The expense amount input
            TextInputLayout amountInputLayout = new TextInputLayout(this);
            amountInputLayout.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            amountInputLayout.setHint("Amount ($)");
            amountInputLayout.setBoxStrokeColor(ContextCompat.getColor(this, android.R.color.white));
            amountInputLayout.setHintTextColor(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.white)));
            TextInputEditText amountEditText = new TextInputEditText(this);
            amountEditText.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            amountEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            amountEditText.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            amountInputLayout.addView(amountEditText);

            // Adding the input to the row
            expenseRow.addView(nameInputLayout);
            expenseRow.addView(amountInputLayout);

            // Adding a row to the container
            expenseContainer.addView(expenseRow);
        });


        tripActivities.put("Sightseeing", 500.0);
        tripActivities.put("Hiking", 300.0);
        tripActivities.put("Dining", 700.0);
        tripActivities.put("Museum Tours", 400.0);

        selectActivitiesButton = findViewById(R.id.selectActivitiesButton);
        selectedActivitiesText = findViewById(R.id.selectedActivitiesText);
        totalBudgetTextView = findViewById(R.id.totalBudgetView);

        String[] activitiesArray = tripActivities.keySet().toArray(new String[0]);
        selectedActivities = new boolean[activitiesArray.length];

        selectActivitiesButton.setOnClickListener(v ->
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Activities");
            builder.setMultiChoiceItems(activitiesArray, selectedActivities,
                    (dialog, which, isChecked) -> selectedActivities[which] = isChecked);
            builder.setPositiveButton("OK", (dialog, which) ->
            {
                selectedActivitiesList.clear();
                for (int i = 0; i < selectedActivities.length; i++) {
                    if (selectedActivities[i])
                    {
                        selectedActivitiesList.add(activitiesArray[i]);
                    }
                }
                selectedActivitiesText.setText(selectedActivitiesList.isEmpty() ?
                        "No activities selected" : "Selected: " + String.join(", ", selectedActivitiesList));
                updateTotalBudget();
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }
    private void updateTotalBudget()
    {
        double subtotal = 0;

        for (int i = 0; i < selectedActivities.length; i++)
        {
            if (selectedActivities[i])
            {
                String activity = (String) tripActivities.keySet().toArray()[i];
                Double cost = tripActivities.get(activity);
                if(cost != null)
                {
                    subtotal += cost;
                }
            }
        }
        LinearLayout expenseContainer = findViewById(R.id.expensesContainer);

        for (int i = 0; i < expenseContainer.getChildCount(); i++) {
            LinearLayout expenseRow = (LinearLayout) expenseContainer.getChildAt(i);
            TextInputLayout amountLayout = (TextInputLayout) expenseRow.getChildAt(1);
            TextInputEditText amountEditText = (TextInputEditText) amountLayout.getEditText();

            if (amountEditText != null)
            {
                CharSequence charSeq = amountEditText.getText();
                String amountStr = (charSeq != null) ? charSeq.toString() : "";
                if (!amountStr.isEmpty())
                {
                    try
                    {
                        subtotal += Double.parseDouble(amountStr);
                    } catch (NumberFormatException e) {
                        //this is empty
                    }
                }
            }
            double discount =0;
            if (previousTrips >=3)
            {
                discount = subtotal*0.10;
            }
            double total = subtotal - discount;
            totalBudgetTextView.setText(String.format(Locale.getDefault(),"Total Budget: $%.2f", total));

            lastSubtotal = subtotal;
            lastDiscount = discount;
            lastTotal = total;
        }
    }
    private void launchBudgetSummary(double subtotal, double discount, double total)
    {

        Intent intent = new Intent(this, BudgetSummaryActivity.class);
        intent.putExtra("subtotal", subtotal);
        intent.putExtra("discount", discount);
        intent.putExtra("total", total);
        startActivity(intent);
    }
}







