package io.github.trafficdex.app

import org.junit.Assert.*
import org.junit.Test
import org.opentrafficmap.citstogo.cam.CamDecoder
import org.opentrafficmap.citstogo.protocol.ItsPacket
import org.opentrafficmap.citstogo.protocol.uper.UperBitWriter

class CollectionTest {
    private val car = Profile(5, 42, 18)
    private val seen = mutableListOf<Profile>()
    private val records = mutableListOf<Pair<Long, Int>>()
    private val collector =
        Collector(
            {
                seen.add(it)
                seen.size.toLong()
            },
            { id, speed -> records.add(id to speed) },
        )

    @Test
    fun packetBurstsDoNotMultiplyEncounters() {
        repeat(100) { collector.observe("a", car, it * 100L) }
        collector.observe("b", car, 9900)
        collector.observe("a", car, 39899)
        assertEquals(listOf(car, car), seen)
        collector.observe("a", car, 69899)
        assertEquals(3, seen.size)
        collector.clear()
        collector.observe("a", car, 69900)
        assertEquals(4, seen.size)
    }

    @Test
    fun intersectionAndVehicleAreSeparate() {
        val signal = Profile(15)
        collector.observe("a", car, 0)
        collector.observe("a", signal, 0)
        collector.observe("a", signal, 1)
        collector.expire(30001)
        collector.observe("a", signal, 30002)
        assertEquals(listOf(car, signal, signal), seen)
    }

    @Test
    fun duplicateGenerationAndSlowerReadingsDoNotSetRecords() {
        repeat(5) { collector.observe("a", car, it * 100L, 65535, 1000, 1) }
        assertTrue(records.isEmpty())
        collector.observe("a", car, 500, 0, 1050, 1)
        collector.observe("a", car, 600, 1, 1100, 1)
        collector.observe("a", car, 700, 2, 900, 1)
        assertEquals(listOf(1L to 1050), records)
    }

    @Test
    fun invalidReadingsBreakSampleWindow() {
        for ((speed, confidence) in
            listOf(16382 to 1, 16383 to 1, 900 to 126, 900 to 127, null to 1, 900 to null)) {
            val peak = Peak()
            peak.feed(0, 900, 1)
            peak.feed(100, 900, 1)
            assertNull(peak.feed(200, speed, confidence))
            assertNull(peak.feed(300, 900, 1))
        }
    }

    @Test
    fun rejectStaleAndInconsistentSpeeds() {
        val peak = Peak()
        peak.feed(0, 900, 1)
        peak.feed(100, 900, 1)
        assertNull(peak.feed(2501, 900, 1))
        assertNull(peak.feed(2510, 4000, 1))
    }

    @Test
    fun confirmingIsOptionalAndReversible() {
        val find = Find(1, car)
        assertNull(find.model)
        assertEquals(find, find.confirm("VW ID.3").confirm(null))
        assertTrue(Profile(6, 42, 18).models.isEmpty())
        assertTrue(Profile(5).models.isEmpty())
        assertThrows(IllegalArgumentException::class.java) { find.confirm("other") }
    }

    @Test
    fun demoDistinguishesRailAndBusAndKeepsGroupCounts() {
        val demo = Summary(Demo.items)
        assertEquals(2, demo.groups[car to null]?.size)
        assertEquals(2 to 2, demo.progress[2])
        assertEquals(1389, demo.rankings.first().peak)
        assertEquals(5, demo.rankings.size)
    }

    @Test
    fun camBitLayoutIncludesDimensionsAndSpeedConfidence() {
        val bytes =
            UperBitWriter()
                .apply {
                    bits(0, 20)
                    bits(5, 8)
                    bits(0, 31)
                    bits(0, 32)
                    bits(0, 60)
                    bits(0, 9)
                    bits(0, 12)
                    bits(0, 7)
                    bits(1234, 14)
                    bits(0, 7)
                    bits(0, 2)
                    bits(41, 10)
                    bits(0, 3)
                    bits(17, 6)
                }
                .toByteArray()
        val p = ItsPacket(2001, 2, 2, 1L, 0, bytes, null, null)
        val cam = requireNotNull(CamDecoder.decode(p))
        assertEquals(car, Profile(cam.stationType, cam.lengthDm, cam.widthDm))
        assertEquals(1234, cam.speedCms)
        assertEquals(1, cam.speedConfidence)
        assertNull(CamDecoder.decode(p.copy(payload = bytes.copyOf(8))))
    }
}
