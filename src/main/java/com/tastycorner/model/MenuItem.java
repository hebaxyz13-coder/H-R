package com.tastycorner.model;

import java.util.List;

/**
 * Represents a single dish or drink available in Tasty Corner's menu,
 * including clear nutritional and diet-friendly metadata.
 */
public class MenuItem {
    private final String id;
    private final String name;
    private final String category;
    private final String description;
    private final double price;
    private final int calories;
    private final int proteinGrams;
    private final int carbsGrams;
    private final int prepMinutes;
    private final String dietTag;
    private final String imageFileName;
    private final boolean healthyBowl;
    private final List<String> defaultIngredients;

    public MenuItem(String id,
                    String name,
                    String category,
                    String description,
                    double price,
                    int calories,
                    int proteinGrams,
                    int carbsGrams,
                    int prepMinutes,
                    String dietTag,
                    String imageFileName,
                    boolean healthyBowl,
                    List<String> defaultIngredients) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.calories = calories;
        this.proteinGrams = proteinGrams;
        this.carbsGrams = carbsGrams;
        this.prepMinutes = prepMinutes;
        this.dietTag = dietTag;
        this.imageFileName = imageFileName;
        this.healthyBowl = healthyBowl;
        this.defaultIngredients = List.copyOf(defaultIngredients);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getCalories() { return calories; }
    public int getProteinGrams() { return proteinGrams; }
    public int getCarbsGrams() { return carbsGrams; }
    public int getPrepMinutes() { return prepMinutes; }
    public String getDietTag() { return dietTag; }
    public String getImageFileName() { return imageFileName; }
    public boolean isHealthyBowl() { return healthyBowl; }
    public List<String> getDefaultIngredients() { return defaultIngredients; }
}
