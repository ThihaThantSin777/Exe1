package com.example.calculator

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = colorResource(id = R.color.primary),
            secondary = colorResource(id = R.color.secondary),
            background = colorResource(id = R.color.background),
            surface = colorResource(id = R.color.surface),
            onPrimary = colorResource(id = R.color.white),
            onSecondary = colorResource(id = R.color.white),
            onBackground = colorResource(id = R.color.white),
            onSurface = colorResource(id = R.color.white)
        ),
        content = content
    )
}

@Composable
fun CalculatorScreen() {
    val context = LocalContext.current

    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(context.getString(R.string.display_default)) }
    var errorMessage by remember { mutableStateOf("") }

    fun appendNumber(number: String) {
        errorMessage = ""
        expression += number
    }

    fun appendOperator(op: String) {
        errorMessage = ""
        if (expression.isEmpty()) {
            if (op == "-") {
                expression += op
            } else {
                errorMessage = context.getString(R.string.error_enter_number_first)
            }
            return
        }

        val lastChar = expression.lastOrNull()
        if (lastChar in listOf('+', '-', '×', '÷')) {
            if (op == "-" && lastChar != '-') {
                expression += op
            } else {
                expression = expression.dropLast(1) + op
            }
        } else {
            expression += op
        }
    }

    fun clear() {
        expression = ""
        result = context.getString(R.string.display_default)
        errorMessage = ""
    }

    fun evaluateExpression(expr: String): Double {
        if (expr.isEmpty()) return 0.0

        val normalizedExpr = expr.replace("×", "*").replace("÷", "/")

        val numbers = mutableListOf<Double>()
        val operators = mutableListOf<Char>()
        var currentNumber = ""
        var expectingNumber = true

        for ((index, char) in normalizedExpr.withIndex()) {
            when (char) {
                in '0'..'9', '.' -> {
                    currentNumber += char
                    expectingNumber = false
                }

                '-' -> {
                    if (expectingNumber || index == 0) {
                        currentNumber += char
                    } else {
                        if (currentNumber.isNotEmpty()) {
                            numbers.add(currentNumber.toDouble())
                            currentNumber = ""
                        }
                        operators.add(char)
                        expectingNumber = true
                    }
                }

                '+', '*', '/' -> {
                    if (currentNumber.isNotEmpty()) {
                        numbers.add(currentNumber.toDouble())
                        currentNumber = ""
                    }
                    operators.add(char)
                    expectingNumber = true
                }
            }
        }

        if (currentNumber.isNotEmpty()) {
            numbers.add(currentNumber.toDouble())
        }

        if (numbers.isEmpty()) return 0.0
        if (numbers.size <= operators.size) {
            throw IllegalArgumentException("Invalid expression")
        }

        var i = 0
        while (i < operators.size) {
            if (i + 1 >= numbers.size) break

            when (operators[i]) {
                '*' -> {
                    val result = numbers[i] * numbers[i + 1]
                    numbers[i] = result
                    numbers.removeAt(i + 1)
                    operators.removeAt(i)
                    i--
                }

                '/' -> {
                    if (numbers[i + 1] == 0.0) {
                        return Double.NaN
                    }
                    val result = numbers[i] / numbers[i + 1]
                    numbers[i] = result
                    numbers.removeAt(i + 1)
                    operators.removeAt(i)
                    i--
                }
            }
            i++
        }

        var finalResult = numbers[0]
        for (j in operators.indices) {
            if (j + 1 >= numbers.size) break

            when (operators[j]) {
                '+' -> finalResult += numbers[j + 1]
                '-' -> finalResult -= numbers[j + 1]
            }
        }

        return finalResult
    }

    @SuppressLint("DefaultLocale")
    fun calculate() {
        if (expression.isEmpty()) {
            errorMessage = context.getString(R.string.error_no_expression)
            return
        }

        var cleanExpression = expression
        while (cleanExpression.isNotEmpty() &&
            cleanExpression.last() in listOf('+', '-', '×', '÷')
        ) {
            cleanExpression = cleanExpression.dropLast(1)
        }

        if (cleanExpression.isEmpty()) {
            errorMessage = context.getString(R.string.error_no_expression)
            return
        }

        try {
            val calculatedResult = evaluateExpression(cleanExpression)

            if (calculatedResult.isNaN() || calculatedResult.isInfinite()) {
                errorMessage = context.getString(R.string.error_divide_by_zero)
                return
            }

            result = if (calculatedResult % 1.0 == 0.0) {
                calculatedResult.toInt().toString()
            } else {
                String.format("%.2f", calculatedResult)
            }

            expression = cleanExpression
            errorMessage = ""

        } catch (e: Exception) {
            errorMessage = e.toString()
        }
    }

    val backgroundStart = colorResource(id = R.color.background_gradient_start)
    val backgroundEnd = colorResource(id = R.color.background_gradient_end)
    val displayBg = colorResource(id = R.color.display_background)
    val textPrimary = colorResource(id = R.color.text_primary)
    val expressionText = colorResource(id = R.color.expression_text)
    val expressionPlaceholder = colorResource(id = R.color.expression_placeholder)
    val errorText = colorResource(id = R.color.error_text)
    val accentGlow = colorResource(id = R.color.accent_glow)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(backgroundStart, backgroundEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_screen)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_large))
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(id = R.dimen.padding_vertical_header)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.calculator_title),
                    fontSize = dimensionResource(id = R.dimen.text_size_title).value.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

                Box(
                    modifier = Modifier
                        .size(dimensionResource(id = R.dimen.indicator_size))
                        .background(accentGlow, CircleShape)
                        .blur(dimensionResource(id = R.dimen.indicator_blur))
                )
            }


            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.display_height))
                    .shadow(
                        elevation = dimensionResource(id = R.dimen.display_elevation),
                        shape = RoundedCornerShape(dimensionResource(id = R.dimen.display_corner_radius)),
                        ambientColor = accentGlow.copy(alpha = 0.3f)
                    ),
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.display_corner_radius)),
                colors = CardDefaults.cardColors(
                    containerColor = displayBg.copy(alpha = 0.8f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(id = R.dimen.padding_card)),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = expression.ifEmpty { stringResource(id = R.string.display_default) },
                        fontSize = dimensionResource(id = R.dimen.text_size_expression).value.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (expression.isEmpty())
                            expressionPlaceholder
                        else
                            expressionText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = errorText,
                            fontSize = dimensionResource(id = R.dimen.text_size_error).value.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = result,
                        fontSize = dimensionResource(id = R.dimen.text_size_result).value.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.1f))


            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
                ) {
                    ModernButton(
                        stringResource(id = R.string.number_7),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("7") }
                    ModernButton(
                        stringResource(id = R.string.number_8),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("8") }
                    ModernButton(
                        stringResource(id = R.string.number_9),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("9") }
                    ModernButton(
                        stringResource(id = R.string.operator_divide),
                        Modifier.weight(1f),
                        ButtonType.OPERATOR
                    ) { appendOperator("÷") }
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
                ) {
                    ModernButton(
                        stringResource(id = R.string.number_4),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("4") }
                    ModernButton(
                        stringResource(id = R.string.number_5),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("5") }
                    ModernButton(
                        stringResource(id = R.string.number_6),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("6") }
                    ModernButton(
                        stringResource(id = R.string.operator_multiply),
                        Modifier.weight(1f),
                        ButtonType.OPERATOR
                    ) { appendOperator("×") }
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
                ) {
                    ModernButton(
                        stringResource(id = R.string.number_1),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("1") }
                    ModernButton(
                        stringResource(id = R.string.number_2),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("2") }
                    ModernButton(
                        stringResource(id = R.string.number_3),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("3") }
                    ModernButton(
                        stringResource(id = R.string.operator_subtract),
                        Modifier.weight(1f),
                        ButtonType.OPERATOR
                    ) { appendOperator("-") }
                }

              
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
                ) {
                    ModernButton(
                        stringResource(id = R.string.number_0),
                        Modifier.weight(1f),
                        ButtonType.NUMBER
                    ) { appendNumber("0") }
                    ModernButton(
                        stringResource(id = R.string.action_clear),
                        Modifier.weight(1f),
                        ButtonType.CLEAR
                    ) { clear() }
                    ModernButton(
                        stringResource(id = R.string.action_equals),
                        Modifier.weight(1f),
                        ButtonType.EQUALS
                    ) { calculate() }
                    ModernButton(
                        stringResource(id = R.string.operator_add),
                        Modifier.weight(1f),
                        ButtonType.OPERATOR
                    ) { appendOperator("+") }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_extra_large)))
        }
    }
}

enum class ButtonType {
    NUMBER, OPERATOR, CLEAR, EQUALS
}

@Composable
fun ModernButton(
    text: String,
    modifier: Modifier = Modifier,
    type: ButtonType = ButtonType.NUMBER,
    onClick: () -> Unit
) {
    val backgroundColor = when (type) {
        ButtonType.NUMBER -> colorResource(id = R.color.number_button)
        ButtonType.OPERATOR -> colorResource(id = R.color.operator_button)
        ButtonType.CLEAR -> colorResource(id = R.color.clear_button)
        ButtonType.EQUALS -> colorResource(id = R.color.equals_button)
    }

    val shadowColor = when (type) {
        ButtonType.OPERATOR -> colorResource(id = R.color.operator_button).copy(alpha = 0.4f)
        ButtonType.CLEAR -> colorResource(id = R.color.clear_button).copy(alpha = 0.4f)
        ButtonType.EQUALS -> colorResource(id = R.color.equals_button).copy(alpha = 0.4f)
        else -> Color.Transparent
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .height(dimensionResource(id = R.dimen.button_height))
            .shadow(
                elevation = if (type != ButtonType.NUMBER)
                    dimensionResource(id = R.dimen.button_elevation_special)
                else
                    dimensionResource(id = R.dimen.button_elevation_default),
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.button_corner_radius)),
                ambientColor = shadowColor
            ),
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.button_corner_radius)),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor
        ),
        contentPadding = PaddingValues(dimensionResource(id = R.dimen.spacing_small))
    ) {
        Text(
            text = text,
            fontSize = dimensionResource(id = R.dimen.text_size_button).value.sp,
            fontWeight = if (type == ButtonType.NUMBER) FontWeight.Medium else FontWeight.Bold,
            color = colorResource(id = R.color.text_primary)
        )
    }
}