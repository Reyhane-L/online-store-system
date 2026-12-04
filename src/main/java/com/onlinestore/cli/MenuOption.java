package com.onlinestore.cli;

/**
 * One numbered entry of a main menu.
 *
 * @param label  text shown to the user
 * @param action what happens when it is chosen
 */
public record MenuOption(String label, Runnable action) {
}
