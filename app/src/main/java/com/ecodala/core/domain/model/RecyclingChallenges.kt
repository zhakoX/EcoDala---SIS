package com.ecodala.core.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object RecyclingChallenges {
    private fun monday(date: LocalDate) = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    private fun plasticItems(entries: List<WasteSubmission>) = entries
        .filter { it.wasteType == WasteType.Plastic && it.unit == "pcs" }
        .sumOf { it.quantity }.coerceAtMost(5.0).toInt()

    fun current(entries: List<WasteSubmission>, today: LocalDate = LocalDate.now()): List<Challenge> {
        val daily = entries.filter { it.createdAt == today.toString() }
        val weekly = entries.filter { it.createdAt in monday(today).toString()..today.toString() }
        return listOf(
            challenge("plastic", "Recycle 5 plastic items", plasticItems(daily), 5, 20, ChallengeType.Daily),
            challenge("daily", "Record one recycling submission", daily.size, 1, 15, ChallengeType.Daily),
            challenge("weekly", "Record three recycling submissions", weekly.size, 3, 100, ChallengeType.Weekly)
        )
    }

    private fun challenge(id: String, title: String, count: Int, target: Int, reward: Int, type: ChallengeType): Challenge {
        val progress = count.coerceAtMost(target)
        val status = if (progress == target) ChallengeStatus.Completed else ChallengeStatus.Active
        return Challenge(id, title, "$progress / $target", progress, target, reward, status, type)
    }

    fun rewards(entries: List<WasteSubmission>): List<PointsEvent> {
        val dated = entries.filter { it.createdAt.isNotBlank() }.sortedBy { it.createdAt }
        return buildList {
            fun reward(entry: WasteSubmission, id: String, points: Int) {
                add(PointsEvent("$id-${entry.id}", entry.userId, PointsSource.ChallengeReward,
                    id, points, entry.createdAt.take(7), entry.createdAt))
            }
            for ((_, day) in dated.groupBy { it.createdAt }) {
                reward(day.first(), "daily", 15)
                var plastic = 0.0
                for (entry in day.filter { it.wasteType == WasteType.Plastic && it.unit == "pcs" }) {
                    plastic += entry.quantity
                    if (plastic >= 5) {
                        reward(entry, "plastic", 20)
                        break
                    }
                }
            }
            for ((_, week) in dated.groupBy { monday(LocalDate.parse(it.createdAt)) }) {
                week.getOrNull(2)?.let { reward(it, "weekly", 100) }
            }
        }
    }
}
