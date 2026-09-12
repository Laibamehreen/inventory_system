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
import org.springframework.context.annotation.Profile;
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

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            System.out.println("No products found, initializing dummy data...");

            // Get owner user
            User owner = userRepository.findByUsername("owner")
                    .orElseGet(() -> {
                        // Create one if it doesn't exist for some reason
                        User newOwner = User.builder()
                                .username("owner")
                                .password("$2a$10$w09P2rFw3Q8LpS6/C600m.oR3/O3tBq.tHqJ0319rV1y3iQoGzYVy") // "password" encoded, depends on system but let's assume it's created or we can fetch it
                                .role(Role.OWNER)
                                .enabled(true)
                                .build();
                        return userRepository.save(newOwner);
                    });

            // 1. Create Products
            List<Product> products = new ArrayList<>();
            products.add(createProduct("Wireless Mouse", "MOU-001", "29.99", 150));
            products.add(createProduct("Mechanical Keyboard", "KEY-002", "89.99", 50));
            products.add(createProduct("27-inch Monitor", "MON-003", "249.99", 30));
            products.add(createProduct("USB-C Hub", "HUB-004", "45.00", 200));
            products.add(createProduct("Noise Cancelling Headphones", "HDP-005", "199.99", 75));
            products.add(createProduct("Ergonomic Chair", "CHR-006", "350.00", 20));

            productRepository.saveAll(products);

            // 2. Create Sales
            Random random = new Random();
            int currentYear = LocalDateTime.now().getYear();
            int currentMonth = LocalDateTime.now().getMonthValue();

            List<Sale> sales = new ArrayList<>();

            // Distribute sales across the last 6 months (or up to current month)
            for (int month = Math.max(1, currentMonth - 5); month <= currentMonth; month++) {
                // Generate 15-30 sales per month
                int numSales = 15 + random.nextInt(15);
                
                for (int i = 0; i < numSales; i++) {
                    Product p = products.get(random.nextInt(products.size()));
                    int quantity = 1 + random.nextInt(5);
                    
                    // Generate a random day in the month (assuming 28 days to be safe)
                    int day = 1 + random.nextInt(27);
                    // Random time
                    int hour = 9 + random.nextInt(9);
                    int minute = random.nextInt(60);

                    LocalDateTime saleDate = LocalDateTime.of(currentYear, month, day, hour, minute);

                    Sale sale = Sale.builder()
                            .product(p)
                            .user(owner)
                            .quantity(quantity)
                            .unitPrice(p.getPrice())
                            .totalPrice(p.getPrice().multiply(new BigDecimal(quantity)))
                            .saleDate(saleDate)
                            .build();

                    sales.add(sale);
                }
            }

            saleRepository.saveAll(sales);
            System.out.println("Dummy data initialization complete! Created " + products.size() + " products and " + sales.size() + " sales.");
        }
    }

    private Product createProduct(String name, String sku, String price, int count) {
        return Product.builder()
                .name(name)
                .sku(sku)
                .price(new BigDecimal(price))
                .count(count)
                .build();
    }
}
