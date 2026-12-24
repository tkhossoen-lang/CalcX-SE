package com.hrrobiul.calcxse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hrrobiul.calcxse.data.CalcHistoryEntry
import com.hrrobiul.calcxse.data.SecurityConfig
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter

@Composable
fun MinimalCalculatorScreen(
    config: SecurityConfig,
    history: List<CalcHistoryEntry>,
    onUnlockRealVault: () -> Unit,
    onUnlockDecoyVault: () -> Unit,
    onOpenResetDialog: () -> Unit,
    onOpenLeftMenu: () -> Unit,
    onRecordHistory: (CalcHistoryEntry) -> Unit
) {
    var expression by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }
    var rightTapCount by remember { mutableIntStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }

    val now = LocalDate.now()
    val hijri = HijrahDate.from(now).toString().substringAfter("Hijrah ")
    val enDate = now.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

    val bgColor = Color(0xFFE5E5E7)
    val keyBg = Color(0xFFDADADF)
    val orangeEquals = Color(0xFFF37A16)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Top bar: Left Menu (History + utilities), Center dates (AR/BN/EN), Right CalcX-SE (3-tap reset)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenLeftMenu) {
                Icon(Icons.Default.Menu, contentDescription = "Menu & History", tint = Color(0xFF1C1C1E))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AR: $hijri", fontSize = 10.sp, color = Color(0xFF48484A))
                Text("BN: ${now.day}/${now.monthValue}/${now.year}", fontSize = 10.sp, color = Color(0xFF48484A))
                Text("EN: $enDate", fontSize = 10.sp, color = Color(0xFF48484A))
            }

            Text(
                text = "CalcX-SE",
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1C1E),
                modifier = Modifier.clickable {
                    val current = System.currentTimeMillis()
                    if (current - lastTapTime < 900L) rightTapCount += 1 else rightTapCount = 1
                    lastTapTime = current
                    if (rightTapCount >= 3) {
                        rightTapCount = 0
                        onOpenResetDialog()
                    }
                }
            )
        }

        Text(
            text = "create by HR Robiul",
            fontSize = 11.sp,
            color = Color(0xFF636366),
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = expression,
            fontSize = 22.sp,
            color = Color(0xFF48484A),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = display,
            fontSize = 52.sp,
            fontWeight = FontWeight.Light,
            color = Color(0xFF1C1C1E),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        val rows = listOf(
            listOf("AC", "%", "⌫", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "=")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    val isEquals = key == "="
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(70.dp)
                            .clip(CircleShape)
                            .background(if (isEquals) orangeEquals else keyBg)
                            .clickable {
                                when (key) {
                                    "AC" -> {
                                        expression = ""
                                        display = "0"
                                    }
                                    "⌫" -> {
                                        expression = expression.dropLast(1)
                                        display = expression.ifEmpty { "0" }
                                    }
                                    "=" -> {
                                        when {
                                            expression == config.pin -> {
                                                expression = ""
                                                display = "0"
                                                onUnlockRealVault()
                                            }
                                            config.decoyPin != null && expression == config.decoyPin -> {
                                                expression = ""
                                                display = "0"
                                                onUnlockDecoyVault()
                                            }
                                            else -> {
                                                val result = evalMinimal(expression)
                                                onRecordHistory(
                                                    CalcHistoryEntry(
                                                        expression = expression,
                                                        result = result,
                                                        timestamp = LocalDateTime.now().toString()
                                                    )
                                                )
                                                display = result
                                            }
                                        }
                                    }
                                    else -> {
                                        expression += key
                                        display = expression
                                    }
                                }
                            }
                    ) {
                        Text(
                            text = key,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isEquals) Color.White else Color(0xFF1C1C1E)
                        )
                    }
                }
            }
        }
    }
}

private fun evalMinimal(expr: String): String {
    val clean = expr.replace("×", "*").replace("÷", "/")
    val parts = clean.split("+", "-", "*", "/")
    if (parts.size != 2) return expr.ifEmpty { "0" }
    val a = parts[0].toDoubleOrNull() ?: return expr
    val b = parts[1].toDoubleOrNull() ?: return expr
    val res = when {
        clean.contains("+") -> a + b
        clean.contains("-") -> a - b
        clean.contains("*") -> a * b
        clean.contains("/") && b != 0.0 -> a / b
        else -> return expr
    }
    return if (res % 1.0 == 0.0) res.toLong().toString() else res.toString()
}
