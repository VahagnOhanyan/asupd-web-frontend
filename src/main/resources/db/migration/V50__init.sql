-- daily_work table
CREATE INDEX IF NOT EXISTS idx_daily_work_user_id
    ON daily_work (user_id);

-- user_subordination table
CREATE INDEX IF NOT EXISTS idx_user_subordination_user_id
    ON user_subordination (user_id);
CREATE INDEX IF NOT EXISTS idx_user_subordination_user_sub_id
    ON user_subordination (user_sub_id);

-- project_manager table
CREATE INDEX IF NOT EXISTS idx_project_manager_user_id
    ON project_manager (user_id);

-- user_stage table
CREATE INDEX IF NOT EXISTS idx_user_stage_user_id
    ON user_stage (user_id);

