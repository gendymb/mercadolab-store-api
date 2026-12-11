-- V8__populate_production_products.sql

-- ======================================
-- 1. CLEANUP: Limpiar tablas relacionadas con productos, categorías y subcategorías
-- ======================================

-- Eliminar todos los productos específicos (products)
DELETE FROM products;

-- Eliminar todos los productos genéricos (generic_products)
DELETE FROM generic_products;

-- Eliminar todos los subcategorías (subcategories)
DELETE FROM subcategories;

-- Eliminar todas las categorías (categories)
DELETE FROM categories;

-- Reiniciar secuencias de IDs para las tablas limpiadas
ALTER SEQUENCE categories_id_seq RESTART WITH 1;
ALTER SEQUENCE subcategories_id_seq RESTART WITH 1;
ALTER SEQUENCE generic_products_id_seq RESTART WITH 1;
ALTER SEQUENCE products_id_seq RESTART WITH 1;


-- ======================================
-- 2. REPOBLAR: Crear Categorías y Subcategorías base
-- ======================================

-- Insertar categorías base
INSERT INTO categories (name, "timestamp") VALUES
('Comida', now()),
('Bebidas', now()),
('Limpieza', now()),
('Otros', now());

-- Insertar subcategorías
INSERT INTO subcategories (name, category_id, "timestamp") VALUES
-- Comida
('Víveres y Granos', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Salsas y Condimentos', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Carnes y Embutidos', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Lácteos y Derivados', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Snacks y Golosinas', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Congelados y Enlatados', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Harinas y Repostería', (SELECT id FROM categories WHERE name = 'Comida'), now()),
('Cereales y Café', (SELECT id FROM categories WHERE name = 'Comida'), now()),
-- Bebidas
('Aguas', (SELECT id FROM categories WHERE name = 'Bebidas'), now()),
('Refrescos Gaseosos', (SELECT id FROM categories WHERE name = 'Bebidas'), now()),
('Jugos y Néctares', (SELECT id FROM categories WHERE name = 'Bebidas'), now()),
('Cervezas', (SELECT id FROM categories WHERE name = 'Bebidas'), now()),
('Maltas y Energizantes', (SELECT id FROM categories WHERE name = 'Bebidas'), now()),
('Licores y Vinos', (SELECT id FROM categories WHERE name = 'Bebidas'), now()),
-- Limpieza
('Lavandería', (SELECT id FROM categories WHERE name = 'Limpieza'), now()),
('Higiene Personal', (SELECT id FROM categories WHERE name = 'Limpieza'), now()),
('Hogar y Utensilios', (SELECT id FROM categories WHERE name = 'Limpieza'), now()),
('Aseo General', (SELECT id FROM categories WHERE name = 'Limpieza'), now()),
-- Otros
('Misceláneos', (SELECT id FROM categories WHERE name = 'Otros'), now());


-- ======================================
-- 3. REPOBLAR: Insertar Productos de Producción
-- Unit='unidad', Quantity=1, generic_product_id=NULL, Subtotal=Price
-- ======================================

-- Utilizar Common Table Expressions (CTE) para obtener los IDs de las subcategorías de forma robusta
WITH SubcategoryIDs AS (
    SELECT id, name FROM subcategories
)
INSERT INTO products (name, price, quantity, unit, subtotal, is_enabled, subcategory_id, generic_product_id, "timestamp")
VALUES
-- Comida
('Aceite 900ml', 890.00, 1, 'unidad', 890.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Aderezo Los Atrevidos 500g', 1230.00, 1, 'unidad', 1230.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('AJO TROCEADO', 870.00, 1, 'unidad', 870.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Arroz (Bolsa 1kg)', 600.00, 1, 'unidad', 600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('Arroz 25kg (Saco)', 13200.00, 1, 'unidad', 13200.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('AZUCAR BLANCA (Bolsa 1Kg)', 650.00, 1, 'unidad', 650.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('AZUCAR (10 Bolsas 1KG)', 6000.00, 1, 'unidad', 6000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('Biskiato', 165.00, 1, 'unidad', 165.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('BOCA LOKA BIGOTES 3,5G (Pote 24 U)', 1152.00, 1, 'unidad', 1152.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('BOCA LOKA DIENTES 4,5G (Pote 20 U)', 960.00, 1, 'unidad', 960.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Bombones', 45.00, 1, 'unidad', 45.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('BOCA LOKA DIENTES 4,5G (Pote 20 U)', 960.00, 1, 'unidad', 960.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('BORELLO', 130.00, 1, 'unidad', 130.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('BRAWO Infinity', 140.00, 1, 'unidad', 140.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CAFE NEZCA ESPRESSO', 2150.00, 1, 'unidad', 2150.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cereales y Café'), NULL, now()),
('Cafe Santa Barbara 250g', 1100.00, 1, 'unidad', 1100.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cereales y Café'), NULL, now()),
('Cafe SANTA BARBARA 259g (Caja 20U)', 21200.00, 1, 'unidad', 21200.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cereales y Café'), NULL, now()),
('Caldo de Camaron', 30.00, 1, 'unidad', 30.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Caldo de Res', 30.00, 1, 'unidad', 30.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Caramelo Cafe con Leche', 20.00, 1, 'unidad', 20.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Caramelos Fruta', 10.00, 1, 'unidad', 10.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Caramelos Fruta PQTE', 1000.00, 1, 'unidad', 1000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Carne CERDO (charola) c HUESO (costillas/cuello/pescueso)', 800.00, 1, 'unidad', 800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Carne CERDO (charola) PANCETA', 800.00, 1, 'unidad', 800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Carne CERDO (charola) PUNTA PALETA', 870.00, 1, 'unidad', 870.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('CARRO CHOCO (Pote 50 U)', 1250.00, 1, 'unidad', 1250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CARRO CHOCO (Pote 50 U)', 1400.00, 1, 'unidad', 1400.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Cerdo (porciones Abanico-Lagrimas-Solomillo)', 800.00, 1, 'unidad', 800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Cerdo SOLOMILLO', 750.00, 1, 'unidad', 750.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Chicle (Caja 15U)', 750.00, 1, 'unidad', 750.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CHIPIRRINES (SET 30 U)', 1950.00, 1, 'unidad', 1950.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CHOCO MOSA', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Chorizo', 2000.00, 1, 'unidad', 2000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Chorizo (Lb)', 625.00, 1, 'unidad', 625.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Chorizo (Lb)', 615.00, 1, 'unidad', 615.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Chupa Chupa 2XL (Pqte 48 U)', 1440.00, 1, 'unidad', 1440.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Chupa Chupa CAJA (8pqtesx 48U)', 11520.00, 1, 'unidad', 11520.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CODITOS 50g', 415.00, 1, 'unidad', 415.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('COPA CHOCOLATE (Pote 100U)', 2700.00, 1, 'unidad', 2700.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CREMA COCOA HALEY 750G (1U)', 1510.00, 1, 'unidad', 1510.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Harinas y Repostería'), NULL, now()),
('CREMA PORLEO 350G (1U)', 810.00, 1, 'unidad', 810.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Harinas y Repostería'), NULL, now()),
('Crocantina', 950.00, 1, 'unidad', 950.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('CROQUETAS VIMA', 1235.00, 1, 'unidad', 1235.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Congelados y Enlatados'), NULL, now()),
('Cuadrito de Pollo MARWA', 50.00, 1, 'unidad', 50.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Cuadritos de Res', 30.00, 1, 'unidad', 30.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Dona BRAWO', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Donut', 155.00, 1, 'unidad', 155.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Freegells', 100.00, 1, 'unidad', 100.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Frijol Negro (Bolsa 1Kg)', 850.00, 1, 'unidad', 850.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('Frijol Negro 1kg (Paca 10 U)', 7700.00, 1, 'unidad', 7700.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('Galleta BIEN', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta ChocoLatey', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta FULL TOP', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta HOLAA', 180.00, 1, 'unidad', 180.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta Holey', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('GALLETA KEYF', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta LAMORE Chiq', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta MONRO', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta PARADISE', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta PIZZA (Estuche 5 pqtes)', 1250.00, 1, 'unidad', 1250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta PORLEO', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Galleta ShowGol', 220.00, 1, 'unidad', 220.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('GOMITAS', 350.00, 1, 'unidad', 350.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Harina Trigo (Bolsa1Kg)', 620.00, 1, 'unidad', 620.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Harinas y Repostería'), NULL, now()),
('HARINA DE TRIGO (SACOS 50kg)', 20600.00, 1, 'unidad', 20600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Harinas y Repostería'), NULL, now()),
('HUEVITO CHOCO SORPRESA (CAJA 12U)', 1560.00, 1, 'unidad', 1560.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('HUEVITO SORPRESA CHICO (ESTUCHE 20U)', 2400.00, 1, 'unidad', 2400.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('HUEVO (CAJA 12 Cartones)', 28800.00, 1, 'unidad', 28800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('JAMON BARRA', 9880.00, 1, 'unidad', 9880.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Jamon Bravo Rapido (2Kg)', 8800.00, 1, 'unidad', 8800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Jamón (Lbs)', 700.00, 1, 'unidad', 700.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Jamon Embuchado x LIBRAS', 1585.00, 1, 'unidad', 1585.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('KeksOval', 140.00, 1, 'unidad', 140.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('KeksRoll', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Latas de Carne Estofada', 800.00, 1, 'unidad', 800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Congelados y Enlatados'), NULL, now()),
('LECHE CONDENSADA La Granjera 390g', 450.00, 1, 'unidad', 450.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('Leche Condensada 395g (27 U)', 10935.00, 1, 'unidad', 10935.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('Leche en Polvo Bolsa 1Kg', 1670.00, 1, 'unidad', 1670.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('LECHE EN POLVO 25KG', 38700.00, 1, 'unidad', 38700.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('LEVADURA 500G', 1700.00, 1, 'unidad', 1700.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Harinas y Repostería'), NULL, now()),
('LEVADURA 500G (Caja 20 bolsas)', 29000.00, 1, 'unidad', 29000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Harinas y Repostería'), NULL, now()),
('Lomo AHUMADO (Lbs)', 1250.00, 1, 'unidad', 1250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Lomo Cerdo desh (lb)', 1200.00, 1, 'unidad', 1200.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('LOMO CON HUESO', 900.00, 1, 'unidad', 900.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Malvavisco PANDA (70U)', 1890.00, 1, 'unidad', 1890.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Malvavisco Perrito (10U)', 500.00, 1, 'unidad', 500.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Malvavisco Perrito (30U)', 750.00, 1, 'unidad', 750.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Malvavisco PERRITO CAJA (20 Pqtes 30U)', 25200.00, 1, 'unidad', 25200.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Malvavisco PERRITO CAJA (30 Pqtes 10U)', 12600.00, 1, 'unidad', 12600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Mayonesa CELORIO 500ml', 1450.00, 1, 'unidad', 1450.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Mayonesa Los Atrevidos 1kg', 2350.00, 1, 'unidad', 2350.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Mayonesa Los Atrevidos 500g', 1230.00, 1, 'unidad', 1230.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('MEDIO LOMO DE CERDO (Lbs)', 1000.00, 1, 'unidad', 1000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Mortadella (Lb)', 480.00, 1, 'unidad', 480.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Mortadella de Pollo 1kg', 1200.00, 1, 'unidad', 1200.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Papa (lbs)', 280.00, 1, 'unidad', 280.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('PapaRica', 725.00, 1, 'unidad', 725.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('PAPAS PREFRITAS 1KG', 2250.00, 1, 'unidad', 2250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Congelados y Enlatados'), NULL, now()),
('PASTA TOMATE NARA 210g (1 U)', 250.00, 1, 'unidad', 250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('PASTA TOMATE NARA (Caja 48 U)', 9600.00, 1, 'unidad', 9600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Pasta Tomate VIMA', 550.00, 1, 'unidad', 550.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Pelly', 450.00, 1, 'unidad', 450.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Picadillo Pollo MDM lbs', 310.00, 1, 'unidad', 310.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Picadillo Caja 44lb', 11176.00, 1, 'unidad', 11176.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('POLLO PQTE 10Lb', 3120.00, 1, 'unidad', 3120.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Pollo PAQUETE 40 lbs', 12400.00, 1, 'unidad', 12400.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('QUESO CREMA 2KG', 9000.00, 1, 'unidad', 9000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('SALCHICHA 340g', 355.00, 1, 'unidad', 355.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('SALCHICHA 340g (Caja 32U)', 9600.00, 1, 'unidad', 9600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Salchicha POLLO (340g)', 355.00, 1, 'unidad', 355.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Salchichas POLLO 340g (Caja 24U)', 7920.00, 1, 'unidad', 7920.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('Salchichón (Lbs)', 450.00, 1, 'unidad', 450.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Carnes y Embutidos'), NULL, now()),
('SAZON COMPLETO NEZCA', 1050.00, 1, 'unidad', 1050.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('SAZONADOR INTEGRAL (36U)', 1150.00, 1, 'unidad', 1150.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('SAZONADOR CAJA 15U (cont 36 sobres)', 15660.00, 1, 'unidad', 15660.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Sorbeto Black/White', 160.00, 1, 'unidad', 160.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Spagueti 500g', 350.00, 1, 'unidad', 350.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('Spagueti 500g (Paca 12U)', 3480.00, 1, 'unidad', 3480.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Víveres y Granos'), NULL, now()),
('TODAY CHERRY BOMB', 165.00, 1, 'unidad', 165.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Touch', 130.00, 1, 'unidad', 130.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Snacks y Golosinas'), NULL, now()),
('Vinagre', 405.00, 1, 'unidad', 405.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Yogurt 480g PMI (Blister 4U/120g)', 920.00, 1, 'unidad', 920.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('Yogurt VIMA (blister 4Ux100g)', 920.00, 1, 'unidad', 920.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lácteos y Derivados'), NULL, now()),
('Zumo de Limon', 405.00, 1, 'unidad', 405.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),
('Zuko', 100.00, 1, 'unidad', 100.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Salsas y Condimentos'), NULL, now()),

-- Bebidas
('AGUA SAN MIGUEL 1L', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Aguas'), NULL, now()),
('AGUA SAN MIGUEL 330ML', 120.00, 1, 'unidad', 120.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Aguas'), NULL, now()),
('AGUA SAN MIGUEL 500ML', 130.00, 1, 'unidad', 130.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Aguas'), NULL, now()),
('CERVEZA BECK', 295.00, 1, 'unidad', 295.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cervezas'), NULL, now()),
('Cerveza CORONA (Lata 330ml)', 420.00, 1, 'unidad', 420.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cervezas'), NULL, now()),
('Cerveza Cristal', 250.00, 1, 'unidad', 250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cervezas'), NULL, now()),
('Cerveza Heineken', 420.00, 1, 'unidad', 420.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cervezas'), NULL, now()),
('Cerveza Unlager', 245.00, 1, 'unidad', 245.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cervezas'), NULL, now()),
('Cerveza WIDMILL', 270.00, 1, 'unidad', 270.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Cervezas'), NULL, now()),
('ENERGIZANTE 5 SHOT', 250.00, 1, 'unidad', 250.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Maltas y Energizantes'), NULL, now()),
('Energizante EVOLUTION', 230.00, 1, 'unidad', 230.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Maltas y Energizantes'), NULL, now()),
('Energizante EVOLUTION (24U)', 5280.00, 1, 'unidad', 5280.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Maltas y Energizantes'), NULL, now()),
('Jugo ENJOY Nectar 330ml (LATA)', 375.00, 1, 'unidad', 375.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Jugos y Néctares'), NULL, now()),
('JUGO NECTAR 200ml (Pomo)', 210.00, 1, 'unidad', 210.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Jugos y Néctares'), NULL, now()),
('Jugos PETIT', 325.00, 1, 'unidad', 325.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Jugos y Néctares'), NULL, now()),
('MALTA MORENA', 230.00, 1, 'unidad', 230.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Maltas y Energizantes'), NULL, now()),
('MALTA UNLAGUER', 270.00, 1, 'unidad', 270.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Maltas y Energizantes'), NULL, now()),
('MALTA VAN PUR', 270.00, 1, 'unidad', 270.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Maltas y Energizantes'), NULL, now()),
('Refresco 1.5 lt', 700.00, 1, 'unidad', 700.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('REFRESCO 330ml (Pomo)', 195.00, 1, 'unidad', 195.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('REFRESCO BOOM-BOOM', 290.00, 1, 'unidad', 290.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('Refresco COCA COLA', 260.00, 1, 'unidad', 260.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('Refresco Lumini', 45.00, 1, 'unidad', 45.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('Refresco PEPSI', 310.00, 1, 'unidad', 310.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('Refresco Polvo 2lts (24 pqtes)', 696.00, 1, 'unidad', 696.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Jugos y Néctares'), NULL, now()),
('Refresco Polvo 2lts CAJA 24Ux24pqtes', 16128.00, 1, 'unidad', 16128.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Jugos y Néctares'), NULL, now()),
('Refresco Seven Ups', 310.00, 1, 'unidad', 310.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Refrescos Gaseosos'), NULL, now()),
('Ron Capitan Cortez', 2140.00, 1, 'unidad', 2140.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Ron Cubay', 30000.00, 1, 'unidad', 30000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Ron Eminent Reserva 7 años', 15000.00, 1, 'unidad', 15000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Ron Havana Club Especial', 3000.00, 1, 'unidad', 3000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Ron Havana Club Pacto Navio', 10000.00, 1, 'unidad', 10000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Ron Havana Club Seleccion de Maestro', 12000.00, 1, 'unidad', 12000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Ron Santiago 11', 10000.00, 1, 'unidad', 10000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('VINO FRONTERA', 1950.00, 1, 'unidad', 1950.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('VINO SECO 1000ML', 405.00, 1, 'unidad', 405.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Vodka Energizante', 325.00, 1, 'unidad', 325.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Vodka Energizante (24u)', 5760.00, 1, 'unidad', 5760.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky Ballantine', 5500.00, 1, 'unidad', 5500.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky BLACK BLEND 930ml', 1550.00, 1, 'unidad', 1550.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky BLACK BLEND 930ml (Caja 6U)', 6600.00, 1, 'unidad', 6600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky Chivas Regal 12', 10000.00, 1, 'unidad', 10000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky Chivas Regal 15', 12000.00, 1, 'unidad', 12000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky FIRE ONE', 1800.00, 1, 'unidad', 1800.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky JW Red Label 1lt', 9000.00, 1, 'unidad', 9000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),
('Whisky Reserva 7años', 1760.00, 1, 'unidad', 1760.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Licores y Vinos'), NULL, now()),

-- Limpieza
('ARAGAN', 2000.00, 1, 'unidad', 2000.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('COLONIA', 1600.00, 1, 'unidad', 1600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('DESINCRUSTANTE ANABELLA', 740.00, 1, 'unidad', 740.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Aseo General'), NULL, now()),
('DETERGENTE TEXTIL ANABELLA', 975.00, 1, 'unidad', 975.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lavandería'), NULL, now()),
('Escoba c/palo', 1230.00, 1, 'unidad', 1230.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Hogar y Utensilios'), NULL, now()),
('Escoba SIN PALO', 500.00, 1, 'unidad', 500.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Hogar y Utensilios'), NULL, now()),
('ESPONJA P/FREGAR (Paquete 8 U)', 2130.00, 1, 'unidad', 2130.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Hogar y Utensilios'), NULL, now()),
('GEL BAÑO MICKEY P BEBE', 970.00, 1, 'unidad', 970.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('GEL DE BAÑO AMALFI 750ml', 1600.00, 1, 'unidad', 1600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('Jabon de Baño', 170.00, 1, 'unidad', 170.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('Jabon de Lavar', 270.00, 1, 'unidad', 270.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Lavandería'), NULL, now()),
('LAVAVAJILLA ANABELLA', 500.00, 1, 'unidad', 500.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Aseo General'), NULL, now()),
('Papel Sanitario(4u)', 600.00, 1, 'unidad', 600.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('Pasta Dental Colgate 100g', 1020.00, 1, 'unidad', 1020.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('Protector DIARIO (20U)', 500.00, 1, 'unidad', 500.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('TOALLITAS HUMEDAS (100 Pzas)', 980.00, 1, 'unidad', 980.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('TOALLITAS HUMEDAS (120 Pzas) Sin Alcohol', 900.00, 1, 'unidad', 900.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('TOALLITAS HUMEDAS (30 Pzas)', 520.00, 1, 'unidad', 520.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('TOALLITAS HUMEDAS (72 Pzas)', 780.00, 1, 'unidad', 780.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),
('TOALLITAS HUMEDAS (80Pzas)', 900.00, 1, 'unidad', 900.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Higiene Personal'), NULL, now()),

-- Otros
('Cesto p ROPA', 2900.00, 1, 'unidad', 2900.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Misceláneos'), NULL, now()),
('CIGARROS', 650.00, 1, 'unidad', 650.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Misceláneos'), NULL, now()),
('CIGARROS (Rueda 10U)', 3350.00, 1, 'unidad', 3350.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Misceláneos'), NULL, now()),
('CIGARROS CAJA 50 RUEDAS', 167500.00, 1, 'unidad', 167500.00, true, (SELECT id FROM SubcategoryIDs WHERE name = 'Misceláneos'), NULL, now());


