package com.smartparking.repository;

import com.smartparking.model.Admin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class AdminRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Admin> adminMapper = (rs, rowNum) -> {
        Admin a = new Admin();
        a.setId(rs.getLong("id"));
        a.setUsername(rs.getString("username"));
        a.setPassword(rs.getString("password"));
        a.setFullName(rs.getString("full_name"));
        a.setEmail(rs.getString("email"));
        return a;
    };

    public Optional<Admin> findByUsername(String username) {
        String sql = "SELECT * FROM admins WHERE username = ?";
        return jdbcTemplate.query(sql, adminMapper, username).stream().findFirst();
    }

    public void updatePassword(Long id, String encodedPassword) {
        jdbcTemplate.update("UPDATE admins SET password = ? WHERE id = ?", encodedPassword, id);
    }
}
