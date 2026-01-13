package com.example.hibernate.model.dao;

import java.util.List;
import com.example.hibernate.model.Profesor;

public interface IProfesorDAO {

    void save(Profesor profesor);

    void update(Profesor profesor);

    void delete(Profesor profesor);

    Profesor findById(Integer id);

    List<Profesor> findAll();

}
