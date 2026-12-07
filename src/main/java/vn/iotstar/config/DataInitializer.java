package vn.iotstar.config;

import java.util.Date;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedGraphqlData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() > 0) {
                return;
            }
            Category laptop = categoryRepository.save(new Category(null, "Laptop", "fa-laptop", null));
            Category phone = categoryRepository.save(new Category(null, "Điện thoại", "fa-mobile-screen", null));
            Category accessory = categoryRepository.save(new Category(null, "Phụ kiện", "fa-headphones", null));
            Category tablet = categoryRepository.save(new Category(null, "Máy tính bảng", "fa-tablet-screen-button", null));
            Category watch = categoryRepository.save(new Category(null, "Đồng hồ thông minh", "fa-clock", null));

            productRepository.save(new Product(null, "Chuột không dây Logitech M331", 80, 350000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Logitech+M331",
                    "Chuột silent không dây, pin 18 tháng", 5, new Date(), (short) 1, accessory));
            productRepository.save(new Product(null, "Tai nghe Sony WH-CH520", 45, 1190000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Sony+WH-CH520",
                    "Tai nghe Bluetooth pin 50 giờ", 10, new Date(), (short) 1, accessory));
            productRepository.save(new Product(null, "Bàn phím cơ Keychron K2", 30, 1890000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Keychron+K2",
                    "Layout 75%, Bluetooth 5.1, Gateron Brown", 0, new Date(), (short) 1, accessory));
            productRepository.save(new Product(null, "Apple Watch SE 2024", 25, 5990000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Watch+SE",
                    "Theo dõi nhịp tim, chống nước 50m", 5, new Date(), (short) 1, watch));
            productRepository.save(new Product(null, "Redmi Note 14 Pro", 40, 7490000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Redmi+Note+14",
                    "Màn hình AMOLED 120Hz, sạc nhanh 67W", 8, new Date(), (short) 1, phone));
            productRepository.save(new Product(null, "iPad Gen 10 64GB", 22, 9290000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=iPad+Gen+10",
                    "Chip A14 Bionic, màn hình 10.9 inch Liquid Retina", 5, new Date(), (short) 1, tablet));
            productRepository.save(new Product(null, "Samsung Galaxy Tab S9 FE", 18, 10990000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Tab+S9+FE",
                    "Kèm bút S-Pen, kháng nước IP68", 10, new Date(), (short) 1, tablet));
            productRepository.save(new Product(null, "Asus VivoBook 15", 16, 14990000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=VivoBook+15",
                    "Core i5 Gen 13, RAM 16GB, SSD 512GB", 7, new Date(), (short) 1, laptop));
            productRepository.save(new Product(null, "Samsung Galaxy S24", 28, 17990000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=Galaxy+S24",
                    "Galaxy AI, camera tele 3x, màn hình Dynamic AMOLED", 5, new Date(), (short) 1, phone));
            productRepository.save(new Product(null, "MacBook Air M3 13 inch", 14, 26990000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=MacBook+Air+M3",
                    "Chip Apple M3, 16GB RAM, pin 18 giờ", 3, new Date(), (short) 1, laptop));
            productRepository.save(new Product(null, "iPhone 16 Pro 256GB", 20, 31990000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=iPhone+16+Pro",
                    "Khung Titan, chip A18 Pro, camera 48MP", 2, new Date(), (short) 1, phone));
            productRepository.save(new Product(null, "ThinkPad X1 Carbon Gen 12", 10, 38900000,
                    "https://placehold.co/320x200/e2e8f0/1e293b?text=ThinkPad+X1",
                    "Core Ultra 7, trọng lượng 1.09kg, chuẩn quân đội", 0, new Date(), (short) 1, laptop));
        };
    }
}
