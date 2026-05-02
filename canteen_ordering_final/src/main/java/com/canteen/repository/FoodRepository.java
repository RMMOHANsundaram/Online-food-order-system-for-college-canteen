package com.canteen.repository;

import com.canteen.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FoodRepository extends JpaRepository<Food, Integer> {
    List<Food> findByCanteenId(int canteenId);
    Optional<Food> findByCanteenIdAndFoodId(int canteenId, int foodId);
}
