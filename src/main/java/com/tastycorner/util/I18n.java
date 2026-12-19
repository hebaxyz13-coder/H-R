package com.tastycorner.util;

import com.tastycorner.model.MenuItem;
import com.tastycorner.model.OrderType;
import com.tastycorner.model.PaymentMethod;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Lightweight bilingual localization & RTL/LTR direction manager (English / Arabic).
 */
public final class I18n {
    public enum Language { EN, AR }

    private static Language current = Language.EN;

    private static final Map<String, String> CATEGORY_AR = new HashMap<>();
    private static final Map<String, String> INGREDIENT_AR = new HashMap<>();
    private static final Map<String, String> ITEM_NAME_AR = new HashMap<>();
    private static final Map<String, String> ITEM_DESC_AR = new HashMap<>();
    private static final Map<String, String> DIET_TAG_AR = new HashMap<>();

    static {
        CATEGORY_AR.put("All", "الكل");
        CATEGORY_AR.put("Burgers", "برغر");
        CATEGORY_AR.put("Pizza", "بيتزا");
        CATEGORY_AR.put("Healthy Bowls", "أطباق صحية");
        CATEGORY_AR.put("Pasta", "باستا");
        CATEGORY_AR.put("Drinks", "مشروبات");
        CATEGORY_AR.put("Desserts", "حلويات");

        INGREDIENT_AR.put("Cheddar Cheese", "جبن شيدر");
        INGREDIENT_AR.put("Lettuce", "خس");
        INGREDIENT_AR.put("Tomato", "طماطم");
        INGREDIENT_AR.put("Pickles", "مخلل");
        INGREDIENT_AR.put("House Sauce", "صوص خاص");
        INGREDIENT_AR.put("Coleslaw", "سلطة كول سلو");
        INGREDIENT_AR.put("Cheese Slice", "شريحة جبن");
        INGREDIENT_AR.put("Spicy Mayo", "مايونيز حار");
        INGREDIENT_AR.put("Mozzarella", "جبن موزاريلا");
        INGREDIENT_AR.put("Tomato Sauce", "صلصة طماطم");
        INGREDIENT_AR.put("Fresh Basil", "ريحان طازج");
        INGREDIENT_AR.put("Olive Oil", "زيت زيتون");
        INGREDIENT_AR.put("Avocado", "أفوكادو");
        INGREDIENT_AR.put("Edamame", "إدامامي");
        INGREDIENT_AR.put("Cherry Tomatoes", "طماطم كرزية");
        INGREDIENT_AR.put("Cucumber", "خيار");
        INGREDIENT_AR.put("Lemon Dressing", "تتبيلة ليمون");
        INGREDIENT_AR.put("Parmesan Cheese", "جبن بارميزان");
        INGREDIENT_AR.put("Grilled Chicken", "دجاج مشوي");
        INGREDIENT_AR.put("Black Pepper", "فلفل أسود");
        INGREDIENT_AR.put("Parsley", "بقدونس");
        INGREDIENT_AR.put("Ice Cubes", "مكعبات ثلج");
        INGREDIENT_AR.put("Orange Slice", "شريحة برتقال");
        INGREDIENT_AR.put("Lemon Slice", "شريحة ليمون");
        INGREDIENT_AR.put("Fresh Mint", "نعناع طازج");
        INGREDIENT_AR.put("Strawberries", "فراولة");
        INGREDIENT_AR.put("Blueberries", "توت أزرق");
        INGREDIENT_AR.put("Raspberries", "توت أحمر");
        INGREDIENT_AR.put("Mint", "نعناع");
        INGREDIENT_AR.put("Cocoa Dust", "رشة كاكاو");
        INGREDIENT_AR.put("Fresh Raspberries", "توت طازج");
        INGREDIENT_AR.put("Ganache Layer", "طبقة غاناش");

        ITEM_NAME_AR.put("M01", "برغر لحم كلاسيك");
        ITEM_NAME_AR.put("M02", "برغر دجاج مقرمش");
        ITEM_NAME_AR.put("M03", "بيتزا مارغريتا");
        ITEM_NAME_AR.put("M04", "طبق صحي أخضر (دايت)");
        ITEM_NAME_AR.put("M05", "باستا ألفريدو كريمية");
        ITEM_NAME_AR.put("M06", "مبرد الحمضيات المنعش");
        ITEM_NAME_AR.put("M07", "توت فوار منعش");
        ITEM_NAME_AR.put("M08", "شريحة كيك الشوكولاتة");

        ITEM_DESC_AR.put("M01", "شريحة لحم بقري مشوية مع جبن شيدر ذائب، خس مقرمش، طماطم، مخلل وصوص خاص داخل خبز السمسم.");
        ITEM_DESC_AR.put("M02", "فيليه دجاج مقرمش ذهبي مع سلطة كول سلو، جبن، خس ومايونيز حار خفيف داخل خبز بريوش دافئ.");
        ITEM_DESC_AR.put("M03", "عجينة بيتزا طازجة مخبوزة مع صلصة الطماطم الغنية، موزاريلا طازجة، زيت زيتون وريحان.");
        ITEM_DESC_AR.put("M04", "وجبة دايت متوازنة من الكينوا مع دجاج مشوي بالأعشاب، أفوكادو، طماطم كرزية، خيار وإدامامي.");
        ITEM_DESC_AR.put("M05", "فيتوتشيني بصلصة البارميزان والثوم الكريمية مع شرائح دجاج مشوي، فلفل أسود وبقدونس طازج.");
        ITEM_DESC_AR.put("M06", "مشروب غازي بارد بالبرتقال والليمون الطازج مع مكعبات ثلج وغصن نعناع.");
        ITEM_DESC_AR.put("M07", "كوكتيل فوار منعش يجمع الفراولة والتوت الأزرق والتوت الأحمر مع النعناع الطازج.");
        ITEM_DESC_AR.put("M08", "طبقات كيك شوكولاتة غنية مغطاة بغاناش الكاكاو الناعم مع توت أحمر طازج.");

        DIET_TAG_AR.put("High Protein • Diet Friendly", "غني بالبروتين • مناسب للدايت");
        DIET_TAG_AR.put("Light & Low Calorie", "خفيف وقليل السعرات");
        DIET_TAG_AR.put("Classic Favorite", "الأكثر طلباً");
        DIET_TAG_AR.put("Crispy Choice", "خيار مقرمش");
        DIET_TAG_AR.put("Vegetarian Option", "خيار نباتي");
        DIET_TAG_AR.put("Creamy Classic", "طبق كريمي");
        DIET_TAG_AR.put("Sweet Treat", "تحلية لذيذة");
    }

    private I18n() {}

    public static Language getLanguage() {
        return current;
    }

    public static boolean isArabic() {
        return current == Language.AR;
    }

    public static void toggle() {
        current = (current == Language.EN) ? Language.AR : Language.EN;
    }

    public static ComponentOrientation getOrientation() {
        return isArabic() ? ComponentOrientation.RIGHT_TO_LEFT : ComponentOrientation.LEFT_TO_RIGHT;
    }

    public static String t(String en, String ar) {
        return isArabic() ? ar : en;
    }

    public static String category(String enCategory) {
        return isArabic() ? CATEGORY_AR.getOrDefault(enCategory, enCategory) : enCategory;
    }

    public static String ingredient(String enIngredient) {
        return isArabic() ? INGREDIENT_AR.getOrDefault(enIngredient, enIngredient) : enIngredient;
    }

    public static String itemName(MenuItem item) {
        return isArabic() ? ITEM_NAME_AR.getOrDefault(item.getId(), item.getName()) : item.getName();
    }

    public static String itemDesc(MenuItem item) {
        return isArabic() ? ITEM_DESC_AR.getOrDefault(item.getId(), item.getDescription()) : item.getDescription();
    }

    public static String dietTag(String enTag) {
        return isArabic() ? DIET_TAG_AR.getOrDefault(enTag, enTag) : enTag;
    }

    public static String orderTypeLabel(OrderType ot) {
        return switch (ot) {
            case DELIVERY -> t("Delivery", "توصيل للعنوان");
            case PICKUP -> t("Pickup", "استلام من الفرع");
            case DINE_IN -> t("Dine-In", "داخل المطعم");
        };
    }

    public static String orderTypeDesc(OrderType ot) {
        return switch (ot) {
            case DELIVERY -> t("Delivered straight to your address", "يصلك الطلب مباشرة إلى عنوانك");
            case PICKUP -> t("Collect fresh from our counter", "استلم طلبك طازجاً من الفرع");
            case DINE_IN -> t("Served directly at your table", "يُقدَّم مباشرة إلى طاولتك");
        };
    }

    public static String orderTypeTime(OrderType ot) {
        return switch (ot) {
            case DELIVERY -> t("25-35 min", "25-35 دقيقة");
            case PICKUP -> t("15-20 min", "15-20 دقيقة");
            case DINE_IN -> t("12-18 min", "12-18 دقيقة");
        };
    }

    public static String paymentLabel(PaymentMethod pm) {
        return switch (pm) {
            case CASH -> t("Cash on Delivery / Counter", "الدفع نقداً عند الاستلام");
            case VISA -> t("Visa Card (Demo)", "بطاقة Visa (تجريبي)");
            case MASTERCARD -> t("Mastercard (Demo)", "بطاقة Mastercard (تجريبي)");
            case E_WALLET -> t("Digital E-Wallet", "محفظة إلكترونية");
        };
    }

    public static String paymentSubtitle(PaymentMethod pm) {
        return switch (pm) {
            case CASH -> t("Pay when your order arrives or is picked up", "ادفع عند وصول الطلب أو استلامه");
            case VISA -> t("Enter Visa details — only last 4 digits shown", "أدخل بيانات Visa — تُحفظ آخر 4 أرقام فقط");
            case MASTERCARD -> t("Enter Mastercard details — only last 4 digits shown", "أدخل بيانات Mastercard — تُحفظ آخر 4 أرقام فقط");
            case E_WALLET -> t("Fast wallet payment upon confirmation", "دفع سريع عبر المحفظة الإلكترونية");
        };
    }

    public static String htmlDir(String extraStyle, String innerHtml) {
        String dir = isArabic() ? "rtl" : "ltr";
        String align = isArabic() ? "right" : "left";
        return "<html><body dir='" + dir + "' style='text-align:" + align + ";" + extraStyle + "'>"
                + innerHtml + "</body></html>";
    }
}
