CREATE OR REPLACE FUNCTION prevent_duplicate_active_order()
    RETURNS trigger AS $$
DECLARE
    v_user_id uuid;
BEGIN
    SELECT o.user_id
    INTO v_user_id
    FROM orders o
    WHERE o.id = NEW.order_id;

    IF EXISTS (
        SELECT 1
        FROM items i
                 JOIN orders o ON o.id = i.order_id
        WHERE i.book_id = NEW.book_id
          AND o.user_id = v_user_id
          AND o.status IN ('Created', 'Pending', 'Success')
    ) THEN
        RAISE EXCEPTION 'Duplicate active order';
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_prevent_duplicate
    BEFORE INSERT ON items
    FOR EACH ROW
EXECUTE FUNCTION prevent_duplicate_active_order();