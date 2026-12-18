package ru.hukm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TheoryScreen(onExit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Метод наименьших квадратов",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FormulaCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                formulas = "S = Σ (yᵢ − ŷᵢ)² → min",
                notes = "где yᵢ — наблюдаемое значение;\nŷᵢ — расчётное значение;\ni = 1, …, m; m — объём выборки."
            )
            FormulaCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                formulas = "ŷ = a₀ + a₁ · x",
                notes = "где ŷ — время сортировки;\nx = n² / 10⁶, так как T(n) = O(n²);\na₀ — свободный коэффициент;\na₁ — выборочный коэффициент."
            )
            FormulaCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                formulas = "Sx = √( Σ (xᵢ − x̄)² / m )\nSy = √( Σ (yᵢ − ȳ)² / m )",
                notes = "где x̄ — среднее по X;\nȳ — среднее по Y;\nm — объём выборки."
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1.1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FormulaCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                formulas = "∂S/∂a₀ = −2 · Σ (yᵢ − a₀ − a₁ · xᵢ) = 0\n" +
                    "∂S/∂a₁ = −2 · Σ (yᵢ − a₀ − a₁ · xᵢ) · xᵢ = 0\n\n" +
                    "m · a₀ + a₁ · Σ xᵢ = Σ yᵢ\n" +
                    "a₀ · Σ xᵢ + a₁ · Σ xᵢ² = Σ xᵢ · yᵢ"
            )
            FormulaCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                formulas = "r = (m · Σ xᵢyᵢ − Σ xᵢ · Σ yᵢ) /\n" +
                    "√((m · Σ xᵢ² − (Σ xᵢ)²) · (m · Σ yᵢ² − (Σ yᵢ)²))\n\n" +
                    "R² = r²"
            )
            FormulaCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                formulas = "x̄ = Σ xᵢ / m,   ȳ = Σ yᵢ / m\n\nЭ = a₁ · x̄ / ȳ\n\nβ = a₁ · Sx / Sy"
            )
        }
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Δ = t(0,975; m − 2) · Sy / √m     y = a₀ + a₁ · x ± Δ",
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp
                )
                Text(
                    text = "Доверительная вероятность 95 %, α = 0,05, число степеней свободы f = m − 2.",
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp
                )
            }
        }
        OutlinedButton(onExit, Modifier.fillMaxWidth().height(52.dp)) {
            Text("Выход")
        }
    }
}

@Composable
private fun FormulaCard(modifier: Modifier, formulas: String, notes: String = "") {
    OutlinedCard(modifier) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(formulas, textAlign = TextAlign.Center, fontSize = 18.sp, lineHeight = 26.sp)
            if (notes.isNotEmpty()) {
                Text(notes, Modifier.fillMaxWidth(), fontSize = 15.sp, lineHeight = 21.sp)
            }
        }
    }
}
