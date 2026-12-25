package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.preferences.ExamCategory
import com.rrb.groupdmission.data.preferences.UserGender
import kotlin.math.roundToInt

data class OfficialPetRequirement(
    val genderLabel: String,
    val weightCarryRequirement: String,
    val runRequirement: String,
    val targetRunSeconds: Int,
    val exemptionNote: String
)

/**
 * Official RRB Group D (Level-1) Physical Efficiency Test (PET) norms.
 * Never invents custom relaxations; PwBD exemptions follow official RRB CEN notification.
 */
object PetStandards {

    const val MALE_1000M_TARGET_SECONDS = 4 * 60 + 15 // 255s
    const val FEMALE_1000M_TARGET_SECONDS = 5 * 60 + 40 // 340s

    fun getRequirement(gender: UserGender, category: ExamCategory): OfficialPetRequirement {
        val pwbdNote = if (category == ExamCategory.PWBD) {
            "PwBD candidates are generally exempted from PET per official RRB CEN notifications; confirm your specific CEN clause."
        } else {
            "Standard PET norms apply across UR, OBC, SC, ST, and EWS categories (1 chance only for each test)."
        }

        return when (gender) {
            UserGender.MALE -> OfficialPetRequirement(
                genderLabel = "Male",
                weightCarryRequirement = "Lift and carry 35 kg for 100 meters in 2 minutes (without putting weight down).",
                runRequirement = "Run 1000 meters in 4 minutes 15 seconds (255 seconds).",
                targetRunSeconds = MALE_1000M_TARGET_SECONDS,
                exemptionNote = pwbdNote
            )
            UserGender.FEMALE -> OfficialPetRequirement(
                genderLabel = "Female",
                weightCarryRequirement = "Lift and carry 20 kg for 100 meters in 2 minutes (without putting weight down).",
                runRequirement = "Run 1000 meters in 5 minutes 40 seconds (340 seconds).",
                targetRunSeconds = FEMALE_1000M_TARGET_SECONDS,
                exemptionNote = pwbdNote
            )
        }
    }

    fun calculateThousandMeterEquivalentSeconds(distanceMeters: Int, durationSeconds: Int): Int {
        if (distanceMeters <= 0 || durationSeconds <= 0) return 0
        return ((durationSeconds.toDouble() / distanceMeters.toDouble()) * 1000.0).roundToInt()
    }

    fun formatDuration(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return "%d:%02d".format(mins, secs)
    }
}
