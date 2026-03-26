package com.example.offlinepay;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class SetupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_setup);

        EditText edtName = findViewById(R.id.edtName);
        EditText edtAccNo = findViewById(R.id.edtAccNo);
        EditText edtUpiId = findViewById(R.id.edtUpiId);
        Button btn = findViewById(R.id.btnSave);

        btn.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String accNo = edtAccNo.getText().toString().trim();
            String upiId = edtUpiId.getText().toString().trim();
            
            if (name.isEmpty() || accNo.isEmpty() || upiId.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            getSharedPreferences("wallet", MODE_PRIVATE)
                    .edit()
                    .putString("name", name)
                    .putString("accNo", accNo)
                    .putString("upiId", upiId)
                    .apply();

            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
