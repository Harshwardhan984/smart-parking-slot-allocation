package com.smartparking.repository;

import com.smartparking.model.Booking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class BookingRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<Booking> bookingMapper = (rs, rn) -> {
        Booking b = new Booking();
        b.setId(rs.getLong("id"));
        b.setSlotId(rs.getLong("slot_id"));
        b.setParkingAreaId(rs.getLong("parking_area_id"));
        b.setVehicleNumber(rs.getString("vehicle_number"));
        long gateId = rs.getLong("entry_gate_id");
        if (!rs.wasNull()) b.setEntryGateId(gateId);
        b.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        b.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        b.setDurationMinutes(rs.getInt("duration_minutes"));
        b.setStatus(rs.getString("status"));
        b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        // optional join columns
        try { b.setSlotNumber(rs.getString("slot_number")); } catch (Exception ignored) {}
        try { b.setEntryGateName(rs.getString("gate_name")); } catch (Exception ignored) {}
        return b;
    };

    public Long save(Booking booking) {
        String sql = "INSERT INTO bookings (slot_id, parking_area_id, vehicle_number, entry_gate_id, start_time, end_time, duration_minutes, status) " +
                     "VALUES (?,?,?,?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, booking.getSlotId());
            ps.setLong(2, booking.getParkingAreaId());
            ps.setString(3, booking.getVehicleNumber());
            if (booking.getEntryGateId() != null) ps.setLong(4, booking.getEntryGateId());
            else ps.setNull(4, java.sql.Types.BIGINT);
            ps.setTimestamp(5, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(6, Timestamp.valueOf(booking.getEndTime()));
            ps.setInt(7, booking.getDurationMinutes());
            ps.setString(8, "ACTIVE");
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public List<Booking> findByAreaId(Long areaId) {
        String sql = """
            SELECT b.*, ps.slot_number, g.name AS gate_name
            FROM bookings b
            LEFT JOIN parking_slots ps ON b.slot_id = ps.id
            LEFT JOIN gates g ON b.entry_gate_id = g.id
            WHERE b.parking_area_id = ?
            ORDER BY b.created_at DESC
            """;
        return jdbc.query(sql, bookingMapper, areaId);
    }

    public List<Booking> findActiveByAreaId(Long areaId) {
        String sql = """
            SELECT b.*, ps.slot_number, g.name AS gate_name
            FROM bookings b
            LEFT JOIN parking_slots ps ON b.slot_id = ps.id
            LEFT JOIN gates g ON b.entry_gate_id = g.id
            WHERE b.parking_area_id = ? AND b.status = 'ACTIVE'
            ORDER BY b.start_time
            """;
        return jdbc.query(sql, bookingMapper, areaId);
    }

    public Optional<Booking> findById(Long id) {
        String sql = """
            SELECT b.*, ps.slot_number, g.name AS gate_name
            FROM bookings b
            LEFT JOIN parking_slots ps ON b.slot_id = ps.id
            LEFT JOIN gates g ON b.entry_gate_id = g.id
            WHERE b.id = ?
            """;
        return jdbc.query(sql, bookingMapper, id).stream().findFirst();
    }

    public void updateStatus(Long id, String status) {
        jdbc.update("UPDATE bookings SET status = ? WHERE id = ?", status, id);
    }

    public int countActiveByAreaId(Long areaId) {
        return jdbc.queryForObject(
            "SELECT COUNT(*) FROM bookings WHERE parking_area_id = ? AND status = 'ACTIVE'",
            Integer.class, areaId);
    }

    // Expire bookings whose end_time has passed
    public int expireOldBookings() {
        return jdbc.update(
            "UPDATE bookings SET status = 'COMPLETED' WHERE status = 'ACTIVE' AND end_time < NOW()");
    }
}
