-- ======================================
-- MIGRACIÓN V10: Añadir Descripciones Promocionales a Productos Genéricos
-- ======================================

-- Las descripciones se basan en el nombre genérico para ser aplicables a todas sus variantes.
UPDATE generic_products
SET description = CASE
    -- 🍖 Comida: Carnes y Embutidos, Víveres, Lácteos
    WHEN name = 'Arroz' THEN 'El pilar de tu dieta. Encuentra sacos y bolsas, siempre con la mejor calidad y precio.'
    WHEN name = 'Azúcar' THEN 'Endulza tu vida con nuestra selección. Desde bolsas de 1kg hasta sacos grandes para negocios.'
    WHEN name = 'Frijol Negro' THEN 'Vital para la mesa cubana. Paquetes y pacas de frijol negro fresco, listo para cocinar.'
    WHEN name = 'Aceite Comestible' THEN 'El secreto de la cocina. Diferentes volúmenes para freír, sazonar y dar sabor a tus platos.'
    WHEN name = 'Leche en Polvo' THEN 'La base de todo. Leche entera en polvo en presentaciones pequeñas o sacos para grandes consumos.'
    WHEN name = 'Yogurt' THEN 'Fresco y nutritivo. Disfruta de blísters de yogurt en varios sabores y marcas.'
    WHEN name = 'Queso Crema' THEN 'Cremoso y delicioso. Perfecto para repostería, snacks o untar. Formatos grandes disponibles.'
    WHEN name = 'Jamón Embutido' THEN 'El embutido favorito. Jamones de barra, especiales y rápidos. ¡La mejor calidad para tus sándwiches!'
    WHEN name = 'Chorizo' THEN 'Sabor y tradición. Diferentes tipos de chorizo por libra, ideal para paellas o barbacoas.'
    WHEN name = 'Pollo Congelado Entero/Porciones' THEN 'Proteína esencial. Paquetes de pollo en diversas presentaciones para tu menú diario.'
    WHEN name = 'Pasta Spagueti' THEN 'Fácil y rápida de preparar. Spaguetis de 500g, disponibles en pacas para mayor ahorro.'
    WHEN name = 'Harina de Trigo' THEN 'Imprescindible para hornear. Bolsas y sacos de harina de trigo de primera, para panadería y repostería.'

    -- 🍬 Comida: Snacks y Golosinas
    WHEN name = 'Galletas Varias' THEN 'Tu momento dulce y salado. Explora una gran variedad de galletas, desde las más sencillas hasta las rellenas.'
    WHEN name = 'Chupa Chupa' THEN 'La golosina perfecta para los niños. Compra por paquete o por caja y ahorra.'
    WHEN name = 'Malvaviscos' THEN 'Suaves y esponjosos. Malvaviscos en figuras divertidas y presentaciones individuales.'
    WHEN name ILIKE '%Sorpresa de Chocolate%' THEN 'Diversión y sabor. Huevitos y carros de chocolate con sorpresas en su interior.'
    WHEN name ILIKE '%Snack%' OR name ILIKE '%Golosina%' THEN 'Pequeños antojos, gran sabor. Todas tus golosinas favoritas, listas para llevar.'

    -- 🌶️ Comida: Salsas y Condimentos
    WHEN name = 'Pasta de Tomate' THEN 'La base de tus salsas. Pastas y purés de tomate en pomos y cajas, para dar color y sabor.'
    WHEN name = 'Mayonesa' THEN 'El acompañamiento ideal. Presentaciones de 500g a 1kg de las mejores mayonesas del mercado.'
    WHEN name = 'Sazonador Completo/Integral' THEN 'Potencia el gusto. Sazonadores en sobres y paquetes para darle un toque único a tus comidas.'

    -- 🍹 Bebidas
    WHEN name = 'Cerveza' THEN 'Para un momento de relax. Las mejores marcas nacionales e importadas en latas y pomos.'
    WHEN name = 'Refresco Gaseoso' THEN 'Burbujas de sabor. Refrescos en formatos personales (330ml) y familiares (1.5L).'
    WHEN name = 'Jugos y Néctares' THEN 'Refrescantes y naturales. Amplia selección de jugos y néctares en lata y pomo.'
    WHEN name = 'Agua San Miguel' THEN 'Hidratación pura. Agua embotellada en todos los tamaños para mantenerte fresco.'
    WHEN name = 'Ron' OR name = 'Whisky' OR name = 'Vino' THEN 'Celebración y distinción. Licores premium, rones añejos y vinos de calidad para tus ocasiones especiales.'
    WHEN name = 'Bebida Energizante' THEN 'El impulso que necesitas. Sabores intensos para recargar energías rápidamente.'

    -- 🧼 Limpieza e Higiene
    WHEN name = 'Toallitas Húmedas' THEN 'Cuidado y frescura instantánea. Toallitas para bebé y uso personal en paquetes de diferentes cantidades.'
    WHEN name = 'Papel Sanitario' THEN 'Esencial para tu hogar. Paquetes de 4 rollos con la mejor suavidad y resistencia.'
    WHEN name = 'Jabón de Baño' THEN 'Para la limpieza diaria. Jabones en barra con deliciosas fragancias que cuidan tu piel.'
    WHEN name = 'Detergente Textil' THEN 'Ropa limpia y perfumada. Detergentes en polvo y líquidos para el cuidado de tus prendas.'
    WHEN name = 'Lavavajilla' THEN 'Adiós grasa. Líquidos lavavajillas potentes para dejar tu vajilla impecable.'
    WHEN name = 'Gel de Baño' THEN 'Relájate en la ducha. Geles para el cuerpo y especiales para bebés.'

    -- 🧺 Otros
    WHEN name = 'Cigarros' THEN 'Diversas marcas en ruedas y paquetes individuales.'
    WHEN name = 'Cesto para Ropa' THEN 'Organiza tu hogar. Cestos resistentes y decorativos para ropa sucia.'

    ELSE description -- Mantiene cualquier descripción existente si no coincide con un patrón
END
WHERE description IS NULL OR description = ''; -- Solo actualiza los registros que no tienen descripción o está vacía.