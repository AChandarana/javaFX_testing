package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Extremely simple JavaFX calculator (2-number operations).
 *
 * @author Alex Chandarana
 */
public class CalculatorApp extends Application {

    private TextField display;

    private double storedValue = 0.0;
    private String pendingOp = null;
    private boolean startNewNumber = true;

    /**
     * Starts the JavaFX calculator UI.
     *
     * @param stage main stage
     */
    @Override
    public void start(Stage stage) {
        display = new TextField("0");
        display.setEditable(false);
        display.setFocusTraversable(false);
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setPrefHeight(50);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        addButton(grid, "7", 0, 0, () -> pressDigit("7"));
        addButton(grid, "8", 1, 0, () -> pressDigit("8"));
        addButton(grid, "9", 2, 0, () -> pressDigit("9"));
        addButton(grid, "/", 3, 0, () -> pressOp("/"));

        addButton(grid, "4", 0, 1, () -> pressDigit("4"));
        addButton(grid, "5", 1, 1, () -> pressDigit("5"));
        addButton(grid, "6", 2, 1, () -> pressDigit("6"));
        addButton(grid, "*", 3, 1, () -> pressOp("*"));

        addButton(grid, "1", 0, 2, () -> pressDigit("1"));
        addButton(grid, "2", 1, 2, () -> pressDigit("2"));
        addButton(grid, "3", 2, 2, () -> pressDigit("3"));
        addButton(grid, "-", 3, 2, () -> pressOp("-"));

        addButton(grid, "0", 0, 3, () -> pressDigit("0"));
        addButton(grid, ".", 1, 3, this::pressDot);
        addButton(grid, "C", 2, 3, this::clear);
        addButton(grid, "+", 3, 3, () -> pressOp("+"));

        Button equals = new Button("=");
        equals.setPrefWidth(260);
        equals.setPrefHeight(45);
        equals.setOnAction(e -> pressEquals());

        VBox root = new VBox(10, display, grid, equals);
        root.setPadding(new Insets(12));

        Scene scene = new Scene(root, 320, 420);

        // Basic keyboard support (optional but helpful)
        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            if (code.isDigitKey() || code.isKeypadKey()) {
                String t = e.getText();
                if (t != null && t.length() == 1 && Character.isDigit(t.charAt(0))) {
                    pressDigit(t);
                }
            } else if (code == KeyCode.PERIOD || code == KeyCode.DECIMAL) {
                pressDot();
            } else if (code == KeyCode.ADD || "+".equals(e.getText())) {
                pressOp("+");
            } else if (code == KeyCode.SUBTRACT || "-".equals(e.getText())) {
                pressOp("-");
            } else if (code == KeyCode.MULTIPLY || "*".equals(e.getText())) {
                pressOp("*");
            } else if (code == KeyCode.DIVIDE || "/".equals(e.getText())) {
                pressOp("/");
            } else if (code == KeyCode.ENTER || code == KeyCode.EQUALS) {
                pressEquals();
            } else if (code == KeyCode.ESCAPE || code == KeyCode.BACK_SPACE) {
                clear();
            }
        });

        stage.setTitle("Simple Calculator (JavaFX)");
        stage.setScene(scene);
        stage.show();
    }

    private void addButton(GridPane grid, String text, int col, int row, Runnable action) {
        Button b = new Button(text);
        b.setPrefWidth(60);
        b.setPrefHeight(45);
        b.setOnAction(e -> action.run());
        grid.add(b, col, row);
    }

    private void pressDigit(String d) {
        if (startNewNumber) {
            display.setText(d);
            startNewNumber = false;
            return;
        }
        String cur = display.getText();
        if ("0".equals(cur)) {
            display.setText(d);
        } else {
            display.setText(cur + d);
        }
    }

    private void pressDot() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
            return;
        }
        String cur = display.getText();
        if (!cur.contains(".")) {
            display.setText(cur + ".");
        }
    }

    private void pressOp(String op) {
        double current = parseDisplay();
        if (pendingOp == null) {
            storedValue = current;
        } else if (!startNewNumber) {
            storedValue = apply(storedValue, current, pendingOp);
            display.setText(format(storedValue));
        }
        pendingOp = op;
        startNewNumber = true;
    }

    private void pressEquals() {
        if (pendingOp == null) {
            display.setText(format(parseDisplay()));
            startNewNumber = true;
            return;
        }
        double current = parseDisplay();
        double result = apply(storedValue, current, pendingOp);
        display.setText(format(result));
        storedValue = result;
        pendingOp = null;
        startNewNumber = true;
    }

    private void clear() {
        display.setText("0");
        storedValue = 0.0;
        pendingOp = null;
        startNewNumber = true;
    }

    private double parseDisplay() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private double apply(double a, double b, String op) {
        if (op == null) return b;
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> (b == 0.0) ? Double.NaN : a / b;
            default -> b;
        };
    }

    private String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            return "Error";
        }
        if (Math.abs(v - Math.rint(v)) < 1e-12) {
            return String.valueOf((long) Math.rint(v));
        }
        return String.valueOf(v);
    }

    /**
     * Launches the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
