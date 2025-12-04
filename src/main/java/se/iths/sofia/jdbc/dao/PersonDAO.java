package se.iths.sofia.jdbc.dao;

import se.iths.sofia.jdbc.model.Person;

import java.util.List;

public interface PersonDAO {

    void insert(Person person);

    List<Person> findAll();

    void delete(Integer id);

    void update(Person person);

    Person findById(Integer id);

}
