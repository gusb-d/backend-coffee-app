-- Default catalog values. Admins can change them later through /api/v1/admin/catalogs.
-- Grind microns are approximate references: ranges overlap between sources.

INSERT INTO brew_methods (code, name, category, sort_order, description) VALUES
    ('V60',          'Hario V60',             'POUR_OVER', 10,  'Cono con espiral, flujo rápido.'),
    ('KALITA_WAVE',  'Kalita Wave',           'POUR_OVER', 20,  'Fondo plano con tres orificios.'),
    ('CHEMEX',       'Chemex',                'POUR_OVER', 30,  'Filtro grueso, taza muy limpia.'),
    ('ORIGAMI',      'Origami',               'POUR_OVER', 40,  'Admite filtros cónicos y planos.'),
    ('MELITTA',      'Melitta (cono)',        'POUR_OVER', 50,  'Cono trapezoidal clásico.'),
    ('CLEVER',       'Clever Dripper',        'HYBRID',    60,  'Inmersión con válvula de descarga.'),
    ('HARIO_SWITCH', 'Hario Switch',          'HYBRID',    70,  'V60 con válvula: inmersión o filtrado.'),
    ('AEROPRESS',    'AeroPress',             'HYBRID',    80,  'Inmersión con presión manual.'),
    ('FRENCH_PRESS', 'Prensa francesa',       'IMMERSION', 90,  'Inmersión con filtro de metal.'),
    ('SIPHON',       'Sifón',                 'IMMERSION', 100, 'Inmersión por vacío.'),
    ('MOKA',         'Moka / Italiana',       'PRESSURE',  110, 'Presión de vapor en estufa.'),
    ('ESPRESSO',     'Espresso',              'PRESSURE',  120, 'Extracción a ~9 bar.'),
    ('TURKISH',      'Turco / Ibrik',         'DECOCTION', 130, 'Café hervido sin filtrar.'),
    ('CAFE_DE_OLLA', 'Café de olla',          'DECOCTION', 140, 'Tradicional mexicano, en olla de barro.'),
    ('DRIP_MACHINE', 'Cafetera de goteo',     'AUTOMATIC', 150, 'Cafetera eléctrica de filtro.'),
    ('COLD_BREW',    'Cold brew',             'COLD',      160, 'Inmersión en frío por horas.'),
    ('COLD_DRIP',    'Cold drip (Kyoto)',     'COLD',      170, 'Goteo lento de agua fría.');

INSERT INTO grind_sizes (code, name, texture, min_microns, max_microns, sort_order, description) VALUES
    ('EXTRA_FINE',    'Extra fina',   'Harina',            40,  220,  10, 'Turco.'),
    ('FINE',          'Fina',         'Sal de mesa',       180, 380,  20, 'Espresso.'),
    ('MEDIUM_FINE',   'Media-fina',   'Arena fina',        360, 700,  30, 'Moka, V60, AeroPress.'),
    ('MEDIUM',        'Media',        'Arena',             500, 900,  40, 'Goteo, Kalita, sifón.'),
    ('MEDIUM_COARSE', 'Media-gruesa', 'Arena gruesa',      750, 1000, 50, 'Chemex, Clever.'),
    ('COARSE',        'Gruesa',       'Sal de mar',        690, 1300, 60, 'Prensa francesa.'),
    ('EXTRA_COARSE',  'Extra gruesa', 'Pimienta quebrada', 800, 1400, 70, 'Cold brew, café de olla.');

INSERT INTO units (code, name, symbol, unit_type, factor_to_base, sort_order) VALUES
    ('G',     'Gramo',             'g',     'MASS',   1,           10),
    ('KG',    'Kilogramo',         'kg',    'MASS',   1000,        20),
    ('OZ',    'Onza',              'oz',    'MASS',   28.349523,   30),
    ('LB',    'Libra',             'lb',    'MASS',   453.592370,  40),
    ('ML',    'Mililitro',         'ml',    'VOLUME', 1,           50),
    ('L',     'Litro',             'l',     'VOLUME', 1000,        60),
    ('FL_OZ', 'Onza líquida (US)', 'fl oz', 'VOLUME', 29.573530,   70);

INSERT INTO roast_levels (code, name, sort_order) VALUES
    ('LIGHT',        'Claro',        10),
    ('MEDIUM_LIGHT', 'Medio-claro',  20),
    ('MEDIUM',       'Medio',        30),
    ('MEDIUM_DARK',  'Medio-oscuro', 40),
    ('DARK',         'Oscuro',       50);

INSERT INTO coffee_processes (code, name, sort_order, description) VALUES
    ('WASHED',             'Lavado',                10, 'Se retira la pulpa y se fermenta antes de secar.'),
    ('NATURAL',            'Natural',               20, 'La cereza se seca entera.'),
    ('HONEY',              'Honey',                 30, 'Se seca con parte del mucílago.'),
    ('ANAEROBIC',          'Anaeróbico',            40, 'Fermentación en tanques sin oxígeno.'),
    ('SEMI_WASHED',        'Semilavado',            50, 'Término usado de forma distinta según la región.'),
    ('WET_HULLED',         'Descascarado húmedo',   60, 'Wet-hulled, típico de Indonesia.'),
    ('CARBONIC_MACERATION','Maceración carbónica',  70, 'Fermentación de la cereza entera con CO2.'),
    ('EXPERIMENTAL',       'Experimental / Otro',   80, 'Procesos no listados.');

INSERT INTO filter_types (code, name, sort_order) VALUES
    ('BLEACHED_PAPER', 'Papel blanqueado', 10),
    ('NATURAL_PAPER',  'Papel natural',    20),
    ('CLOTH',          'Tela',             30),
    ('METAL',          'Metal',            40),
    ('NONE',           'Sin filtro',       50);

INSERT INTO milk_types (code, name, is_plant_based, sort_order) VALUES
    ('WHOLE',        'Entera',         FALSE, 10),
    ('SEMI_SKIMMED', 'Semidescremada', FALSE, 20),
    ('SKIMMED',      'Descremada',     FALSE, 30),
    ('LACTOSE_FREE', 'Deslactosada',   FALSE, 40),
    ('OAT',          'Avena',          TRUE,  50),
    ('ALMOND',       'Almendra',       TRUE,  60),
    ('SOY',          'Soya',           TRUE,  70),
    ('COCONUT',      'Coco',           TRUE,  80),
    ('RICE',         'Arroz',          TRUE,  90),
    ('MACADAMIA',    'Macadamia',      TRUE,  100),
    ('OTHER',        'Otra',           FALSE, 110);

INSERT INTO emotions (code, name, acronym, emoji, icon_key, color_hex, valence, sort_order) VALUES
    ('HAPPY',     'Feliz',        'FEL', '😊', 'smile',          '#F5B700', 'POSITIVE', 10),
    ('RELAXED',   'Relajado',     'REL', '😌', 'leaf',           '#7FB77E', 'POSITIVE', 20),
    ('ENERGETIC', 'Con energía',  'ENE', '⚡', 'zap',            '#FF8A00', 'POSITIVE', 30),
    ('FOCUSED',   'Concentrado',  'CON', '🎯', 'target',         '#3B82F6', 'POSITIVE', 40),
    ('INSPIRED',  'Inspirado',    'INS', '✨', 'sparkles',       '#A855F7', 'POSITIVE', 50),
    ('GRATEFUL',  'Agradecido',   'AGR', '🙏', 'heart',          '#EC4899', 'POSITIVE', 60),
    ('NEUTRAL',   'Neutral',      'NEU', '😐', 'meh',            '#9CA3AF', 'NEUTRAL',  70),
    ('TIRED',     'Cansado',      'CAN', '😴', 'moon',           '#6B7280', 'NEGATIVE', 80),
    ('STRESSED',  'Estresado',    'EST', '😫', 'frown',          '#EF4444', 'NEGATIVE', 90),
    ('ANXIOUS',   'Ansioso',      'ANS', '😟', 'alert-circle',   '#F97316', 'NEGATIVE', 100),
    ('SAD',       'Triste',       'TRI', '😢', 'cloud-rain',     '#60A5FA', 'NEGATIVE', 110),
    ('SICK',      'Enfermo',      'ENF', '🤒', 'thermometer',    '#84CC16', 'NEGATIVE', 120);
