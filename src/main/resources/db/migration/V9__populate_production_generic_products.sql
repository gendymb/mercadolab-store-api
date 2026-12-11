-- ======================================
-- MIGRACIÓN V9: REVISADA - Insertar Productos Genéricos Agrupados por Tipo
-- ======================================

-- 1. CREAR UNA TABLA TEMPORAL PARA DEFINIR EL MAPEO GENÉRICO
CREATE TEMP TABLE generic_product_map AS
SELECT
    p.name AS product_name,
    p.subcategory_id,
    CASE
        -- Agrupación de Comida
        WHEN p.name ILIKE '%Aceite%' THEN 'Aceite Comestible'
        WHEN p.name ILIKE '%Aderezo%' THEN 'Aderezo'
        WHEN p.name ILIKE '%AJO TROCEADO%' THEN 'Ajo Troceado'
        WHEN p.name ILIKE '%Arroz%' THEN 'Arroz'
        WHEN p.name ILIKE '%AZUCAR%' THEN 'Azúcar'
        WHEN p.name ILIKE '%Biskiato%' THEN 'Biskiato'
        WHEN p.name ILIKE '%BOCA LOKA%' THEN 'Boca Loka Golosina'
        WHEN p.name ILIKE '%Bombones%' THEN 'Bombones'
        WHEN p.name ILIKE '%BORELLO%' THEN 'Borello Golosina'
        WHEN p.name ILIKE '%BRAWO Infinity%' THEN 'Brawo Infinity Golosina'
        WHEN p.name ILIKE '%CAFE%' THEN 'Café'
        WHEN p.name ILIKE '%Caldo%' THEN 'Cubito de Caldo'
        WHEN p.name ILIKE '%Caramelo%' THEN 'Caramelos'
        WHEN p.name ILIKE '%Carne CERDO%' THEN 'Carne de Cerdo Fresca'
        WHEN p.name ILIKE '%CARRO CHOCO%' THEN 'Carro Choco Golosina'
        WHEN p.name ILIKE '%Cerdo SOLOMILLO%' THEN 'Solomillo de Cerdo'
        WHEN p.name ILIKE '%Chicle%' THEN 'Chicle'
        WHEN p.name ILIKE '%CHIPIRRINES%' THEN 'Chipirrines Snack'
        WHEN p.name ILIKE '%CHOCO MOSA%' THEN 'Choco Mosa Golosina'
        WHEN p.name ILIKE '%Chorizo%' THEN 'Chorizo'
        WHEN p.name ILIKE '%Chupa Chupa%' THEN 'Chupa Chupa'
        WHEN p.name ILIKE '%CODITOS%' THEN 'Pasta Coditos'
        WHEN p.name ILIKE '%COPA CHOCOLATE%' THEN 'Copa Chocolate Golosina'
        WHEN p.name ILIKE '%CREMA COCOA%' THEN 'Crema de Cocoa'
        WHEN p.name ILIKE '%CREMA PORLEO%' THEN 'Crema Porleo'
        WHEN p.name ILIKE '%Crocantina%' THEN 'Crocantina Golosina'
        WHEN p.name ILIKE '%CROQUETAS VIMA%' THEN 'Croquetas Vima'
        WHEN p.name ILIKE '%Cuadrito de Pollo%' THEN 'Cubito de Pollo'
        WHEN p.name ILIKE '%Cuadritos de Res%' THEN 'Cubito de Res'
        WHEN p.name ILIKE '%Dona BRAWO%' OR p.name ILIKE '%Donut%' THEN 'Donut/Dona'
        WHEN p.name ILIKE '%Freegells%' THEN 'Freegells Caramelo'
        WHEN p.name ILIKE '%Frijol Negro%' THEN 'Frijol Negro'
        WHEN p.name ILIKE '%Galleta%' THEN 'Galletas Varias' -- Agrupación amplia de galletas
        WHEN p.name ILIKE '%GOMITAS%' THEN 'Gomitas'
        WHEN p.name ILIKE '%Harina Trigo%' OR p.name ILIKE '%HARINA DE TRIGO%' THEN 'Harina de Trigo'
        WHEN p.name ILIKE '%HUEVITO CHOCO SORPRESA%' OR p.name ILIKE '%HUEVITO SORPRESA CHICO%' THEN 'Huevo Sorpresa de Chocolate'
        WHEN p.name ILIKE '%HUEVO (CAJA 12 Cartones)%' THEN 'Huevo'
        WHEN p.name ILIKE '%JAMON BARRA%' OR p.name ILIKE '%Jamon Bravo Rapido%' OR p.name ILIKE '%Jamon%' OR p.name ILIKE '%Jamon Embuchado%' THEN 'Jamón Embutido'
        WHEN p.name ILIKE '%KeksOval%' OR p.name ILIKE '%KeksRoll%' THEN 'Keks Pastelitos'
        WHEN p.name ILIKE '%Latas de Carne Estofada%' THEN 'Carne Estofada Enlatada'
        WHEN p.name ILIKE '%LECHE CONDENSADA%' THEN 'Leche Condensada'
        WHEN p.name ILIKE '%LECHE EN POLVO%' THEN 'Leche en Polvo'
        WHEN p.name ILIKE '%LEVADURA%' THEN 'Levadura'
        WHEN p.name ILIKE '%Lomo AHUMADO%' THEN 'Lomo Ahumado'
        WHEN p.name ILIKE '%Lomo Cerdo desh%' THEN 'Lomo de Cerdo Deshuesado'
        WHEN p.name ILIKE '%LOMO CON HUESO%' OR p.name ILIKE '%MEDIO LOMO DE CERDO%' THEN 'Lomo de Cerdo con Hueso'
        WHEN p.name ILIKE '%Malvavisco%' THEN 'Malvaviscos'
        WHEN p.name ILIKE '%Mayonesa%' THEN 'Mayonesa'
        WHEN p.name ILIKE '%Mortadella%' THEN 'Mortadela'
        WHEN p.name ILIKE '%Papa (lbs)%' THEN 'Papa'
        WHEN p.name ILIKE '%PapaRica%' THEN 'PapaRica Snack'
        WHEN p.name ILIKE '%PAPAS PREFRITAS%' THEN 'Papas Prefritas Congeladas'
        WHEN p.name ILIKE '%PASTA TOMATE%' THEN 'Pasta de Tomate'
        WHEN p.name ILIKE '%Pelly%' THEN 'Pelly Snack'
        WHEN p.name ILIKE '%Picadillo%' THEN 'Picadillo de Pollo/Carne'
        WHEN p.name ILIKE '%POLLO PQTE%' OR p.name ILIKE '%Pollo PAQUETE%' THEN 'Pollo Congelado Entero/Porciones'
        WHEN p.name ILIKE '%QUESO CREMA%' THEN 'Queso Crema'
        WHEN p.name ILIKE '%SALCHICHA%' THEN 'Salchicha de Pollo/Puerco'
        WHEN p.name ILIKE '%SALCHICHON%' THEN 'Salchichón'
        WHEN p.name ILIKE '%SAZON%' THEN 'Sazonador Completo/Integral'
        WHEN p.name ILIKE '%Sorbeto%' THEN 'Sorbeto Golosina'
        WHEN p.name ILIKE '%Spagueti%' THEN 'Pasta Spagueti'
        WHEN p.name ILIKE '%TODAY CHERRY BOMB%' THEN 'Today Cherry Bomb'
        WHEN p.name ILIKE '%Touch%' THEN 'Touch Golosina'
        WHEN p.name ILIKE '%Vinagre%' THEN 'Vinagre'
        WHEN p.name ILIKE '%Yogurt%' THEN 'Yogurt'
        WHEN p.name ILIKE '%Zumo de Limon%' THEN 'Zumo de Limón'
        WHEN p.name ILIKE '%Zuko%' THEN 'Zuko Polvo'

        -- Agrupación de Bebidas
        WHEN p.name ILIKE '%AGUA SAN MIGUEL%' THEN 'Agua San Miguel'
        WHEN p.name ILIKE '%CERVEZA%' THEN 'Cerveza'
        WHEN p.name ILIKE '%ENERGIZANTE%' THEN 'Bebida Energizante'
        WHEN p.name ILIKE '%Jugo ENJOY%' OR p.name ILIKE '%JUGO NECTAR%' OR p.name ILIKE '%Jugos PETIT%' THEN 'Jugos y Néctares'
        WHEN p.name ILIKE '%MALTA%' THEN 'Malta'
        WHEN p.name ILIKE '%Refresco%' THEN 'Refresco Gaseoso'
        WHEN p.name ILIKE '%Ron%' THEN 'Ron'
        WHEN p.name ILIKE '%VINO%' THEN 'Vino'
        WHEN p.name ILIKE '%Vodka%' THEN 'Vodka'
        WHEN p.name ILIKE '%Whisky%' THEN 'Whisky'
        WHEN p.name ILIKE '%Refresco Polvo%' THEN 'Refresco en Polvo'

        -- Agrupación de Limpieza/Higiene
        WHEN p.name ILIKE '%ARAGAN%' THEN 'Aragán'
        WHEN p.name ILIKE '%COLONIA%' THEN 'Colonia'
        WHEN p.name ILIKE '%DESINCRUSTANTE%' THEN 'Desincrustante'
        WHEN p.name ILIKE '%DETERGENTE TEXTIL%' THEN 'Detergente Textil'
        WHEN p.name ILIKE '%Escoba%' THEN 'Escoba'
        WHEN p.name ILIKE '%ESPONJA P/FREGAR%' THEN 'Esponjas para Fregar'
        WHEN p.name ILIKE '%GEL BAÑO%' OR p.name ILIKE '%GEL DE BAÑO%' THEN 'Gel de Baño'
        WHEN p.name ILIKE '%Jabon de Baño%' THEN 'Jabón de Baño'
        WHEN p.name ILIKE '%Jabon de Lavar%' THEN 'Jabón de Lavar'
        WHEN p.name ILIKE '%LAVAVAJILLA%' THEN 'Lavavajilla'
        WHEN p.name ILIKE '%Papel Sanitario%' THEN 'Papel Sanitario'
        WHEN p.name ILIKE '%Pasta Dental%' THEN 'Pasta Dental'
        WHEN p.name ILIKE '%Protector DIARIO%' THEN 'Protector Diario'
        WHEN p.name ILIKE '%TOALLITAS HUMEDAS%' THEN 'Toallitas Húmedas' -- ¡El ejemplo clave!

        -- Agrupación de Otros
        WHEN p.name ILIKE '%Cesto p ROPA%' THEN 'Cesto para Ropa'
        WHEN p.name ILIKE '%CIGARROS%' THEN 'Cigarros'

        ELSE p.name -- Si no coincide con un patrón, usa el nombre del producto como genérico
    END AS generic_name
FROM
    products p
GROUP BY
    p.name, p.subcategory_id;

-- 2. INSERTAR PRODUCTOS GENÉRICOS ÚNICOS
INSERT INTO generic_products (
    name,
    subcategory_id,
    min_price,
    max_price,
    description,
    image,
    is_visible,
    is_featured,
    "timestamp"
)
SELECT
    -- Nombre Genérico (del mapeo)
    gpm.generic_name,
    -- Subcategoría ID (del mapeo)
    gpm.subcategory_id,
    -- Precio Mínimo de todas las variantes
    MIN(p.price) AS min_price,
    -- Precio Máximo de todas las variantes
    MAX(p.price) AS max_price,
    -- Campos solicitados
    NULL AS description,
    '' AS image,
    TRUE AS is_visible,
    -- Destacado: TRUE para los productos más populares o esenciales
    CASE
        WHEN gpm.generic_name IN ('Arroz', 'Azúcar', 'Aceite Comestible', 'Leche en Polvo', 'Huevo', 'Papel Sanitario', 'Cerveza', 'Toallitas Húmedas') THEN TRUE
        ELSE FALSE
    END AS is_featured,
    now()
FROM
    generic_product_map gpm
JOIN
    products p ON gpm.product_name = p.name AND gpm.subcategory_id = p.subcategory_id
GROUP BY
    gpm.generic_name, gpm.subcategory_id
ORDER BY
    gpm.subcategory_id, gpm.generic_name;

-- 3. VINCULAR PRODUCTOS ESPECÍFICOS A LOS PRODUCTOS GENÉRICOS

-- Actualizar la tabla 'products' para que su campo 'generic_product_id'
-- apunte al 'id' correspondiente en 'generic_products' basado en el mapeo genérico
UPDATE products AS p
SET generic_product_id = gp.id
FROM generic_product_map AS gpm, generic_products AS gp
WHERE
    p.name = gpm.product_name AND
    p.subcategory_id = gpm.subcategory_id AND
    gp.name = gpm.generic_name AND
    gp.subcategory_id = gpm.subcategory_id;

-- 4. ELIMINAR LA TABLA TEMPORAL
DROP TABLE generic_product_map;

