package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.Tour
import id.my.sageri.dzikrtally.domain.TourStep
import org.junit.Assert.assertEquals
import org.junit.Test

class TourTest {
    @Test
    fun `tur berjalan sampai selesai dengan gerakan yang benar`() {
        val steps = generateSequence(Tour()) {
            when (it.step) {
                TourStep.COUNT -> it.tap().countShown()
                TourStep.BUTTONS -> it.tap()
                TourStep.DIM -> it.wake()
                TourStep.LIST -> it.listShown()
                TourStep.DONE -> null
            }
        }.map { it.step }.toList()
        assertEquals(TourStep.entries, steps)
    }

    @Test
    fun `ketukan cepat di langkah pertama hanya dihitung sekali`() =
        assertEquals(Tour(TourStep.COUNT, count = 1), Tour().tap().tap().tap())

    @Test
    fun `gerakan yang salah tidak memajukan tur`() {
        val start = Tour()
        assertEquals(start, start.countShown().wake().listShown())
        val buttons = Tour(TourStep.BUTTONS, 1)
        assertEquals(buttons, buttons.countShown().wake().listShown())
        val dim = Tour(TourStep.DIM, 1)
        assertEquals(dim, dim.tap().countShown().listShown())
        val list = Tour(TourStep.LIST, 1)
        assertEquals(list, list.tap().countShown().wake())
        val done = Tour(TourStep.DONE, 1)
        assertEquals(done, done.tap().countShown().wake().listShown())
    }
}
