package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

internal data class PhysicsWorkedFigure(
    val title: String,
    val image: Int,
    val imageDescription: String,
    val problem: String,
    val solutionSteps: List<String>,
    val takeaway: String,
    val reference: String
)

internal fun physicsWorkedFigure(conceptId: String): PhysicsWorkedFigure? = when (conceptId) {
    "c_phys_projectile_motion", "c_jee_phys_projectile_motion" -> PhysicsWorkedFigure(
        title = "Reading a projectile trajectory",
        image = R.drawable.prepvia_projectile_trajectory,
        imageDescription = "Height in metres against horizontal distance in metres. The projectile starts at the origin, peaks at x = 12 m and y = 5 m, and lands at x = 24 m and y = 0 m.",
        problem = "A ball is launched with horizontal and upward velocity components of 12 m/s and 10 m/s. Use g = 10 m/s², neglect air resistance, and assume it lands at launch height. Find its peak height and range.",
        solutionSteps = listOf(
            "At the peak, the vertical velocity is zero. It decreases by 10 m/s each second, so the ball reaches the peak after 1 s.",
            "In that first second, the average vertical velocity is (10 + 0) / 2 = 5 m/s. The peak height is 5 m.",
            "The ball takes another 1 s to return to launch height. It moves horizontally at 12 m/s for 2 s, so its range is 24 m."
        ),
        takeaway = "At the peak, the ball still moves horizontally at 12 m/s and accelerates downward at 10 m/s².",
        reference = "OpenStax University Physics, Volume 1, §4.3 Projectile Motion"
    )
    "c_phys_kirchhoff_wheatstone", "c_jee_phys_kirchhoff_circuits" -> PhysicsWorkedFigure(
        title = "Following the voltage around a circuit",
        image = R.drawable.prepvia_series_loop,
        imageDescription = "One closed loop with an ideal 12 V source and 2 ohm and 4 ohm resistors in series. Conventional current travels clockwise, from left to right through the resistors.",
        problem = "An ideal 12 V source drives current through 2 Ω and 4 Ω resistors in series. Find the current and the potential drop across each resistor.",
        solutionSteps = listOf(
            "The same current I flows through both resistors. Moving clockwise, the source gives a 12 V rise and each resistor gives a drop of I times its resistance.",
            "Kirchhoff’s loop rule gives 12 V − I × 2 Ω − I × 4 Ω = 0. Therefore I = 12 V / 6 Ω = 2 A.",
            "The drops are 2 A × 2 Ω = 4 V and 2 A × 4 Ω = 8 V. Their sum equals the 12 V rise."
        ),
        takeaway = "The current is the same through both resistors. The larger resistor has the larger voltage drop.",
        reference = "NCERT Class XII Physics, Current Electricity, §§3.4 and 3.12"
    )
    "c_phys_circular_dynamics", "c_jee_phys_friction_circular_banking" -> PhysicsWorkedFigure(
        title = "Forces on a banked turn",
        image = R.drawable.prepvia_banked_road,
        imageDescription = "The road slopes upward to the right. The centre of the turn is to the left. Weight acts vertically down. The normal force points upward and inward, perpendicular to the road. This example has zero sideways friction.",
        problem = "A road curves with radius 45 m and a banking angle θ such that tan θ = 0.5. Use g = 10 m/s². Find the speed at which no sideways friction is needed.",
        solutionSteps = listOf(
            "There is no vertical acceleration. The vertical component of the normal force balances weight, so N cos θ = mg.",
            "The horizontal component points inward and provides the acceleration for the turn, so N sin θ = mv² / r.",
            "Divide the two equations to get tan θ = v² / (rg). Then v² = 45 × 10 × 0.5 = 225 m²/s², so v = 15 m/s."
        ),
        takeaway = "At this speed the road’s normal force provides the inward component. With the same banking angle, friction acts up the slope below this speed and down the slope above it if the tyres maintain their grip.",
        reference = "OpenStax University Physics, Volume 1, §6.3 Centripetal Force"
    )
    else -> null
}

@Composable
internal fun PhysicsLessonVisual(figure: PhysicsWorkedFigure) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(figure.title, style = MaterialTheme.typography.titleMedium)
            val illustration = painterResource(figure.image)
            Image(
                painter = illustration,
                contentDescription = figure.imageDescription,
                modifier = Modifier.fillMaxWidth()
                    .aspectRatio(illustration.intrinsicSize.width / illustration.intrinsicSize.height)
                    .clip(RoundedCornerShape(8.dp))
            )
            AcademicText(figure.problem, style = MaterialTheme.typography.bodyMedium)
            Text("Worked solution", style = MaterialTheme.typography.titleSmall)
            figure.solutionSteps.forEachIndexed { i, step ->
                AcademicText("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium)
            }
            AcademicText(figure.takeaway, style = MaterialTheme.typography.bodyMedium)
            Text(figure.reference, style = MaterialTheme.typography.bodySmall)
        }
    }
}
