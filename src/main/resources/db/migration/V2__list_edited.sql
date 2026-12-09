ALTER TABLE user_lists
    ADD COLUMN last_edited TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

CREATE OR REPLACE FUNCTION update_user_lists_last_edited()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_edited = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_user_lists_last_edited
    BEFORE UPDATE ON user_lists
    FOR EACH ROW
    EXECUTE FUNCTION update_user_lists_last_edited();
