package com.onlinestore.cli;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.catalog.SortOrder;
import com.onlinestore.model.shared.Id;
import com.onlinestore.service.CatalogQueryService;
import com.onlinestore.service.dto.CategoryView;
import com.onlinestore.service.dto.ProductFilterForm;
import com.onlinestore.service.dto.ProductSummary;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Menu for browsing, searching, filtering and sorting products and categories. */
public class CatalogMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final CatalogQueryService catalog;

    /**
     * Creates the menu.
     *
     * @param io      console
     * @param printer view printer
     * @param session current CLI session
     * @param catalog catalog query service
     */
    public CatalogMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                       CatalogQueryService catalog) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.catalog = catalog;
    }

    /** Shows the catalog menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Catalog ==" + (session.isSignedIn() ? "" : " (guest)"));
            io.println("1. Browse all products");
            io.println("2. View product details");
            io.println("3. Search products");
            io.println("4. Filter and sort products");
            io.println("5. Browse categories");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::browse);
            case "2" -> Guard.run(io, this::viewDetails);
            case "3" -> Guard.run(io, this::search);
            case "4" -> Guard.run(io, this::filterAndSort);
            case "5" -> Guard.run(io, this::browseCategories);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void browse() {
        printer.printProductList(catalog.browseProducts());
    }

    private void viewDetails() {
        Optional<ProductSummary> chosen = io.chooseFrom("Which product?",
                catalog.browseProducts(), printer::describeProduct);
        if (chosen.isPresent()) {
            printer.printProductDetails(catalog.viewProductDetails(chosen.get().id()));
        }
    }

    private void search() {
        String phrase = io.prompt("Search for");
        printer.printProductList(catalog.searchProducts(phrase));
    }

    private void filterAndSort() {
        ProductFilterForm form = readFilter();
        String phrase = io.promptOptional("Search phrase");
        SortOrder sortOrder = io.chooseFrom("Sort by (cancel = no sorting)",
                List.of(SortOrder.values()), SortOrder::name).orElse(null);
        printer.printProductList(catalog.filterAndSort(phrase, form, sortOrder));
    }

    private void browseCategories() {
        List<CategoryView> categories = catalog.listCategories();
        printer.printCategories(categories);
        Optional<CategoryView> chosen = io.chooseFrom("Show products of which category?",
                categories, CategoryView::name);
        if (chosen.isPresent()) {
            printer.printProductList(catalog.browseCategory(chosen.get().id()));
        }
    }

    private ProductFilterForm readFilter() {
        io.println("Fill in the filters you need; press Enter to skip a filter.");
        Id<Category> categoryId = null;
        if (io.confirm("Filter by category?")) {
            categoryId = io.chooseFrom("Category", catalog.listCategories(),
                    CategoryView::name).map(CategoryView::id).orElse(null);
        }
        BigDecimal minPrice = io.promptOptionalDecimal("Minimum price");
        BigDecimal maxPrice = io.promptOptionalDecimal("Maximum price");
        String brand = io.promptOptional("Brand");
        Integer minRating = io.promptOptionalInt("Minimum rating (1-5)");
        boolean availableOnly = io.confirm("Only products in stock?");
        return ProductFilterForm.of(categoryId, minPrice, maxPrice, brand, minRating,
                availableOnly);
    }
}
