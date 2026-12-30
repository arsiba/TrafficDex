package io.github.trafficdex.app

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32
import org.junit.Assert.*
import org.junit.Test
import org.opentrafficmap.citstogo.protocol.Cobs
import org.opentrafficmap.citstogo.protocol.SerialPacketReader

class TransportTest {
    private val payload = byteArrayOf(1, 0, 2, 0, 3)
    private val received = mutableListOf<ByteArray>()
    private val errors = mutableListOf<String>()
    private val reader = SerialPacketReader({ received.add(it.payload) }, {}, { errors.add(it) })

    private fun capture(damaged: Boolean = false): ByteArray {
        val b = ByteBuffer.allocate(32 + payload.size + 4).order(ByteOrder.LITTLE_ENDIAN)
        b.put("CTG1".toByteArray()).put(1).put(1).putShort(32)
        b.position(24)
        b.putShort(payload.size.toShort()).putShort(payload.size.toShort())
        b.position(32)
        b.put(payload)
        val crc = CRC32().apply { update(b.array(), 0, b.position()) }
        b.putInt(crc.value.toInt())
        if (damaged) b.put(32, 42)
        return Cobs.encode(b.array()) + byteArrayOf(0)
    }

    @Test
    fun splitPacketsAndBadCrcRecoverAtDelimiter() {
        val stream = capture(true) + capture() + capture()
        for (byte in stream) reader.accept(byteArrayOf(byte), 1)
        assertEquals(1, errors.size)
        assertEquals(2, received.size)
        received.forEach { assertArrayEquals(payload, it) }
    }

    @Test
    fun oversizedRecordDoesNotPoisonNextPacket() {
        val stream = ByteArray(9000) { 1 } + byteArrayOf(0) + capture()
        reader.accept(stream, stream.size)
        assertEquals(1, errors.size)
        assertArrayEquals(payload, received.single())
    }
}
