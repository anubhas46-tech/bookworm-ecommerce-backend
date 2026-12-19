package com.capstone.ecommerce.config;

import com.capstone.ecommerce.entity.*;
import com.capstone.ecommerce.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final GiftPointRepository giftPointRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoryRepository categoryRepository,
                           BrandRepository brandRepository,
                           BookRepository bookRepository,
                           UserRepository userRepository,
                           AddressRepository addressRepository,
                           GiftPointRepository giftPointRepository,
                           CartRepository cartRepository,
                           OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.giftPointRepository = giftPointRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        // 1. Categories matching Wireframe (Self-help, Fiction, Thriller, Science Fiction, Romance, Children's, Tech)
        Category catSelfHelp = categoryRepository.save(new Category("Self-help", "Personal development, focus, productivity and lifelong learning"));
        Category catFiction = categoryRepository.save(new Category("Fiction", "Contemporary fiction, drama, love and compelling stories"));
        Category catThriller = categoryRepository.save(new Category("Mystery & Thriller", "Mystery, psychological thrillers, and suspense"));
        Category catSciFi = categoryRepository.save(new Category("Science Fiction", "Space exploration, futuristic tech, and speculative fiction"));
        Category catChildren = categoryRepository.save(new Category("Children's", "Heartwarming stories and adventures for young readers"));
        Category catTech = categoryRepository.save(new Category("Computer Science & AI", "System architecture, cloud native, and AI/ML"));

        // 2. Brands / Publishers
        Brand brandHarper = brandRepository.save(new Brand("HarperCollins", "USA"));
        Brand brandPenguin = brandRepository.save(new Brand("Penguin Random House", "UK"));
        Brand brandSimon = brandRepository.save(new Brand("Simon & Schuster", "USA"));
        Brand brandScholastic = brandRepository.save(new Brand("Scholastic", "USA"));
        Brand brandOreilly = brandRepository.save(new Brand("O'Reilly Media", "USA"));
        Brand brandManning = brandRepository.save(new Brand("Manning Publications", "USA"));

        // 3. Books matching UI Mockup (Recommended, Bestsellers, New Launches)
        // Recommended for You
        Book b1 = bookRepository.save(new Book(
                "The Art of Focus",
                "Arjun Patel",
                "978-0143127741",
                BigDecimal.valueOf(399.00),
                "Practical guide to mastering focus and boosting productivity every day in a distracted world.",
                50,
                "linear-gradient(135deg, #f87171, #dc2626)",
                BigDecimal.valueOf(4.9),
                3,
                catSelfHelp,
                brandHarper
        ));

        Book b2 = bookRepository.save(new Book(
                "The Art of Learning",
                "Raj Patel",
                "978-0743277464",
                BigDecimal.valueOf(259.00),
                "Master the mindset and methods for effective lifelong learning, habit building, and mental clarity.",
                45,
                "linear-gradient(135deg, #ef4444, #b91c1c)",
                BigDecimal.valueOf(4.8),
                3,
                catSelfHelp,
                brandPenguin
        ));

        Book b3 = bookRepository.save(new Book(
                "The Path to Success",
                "James Wright",
                "978-1501111105",
                BigDecimal.valueOf(359.00),
                "A practical guide to achieving personal and professional goals with clarity, discipline, and confidence.",
                40,
                "linear-gradient(135deg, #0d9488, #0f766e)",
                BigDecimal.valueOf(4.9),
                2,
                catSelfHelp,
                brandSimon
        ));

        // Bestsellers this Month
        Book b4 = bookRepository.save(new Book(
                "The Midnight Hour",
                "James Adams",
                "978-0385547345",
                BigDecimal.valueOf(299.00),
                "A haunting tale of a man's journey into the shadows of a forgotten past and a chilling night.",
                35,
                "linear-gradient(135deg, #1e3a8a, #0f172a)",
                BigDecimal.valueOf(4.7),
                3,
                catThriller,
                brandHarper
        ));

        Book b5 = bookRepository.save(new Book(
                "Beneath the Stars",
                "Jessica Martin",
                "978-1984818324",
                BigDecimal.valueOf(499.00),
                "A heartwarming love story where two souls discover who they truly need under the starlit sky.",
                25,
                "linear-gradient(135deg, #701a75, #4c0519)",
                BigDecimal.valueOf(4.8),
                2,
                catFiction,
                brandPenguin
        ));

        Book b6 = bookRepository.save(new Book(
                "The Final Frontier",
                "Laura Mitchell",
                "978-0593135204",
                BigDecimal.valueOf(359.00),
                "A thrilling deep-space mission to unlock secrets that will change humanity's destiny forever.",
                30,
                "linear-gradient(135deg, #1e293b, #0369a1)",
                BigDecimal.valueOf(4.9),
                4,
                catSciFi,
                brandSimon
        ));

        // New Launches
        Book b7 = bookRepository.save(new Book(
                "Joy of Minimalism",
                "Daniel Reed",
                "978-0143130727",
                BigDecimal.valueOf(149.00),
                "Declutter your life to uncover peace, clarity, purpose, and lasting everyday joy.",
                60,
                "linear-gradient(135deg, #eab308, #ca8a04)",
                BigDecimal.valueOf(4.6),
                2,
                catSelfHelp,
                brandHarper
        ));

        Book b8 = bookRepository.save(new Book(
                "The Vanishing House",
                "Clara Nelson",
                "978-1250178602",
                BigDecimal.valueOf(99.00),
                "A chilling mystery unfolds within a remote house that disappears with the morning fog.",
                40,
                "linear-gradient(135deg, #115e59, #134e4a)",
                BigDecimal.valueOf(4.5),
                3,
                catThriller,
                brandPenguin
        ));

        Book b9 = bookRepository.save(new Book(
                "The Lost Kitten",
                "Emily Parker",
                "978-1338714081",
                BigDecimal.valueOf(339.00),
                "A heartwarming tale of courage, friendship, and a feline adventure through the magical garden.",
                50,
                "linear-gradient(135deg, #f97316, #ea580c)",
                BigDecimal.valueOf(4.9),
                2,
                catChildren,
                brandScholastic
        ));

        // AI & Cloud Books
        Book b10 = bookRepository.save(new Book(
                "Designing Data-Intensive Applications",
                "Martin Kleppmann",
                "978-1449373320",
                BigDecimal.valueOf(599.00),
                "The definitive guide to the architecture of reliable, scalable, and maintainable data systems.",
                35,
                "linear-gradient(135deg, #2563eb, #1e40af)",
                BigDecimal.valueOf(4.9),
                3,
                catTech,
                brandOreilly
        ));

        Book b11 = bookRepository.save(new Book(
                "Building Microservices (2nd Edition)",
                "Sam Newman",
                "978-1492034025",
                BigDecimal.valueOf(549.00),
                "Designing, deploying, and managing modern microservices architectures in enterprise cloud systems.",
                28,
                "linear-gradient(135deg, #4f46e5, #3730a3)",
                BigDecimal.valueOf(4.8),
                2,
                catTech,
                brandOreilly
        ));

        // 4. Default Seed User (Alice Johnson)
        User testUser = new User("Alice Johnson", "alice@example.com", passwordEncoder.encode("SecureP@ssw0rd!"));
        testUser = userRepository.save(testUser);

        // 5. User Address
        Address defaultAddress = new Address(
                testUser,
                "Alice Johnson",
                "100 Innovation Way, Suite 400",
                "Austin",
                "TX",
                "78701",
                "USA",
                "+1-512-555-0144",
                true
        );
        addressRepository.save(defaultAddress);

        Address secondaryAddress = new Address(
                testUser,
                "Alice Johnson (Home)",
                "452 Riverside Drive",
                "Austin",
                "TX",
                "78704",
                "USA",
                "+1-512-555-0145",
                false
        );
        addressRepository.save(secondaryAddress);

        // 6. User Gift Points Account (500 welcome points)
        giftPointRepository.save(new GiftPointAccount(testUser, 500));

        // 7. User Cart
        Cart userCart = cartRepository.save(new Cart(testUser));

        // 8. Sample Past Order for "Buy In Again" and "Recommendations" demonstration
        Order sampleOrder = new Order();
        sampleOrder.setOrderNumber("ORD-BW-2026-001");
        sampleOrder.setUser(testUser);
        sampleOrder.setDeliveryAddress(defaultAddress);
        sampleOrder.setOrderDate(LocalDateTime.now().minusDays(1)); // Placed 24 hours ago (eligible for 48h cancellation test)
        sampleOrder.setStatus(Order.OrderStatus.CONFIRMED);
        sampleOrder.setSubtotal(b1.getPrice());
        sampleOrder.setTaxAmount(b1.getPrice().multiply(BigDecimal.valueOf(0.08)));
        sampleOrder.setTotalAmount(sampleOrder.getSubtotal().add(sampleOrder.getTaxAmount()));
        sampleOrder.setPaymentMethod("CREDIT_CARD");
        sampleOrder.setTentativeDeliveryDate(LocalDate.now().plusDays(3));
        sampleOrder = orderRepository.save(sampleOrder);

        OrderItem item1 = new OrderItem(sampleOrder, b1, 1, b1.getPrice());
        orderItemRepository.save(item1);
    }
}
