package com.votrepackage;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.votrepackage.models.CartItem;
import com.votrepackage.models.Product;
import com.votrepackage.utils.CartManager;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private static final String TAG = "CartActivity"; // ✅ AJOUT DU TAG

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private TextView textEmpty, textTotal;
    private View emptyState, summaryCard;
    private List<CartItem> cartItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Log.d(TAG, "✅ CartActivity créée");

        initViews();
        setupRecyclerView();
        updateUI();
        setupContinueShopping();
        setupValidateOrder();
    }

    private void initViews() {
        try {
            recyclerView = findViewById(R.id.cart_items_container);
            textEmpty = findViewById(R.id.cart_empty_title);
            textTotal = findViewById(R.id.cart_total);
            emptyState = findViewById(R.id.cart_empty_state);
            summaryCard = findViewById(R.id.cart_summary_card);

            // Debug
            Log.d(TAG, "recyclerView: " + (recyclerView != null));
            Log.d(TAG, "textEmpty: " + (textEmpty != null));
            Log.d(TAG, "textTotal: " + (textTotal != null));
            Log.d(TAG, "emptyState: " + (emptyState != null));
            Log.d(TAG, "summaryCard: " + (summaryCard != null));

        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur initViews: " + e.getMessage());
            Toast.makeText(this, "Erreur initialisation", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupRecyclerView() {
        cartItems = CartManager.getInstance().getCartItems();
        adapter = new CartAdapter(cartItems);

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);
            Log.d(TAG, "✅ RecyclerView initialisé");
        } else {
            Log.e(TAG, "❌ RecyclerView non trouvé");
        }
    }

    private void updateUI() {
        if (CartManager.getInstance().isEmpty()) {
            showEmptyState();
        } else {
            showCartItems();
            updateTotals();
        }
    }

    private void showEmptyState() {
        if (emptyState != null) emptyState.setVisibility(View.VISIBLE);
        if (recyclerView != null) recyclerView.setVisibility(View.GONE);
        if (summaryCard != null) summaryCard.setVisibility(View.GONE);
        Log.d(TAG, "🛒 État vide affiché");
    }

    private void showCartItems() {
        if (emptyState != null) emptyState.setVisibility(View.GONE);
        if (recyclerView != null) recyclerView.setVisibility(View.VISIBLE);
        if (summaryCard != null) summaryCard.setVisibility(View.VISIBLE);
        Log.d(TAG, "📦 Articles affichés");
    }

    private void updateTotals() {
        double total = CartManager.getInstance().getTotal();

        if (textTotal != null) {
            textTotal.setText(String.format(Locale.getDefault(), "%.2f DT", total));
            Log.d(TAG, "💰 Total mis à jour: " + total + " DT");
        }
    }

    private void setupContinueShopping() {
        MaterialButton btnContinue = findViewById(R.id.cart_continue_shopping);
        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                Log.d(TAG, "← Retour aux produits");
                Intent intent = new Intent(CartActivity.this, ProductsActivity.class);
                startActivity(intent);
                finish();
            });
            Log.d(TAG, "✅ Bouton continuer initialisé");
        } else {
            Log.e(TAG, "❌ Bouton continuer non trouvé");
        }
    }

    private void setupValidateOrder() {
        MaterialButton btnValidate = findViewById(R.id.cart_validate_btn);
        if (btnValidate != null) {
            btnValidate.setOnClickListener(v -> {
                if (CartManager.getInstance().isEmpty()) {
                    Toast.makeText(this, "Votre panier est vide", Toast.LENGTH_SHORT).show();
                } else {
                    double total = CartManager.getInstance().getTotal();
                    String message = "Commande validée! Total: " + String.format(Locale.getDefault(), "%.2f DT", total);
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();

                    Log.d(TAG, "✅ " + message);
                    CartManager.getInstance().clearCart();
                    updateUI();
                }
            });
            Log.d(TAG, "✅ Bouton valider initialisé");
        } else {
            Log.e(TAG, "❌ Bouton valider non trouvé");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔁 CartActivity resumed");
        updateUI();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    // Adapter pour le RecyclerView
    private class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
        private List<CartItem> cartItems;

        public CartAdapter(List<CartItem> cartItems) {
            this.cartItems = cartItems;
        }

        @Override
        public CartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(CartViewHolder holder, int position) {
            CartItem cartItem = cartItems.get(position);
            holder.bind(cartItem);
        }

        @Override
        public int getItemCount() {
            return cartItems.size();
        }

        class CartViewHolder extends RecyclerView.ViewHolder {
            private TextView itemName, itemPrice, itemQuantity, itemSubtotal;
            private ImageView itemImage;
            private ImageButton btnRemove, btnDecrease, btnIncrease;
            private CartItem currentItem;

            public CartViewHolder(View itemView) {
                super(itemView);
                itemName = itemView.findViewById(R.id.cart_item_name);
                itemPrice = itemView.findViewById(R.id.cart_item_price);
                itemQuantity = itemView.findViewById(R.id.cart_item_qty);
                itemSubtotal = itemView.findViewById(R.id.cart_item_subtotal);
                itemImage = itemView.findViewById(R.id.cart_item_img);
                btnRemove = itemView.findViewById(R.id.cart_item_remove);
                btnDecrease = itemView.findViewById(R.id.cart_item_dec);
                btnIncrease = itemView.findViewById(R.id.cart_item_inc);
            }

            public void bind(CartItem cartItem) {
                currentItem = cartItem;
                Product product = cartItem.getProduct();

                itemName.setText(product.getName());
                itemPrice.setText(product.getFormattedPrice());
                itemQuantity.setText(String.valueOf(cartItem.getQuantity()));
                itemSubtotal.setText(cartItem.getFormattedSubtotal());

                // Charger l'image du produit
                setProductImage(itemImage, product.getImageUrl());

                btnIncrease.setOnClickListener(v -> {
                    cartItem.increaseQuantity();
                    CartManager.getInstance().updateQuantity(product.getId(), cartItem.getQuantity());
                    updateDisplay();
                    updateTotals();
                });

                btnDecrease.setOnClickListener(v -> {
                    if (cartItem.getQuantity() > 1) {
                        cartItem.decreaseQuantity();
                        CartManager.getInstance().updateQuantity(product.getId(), cartItem.getQuantity());
                        updateDisplay();
                        updateTotals();
                    }
                });

                btnRemove.setOnClickListener(v -> {
                    CartManager.getInstance().removeFromCart(product.getId());
                    cartItems.remove(getAdapterPosition());
                    notifyItemRemoved(getAdapterPosition());
                    updateUI();
                });
            }

            private void updateDisplay() {
                itemQuantity.setText(String.valueOf(currentItem.getQuantity()));
                itemSubtotal.setText(currentItem.getFormattedSubtotal());
            }

            private void setProductImage(ImageView imageView, String imageName) {
                int resourceId = getResources().getIdentifier(imageName, "drawable", getPackageName());

                if (resourceId != 0) {
                    imageView.setImageResource(resourceId);
                } else {
                    imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    imageView.setBackgroundColor(0xFFF0F0F0);
                }
            }
        }
    }
}