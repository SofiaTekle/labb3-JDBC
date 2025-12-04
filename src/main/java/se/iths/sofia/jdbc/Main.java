package se.iths.sofia.jdbc;

import se.iths.sofia.jdbc.dao.PersonDAO;
import se.iths.sofia.jdbc.dao.PersonDAOImpl;
import se.iths.sofia.jdbc.model.Person;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException {

        PersonDAO dao = new PersonDAOImpl();

        //  -------- Insert ny person --------
        Person p = new Person();
        p.setFirstName("Juan");
        p.setLastName("Andersson");
        p.setDob(LocalDate.of(1993, 5, 1));
        p.setIncome(55000.0);

        dao.insert(p);
        System.out.println("Inserting person " + p.getFirstName() + " " + p.getLastName());


        // -------- Hämta alla personer --------
        List<Person> allPersons = dao.findAll();
        System.out.println("Alla personer:");
        allPersons.forEach(System.out::println);


        // -------- Hämta en person efter id --------
        int idToFind = allPersons.stream().findFirst().get().getId(); // tar första personens id
        Person found = dao.findById(idToFind);
        System.out.println("Hittad person " + found + "med id: " + found.getId());


        //  -------- Update person --------
        found.setIncome(40000.0);
        dao.update(found);
        System.out.println("Person uppdaterad med nytt income: " + found);


        // -------- Delete person --------
        dao.delete(found.getId());
        System.out.println("Person med id: " + found.getId());

        Person check = dao.findById(found.getId());
        if (check == null) {
            System.out.println("Personen finns inte längre i databasen.");
        }

    }
}
