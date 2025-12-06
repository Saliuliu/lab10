package it.unibo.mvc;

import java.io.IOException;

/**
 * Controller interface.
 */
public interface DrawNumberViewObserver {

    /**
     * Makes a guess.
     * 
     * @param n the attempt
     */
    void newAttempt(int n);

    /**
     * Resets the current game (if any is running) and starts a new one.
     */
    void resetGame();

    /**
     * Gracefully quits from the application.
     */
    void quit();

    /**
     * Set the configuration from the configuration file
     * 
     * @throws IOException if an I/O error occurs while reading
     */
    void getConfigurationFromFile() throws IOException;
}
