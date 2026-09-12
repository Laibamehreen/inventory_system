package org.inventory.config;

import lombok.RequiredArgsConstructor;
import org.inventory.entity.Product;
import org.inventory.entity.Role;
import org.inventory.entity.Sale;
import org.inventory.entity.User;
import org.inventory.repository.ProductRepository;
import org.inventory.repository.SaleRepository;
import org.inventory.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DummyDataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (productRepository.count() < 100) {
            System.out.println("Existing data is too small, wiping and initializing HEFTY dummy data...");
            saleRepository.deleteAll();
            productRepository.deleteAll();
            
            Random random = new Random();

            // 1. Create Users
            User owner = userRepository.findByUsername("owner")
                    .orElseGet(() -> {
                        User newOwner = User.builder()
                                .username("owner")
                                .password(passwordEncoder.encode("password"))
                                .role(Role.OWNER)
                                .enabled(true)
                                .build();
                        return userRepository.save(newOwner);
                    });

            List<User> allUsers = new ArrayList<>();
            allUsers.add(owner);

            for (int i = 1; i <= 10; i++) {
                final String uName = "sales_" + i;
                User salesUser = userRepository.findByUsername(uName).orElseGet(() -> {
                    User u = User.builder()
                            .username(uName)
                            .password(passwordEncoder.encode("password"))
                            .role(Role.SALES_USER)
                            .enabled(true)
                            .build();
                    return userRepository.save(u);
                });
                allUsers.add(salesUser);
            }

            // 2. Create Products (~100 products)
            String[] brands = {"TechPro", "Quantum", "Nexus", "Cyber", "Aero", "Pulse", "Zenith", "Apex", "Vanguard", "Nova"};
            String[] items = {"Mouse", "Keyboard", "Monitor", "Headphones", "Microphone", "Webcam", "Chair", "Desk", "Cable", "Charger", "Laptop Stand", "Mousepad", "Speaker", "SSD", "RAM"};
            
            List<Product> products = new ArrayList<>();
            int skuCounter = 1000;
            
            for (String brand : brands) {
                for (String item : items) {
                    // Only generate 100 products out of 150 possible combinations
                    if (products.size() >= 100) break;
                    
                    String name = brand + " " + item;
                    String sku = "SKU-" + (skuCounter++);
                    
                    // Random price between 10.00 and 500.00
                    double price = 10.0 + (490.0 * random.nextDouble());
                    // Random stock count between 50 and 1000
                    int count = 50 + random.nextInt(950);

                    products.add(Product.builder()
                            .name(name)
                            .sku(sku)
                            .price(BigDecimal.valueOf(price))
                            .count(count)
                            .build());
                }
            }

            products = productRepository.saveAll(products);

            // 3. Create Sales (~10,000 sales across the last 24 months)
            List<Sale> salesBatch = new ArrayList<>();
            int currentYear = LocalDateTime.now().getYear();
            int currentMonth = LocalDateTime.now().getMonthValue();
            
            int totalSalesCount = 0;

            System.out.println("Generating dummy sales...");
            for (int monthOffset = 24; monthOffset >= 0; monthOffset--) {
                int targetMonth = currentMonth - monthOffset;
                int targetYear = currentYear;
                
                while (targetMonth <= 0) {
                    targetMonth += 12;
                    targetYear--;
                }

                // 200-600 sales per month
                int numSales = 200 + random.nextInt(400);
                
                for (int i = 0; i < numSales; i++) {
                    Product p = products.get(random.nextInt(products.size()));
                    User u = allUsers.get(random.nextInt(allUsers.size()));
                    int quantity = 1 + random.nextInt(10);
                    
                    // Random day in the month (assume 28 to be safe)
                    int day = 1 + random.nextInt(27);
                    int hour = 8 + random.nextInt(12);
                    int minute = random.nextInt(60);

                    LocalDateTime saleDate = LocalDateTime.of(targetYear, targetMonth, day, hour, minute);

                    Sale sale = Sale.builder()
                            .product(p)
                            .user(u)
                            .quantity(quantity)
                            .unitPrice(p.getPrice())
                            .totalPrice(p.getPrice().multiply(new BigDecimal(quantity)))
                            .saleDate(saleDate)
                            .build();

                    salesBatch.add(sale);
                    
                    // Batch saving to prevent OutOfMemory and speed up insertion
                    if (salesBatch.size() >= 1000) {
                        saleRepository.saveAll(salesBatch);
                        totalSalesCount += salesBatch.size();
                        salesBatch.clear();
                    }
                }
            }
            
            if (!salesBatch.isEmpty()) {
                saleRepository.saveAll(salesBatch);
                totalSalesCount += salesBatch.size();
            }

            System.out.println("HEFTY Dummy data initialization complete!");
            System.out.println("Users: " + allUsers.size());
            System.out.println("Products: " + products.size());
            System.out.println("Sales: " + totalSalesCount);
        }
    }
}
