package com.canteen.controller;

import com.canteen.model.Student;
import com.canteen.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // POST /api/student/register
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        studentService.register(
                body.get("name"),
                body.get("rollNo"),
                body.get("email"),
                body.get("phone"),
                body.get("password")
        );
        return ResponseEntity.ok(Map.of("message", "Registration Successful! Now login."));
    }

    // POST /api/student/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        Student s = studentService.login(body.get("rollNo"), body.get("password"));
        return ResponseEntity.ok(Map.of(
                "message", "Login Successful! Welcome, " + s.getName(),
                "name", s.getName(),
                "rollNo", s.getRollNo()
        ));
    }

    // GET /api/student/canteens  → View Canteens
    @GetMapping("/canteens")
    public ResponseEntity<List<Map<String, Object>>> listCanteens() {
        return ResponseEntity.ok(studentService.listCanteens());
    }

    // POST /api/student/canteens/{canteenId}/rate  → Rate Canteen
    @PostMapping("/canteens/{canteenId}/rate")
    public ResponseEntity<Map<String, Object>> rateCanteen(@PathVariable int canteenId,
                                                            @RequestBody Map<String, Object> body) {
        int rating = Integer.parseInt(body.get("rating").toString());
        return ResponseEntity.ok(studentService.rateCanteen(canteenId, rating));
    }

    // GET /api/student/canteens/{canteenId}/menu  → View Available Menu
    @GetMapping("/canteens/{canteenId}/menu")
    public ResponseEntity<List<Map<String, Object>>> getMenu(@PathVariable int canteenId) {
        return ResponseEntity.ok(studentService.getAvailableMenu(canteenId));
    }

    // POST /api/student/order  → Place Order
    @PostMapping("/order")
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody Map<String, Object> body) {
        String rollNo = body.get("rollNo").toString();
        int canteenId = Integer.parseInt(body.get("canteenId").toString());

        @SuppressWarnings("unchecked")
        List<Integer> foodIds = (List<Integer>) body.get("foodIds");
        @SuppressWarnings("unchecked")
        List<Integer> quantities = (List<Integer>) body.get("quantities");

        String paymentMode = body.get("paymentMode").toString();
        String upiId = body.containsKey("upiId") ? body.get("upiId").toString() : "";

        return ResponseEntity.ok(studentService.placeOrder(rollNo, canteenId, foodIds, quantities, paymentMode, upiId));
    }

    // GET /api/student/orders/{rollNo}  → Order History
    @GetMapping("/orders/{rollNo}")
    public ResponseEntity<List<Map<String, Object>>> getOrderHistory(@PathVariable String rollNo) {
        return ResponseEntity.ok(studentService.getOrderHistory(rollNo));
    }

    // POST /api/student/orders/{orderId}/rate  → Rate Order
    @PostMapping("/orders/{orderId}/rate")
    public ResponseEntity<Map<String, Object>> rateOrder(@PathVariable int orderId,
                                                         @RequestBody Map<String, Object> body) {
        int rating = Integer.parseInt(body.get("rating").toString());
        String comment = body.containsKey("comment") ? body.get("comment").toString() : "";
        return ResponseEntity.ok(studentService.rateOrder(orderId, rating, comment));
    }

    // POST /api/student/canteens/{canteenId}/foods/{foodId}/rate  → Rate Food
    @PostMapping("/canteens/{canteenId}/foods/{foodId}/rate")
    public ResponseEntity<Map<String, Object>> rateFood(@PathVariable int canteenId,
                                                        @PathVariable int foodId,
                                                        @RequestBody Map<String, Object> body) {
        int rating = Integer.parseInt(body.get("rating").toString());
        return ResponseEntity.ok(studentService.rateFood(canteenId, foodId, rating));
    }
}
