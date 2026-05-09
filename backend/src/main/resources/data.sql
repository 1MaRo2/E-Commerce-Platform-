INSERT INTO coupons (code, discount_value, discount_type, minimum_order_amount, maximum_discount, usage_limit, usage_count, active, valid_from, valid_until, created_at)
VALUES
    ('WELCOME10', 10.0, 'PERCENTAGE', 5.0, 10.0, 1000, 0, true, NOW(), NOW() + INTERVAL '30 days', NOW()),
    ('SAVE5', 5.0, 'FIXED', 10.0, NULL, 500, 0, true, NOW(), NOW() + INTERVAL '60 days', NOW()),
    ('MICRO25', 25.0, 'PERCENTAGE', 20.0, 20.0, 200, 0, true, NOW(), NOW() + INTERVAL '14 days', NOW()),
    ('FREESHIP', 100.0, 'PERCENTAGE', 0.0, 5.0, 1000, 0, true, NOW(), NULL, NOW());
