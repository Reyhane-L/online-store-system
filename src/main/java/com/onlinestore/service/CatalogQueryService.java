package com.onlinestore.service;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.catalog.Product;
import com.onlinestore.model.catalog.ProductFilter;
import com.onlinestore.model.catalog.ProductImage;
import com.onlinestore.model.catalog.ProductQuery;
import com.onlinestore.model.catalog.SearchPhrase;
import com.onlinestore.model.catalog.SortOrder;
import com.onlinestore.model.review.Review;
import com.onlinestore.model.shared.Id;
import com.onlinestore.model.shared.NotFoundException;
import com.onlinestore.repository.CategoryRepository;
import com.onlinestore.repository.ProductRepository;
import com.onlinestore.repository.ReviewRepository;
import com.onlinestore.service.dto.CategoryView;
import com.onlinestore.service.dto.ProductDetails;
import com.onlinestore.service.dto.ProductFilterForm;
import com.onlinestore.service.dto.ProductSummary;
import com.onlinestore.service.dto.ReviewView;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Browsing, details, search, filter, sort and categories (DS-15 to DS-20, DS-41). */
public class CatalogQueryService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ReviewRepository reviews;
    private final Currency currency;

    /**
     * Creates the service.
     *
     * @param products Product storage
     * @param categories Category storage
     * @param reviews Review storage
     * @param currency currency used for price filters
     */
    public CatalogQueryService(ProductRepository products, CategoryRepository categories,
        ReviewRepository reviews, Currency currency) {
        this.products = products;
        this.categories = categories;
        this.reviews = reviews;
        this.currency = currency;
    }

    /**
     * Lists all active products (BR-17).
     *
     * @return product summaries
     */
    public List<ProductSummary> browseProducts() {
        return query(ProductQuery.all());
    }

    /**
     * Shows the details page of an active product (BR-51).
     *
     * @param productId product identifier
     * @return the details with reviews
     * @throws NotFoundException if the product does not exist or is inactive
     */
    public ProductDetails viewProductDetails(Id<Product> productId) {
        Product product = products.require(productId);
        if (!product.isActive()) {
            throw new NotFoundException("Product", productId.toString());
        }
        Category category = categories.require(product.getCategoryId());
        List<ReviewView> productReviews = reviews.findByProduct(productId).stream()
                .map(ReviewView::from).toList();
        Optional<BigDecimal> average = product.getRatingSummary().hasRatings()
                ? Optional.of(product.getRatingSummary().average()) : Optional.empty();
        return new ProductDetails(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(),
                product.getImages().stream().map(ProductImage::location).toList(),
                product.getStock().value(), category.getName(), average,
                product.getRatingSummary().count(), productReviews, product.isAvailable());
    }

    /**
     * Searches products by phrase (BR-19). An empty result is not an error (BR-24).
     *
     * @param phrase search text
     * @return matching summaries
     */
    public List<ProductSummary> searchProducts(String phrase) {
        return query(ProductQuery.of(SearchPhrase.of(phrase), null, null));
    }

    /**
     * Filters and sorts the product list (BR-20 to BR-22).
     *
     * @param phrase    optional search text or null
     * @param form      raw filter options
     * @param sortOrder optional ordering or null
     * @return matching summaries
     */
    public List<ProductSummary> filterAndSort(String phrase, ProductFilterForm form,
                                              SortOrder sortOrder) {
        SearchPhrase searchPhrase = phrase == null || phrase.isBlank()
                ? null : SearchPhrase.of(phrase);
        return query(ProductQuery.of(searchPhrase, form.toFilter(currency), sortOrder));
    }

    /**
     * Lists the displayable categories (BR-23).
     *
     * @return category views
     */
    public List<CategoryView> listCategories() {
        return categories.findAll().stream().filter(Category::isDisplayable)
                .map(CategoryView::from).toList();
    }

    /**
     * Lists the active products of a category. An empty category is not an error (BR-24).
     *
     * @param categoryId category identifier
     * @return product summaries
     * @throws NotFoundException if the category does not exist or is not displayable
     */
    public List<ProductSummary> browseCategory(Id<Category> categoryId) {
        Category category = categories.require(categoryId);
        if (!category.isDisplayable()) {
            throw new NotFoundException("Category", categoryId.toString());
        }
        return query(ProductQuery.of(null, ProductFilter.byCategory(categoryId), null));
    }

    private List<ProductSummary> query(ProductQuery query) {
        Stream<Product> selected = products.findAll().stream()
                .filter(query::accepts);
        if (query.sortOrder().isPresent()) {
            selected = selected.sorted(query.sortOrder().get().comparator());
        }
        return selected.map(ProductSummary::from).toList();
    }
}
