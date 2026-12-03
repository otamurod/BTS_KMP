package uz.otamurod.bts.orders.ui.utils

import kotlin.math.PI
import kotlin.math.cos
import uz.otamurod.bts.core.domain.model.Coordinates

/** Matches location fixes to a driving route and keeps forward progress through crossings. */
internal class RouteProgress(private val points: List<Coordinates>) {
    private val distances = points.zipWithNext { start, end ->
        start.distanceTo(end)
    }.runningFold(0.0, Double::plus)

    private var position = Position(
        segment = 0,
        fraction = 0.0,
        point = points.first(),
    )

    /**
     * Projects [fix] forward along the route using [movementMeters] since the previous fix.
     * Stops at [nextStop] while it is pending and returns false if the fix is off route.
     */
    fun advance(
        fix: Coordinates,
        movementMeters: Double,
        nextStop: Coordinates?,
    ): Boolean {
        val start = distanceAt(position)
        val stop = nextStop?.let {
            nearest(it, start, distances.last())?.let(::distanceAt)
        } ?: distances.last()

        // Keep the match local so an intersection can't jump ahead to a later part of the route.
        val end = minOf(
            stop,
            start + maxOf(MIN_LOOKAHEAD_METERS, movementMeters * 3),
        ).coerceAtLeast(start)

        val match = nearest(fix, start, end) ?: return false

        if (match.point.distanceTo(fix) > OFF_ROUTE_METERS) {
            return false
        }

        position = match

        return true
    }

    fun completed(): List<Coordinates> = points.take(position.segment + 1).let { prefix ->
        if (position.fraction > 0) {
            prefix + position.point
        } else {
            prefix
        }
    }

    fun remaining(): List<Coordinates> =
        if (position.fraction == 1.0) {
            points.drop(position.segment + 1)
        } else {
            listOf(position.point) + points.drop(position.segment + 1)
        }

    /**
     * Finds the closest point on the part of the route between [startMeters] and [endMeters].
     */
    private fun nearest(
        fix: Coordinates,
        startMeters: Double,
        endMeters: Double,
    ): Position? {
        var best: Position? = null
        var bestDistance = Double.POSITIVE_INFINITY
        /*
         * Scale longitude by latitude before projecting the fix onto a segment.
         */
        val longitudeScale = cos(fix.latitude * PI / 180.0)

        for (index in 0 until points.lastIndex) {
            val segmentStart = distances[index]
            val segmentEnd = distances[index + 1]

            if (segmentEnd < startMeters) {
                continue
            }

            if (segmentStart > endMeters) {
                break
            }

            val segmentLength = segmentEnd - segmentStart
            if (segmentLength == 0.0) {
                continue
            }

            val from = points[index]
            val to = points[index + 1]
            val longitude = longitudeDelta(from.longitude, to.longitude)
            val x = longitude * longitudeScale
            val y = to.latitude - from.latitude
            val fixX = longitudeDelta(from.longitude, fix.longitude) * longitudeScale
            val fixY = fix.latitude - from.latitude
            val squaredLength = x * x + y * y

            if (squaredLength == 0.0) {
                continue
            }

            /*
             * Clip each segment to the allowed distance window before comparing matches.
             */
            val minimum = ((startMeters - segmentStart) / segmentLength).coerceIn(0.0, 1.0)
            val maximum = ((endMeters - segmentStart) / segmentLength).coerceIn(minimum, 1.0)
            val fraction = ((fixX * x + fixY * y) / squaredLength).coerceIn(minimum, maximum)

            val point = when (fraction) {
                0.0 -> from
                1.0 -> to
                else -> Coordinates(
                    latitude = from.latitude + y * fraction,
                    longitude = longitudeDelta(0.0, from.longitude + longitude * fraction),
                )
            }

            val distance = point.distanceTo(fix)

            if (distance < bestDistance) {
                best = Position(index, fraction, point)
                bestDistance = distance
            }
        }

        return best
    }

    private fun distanceAt(position: Position): Double = distances[position.segment] +
        (distances[position.segment + 1] - distances[position.segment]) * position.fraction

    private fun longitudeDelta(from: Double, to: Double): Double = (to - from + 540) % 360 - 180

    private data class Position(
        val segment: Int,
        val fraction: Double,
        val point: Coordinates,
    )

    private companion object {
        const val OFF_ROUTE_METERS = 30.0
        const val MIN_LOOKAHEAD_METERS = 80.0
    }
}
