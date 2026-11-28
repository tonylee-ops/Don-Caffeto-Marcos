package com.example.caffeto.config;

import java.util.List;

/**
 * Carta real de Don Caffeto (precios en soles con IGV incluido).
 * Es la misma carta que se usa en el proyecto del curso JavaScript Avanzado.
 */
public final class CartaDonCaffeto {

    private CartaDonCaffeto() {}

    public record CategoriaCarta(String nombre, String descripcion) {}

    public record ItemCarta(String nombre, String descripcion, String precio, int stock, CategoriaCarta categoria) {}

    public static final CategoriaCarta CAFE = new CategoriaCarta("Café y cacao", "Calientes: café, cacao e infusiones");
    public static final CategoriaCarta FRIO = new CategoriaCarta("Bebidas frías", "Cold brew, frappés, limonadas y jugos");
    public static final CategoriaCarta COMIDAS = new CategoriaCarta("Comidas", "Alitas, salchipapas, hamburguesas y piqueos");
    public static final CategoriaCarta DULCES = new CategoriaCarta("Waffles y frutas", "Waffles artesanales y ensaladas de frutas");

    public static final List<CategoriaCarta> CATEGORIAS = List.of(CAFE, FRIO, COMIDAS, DULCES);

    public static final List<ItemCarta> PRODUCTOS = List.of(
            new ItemCarta("Café DonCaffeto", "Esencia básica de café con carácter y aroma intenso.", "4.00", 80, CAFE),
            new ItemCarta("Expreso", "Shot intenso de café de Chanchamayo.", "5.00", 60, CAFE),
            new ItemCarta("Capuchino", "Expreso, leche vaporizada y abundante espuma.", "6.00", 50, CAFE),
            new ItemCarta("Latte", "Expreso suave con bastante leche.", "7.00", 50, CAFE),
            new ItemCarta("Mocaccino", "Expreso con cacao y leche.", "8.00", 40, CAFE),
            new ItemCarta("Chocolate caliente", "Cacao de la selva central con leche.", "8.00", 40, CAFE),
            new ItemCarta("Leche con canela", "Leche caliente aromatizada con canela.", "8.00", 30, CAFE),
            new ItemCarta("Té frutado", "Infusión de frutas.", "8.00", 25, CAFE),
            new ItemCarta("Té de frutos rojos", "Infusión de frutos rojos.", "8.00", 25, CAFE),
            new ItemCarta("Infusión de hierbas", "Anís, manzanilla o té.", "4.00", 60, CAFE),
            new ItemCarta("Ice latte", "Latte con hielo.", "7.00", 30, FRIO),
            new ItemCarta("Affogato", "Bola de helado bañada con expreso.", "8.00", 20, FRIO),
            new ItemCarta("Capuchino frío", "Capuchino batido con hielo.", "8.00", 25, FRIO),
            new ItemCarta("Cold brew de naranja", "Café infusionado en frío con naranja.", "8.00", 20, FRIO),
            new ItemCarta("Cold brew de maracuyá", "Café infusionado en frío con maracuyá.", "8.00", 20, FRIO),
            new ItemCarta("Cold brew de café", "Café infusionado en frío, solo.", "7.00", 20, FRIO),
            new ItemCarta("Frappé de café", "Café helado batido con crema.", "8.00", 30, FRIO),
            new ItemCarta("Frappé de Oreo", "Frappé con galleta Oreo.", "8.00", 25, FRIO),
            new ItemCarta("Milkshake de lúcuma", "Batido de leche y helado de lúcuma.", "9.00", 20, FRIO),
            new ItemCarta("Limonada clásica", "Limón, hielo y azúcar.", "7.00", 40, FRIO),
            new ItemCarta("Limonada de coco", "Limonada frozen con crema de coco.", "9.00", 25, FRIO),
            new ItemCarta("Jugo de papaya", "Jugo natural de papaya.", "7.00", 25, FRIO),
            new ItemCarta("Jugo tropical", "Papaya y naranja.", "8.00", 25, FRIO),
            new ItemCarta("Alitas clásicas", "Alitas crocantes con papas fritas.", "15.00", 30, COMIDAS),
            new ItemCarta("Alitas acevichadas", "Alitas bañadas en salsa acevichada, con papas.", "16.00", 25, COMIDAS),
            new ItemCarta("Alitas BBQ", "Alitas en salsa barbacoa, con papas.", "16.00", 25, COMIDAS),
            new ItemCarta("Salchipapa clásica", "Papas fritas y salchicha con cremas.", "9.00", 40, COMIDAS),
            new ItemCarta("Salchipapa a lo pobre", "Con plátano y huevo frito.", "11.00", 30, COMIDAS),
            new ItemCarta("Salchipapa chanchamaina", "Con huevo, plátano y cecina.", "13.00", 25, COMIDAS),
            new ItemCarta("Hamburguesa clásica", "Hamburguesa de carne con papas al hilo.", "8.00", 30, COMIDAS),
            new ItemCarta("Hamburguesa royal", "Con queso, huevo y jamón.", "12.00", 25, COMIDAS),
            new ItemCarta("Hamburguesa a lo pobre", "Con plátano y huevo frito.", "13.00", 20, COMIDAS),
            new ItemCarta("Choripán", "Pan con chorizo y cremas.", "9.00", 25, COMIDAS),
            new ItemCarta("Sándwich selvático", "Pan brochado y tostado, con cremas.", "9.00", 20, COMIDAS),
            new ItemCarta("Sándwich mixto", "Jamón y queso en pan tostado.", "8.00", 20, COMIDAS),
            new ItemCarta("Suprema royal", "Suprema de pollo con papas y ensalada.", "11.00", 15, COMIDAS),
            new ItemCarta("Yuca con cecina", "Yuca frita con cecina de la selva.", "11.00", 20, COMIDAS),
            new ItemCarta("Piqueo chanchamaino", "Con chorizo, plátano, huevo frito y cecina.", "17.00", 15, COMIDAS),
            new ItemCarta("Canastas selváticas", "Con palta, plátano bellaco frito y cecina.", "12.00", 15, COMIDAS),
            new ItemCarta("Tequeños de casa", "Tequeños con crema de guacamole.", "12.00", 20, COMIDAS),
            new ItemCarta("Combo para dos", "6 tequeños, 4 alitas, 6 patacones, cecina, chorizo y papas.", "39.00", 4, COMIDAS),
            new ItemCarta("Waffle clásico", "Con chocolate, leche condensada o miel.", "9.00", 20, DULCES),
            new ItemCarta("Waffle con plátano", "Waffle artesanal con plátano.", "10.00", 20, DULCES),
            new ItemCarta("Waffle frutado", "Waffle con frutas de estación.", "16.00", 3, DULCES),
            new ItemCarta("Waffle con helado", "Waffle con bola de helado.", "12.00", 15, DULCES),
            new ItemCarta("Ensalada de frutas mediana", "Frutas frescas con miel o yogurt.", "8.00", 20, DULCES),
            new ItemCarta("Ensalada especial", "Con yogurt, cereal y frutos de temporada.", "10.00", 15, DULCES),
            new ItemCarta("Ensalada poderosa", "Con bola de helado, cereal y miel.", "15.00", 10, DULCES)
    );
}
