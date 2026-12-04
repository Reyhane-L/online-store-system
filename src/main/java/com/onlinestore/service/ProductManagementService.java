package com.onlinestore.service;

import com.onlinestore.model.account.Account;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.catalog.ProductData;
import com.onlinestore.model.catalog.ProductRules;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.Quantity;
import com.onlinestore.repository.CategoryRepository;
import com.onlinestore.repository.ProductRepository;
import com.onlinestore.service.dto.ProductForm;
import java.time.Clock;
import java.util.Currency;

/** Product management by the administrator (DS-42, DS-43). */
public class ProductManagementService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final AccessPolicy access;
    private final Currency currency;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param products Product storage
     * @param categories Category storage
     * @param access   access checks
     * @param currency currency of product prices
     * @param clock    time source
     */
    public ProductManagementService(ProductRepository products, CategoryRepository categories,
        AccessPolicy access, Currency currency, Clock clock) {
        this.products = products;
        this.categories = categories;
        this.access = access;
        this.currency = currency;
        this.clock = clock;
    }

    /**
     * Creates a product (BR-18, BR-42, BR-49).
     *
     * @param actorId administrator
     * @param form    product form
     * @return identifier of the new product
     */
    public Id<Product> createProduct(Id<Account> actorId, ProductForm form) {
        access.requireAdministrator(actorId);
        ProductData data = validatedData(form);
        Quantity stock = Quantity.of(form.initialStock().orElse(0));
        Product product = Product.create(Id.newId(), data, stock, clock.instant());
        products.save(product);
        return product.getId();
    }

    /**
     * Edits the descriptive data of a product; stock and past orders are untouched (BR-50).
     *
     * @param actorId   administrator
     * @param productId product to edit
     * @param form      new values
     */
    public void updateProduct(Id<Account> actorId, Id<Product> productId, ProductForm form) {
        access.requireAdministrator(actorId);
        Product product = products.require(productId);
        product.update(validatedData(form));
        products.save(product);
    }

    /**
     * Takes a product off sale (BR-50).
     *
     * @param actorId   administrator
     * @param productId product to deactivate
     */
    public void deactivateProduct(Id<Account> actorId, Id<Product> productId) {
        access.requireAdministrator(actorId);
        Product product = products.require(productId);
        product.deactivate();
        products.save(product);
    }

    private ProductData validatedData(ProductForm form) {
        ProductRules.requireValid(form.name(), form.price(),
                form.initialStock().orElse(null), form.categoryId().orElse(null));
        categories.require(form.categoryId().orElseThrow());
        return form.toData(currency);
    }
}
