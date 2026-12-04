ALTER TABLE product
ALTER COLUMN released_at TYPE TIMESTAMP(6)
    USING released_at::timestamp;