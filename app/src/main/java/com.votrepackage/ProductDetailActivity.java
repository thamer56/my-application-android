package com.votrepackage;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.votrepackage.models.Product;
import com.votrepackage.utils.CartManager;

public class ProductDetailActivity extends AppCompatActivity {

    private static final String TAG = "ProductDetailActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Activity started");

        try {
            setContentView(R.layout.activity_product_detail);
            Log.d(TAG, "Layout set successfully");

            // Récupérer le produit
            Product product = (Product) getIntent().getSerializableExtra("PRODUCT");

            if (product != null) {
                Log.d(TAG, "Product received: " + product.getName());
                setupProductDetails(product);
            } else {
                Log.e(TAG, "No product received");
                Toast.makeText(this, "Produit non disponible", Toast.LENGTH_SHORT).show();
                finish();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur lors du chargement", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupProductDetails(Product product) {
        try {
            // Image du produit
            ImageView productImage = findViewById(R.id.detail_product_image);
            if (productImage != null) {
                setProductImage(productImage, product.getImageUrl());
            }

            // Nom du produit
            TextView productName = findViewById(R.id.detail_product_name);
            if (productName != null) {
                productName.setText(product.getName());
            }

            // Description du produit
            TextView productDescription = findViewById(R.id.detail_product_description);
            if (productDescription != null) {
                productDescription.setText(product.getDescription());
            }

            // Prix du produit
            TextView productPrice = findViewById(R.id.detail_product_price);
            if (productPrice != null) {
                productPrice.setText(product.getFormattedPrice());
            }

            // Bouton "Ajouter au panier"
            MaterialButton addToCartButton = findViewById(R.id.detail_add_to_cart);
            if (addToCartButton != null) {
                addToCartButton.setOnClickListener(v -> {
                    CartManager.getInstance().addToCart(product, 1);
                    Toast.makeText(this, product.getName() + " ajouté au panier", Toast.LENGTH_SHORT).show();
                });
            }

            Log.d(TAG, "Product details setup completed");

        } catch (Exception e) {
            Log.e(TAG, "Error in setupProductDetails: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur d'affichage", Toast.LENGTH_SHORT).show();
        }
    }

    private void setProductImage(ImageView imageView, String imageName) {
        try {
            if (imageName != null && !imageName.isEmpty()) {
                int resourceId = getResources().getIdentifier(imageName, "drawable", getPackageName());
                if (resourceId != 0) {
                    imageView.setImageResource(resourceId);
                } else {
                    imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting image: " + e.getMessage());
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }
}