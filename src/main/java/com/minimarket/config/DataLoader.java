package com.minimarket.config;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Carga datos semilla al iniciar la aplicacion (base de datos H2 en memoria).
 *
 * <p>Sin estos datos, la base arranca vacia y no seria posible <b>autenticarse
 * ni validar los endpoints</b> documentados en Swagger UI y Postman. Se crea el
 * conjunto minimo que refleja la estructura organizativa de MiniMarket Plus:</p>
 * <ul>
 *   <li>Cuatro roles del negocio: <code>ROLE_ADMIN</code> (gerente),
 *       <code>ROLE_CAJERO</code>, <code>ROLE_BODEGUERO</code> (reponedor) y
 *       <code>ROLE_CLIENTE</code>, con sus usuarios de ejemplo (contrasena
 *       cifrada con BCrypt) para probar la autorizacion basada en roles.</li>
 *   <li>Categorias y productos de ejemplo para probar las consultas GET y
 *       satisfacer la relacion Producto -&gt; Categoria (FK obligatoria).</li>
 * </ul>
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UsuarioRepository usuarioRepository,
                      RolRepository rolRepository,
                      CategoriaRepository categoriaRepository,
                      ProductoRepository productoRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Evita duplicar los datos si la aplicacion se reinicia con datos persistidos.
        if (usuarioRepository.findByUsername("admin").isPresent()) {
            return;
        }

        // --- Roles del negocio (RBAC) ---
        Rol admin = crearRol("ROLE_ADMIN");
        Rol cajero = crearRol("ROLE_CAJERO");
        Rol bodeguero = crearRol("ROLE_BODEGUERO");
        Rol cliente = crearRol("ROLE_CLIENTE");

        // --- Usuarios de ejemplo (uno por rol) ---
        crearUsuario("admin", "admin123", Set.of(admin));
        crearUsuario("cajero", "cajero123", Set.of(cajero));
        crearUsuario("bodeguero", "bodega123", Set.of(bodeguero));
        crearUsuario("cliente", "cliente123", Set.of(cliente));

        // --- Catalogo de ejemplo (categorias + productos de MiniMarket Plus) ---
        Categoria bebidas = crearCategoria("Bebidas");
        Categoria abarrotes = crearCategoria("Abarrotes");
        Categoria limpieza = crearCategoria("Limpieza");

        crearProducto("Agua Mineral 1L", 890.0, 50, bebidas);
        crearProducto("Bebida Cola 1.5L", 1490.0, 40, bebidas);
        crearProducto("Arroz Grado 1 - 1Kg", 1290.0, 80, abarrotes);
        crearProducto("Fideos Spaghetti 400g", 990.0, 60, abarrotes);
        crearProducto("Detergente Liquido 1L", 3990.0, 25, limpieza);
    }

    private Rol crearRol(String nombre) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        return rolRepository.save(rol);
    }

    private void crearUsuario(String username, String password, Set<Rol> roles) {
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(password)); // BCrypt
        usuario.setRoles(roles);
        usuarioRepository.save(usuario);
    }

    private Categoria crearCategoria(String nombre) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return categoriaRepository.save(categoria);
    }

    private void crearProducto(String nombre, Double precio, Integer stock, Categoria categoria) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setCategoria(categoria);
        productoRepository.save(producto);
    }
}
