package com.bilal.focusflow;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CalculatorActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private String currentInput = "0";
    private String expression = "";
    private double firstOperand = 0;
    private String operator = "";
    private boolean isNewOperation = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        setNumberButton(R.id.btn0, "0");
        setNumberButton(R.id.btn1, "1");
        setNumberButton(R.id.btn2, "2");
        setNumberButton(R.id.btn3, "3");
        setNumberButton(R.id.btn4, "4");
        setNumberButton(R.id.btn5, "5");
        setNumberButton(R.id.btn6, "6");
        setNumberButton(R.id.btn7, "7");
        setNumberButton(R.id.btn8, "8");
        setNumberButton(R.id.btn9, "9");
        setNumberButton(R.id.btnDot, ".");

        findViewById(R.id.btnAdd).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator("÷"));
        findViewById(R.id.btnPercent).setOnClickListener(v -> applyPercent());

        findViewById(R.id.btnC).setOnClickListener(v -> clearAll());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> backspace());
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculate());
    }

    private void setNumberButton(int id, String number) {
        findViewById(id).setOnClickListener(v -> appendNumber(number));
    }

    private void appendNumber(String number) {
        if (isNewOperation) {
            currentInput = number.equals(".") ? "0." : number;
            isNewOperation = false;
        } else {
            if (number.equals(".") && currentInput.contains(".")) return;
            if (currentInput.equals("0") && !number.equals(".")) {
                currentInput = number;
            } else {
                currentInput += number;
            }
        }
        tvResult.setText(currentInput);
    }

    private void setOperator(String op) {
        if (!operator.isEmpty() && !isNewOperation) {
            calculate();
        }
        firstOperand = Double.parseDouble(currentInput);
        operator = op;
        expression = currentInput + " " + op;
        tvExpression.setText(expression);
        isNewOperation = true;
    }

    private void calculate() {
        if (operator.isEmpty() || isNewOperation) return;
        double secondOperand = Double.parseDouble(currentInput);
        double result = 0;

        switch (operator) {
            case "+": result = firstOperand + secondOperand; break;
            case "-": result = firstOperand - secondOperand; break;
            case "×": result = firstOperand * secondOperand; break;
            case "÷":
                if (secondOperand == 0) {
                    tvResult.setText("خطأ");
                    clearAll();
                    return;
                }
                result = firstOperand / secondOperand;
                break;
        }

        expression += " " + currentInput + " =";
        tvExpression.setText(expression);

        // إصلاح: تقريب النتيجة لـ 10 منازل عشرية وإزالة الأصفار الزائدة
        result = Math.round(result * 1e10) / 1e10;
        
        if (result == Math.floor(result) && !Double.isInfinite(result)) {
            currentInput = String.valueOf((long) result);
        } else {
            currentInput = String.valueOf(result);
        }
        tvResult.setText(currentInput);
        operator = "";
        isNewOperation = true;
    }

    private void applyPercent() {
        double value = Double.parseDouble(currentInput);
        value = Math.round((value / 100) * 1e10) / 1e10;
        currentInput = String.valueOf(value);
        tvResult.setText(currentInput);
    }

    private void clearAll() {
        currentInput = "0";
        expression = "";
        operator = "";
        firstOperand = 0;
        isNewOperation = true;
        tvResult.setText("0");
        tvExpression.setText("");
    }

    private void backspace() {
        if (currentInput.length() > 1) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        } else {
            currentInput = "0";
        }
        tvResult.setText(currentInput);
    }
                }
