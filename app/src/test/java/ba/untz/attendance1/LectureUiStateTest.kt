package ba.untz.attendance1

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class LectureUiStateTest {
    private val base = LectureUiState(lecture = sampleLectures.last(), checkIns = sampleCheckIns)
    @Test
    fun middle_hasSixCheckIns() {
        val state = base.copy(openWindow = Window.MIDDLE)
        assertEquals(6, state.inWindow.size)
    }
// ... vaši testovi ...
private val testLecture = sampleLectures[0]

    @Test
    fun `inWindow vraca sve prijave kad nijedan prozor nije otvoren`() {
        // Arrange
        val state = LectureUiState(
            lecture = testLecture,
            openWindow = null,
            checkIns = sampleCheckIns
        )

        // Act
        val result = state.inWindow

        // Assert
        assertEquals(sampleCheckIns.size, result.size)
    }

    @Test
    fun `inWindow filtrira prijave samo za otvoreni prozor`() {
        // Arrange
        val state = LectureUiState(
            lecture = testLecture,
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns
        )

        // Act
        val result = state.inWindow

        // Assert
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.window == Window.MIDDLE })
    }

    @Test
    fun `shown filtrira po imenu bez obzira na velika i mala slova`() {
        // Arrange
        val state = LectureUiState(
            lecture = testLecture,
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns,
            query = "AMI",
            onlyLate = false
        )

        // Act
        val result = state.shown

        // Assert
        assertEquals(2, result.size) // Amina i Amir u middle prozoru
    }

    @Test
    fun `shown kombinuje pretragu po imenu i onlyLate filter`() {
        // Arrange
        val state = LectureUiState(
            lecture = testLecture,
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns,
            query = "ami",
            onlyLate = true
        )

        // Act
        val result = state.shown

        // Assert
        assertTrue(result.all {
            it.student.name.contains("ami", ignoreCase = true) && it.status is CheckInStatus.Late
        })
    }
}