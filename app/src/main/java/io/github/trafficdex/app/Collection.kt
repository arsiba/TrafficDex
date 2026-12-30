package io.github.trafficdex.app

import org.opentrafficmap.citstogo.cam.*
import org.opentrafficmap.citstogo.intersection.MapSpatDecoder
import org.opentrafficmap.citstogo.protocol.*

data class Profile(val type: Int, val length: Int? = null, val width: Int? = null) {
    val models: List<String>
        get() =
            if (type != 5) emptyList()
            else
                when (length to width) {
                    42 to 18 -> listOf("VW Golf 8", "VW ID.3", "Cupra Born")
                    45 to 18 -> listOf("VW ID.4", "VW ID.5")
                    46 to 18 -> listOf("VW Golf 8 Variant")
                    47 to 19 -> listOf("VW ID. Buzz")
                    49 to 18 -> listOf("VW ID.7")
                    49 to 19,
                    51 to 19 -> listOf("VW T7 Multivan")
                    else -> emptyList()
                }
}

data class Find(
    val id: Long,
    val profile: Profile,
    val peak: Int? = null,
    val model: String? = null,
) {
    fun confirm(name: String?): Find {
        require(name == null || name in profile.models)
        return copy(model = name)
    }
}

class Peak {
    private val samples = ArrayDeque<Pair<Long, Int>>()

    fun feed(time: Long, speed: Int?, confidence: Int?): Int? {
        if (speed == null || speed !in 0..16381 || confidence == null || confidence !in 1..125) {
            samples.clear()
            return null
        }
        samples.add(time to speed)
        if (samples.size > 3) samples.removeFirst()
        if (samples.size < 3 || time - samples.first().first > 2500) return null
        val speeds = samples.map { it.second }.sorted()
        if ((speeds.last() - speeds.first()) * 0.036 > 8) return null
        return speeds[1]
    }
}

// Temporary radio tokens never cross the storage boundary.
class Collector(private val add: (Profile) -> Long, private val record: (Long, Int) -> Unit) {
    private class Contact(
        val row: Long,
        var last: Long,
        val peak: Peak = Peak(),
        var best: Int = -1,
        var generation: Int? = null,
    )

    private val active = mutableMapOf<String, Contact>()

    fun expire(now: Long) {
        active.entries.removeAll { now - it.value.last >= 30_000 }
    }

    fun clear() = active.clear()

    fun observe(
        key: String,
        profile: Profile,
        now: Long,
        generation: Int? = null,
        speed: Int? = null,
        confidence: Int? = null,
    ) {
        val token = "${profile.type}/$key"
        if (active.size >= 1024) expire(now)
        if (active.size >= 1024 && token !in active) return
        val old = active[token]
        val entry =
            if (old == null || now - old.last >= 30_000) {
                Contact(add(profile), now).also { active[token] = it }
            } else old
        entry.last = now
        if (generation == null || generation == entry.generation) return
        entry.generation = generation
        val next = entry.peak.feed(now, speed, confidence) ?: return
        if (next > entry.best) {
            entry.best = next
            record(entry.row, next)
        }
    }

    fun receive(frame: ByteArray, now: Long) {
        val p = ItsFrameExtractor.extract(frame) ?: return
        when (p.messageId) {
            ItsPacketType.CAM.messageId -> {
                val cam = CamDecoder.decode(p) ?: return
                if (
                    cam.highFrequencyContainer != CamHighFrequencyContainer.BasicVehicle ||
                        cam.stationType !in 3..11
                )
                    return
                val profile = Profile(cam.stationType, cam.lengthDm, cam.widthDm)
                observe(
                    cam.stationId.toString(),
                    profile,
                    now,
                    cam.generationDeltaTime,
                    cam.speedCms,
                    cam.speedConfidence,
                )
            }
            ItsPacketType.MAPEM.messageId ->
                MapSpatDecoder.decodeMap(p, now).forEach {
                    observe(it.key.toString(), Profile(15), now)
                }
            ItsPacketType.SPATEM.messageId ->
                MapSpatDecoder.decodeSpat(p, now).forEach {
                    observe(it.key.toString(), Profile(15), now)
                }
        }
    }
}

object Demo {
    val items =
        listOf(
                Profile(5, 42, 18),
                Profile(15),
                Profile(6, 120, 25),
                Profile(5, 42, 18),
                Profile(5, 47, 19),
                Profile(11, 270, 24),
                Profile(15),
            )
            .mapIndexed { i, p ->
                Find(i.toLong() + 1, p, listOf(1167, null, 861, 1389, 806, 583, null)[i])
            }
}

data class Summary(val finds: List<Find>) {
    val groups = finds.groupBy { it.profile to it.model }
    val profiles = finds.map { it.profile }.toSet().size
    val rankings = finds.filter { it.peak != null }.sortedByDescending { it.peak }.take(10)
    val progress =
        listOf(
            finds.size to 1,
            finds.count { it.profile.type == 15 } to 2,
            finds.map { it.profile.type }.filter { it == 6 || it == 11 }.distinct().size to 2,
            finds.mapNotNull { it.model }.distinct().size to 3,
            (finds.groupingBy { it.profile }.eachCount().values.maxOrNull() ?: 0) to 2,
        )
}
