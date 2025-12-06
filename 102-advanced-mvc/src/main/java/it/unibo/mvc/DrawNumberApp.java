package it.unibo.mvc;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;

/**
 * Application entry point for DrawNumber game.
 */
public final class DrawNumberApp implements DrawNumberViewObserver {
    private int MIN;
    private int MAX;
    private int ATTEMPTS;

    private final DrawNumber model;
    private final List<DrawNumberView> views;


    /**
     * Constructor.
     *
     * @param views
     *            the views to attach
     * @throws IOException if occurs an I/O error while reading
     */
    public DrawNumberApp(final DrawNumberView... views) throws IOException {
        /*
         * Side-effect proof
         */
        this.views = Arrays.asList(Arrays.copyOf(views, views.length));
        for (final DrawNumberView view: views) {
            view.setObserver(this);
            view.start();
        }

        getConfigurationFromFile();
        this.model = new DrawNumberImpl(MIN, MAX, ATTEMPTS);
    }

    

    @Override
    public void newAttempt(final int n) {
        try {
            final DrawResult result = model.attempt(n);
            for (final DrawNumberView view: views) {
                view.result(result);
            }
        } catch (final IllegalArgumentException e) {
            for (final DrawNumberView view: views) {
                view.numberIncorrect();
            }
        }
    }

    @Override
    public void resetGame() {
        this.model.reset();
    }

    @Override
    @SuppressFBWarnings(
        value = "DM_EXIT",
        justification = "Acceptable for exercising purposes."
    )
    public void quit() {
        /*
         * A bit harsh. A good application should configure the graphics to exit by
         * natural termination when closing is hit. To do things more cleanly, attention
         * should be paid to alive threads, as the application would continue to persist
         * until the last thread terminates.
         */
        System.exit(0);
    }

    /**
     * Application entry point.
     *
     * @param args
     *            ignored
     */
    public static void main(final String... args) throws IOException {
        new DrawNumberApp(new DrawNumberViewImpl(), new DrawNumberViewImpl());
    }



    @Override
    public void getConfigurationFromFile() throws IOException {
        
            InputStream is = DrawNumberApp.class.getClassLoader().getResourceAsStream("config.yml");
            InputStreamReader isr = new InputStreamReader(is);
            BufferedReader bfr = new BufferedReader(isr);

            String line;
            while ( (line = bfr.readLine()) != null ) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] splitLine = line.split(":");
                if (splitLine.length == 2) {
                    if (splitLine[0].trim().equals("minimum") ) {
                        this.MIN = Integer.parseInt(splitLine[1].trim());
                    } else if (splitLine[0].trim().equals("maximum")) {
                        this.MAX = Integer.parseInt(splitLine[1].trim());
                    } else if (splitLine[0].trim().equals("attempts")) {
                        this.ATTEMPTS = Integer.parseInt(splitLine[1].trim());
                    }
                }
            }   
    }

}
