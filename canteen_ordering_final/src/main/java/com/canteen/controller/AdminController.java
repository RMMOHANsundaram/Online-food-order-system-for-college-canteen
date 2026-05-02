package com.canteen.controller;

import com.canteen.model.Canteen;
import com.canteen.model.Food;
import com.canteen.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // POST /api/admin/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        adminService.verifyAdmin(body.get("username"), body.get("password"));
        return ResponseEntity.ok(Map.of("message", "Admin login successful!"));
    }

    // POST /api/admin/canteens  → Add Canteen
    @PostMapping("/canteens")
    public ResponseEntity<Map<String, Object>> addCanteen(@RequestBody Map<String, Object> body) {
        int id = body.containsKey("id") && body.get("id") != null && !body.get("id").toString().isBlank()
                ? Integer.parseInt(body.get("id").toString()) : 0;
        String name = body.getOrDefault("name", "").toString();
        String ownerPassword = body.getOrDefault("ownerPassword", "").toString();
        Canteen c = adminService.addCanteen(id, name, ownerPassword);
        return ResponseEntity.ok(adminService.toCanteenMap(c));
    }

    // GET /api/admin/canteens  → Canteen List
    @GetMapping("/canteens")
    public ResponseEntity<List<Map<String, Object>>> getCanteens() {
        return ResponseEntity.ok(adminService.getCanteenList());
    }

    // GET /api/admin/canteens/{id}/menu  → Menu List by Canteen
    @GetMapping("/canteens/{id}/menu")
    public ResponseEntity<List<Map<String, Object>>> getMenu(@PathVariable int id) {
        return ResponseEntity.ok(adminService.getMenuByCanteen(id));
    }

    // DELETE /api/admin/canteens/{id}  → Remove Canteen
    @DeleteMapping("/canteens/{id}")
    public ResponseEntity<Map<String, String>> removeCanteen(@PathVariable int id) {
        adminService.removeCanteen(id);
        return ResponseEntity.ok(Map.of("message", "Canteen removed successfully!"));
    }

    // PUT /api/admin/canteens/{canteenId}/menu/{foodId}/availability  → Change Food Availability
    @PutMapping("/canteens/{canteenId}/menu/{foodId}/availability")
    public ResponseEntity<Map<String, Object>> changeFoodAvailability(@PathVariable int canteenId,
                                                        @PathVariable int foodId,
                                                        @RequestBody Map<String, Object> body) {
        boolean available = Boolean.parseBoolean(body.get("available").toString());
        return ResponseEntity.ok(adminService.toFoodMap(adminService.changeFoodAvailability(canteenId, foodId, available)));
    }

    // DELETE /api/admin/canteens/{canteenId}/menu/{foodId}  → Remove Food
    @DeleteMapping("/canteens/{canteenId}/menu/{foodId}")
    public ResponseEntity<Map<String, String>> removeFood(@PathVariable int canteenId,
                                                           @PathVariable int foodId) {
        adminService.removeFood(canteenId, foodId);
        return ResponseEntity.ok(Map.of("message", "Food item removed successfully!"));
    }

    // PUT /api/admin/canteens/{id}/contact  → Update Canteen Contact Details
    @PutMapping("/canteens/{id}/contact")
    public ResponseEntity<Map<String, Object>> updateCanteenContact(@PathVariable int id,
                                                         @RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String email = body.get("email");
        return ResponseEntity.ok(adminService.toCanteenMap(adminService.updateCanteenContact(id, phone, email)));
    }

    // GET /api/admin/students  → View All Students/Users
    @GetMapping("/students")
    public ResponseEntity<List<Map<String, Object>>> getAllStudents() {
        return ResponseEntity.ok(adminService.getAllStudents());
    }

    // GET /api/admin/revenue  → Total Revenue across all canteens
    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> getTotalRevenue() {
        return ResponseEntity.ok(adminService.getTotalRevenue());
    }

    // GET /api/admin/orders  → All orders across all canteens
    @GetMapping("/orders")
    public ResponseEntity<List<Map<String, Object>>> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    @GetMapping("/revenue-range")
    public ResponseEntity<Map<String, Object>> getRevenueByRange(@RequestParam String from, @RequestParam String to) {
        return ResponseEntity.ok(adminService.getRevenueByRange(from, to));
    }
}
