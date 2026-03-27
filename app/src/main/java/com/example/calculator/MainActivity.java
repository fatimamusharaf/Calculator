package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private StringBuilder currentInput = new StringBuilder();
    private double firstOperand  = 0;
    private double secondOperand = 0;
    private String currentOperator = "";
    private boolean operatorPressed  = false;
    private boolean resultDisplayed  = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult     = findViewById(R.id.tvResult);

        // Number buttons
        int[] numIds = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7,
            R.id.btn8, R.id.btn9
        };
        String[] numLabels = {"0","1","2","3","4","5","6","7","8","9"};

        for (int i = 0; i < numIds.length; i++) {
            final String label = numLabels[i];
            findViewById(numIds[i]).setOnClickListener(v -> onNumberClick(label));
        }

        // Decimal
        findViewById(R.id.btnDot).setOnClickListener(v -> onDecimalClick());

        // Operators
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperatorClick("+"));
        findViewById(R.id.btnSub).setOnClickListener(v -> onOperatorClick("−"));
        findViewById(R.id.btnMul).setOnClickListener(v -> onOperatorClick("×"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> onOperatorClick("÷"));

        // Equals
        findViewById(R.id.btnEqual).setOnClickListener(v -> onEqualClick());

        // Clear
        findViewById(R.id.btnClear).setOnClickListener(v -> onClearClick());

        // Backspace
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackspaceClick());

        // Toggle sign
        findViewById(R.id.btnToggleSign).setOnClickListener(v -> onToggleSign());

        // Percent
        findViewById(R.id.btnPercent).setOnClickListener(v -> onPercentClick());

        updateDisplay("0", "");
    }

    private void onNumberClick(String num) {
        if (resultDisplayed) {
            currentInput.setLength(0);
            resultDisplayed = false;
        }
        if (operatorPressed) {
            currentInput.setLength(0);
            operatorPressed = false;
        }
        if (currentInput.toString().equals("0")) {
            currentInput.setLength(0);
        }
        currentInput.append(num);
        updateDisplay(currentInput.toString(), tvExpression.getText().toString());
    }

    private void onDecimalClick() {
        if (resultDisplayed) { currentInput.setLength(0); resultDisplayed = false; }
        if (operatorPressed) { currentInput.setLength(0); operatorPressed = false; }
        if (!currentInput.toString().contains(".")) {
            if (currentInput.length() == 0) currentInput.append("0");
            currentInput.append(".");
        }
        updateDisplay(currentInput.toString(), tvExpression.getText().toString());
    }

    private void onOperatorClick(String op) {
        resultDisplayed = false;
        if (currentInput.length() == 0 && !currentOperator.isEmpty()) {
            // Just change the operator
            String expr = tvExpression.getText().toString();
            if (expr.length() > 1) {
                expr = expr.substring(0, expr.length() - 1) + op;
                tvExpression.setText(expr);
            }
            currentOperator = op;
            return;
        }
        if (currentInput.length() > 0) {
            if (!currentOperator.isEmpty() && !operatorPressed) {
                // chain calculation
                secondOperand = parseInput();
                firstOperand  = calculate(firstOperand, secondOperand, currentOperator);
                String result = formatResult(firstOperand);
                tvExpression.setText(result + " " + op);
                updateDisplay(result, result + " " + op);
            } else {
                firstOperand = parseInput();
                tvExpression.setText(currentInput + " " + op);
            }
        }
        currentOperator  = op;
        operatorPressed  = true;
    }

    private void onEqualClick() {
        if (currentOperator.isEmpty() || currentInput.length() == 0) return;
        secondOperand = parseInput();
        String expr   = tvExpression.getText().toString();
        if (operatorPressed) {
            // nothing new typed, show expression with same second operand
            expr = formatResult(firstOperand) + " " + currentOperator + " " + currentInput;
        }
        tvExpression.setText(expr + " =");

        double result = calculate(firstOperand, secondOperand, currentOperator);
        String resultStr;

        if (Double.isInfinite(result)) {
            resultStr = "Maths error";
        } else if (Double.isNaN(result)) {
            resultStr = "Error";
        } else {
            resultStr = formatResult(result);
        }

        updateDisplay(resultStr, expr + " =");
        currentInput.setLength(0);
        currentInput.append(resultStr);
        firstOperand    = result;
        currentOperator = "";
        resultDisplayed = true;
    }

    private void onClearClick() {
        currentInput.setLength(0);
        firstOperand     = 0;
        secondOperand    = 0;
        currentOperator  = "";
        operatorPressed  = false;
        resultDisplayed  = false;
        updateDisplay("0", "");
    }

    private void onBackspaceClick() {
        if (resultDisplayed || currentInput.length() == 0) return;
        currentInput.deleteCharAt(currentInput.length() - 1);
        String display = currentInput.length() == 0 ? "0" : currentInput.toString();
        updateDisplay(display, tvExpression.getText().toString());
    }

    private void onToggleSign() {
        if (currentInput.length() == 0) return;
        double val = parseInput() * -1;
        currentInput.setLength(0);
        currentInput.append(formatResult(val));
        updateDisplay(currentInput.toString(), tvExpression.getText().toString());
    }

    private void onPercentClick() {
        if (currentInput.length() == 0) return;
        double val = parseInput() / 100.0;
        currentInput.setLength(0);
        currentInput.append(formatResult(val));
        updateDisplay(currentInput.toString(), tvExpression.getText().toString());
    }

    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷": return b == 0 ? Double.POSITIVE_INFINITY : a / b;
            default:  return b;
        }
    }

    private double parseInput() {
        try { return Double.parseDouble(currentInput.toString()); }
        catch (NumberFormatException e) { return 0; }
    }

    private String formatResult(double val) {
        if (val == (long) val) return String.valueOf((long) val);
        // Limit to 8 decimal places
        String s = String.format("%.8f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }

    private void updateDisplay(String main, String expr) {
        tvResult.setText(main);
        tvExpression.setText(expr);
    }
}
