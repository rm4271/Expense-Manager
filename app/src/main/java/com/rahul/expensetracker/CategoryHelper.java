package com.rahul.expensetracker;

import android.content.Context;
import androidx.core.content.ContextCompat;

/**
 * Maps category strings to their corresponding drawable icons and colors.
 * Centralizes all category visual metadata.
 */
public class CategoryHelper {

    public static int getIconRes(String category) {
        if (category == null) return R.drawable.ic_other;
        switch (category.toLowerCase()) {
            case "food & drinks":
            case "food":
                return R.drawable.ic_food;
            case "transport":
                return R.drawable.ic_transport;
            case "shopping":
                return R.drawable.ic_shopping;
            case "bills & utilities":
            case "bills":
                return R.drawable.ic_bills;
            case "entertainment":
                return R.drawable.ic_entertainment;
            case "health":
                return R.drawable.ic_health;
            case "education":
                return R.drawable.ic_education;
            case "auto-read sms":
            case "auto sms":
                return R.drawable.ic_sms;
            default:
                return R.drawable.ic_other;
        }
    }

    public static int getBgColor(Context context, String category, boolean isDark) {
        if (category == null) return ContextCompat.getColor(context, isDark ? R.color.category_other_dark : R.color.category_other);
        switch (category.toLowerCase()) {
            case "food & drinks":
            case "food":
                return ContextCompat.getColor(context, isDark ? R.color.category_food_dark : R.color.category_food);
            case "transport":
                return ContextCompat.getColor(context, isDark ? R.color.category_transport_dark : R.color.category_transport);
            case "shopping":
                return ContextCompat.getColor(context, isDark ? R.color.category_shopping_dark : R.color.category_shopping);
            case "bills & utilities":
            case "bills":
                return ContextCompat.getColor(context, isDark ? R.color.category_bills_dark : R.color.category_bills);
            case "entertainment":
                return ContextCompat.getColor(context, isDark ? R.color.category_entertainment_dark : R.color.category_entertainment);
            case "health":
                return ContextCompat.getColor(context, isDark ? R.color.category_health_dark : R.color.category_health);
            case "education":
                return ContextCompat.getColor(context, isDark ? R.color.category_education_dark : R.color.category_education);
            default:
                return ContextCompat.getColor(context, isDark ? R.color.category_other_dark : R.color.category_other);
        }
    }

    public static int getIconColor(Context context, String category) {
        if (category == null) return ContextCompat.getColor(context, R.color.category_other_icon);
        switch (category.toLowerCase()) {
            case "food & drinks":
            case "food":
                return ContextCompat.getColor(context, R.color.category_food_icon);
            case "transport":
                return ContextCompat.getColor(context, R.color.category_transport_icon);
            case "shopping":
                return ContextCompat.getColor(context, R.color.category_shopping_icon);
            case "bills & utilities":
            case "bills":
                return ContextCompat.getColor(context, R.color.category_bills_icon);
            case "entertainment":
                return ContextCompat.getColor(context, R.color.category_entertainment_icon);
            case "health":
                return ContextCompat.getColor(context, R.color.category_health_icon);
            case "education":
                return ContextCompat.getColor(context, R.color.category_education_icon);
            default:
                return ContextCompat.getColor(context, R.color.category_other_icon);
        }
    }

    public static int getChartColor(Context context, int index) {
        int[] chartColors = {
                ContextCompat.getColor(context, R.color.chart_1),
                ContextCompat.getColor(context, R.color.chart_2),
                ContextCompat.getColor(context, R.color.chart_3),
                ContextCompat.getColor(context, R.color.chart_4),
                ContextCompat.getColor(context, R.color.chart_5),
                ContextCompat.getColor(context, R.color.chart_6),
                ContextCompat.getColor(context, R.color.chart_7),
                ContextCompat.getColor(context, R.color.chart_8)
        };
        return chartColors[index % chartColors.length];
    }
}
