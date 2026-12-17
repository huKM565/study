package ru.hukm.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Composable
fun TheoryScreen(onExit: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Title("Метод наименьших квадратов")
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FormulaCard(
                Modifier.weight(1f).fillMaxHeight(),
                "S = Σ (yᵢ − ŷᵢ)² → min",
                """
                    где yᵢ — наблюдаемое значение эндогенной переменной;
                    ŷᵢ — расчётное значение эндогенной переменной;
                    i — номер наблюдения, i = 1, …, m;
                    m — объём выборки.
                """.trimIndent()
            )
            FormulaCard(
                Modifier.weight(1f).fillMaxHeight(),
                "ŷ = a₀ + a₁ · x",
                """
                    где ŷ — эндогенная переменная (время сортировки);
                    x — экзогенная переменная, x = n² / 10⁶, так как T(n) = O(n²);
                    a₀ — свободный коэффициент;
                    a₁ — выборочный коэффициент.
                """.trimIndent()
            )
            FormulaCard(
                Modifier.weight(1f).fillMaxHeight(),
                "Sx = √( Σ (xᵢ − x̄)² / m )\nSy = √( Σ (yᵢ − ȳ)² / m )",
                """
                    где x̄ — среднее арифметическое значение выборки X;
                    ȳ — среднее арифметическое значение выборки Y;
                    m — объём выборки.
                """.trimIndent()
            )
        }
        Row(Modifier.fillMaxWidth().weight(1.1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FormulaCard(
                Modifier.weight(1f).fillMaxHeight(),
                """
                    ∂S/∂a₀ = −2 · Σ (yᵢ − a₀ − a₁ · xᵢ) = 0
                    ∂S/∂a₁ = −2 · Σ (yᵢ − a₀ − a₁ · xᵢ) · xᵢ = 0

                    m · a₀ + a₁ · Σ xᵢ = Σ yᵢ
                    a₀ · Σ xᵢ + a₁ · Σ xᵢ² = Σ xᵢ · yᵢ
                """.trimIndent()
            )
            OutlinedCard(Modifier.weight(1f).fillMaxHeight()) {
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("r = ", fontSize = 17.sp)
                        Column(Modifier.width(IntrinsicSize.Max), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("m · Σ xᵢ · yᵢ − Σ xᵢ · Σ yᵢ", fontSize = 16.sp)
                            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface)
                            Text("√((m · Σ xᵢ² − (Σ xᵢ)²) · (m · Σ yᵢ² − (Σ yᵢ)²))", fontSize = 16.sp)
                        }
                    }
                    Text("R² = r²", fontSize = 18.sp)
                }
            }
            FormulaCard(
                Modifier.weight(1f).fillMaxHeight(),
                """
                    x̄ = Σ xᵢ / m,   ȳ = Σ yᵢ / m

                    Э = a₁ · x̄ / ȳ

                    β = a₁ · Sx / Sy
                """.trimIndent()
            )
        }
        Text("Δ = t(0,975; m − 2) · Sy / √m.\n" +
            "Доверительная вероятность 95 %, α = 0,05, f = m − 2; y = a₀ + a₁ · x ± Δ.",
            Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 16.sp)
        OutlinedButton(onExit, Modifier.fillMaxWidth().height(52.dp)) { Text("Выход") }
    }
}

@Composable
private fun FormulaCard(modifier: Modifier, formulas: String, notes: String = "") {
    OutlinedCard(modifier) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(formulas, textAlign = TextAlign.Center, fontSize = 18.sp, lineHeight = 26.sp)
            if (notes.isNotEmpty()) Text(notes, Modifier.fillMaxWidth(), fontSize = 15.sp, lineHeight = 21.sp)
        }
    }
}
