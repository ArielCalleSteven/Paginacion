package ec.edu.ups.icc.fundamentos01.bootstrap;

import ec.edu.ups.icc.fundamentos01.categories.entities.CategoryEntity;
import ec.edu.ups.icc.fundamentos01.categories.repositories.CategoryRepository;
import ec.edu.ups.icc.fundamentos01.products.entities.ProductEntity;
import ec.edu.ups.icc.fundamentos01.products.repositories.ProductRepository;
import ec.edu.ups.icc.fundamentos01.security.models.RoleEntity;
import ec.edu.ups.icc.fundamentos01.security.models.RoleName;
import ec.edu.ups.icc.fundamentos01.security.repository.RoleRepository;
import ec.edu.ups.icc.fundamentos01.users.entities.UserEntity;
import ec.edu.ups.icc.fundamentos01.users.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final RoleRepository roleRepo;          // NUEVO: Para roles
    private final PasswordEncoder passwordEncoder;  // NUEVO: Para encriptar claves

    public DataInitializer(UserRepository userRepo, 
                           CategoryRepository categoryRepo, 
                           ProductRepository productRepo,
                           RoleRepository roleRepo,
                           PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
        this.productRepo = productRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("⚡ INICIANDO CARGA DE DATOS (SEGURIDAD + PRODUCTOS)...");

        // 1. ASEGURAR ROLES (Paso Crítico para Login)
        RoleEntity roleUser = createRoleIfNotFound(RoleName.ROLE_USER, "Usuario estándar");
        RoleEntity roleAdmin = createRoleIfNotFound(RoleName.ROLE_ADMIN, "Administrador");
        createRoleIfNotFound(RoleName.ROLE_MODERATOR, "Moderador");

        // 2. CREAR ADMIN (Si no existe)
        if (!userRepo.existsByEmail("admin@correo.com")) {
            UserEntity admin = new UserEntity();
            admin.setName("Super Admin");
            admin.setEmail("admin@correo.com");
            admin.setPassword(passwordEncoder.encode("admin123")); // ¡ENCRIPTADO!
            
            Set<RoleEntity> roles = new HashSet<>();
            roles.add(roleAdmin);
            roles.add(roleUser);
            admin.setRoles(roles); // Asignar roles
            
            userRepo.save(admin);
            System.out.println(">>> Usuario ADMIN creado: admin@correo.com / admin123");
        }

        // 3. CARGA MASIVA DE PRODUCTOS (Tu código adaptado)
        if (productRepo.count() < 1000) {
            
            // 3.1. Crear 5 Usuarios "Normales" para ser dueños de productos
            List<UserEntity> users = new ArrayList<>();
            for (int i = 1; i <= 5; i++) {
                // Verificar si ya existe para no duplicar error
                if (!userRepo.existsByEmail("user" + i + "@test.com")) {
                    UserEntity u = new UserEntity();
                    u.setName("Usuario Test " + i);
                    u.setEmail("user" + i + "@test.com");
                    u.setPassword(passwordEncoder.encode("12345")); // ¡ENCRIPTADO!
                    
                    Set<RoleEntity> userRoles = new HashSet<>();
                    userRoles.add(roleUser);
                    u.setRoles(userRoles); // ¡IMPORTANTE: ASIGNAR ROL!

                    users.add(userRepo.save(u));
                }
            }
            
            // Si ya existían los usuarios, los cargamos de la base para usarlos abajo
            if (users.isEmpty()) {
                users = userRepo.findAll();
            }

            // 3.2. Crear Categorías
            List<CategoryEntity> categories = new ArrayList<>();
            String[] catNames = {"Tecnología", "Hogar", "Deportes", "Libros", "Ropa"};
            for (String name : catNames) {
                // Buscar si existe, si no crear
                // (Simplificado: asumimos que si productos < 1000, creamos categorías)
                if (categoryRepo.count() < 5) {
                    CategoryEntity c = new CategoryEntity();
                    c.setName(name);
                    c.setDescription("Descripcion de " + name);
                    categories.add(categoryRepo.save(c));
                }
            }
            if (categories.isEmpty()) categories = categoryRepo.findAll();

            // 3.3. Generar 1000 Productos
            List<ProductEntity> products = new ArrayList<>();
            Random random = new Random();

            for (int i = 1; i <= 1000; i++) {
                ProductEntity p = new ProductEntity();
                String tipo = List.of("Laptop", "Mouse", "Teclado", "Monitor", "Celular").get(random.nextInt(5));
                p.setName(tipo + " Modelo " + i); 
                p.setDescription("Descripción generada para el producto " + i);
                
                double price = 10 + (5000 - 10) * random.nextDouble();
                p.setPrice(Math.round(price * 100.0) / 100.0);
                
                p.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(365))); 
                p.setUpdatedAt(LocalDateTime.now());

                // Asignar dueño aleatorio (de los que tienen ROL asignado)
                if (!users.isEmpty()) {
                    p.setOwner(users.get(random.nextInt(users.size())));
                }

                Set<CategoryEntity> prodCats = new HashSet<>();
                if (!categories.isEmpty()) {
                    prodCats.add(categories.get(random.nextInt(categories.size())));
                    p.setCategories(prodCats);
                }

                products.add(p);
                
                if (i % 100 == 0) {
                    productRepo.saveAll(products);
                    products.clear();
                    System.out.println("   -> Cargados " + i + " productos...");
                }
            }
            if (!products.isEmpty()) {
                productRepo.saveAll(products);
            }
            System.out.println("✅ ¡CARGA MASIVA COMPLETA! Productos y Seguridad listos.");
        }
    }

    private RoleEntity createRoleIfNotFound(RoleName name, String description) {
        Optional<RoleEntity> roleOpt = roleRepo.findByName(name);
        if (roleOpt.isEmpty()) {
            RoleEntity role = new RoleEntity();
            role.setName(name);
            role.setDescription(description);
            return roleRepo.save(role);
        }
        return roleOpt.get();
    }
}