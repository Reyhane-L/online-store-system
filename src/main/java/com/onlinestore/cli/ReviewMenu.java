package com.onlinestore.cli;

import com.onlinestore.service.CatalogQueryService;
import com.onlinestore.service.ReviewService;
import com.onlinestore.service.dto.ProductSummary;
import java.util.Optional;

/** Menu for writing and reading reviews. */
public class ReviewMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final ReviewService reviews;
    private final CatalogQueryService catalog;

    /**
     * Creates the menu.
     *
     * @param io      console
     * @param printer view printer
     * @param session current CLI session
     * @param reviews review service
     * @param catalog catalog query service
     */
    public ReviewMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                      ReviewService reviews, CatalogQueryService catalog) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.reviews = reviews;
        this.catalog = catalog;
    }

    /** Shows the review menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Reviews ==");
            io.println("1. Write a review");
            io.println("2. Read reviews of a product");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::writeReview);
            case "2" -> Guard.run(io, this::readReviews);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void writeReview() {
        Optional<ProductSummary> product = chooseProduct("Review which product?");
        if (product.isPresent()) {
            int rating = io.promptInt("Rating (1-5)");
            String text = io.promptOptional("Review text");
            reviews.submitReview(session.requireActorId(), product.get().id(), text, rating);
            io.println("Thank you! Your review has been published.");
        }
    }

    private void readReviews() {
        Optional<ProductSummary> product = chooseProduct("Reviews of which product?");
        if (product.isPresent()) {
            printer.printReviews(reviews.listReviews(product.get().id()));
        }
    }

    private Optional<ProductSummary> chooseProduct(String title) {
        return io.chooseFrom(title, catalog.browseProducts(), printer::describeProduct);
    }
}
