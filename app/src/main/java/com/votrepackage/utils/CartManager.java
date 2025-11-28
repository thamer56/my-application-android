package com.votrepackage.utils;

import com.votrepackage.models.CartItem;
import com.votrepackage.models.Product;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private List<CartItem> cartItems;

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    /**
     * Ajoute un produit au panier avec quantité par défaut (1)
     * @param product Le produit à ajouter
     * @return true si nouveau produit, false si déjà dans le panier (quantité augmentée)
     */
    public boolean addToCart(Product product) {
        // Vérifier si le produit est déjà dans le panier
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.increaseQuantity();
                return false; // Déjà dans le panier
            }
        }

        // Ajouter nouveau produit avec quantité 1
        cartItems.add(new CartItem(product, 1));
        return true;
    }

    /**
     * Ajoute un produit au panier avec une quantité spécifique
     * @param product Le produit à ajouter
     * @param quantity La quantité
     * @return true si nouveau produit, false si déjà dans le panier
     */
    public boolean addToCart(Product product, int quantity) {
        // Vérifier si le produit est déjà dans le panier
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                return false; // Déjà dans le panier
            }
        }

        // Ajouter nouveau produit avec la quantité spécifiée
        cartItems.add(new CartItem(product, quantity));
        return true;
    }

    /**
     * Supprime un produit du panier
     * @param productId L'ID du produit à supprimer
     */
    public void removeFromCart(String productId) {
        cartItems.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    /**
     * Met à jour la quantité d'un produit dans le panier
     * @param productId L'ID du produit
     * @param quantity La nouvelle quantité (si <= 0, le produit est supprimé)
     */
    public void updateQuantity(String productId, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(productId)) {
                if (quantity <= 0) {
                    removeFromCart(productId);
                } else {
                    item.setQuantity(quantity);
                }
                break;
            }
        }
    }

    /**
     * @return La liste des articles du panier
     */
    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems); // Retourne une copie pour éviter les modifications externes
    }

    /**
     * @return Le total du panier
     */
    public double getTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Vide complètement le panier
     */
    public void clearCart() {
        cartItems.clear();
    }

    /**
     * @return Le nombre total d'articles (somme des quantités)
     */
    public int getItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }

    /**
     * @return Le nombre d'articles différents dans le panier
     */
    public int getUniqueItemCount() {
        return cartItems.size();
    }

    /**
     * Vérifie si le panier est vide
     * @return true si le panier est vide
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * Trouve un article du panier par son ID de produit
     * @param productId L'ID du produit
     * @return L'article du panier ou null si non trouvé
     */
    public CartItem findCartItem(String productId) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(productId)) {
                return item;
            }
        }
        return null;
    }
}