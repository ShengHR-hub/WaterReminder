package com.example.waterreminder.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 情境饮品推荐评分引擎 — Builder 模式 + 加权评分算法。
 * <p>
 * 根据温度、湿度、天气、时段多因子加权，对饮品库打分排序。
 * 与 MiMo AI 推荐形成"本地规则 + AI 智能"双引擎互补。
 * <p>
 * Kotlin 调用示例：
 * <pre>{@code
 * val top3 = DrinkScorer.recommend(32, 60, "晴", 14)
 * top3.forEach { println(it) }
 * // 输出：冰果茶(喜茶) (100分) — 高温适配，常规推荐
 * }</pre>
 */
public class DrinkScorer {

    /**
     * 饮品定义 — Builder 模式。
     */
    public static class Drink {
        private final String name;
        private final String category;  // "hot", "cold", "room"
        private final int baseScore;    // 0-100

        private Drink(Builder builder) {
            this.name = builder.name;
            this.category = builder.category;
            this.baseScore = builder.baseScore;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public int getBaseScore() { return baseScore; }

        /**
         * Builder 模式构建 Drink 实例。
         */
        public static class Builder {
            private final String name;
            private String category = "room";
            private int baseScore = 50;

            public Builder(String name) { this.name = name; }
            public Builder category(String category) {
                this.category = category; return this;
            }
            public Builder baseScore(int score) {
                this.baseScore = score; return this;
            }
            public Drink build() { return new Drink(this); }
        }
    }

    /**
     * 评分结果 — 实现 Comparable，按分数降序排列。
     */
    public static class ScoredDrink implements Comparable<ScoredDrink> {
        private final Drink drink;
        private final int totalScore;
        private final String reason;

        public ScoredDrink(Drink drink, int totalScore, String reason) {
            this.drink = drink;
            this.totalScore = totalScore;
            this.reason = reason;
        }

        public Drink getDrink() { return drink; }
        public int getTotalScore() { return totalScore; }
        public String getReason() { return reason; }

        @Override
        public int compareTo(ScoredDrink other) {
            return Integer.compare(other.totalScore, this.totalScore);
        }

        @Override
        public String toString() {
            return drink.getName() + "（" + totalScore + "分）— " + reason;
        }
    }

    // 饮品库
    private static final List<Drink> LIBRARY = new ArrayList<>();

    static {
        LIBRARY.add(new Drink.Builder("冰可乐").category("cold").baseScore(70).build());
        LIBRARY.add(new Drink.Builder("冰美式咖啡").category("cold").baseScore(65).build());
        LIBRARY.add(new Drink.Builder("冰果茶(喜茶)").category("cold").baseScore(75).build());
        LIBRARY.add(new Drink.Builder("鲜榨西瓜汁").category("cold").baseScore(78).build());
        LIBRARY.add(new Drink.Builder("冰镇柠檬水").category("cold").baseScore(60).build());
        LIBRARY.add(new Drink.Builder("绿豆冰沙").category("cold").baseScore(70).build());
        LIBRARY.add(new Drink.Builder("常温白开水").category("room").baseScore(50).build());
        LIBRARY.add(new Drink.Builder("常温矿泉水").category("room").baseScore(55).build());
        LIBRARY.add(new Drink.Builder("温蜂蜜柚子茶").category("hot").baseScore(65).build());
        LIBRARY.add(new Drink.Builder("热拿铁咖啡").category("hot").baseScore(62).build());
        LIBRARY.add(new Drink.Builder("热可可牛奶").category("hot").baseScore(68).build());
        LIBRARY.add(new Drink.Builder("热红茶").category("hot").baseScore(55).build());
        LIBRARY.add(new Drink.Builder("红糖姜茶").category("hot").baseScore(65).build());
    }

    /**
     * 根据环境参数返回评分排序后的推荐列表。
     *
     * @param temperature 当前温度(°C)
     * @param humidity    当前湿度(%)
     * @param weather     天气描述（如"晴"、"多云"）
     * @param hourOfDay   当前小时(0-23)
     * @return 按评分降序排列的推荐列表
     */
    public static List<ScoredDrink> recommend(
            int temperature, int humidity, String weather, int hourOfDay) {
        List<ScoredDrink> results = new ArrayList<>();

        for (Drink drink : LIBRARY) {
            int score = drink.getBaseScore();
            StringBuilder reason = new StringBuilder();

            // --- 温度因子 ---
            if (temperature >= 30 && "cold".equals(drink.getCategory())) {
                score += 25;
                appendReason(reason, "高温首选冷饮");
            } else if (temperature >= 30 && "hot".equals(drink.getCategory())) {
                score -= 15;
                appendReason(reason, "高温降分热饮");
            } else if (temperature <= 10 && "hot".equals(drink.getCategory())) {
                score += 25;
                appendReason(reason, "低温首选热饮");
            } else if (temperature <= 10 && "cold".equals(drink.getCategory())) {
                score -= 20;
                appendReason(reason, "低温不推荐冷饮");
            }

            // --- 时段因子 ---
            if (hourOfDay >= 6 && hourOfDay < 10
                    && drink.getName().contains("咖啡")) {
                score += 10;
                appendReason(reason, "晨间提神");
            }
            if (hourOfDay >= 19 && drink.getName().contains("咖啡")) {
                score -= 20;
                appendReason(reason, "晚间避免咖啡因");
            }
            if (hourOfDay >= 7 && hourOfDay < 9
                    && (drink.getName().contains("蜂蜜") || drink.getName().contains("姜"))) {
                score += 12;
                appendReason(reason, "晨起养生");
            }

            // --- 湿度因子 ---
            if (humidity < 30 && (drink.getName().contains("水")
                    || drink.getName().contains("茶")
                    || drink.getName().contains("汁"))) {
                score += 10;
                appendReason(reason, "干燥天气加强补水");
            }

            // --- 天气因子 ---
            if (weather != null && weather.contains("雨")
                    && "hot".equals(drink.getCategory())) {
                score += 8;
                appendReason(reason, "雨天暖身");
            }

            if (reason.length() == 0) {
                reason.append("常规推荐");
            }

            results.add(new ScoredDrink(drink, score, reason.toString()));
        }

        Collections.sort(results);
        return results;
    }

    /**
     * 获取评分最高的前 N 个推荐。
     */
    public static List<ScoredDrink> topN(int n, int temperature, int humidity,
                                          String weather, int hourOfDay) {
        List<ScoredDrink> all = recommend(temperature, humidity, weather, hourOfDay);
        int count = Math.min(n, all.size());
        return all.subList(0, count);
    }

    private static void appendReason(StringBuilder sb, String text) {
        if (sb.length() > 0) sb.append("，");
        sb.append(text);
    }
}
