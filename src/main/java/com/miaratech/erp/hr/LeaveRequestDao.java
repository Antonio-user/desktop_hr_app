package com.miaratech.erp.hr;

import com.miaratech.erp.db.Database;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveRequestDao {
    private final DataSource ds = Database.getDataSource();

    public List<LeaveRequest> findAll() throws SQLException {
        String sql = "select lr.id, lr.employee_id, lr.type, lr.start_date, lr.end_date, lr.status, " +
                "e.first_name || ' ' || e.last_name as employee_name " +
                "from leave_request lr join employee e on e.id = lr.employee_id order by lr.id desc";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<LeaveRequest> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public LeaveRequest save(LeaveRequest lr) throws SQLException {
        String sql = "insert into leave_request (employee_id, type, start_date, end_date, status) values (?,?,?,?,?) returning id";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, lr.getEmployeeId());
            ps.setString(2, lr.getType());
            ps.setDate(3, Date.valueOf(lr.getStartDate()));
            ps.setDate(4, Date.valueOf(lr.getEndDate()));
            ps.setString(5, lr.getStatus());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lr.setId(rs.getInt(1));
                    return lr;
                }
            }
        }
        throw new SQLException("Insert failed");
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("update leave_request set status=? where id=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("delete from leave_request where id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private LeaveRequest map(ResultSet rs) throws SQLException {
        LeaveRequest lr = new LeaveRequest();
        lr.setId(rs.getInt("id"));
        lr.setEmployeeId(rs.getInt("employee_id"));
        lr.setType(rs.getString("type"));
        Date sd = rs.getDate("start_date");
        Date ed = rs.getDate("end_date");
        lr.setStartDate(sd != null ? sd.toLocalDate() : null);
        lr.setEndDate(ed != null ? ed.toLocalDate() : null);
        lr.setStatus(rs.getString("status"));
        try {
            lr.setEmployeeName(rs.getString("employee_name"));
        } catch (SQLException ignored) {}
        return lr;
    }

    public List<Employee> findEmployees() throws SQLException {
        String sql = "select id, first_name, last_name, position, contract_type, hire_date, status from employee order by last_name, first_name";
        List<Employee> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Employee e = new Employee();
                e.setId(rs.getInt("id"));
                e.setFirstName(rs.getString("first_name"));
                e.setLastName(rs.getString("last_name"));
                e.setPosition(rs.getString("position"));
                e.setContractType(rs.getString("contract_type"));
                Date hd = rs.getDate("hire_date");
                e.setHireDate(hd != null ? hd.toLocalDate() : null);
                e.setStatus(rs.getString("status"));
                list.add(e);
            }
        }
        return list;
    }
}
