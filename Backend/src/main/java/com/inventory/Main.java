package com.inventory;

import com.inventory.service.UserService;
import com.inventory.util.DBUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Main implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private DBUtil dbUtil;

    public static void main(String[] args) {
        System.setProperty("spring.devtools.restart.enabled", "false");
        System.setProperty("spring.output.ansi.enabled", "ALWAYS");
        
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🏭 INVENTORY MANAGEMENT SYSTEM STARTING...");
        System.out.println("=".repeat(60));
        
        // Test database connection
        try {
            if (dbUtil.testConnection()) {
                System.out.println("✅ Database connection successful!");
            } else {
                System.out.println("⚠️  Database connection failed. Using H2 in-memory database.");
            }
        } catch (Exception e) {
            System.out.println("⚠️  Database connection failed. Using H2 in-memory database.");
        }
        
        // Create default admin user if none exists
        try {
            userService.createDefaultAdminUser();
            System.out.println("✅ Default admin user initialized");
            System.out.println("   Username: admin | Password: admin123");
        } catch (Exception e) {
            System.out.println("ℹ️  Admin user already exists");
        }
        
        System.out.println("=".repeat(60));
        System.out.println("🚀 WEB APPLICATION READY!");
        System.out.println("🌐 Server running on: http://localhost:8080/api");
        System.out.println("=".repeat(60));
    }

    @Bean
    public CommandLineRunner demo() {
        return args -> {
            // This method can be used for initial data setup if needed
        };
    }
}
