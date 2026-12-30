ALTER TABLE task ADD COLUMN owner_username VARCHAR(100);
CREATE INDEX idx_task_owner_username ON task (owner_username);
