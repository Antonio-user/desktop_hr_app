package com.miaratech.erp.productivity;

import com.miaratech.erp.db.Database;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkLogDao {
    private final DataSource ds = Database.getDataSource();

    public List<WorkLog> findAll() throws SQLException {
        String sql = "select wl.id, wl.task_id, wl.employee_id, wl.hours, wl.work_date, " +
                "t.title as task_title, (e.first_name || ' ' || e.last_name) as employee_name " +
                "from work_log wl " +
                "join task t on t.id = wl.task_id " +
                "join employee e on e.id = wl.employee_id " +
                "order by wl.work_date desc, wl.id desc";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<WorkLog> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public WorkLog save(WorkLog wl) throws SQLException {
        String sql = "insert into work_log (task_id, employee_id, hours, work_date) values (?,?,?,?) returning id";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, wl.getTaskId());
            ps.setInt(2, wl.getEmployeeId());
            ps.setDouble(3, wl.getHours());
            if (wl.getWorkDate() != null) ps.setDate(4, Date.valueOf(wl.getWorkDate()));
            else ps.setNull(4, Types.DATE);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) wl.setId(rs.getInt(1));
            }
            return wl;
        }
    }

    public void update(WorkLog wl) throws SQLException {
        String sql = "update work_log set task_id=?, employee_id=?, hours=?, work_date=? where id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, wl.getTaskId());
            ps.setInt(2, wl.getEmployeeId());
            ps.setDouble(3, wl.getHours());
            if (wl.getWorkDate() != null) ps.setDate(4, Date.valueOf(wl.getWorkDate()));
            else ps.setNull(4, Types.DATE);
            ps.setInt(5, wl.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("delete from work_log where id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<String> findTaskTitles() throws SQLException {
        String sql = "select distinct title from task order by title";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getString("title"));
            return list;
        }
    }

    public List<String> findEmployeeNames() throws SQLException {
        String sql = "select distinct (first_name || ' ' || last_name) as name from employee order by name";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getString("name"));
            return list;
        }
    }

    public int findTaskIdByTitle(String title) throws SQLException {
        String sql = "select id from task where title = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                throw new SQLException("Task not found: " + title);
            }
        }
    }

    public int findEmployeeIdByName(String name) throws SQLException {
        String sql = "select id from employee where (first_name || ' ' || last_name) = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                throw new SQLException("Employee not found: " + name);
            }
        }
    }

    private WorkLog map(ResultSet rs) throws SQLException {
        WorkLog wl = new WorkLog();
        wl.setId(rs.getInt("id"));
        wl.setTaskId(rs.getInt("task_id"));
        wl.setEmployeeId(rs.getInt("employee_id"));
        wl.setHours(rs.getDouble("hours"));
        Date d = rs.getDate("work_date");
        wl.setWorkDate(d != null ? d.toLocalDate() : null);
        wl.setTaskTitle(rs.getString("task_title"));
        wl.setEmployeeName(rs.getString("employee_name"));
        return wl;
    }
}
