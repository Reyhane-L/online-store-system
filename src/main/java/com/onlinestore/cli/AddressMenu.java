package com.onlinestore.cli;

import com.onlinestore.service.AddressBookService;
import com.onlinestore.service.dto.AddressForm;
import com.onlinestore.service.dto.AddressView;
import java.util.List;
import java.util.Optional;

/** Menu for managing the address book. */
public class AddressMenu {

    private final ConsoleIO io;
    private final ViewPrinter printer;
    private final CliSession session;
    private final AddressBookService addressBook;

    /**
     * Creates the menu.
     *
     * @param io          console
     * @param printer     view printer
     * @param session     current CLI session
     * @param addressBook address book service
     */
    public AddressMenu(ConsoleIO io, ViewPrinter printer, CliSession session,
                       AddressBookService addressBook) {
        this.io = io;
        this.printer = printer;
        this.session = session;
        this.addressBook = addressBook;
    }

    /** Shows the address menu until the user goes back. */
    public void run() {
        boolean running = true;
        while (running) {
            io.println("");
            io.println("== Addresses ==");
            io.println("1. List addresses");
            io.println("2. Add address");
            io.println("3. Edit address");
            io.println("4. Set default address");
            io.println("5. Delete address");
            io.println("0. Back");
            running = dispatch(io.prompt("Your choice"));
        }
    }

    private boolean dispatch(String choice) {
        switch (choice) {
            case "1" -> Guard.run(io, this::listAddresses);
            case "2" -> Guard.run(io, this::addAddress);
            case "3" -> Guard.run(io, this::editAddress);
            case "4" -> Guard.run(io, this::markDefault);
            case "5" -> Guard.run(io, this::deleteAddress);
            case "0" -> {
                return false;
            }
            default -> io.println("Unknown option.");
        }
        return true;
    }

    private void listAddresses() {
        printer.printAddresses(addressBook.viewAddressBook(session.requireActorId()));
    }

    private void addAddress() {
        AddressView added = addressBook.addAddress(session.requireActorId(), readForm());
        io.println("Address added: " + printer.describeAddress(added));
    }

    private void editAddress() {
        Optional<AddressView> chosen = chooseAddress("Which address do you want to edit?");
        if (chosen.isPresent()) {
            AddressView edited = addressBook.editAddress(session.requireActorId(),
                    chosen.get().id(), readForm());
            io.println("Address updated: " + printer.describeAddress(edited));
        }
    }

    private void markDefault() {
        Optional<AddressView> chosen = chooseAddress("Which address should be the default?");
        if (chosen.isPresent()) {
            printer.printAddresses(addressBook.markAsDefault(session.requireActorId(),
                    chosen.get().id()));
        }
    }

    private void deleteAddress() {
        Optional<AddressView> chosen = chooseAddress("Which address do you want to delete?");
        if (chosen.isPresent() && io.confirm("Really delete this address?")) {
            printer.printAddresses(addressBook.deleteAddress(session.requireActorId(),
                    chosen.get().id()));
        }
    }

    private Optional<AddressView> chooseAddress(String title) {
        List<AddressView> addresses = addressBook.viewAddressBook(session.requireActorId());
        return io.chooseFrom(title, addresses, printer::describeAddress);
    }

    private AddressForm readForm() {
        return new AddressForm(io.prompt("Recipient name"), io.prompt("Recipient phone"),
                io.prompt("Country"), io.prompt("City"), io.prompt("Street address"),
                io.prompt("Postal code"), io.prompt("Label (e.g. Home)"));
    }
}
