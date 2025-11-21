package com.example.caculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.math.BigDecimal;
import java.util.Stack;
import org.mariuszgromada.math.mxparser.Expression;

public class MainActivity extends AppCompatActivity {

    TextView tvExpression, tvResult;
    StringBuilder expression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        int[] numberButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };

        int[] operatorButtons = {
                R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv
        };

        // click number
        View.OnClickListener numListener = v -> {
            Button b = (Button) v;
            expression.append(b.getText());
            tvExpression.setText(expression.toString());
        };

        for (int id : numberButtons) {
            findViewById(id).setOnClickListener(numListener);
        }

        // click math
        View.OnClickListener opListener = v -> {
            Button b = (Button) v;
            if (expression.length() == 0) return;
            expression.append(" ").append(b.getText()).append(" ");
            tvExpression.setText(expression.toString());
        };

        for (int id : operatorButtons) {
            findViewById(id).setOnClickListener(opListener);
        }

        // clear all element
        findViewById(R.id.btnAC).setOnClickListener(v -> {
            expression.setLength(0);
            tvExpression.setText("");
            tvResult.setText("0");
        });

        // Delete one char
        findViewById(R.id.btnDel).setOnClickListener(v -> {
            if (expression.length() > 0) {
                expression.deleteCharAt(expression.length() - 1);
                tvExpression.setText(expression.toString());
            }
        });

        // =
        findViewById(R.id.btnEqual).setOnClickListener(v -> {
            String exp = expression.toString()
                    .replace("×", "*")
                    .replace("÷", "/");

            try {
                BigDecimal result = evaluateExpression(exp);
                tvResult.setText(result.stripTrailingZeros().toPlainString());
            } catch (Exception e) {
                tvResult.setText("Error");
            }
        });
    }

    // function caculate normal math
    private BigDecimal evaluateExpression(String exp) {
        exp = exp.trim()
                .replace("×", "*")
                .replace("÷", "/");

        // delete white space
        while (exp.endsWith(" ")) {
            exp = exp.substring(0, exp.length() - 1);
        }

        // if end with operator, delete it
        if (exp.endsWith("+") || exp.endsWith("-") || exp.endsWith("*") || exp.endsWith("/")) {
            exp = exp.substring(0, exp.length() - 1).trim();
        }

        if (exp.isEmpty()) return BigDecimal.ZERO;

        Expression e = new Expression(exp);
        double result = e.calculate();

        if (Double.isNaN(result)) {
            return BigDecimal.ZERO;
        } else {
            return BigDecimal.valueOf(result);
        }
    }


    private boolean isNumber(String s) {
        return s.matches("-?\\d+(\\.\\d+)?");
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("*") || s.equals("/");
    }

    private int precedence(String op) {
        if (op.equals("+") || op.equals("-")) return 1;
        if (op.equals("*") || op.equals("/")) return 2;
        return 0;
    }

    private BigDecimal applyOp(BigDecimal a, BigDecimal b, String op) {
        switch (op) {
            case "+": return a.add(b);
            case "-": return a.subtract(b);
            case "*": return a.multiply(b);
            case "/":
                if (b.compareTo(BigDecimal.ZERO) == 0)
                    throw new ArithmeticException("Divide by zero");
                return a.divide(b, 8, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }

}
