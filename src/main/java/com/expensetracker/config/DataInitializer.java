package com.expensetracker.config;

import com.expensetracker.entity.Category;
import com.expensetracker.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public DataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        List<String> defaultCategories = List.of(
                "Food", "Transportation", "Shopping", "Utilities",
                "Education", "Healthcare", "Entertainment", "Miscellaneous"
        );

        for (String name : defaultCategories) {
            categoryRepository.findByName(name).orElseGet(() -> categoryRepository.save(new Category(name)));
        }
    }
}
