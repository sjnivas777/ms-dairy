package com.msdairy.config;

import com.msdairy.entity.Category;
import com.msdairy.entity.PaymentSettings;
import com.msdairy.entity.Role;
import com.msdairy.entity.User;
import com.msdairy.repository.CategoryRepository;
import com.msdairy.repository.PaymentSettingsRepository;
import com.msdairy.repository.RoleRepository;
import com.msdairy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PaymentSettingsRepository paymentSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@msdairy.com}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@123}")
    private String adminPassword;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
                          CategoryRepository categoryRepository, PaymentSettingsRepository paymentSettingsRepository,
                          PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.paymentSettingsRepository = paymentSettingsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Roles
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) roleRepository.save(Role.builder().name("ROLE_ADMIN").build());
        if (roleRepository.findByName("ROLE_CUSTOMER").isEmpty()) roleRepository.save(Role.builder().name("ROLE_CUSTOMER").build());

        // Admin user
        if (!userRepository.existsByEmail(adminEmail)) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            User admin = User.builder()
                    .fullName("MS Dairy Admin").email(adminEmail).phone("9999999999")
                    .password(passwordEncoder.encode(adminPassword)).address("MS Dairy Head Office")
                    .role(adminRole).blocked(false).build();
            userRepository.save(admin);
        }

        // Payment settings row
        if (paymentSettingsRepository.findTopByOrderByIdAsc().isEmpty()) {
            PaymentSettings ps = new PaymentSettings();
            ps.setUpiId("msdairy@upi");
            ps.setQrImageUrl("/uploads/qr/upi-qr.png");
            ps.setInstructions("Scan the QR code using any UPI app, pay the exact amount, then upload the payment screenshot for verification.");
            ps.setCodEnabled(true);
            paymentSettingsRepository.save(ps);
        }

        // Default categories if none
        if (categoryRepository.count() == 0) {
            List.of("Fresh Milk", "Curd", "Butter", "Ghee", "Paneer", "Cheese", "Buttermilk", "Milk Sweets", "Other Dairy Products")
                    .forEach(n -> {
                        Category c = new Category();
                        c.setName(n);
                        c.setSlug(n.toLowerCase().replaceAll("[^a-z0-9]+", "-"));
                        categoryRepository.save(c);
                    });
        }
    }
}
