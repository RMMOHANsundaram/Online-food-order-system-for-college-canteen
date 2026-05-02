package com.canteen.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @Column(name = "order_id", nullable = false)
    private int orderId;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "roll_no")
    private String rollNo;

    @Column(name = "food_id")
    private int foodId;

    @Column(name = "food_name")
    private String foodName;

    @Column(name = "qty")
    private int qty;

    @Column(name = "total_amount")
    private int totalAmount;

    @Column(name = "payment_mode")
    private String paymentMode;

    @Column(name = "upi_id")
    private String upiId;

    @Column(name = "pickup_code")
    private String pickupCode;

    @Column(name = "delivered")
    private boolean delivered;

    @Column(name = "order_date")
    private String orderDate;

    @Column(name = "order_time")
    private String orderTime;

    @Column(name = "rating")
    private int rating;

    @Column(name = "rating_comment")
    private String ratingComment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "canteen_id", nullable = false)
    private Canteen canteen;

    public Order() {}

    // Same constructor logic as original
    public Order(int orderId, String studentName, String rollNo, int foodId, String foodName,
                 int qty, int totalAmount, String paymentMode, String upiId,
                 String pickupCode, Canteen canteen) {
        this.orderId = orderId;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.foodId = foodId;
        this.foodName = foodName;
        this.qty = qty;
        this.totalAmount = totalAmount;
        this.paymentMode = paymentMode;
        this.upiId = upiId;
        this.pickupCode = pickupCode;
        this.delivered = false;
        this.canteen = canteen;
        // Set current date and time - same as original
        LocalDateTime now = LocalDateTime.now();
        this.orderDate = now.toLocalDate().toString();
        this.orderTime = now.toLocalTime().toString().substring(0, 8); // HH:MM:SS format
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    public String getPickupCode() { return pickupCode; }
    public void setPickupCode(String pickupCode) { this.pickupCode = pickupCode; }

    public boolean isDelivered() { return delivered; }
    public void setDelivered(boolean delivered) { this.delivered = delivered; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public String getOrderTime() { return orderTime; }
    public void setOrderTime(String orderTime) { this.orderTime = orderTime; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getRatingComment() { return ratingComment; }
    public void setRatingComment(String ratingComment) { this.ratingComment = ratingComment; }

    public Canteen getCanteen() { return canteen; }
    public void setCanteen(Canteen canteen) { this.canteen = canteen; }
}
