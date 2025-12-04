package se.iths.sofia.jdbc.dao;

import se.iths.sofia.jdbc.config.DatabaseConfig;
import se.iths.sofia.jdbc.model.Person;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PersonDAOImpl implements PersonDAO {

    public PersonDAOImpl() {
    }

    @Override
    public void insert(Person p) {
        if (p == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }

        String sql = "INSERT INTO person(first_name, last_name, dob, income) VALUES (?, ?, ?, ?)";


        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, p.getFirstName());
            pstmt.setString(2, p.getLastName());


            // DOB
            if (p.getDob() != null) {
                pstmt.setDate(3, Date.valueOf(p.getDob()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            // Income
            if (p.getIncome() != null) {
                pstmt.setDouble(4, p.getIncome());
            } else {
                pstmt.setNull(4, Types.DOUBLE);
            }


            pstmt.executeUpdate();


        } catch (SQLException e) {
            throw new RuntimeException("Insert failed", e);
        }

    }

    @Override
    public List<Person> findAll() {
        String sql = "SELECT person_id, first_name, last_name, dob, income FROM person";
        List<Person> persons = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                // DOB: hantera null
                Date sqlDob = rs.getDate("dob");
                LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                // Income: hantera null
                double incomeValue = rs.getDouble("income");
                Double income = rs.wasNull() ? null : incomeValue;

                Person p = new Person(
                        rs.getInt("person_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        dob,
                        income

                );
                persons.add(p);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }

        return persons;

    }


    @Override
    public void delete(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }

        String sql = "DELETE FROM person WHERE person_id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int row = pstmt.executeUpdate();

            if (row == 0) {
                System.out.println("Ingen person med det id:t fanns att ta bort.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Delete failed", e);
        }

    }

    @Override
    public void update(Person p) {

        if (p == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }
        if (p.getId() == null) {
            throw new IllegalArgumentException("Person ID cannot be null for update");
        }


        String sql = "UPDATE person SET first_name = ?, last_name = ?, dob = ?, income = ? WHERE person_id = ? ";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, p.getFirstName());
            pstmt.setString(2, p.getLastName());

            // DOB
            if (p.getDob() != null) {
                pstmt.setDate(3, Date.valueOf(p.getDob()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            // Income
            if (p.getIncome() != null) {
                pstmt.setDouble(4, p.getIncome());
            } else {
                pstmt.setNull(4, Types.DOUBLE);
            }

            // ID
            pstmt.setInt(5, p.getId());

            int rows = pstmt.executeUpdate();

            if (rows == 0) {
                System.out.println("Ingen person uppdaterades — kontrollera ID.");
            }


        } catch (SQLException e) {
            throw new RuntimeException("Update failed", e);
        }

    }

    @Override
    public Person findById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("id cannot be null");
        }

        String sql = "SELECT person_id, first_name, last_name, dob, income FROM person WHERE person_id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {

                    Date sqlDob = rs.getDate("dob");
                    LocalDate dob = (sqlDob != null) ? sqlDob.toLocalDate() : null;

                    double incomeValue = rs.getDouble("income");
                    Double income = rs.wasNull() ? null : incomeValue;

                    return new Person(
                            rs.getInt("person_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            dob,
                            income
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("findById failed", e);
        }

        return null; // ingen person hittades
    }


}
