package com.comparativeanalysis;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.app.AlertDialog;

import com.lzannini.nativecomparativeanalysis.R;

public class MainActivity extends AppCompatActivity {

    private TextView resultText;
    private String input = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultText = findViewById(R.id.resultText);
        GridLayout grid = findViewById(R.id.buttonGrid);

        String[] buttons = {
                "7","8","9","/",
                "4","5","6","*",
                "1","2","3","-",
                "0",".","=","+",
                "C","Bench"
        };

        for (String label : buttons) {
            Button b = new Button(this);
            b.setText(label);
            b.setTextSize(24);
            b.setAllCaps(false);

            b.setOnClickListener(v -> handleInput(label));
            grid.addView(b);
        }
    }

    private void handleInput(String value) {
        switch (value) {
            case "=":
                try {
                    double eval = evalExpression(input);
                    resultText.setText(formatResult(eval));
                    input = "";
                } catch (Exception e) {
                    resultText.setText("Error");
                    input = "";
                }
                break;

            case "C":
                input = "";
                resultText.setText("");
                break;

            case "Bench":
                runBenchmark();
                break;

            default:
                input += value;
                resultText.setText(input);
                break;
        }
    }

    private double evalExpression(String expr) throws Exception {
        return new ExpressionParser().parse(expr);
    }

    private String formatResult(double value) {
        if (value == (long) value)
            return String.format("%d", (long) value);
        else
            return String.format("%s", value);
    }

    private void runBenchmark() {
        int r = 300000;
        java.util.Random rnd = new java.util.Random();
        long start = System.currentTimeMillis();

        double result = 0;
        java.util.LinkedList<Double> buffer = new java.util.LinkedList<>();

        for (int i = 0; i < r; i++) {

            // 1. numeri casuali
            double a = rnd.nextDouble() * 100000;
            double b = rnd.nextDouble() * 100000;

            // 2. calcolo aritmetico
            double x = (a * b) / (a + 1);

            // 3. trigonometria
            double y = Math.sin(x) * Math.cos(x);

            // 4. rolling buffer
            buffer.add(y);
            if (buffer.size() > 5)
                buffer.removeFirst();

            double s = 0;
            for (double v : buffer) s += v;

            // 5. conversione
            double z = Double.parseDouble(Double.toString(s));

            // 6. accumulo finale
            result += z;
        }

        long elapsed = System.currentTimeMillis() - start;

        new AlertDialog.Builder(this)
                .setTitle("Benchmark Result")
                .setMessage(
                        "Time taken: " + elapsed + " ms\n" +
                                "Result: " + result
                )
                .setPositiveButton("OK", null)
                .show();
    }

}

// Parser
class ExpressionParser {

    private int pos = -1, ch;

    public double parse(String str) throws Exception {
        if (str == null || str.isEmpty()) return 0;
        pos = -1;
        ch = -1;
        return parseExpression(str);
    }

    private void nextChar(String str) {
        ch = (++pos < str.length()) ? str.charAt(pos) : -1;
    }

    private boolean eat(String str, int charToEat) {
        while (ch == ' ') nextChar(str);
        if (ch == charToEat) {
            nextChar(str);
            return true;
        }
        return false;
    }

    private double parseExpression(String str) throws Exception {
        nextChar(str);
        double x = parseTerm(str);
        while (true) {
            if (eat(str, '+')) x += parseTerm(str);
            else if (eat(str, '-')) x -= parseTerm(str);
            else return x;
        }
    }

    private double parseTerm(String str) throws Exception {
        double x = parseFactor(str);
        while (true) {
            if (eat(str, '*')) x *= parseFactor(str);
            else if (eat(str, '/')) x /= parseFactor(str);
            else return x;
        }
    }

    private double parseFactor(String str) throws Exception {
        if (eat(str, '+')) return parseFactor(str);
        if (eat(str, '-')) return -parseFactor(str);

        double x;
        int startPos = pos;

        if (eat(str, '(')) {
            x = parseExpression(str);
            eat(str, ')');
        } else {
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar(str);
            if (startPos == pos) throw new Exception("Unexpected character: " + (char)ch);
            x = Double.parseDouble(str.substring(startPos, pos));
        }

        return x;
    }
}
