package com.example.campus_bike_rack_locator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private final BikeRackRepository repo = new BikeRackRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        EditText first = findViewById(R.id.firstNameField);
        EditText last = findViewById(R.id.lastNameField);
        EditText username = findViewById(R.id.emailAddressField);
        EditText password = findViewById(R.id.passwordField);
        Button signUp = findViewById(R.id.signup_button);

        // Back arrow (top left): return to the login screen.
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            // If Login is already open behind this screen, reuse it instead of stacking a copy.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        signUp.setOnClickListener(v -> {
            signUp.setEnabled(false);
            repo.register(first.getText().toString(), last.getText().toString(),
                    username.getText().toString(), password.getText().toString(),
                    new BikeRackRepository.Callback() {
                        @Override
                        public void onSuccess() {
                            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        }

                        @Override
                        public void onError(String message) {
                            signUp.setEnabled(true);
                            Toast.makeText(SignUpActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}