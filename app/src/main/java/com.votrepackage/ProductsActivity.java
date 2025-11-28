package com.votrepackage;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.votrepackage.models.Product;
import com.votrepackage.utils.CartManager;

public class ProductsActivity extends AppCompatActivity {
    private static final String TAG = "ProductsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        Log.d(TAG, "ProductsActivity créée avec succès!");

        // Vérifier les données reçues
        String source = getIntent().getStringExtra("source");
        String userEmail = getIntent().getStringExtra("user_email");

        Log.d(TAG, "Source: " + source + ", Email: " + userEmail);

        Toast.makeText(this, "Bienvenue dans notre boutique beauté!", Toast.LENGTH_SHORT).show();

        setupProducts();
        setupSearch();
        setupCartButton();
    }

    private void setupProducts() {
        try {
            Log.d(TAG, "🔍 Configuration des produits...");

            // Liste de vos produits
            Product[] products = {
                    new Product("1", "Mascara Maybelline", 59.99, "prod_img_1", "Volume sensationnel"),
                    new Product("2", "Essence Glow & Blush", 49.99, "prod_img_2", "Illuminez vos joues"),
                    new Product("3", "Pinceaux Professionnels", 39.50, "prod_img_3", "Qualité professionnelle"),
                    new Product("4", "Highlighter Liquide", 40.00, "prod_img_4", "Éclat personnalisable"),
                    new Product("5", "Lifter Gloss", 49.00, "prod_img_5", "Lèvres repulpées"),
                    new Product("6", "Palette Nude Romantique", 65.00, "prod_img_6", "18 fards intenses")
            };

            // Configurer chaque produit INDIVIDUELLEMENT
            for (int i = 1; i <= 6; i++) {
                setupProduct(i, products[i-1]);
            }

            Log.d(TAG, "✅ " + products.length + " produits configurés!");

        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur configuration produits: " + e.getMessage(), e);
        }
    }

    private void setupProduct(int productNumber, Product product) {
        try {
            Log.d(TAG, "🛍️ Configuration produit " + productNumber + ": " + product.getName());

            // Trouver les vues
            TextView titleView = findViewById(getResources().getIdentifier("prod_title_" + productNumber, "id", getPackageName()));
            TextView priceView = findViewById(getResources().getIdentifier("prod_price_" + productNumber, "id", getPackageName()));
            ImageView imageView = findViewById(getResources().getIdentifier("prod_img_" + productNumber, "id", getPackageName()));
            MaterialCardView cardView = findViewById(getResources().getIdentifier("prod_card_" + productNumber, "id", getPackageName()));
            MaterialButton addButton = findViewById(getResources().getIdentifier("prod_add_btn_" + productNumber, "id", getPackageName()));

            // NOM en ROSE
            if (titleView != null) {
                titleView.setText(product.getName());
                titleView.setTextColor(0xFFB76E79);
                titleView.setTextSize(14);
                titleView.setVisibility(View.VISIBLE);
                Log.d(TAG, "   ✅ Nom affiché: " + product.getName());
            } else {
                Log.e(TAG, "   ❌ TitleView " + productNumber + " est NULL");
            }

            // PRIX en ROSE
            if (priceView != null) {
                priceView.setText(product.getFormattedPrice());
                priceView.setTextColor(0xFFB76E79);
                priceView.setTextSize(16);
                priceView.setVisibility(View.VISIBLE);
                Log.d(TAG, "   ✅ Prix affiché: " + product.getFormattedPrice());
            } else {
                Log.e(TAG, "   ❌ PriceView " + productNumber + " est NULL");
            }

            // Configurer l'image
            if (imageView != null) {
                setProductImage(imageView, product.getImageUrl());
            }

            // Désactiver le clic sur la carte
            if (cardView != null) {
                cardView.setOnClickListener(null);
            }

            // Configurer le bouton "Ajouter"
            if (addButton != null) {
                addButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onAddToCart(product, productNumber);
                    }
                });
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur configuration produit " + productNumber + ": " + e.getMessage());
        }
    }

    private void setProductImage(ImageView imageView, String imageName) {
        try {
            int resourceId = getResources().getIdentifier(imageName, "drawable", getPackageName());
            if (resourceId != 0) {
                imageView.setImageResource(resourceId);
                Log.d(TAG, "✅ Image chargée: " + imageName);
            } else {
                Log.w(TAG, "❌ Image non trouvée: " + imageName);
                setPlaceholderImage(imageView, imageName);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur chargement image: " + e.getMessage());
            setPlaceholderImage(imageView, "default");
        }
    }

    private void setPlaceholderImage(ImageView imageView, String imageName) {
        int[] placeholderColors = {0xFFFFCDD2, 0xFFF8BBD0, 0xFFE1BEE7, 0xFFD1C4E9, 0xFFC5CAE9, 0xFFB3E5FC};
        int colorIndex;
        try {
            String numberStr = imageName.replace("prod_img_", "");
            colorIndex = Integer.parseInt(numberStr) - 1;
            if (colorIndex < 0 || colorIndex >= placeholderColors.length) colorIndex = 0;
        } catch (Exception e) {
            colorIndex = 0;
        }
        imageView.setBackgroundColor(placeholderColors[colorIndex]);
    }

    private void onAddToCart(Product product, int productNumber) {
        Log.d(TAG, "📦 Ajout au panier: " + product.getName());

        // ✅ AJOUT AU PANIER avec CartManager
        boolean added = CartManager.getInstance().addToCart(product);

        if (added) {
            Toast.makeText(this, product.getName() + " ajouté au panier!", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "✅ Produit ajouté via CartManager: " + product.getName());
        } else {
            Toast.makeText(this, product.getName() + " déjà dans le panier - quantité augmentée!", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "ℹ️ Produit déjà dans le panier: " + product.getName());
        }

        // Debug: Afficher le contenu du panier
        Log.d(TAG, "📊 Panier contient maintenant: " + CartManager.getInstance().getCartItems().size() + " articles");
        for (int i = 0; i < CartManager.getInstance().getCartItems().size(); i++) {
            Log.d(TAG, "   - " + CartManager.getInstance().getCartItems().get(i).getProduct().getName() +
                    " x" + CartManager.getInstance().getCartItems().get(i).getQuantity());
        }

        // Animation du bouton
        MaterialButton addButton = findViewById(getResources().getIdentifier("prod_add_btn_" + productNumber, "id", getPackageName()));
        if (addButton != null) {
            addButton.setText("✓ Ajouté");
            addButton.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light));

            new android.os.Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (addButton != null) {
                        addButton.setText("Ajouter");
                        addButton.setBackgroundColor(0xFFB76E79);
                    }
                }
            }, 2000);
        }
    }

    private void setupSearch() {
        try {
            EditText searchEditText = findViewById(R.id.products_search);
            if (searchEditText != null) {
                Log.d(TAG, "✅ Barre de recherche initialisée");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur configuration recherche: " + e.getMessage());
        }
    }

    private void setupCartButton() {
        try {
            View cartButton = findViewById(R.id.products_go_cart);
            if (cartButton != null) {
                cartButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d(TAG, "🛒 Bouton panier cliqué - Articles: " + CartManager.getInstance().getCartItems().size());

                        // Ouvrir CartActivity
                        Intent intent = new Intent(ProductsActivity.this, CartActivity.class);
                        startActivity(intent);
                    }
                });
                Log.d(TAG, "✅ Bouton panier initialisé");
            } else {
                Log.e(TAG, "❌ Bouton panier non trouvé");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur configuration bouton panier: " + e.getMessage());
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "▶️ ProductsActivity started");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔁 ProductsActivity resumed");
    }
}