package com.miaratech.erp.projects;

import com.miaratech.erp.db.Database;
import com.miaratech.erp.hr.Employee;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {
    private final DataSource ds = Database.getDataSource();

    public List<Task> findByProjectAndStatus(int projectId, String status) throws SQLException {
        String sql = "select t.id, t.project_id, t.title, t.description, t.assignee_id, t.status, t.deadline, " +
                "p.name as project_name, (e.first_name || ' ' || e.last_name) as assignee_name " +
                "from task t join project p on p.id=t.project_id " +
                "left join employee e on e.id=t.assignee_id " +
                "where t.project_id=? and t.status=? order by t.id desc";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                List<Task> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public List<Project> findProjects() throws SQLException {
        String sql = "select id, name, description, manager_id, deadline, status from project order by name";
        List<Project> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Project p = new Project();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                int mid = rs.getInt("manager_id"); p.setManagerId(rs.wasNull()? null : mid);
                Date d = rs.getDate("deadline"); p.setDeadline(d==null? null : d.toLocalDate());
                p.setStatus(rs.getString("status"));
                list.add(p);
            }
        }
        return list;
    }

    public Task save(Task t) throws SQLException {
        String sql = "insert into task (project_id, title, description, assignee_id, status, deadline) values (?,?,?,?,?,?) returning id";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, t.getProjectId());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getDescription());
            if (t.getAssigneeId()!=null) ps.setInt(4, t.getAssigneeId()); else ps.setNull(4, Types.INTEGER);
            ps.setString(5, t.getStatus());
            if (t.getDeadline()!=null) ps.setDate(6, Date.valueOf(t.getDeadline())); else ps.setNull(6, Types.DATE);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) t.setId(rs.getInt(1)); }
            return t;
        }
    }

    public void update(Task t) throws SQLException {
        String sql = "update task set title=?, description=?, assignee_id=?, status=?, deadline=? where id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getTitle());
            ps.setString(2, t.getDescription());
            if (t.getAssigneeId()!=null) ps.setInt(3, t.getAssigneeId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, t.getStatus());
            if (t.getDeadline()!=null) ps.setDate(5, Date.valueOf(t.getDeadline())); else ps.setNull(5, Types.DATE);
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("update task set status=? where id=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setProjectId(rs.getInt("project_id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        int aid = rs.getInt("assignee_id"); t.setAssigneeId(rs.wasNull()? null : aid);
        t.setStatus(rs.getString("status"));
        Date d = rs.getDate("deadline"); t.setDeadline(d==null? null : d.toLocalDate());
        try { t.setProjectName(rs.getString("project_name")); } catch (SQLException ignored) {}
        try { t.setAssigneeName(rs.getString("assignee_name")); } catch (SQLException ignored) {}
        return t;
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
