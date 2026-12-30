package com.example

import com.example.data.InheritanceCalculator
import com.example.data.InheritanceInput
import com.example.data.SpouseType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InheritanceCalculatorTest {
    @Test
    fun husbandAndSonAndDaughterDistributesCorrectly() {
        val res = InheritanceCalculator.calculate(
            InheritanceInput(
                estateAmount = 100_000.0,
                spouseType = SpouseType.HUSBAND,
                hasMother = false,
                hasFather = false,
                sonsCount = 1,
                daughtersCount = 1
            )
        )
        val husband = res.shares.first { it.heirLabelAr == "الزوج" }
        val son = res.shares.first { it.heirLabelAr == "الابن" }
        val daughter = res.shares.first { it.heirLabelAr == "البنت" }

        assertEquals(25_000.0, husband.totalAmount, 0.01)
        assertEquals(50_000.0, son.totalAmount, 0.01)
        assertEquals(25_000.0, daughter.totalAmount, 0.01)
    }

    @Test
    fun awlNormalizesTotalToOneHundredPercent() {
        // Husband (1/2) + 2 Daughters (2/3) + Mother (1/6) = 8/6 -> Awl!
        val res = InheritanceCalculator.calculate(
            InheritanceInput(
                estateAmount = 80_000.0,
                spouseType = SpouseType.HUSBAND,
                hasMother = true,
                daughtersCount = 2
            )
        )
        assertTrue(res.appliedAwl)
        val total = res.shares.sumOf { it.totalAmount }
        assertEquals(80_000.0, total, 0.01)
    }

    @Test
    fun umariyyahCaseGivesMotherOneThirdOfRemainder() {
        // Wife (1/4) -> Remainder 3/4 -> Mother (1/3 of 3/4 = 1/4), Father (1/2)
        val res = InheritanceCalculator.calculate(
            InheritanceInput(
                estateAmount = 120_000.0,
                spouseType = SpouseType.WIFE,
                wifeCount = 1,
                hasMother = true,
                hasFather = true
            )
        )
        val wife = res.shares.first { it.heirLabelAr == "الزوجة" }
        val mother = res.shares.first { it.heirLabelAr == "الأم" }
        val father = res.shares.first { it.heirLabelAr == "الأب" }

        assertEquals(30_000.0, wife.totalAmount, 0.01)
        assertEquals(30_000.0, mother.totalAmount, 0.01)
        assertEquals(60_000.0, father.totalAmount, 0.01)
    }
}
