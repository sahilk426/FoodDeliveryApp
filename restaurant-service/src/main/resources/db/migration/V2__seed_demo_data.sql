-- two demo restaurants (owner_id 1 = the user you registered on Day 10)
INSERT INTO restaurants (name, description, cuisine_type, owner_id, address_line, city, latitude, longitude, `open`, rating)
VALUES
 ('Pizza Palace', 'Wood-fired pizzas and pastas', 'ITALIAN', 1, '12 Main Street', 'Mumbai', 19.0760, 72.8777, TRUE, 4.5),
 ('Spice Garden', 'Authentic North Indian curries', 'INDIAN',  1, '45 Park Road',   'Mumbai', 19.0820, 72.8810, TRUE, 4.2);

-- dishes for Pizza Palace (id 1)
INSERT INTO menu_items (restaurant_id, name, description, price, category, available, vegetarian)
VALUES
 (1, 'Margherita Pizza', 'Classic tomato, mozzarella, basil', 250.00, 'MAIN',    TRUE, TRUE),
 (1, 'Pepperoni Pizza',  'Loaded with pepperoni',             350.00, 'MAIN',    TRUE, FALSE),
 (1, 'Garlic Bread',     'Buttery garlic bread sticks',       120.00, 'STARTER', TRUE, TRUE);

-- dishes for Spice Garden (id 2)
INSERT INTO menu_items (restaurant_id, name, description, price, category, available, vegetarian)
VALUES
 (2, 'Paneer Butter Masala', 'Creamy tomato gravy with paneer', 280.00, 'MAIN',    TRUE, TRUE),
 (2, 'Chicken Biryani',      'Fragrant basmati with chicken',   320.00, 'MAIN',    TRUE, FALSE),
 (2, 'Gulab Jamun',          'Warm syrup-soaked dumplings',      90.00, 'DESSERT', TRUE, TRUE);