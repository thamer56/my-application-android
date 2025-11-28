package com.votrepackage;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.votrepackage.database.DatabaseHelper;

public class AuthActivity extends AppCompatActivity {

    private static final String TAG = "AuthActivity";
    private SwitchMaterial switchMode;
    private TextInputEditText editEmail, editPassword, editPasswordConfirm;
    private DatabaseHelper databaseHelper;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        Log.d(TAG, "AuthActivity créé");

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupSwitchListener();
        setupAuthButton();
        setupForgotPassword();

        testAllComponents();
    }

    private void testAllComponents() {
        try {
            Class.forName("com.votrepackage.ProductsActivity");
            Log.d(TAG, "✅ ProductsActivity trouvé");

            int layoutId = getResources().getIdentifier("activity_products", "layout", getPackageName());
            if (layoutId != 0) {
                Log.d(TAG, "✅ activity_products.xml trouvé");
                Toast.makeText(this, "Tous les tests OK - Prêt!", Toast.LENGTH_SHORT).show();
            } else {
                Log.e(TAG, "❌ activity_products.xml INTROUVABLE");
            }

        } catch (ClassNotFoundException e) {
            Log.e(TAG, "❌ ProductsActivity introuvable", e);
            Toast.makeText(this, "ERREUR: ProductsActivity introuvable", Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        switchMode = findViewById(R.id.auth_switch_mode);
        editEmail = findViewById(R.id.auth_email);
        editPassword = findViewById(R.id.auth_password);
        editPasswordConfirm = findViewById(R.id.auth_password_confirm);
        updateUIForMode();
    }

    private void setupSwitchListener() {
        if (switchMode != null) {
            switchMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                isLoginMode = !isChecked;
                updateUIForMode();
            });
        }
    }

    private void updateUIForMode() {
        if (editPasswordConfirm != null) {
            editPasswordConfirm.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
        }

        View layout = findViewById(R.id.auth_password_confirm_layout);
        if (layout != null) {
            layout.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
        }

        View authButton = findViewById(R.id.auth_action_btn);
        if (authButton instanceof TextView) {
            ((TextView) authButton).setText(isLoginMode ? "Se connecter" : "S'inscrire");
        }
    }

    private void setupAuthButton() {
        View authButton = findViewById(R.id.auth_action_btn);
        if (authButton != null) {
            authButton.setOnClickListener(v -> {
                if (validateInputs()) {
                    if (isLoginMode) {
                        loginUser();
                    } else {
                        registerUser();
                    }
                }
            });
        }
    }

    private void loginUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (databaseHelper.checkUserCredentials(email, password)) {
            String fullname = databaseHelper.getUserFullname(email);
            Toast.makeText(this, "Bienvenue " + fullname + "!", Toast.LENGTH_SHORT).show();
            navigateToProducts();
        } else {
            showError("Email ou mot de passe incorrect");
        }
    }

    private void registerUser() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();
        String confirmPassword = editPasswordConfirm.getText().toString().trim();

        if (!password.equals(confirmPassword)) {
            showError("Les mots de passe ne correspondent pas");
            return;
        }

        if (databaseHelper.checkEmailExists(email)) {
            showError("Cet email est déjà utilisé");
            return;
        }

        boolean success = databaseHelper.addUser(email, password, email);

        if (success) {
            Toast.makeText(this, "Compte créé avec succès!", Toast.LENGTH_SHORT).show();
            navigateToProducts();
        } else {
            showError("Erreur lors de la création du compte");
        }
    }

    private boolean validateInputs() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (email.isEmpty()) {
            showError("Veuillez entrer votre email");
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Veuillez entrer un email valide");
            return false;
        }

        if (password.isEmpty()) {
            showError("Veuillez entrer votre mot de passe");
            return false;
        }

        if (password.length() < 6) {
            showError("Le mot de passe doit contenir au moins 6 caractères");
            return false;
        }

        if (!isLoginMode) {
            String confirmPassword = editPasswordConfirm.getText().toString().trim();
            if (confirmPassword.isEmpty()) {
                showError("Veuillez confirmer votre mot de passe");
                return false;
            }
            if (!password.equals(confirmPassword)) {
                showError("Les mots de passe ne correspondent pas");
                return false;
            }
        }

        hideError();
        return true;
    }
    // TEST MANUEL - Appeler cette méthode directement pour tester
    private void testNavigation() {
        Log.d(TAG, "=== TEST MANUEL ===");
        navigateToProducts();
    }

    // Appelez cette méthode temporairement depuis onCreate ou un bouton de test
    private void navigateToProducts() {
        try {
            Intent intent = new Intent(AuthActivity.this, ProductsActivity.class);
            intent.putExtra("source", "AuthActivity");
            intent.putExtra("timestamp", System.currentTimeMillis());

            startActivity(intent);
            Toast.makeText(this, "Redirection...", Toast.LENGTH_SHORT).show();

            new Handler().postDelayed(() -> {
                finish();
            }, 500);

        } catch (Exception e) {
            Log.e(TAG, "ERREUR Navigation: " + e.getMessage(), e);
            Toast.makeText(this, "ERREUR: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showError(String message) {
        View errorLayout = findViewById(R.id.auth_error_text);
        if (errorLayout instanceof TextView) {
            ((TextView) errorLayout).setText(message);
            errorLayout.setVisibility(View.VISIBLE);
        } else {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void hideError() {
        View errorLayout = findViewById(R.id.auth_error_text);
        if (errorLayout != null) {
            errorLayout.setVisibility(View.GONE);
        }
    }

    private void setupForgotPassword() {
        View forgotPassword = findViewById(R.id.auth_forgot_password);
        if (forgotPassword != null) {
            forgotPassword.setOnClickListener(v -> {
                Toast.makeText(this, "Fonctionnalité à implémenter", Toast.LENGTH_SHORT).show();
            });
        }
    }
}