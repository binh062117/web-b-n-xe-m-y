USE MotoSalesDB;
GO

INSERT INTO roles (name, description)
VALUES
    (N'ADMIN', N'Back-office operator'),
    (N'CUSTOMER', N'Website customer');

INSERT INTO brands (name, country)
VALUES
    (N'Honda', N'Japan'),
    (N'Yamaha', N'Japan'),
    (N'Piaggio', N'Italy'),
    (N'Suzuki', N'Japan');

INSERT INTO showrooms (name, address, phone)
VALUES
    (N'MotoSales District 1', N'12 Nguyen Hue, District 1, Ho Chi Minh City', N'0900000001'),
    (N'MotoSales Thu Duc', N'88 Vo Van Ngan, Thu Duc, Ho Chi Minh City', N'0900000002');

INSERT INTO vouchers (code, discount_percent, expires_at)
VALUES
    (N'WELCOME5', 5, DATEADD(day, 60, SYSUTCDATETIME()));

INSERT INTO motorcycles (brand_id, model_name, engine_capacity, color, price, stock_quantity, description, image_url)
VALUES
    (1, N'Winner X', N'150cc', N'Red Black', 46000000, 8, N'Sport clutch motorcycle for city and short touring.', N'https://images.unsplash.com/photo-1558981806-ec527fa84c39?auto=format&fit=crop&w=900&q=80'),
    (1, N'Air Blade', N'160cc', N'Gray', 57000000, 6, N'Urban scooter with practical storage and efficient engine.', N'https://images.unsplash.com/photo-1519752594763-2633d8d4ea29?auto=format&fit=crop&w=900&q=80'),
    (2, N'Exciter', N'155cc', N'Blue GP', 52000000, 5, N'Performance clutch motorcycle for young riders.', N'https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?auto=format&fit=crop&w=900&q=80'),
    (3, N'Vespa Sprint', N'150cc', N'White', 82000000, 3, N'European-style premium scooter.', N'https://images.unsplash.com/photo-1609630875171-b1321377ee65?auto=format&fit=crop&w=900&q=80'),
    (4, N'Raider R150', N'150cc', N'Black', 51000000, 4, N'Compact sport underbone motorcycle.', N'https://images.unsplash.com/photo-1558981001-5864b3250a69?auto=format&fit=crop&w=900&q=80');

INSERT INTO users (full_name, email, password_hash, role)
VALUES
    (N'Admin MotoSales', N'admin@motosales.local', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'ADMIN'),
    (N'Demo Customer', N'customer@motosales.local', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'CUSTOMER');
