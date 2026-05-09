ALTER TABLE currency_rates ALTER COLUMN rate_to_usd TYPE NUMERIC(38,2) USING rate_to_usd::NUMERIC(38,2);
