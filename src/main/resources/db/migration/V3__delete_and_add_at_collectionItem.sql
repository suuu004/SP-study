ALTER TABLE collection_item
DROP COLUMN visibility;

ALTER TABLE collection_item
    ADD COLUMN memo TEXT;