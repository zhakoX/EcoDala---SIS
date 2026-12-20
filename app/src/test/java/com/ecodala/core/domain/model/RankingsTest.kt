package com.ecodala.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class RankingsTest {
    private val rows = listOf(
        Participant("b", 100, Faculty.BS),
        Participant("a", 100, Faculty.SITE),
        Participant("c", 50, Faculty.BS),
        Participant("d", 30, null)
    )

    @Test fun equalScoresHaveStableRanksWhenAccountsChange() {
        val first = Rankings.calculate(rows, "b")
        val second = Rankings.calculate(rows.reversed(), "a")
        assertEquals(listOf("a", "b", "c", "d"), first.students.map { it.userId })
        assertEquals(2, first.me?.rank)
        assertEquals(1, second.me?.rank)
        assertEquals(1, second.students.count { it.isCurrentUser })
        assertFalse(Rankings.calculate(rows, "absent").students.any { it.isCurrentUser })
    }

    @Test fun membershipMovesWithoutDuplicatingPoints() {
        val table = Rankings.calculate(rows, "b")
        assertEquals(150L, table.faculties.first().points)
        assertEquals(2, table.faculties.first().members)
        assertTrue(table.faculties.first().isCurrentFaculty)
        val changed = Rankings.calculate(rows.map {
            if (it.uid == "b") it.copy(faculty = Faculty.SITE) else it
        }, "b")
        assertEquals("SITE", changed.faculties.first().name)
        assertEquals(250L, changed.faculties.sumOf { it.points })
        assertEquals(3, changed.faculties.sumOf { it.members })
        assertEquals(4, changed.students.size)
    }

    @Test fun aggregateDoesNotOverflowInt() {
        val table = Rankings.calculate(rows.map { it.copy(points = Int.MAX_VALUE) }, "c")
        assertEquals(2L * Int.MAX_VALUE, table.faculties.first().points)
    }
}
