package com.miaratech.erp.projects;

import com.miaratech.erp.db.Database;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDao {
    private final DataSource ds = Database.getDataSource();

    public List<Project> findAll() throws SQLException {
        String sql = "select id, name, description, manager_id, deadline, status from project order by id desc";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Project> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public Project save(Project p) throws SQLException {
        String sql = "insert into project (name, description, manager_id, deadline, status) values (?,?,?,?,?) returning id";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            if (p.getManagerId()!=null) ps.setInt(3, p.getManagerId()); else ps.setNull(3, Types.INTEGER);
            if (p.getDeadline()!=null) ps.setDate(4, Date.valueOf(p.getDeadline())); else ps.setNull(4, Types.DATE);
            ps.setString(5, p.getStatus());
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) p.setId(rs.getInt(1)); }
            return p;
        }
    }

    public void update(Project p) throws SQLException {
        String sql = "update project set name=?, description=?, manager_id=?, deadline=?, status=? where id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            if (p.getManagerId()!=null) ps.setInt(3, p.getManagerId()); else ps.setNull(3, Types.INTEGER);
            if (p.getDeadline()!=null) ps.setDate(4, Date.valueOf(p.getDeadline())); else ps.setNull(4, Types.DATE);
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("delete from project where id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Project map(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        int mid = rs.getInt("manager_id");
        p.setManagerId(rs.wasNull()? null : mid);
        Date d = rs.getDate("deadline");
        p.setDeadline(d==null? null : d.toLocalDate());
        p.setStatus(rs.getString("status"));
        return p;
    }
}
