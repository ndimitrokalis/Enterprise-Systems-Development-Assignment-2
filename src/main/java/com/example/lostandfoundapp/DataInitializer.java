package com.example.lostandfoundapp;

import com.example.lostandfoundapp.entities.Category;
import com.example.lostandfoundapp.entities.User;
import com.example.lostandfoundapp.repositories.CategoryRepository;
import com.example.lostandfoundapp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {

        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("1234");
            admin.setEmail("admin@gov.net");
            admin.setFullName("System Administrator");
            admin.setPhone("6987654321");
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }

        if (categoryRepository.count() == 0) {
            Category electronics = new Category();
            electronics.setCategoryName("Electronics");
            electronics.setDescription("Phones, laptops, tablets, etc.");
            categoryRepository.save(electronics);

            Category documents = new Category();
            documents.setCategoryName("Documents");
            documents.setDescription("IDs, passports, certificates, etc.");
            categoryRepository.save(documents);

            Category clothing = new Category();
            clothing.setCategoryName("Clothing");
            clothing.setDescription("Jackets, bags, accessories, etc.");
            categoryRepository.save(clothing);

            Category keys = new Category();
            keys.setCategoryName("Keys");
            keys.setDescription("House keys, car keys, etc.");
            categoryRepository.save(keys);

            Category pets = new Category();
            pets.setCategoryName("Pets");
            pets.setDescription("Lost or found pets");
            categoryRepository.save(pets);

            Category other = new Category();
            other.setCategoryName("Other");
            other.setDescription("Miscellaneous items");
            categoryRepository.save(other);
        }
    }
}