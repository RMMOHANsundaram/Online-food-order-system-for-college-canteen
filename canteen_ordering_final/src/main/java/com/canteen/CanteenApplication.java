package com.canteen;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import com.canteen.model.Canteen;
import com.canteen.repository.CanteenRepository;
import com.canteen.repository.FoodRepository;

@SpringBootApplication
public class CanteenApplication {
    public static void main(String[] args) {
        SpringApplication.run(CanteenApplication.class, args);
    }

    @Bean
    @Profile("!test")
    @Transactional
    public CommandLineRunner initData(CanteenRepository canteenRepo, FoodRepository foodRepo) {
        return args -> {
            // Create default canteen if not exists
            if (canteenRepo.count() == 0) {
                Canteen canteen = new Canteen(1, "canteen", "123");
                canteen = canteenRepo.save(canteen);

                // Add default foods with categories
                



            }
        };
    }
}
