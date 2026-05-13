package lk.techict.taskmate;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    TextView tvSuccess;
    Button btnBackToLogin, btnReset;
    EditText etEmailReset;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        auth = FirebaseAuth.getInstance();

        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        tvSuccess = findViewById(R.id.tvSuccess);
        etEmailReset = findViewById(R.id.etEmailReset);
        btnReset = findViewById(R.id.btnReset);

        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnReset.setOnClickListener(v -> {
            String email = etEmailReset.getText().toString().trim();

            if (email.isEmpty()) {
                etEmailReset.setError("Please enter your email");
                return;
            }

            auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            tvSuccess.setVisibility(View.VISIBLE);
                            btnReset.setEnabled(false);

                            new Handler().postDelayed(() -> {
                                Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
                                startActivity(intent);
                                finish();
                            }, 3000);

                        } else {
                            Toast.makeText(
                                    ForgotPasswordActivity.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });
    }
}