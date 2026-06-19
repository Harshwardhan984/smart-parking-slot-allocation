-- Default admin user (password: Admin@123)
INSERT INTO admins (username, password, full_name, email)
VALUES ('admin', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewFdxSJX2mXKjqGi', 'System Administrator', 'admin@smartparking.com')
ON CONFLICT (username) DO NOTHING;
