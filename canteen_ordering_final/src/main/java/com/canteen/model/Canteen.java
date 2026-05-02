package com.canteen.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "canteens")
public class Canteen {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "revenue")
    private int revenue;

    @Column(name = "total_rating")
    private int totalRating;

    @Column(name = "rating_count")
    private int ratingCount;

    @Column(name = "owner_password", nullable = false)
    private String ownerPassword;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "contact_email")
    private String contactEmail;

    @OneToMany(mappedBy = "canteen", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Food> foods = new ArrayList<>();

    @OneToMany(mappedBy = "canteen", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Order> orders = new ArrayList<>();

    public Canteen() {}

    public Canteen(int id, String name, String ownerPassword) {
        this.id = id;
        this.name = name;
        this.ownerPassword = ownerPassword;
        this.revenue = 0;
        this.totalRating = 0;
        this.ratingCount = 0;
    }

    // Same logic as original: addOrder increments revenue
    public void addOrderAndUpdateRevenue(Order o) {
        orders.add(o);
        revenue += o.getTotalAmount();
    }

    // Same logic as original: addRating
    public void addRating(int rating) {
        totalRating += rating;
        ratingCount++;
    }

    // Same logic as original: getRating
    public double getRating() {
        if (ratingCount == 0) return 0.0;
        return (double) totalRating / ratingCount;
    }

    public Food findFoodById(int foodId) {
        for (Food f : foods) {
            if (f.getFoodId() == foodId) return f;
        }
        return null;
    }

    public double getAverageFoodRating() {
        if (foods.isEmpty()) return 0.0;
        double total = 0;
        int count = 0;
        for (Food f : foods) {
            if (f.getRatingCount() > 0) {
                total += f.getRating();
                count++;
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getRevenue() { return revenue; }
    public void setRevenue(int revenue) { this.revenue = revenue; }

    public int getTotalRating() { return totalRating; }
    public void setTotalRating(int totalRating) { this.totalRating = totalRating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }

    public String getOwnerPassword() { return ownerPassword; }
    public void setOwnerPassword(String ownerPassword) { this.ownerPassword = ownerPassword; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public List<Food> getFoods() { return foods; }
    public void setFoods(List<Food> foods) { this.foods = foods; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }

    public int getFoodCount() { return foods.size(); }
    public int getOrderCount() { return orders.size(); }
}
