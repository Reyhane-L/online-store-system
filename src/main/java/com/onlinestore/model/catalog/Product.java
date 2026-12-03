package com.onlinestore.model.catalog;

import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Money;
import com.onlinestore.model.shared.Quantity;
import com.onlinestore.model.shared.Rating;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Sellable product (aggregate root). Holds price, stock, category reference, rating summary and
 * the active flag. Stock only changes through a {@link StockChange}.
 *
 * <p>Abstraction function: AF(this) = the product {@code id} described by the fields, on sale
 * while {@code active}, with {@code stock} units in the warehouse.
 *
 * <p>Representation invariant: all fields except {@code brand} are non-null; name is non-blank;
 * price and stock are non-negative (guaranteed by the value types).
 */
public class Product {

    private final Id<Product> id;
    private String name;
    private String description;
    private Money price;
    private List<ProductImage> images;
    private Quantity stock;
    private Id<Category> categoryId;
    private String brand;
    private boolean active;
    private final Instant createdAt;
    private RatingSummary ratingSummary;

    private Product(Id<Product> id, Quantity stock, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.stock = Objects.requireNonNull(stock, "stock");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.active = true;
        this.ratingSummary = RatingSummary.empty();
    }

    /**
     * Creates an active product without ratings.
     *
     * @param id           identity
     * @param data         descriptive data
     * @param initialStock starting stock
     * @param createdAt    creation time
     * @return the product
     */
    public static Product create(Id<Product> id, ProductData data, Quantity initialStock,
                                 Instant createdAt) {
        Product product = new Product(id, initialStock, createdAt);
        product.applyData(data);
        product.checkRep();
        return product;
    }

    /**
     * Replaces the descriptive data. Stock, rating and past orders are untouched (BR-50).
     *
     * @param data new data
     */
    public void update(ProductData data) {
        applyData(data);
        checkRep();
    }

    /** Takes the product off sale; existing orders keep their snapshot (BR-50). */
    public void deactivate() {
        this.active = false;
        checkRep();
    }

    /**
     * Tells whether the product may be put in a cart (BR-17).
     *
     * @return true if active
     */
    public boolean isPurchasable() {
        return active;
    }

    /**
     * Tells whether the product is active and in stock.
     *
     * @return true if active and stock is positive
     */
    public boolean isAvailable() {
        return active && stock.isPositive();
    }

    public boolean hasStockFor(Quantity requested) {
        return stock.isAtLeast(requested);
    }

    /**
     * Applies a stock change (BR-43).
     *
     * <p>MODIFIES: this. EFFECTS: the stock changes by the delta; nothing changes if the result
     * would be negative.
     *
     * @param change signed change
     * @return the stock before the change
     * @throws NegativeStockException if the stock would become negative
     */
    public Quantity adjustStock(StockChange change) {
        Quantity before = stock;
        this.stock = change.applyTo(stock);
        checkRep();
        return before;
    }

    /**
     * Includes a new rating in the average (BR-47).
     *
     * @param rating the rating
     */
    public void registerRating(Rating rating) {
        this.ratingSummary = ratingSummary.withRating(rating);
        checkRep();
    }

    public boolean isInCategory(Id<Category> category) {
        return categoryId.equals(category);
    }

    public Id<Product> getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Money getPrice() {
        return price;
    }

    public List<ProductImage> getImages() {
        return images;
    }

    public Quantity getStock() {
        return stock;
    }

    public Id<Category> getCategoryId() {
        return categoryId;
    }

    public Optional<String> getBrand() {
        return Optional.ofNullable(brand);
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public RatingSummary getRatingSummary() {
        return ratingSummary;
    }

    private void applyData(ProductData data) {
        this.name = data.name();
        this.description = data.description();
        this.price = data.price();
        this.images = data.images();
        this.categoryId = data.categoryId();
        this.brand = data.brand().orElse(null);
    }

    private void checkRep() {
        assert name != null && !name.isBlank() : "name must not be blank";
        assert description != null && price != null && images != null && categoryId != null
                : "product fields must not be null";
        assert stock != null && ratingSummary != null : "stock and rating must not be null";
    }
}
