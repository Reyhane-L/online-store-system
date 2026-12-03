package com.onlinestore.cli;

/** Signals the end of the input stream (EOF) so that the program can stop cleanly. */
public class InputEndedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Creates the exception. */
    public InputEndedException() {
        super("End of input");
    }
}
