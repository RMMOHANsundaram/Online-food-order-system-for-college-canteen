package com.canteen.model;

import jakarta.persistence.*;

@Entity
@Table(name = "foods")
public class Food {

    @Id
    private int id;

    @Column(name = "food_id", nullable = false)
    private int foodId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false)
    private int price;

    @Column(name = "available")
    private boolean available;

    @Column(name = "category")
    private String category;

    @Column(name = "description", length = 600)
    private String description;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "veg_type")
    private String vegType;

    @Column(name = "preparation_time")
    private String preparationTime;

    @Column(name = "calories")
    private String calories;

    @Column(name = "ingredients", length = 600)
    private String ingredients;

    @Column(name = "spice_level")
    private String spiceLevel;

    @Column(name = "total_rating")
    private int totalRating;

    @Column(name = "rating_count")
    private int ratingCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "canteen_id", nullable = false)
    private Canteen canteen;

    public Food() {}

    public Food(int id, int foodId, String name, int price, boolean available, String category, Canteen canteen) {
        this.id = id;
        this.foodId = foodId;
        this.name = name;
        this.price = price;
        this.available = available;
        this.category = category;
        this.canteen = canteen;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getVegType() { return vegType; }
    public void setVegType(String vegType) { this.vegType = vegType; }
    public String getPreparationTime() { return preparationTime; }
    public void setPreparationTime(String preparationTime) { this.preparationTime = preparationTime; }
    public String getCalories() { return calories; }
    public void setCalories(String calories) { this.calories = calories; }
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    public String getSpiceLevel() { return spiceLevel; }
    public void setSpiceLevel(String spiceLevel) { this.spiceLevel = spiceLevel; }
    public Canteen getCanteen() { return canteen; }
    public void setCanteen(Canteen canteen) { this.canteen = canteen; }

    public int getTotalRating() { return totalRating; }
    public void setTotalRating(int totalRating) { this.totalRating = totalRating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }

    public void addRating(int rating) {
        this.totalRating += rating;
        this.ratingCount++;
    }

    public double getRating() {
        if (ratingCount == 0) return 0.0;
        return (double) totalRating / ratingCount;
    }
}
