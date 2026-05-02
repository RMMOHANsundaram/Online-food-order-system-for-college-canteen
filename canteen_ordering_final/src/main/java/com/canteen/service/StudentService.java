package com.canteen.service;

import com.canteen.exception.*;
import com.canteen.model.Canteen;
import com.canteen.model.Food;
import com.canteen.model.Order;
import com.canteen.model.Student;
import com.canteen.repository.CanteenRepository;
import com.canteen.repository.OrderRepository;
import com.canteen.repository.StudentRepository;
import com.canteen.util.IdUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CanteenRepository canteenRepository;
    private final OrderRepository orderRepository;

    public StudentService(StudentRepository studentRepository,
                          CanteenRepository canteenRepository,
                          OrderRepository orderRepository) {
        this.studentRepository = studentRepository;
        this.canteenRepository = canteenRepository;
        this.orderRepository = orderRepository;
    }

    // Same logic: register with validation - no email/phone validation
    public Student register(String name, String rollNo, String email, String phone, String password) {
        if (name == null || name.trim().isEmpty() || rollNo == null || rollNo.trim().isEmpty()) {
            throw new InvalidInputException("Name/Roll cannot be empty!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new InvalidInputException("Password cannot be empty!");
        }
        if (studentRepository.findByRollNoIgnoreCase(rollNo.trim()).isPresent()) {
            throw new InvalidInputException("Roll Number already registered!");
        }
        Student s = new Student(name.trim(), rollNo.trim(), 
            email != null ? email.trim() : "", 
            phone != null ? phone.trim() : "", 
            password.trim());
        return studentRepository.save(s);
    }

    // Same logic: login - find by roll, check password
    public Student login(String rollNo, String password) {
        Student s = studentRepository.findByRollNoIgnoreCase(rollNo)
                .orElseThrow(() -> new StudentNotFoundException("Student not registered!"));
        if (!s.getPassword().equals(password)) {
            throw new UnauthorizedException("Incorrect Password!");
        }
        return s;
    }

    // Same logic: listCanteens with rating
    public List<Map<String, Object>> listCanteens() {
        List<Canteen> canteens = canteenRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Canteen c : canteens) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("rating", String.format("%.2f", c.getRating()));
            map.put("averageFoodRating", String.format("%.2f", c.getAverageFoodRating()));
            map.put("contactPhone", c.getContactPhone() != null ? c.getContactPhone() : "");
            map.put("contactEmail", c.getContactEmail() != null ? c.getContactEmail() : "");
            map.put("foodCount", c.getFoodCount());
            result.add(map);
        }
        return result;
    }

    // Same logic: rateCanteen - rating 1-5
    @Transactional
    public Map<String, Object> rateCanteen(int canteenId, int rating) {
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Invalid rating! Must be between 1 and 5.");
        }
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        c.addRating(rating);
        canteenRepository.save(c);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Thank you! Rating submitted.");
        result.put("canteen", c.getName());
        result.put("newRating", String.format("%.2f", c.getRating()));
        return result;
    }

    // Same logic: get available menu for a canteen (only available foods shown)
    public List<Map<String, Object>> getAvailableMenu(int canteenId) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Canteen not found!"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Food f : c.getFoods()) {
            if (f.isAvailable()) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("foodId", f.getFoodId());
                map.put("name", f.getName());
                map.put("category", f.getCategory());
                map.put("price", f.getPrice());
                map.put("description", f.getDescription());
                map.put("imageUrl", f.getImageUrl());
                map.put("vegType", f.getVegType());
                map.put("preparationTime", formatPreparationTime(f.getPreparationTime()));
                map.put("calories", f.getCalories());
                map.put("ingredients", f.getIngredients());
                map.put("spiceLevel", f.getSpiceLevel());
                map.put("rating", String.format("%.2f", f.getRating()));
                map.put("ratingCount", f.getRatingCount());
                result.add(map);
            }
        }
        return result;
    }

    // Same logic: orderFlow - multi-item, cash/UPI, pickup code generation
    @Transactional
    public Map<String, Object> placeOrder(String rollNo, int canteenId,
                                          List<Integer> foodIds, List<Integer> quantities,
                                          String paymentMode, String upiId) {
        Student s = studentRepository.findByRollNoIgnoreCase(rollNo)
                .orElseThrow(() -> new StudentNotFoundException("Student not registered!"));

        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Canteen not found!"));

        if (foodIds == null || foodIds.isEmpty()) {
            throw new InvalidInputException("No food selected!");
        }

        // Validate payment mode - same as original (CASH or UPI)
        String mode;
        String upi;
        if ("UPI".equalsIgnoreCase(paymentMode)) {
            mode = "UPI";
            if (upiId == null || upiId.trim().isEmpty()) {
                throw new InvalidInputException("UPI ID cannot be empty!");
            }
            upi = upiId.trim();
        } else if ("CASH".equalsIgnoreCase(paymentMode)) {
            mode = "CASH";
            upi = "-";
        } else {
            throw new InvalidInputException("Invalid payment choice! Use CASH or UPI.");
        }

        // Validate and collect food items - same as original
        List<Food> selectedFoods = new ArrayList<>();
        List<Integer> qtyList = new ArrayList<>();
        int total = 0;

        if (quantities == null) {
            quantities = new ArrayList<>();
        }

        for (int i = 0; i < foodIds.size(); i++) {
            int fid = Integer.parseInt(foodIds.get(i).toString());
            int qty = (i < quantities.size()) ? Integer.parseInt(quantities.get(i).toString()) : 1;

            Food f = c.findFoodById(fid);
            if (f == null || !f.isAvailable()) {
                throw new FoodNotFoundException("Food ID " + fid + " not available!");
            }
            if (qty <= 0) {
                throw new InvalidInputException("Invalid quantity for food ID " + fid);
            }
            selectedFoods.add(f);
            qtyList.add(qty);
            total += f.getPrice() * qty;
        }

        // Generate one pickup code for entire order - same as original
        String pickup = IdUtil.pickupCode();

        // Get next order ID
        long maxId = orderRepository.count();
        int nextOrderId = (int) maxId + 1;

        List<Map<String, Object>> billItems = new ArrayList<>();

        // Place one Order per food item - same as original
        for (int i = 0; i < selectedFoods.size(); i++) {
            Food f = selectedFoods.get(i);
            int qty = qtyList.get(i);
            int itemTotal = f.getPrice() * qty;

            Order o = new Order(nextOrderId++, s.getName(), s.getRollNo(),
                    f.getFoodId(), f.getName(), qty, itemTotal, mode, upi, pickup, c);
            orderRepository.save(o);

            // Update canteen revenue - same as original addOrder logic
            c.setRevenue(c.getRevenue() + itemTotal);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("food", f.getName());
            item.put("qty", qty);
            item.put("amount", itemTotal);
            billItems.add(item);
        }
        canteenRepository.save(c);

        // Return bill - same info as original console output
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Order Placed Successfully!");
        result.put("canteen", c.getName());
        result.put("student", s.getName() + " (" + s.getRollNo() + ")");
        result.put("items", billItems);
        result.put("totalAmount", total);
        result.put("paymentMode", mode);
        result.put("pickupCode", pickup);
        result.put("note", "Collect all items using this code.");
        return result;
    }

    private String formatPreparationTime(String value) {
        if (value == null || value.trim().isEmpty()) return "10 min";
        String text = value.trim();
        if (text.matches("\\d+")) return text + " min";
        return text;
    }

    // Same validation logic as original isValidNecEmail
    @SuppressWarnings("unused")
	private boolean isValidNecEmail(String email) {
        if (email == null) return false;
        email = email.trim().toLowerCase();
        return email.endsWith("@nec.edu.in") && email.indexOf('@') > 0;
    }

    // Same validation logic as original isValidPhone
    @SuppressWarnings("unused")
	private boolean isValidPhone(String phone) {
        if (phone == null) return false;
        phone = phone.trim();
        if (phone.length() != 10) return false;
        for (char ch : phone.toCharArray()) {
            if (ch < '0' || ch > '9') return false;
        }
        return true;
    }

    // Get order history for a student by rollNo
    public List<Map<String, Object>> getOrderHistory(String rollNo) {
        List<Order> orders = orderRepository.findByRollNoIgnoreCaseOrderByOrderDateDescOrderTimeDesc(rollNo);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order o : orders) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("orderId", o.getOrderId());
            map.put("canteen", o.getCanteen() != null ? o.getCanteen().getName() : "-");
            map.put("foodName", o.getFoodName());
            map.put("qty", o.getQty());
            map.put("totalAmount", o.getTotalAmount());
            map.put("paymentMode", o.getPaymentMode());
            map.put("pickupCode", o.getPickupCode());
            map.put("orderDate", o.getOrderDate());
            map.put("orderTime", o.getOrderTime());
            map.put("delivered", o.isDelivered() ? "Delivered" : "Pending");
            map.put("rating", o.getRating());
            result.add(map);
        }
        return result;
    }

    // Rate an order
    public Map<String, Object> rateOrder(int orderId, int rating, String comment) {
        List<Order> orders = orderRepository.findAll();
        Order order = null;
        for (Order o : orders) {
            if (o.getOrderId() == orderId) {
                order = o;
                break;
            }
        }
        
        if (order == null) {
            throw new RuntimeException("Order not found");
        }

        order.setRating(rating);
        order.setRatingComment(comment);
        orderRepository.save(order);

        // Update canteen rating
        Canteen canteen = order.getCanteen();
        if (canteen != null) {
            canteen.addRating(rating);
            canteenRepository.save(canteen);
        }

        return Map.of("message", "Rating saved successfully", "rating", rating);
    }

    // Rate a food item
    @Transactional
    public Map<String, Object> rateFood(int canteenId, int foodId, int rating) {
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Invalid rating! Must be between 1 and 5.");
        }

        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));

        Food f = c.findFoodById(foodId);
        if (f == null) {
            throw new FoodNotFoundException("Food ID " + foodId + " not found!");
        }

        f.addRating(rating);
        canteenRepository.save(c);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Thank you! Food rating submitted.");
        result.put("canteen", c.getName());
        result.put("food", f.getName());
        result.put("newRating", String.format("%.2f", f.getRating()));
        result.put("totalRatings", f.getRatingCount());
        return result;
    }
}
