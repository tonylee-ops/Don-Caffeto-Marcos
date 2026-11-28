package com.example.caffeto.config;

import com.example.caffeto.model.Categoria;
import com.example.caffeto.model.Mesa;
import com.example.caffeto.model.Producto;
import com.example.caffeto.model.Rol;
import com.example.caffeto.repository.CategoriaRepository;
import com.example.caffeto.repository.MesaRepository;
import com.example.caffeto.repository.ProductoRepository;
import com.example.caffeto.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Prepara la base de datos al iniciar: usuarios iniciales y la carta real de Don Caffeto.
 * La carta se carga una sola vez (si todavía no existe la categoría "Café y cacao").
 */
@Component
public class DataInitializer implements CommandLineRunner {

    /** Categorías de la primera versión de demostración y la categoría real a la que pasan sus productos. */
    private static final Map<String, CartaDonCaffeto.CategoriaCarta> CATEGORIAS_ANTIGUAS = Map.of(
            "Cafés", CartaDonCaffeto.CAFE,
            "Infusiones", CartaDonCaffeto.CAFE,
            "Postres", CartaDonCaffeto.DULCES);

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioService usuarioService;
    private final JdbcTemplate jdbcTemplate;
    private final MesaRepository mesaRepository;

    public DataInitializer(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                           UsuarioService usuarioService, JdbcTemplate jdbcTemplate, MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioService = usuarioService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        // La primera versión creó la columna rol como ENUM('ADMIN','CAJERO'). Se pasa a texto
        // para admitir los roles MESERO y COCINERO. Si ya es texto, la sentencia no cambia nada.
        jdbcTemplate.execute("ALTER TABLE usuarios MODIFY rol VARCHAR(20) NOT NULL");

        // Usuarios iniciales: se crean solo si no existen. Cambie sus contraseñas después del primer ingreso.
        usuarioService.crearSiNoExiste("Administrador Don Caffeto", "admin", "admin123", Rol.ADMIN);
        usuarioService.crearSiNoExiste("Cajero de turno", "cajero", "cajero123", Rol.CAJERO);
        usuarioService.crearSiNoExiste("Mesero de turno", "mesero", "mesero123", Rol.MESERO);
        usuarioService.crearSiNoExiste("Cocinero de turno", "cocinero", "cocinero123", Rol.COCINERO);

        if (categoriaRepository.findByNombreIgnoreCase(CartaDonCaffeto.CAFE.nombre()).isEmpty()) {
            cargarCartaReal();
        }
        if (mesaRepository.count() == 0) {
            cargarMesas();
        }
    }

    /**
     * Mesas según el plano del local (el mismo del proyecto de JavaScript Avanzado).
     * Cada número es la capacidad de la mesa; 0 es pasillo.
     */
    private void cargarMesas() {
        int[][] salon = {{2, 2, 0, 4, 4}, {2, 2, 0, 4, 6}, {0, 0, 0, 0, 0}, {2, 4, 0, 2, 2}};
        int[][] terraza = {{4, 0, 4, 0, 4}, {0, 0, 0, 0, 0}, {2, 0, 2, 0, 6}};
        int numero = 1;
        for (int[] fila : salon) {
            for (int capacidad : fila) {
                if (capacidad > 0) mesaRepository.save(new Mesa(numero++, "Salón", capacidad));
            }
        }
        for (int[] fila : terraza) {
            for (int capacidad : fila) {
                if (capacidad > 0) mesaRepository.save(new Mesa(numero++, "Terraza", capacidad));
            }
        }
    }

    private void cargarCartaReal() {
        // 1. Categorías de la carta
        Map<CartaDonCaffeto.CategoriaCarta, Categoria> categorias = new HashMap<>();
        for (CartaDonCaffeto.CategoriaCarta c : CartaDonCaffeto.CATEGORIAS) {
            Categoria categoria = categoriaRepository.findByNombreIgnoreCase(c.nombre())
                    .orElseGet(() -> categoriaRepository.save(new Categoria(c.nombre(), c.descripcion())));
            categorias.put(c, categoria);
        }

        // 2. Productos existentes por nombre (para no duplicar los que ya están, como el chocolate caliente)
        Map<String, Producto> existentes = new HashMap<>();
        for (Producto p : productoRepository.findAllConCategoria()) {
            existentes.put(p.getNombre().toLowerCase(), p);
        }

        // 3. Productos de la carta: se crean o se actualizan con el precio y la categoría reales
        Set<String> nombresCarta = new java.util.HashSet<>();
        for (CartaDonCaffeto.ItemCarta item : CartaDonCaffeto.PRODUCTOS) {
            nombresCarta.add(item.nombre().toLowerCase());
            Producto p = existentes.get(item.nombre().toLowerCase());
            if (p == null) {
                p = new Producto();
                p.setNombre(item.nombre());
                p.setStock(item.stock());
            }
            p.setDescripcion(item.descripcion());
            p.setPrecio(new BigDecimal(item.precio()));
            p.setCategoria(categorias.get(item.categoria()));
            p.setActivo(true);
            productoRepository.save(p);
        }

        // 4. Productos de la demostración que no están en la carta: se desactivan (sus ventas se conservan)
        //    y pasan a la categoría real equivalente para poder eliminar las categorías antiguas.
        for (Producto p : existentes.values()) {
            if (nombresCarta.contains(p.getNombre().toLowerCase())) {
                continue;
            }
            CartaDonCaffeto.CategoriaCarta destino = CATEGORIAS_ANTIGUAS.get(p.getCategoria().getNombre());
            if (destino != null) {
                p.setCategoria(categorias.get(destino));
                p.setActivo(false);
                productoRepository.save(p);
            }
        }

        // 5. Categorías antiguas que quedaron vacías
        for (String nombre : CATEGORIAS_ANTIGUAS.keySet()) {
            categoriaRepository.findByNombreIgnoreCase(nombre).ifPresent(c -> {
                if (productoRepository.countByCategoriaId(c.getId()) == 0) {
                    categoriaRepository.delete(c);
                }
            });
        }
    }
}
