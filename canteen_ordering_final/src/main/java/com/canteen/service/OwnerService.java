package com.canteen.service;

import com.canteen.exception.CanteenNotFoundException;
import com.canteen.exception.FoodNotFoundException;
import com.canteen.exception.InvalidInputException;
import com.canteen.exception.UnauthorizedException;
import com.canteen.model.Canteen;
import com.canteen.model.Food;
import com.canteen.model.Order;
import com.canteen.repository.CanteenRepository;
import com.canteen.repository.FoodRepository;
import com.canteen.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class OwnerService {

    private final CanteenRepository canteenRepository;
    private final FoodRepository foodRepository;
    private final OrderRepository orderRepository;

    public OwnerService(CanteenRepository canteenRepository, FoodRepository foodRepository, OrderRepository orderRepository) {
        this.canteenRepository = canteenRepository;
        this.foodRepository = foodRepository;
        this.orderRepository = orderRepository;
    }

    public Canteen ownerLogin(String canteenName, String password) {
        Canteen c = canteenRepository.findByNameIgnoreCase(canteenName)
                .orElseThrow(() -> new CanteenNotFoundException("Canteen not found!"));
        if (!c.getOwnerPassword().equals(password)) {
            throw new UnauthorizedException("Incorrect Password!");
        }
        return c;
    }

    public List<Map<String, Object>> viewMenu(int canteenId) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Food f : c.getFoods()) result.add(toFoodMap(f));
        return result;
    }

    @Transactional
    public Food addFood(int canteenId, int foodId, String name, int price, String category,
                        String description, String imageUrl, String vegType, String preparationTime,
                        String calories, String ingredients, String spiceLevel) {
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Food name cannot be empty!");
        if (foodId <= 0) throw new InvalidInputException("Food ID must be greater than 0!");
        if (price <= 0) throw new InvalidInputException("Price must be greater than 0!");
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        if (foodRepository.findByCanteenIdAndFoodId(canteenId, foodId).isPresent()) {
            throw new InvalidInputException("Food ID already exists!");
        }
        int maxId = foodRepository.findAll().stream().mapToInt(Food::getId).max().orElse(0);
        Food f = new Food(maxId + 1, foodId, name.trim(), price, true, safe(category, "General"), c);
        f.setDescription(safe(description, "Freshly prepared canteen special."));
        f.setImageUrl(safe(imageUrl, ""));
        f.setVegType(safe(vegType, "Veg"));
        f.setPreparationTime(formatPreparationTime(preparationTime));
        f.setCalories(safe(calories, ""));
        f.setIngredients(safe(ingredients, ""));
        f.setSpiceLevel(safe(spiceLevel, "Medium"));
        return foodRepository.save(f);
    }

    @Transactional
    public Food updateFood(int canteenId, int foodId, Map<String, Object> body) {
        Food f = foodRepository.findByCanteenIdAndFoodId(canteenId, foodId)
                .orElseThrow(() -> new FoodNotFoundException("Food not found!"));
        if (body.containsKey("name")) f.setName(body.get("name").toString());
        if (body.containsKey("price")) f.setPrice(Integer.parseInt(body.get("price").toString()));
        if (body.containsKey("category")) f.setCategory(body.get("category").toString());
        if (body.containsKey("description")) f.setDescription(body.get("description").toString());
        if (body.containsKey("imageUrl")) f.setImageUrl(body.get("imageUrl").toString());
        if (body.containsKey("vegType")) f.setVegType(body.get("vegType").toString());
        if (body.containsKey("preparationTime")) f.setPreparationTime(formatPreparationTime(body.get("preparationTime").toString()));
        if (body.containsKey("calories")) f.setCalories(body.get("calories").toString());
        if (body.containsKey("ingredients")) f.setIngredients(body.get("ingredients").toString());
        if (body.containsKey("spiceLevel")) f.setSpiceLevel(body.get("spiceLevel").toString());
        return foodRepository.save(f);
    }

    @Transactional
    public Food updatePrice(int canteenId, int foodId, int newPrice) {
        return updateFood(canteenId, foodId, Map.of("price", newPrice));
    }

    @Transactional
    public Food changeAvailability(int canteenId, int foodId, boolean available) {
        Food f = foodRepository.findByCanteenIdAndFoodId(canteenId, foodId)
                .orElseThrow(() -> new FoodNotFoundException("Food not found!"));
        f.setAvailable(available);
        return foodRepository.save(f);
    }

    public Map<String, Object> getRevenue(int canteenId) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        int todayRevenue = orderRepository.findByCanteenIdAndOrderDate(canteenId, java.time.LocalDate.now().toString())
                .stream().mapToInt(Order::getTotalAmount).sum();
        return Map.of("canteen", c.getName(), "totalRevenue", c.getRevenue(), "todayRevenue", todayRevenue);
    }

    public Map<String, Object> getRevenueByDate(int canteenId, String date) {
        return getRevenueByRange(canteenId, date, date);
    }

    public Map<String, Object> getRevenueByRange(int canteenId, String fromDate, String toDate) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        List<Order> orders = orderRepository.findByCanteenIdAndOrderDateBetweenOrderByOrderDateAscOrderTimeAsc(canteenId, fromDate, toDate);
        int revenue = orders.stream().mapToInt(Order::getTotalAmount).sum();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("canteen", c.getName());
        result.put("fromDate", fromDate);
        result.put("toDate", toDate);
        result.put("totalOrders", orders.size());
        result.put("totalRevenue", revenue);
        result.put("orders", orderMaps(orders));
        return result;
    }

    public Map<String, Object> getTotalOrderCount(int canteenId) {
        Canteen c = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        return Map.of("canteen", c.getName(), "totalOrders", orderRepository.findByCanteenId(canteenId).size());
    }

    public List<Map<String, Object>> viewOrders(int canteenId) {
        canteenRepository.findById(canteenId).orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        return orderMaps(orderRepository.findByCanteenId(canteenId));
    }

    @Transactional
    public Map<String, Object> markDelivered(int canteenId, String pickupCode) {
        List<Order> orders = orderRepository.findByCanteenId(canteenId);
        boolean found = false;
        for (Order o : orders) {
            if (o.getPickupCode().equalsIgnoreCase(pickupCode)) {
                found = true;
                o.setDelivered(true);
                orderRepository.save(o);
            }
        }
        if (!found) throw new InvalidInputException("Invalid Pickup Code!");
        return Map.of("message", "Order Delivered Successfully!", "pickupCode", pickupCode);
    }

    @Transactional
    public void removeFood(int canteenId, int foodId) {
        Food f = foodRepository.findByCanteenIdAndFoodId(canteenId, foodId)
                .orElseThrow(() -> new FoodNotFoundException("Food not found in this canteen!"));
        foodRepository.delete(f);
    }

    public List<Map<String, Object>> getOrdersByDateRange(int canteenId, String fromDate, String toDate) {
        canteenRepository.findById(canteenId).orElseThrow(() -> new CanteenNotFoundException("Invalid Canteen ID!"));
        return orderMaps(orderRepository.findByCanteenIdAndOrderDateBetweenOrderByOrderDateAscOrderTimeAsc(canteenId, fromDate, toDate));
    }

    private List<Map<String, Object>> orderMaps(List<Order> orders) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order o : orders) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("orderId", o.getOrderId());
            map.put("studentName", o.getStudentName());
            map.put("student", o.getStudentName());
            map.put("rollNo", o.getRollNo() != null ? o.getRollNo() : "-");
            map.put("foodName", o.getFoodName());
            map.put("food", o.getFoodName());
            map.put("qty", o.getQty());
            map.put("totalAmount", o.getTotalAmount());
            map.put("amount", o.getTotalAmount());
            map.put("paymentMode", o.getPaymentMode());
            map.put("pickupCode", o.getPickupCode());
            map.put("orderDate", o.getOrderDate());
            map.put("date", o.getOrderDate());
            map.put("orderTime", o.getOrderTime());
            map.put("time", o.getOrderTime());
            map.put("delivered", o.isDelivered() ? "Delivered" : "Pending");
            map.put("status", o.isDelivered() ? "Delivered" : "Pending");
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> toFoodMap(Food f) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("foodId", f.getFoodId());
        map.put("name", f.getName());
        map.put("price", f.getPrice());
        map.put("category", f.getCategory());
        map.put("description", f.getDescription());
        map.put("imageUrl", f.getImageUrl());
        map.put("vegType", f.getVegType());
        map.put("preparationTime", f.getPreparationTime());
        map.put("calories", f.getCalories());
        map.put("ingredients", f.getIngredients());
        map.put("spiceLevel", f.getSpiceLevel());
        map.put("available", f.isAvailable() ? "Available" : "Not Available");
        return map;
    }

    private String safe(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private String formatPreparationTime(String value) {
        String text = safe(value, "10 min");
        if (text.matches("\\d+")) return text + " min";
        return text;
    }
}
