package appinventor.ai_unirase.UniQR;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSpeed, editTextDistance;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textFuelBurnResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSpeed = findViewById(R.id.editTextSpeed);
        editTextDistance = findViewById(R.id.editTextDistance);
        btnCalculate = findViewById(R.id.btnCalculateFuelBurn);
        btnCopy = findViewById(R.id.btnCopyFuelBurn);
        btnShare = findViewById(R.id.btnShareFuelBurn);
        btnReset = findViewById(R.id.btnResetFuelBurn);
        resultCard = findViewById(R.id.resultCardFuelBurn);
        textFuelBurnResult = findViewById(R.id.textFuelBurnResult);

        resultCard.setVisibility(View.VISIBLE);
        textFuelBurnResult.setText("Fuel burn estimate will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateFuelBurn());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateFuelBurn() {
        String speedStr = editTextSpeed.getText().toString().trim();
        String distanceStr = editTextDistance.getText().toString().trim();

        if (speedStr.isEmpty() || distanceStr.isEmpty()) {
            Toast.makeText(this, "Enter speed and distance.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float speed = Float.parseFloat(speedStr);
            float distance = Float.parseFloat(distanceStr);

            if (speed < 0 || distance < 0) {
                resultText = "Speed & distance must be ≥0.";
            } else {
                float base = 0.06f;
                float factor = 0.002f;
                float over = speed > 60 ? (speed - 60) : 0;
                float rate = base + over * factor;
                float fuel = rate * distance;
                resultText = "Fuel Burn Estimate: " + String.format("%.2f", fuel) + " litres";
            }

            textFuelBurnResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Fuel Burn Estimate:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Fuel Burn Estimate:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textFuelBurnResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Fuel Burn Estimate:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FuelBurn Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Fuel Burn Estimate:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextSpeed.setText("");
        editTextDistance.setText("");
        resultText = "";
        textFuelBurnResult.setText("Fuel burn estimate will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}