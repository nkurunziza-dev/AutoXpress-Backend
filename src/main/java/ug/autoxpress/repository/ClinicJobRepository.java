package ug.autoxpress.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ClinicJobRepository {
    private final JdbcTemplate jdbc;

    public ClinicJobRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<ClinicJobView> findAll() {
        return jdbc.query(selectSql() + " ORDER BY j.job_date DESC, j.job_id DESC", this::map);
    }

    public ClinicJobView findById(long id) {
        return jdbc.queryForObject(selectSql() + " WHERE j.job_id = ?", this::map, id);
    }

    public ServicePrice findService(int serviceId) {
        return jdbc.queryForObject("SELECT standard_fee, charged_per_tire FROM clinic_service WHERE service_id = ?",
                (rs, row) -> new ServicePrice(rs.getBigDecimal("standard_fee"), rs.getBoolean("charged_per_tire")), serviceId);
    }

    public List<ClinicServiceView> findServices() {
        return jdbc.query("SELECT service_id, name, standard_fee, charged_per_tire FROM clinic_service ORDER BY service_id",
                (rs, row) -> new ClinicServiceView(rs.getInt("service_id"), rs.getString("name"),
                        rs.getBigDecimal("standard_fee"), rs.getBoolean("charged_per_tire")));
    }

    public long insert(String plate, int serviceId, int tireCount, LocalDate date, BigDecimal fee) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement("""
                    INSERT INTO clinic_job (vehicle_plate, service_id, tire_count, job_date, fee_charged)
                    VALUES (?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, plate); ps.setInt(2, serviceId); ps.setInt(3, tireCount);
            ps.setObject(4, date); ps.setBigDecimal(5, fee); return ps;
        }, key);
        return key.getKey().longValue();
    }

    public void update(long id, String plate, int serviceId, int tireCount, LocalDate date, BigDecimal fee) {
        int changed = jdbc.update("""
                UPDATE clinic_job SET vehicle_plate = ?, service_id = ?, tire_count = ?, job_date = ?, fee_charged = ?
                WHERE job_id = ?
                """, plate, serviceId, tireCount, date, fee, id);
        if (changed == 0) throw new IllegalArgumentException("Clinic job was not found: " + id);
    }

    public void delete(long id) {
        int changed = jdbc.update("DELETE FROM clinic_job WHERE job_id = ?", id);
        if (changed == 0) throw new IllegalArgumentException("Clinic job was not found: " + id);
    }

    private String selectSql() {
        return """
                SELECT j.job_id, j.vehicle_plate, j.service_id, cs.name AS service_name,
                       j.tire_count, j.job_date, j.fee_charged
                FROM clinic_job j JOIN clinic_service cs ON cs.service_id = j.service_id
                """;
    }

    private ClinicJobView map(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        return new ClinicJobView(rs.getLong("job_id"), rs.getString("vehicle_plate"),
                rs.getInt("service_id"), rs.getString("service_name"), rs.getInt("tire_count"),
                rs.getDate("job_date").toLocalDate(), rs.getBigDecimal("fee_charged"));
    }

    public record ServicePrice(BigDecimal fee, boolean perTire) {}
    public record ClinicServiceView(int serviceId, String name, BigDecimal standardFee, boolean chargedPerTire) {}
    public record ClinicJobView(long jobId, String vehiclePlate, int serviceId, String serviceName,
                                int tireCount, LocalDate jobDate, BigDecimal feeCharged) {}
}
