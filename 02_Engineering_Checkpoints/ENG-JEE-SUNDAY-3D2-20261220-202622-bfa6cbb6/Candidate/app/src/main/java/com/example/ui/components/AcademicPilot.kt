package com.example.ui.components

import android.os.Build
import android.view.View
import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

internal data class PilotEquation(val spoken: String, val heightEm: Int, val math: String)
internal data class PilotSection(val heading: String, val text: String, val equations: List<PilotEquation> = emptyList())
internal data class PilotQuestion(val prompt: String, val equations: List<PilotEquation>, val solution: List<PilotSection>)

internal object AcademicPilot {
    const val DETERMINANTS = "c_math_system_linear_equations"
    const val IONIC_EQUILIBRIUM = "c_chem_acid_base_ph_ostwald"
    const val DETERMINANTS_PRACTICE = "q_math_md_2"
    const val IONIC_PRACTICE = "q_chem_equil_4"

    fun lesson(conceptId: String): List<PilotSection>? = when (conceptId) {
        DETERMINANTS -> listOf(
            PilotSection("Key idea", "Cramer’s rule finds each unknown in a square system A x = b. Replace the column for that unknown with the constants column b to get the matrix Aᵢ."),
            PilotSection("Formula", "Divide the replacement determinant by the coefficient determinant.", listOf(AcademicPilotEquations.CramerRule)),
            PilotSection("When it applies", "Use the formula when det(A) ≠ 0. Then the solution is unique."),
            PilotSection("Worked example", "Solve 2x + y = 5 and x − y = 1. The coefficient determinant is −3. Replacing columns 1 and 2 gives determinants −6 and −3, respectively.", listOf(AcademicPilotEquations.CramerExample)),
            PilotSection("Check the result", "y = 1. Substituting x = 2 and y = 1 gives 5 in the first equation and 1 in the second."),
            PilotSection("Common mistake", "If det(A) = 0, do not divide. Use row reduction to decide whether there are no solutions or infinitely many.")
        )
        IONIC_EQUILIBRIUM -> listOf(
            PilotSection("Key idea", "In water, a small fraction of water molecules react to form hydronium and hydroxide.", listOf(AcademicPilotEquations.WaterReaction)),
            PilotSection("Formula", "In the dilute concentration model, the product is approximately 1.0 × 10⁻¹⁴ at 25 °C.", listOf(AcademicPilotEquations.WaterConstant)),
            PilotSection("For a weak acid", "For an initial monoprotic acid concentration C and a fraction α dissociated, use this relation when the solution is dilute, there is no added common ion, and water contributes negligibly to the hydronium concentration.", listOf(AcademicPilotEquations.AcidDissociation)),
            PilotSection("Worked example", "For Kₐ = 1.0 × 10⁻⁵ and C = 0.10 mol/L, α is about 1%. The small-α approximation gives [H₃O⁺] ≈ 1.0 × 10⁻³ mol/L and pH ≈ 3.00.", listOf(AcademicPilotEquations.WeakAcidApproximation)),
            PilotSection("Common mistake", "At very low acid concentrations, keep water’s contribution. Using only the added acid concentration can incorrectly predict a basic pH.")
        )
        else -> null
    }

    fun question(conceptId: String, questionId: String): PilotQuestion? = when {
        conceptId == DETERMINANTS && questionId == DETERMINANTS_PRACTICE -> PilotQuestion(
            "For which value of a does the system have infinitely many solutions?",
            listOf(AcademicPilotEquations.CramerPractice),
            listOf(
                PilotSection("1. Check for a zero determinant", "Subtract row 2 from row 3 in the coefficient matrix. The last row becomes (0, 0, a² − 3). The top-left 2 × 2 determinant equals 1.", listOf(AcademicPilotEquations.CramerPracticeResult)),
                PilotSection("2. Check consistency", "A zero determinant requires a = ±√3. At either value, equations 2 and 3 have identical left sides. Their right sides would match only if a + 1 = 5, which requires a = 4."),
                PilotSection("Answer", "No value of a makes both conditions true, so the system never has infinitely many solutions.")
            )
        )
        conceptId == IONIC_EQUILIBRIUM && questionId == IONIC_PRACTICE -> PilotQuestion(
            "What is the pH of aqueous hydrochloric acid at 25 °C at the concentration shown?",
            listOf(AcademicPilotEquations.AcidPractice),
            listOf(
                PilotSection("1. Include water", "Let h = [H₃O⁺]. Charge balance gives h = C + [OH⁻]. From the water equilibrium, [OH⁻] = K_w/h."),
                PilotSection("2. Solve for hydronium", "Substitute to get h² − Ch − K_w = 0. Keep the positive root.", listOf(AcademicPilotEquations.AcidPracticeBalance)),
                PilotSection("Answer", "h ≈ 1.051 × 10⁻⁷ mol/L. The solution is slightly acidic.", listOf(AcademicPilotEquations.AcidPracticeResult))
            )
        )
        else -> null
    }
}

@Composable
internal fun AcademicPilotSections(sections: List<PilotSection>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        sections.forEach { section ->
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(section.heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                AcademicText(section.text, style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp)
                section.equations.forEach { AcademicPilotFormula(it) }
            }
        }
    }
}

@Composable
internal fun AcademicPilotFormula(equation: PilotEquation) {
    val scale = LocalDensity.current.fontScale
    val canRender = remember {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) false
        else (WebView.getCurrentWebViewPackage()?.versionName?.substringBefore('.')?.toIntOrNull() ?: 0) >= 109
    }
    if (!canRender || scale > 1.5f) {
        Text(equation.spoken, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.testTag("pilot_equation_text"))
        return
    }
    val foreground = MaterialTheme.colorScheme.onSurface.toArgb() and 0xFFFFFF
    val cssColor = foreground.toString(16).padStart(6, '0')
    val html = remember(equation, cssColor, scale) {
        """<!DOCTYPE html><html lang="en"><head><meta name="viewport" content="width=device-width, initial-scale=1"><meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'"><style>html,body{margin:0;padding:0;background:transparent;color:#$cssColor}body{overflow-x:auto;padding:4px 2px}math{font-size:${18 * scale}px;width:max-content;max-width:none;margin:0 auto}</style></head><body>${equation.math}</body></html>"""
    }
    AndroidView(
        modifier = Modifier.fillMaxWidth().height((equation.heightEm * 18 * scale + 20).dp)
            .testTag("pilot_equation_mathml").semantics { contentDescription = equation.spoken },
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.blockNetworkLoads = true
                settings.textZoom = 100
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                isVerticalScrollBarEnabled = false
            }
        },
        update = { view ->
            if (view.tag != html) {
                view.tag = html
                view.loadDataWithBaseURL("https://prepvia.invalid/", html, "text/html", "UTF-8", null)
            }
        },
        onRelease = { it.destroy() }
    )
}
