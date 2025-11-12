package com.quickcommerce.smartsearch.service;

import com.quickcommerce.smartsearch.model.*;
import com.quickcommerce.smartsearch.repository.jpa.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class DataInitializationService implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializationService.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SearchService searchService;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            logger.info("Initializing sample data...");
            initializeSampleData();
            logger.info("Sample data initialization completed");
        } else {
            logger.info("Sample data already exists, skipping initialization");
        }
    }

    private void initializeSampleData() {
        // Create categories
        Category electronics = createCategory("Electronics", "electronics", null);
        Category smartphones = createCategory("Smartphones", "smartphones", electronics);
        Category laptops = createCategory("Laptops", "laptops", electronics);
        Category headphones = createCategory("Headphones", "headphones", electronics);
        
        Category fashion = createCategory("Fashion", "fashion", null);
        Category menClothing = createCategory("Men's Clothing", "men-clothing", fashion);
        Category womenClothing = createCategory("Women's Clothing", "women-clothing", fashion);
        
        Category home = createCategory("Home & Kitchen", "home-kitchen", null);
        Category appliances = createCategory("Appliances", "appliances", home);
        
        Category books = createCategory("Books", "books", null);
        Category fiction = createCategory("Fiction", "fiction", books);
        Category nonFiction = createCategory("Non-Fiction", "non-fiction", books);

        // Create brands
        Brand apple = createBrand("Apple", "apple");
        Brand samsung = createBrand("Samsung", "samsung");
        Brand xiaomi = createBrand("Xiaomi", "xiaomi");
        Brand oneplus = createBrand("OnePlus", "oneplus");
        Brand dell = createBrand("Dell", "dell");
        Brand hp = createBrand("HP", "hp");
        Brand sony = createBrand("Sony", "sony");
        Brand bose = createBrand("Bose", "bose");
        Brand nike = createBrand("Nike", "nike");
        Brand adidas = createBrand("Adidas", "adidas");
        Brand lg = createBrand("LG", "lg");

        // Create products
        createSmartphones(smartphones, apple, samsung, xiaomi, oneplus);
        createLaptops(laptops, apple, dell, hp);
        createHeadphones(headphones, apple, sony, bose);
        createClothing(menClothing, womenClothing, nike, adidas);
        createAppliances(appliances, lg, samsung);
        createBooks(fiction, nonFiction);

        // Create sample users
        createSampleUsers();

        // Index all products for search
        List<Product> allProducts = productRepository.findAll();
        searchService.bulkIndexProducts(allProducts);
    }

    private Category createCategory(String name, String slug, Category parent) {
        Category category = new Category(name, slug, parent);
        category.setActive(true);
        category.setFeatured(parent == null); // Root categories are featured
        return categoryRepository.save(category);
    }

    private Brand createBrand(String name, String slug) {
        Brand brand = new Brand(name, slug);
        brand.setActive(true);
        brand.setFeatured(true);
        return brandRepository.save(brand);
    }

    private void createSmartphones(Category category, Brand apple, Brand samsung, Brand xiaomi, Brand oneplus) {
        // iPhone products
        createProduct("iPhone 15 Pro", "IPHONE15PRO", category, apple, 
                new BigDecimal("999.99"), new BigDecimal("949.99"),
                "Latest iPhone with A17 Pro chip and titanium design",
                Arrays.asList("smartphone", "ios", "premium", "5g"),
                createAttributes("Storage", "128GB", "Color", "Natural Titanium", "RAM", "8GB"));

        createProduct("iPhone 15", "IPHONE15", category, apple, 
                new BigDecimal("799.99"), new BigDecimal("749.99"),
                "iPhone 15 with Dynamic Island and 48MP camera",
                Arrays.asList("smartphone", "ios", "camera", "5g"),
                createAttributes("Storage", "128GB", "Color", "Blue", "RAM", "6GB"));

        // Samsung products
        createProduct("Samsung Galaxy S24 Ultra", "GALAXYS24ULTRA", category, samsung, 
                new BigDecimal("1199.99"), new BigDecimal("1099.99"),
                "Premium Android smartphone with S Pen and 200MP camera",
                Arrays.asList("smartphone", "android", "premium", "s-pen", "5g"),
                createAttributes("Storage", "256GB", "Color", "Titanium Gray", "RAM", "12GB"));

        createProduct("Samsung Galaxy S24", "GALAXYS24", category, samsung, 
                new BigDecimal("799.99"), new BigDecimal("749.99"),
                "Flagship Android smartphone with AI features",
                Arrays.asList("smartphone", "android", "ai", "5g"),
                createAttributes("Storage", "128GB", "Color", "Marble Gray", "RAM", "8GB"));

        // Xiaomi products
        createProduct("Xiaomi 14 Pro", "XIAOMI14PRO", category, xiaomi, 
                new BigDecimal("699.99"), new BigDecimal("649.99"),
                "High-performance smartphone with Leica cameras",
                Arrays.asList("smartphone", "android", "camera", "performance", "5g"),
                createAttributes("Storage", "256GB", "Color", "Black", "RAM", "12GB"));

        // OnePlus products
        createProduct("OnePlus 12", "ONEPLUS12", category, oneplus, 
                new BigDecimal("799.99"), new BigDecimal("749.99"),
                "Never Settle flagship with Hasselblad cameras",
                Arrays.asList("smartphone", "android", "performance", "camera", "5g"),
                createAttributes("Storage", "256GB", "Color", "Silky Black", "RAM", "12GB"));
    }

    private void createLaptops(Category category, Brand apple, Brand dell, Brand hp) {
        // MacBook products
        createProduct("MacBook Pro 16-inch M3", "MACBOOKPRO16M3", category, apple, 
                new BigDecimal("2499.99"), new BigDecimal("2399.99"),
                "Professional laptop with M3 chip and Liquid Retina XDR display",
                Arrays.asList("laptop", "macbook", "professional", "m3", "retina"),
                createAttributes("Processor", "M3 Pro", "RAM", "18GB", "Storage", "512GB SSD", "Screen", "16-inch"));

        createProduct("MacBook Air 15-inch M3", "MACBOOKAIR15M3", category, apple, 
                new BigDecimal("1299.99"), new BigDecimal("1199.99"),
                "Thin and light laptop with M3 chip and all-day battery",
                Arrays.asList("laptop", "macbook", "portable", "m3", "lightweight"),
                createAttributes("Processor", "M3", "RAM", "8GB", "Storage", "256GB SSD", "Screen", "15-inch"));

        // Dell products
        createProduct("Dell XPS 13", "DELLXPS13", category, dell, 
                new BigDecimal("999.99"), new BigDecimal("899.99"),
                "Premium ultrabook with InfinityEdge display",
                Arrays.asList("laptop", "ultrabook", "windows", "premium", "portable"),
                createAttributes("Processor", "Intel i7", "RAM", "16GB", "Storage", "512GB SSD", "Screen", "13.4-inch"));

        // HP products
        createProduct("HP Spectre x360", "HPSPECTREX360", category, hp, 
                new BigDecimal("1199.99"), new BigDecimal("1099.99"),
                "2-in-1 convertible laptop with OLED display",
                Arrays.asList("laptop", "2-in-1", "convertible", "oled", "touchscreen"),
                createAttributes("Processor", "Intel i7", "RAM", "16GB", "Storage", "1TB SSD", "Screen", "13.5-inch OLED"));
    }

    private void createHeadphones(Category category, Brand apple, Brand sony, Brand bose) {
        // Apple products
        createProduct("AirPods Pro (2nd generation)", "AIRPODSPRO2", category, apple, 
                new BigDecimal("249.99"), new BigDecimal("199.99"),
                "Wireless earbuds with Active Noise Cancellation",
                Arrays.asList("earbuds", "wireless", "anc", "spatial-audio"),
                createAttributes("Type", "In-ear", "Connectivity", "Bluetooth 5.3", "Battery", "6 hours + 24 hours case"));

        createProduct("AirPods Max", "AIRPODSMAX", category, apple, 
                new BigDecimal("549.99"), new BigDecimal("479.99"),
                "Over-ear headphones with high-fidelity audio",
                Arrays.asList("headphones", "over-ear", "premium", "anc", "spatial-audio"),
                createAttributes("Type", "Over-ear", "Connectivity", "Bluetooth 5.0", "Battery", "20 hours"));

        // Sony products
        createProduct("Sony WH-1000XM5", "SONYWH1000XM5", category, sony, 
                new BigDecimal("399.99"), new BigDecimal("349.99"),
                "Industry-leading noise canceling headphones",
                Arrays.asList("headphones", "wireless", "anc", "premium", "travel"),
                createAttributes("Type", "Over-ear", "Connectivity", "Bluetooth 5.2", "Battery", "30 hours"));

        // Bose products
        createProduct("Bose QuietComfort 45", "BOSEQC45", category, bose, 
                new BigDecimal("329.99"), new BigDecimal("279.99"),
                "Comfortable noise cancelling headphones",
                Arrays.asList("headphones", "wireless", "anc", "comfortable", "travel"),
                createAttributes("Type", "Over-ear", "Connectivity", "Bluetooth 5.1", "Battery", "24 hours"));
    }

    private void createClothing(Category menCategory, Category womenCategory, Brand nike, Brand adidas) {
        // Nike Men's products
        createProduct("Nike Air Max 270", "NIKEAIRMAX270M", menCategory, nike, 
                new BigDecimal("150.00"), new BigDecimal("120.00"),
                "Men's lifestyle shoes with Max Air unit",
                Arrays.asList("shoes", "sneakers", "lifestyle", "air-max", "men"),
                createAttributes("Size", "US 10", "Color", "Black/White", "Material", "Mesh/Synthetic"));

        createProduct("Nike Dri-FIT T-Shirt", "NIKEDRIFITTEE", menCategory, nike, 
                new BigDecimal("25.00"), new BigDecimal("20.00"),
                "Men's training t-shirt with moisture-wicking technology",
                Arrays.asList("t-shirt", "training", "dri-fit", "men", "activewear"),
                createAttributes("Size", "L", "Color", "Navy", "Material", "100% Polyester"));

        // Adidas products
        createProduct("Adidas Ultraboost 22", "ADIDASULTRABOOST22", menCategory, adidas, 
                new BigDecimal("180.00"), new BigDecimal("144.00"),
                "Men's running shoes with Boost midsole",
                Arrays.asList("shoes", "running", "boost", "men", "performance"),
                createAttributes("Size", "US 10", "Color", "Core Black", "Material", "Primeknit"));
    }

    private void createAppliances(Category category, Brand lg, Brand samsung) {
        // LG products
        createProduct("LG French Door Refrigerator", "LGFRENCHDOOR", category, lg, 
                new BigDecimal("1899.99"), new BigDecimal("1699.99"),
                "Smart French door refrigerator with InstaView technology",
                Arrays.asList("refrigerator", "french-door", "smart", "instaview", "energy-efficient"),
                createAttributes("Capacity", "28 cu ft", "Color", "Stainless Steel", "Features", "InstaView, Smart Diagnosis"));

        // Samsung products
        createProduct("Samsung Front Load Washer", "SAMSUNGFRONTLOAD", category, samsung, 
                new BigDecimal("899.99"), new BigDecimal("799.99"),
                "High-efficiency front load washing machine with steam",
                Arrays.asList("washer", "front-load", "steam", "energy-efficient", "smart"),
                createAttributes("Capacity", "4.5 cu ft", "Color", "White", "Features", "Steam, Smart Control"));
    }

    private void createBooks(Category fiction, Category nonFiction) {
        // Fiction books
        createProduct("The Seven Husbands of Evelyn Hugo", "SEVENHUSBANDS", fiction, null, 
                new BigDecimal("16.99"), new BigDecimal("12.99"),
                "A captivating novel about a reclusive Hollywood icon",
                Arrays.asList("fiction", "romance", "hollywood", "bestseller"),
                createAttributes("Author", "Taylor Jenkins Reid", "Pages", "400", "Format", "Paperback"));

        createProduct("Where the Crawdads Sing", "CRAWDADSSING", fiction, null, 
                new BigDecimal("15.99"), new BigDecimal("11.99"),
                "A mystery and coming-of-age story set in the marshes",
                Arrays.asList("fiction", "mystery", "coming-of-age", "nature"),
                createAttributes("Author", "Delia Owens", "Pages", "384", "Format", "Paperback"));

        // Non-fiction books
        createProduct("Atomic Habits", "ATOMICHABITS", nonFiction, null, 
                new BigDecimal("18.99"), new BigDecimal("14.99"),
                "An easy and proven way to build good habits and break bad ones",
                Arrays.asList("self-help", "productivity", "habits", "personal-development"),
                createAttributes("Author", "James Clear", "Pages", "320", "Format", "Hardcover"));
    }

    private Product createProduct(String name, String sku, Category category, Brand brand, 
                                 BigDecimal price, BigDecimal discountedPrice, String description,
                                 List<String> tags, Map<String, String> attributes) {
        Product product = new Product(name, sku, category, brand, price);
        product.setDescription(description);
        product.setDiscountedPrice(discountedPrice);
        product.setStockQuantity(100);
        product.setAvailable(true);
        product.setRating(4.0 + Math.random()); // Random rating between 4.0 and 5.0
        product.setReviewCount((int) (Math.random() * 1000) + 50);
        product.setViewCount((long) (Math.random() * 10000) + 100);
        product.setPurchaseCount((long) (Math.random() * 1000) + 10);
        product.setClickCount((long) (Math.random() * 5000) + 50);
        product.setDeliveryTimeMinutes(15 + (int) (Math.random() * 45)); // 15-60 minutes
        product.setTags(tags);
        product.setAttributes(attributes);
        product.setFeatured(Math.random() > 0.7); // 30% chance of being featured
        product.setTrending(Math.random() > 0.8); // 20% chance of being trending
        
        // Calculate conversion rate
        if (product.getClickCount() > 0) {
            double conversionRate = (double) product.getPurchaseCount() / product.getClickCount();
            product.setConversionRate(conversionRate);
        }
        
        return productRepository.save(product);
    }

    private Map<String, String> createAttributes(String... keyValuePairs) {
        Map<String, String> attributes = new HashMap<>();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            if (i + 1 < keyValuePairs.length) {
                attributes.put(keyValuePairs[i], keyValuePairs[i + 1]);
            }
        }
        return attributes;
    }

    private void createSampleUsers() {
        User user1 = new User("john.doe@example.com", "John", "Doe");
        user1.setCity("Mumbai");
        user1.setState("Maharashtra");
        user1.setCountry("India");
        user1.setPincode("400001");
        userRepository.save(user1);

        User user2 = new User("jane.smith@example.com", "Jane", "Smith");
        user2.setCity("Delhi");
        user2.setState("Delhi");
        user2.setCountry("India");
        user2.setPincode("110001");
        userRepository.save(user2);

        User user3 = new User("bob.wilson@example.com", "Bob", "Wilson");
        user3.setCity("Bangalore");
        user3.setState("Karnataka");
        user3.setCountry("India");
        user3.setPincode("560001");
        userRepository.save(user3);
    }
}