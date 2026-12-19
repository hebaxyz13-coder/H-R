package com.tastycorner.data;

import com.tastycorner.model.MenuItem;
import com.tastycorner.util.I18n;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Offline menu repository linking each dish directly to its bundled image
 * with full English/Arabic search and nutritional metadata.
 */
public class MenuRepository {
    public static final List<String> CATEGORIES = Arrays.asList(
            "All", "Burgers", "Pizza", "Healthy Bowls", "Pasta", "Drinks", "Desserts"
    );

    private static final List<MenuItem> ITEMS = Arrays.asList(
            new MenuItem(
                    "M01",
                    "Classic Beef Burger",
                    "Burgers",
                    "Juicy grilled beef patty with melted cheddar, crisp lettuce, ripe tomato, pickles, and signature sauce on a toasted sesame bun.",
                    7.50, 620, 34, 48, 14,
                    "Classic Favorite",
                    "burger_classic.png",
                    false,
                    Arrays.asList("Cheddar Cheese", "Lettuce", "Tomato", "Pickles", "House Sauce")
            ),
            new MenuItem(
                    "M02",
                    "Crispy Chicken Burger",
                    "Burgers",
                    "Golden crispy chicken fillet topped with crunchy slaw, melted cheese, lettuce, and mild spicy mayo inside a warm brioche bun.",
                    7.00, 590, 29, 52, 13,
                    "Crispy Choice",
                    "burger_crispy.png",
                    false,
                    Arrays.asList("Coleslaw", "Cheese Slice", "Lettuce", "Spicy Mayo")
            ),
            new MenuItem(
                    "M03",
                    "Margherita Pizza",
                    "Pizza",
                    "Stone-baked artisan crust layered with rich tomato sauce, fresh mozzarella cheese, olive oil drizzle, and fragrant basil leaves.",
                    9.50, 740, 28, 86, 18,
                    "Vegetarian Option",
                    "pizza_margherita.png",
                    false,
                    Arrays.asList("Mozzarella", "Tomato Sauce", "Fresh Basil", "Olive Oil")
            ),
            new MenuItem(
                    "M04",
                    "Healthy Green Bowl",
                    "Healthy Bowls",
                    "Balanced quinoa bowl featuring grilled herb chicken, sliced avocado, cherry tomatoes, cucumber ribbons, edamame, spinach, and lemon dressing.",
                    8.50, 460, 38, 36, 10,
                    "High Protein • Diet Friendly",
                    "bowl_green.png",
                    true,
                    Arrays.asList("Avocado", "Edamame", "Cherry Tomatoes", "Cucumber", "Lemon Dressing")
            ),
            new MenuItem(
                    "M05",
                    "Creamy Alfredo Pasta",
                    "Pasta",
                    "Silky fettuccine tossed in creamy parmesan garlic sauce with grilled herb chicken slices, cracked black pepper, and fresh parsley.",
                    8.90, 680, 36, 62, 16,
                    "Creamy Classic",
                    "pasta_alfredo.png",
                    false,
                    Arrays.asList("Parmesan Cheese", "Grilled Chicken", "Black Pepper", "Parsley")
            ),
            new MenuItem(
                    "M06",
                    "Citrus Cooler",
                    "Drinks",
                    "Chilled sparkling citrus refresher with fresh orange and lemon slices over crystal ice, garnished with a crisp mint sprig.",
                    3.25, 110, 1, 26, 4,
                    "Light & Low Calorie",
                    "drink_citrus.png",
                    false,
                    Arrays.asList("Ice Cubes", "Orange Slice", "Lemon Slice", "Fresh Mint")
            ),
            new MenuItem(
                    "M07",
                    "Berry Fizz",
                    "Drinks",
                    "Vibrant sparkling mocktail blended with ripe strawberries, blueberries, raspberries, chilled fizz, and fresh mint leaves.",
                    3.75, 130, 1, 30, 4,
                    "Light & Low Calorie",
                    "drink_berry.png",
                    false,
                    Arrays.asList("Ice Cubes", "Strawberries", "Blueberries", "Raspberries", "Mint")
            ),
            new MenuItem(
                    "M08",
                    "Choco Layer Slice",
                    "Desserts",
                    "Rich dark chocolate layered sponge frosted with smooth cocoa ganache, lightly dusted with cocoa powder and fresh raspberries.",
                    4.50, 420, 6, 54, 5,
                    "Sweet Treat",
                    "dessert_cake.png",
                    false,
                    Arrays.asList("Cocoa Dust", "Fresh Raspberries", "Ganache Layer")
            )
    );

    public static List<MenuItem> getAllItems() {
        return new ArrayList<>(ITEMS);
    }

    public static List<MenuItem> filter(String category, String query, boolean healthyOnly) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return ITEMS.stream()
                .filter(item -> {
                    if (healthyOnly && !item.isHealthyBowl() && item.getCalories() > 200) {
                        return false;
                    }
                    if (category != null && !category.equals("All") && !item.getCategory().equalsIgnoreCase(category)) {
                        return false;
                    }
                    if (!normalizedQuery.isEmpty()) {
                        String haystack = (
                                item.getName() + " " + item.getCategory() + " " + item.getDescription() + " "
                                + I18n.itemName(item) + " " + I18n.category(item.getCategory()) + " " + I18n.itemDesc(item)
                                + " " + item.getDietTag() + " " + I18n.dietTag(item.getDietTag())
                        ).toLowerCase(Locale.ROOT);
                        return haystack.contains(normalizedQuery);
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public static List<MenuItem> getPopularItems() {
        return Arrays.asList(ITEMS.get(0), ITEMS.get(3), ITEMS.get(2), ITEMS.get(5));
    }
}
