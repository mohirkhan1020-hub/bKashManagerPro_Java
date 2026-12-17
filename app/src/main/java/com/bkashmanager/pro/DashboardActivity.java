package com.bkashmanager.pro;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private PrefsManager prefs;
    private TextView tvLifetimeTurnover, tvTotalDue, tvActiveLenden, tvTotalPaid, tvActiveUsers, tvLiveStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        prefs = new PrefsManager(this);
        tvLifetimeTurnover = findViewById(R.id.tvLifetimeTurnover);
        tvTotalDue = findViewById(R.id.tvTotalDue);
        tvActiveLenden = findViewById(R.id.tvActiveLenden);
        tvTotalPaid = findViewById(R.id.tvTotalPaid);
        tvActiveUsers = findViewById(R.id.tvActiveUsers);
        tvLiveStatus = findViewById(R.id.tvLiveStatus);

        Button btnRateCalc = findViewById(R.id.btnRateCalc);
        btnRateCalc.setOnClickListener(v -> showKdCalculatorDialog());

        findViewById(R.id.navAddUser).setOnClickListener(v ->
                startActivity(new Intent(this, AddUserActivity.class)));
        findViewById(R.id.navTrans).setOnClickListener(v ->
                startActivity(new Intent(this, TransactionsActivity.class)));
        findViewById(R.id.navLog).setOnClickListener(v ->
                startActivity(new Intent(this, ActivityLogActivity.class)));
        findViewById(R.id.navSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        JSONArray users = prefs.getUsers();
        double totalLenden = 0.0;
        double totalPaid = 0.0;

        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u != null) {
                totalLenden += u.optDouble("lenden", 0.0);
                totalPaid += u.optDouble("paid", 0.0);
            }
        }
        double totalDue = Math.max(0.0, totalLenden - totalPaid);

        tvLifetimeTurnover.setText(String.format(Locale.getDefault(), "৳%.2f", prefs.getLifetimeTurnover()));
        tvTotalDue.setText(String.format(Locale.getDefault(), "৳%.2f", totalDue));
        tvActiveLenden.setText(String.format(Locale.getDefault(), "৳%.2f", totalLenden));
        tvTotalPaid.setText(String.format(Locale.getDefault(), "৳%.2f", totalPaid));
        tvActiveUsers.setText(String.valueOf(users.length()));
        tvLiveStatus.setText(prefs.hasFirebaseConfig() ? "Live Cloud" : "Offline Ready");
    }

    private void showKdCalculatorDialog() {
        final EditText inputBdt = new EditText(this);
        inputBdt.setHint("BD Taka লিখুন (যেমন 1500)");
        inputBdt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        final TextView tvResult = new TextView(this);
        tvResult.setPadding(32, 24, 32, 8);
        tvResult.setText("0.000 KD (1 KD = 400 ৳)");

        inputBdt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    double bdt = Double.parseDouble(s.toString().trim());
                    double kd = bdt / 400.0;
                    tvResult.setText(String.format(Locale.getDefault(), "%.3f KD", kd));
                } catch (Exception e) {
                    tvResult.setText("0.000 KD");
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(40, 24, 40, 16);
        box.addView(inputBdt);
        box.addView(tvResult);

        new AlertDialog.Builder(this)
                .setTitle("অটো রেট ও KD হিসাব")
                .setView(box)
                .setPositiveButton("Close", null)
                .show();
    }
}
