// Modified for TrafficDex on 2026-12-30. See NOTICE.md.
package org.opentrafficmap.citstogo.cam

import org.opentrafficmap.citstogo.protocol.ItsPacket
import org.opentrafficmap.citstogo.protocol.uper.UperBitReader
import org.opentrafficmap.citstogo.protocol.uper.UperDecodeException
import org.opentrafficmap.citstogo.protocol.ItsPacketType

enum class CamHighFrequencyContainer {
    BasicVehicle,
    RoadSideUnit,

    /** Behind a BasicContainer extension or an extension of the HighFrequencyContainer CHOICE. */
    Unknown,
}

/** A received CAM in transmitted units. Heading and speed are `null` when unavailable or not decoded. */
data class ReceivedCam(
    val stationId: Long,
    val generationDeltaTime: Int,
    val stationType: Int,
    val latitude: Int,
    val longitude: Int,
    val highFrequencyContainer: CamHighFrequencyContainer,
    val heading: Int?,
    val speedCms: Int?,
    /**
     * Whether the vehicle pulls a trailer, from its VehicleLengthConfidenceIndication. `null` when the CAM leaves it
     * unknown or unavailable, and without a decoded BasicVehicleContainerHighFrequency.
     */
    val trailer: Boolean?,
    val lengthDm: Int?, val widthDm: Int?, val speedConfidence: Int?,
)

object CamDecoder {

    private const val LATITUDE_UNAVAILABLE = 900_000_001
    private const val LONGITUDE_UNAVAILABLE = 1_800_000_001
    private const val HEADING_UNAVAILABLE = 3_601
    private const val SPEED_UNAVAILABLE = 16_383
    private const val NO_TRAILER_PRESENT = 0
    private const val TRAILER_PRESENT_WITH_KNOWN_LENGTH = 1
    private const val TRAILER_PRESENT_WITH_UNKNOWN_LENGTH = 2

    /**
     * Decodes a protocolVersion 2 CAM through vehicle width. Returns `null` for other messages and
     * versions, incomplete fields and CAMs without a position.
     */
    fun decode(packet: ItsPacket): ReceivedCam? {
        if (packet.protocolVersion != 2 || packet.messageId != ItsPacketType.CAM.messageId) return null
        val reader = UperBitReader(packet.payload, packet.bodyOffset)
        return try {
            reader.cam(packet.stationId)
        } catch (_: UperDecodeException) {
            null
        }
    }

    private fun UperBitReader.cam(stationId: Long): ReceivedCam? {
        val generationDeltaTime = constrained(0, 65_535).toInt()
        // CamParameters: extension bit, lowFrequencyContainer and specialVehicleContainer presence. All of them
        // only concern data behind the containers read here.
        skipBits(3)
        val basicContainerExtended = bit()
        val stationType = constrained(0, 255).toInt()
        val (latitude, longitude) = referencePosition()
        if (latitude == LATITUDE_UNAVAILABLE || longitude == LONGITUDE_UNAVAILABLE) return null
        // BasicContainer extension additions would precede the high frequency container.
        val container = if (basicContainerExtended) CamHighFrequencyContainer.Unknown else highFrequencyContainer()
        val vehicle = if (container == CamHighFrequencyContainer.BasicVehicle) vehicleHighFrequency() else null
        return ReceivedCam(
            stationId = stationId,
            generationDeltaTime = generationDeltaTime,
            stationType = stationType,
            latitude = latitude,
            longitude = longitude,
            highFrequencyContainer = container,
            heading = vehicle?.heading,
            speedCms = vehicle?.speedCms,
            trailer = vehicle?.trailer,
            lengthDm = vehicle?.length, widthDm = vehicle?.width, speedConfidence = vehicle?.confidence,
        )
    }

    private fun UperBitReader.referencePosition(): Pair<Int, Int> {
        val latitude = inRange(-900_000_000, 900_000_001).toInt()
        val longitude = inRange(-1_800_000_000, 1_800_000_001).toInt()
        constrained(0, 4_095) // semiMajorConfidence
        constrained(0, 4_095) // semiMinorConfidence
        constrained(0, 3_601) // semiMajorOrientation
        constrained(-100_000, 800_001) // altitudeValue
        constrained(0, 15) // altitudeConfidence
        return latitude to longitude
    }

    private fun UperBitReader.highFrequencyContainer(): CamHighFrequencyContainer {
        if (bit()) return CamHighFrequencyContainer.Unknown
        return if (bit()) CamHighFrequencyContainer.RoadSideUnit else CamHighFrequencyContainer.BasicVehicle
    }

    private class VehicleHighFrequency(val heading: Int?, val speedCms: Int?, val trailer: Boolean?, val length: Int?, val width: Int?, val confidence: Int)

    private fun UperBitReader.vehicleHighFrequency(): VehicleHighFrequency {
        skipBits(7) // Presence of the optional BasicVehicleContainerHighFrequency fields.
        val heading = inRange(0, 3_601).toInt()
        constrained(1, 127) // headingConfidence
        val speed = constrained(0, 16_383).toInt()
        val confidence = inRange(1, 127).toInt()
        constrained(0, 2) // driveDirection
        val length = inRange(1, 1_023).toInt().takeIf { it < 1022 }
        // VehicleLengthConfidenceIndication: trailerPresenceIsUnknown (3), unavailable (4) and values out of range
        // leave the trailer open.
        val trailer = when (constrained(0, 4).toInt()) {
            NO_TRAILER_PRESENT -> false
            TRAILER_PRESENT_WITH_KNOWN_LENGTH, TRAILER_PRESENT_WITH_UNKNOWN_LENGTH -> true
            else -> null
        }
        return VehicleHighFrequency(
            heading = heading.takeUnless { it == HEADING_UNAVAILABLE },
            speedCms = speed.takeUnless { it == SPEED_UNAVAILABLE },
            trailer = trailer, length = length, confidence = confidence,
            width = inRange(1, 62).toInt().takeIf { it < 61 },
        )
    }
}
