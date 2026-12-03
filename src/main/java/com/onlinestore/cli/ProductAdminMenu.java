package com.onlinestore.cli;

import com.onlinestore.model.catalog.Category;
import com.onlinestore.model.shared.Id;
import com.onlinestore.service.CatalogQueryService;
import com.onlinestore.service.ProductManagementService;
import com.onlinestore.service.dto.CategoryView;
import com.onlinestore.service.dto.ProductForm;
import com.onlinestore.service.dto.ProductSummary;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Administrator menu for creating, editing and deactivating products. */
public class ProductAdminMenu {

    private static final String IMAGE_SEPARATOR = ",";

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final ProductManagementService productManagement;
    private final CatalogQueryService catalog;

    /**
     * Creates the menu.
     *
     * @param io                console
     * @param printer           view printer
     * @param session           current CLI session
     * @param productManagement product management service
     * @param catalog           catalog query service
     */
    public ProductAdminMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                            ProductManagementService productManagement,
                            CatalogQueryService catalog) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.productManagement = productManagement;
        this.catalog = catalog;
    }

    /** Shows the product administration menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Product administration ==");
            io.println("1. Create product");
            io.println("2. Edit product");
            io.println("3. Deactivate product");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::createProduct);
            case "2" -> Guard.run(io, this::editProduct);
            case "3" -> Guard.run(io, this::deactivateProduct);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void createProduct() {
        productManagement.createProduct(session.requireActorId(), readForm(true));
        io.println("Product created.");
    }

    private void editProduct() {
        Optional<ProductSummary> product = chooseProduct("Edit which product?");
        if (product.isPresent()) {
            productManagement.updateProduct(session.requireActorId(), product.get().id(),
                    readForm(false));
            io.println("Product updated.");
        }
    }

    private void deactivateProduct() {
        Optional<ProductSummary> product = chooseProduct("Deactivate which product?");
        if (product.isPresent() && io.confirm("Take this product off sale?")) {
            productManagement.deactivateProduct(session.requireActorId(), product.get().id());
            io.println("Product deactivated. Existing orders are not affected.");
        }
    }

    private Optional<ProductSummary> chooseProduct(String title) {
        return io.chooseFrom(title, catalog.browseProducts(), printer::describeProduct);
    }

    private ProductForm readForm(boolean forCreate) {
        String name = io.prompt("Name");
        String description = io.prompt("Description");
        BigDecimal price = io.promptDecimal("Price");
        String images = io.promptOptional("Image paths, separated by commas");
        Id<Category> categoryId = io.chooseFrom("Category", catalog.listCategories(),
                CategoryView::name).map(CategoryView::id).orElse(null);
        String brand = io.promptOptional("Brand");
        Integer stock = forCreate ? io.promptOptionalInt("Initial stock") : null;
        return ProductForm.of(name, description, price, splitImages(images), categoryId, brand,
                stock);
    }

    private static List<String> splitImages(String images) {
        if (images == null) {
            return List.of();
        }
        return Arrays.stream(images.split(IMAGE_SEPARATOR)).map(String::trim)
                .filter(path -> !path.isEmpty()).toList();
    }
}
