package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.account.AuthSession;
import com.onlinestore.model.account.ResetLink;
import com.onlinestore.model.address.AddressBook;
import com.onlinestore.model.cart.Cart;
import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.inventory.StockHistoryEntry;
import com.onlinestore.model.ordering.Order;
import com.onlinestore.model.review.Review;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory storage (Map / List). It is an implementation detail of the service layer, not a
 * separate layer: only classes of this package may use its package-private accessors.
 */
public class InMemoryDatabase {

    private final Map<Id<Account>, Account> accounts = new LinkedHashMap<>();
    private final Map<String, ResetLink> resetLinks = new LinkedHashMap<>();
    private final Map<Id<AuthSession>, AuthSession> sessions = new LinkedHashMap<>();
    private final Map<Id<Account>, AddressBook> addressBooks = new LinkedHashMap<>();
    private final Map<Id<Product>, Product> products = new LinkedHashMap<>();
    private final Map<Id<Category>, Category> categories = new LinkedHashMap<>();
    private final Map<Id<Account>, Cart> carts = new LinkedHashMap<>();
    private final Map<Id<Order>, Order> orders = new LinkedHashMap<>();
    private final List<StockHistoryEntry> stockHistory = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    Map<Id<Account>, Account> accounts() {
        return accounts;
    }

    Map<String, ResetLink> resetLinks() {
        return resetLinks;
    }

    Map<Id<AuthSession>, AuthSession> sessions() {
        return sessions;
    }

    Map<Id<Account>, AddressBook> addressBooks() {
        return addressBooks;
    }

    Map<Id<Product>, Product> products() {
        return products;
    }

    Map<Id<Category>, Category> categories() {
        return categories;
    }

    Map<Id<Account>, Cart> carts() {
        return carts;
    }

    Map<Id<Order>, Order> orders() {
        return orders;
    }

    List<StockHistoryEntry> stockHistory() {
        return stockHistory;
    }

    List<Review> reviews() {
        return reviews;
    }

    Account requireAccount(Id<Account> id) {
        return require(accounts, id, "Account");
    }

    Product requireProduct(Id<Product> id) {
        return require(products, id, "Product");
    }

    Category requireCategory(Id<Category> id) {
        return require(categories, id, "Category");
    }

    Order requireOrder(Id<Order> id) {
        return require(orders, id, "Order");
    }

    private static <K, V> V require(Map<K, V> map, K id, String entityType) {
        V value = map.get(id);
        if (value == null) {
            throw new NotFoundException(entityType, String.valueOf(id));
        }
        return value;
    }
}
