package lk.techict.taskmate;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    TextView tvProfileName, tvProfileEmail, tvUsername, tvEmail, tvInitials;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvInitials = findViewById(R.id.tvInitials);

        loadUserInfo();

        findViewById(R.id.btnEditInfo).setOnClickListener(v -> showEditDialog());
        findViewById(R.id.btnSignOut).setOnClickListener(v -> showSignOutDialog());

        findViewById(R.id.navTasks).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.navAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        findViewById(R.id.navProfile).setOnClickListener(v -> {
        });
    }

    void loadUserInfo() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) return;

        String email = user.getEmail();

        tvProfileEmail.setText(email);
        tvEmail.setText(email);

        tvProfileName.setText("Loading...");
        tvUsername.setText("Loading...");
        tvInitials.setText("U");

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString("username");

                        if (username != null && !username.trim().isEmpty()) {
                            setUsernameUI(username);
                        } else {
                            setUsernameUI("User");
                        }
                    } else {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("username", "User");
                        userMap.put("email", email);

                        db.collection("users")
                                .document(user.getUid())
                                .set(userMap, SetOptions.merge())
                                .addOnSuccessListener(unused -> setUsernameUI("User"));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show());
    }

    void setUsernameUI(String username) {
        tvProfileName.setText(username);
        tvUsername.setText(username);

        if (!username.isEmpty()) {
            tvInitials.setText(username.substring(0, 1).toUpperCase());
        }
    }

    void showEditDialog() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentEmail = user.getEmail();
        String currentUsername = tvUsername.getText().toString();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundResource(R.drawable.card_white);
        layout.setPadding(48, 48, 48, 48);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_edit);
        icon.setColorFilter(0xFF1A56DB);

        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(50, 50);
        iconParams.setMargins(0, 0, 16, 0);
        icon.setLayoutParams(iconParams);

        TextView title = new TextView(this);
        title.setText("Edit");
        title.setTextSize(22);
        title.setTextColor(0xFF003D82);
        title.setTypeface(null, Typeface.BOLD);

        titleRow.addView(icon);
        titleRow.addView(title);
        layout.addView(titleRow);

        TextView lblUsername = new TextView(this);
        lblUsername.setText("Username");
        lblUsername.setTextColor(0xFF1565C0);
        lblUsername.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams labelParams1 =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams1.setMargins(0, 24, 0, 8);
        lblUsername.setLayoutParams(labelParams1);
        layout.addView(lblUsername);

        EditText etUsername = new EditText(this);
        etUsername.setText(currentUsername);
        etUsername.setTextSize(14);
        etUsername.setBackground(getResources().getDrawable(
                R.drawable.input_border_top_bottom, null));
        etUsername.setPadding(24, 0, 24, 0);

        LinearLayout.LayoutParams inputParams1 =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        120);
        etUsername.setLayoutParams(inputParams1);
        layout.addView(etUsername);

        TextView lblEmail = new TextView(this);
        lblEmail.setText("Email");
        lblEmail.setTextColor(0xFF1565C0);
        lblEmail.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams labelParams2 =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams2.setMargins(0, 24, 0, 8);
        lblEmail.setLayoutParams(labelParams2);
        layout.addView(lblEmail);

        EditText etEmail = new EditText(this);
        etEmail.setText(currentEmail);
        etEmail.setTextSize(14);
        etEmail.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etEmail.setBackground(getResources().getDrawable(
                R.drawable.input_border_top_bottom, null));
        etEmail.setPadding(24, 0, 24, 0);

        LinearLayout.LayoutParams inputParams2 =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        120);
        etEmail.setLayoutParams(inputParams2);
        layout.addView(etEmail);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);

        LinearLayout.LayoutParams btnRowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        btnRowParams.setMargins(0, 32, 0, 0);
        btnRow.setLayoutParams(btnRowParams);

        TextView btnCancel = new TextView(this);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF1A56DB);
        btnCancel.setTextSize(14);
        btnCancel.setTypeface(null, Typeface.BOLD);
        btnCancel.setPadding(24, 20, 24, 20);

        TextView btnOk = new TextView(this);
        btnOk.setText("OK");
        btnOk.setTextColor(0xFFFFFFFF);
        btnOk.setTextSize(14);
        btnOk.setTypeface(null, Typeface.BOLD);
        btnOk.setBackgroundResource(R.drawable.btn_blue_rounded);
        btnOk.setPadding(48, 20, 48, 20);

        LinearLayout.LayoutParams okParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        okParams.setMargins(16, 0, 0, 0);
        btnOk.setLayoutParams(okParams);

        btnRow.addView(btnCancel);
        btnRow.addView(btnOk);
        layout.addView(btnRow);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(layout)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOk.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (username.isEmpty()) {
                etUsername.setError("Enter username");
                return;
            }

            if (email.isEmpty()) {
                etEmail.setError("Enter email");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter valid email");
                return;
            }

            FirebaseUser currentUser = auth.getCurrentUser();

            if (currentUser == null) {
                Toast.makeText(ProfileActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                return;
            }

            String oldEmail = currentUser.getEmail();

            if (oldEmail == null) {
                Toast.makeText(ProfileActivity.this, "Current email not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("username", username);
            userMap.put("email", oldEmail);

            db.collection("users")
                    .document(currentUser.getUid())
                    .set(userMap, SetOptions.merge())
                    .addOnSuccessListener(unused -> {

                        setUsernameUI(username);

                        if (oldEmail.equals(email)) {
                            Toast.makeText(
                                    ProfileActivity.this,
                                    "Username updated successfully",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {
                            dialog.dismiss();
                            showPasswordConfirmDialog(currentUser, oldEmail, email);
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    ProfileActivity.this,
                                    "Username update failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show());
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            android.view.WindowManager.LayoutParams params =
                    dialog.getWindow().getAttributes();

            float density = getResources().getDisplayMetrics().density;
            params.width = (int) (312 * density);

            dialog.getWindow().setAttributes(params);
        }
    }

    void showPasswordConfirmDialog(FirebaseUser currentUser, String oldEmail, String newEmail) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundResource(R.drawable.card_white);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("Confirm Password");
        title.setTextSize(22);
        title.setTextColor(0xFF003D82);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView label = new TextView(this);
        label.setText("Current Password");
        label.setTextColor(0xFF1565C0);
        label.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams.setMargins(0, 24, 0, 8);
        label.setLayoutParams(labelParams);
        layout.addView(label);

        EditText etPassword = new EditText(this);
        etPassword.setHint("Enter current password");
        etPassword.setTextSize(14);
        etPassword.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPassword.setBackground(getResources().getDrawable(
                R.drawable.input_border_top_bottom, null));
        etPassword.setPadding(24, 0, 24, 0);

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        120);
        etPassword.setLayoutParams(inputParams);
        layout.addView(etPassword);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);

        LinearLayout.LayoutParams btnRowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        btnRowParams.setMargins(0, 32, 0, 0);
        btnRow.setLayoutParams(btnRowParams);

        TextView btnCancel = new TextView(this);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF1A56DB);
        btnCancel.setTextSize(14);
        btnCancel.setTypeface(null, Typeface.BOLD);
        btnCancel.setPadding(24, 20, 24, 20);

        TextView btnOk = new TextView(this);
        btnOk.setText("OK");
        btnOk.setTextColor(0xFFFFFFFF);
        btnOk.setTextSize(14);
        btnOk.setTypeface(null, Typeface.BOLD);
        btnOk.setBackgroundResource(R.drawable.btn_blue_rounded);
        btnOk.setPadding(48, 20, 48, 20);

        LinearLayout.LayoutParams okParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        okParams.setMargins(16, 0, 0, 0);
        btnOk.setLayoutParams(okParams);

        btnRow.addView(btnCancel);
        btnRow.addView(btnOk);
        layout.addView(btnRow);

        AlertDialog passwordDialog = new AlertDialog.Builder(this)
                .setView(layout)
                .create();

        btnCancel.setOnClickListener(v -> passwordDialog.dismiss());

        btnOk.setOnClickListener(v -> {
            String password = etPassword.getText().toString().trim();

            if (password.isEmpty()) {
                etPassword.setError("Enter current password");
                return;
            }

            AuthCredential credential =
                    EmailAuthProvider.getCredential(oldEmail, password);

            currentUser.reauthenticate(credential)
                    .addOnCompleteListener(authTask -> {

                        if (authTask.isSuccessful()) {

                            currentUser.verifyBeforeUpdateEmail(newEmail)
                                    .addOnCompleteListener(task -> {

                                        if (task.isSuccessful()) {

                                            Toast.makeText(
                                                    ProfileActivity.this,
                                                    "Verification link sent. Please verify your new email and login again.",
                                                    Toast.LENGTH_LONG
                                            ).show();

                                            passwordDialog.dismiss();

                                            auth.signOut();

                                            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);
                                            finish();

                                        } else {
                                            Toast.makeText(
                                                    ProfileActivity.this,
                                                    task.getException() != null
                                                            ? task.getException().getMessage()
                                                            : "Email update failed",
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }
                                    });

                        } else {
                            etPassword.setError("Incorrect password");
                            Toast.makeText(
                                    ProfileActivity.this,
                                    "Current password is incorrect",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        passwordDialog.show();

        if (passwordDialog.getWindow() != null) {
            passwordDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            android.view.WindowManager.LayoutParams params =
                    passwordDialog.getWindow().getAttributes();

            float density = getResources().getDisplayMetrics().density;
            params.width = (int) (312 * density);

            passwordDialog.getWindow().setAttributes(params);
        }
    }

    void showSignOutDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundResource(R.drawable.card_white);
        layout.setPadding(48, 48, 48, 48);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_signout);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(100, 100);
        iconParams.gravity = Gravity.CENTER_HORIZONTAL;
        iconParams.setMargins(0, 0, 0, 8);
        icon.setLayoutParams(iconParams);
        layout.addView(icon);

        TextView titleText = new TextView(this);
        titleText.setText("Sign out?");
        titleText.setTextSize(24);
        titleText.setTextColor(0xFF1A1A2E);
        titleText.setGravity(Gravity.CENTER);
        titleText.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 0, 0, 8);
        titleText.setLayoutParams(titleParams);
        layout.addView(titleText);

        TextView message = new TextView(this);
        message.setText("Really want to sign out?");
        message.setTextSize(13);
        message.setTextColor(0xFF6B7280);
        message.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        msgParams.setMargins(0, 0, 0, 24);
        message.setLayoutParams(msgParams);
        layout.addView(message);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);
        btnRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView btnCancel = new TextView(this);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF1A56DB);
        btnCancel.setTextSize(14);
        btnCancel.setTypeface(null, Typeface.BOLD);
        btnCancel.setPadding(24, 20, 24, 20);

        TextView btnOk = new TextView(this);
        btnOk.setText("OK");
        btnOk.setTextColor(0xFFFFFFFF);
        btnOk.setTextSize(14);
        btnOk.setTypeface(null, Typeface.BOLD);
        btnOk.setBackgroundResource(R.drawable.btn_red_rounded);
        btnOk.setPadding(50, 20, 50, 20);

        LinearLayout.LayoutParams okParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        okParams.setMargins(16, 0, 0, 0);
        btnOk.setLayoutParams(okParams);

        btnRow.addView(btnCancel);
        btnRow.addView(btnOk);
        layout.addView(btnRow);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(layout)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOk.setOnClickListener(v -> {
            auth.signOut();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            android.view.WindowManager.LayoutParams params =
                    dialog.getWindow().getAttributes();

            float density = getResources().getDisplayMetrics().density;
            params.width = (int) (312 * density);

            dialog.getWindow().setAttributes(params);
        }
    }
}