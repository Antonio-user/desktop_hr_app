package com.miaratech.erp.finance;

import com.miaratech.erp.db.Database;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDao {
    private final DataSource ds = Database.getDataSource();

    public List<Client> findAll() throws SQLException {
        String sql = "select id, name, contact, email, phone from client order by id desc";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Client> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public Client save(Client cl) throws SQLException {
        String sql = "insert into client (name, contact, email, phone) values (?,?,?,?) returning id";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.getName());
            ps.setString(2, cl.getContact());
            ps.setString(3, cl.getEmail());
            ps.setString(4, cl.getPhone());
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) cl.setId(rs.getInt(1)); }
            return cl;
        }
    }

    public void update(Client cl) throws SQLException {
        String sql = "update client set name=?, contact=?, email=?, phone=? where id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.getName());
            ps.setString(2, cl.getContact());
            ps.setString(3, cl.getEmail());
            ps.setString(4, cl.getPhone());
            ps.setInt(5, cl.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("delete from client where id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setContact(rs.getString("contact"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        return c;
    }
}
