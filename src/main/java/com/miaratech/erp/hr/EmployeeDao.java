package com.miaratech.erp.hr;

import com.miaratech.erp.db.Database;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {
    private final DataSource ds = Database.getDataSource();

    public List<Employee> findAll() throws SQLException {
        String sql = "select id, first_name, last_name, position, contract_type, hire_date, status from employee order by id desc";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Employee> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public Employee save(Employee e) throws SQLException {
        String sql = "insert into employee (first_name, last_name, position, contract_type, hire_date, status) values (?,?,?,?,?,?) returning id";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getFirstName());
            ps.setString(2, e.getLastName());
            ps.setString(3, e.getPosition());
            ps.setString(4, e.getContractType());
            if (e.getHireDate() != null) ps.setDate(5, Date.valueOf(e.getHireDate())); else ps.setNull(5, Types.DATE);
            ps.setString(6, e.getStatus());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                    return e;
                }
            }
        }
        throw new SQLException("Insert failed");
    }

    public void update(Employee e) throws SQLException {
        String sql = "update employee set first_name=?, last_name=?, position=?, contract_type=?, hire_date=?, status=? where id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getFirstName());
            ps.setString(2, e.getLastName());
            ps.setString(3, e.getPosition());
            ps.setString(4, e.getContractType());
            if (e.getHireDate() != null) ps.setDate(5, Date.valueOf(e.getHireDate())); else ps.setNull(5, Types.DATE);
            ps.setString(6, e.getStatus());
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("delete from employee where id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setFirstName(rs.getString("first_name"));
        e.setLastName(rs.getString("last_name"));
        e.setPosition(rs.getString("position"));
        e.setContractType(rs.getString("contract_type"));
        Date hd = rs.getDate("hire_date");
        e.setHireDate(hd != null ? hd.toLocalDate() : null);
        e.setStatus(rs.getString("status"));
        return e;
    }
}
