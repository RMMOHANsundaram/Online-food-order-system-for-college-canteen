package com.canteen.controller;

import com.canteen.model.Canteen;
import com.canteen.model.Food;
import com.canteen.service.OwnerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner")
@CrossOrigin(origins = "*")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        Canteen c = ownerService.ownerLogin(body.get("canteenName"), body.get("password"));
        return ResponseEntity.ok(Map.of(
                "message", "Login Successful! Welcome Owner of " + c.getName(),
                "canteenId", c.getId(),
                "canteenName", c.getName()
        ));
    }

    @GetMapping("/{canteenId}/menu")
    public ResponseEntity<List<Map<String, Object>>> viewMenu(@PathVariable int canteenId) {
        return ResponseEntity.ok(ownerService.viewMenu(canteenId));
    }

    @PostMapping("/{canteenId}/menu")
    public ResponseEntity<Map<String, Object>> addFood(@PathVariable int canteenId, @RequestBody Map<String, Object> body) {
        int foodId = Integer.parseInt(body.getOrDefault("foodId", "0").toString());
        String name = body.getOrDefault("name", "").toString();
        int price = Integer.parseInt(body.getOrDefault("price", "0").toString());
        String category = body.getOrDefault("category", "General").toString();
        Food f = ownerService.addFood(
                canteenId, foodId, name, price, category,
                body.getOrDefault("description", "").toString(),
                body.getOrDefault("imageUrl", "").toString(),
                body.getOrDefault("vegType", "Veg").toString(),
                body.getOrDefault("preparationTime", "10 min").toString(),
                body.getOrDefault("calories", "").toString(),
                body.getOrDefault("ingredients", "").toString(),
                body.getOrDefault("spiceLevel", "Medium").toString()
        );
        return ResponseEntity.ok(ownerService.toFoodMap(f));
    }

    @PutMapping("/{canteenId}/menu/{foodId}")
    public ResponseEntity<Map<String, Object>> updateFood(@PathVariable int canteenId,
                                           @PathVariable int foodId,
                                           @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ownerService.toFoodMap(ownerService.updateFood(canteenId, foodId, body)));
    }

    @PutMapping("/{canteenId}/menu/{foodId}/price")
    public ResponseEntity<Map<String, Object>> updatePrice(@PathVariable int canteenId,
                                             @PathVariable int foodId,
                                             @RequestBody Map<String, Object> body) {
        int newPrice = Integer.parseInt(body.get("price").toString());
        return ResponseEntity.ok(ownerService.toFoodMap(ownerService.updatePrice(canteenId, foodId, newPrice)));
    }

    @PutMapping("/{canteenId}/menu/{foodId}/availability")
    public ResponseEntity<Map<String, Object>> changeAvailability(@PathVariable int canteenId,
                                                    @PathVariable int foodId,
                                                    @RequestBody Map<String, Object> body) {
        boolean available = Boolean.parseBoolean(body.get("available").toString());
        return ResponseEntity.ok(ownerService.toFoodMap(ownerService.changeAvailability(canteenId, foodId, available)));
    }

    @GetMapping("/{canteenId}/revenue")
    public ResponseEntity<Map<String, Object>> getRevenue(@PathVariable int canteenId) {
        return ResponseEntity.ok(ownerService.getRevenue(canteenId));
    }

    @GetMapping("/{canteenId}/revenue/{date}")
    public ResponseEntity<Map<String, Object>> getRevenueByDate(@PathVariable int canteenId, @PathVariable String date) {
        return ResponseEntity.ok(ownerService.getRevenueByDate(canteenId, date));
    }

    @GetMapping("/{canteenId}/revenue-range")
    public ResponseEntity<Map<String, Object>> getRevenueByRange(@PathVariable int canteenId,
                                                                  @RequestParam String from,
                                                                  @RequestParam String to) {
        return ResponseEntity.ok(ownerService.getRevenueByRange(canteenId, from, to));
    }

    @GetMapping("/{canteenId}/orders/count")
    public ResponseEntity<Map<String, Object>> getOrderCount(@PathVariable int canteenId) {
        return ResponseEntity.ok(ownerService.getTotalOrderCount(canteenId));
    }

    @GetMapping("/{canteenId}/orders")
    public ResponseEntity<List<Map<String, Object>>> viewOrders(@PathVariable int canteenId) {
        return ResponseEntity.ok(ownerService.viewOrders(canteenId));
    }

    @PutMapping("/{canteenId}/orders/deliver")
    public ResponseEntity<Map<String, Object>> markDelivered(@PathVariable int canteenId,
                                                              @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ownerService.markDelivered(canteenId, body.get("pickupCode")));
    }

    @DeleteMapping("/{canteenId}/menu/{foodId}")
    public ResponseEntity<Map<String, String>> removeFood(@PathVariable int canteenId, @PathVariable int foodId) {
        ownerService.removeFood(canteenId, foodId);
        return ResponseEntity.ok(Map.of("message", "Food item removed successfully!"));
    }

    @GetMapping("/{canteenId}/orders/range")
    public ResponseEntity<List<Map<String, Object>>> getOrdersByDateRange(@PathVariable int canteenId,
                                                                           @RequestParam String from,
                                                                           @RequestParam String to) {
        return ResponseEntity.ok(ownerService.getOrdersByDateRange(canteenId, from, to));
    }
}
