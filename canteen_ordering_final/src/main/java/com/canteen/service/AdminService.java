package com.canteen.service;

import com.canteen.exception.CanteenNotFoundException;
import com.canteen.exception.FoodNotFoundException;
import com.canteen.exception.InvalidInputException;
import com.canteen.exception.UnauthorizedException;
import com.canteen.model.Canteen;
import com.canteen.model.Food;
import com.canteen.repository.CanteenRepository;
import com.canteen.repository.FoodRepository;
import com.canteen.repository.OrderRepository;
import com.canteen.repository.StudentRepository;
import com.canteen.model.Order;
import com.canteen.model.Student;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AdminService {

    @Value("${canteen.admin.username}")
    private String adminUser;

    @Value("${canteen.admin.password}")
    private String adminPass;

    private final CanteenRepository canteenRepository;
    private final FoodRepository foodRepository;
    private final StudentRepository studentRepository;
    private final OrderRepository orderRepository;

    public AdminService(CanteenRepository canteenRepository, FoodRepository foodRepository,
                        StudentRepository studentRepository, OrderRepository orderRepository) {
        this.canteenRepository = canteenRepository;
        this.foodRepository = foodRepository;
        this.studentRepository = studentRepository;
        this.orderRepository = orderRepository;
    }

    // Same logic: admin login check
    public void verifyAdmin(String username, String password) {
        if (!adminUser.equals(username) || !adminPass.equals(password)) {
            throw new UnauthorizedException("Wrong admin credentials!");
        }
    }

    // Same logic: addCanteen - checks duplicate ID
    public Canteen addCanteen(int id, String name, String ownerPassword) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Canteen name cannot be empty!");
        }
        if (ownerPassword == null || ownerPassword.trim().isEmpty()) {
            throw new InvalidInputException("Owner password cannot be empty!");
        }
        if (id <= 0) {
            id = canteenRepository.findAll().stream().mapToInt(Canteen::getId).max().orElse(0) + 1;
        }
        if (canteenRepository.findById(id).isPresent()) {
            throw new InvalidInputException("Canteen ID already exists!");
        }
        Canteen c = new Canteen(id, name.trim(), ownerPassword.trim());
        return canteenRepository.save(c);
    }

    // Same logic: canteenList
    public List<Map<String, Object>> getCanteenList() {
        List<Canteen> canteens = canteenRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Canteen c : canteens) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("rating", String.format("%.2f", c.getRating()));
            map.put("revenue", c.getRevenue());
            map.put("contactPhone", c.getContactPhone() != null ? c.getContactPhone() : "");
            map.put("contactEmail", c.getContactEmail() != null ? c.getContactEmail() : "");
            result.add(map);
        }
        return result;
    }

    // Same logic: menuListByCanteen
    public List<Map<String, Object>> getMenuByCanteen(int canteenId) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Food f : c.getFoods()) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", f.getFoodId());
            map.put("name", f.getName());
            map.put("category", f.getCategory());
            map.put("price", f.getPrice());
            map.put("available", f.isAvailable() ? "Available" : "Not Available");
            map.put("description", f.getDescription());
            map.put("imageUrl", f.getImageUrl());
            map.put("vegType", f.getVegType());
            map.put("preparationTime", f.getPreparationTime());
            map.put("calories", f.getCalories());
            map.put("ingredients", f.getIngredients());
            map.put("spiceLevel", f.getSpiceLevel());
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> toCanteenMap(Canteen c) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("name", c.getName());
        map.put("rating", String.format("%.2f", c.getRating()));
        map.put("revenue", c.getRevenue());
        map.put("contactPhone", c.getContactPhone() != null ? c.getContactPhone() : "");
        map.put("contactEmail", c.getContactEmail() != null ? c.getContactEmail() : "");
        return map;
    }

    public Map<String, Object> toFoodMap(Food f) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("foodId", f.getFoodId());
        map.put("name", f.getName());
        map.put("category", f.getCategory());
        map.put("price", f.getPrice());
        map.put("available", f.isAvailable() ? "Available" : "Not Available");
        map.put("description", f.getDescription());
        map.put("imageUrl", f.getImageUrl());
        map.put("vegType", f.getVegType());
        map.put("preparationTime", f.getPreparationTime());
        map.put("calories", f.getCalories());
        map.put("ingredients", f.getIngredients());
        map.put("spiceLevel", f.getSpiceLevel());
        return map;
    }

    // Remove a canteen by ID
    public void removeCanteen(int id) {
        Canteen c = canteenRepository.findById(id)
                .orElseThrow(() -> new CanteenNotFoundException("Canteen not found!"));
        canteenRepository.delete(c);
    }

    // Change food availability
    @Transactional
    public Food changeFoodAvailability(int canteenId, int foodId, boolean available) {
        Food f = foodRepository.findByCanteenIdAndFoodId(canteenId, foodId)
                .orElseThrow(() -> new FoodNotFoundException("Food not found in this canteen!"));
        f.setAvailable(available);
        return foodRepository.save(f);
    }

    // Remove food item
    @Transactional
    public void removeFood(int canteenId, int foodId) {
        Food f = foodRepository.findByCanteenIdAndFoodId(canteenId, foodId)
                .orElseThrow(() -> new FoodNotFoundException("Food not found in this canteen!"));
        foodRepository.delete(f);
    }

    // Update canteen contact details
    @Transactional
    public Canteen updateCanteenContact(int canteenId, String phone, String email) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Canteen not found!"));
        c.setContactPhone(phone);
        c.setContactEmail(email);
        return canteenRepository.save(c);
    }

    // Get all students (view users)
    public List<Map<String, Object>> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Student s : students) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", s.getId());
            map.put("name", s.getName());
            map.put("rollNo", s.getRollNo());
            map.put("email", s.getEmail());
            map.put("phone", s.getPhone());
            result.add(map);
        }
        return result;
    }

    // Total revenue across all canteens
    public Map<String, Object> getTotalRevenue() {
        List<Canteen> canteens = canteenRepository.findAll();
        List<Map<String, Object>> canteenRevenues = new ArrayList<>();
        int grandTotal = 0;
        for (Canteen c : canteens) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("revenue", c.getRevenue());
            map.put("rating", String.format("%.2f", c.getRating()));
            canteenRevenues.add(map);
            grandTotal += c.getRevenue();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("canteens", canteenRevenues);
        result.put("grandTotal", grandTotal);
        return result;
    }

    // All orders across all canteens (newest first)
    public List<Map<String, Object>> getAllOrders() {
        List<Order> orders = orderRepository.findAllByOrderByOrderDateDescOrderTimeDesc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order o : orders) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("orderId", o.getOrderId());
            map.put("canteen", o.getCanteen() != null ? o.getCanteen().getName() : "-");
            map.put("studentName", o.getStudentName());
            map.put("rollNo", o.getRollNo() != null ? o.getRollNo() : "-");
            map.put("foodName", o.getFoodName());
            map.put("qty", o.getQty());
            map.put("totalAmount", o.getTotalAmount());
            map.put("paymentMode", o.getPaymentMode());
            map.put("pickupCode", o.getPickupCode());
            map.put("orderDate", o.getOrderDate());
            map.put("orderTime", o.getOrderTime());
            map.put("delivered", o.isDelivered() ? "Delivered" : "Pending");
            result.add(map);
        }
        return result;
    }
    public Map<String, Object> getRevenueByRange(String fromDate, String toDate) {
        List<Order> orders = orderRepository.findByOrderDateBetweenOrderByOrderDateAscOrderTimeAsc(fromDate, toDate);
        int grandTotal = 0;
        Map<String, Integer> canteenTotals = new LinkedHashMap<>();
        for (Order o : orders) {
            grandTotal += o.getTotalAmount();
            String name = o.getCanteen() != null ? o.getCanteen().getName() : "Unknown";
            canteenTotals.put(name, canteenTotals.getOrDefault(name, 0) + o.getTotalAmount());
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fromDate", fromDate);
        result.put("toDate", toDate);
        result.put("totalOrders", orders.size());
        result.put("grandTotal", grandTotal);
        result.put("canteenTotals", canteenTotals);
        result.put("orders", getAllOrders().stream()
                .filter(o -> o.get("orderDate").toString().compareTo(fromDate) >= 0 && o.get("orderDate").toString().compareTo(toDate) <= 0)
                .toList());
        return result;
    }

}
