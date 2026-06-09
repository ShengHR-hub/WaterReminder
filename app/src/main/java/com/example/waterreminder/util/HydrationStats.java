package com.example.waterreminder.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 饮水统计引擎 — Java OOP 设计演示（课程目标1/2）。
 * <p>
 * 提供周均、最佳/最差日、达标率、连续达标天数等统计指标计算。
 * Kotlin 调用示例：
 * <pre>{@code
 * val records = listOf(
 *     HydrationStats.DailyRecord("06-01", 2100),
 *     HydrationStats.DailyRecord("06-02", 1800)
 * )
 * val result = HydrationStats.analyze(records, 2000)
 * println("周均: ${result.weeklyAvg}ml, 达标率: ${result.completionRate}%")
 * }</pre>
 */
public class HydrationStats {

    /**
     * 单日饮水数据。
     */
    public static class DailyRecord {
        private final String date;
        private final int totalMl;

        public DailyRecord(String date, int totalMl) {
            this.date = date;
            this.totalMl = totalMl;
        }

        public String getDate() { return date; }
        public int getTotalMl() { return totalMl; }
    }

    /**
     * 统计结果。
     */
    public static class StatsResult {
        private final double weeklyAvg;
        private final int bestDay;
        private final int worstDay;
        private final int streak;
        private final double completionRate;
        private final int totalWeekly;

        public StatsResult(double weeklyAvg, int bestDay, int worstDay,
                           int streak, double completionRate, int totalWeekly) {
            this.weeklyAvg = weeklyAvg;
            this.bestDay = bestDay;
            this.worstDay = worstDay;
            this.streak = streak;
            this.completionRate = completionRate;
            this.totalWeekly = totalWeekly;
        }

        public double getWeeklyAvg() { return weeklyAvg; }
        public int getBestDay() { return bestDay; }
        public int getWorstDay() { return worstDay; }
        public int getStreak() { return streak; }
        public double getCompletionRate() { return completionRate; }
        public int getTotalWeekly() { return totalWeekly; }
    }

    /**
     * 分析一周饮水数据，返回统计结果。
     *
     * @param records   近7天每日饮水记录
     * @param dailyGoal 每日饮水目标(ml)
     * @return 统计结果，空数据时返回全零
     */
    public static StatsResult analyze(List<DailyRecord> records, int dailyGoal) {
        if (records == null || records.isEmpty() || dailyGoal <= 0) {
            return new StatsResult(0.0, 0, 0, 0, 0.0, 0);
        }

        int total = 0;
        int best = Integer.MIN_VALUE;
        int worst = Integer.MAX_VALUE;
        int completedDays = 0;

        for (DailyRecord r : records) {
            int ml = r.getTotalMl();
            total += ml;
            if (ml > best) best = ml;
            if (ml < worst) worst = ml;
            if (ml >= dailyGoal) completedDays++;
        }

        int n = records.size();
        double avg = (double) total / n;
        double rate = completedDays * 100.0 / n;

        // 计算连续达标天数（从最近一天往前数）
        int streak = 0;
        for (int i = records.size() - 1; i >= 0; i--) {
            if (records.get(i).getTotalMl() >= dailyGoal) {
                streak++;
            } else {
                break;
            }
        }

        return new StatsResult(
                Math.round(avg * 10.0) / 10.0,   // 一位小数
                best == Integer.MIN_VALUE ? 0 : best,
                worst == Integer.MAX_VALUE ? 0 : worst,
                streak,
                Math.round(rate * 10.0) / 10.0,  // 一位小数
                total
        );
    }

    /**
     * 将 Kotlin DailySummary 列表转换为 Java DailyRecord 列表。
     * 这是 Kotlin-Java 互操作的桥梁方法。
     */
    public static List<DailyRecord> fromKotlinSummaries(List<?> kotlinSummaries) {
        List<DailyRecord> records = new ArrayList<>();
        for (Object obj : kotlinSummaries) {
            try {
                // Reflectively read "date" and "total" fields
                String date = (String) obj.getClass().getDeclaredField("date").get(obj);
                int total = (int) obj.getClass().getDeclaredField("total").get(obj);
                records.add(new DailyRecord(date, total));
            } catch (Exception ignored) {
                // Skip malformed records
            }
        }
        return records;
    }
}
