package com.smartparking.repository;

import com.smartparking.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ParkingAreaRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<ParkingArea> areaMapper = (rs, rn) -> {
        ParkingArea a = new ParkingArea();
        a.setId(rs.getLong("id"));
        a.setName(rs.getString("name"));
        a.setDescription(rs.getString("description"));
        a.setTotalFloors(rs.getInt("total_floors"));
        a.setGridRows(rs.getInt("grid_rows"));
        a.setGridCols(rs.getInt("grid_cols"));
        return a;
    };

    private final RowMapper<Gate> gateMapper = (rs, rn) -> {
        Gate g = new Gate();
        g.setId(rs.getLong("id"));
        g.setParkingAreaId(rs.getLong("parking_area_id"));
        g.setName(rs.getString("name"));
        g.setGateType(rs.getString("gate_type"));
        g.setGridRow(rs.getInt("grid_row"));
        g.setGridCol(rs.getInt("grid_col"));
        g.setFloor(rs.getInt("floor"));
        g.setActive(rs.getBoolean("is_active"));
        return g;
    };

    private final RowMapper<Lift> liftMapper = (rs, rn) -> {
        Lift l = new Lift();
        l.setId(rs.getLong("id"));
        l.setParkingAreaId(rs.getLong("parking_area_id"));
        l.setName(rs.getString("name"));
        l.setGridRow(rs.getInt("grid_row"));
        l.setGridCol(rs.getInt("grid_col"));
        l.setServesFloors(rs.getString("serves_floors"));
        l.setActive(rs.getBoolean("is_active"));
        return l;
    };

    private final RowMapper<ParkingSlot> slotMapper = (rs, rn) -> {
        ParkingSlot s = new ParkingSlot();
        s.setId(rs.getLong("id"));
        s.setParkingAreaId(rs.getLong("parking_area_id"));
        s.setSlotNumber(rs.getString("slot_number"));
        s.setFloor(rs.getInt("floor"));
        s.setGridRow(rs.getInt("grid_row"));
        s.setGridCol(rs.getInt("grid_col"));
        s.setSlotType(rs.getString("slot_type"));
        s.setStatus(rs.getString("status"));
        return s;
    };

    private final RowMapper<AreaObstacle> obstacleMapper = (rs, rn) -> {
        AreaObstacle o = new AreaObstacle();
        o.setId(rs.getLong("id"));
        o.setParkingAreaId(rs.getLong("parking_area_id"));
        o.setObstacleType(rs.getString("obstacle_type"));
        o.setGridRow(rs.getInt("grid_row"));
        o.setGridCol(rs.getInt("grid_col"));
        o.setFloor(rs.getInt("floor"));
        o.setLabel(rs.getString("label"));
        return o;
    };

    // ---- Parking Area CRUD ----
    public List<ParkingArea> findAll() {
        return jdbc.query("SELECT * FROM parking_areas ORDER BY id", areaMapper);
    }

    public Optional<ParkingArea> findById(Long id) {
        return jdbc.query("SELECT * FROM parking_areas WHERE id = ?", areaMapper, id).stream().findFirst();
    }

    public Long save(ParkingArea area) {
        String sql = "INSERT INTO parking_areas (name, description, total_floors, grid_rows, grid_cols) VALUES (?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, area.getName());
            ps.setString(2, area.getDescription());
            ps.setInt(3, area.getTotalFloors());
            ps.setInt(4, area.getGridRows());
            ps.setInt(5, area.getGridCols());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(ParkingArea area) {
        jdbc.update("UPDATE parking_areas SET name=?, description=?, total_floors=?, grid_rows=?, grid_cols=? WHERE id=?",
                area.getName(), area.getDescription(), area.getTotalFloors(), area.getGridRows(), area.getGridCols(), area.getId());
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM parking_areas WHERE id = ?", id);
    }

    // ---- Gates ----
    public List<Gate> findGatesByArea(Long areaId) {
        return jdbc.query("SELECT * FROM gates WHERE parking_area_id = ?", gateMapper, areaId);
    }

    public Long saveGate(Gate gate) {
        String sql = "INSERT INTO gates (parking_area_id, name, gate_type, grid_row, grid_col, floor) VALUES (?,?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, gate.getParkingAreaId());
            ps.setString(2, gate.getName());
            ps.setString(3, gate.getGateType());
            ps.setInt(4, gate.getGridRow());
            ps.setInt(5, gate.getGridCol());
            ps.setInt(6, gate.getFloor());
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public void deleteGate(Long id) {
        jdbc.update("DELETE FROM gates WHERE id = ?", id);
    }

    public Optional<Gate> findGateById(Long id) {
        return jdbc.query("SELECT * FROM gates WHERE id = ?", gateMapper, id).stream().findFirst();
    }

    // ---- Lifts ----
    public List<Lift> findLiftsByArea(Long areaId) {
        return jdbc.query("SELECT * FROM lifts WHERE parking_area_id = ?", liftMapper, areaId);
    }

    public Long saveLift(Lift lift) {
        String sql = "INSERT INTO lifts (parking_area_id, name, grid_row, grid_col, serves_floors) VALUES (?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, lift.getParkingAreaId());
            ps.setString(2, lift.getName());
            ps.setInt(3, lift.getGridRow());
            ps.setInt(4, lift.getGridCol());
            ps.setString(5, lift.getServesFloors());
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public void deleteLift(Long id) {
        jdbc.update("DELETE FROM lifts WHERE id = ?", id);
    }

    // ---- Slots ----
    public List<ParkingSlot> findSlotsByArea(Long areaId) {
        return jdbc.query("SELECT * FROM parking_slots WHERE parking_area_id = ? ORDER BY slot_number", slotMapper, areaId);
    }

    public List<ParkingSlot> findSlotsByAreaAndFloor(Long areaId, int floor) {
        return jdbc.query("SELECT * FROM parking_slots WHERE parking_area_id = ? AND floor = ?", slotMapper, areaId, floor);
    }

    public List<ParkingSlot> findAvailableSlots(Long areaId, int floor) {
        return jdbc.query("SELECT * FROM parking_slots WHERE parking_area_id = ? AND floor = ? AND status = 'AVAILABLE'",
                slotMapper, areaId, floor);
    }

    public Long saveSlot(ParkingSlot slot) {
        String sql = "INSERT INTO parking_slots (parking_area_id, slot_number, floor, grid_row, grid_col, slot_type, status) VALUES (?,?,?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, slot.getParkingAreaId());
            ps.setString(2, slot.getSlotNumber());
            ps.setInt(3, slot.getFloor());
            ps.setInt(4, slot.getGridRow());
            ps.setInt(5, slot.getGridCol());
            ps.setString(6, slot.getSlotType());
            ps.setString(7, slot.getStatus() != null ? slot.getStatus() : "AVAILABLE");
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public void updateSlotStatus(Long slotId, String status) {
        jdbc.update("UPDATE parking_slots SET status = ? WHERE id = ?", status, slotId);
    }

    public void deleteSlot(Long id) {
        jdbc.update("DELETE FROM parking_slots WHERE id = ?", id);
    }

    public Optional<ParkingSlot> findSlotById(Long id) {
        return jdbc.query("SELECT * FROM parking_slots WHERE id = ?", slotMapper, id).stream().findFirst();
    }

    // ---- Obstacles ----
    public List<AreaObstacle> findObstaclesByArea(Long areaId) {
        return jdbc.query("SELECT * FROM area_obstacles WHERE parking_area_id = ?", obstacleMapper, areaId);
    }

    public Long saveObstacle(AreaObstacle obstacle) {
        String sql = "INSERT INTO area_obstacles (parking_area_id, obstacle_type, grid_row, grid_col, floor, label) VALUES (?,?,?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, obstacle.getParkingAreaId());
            ps.setString(2, obstacle.getObstacleType());
            ps.setInt(3, obstacle.getGridRow());
            ps.setInt(4, obstacle.getGridCol());
            ps.setInt(5, obstacle.getFloor());
            ps.setString(6, obstacle.getLabel());
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public void deleteObstacle(Long id) {
        jdbc.update("DELETE FROM area_obstacles WHERE id = ?", id);
    }

    public void deleteObstaclesByArea(Long areaId) {
        jdbc.update("DELETE FROM area_obstacles WHERE parking_area_id = ?", areaId);
    }
}
