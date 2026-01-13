package com.example.hibernate.model.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.hibernate.model.Profesor;

public class ProfesorDAOHibernateImplTest {

    private static SessionFactory sessionFactory;
    private static StandardServiceRegistry registry;
    private static IProfesorDAO profesorDAO;

    @BeforeAll
    public static void setUp() {
        // Build a registry with H2 in-memory settings for tests
        Map<String, Object> settings = new HashMap<>();
        settings.put("hibernate.connection.driver_class", "org.h2.Driver");
        //Create the in-memory database with the schema INSTITUTO
        settings.put("hibernate.connection.url", "jdbc:h2:mem:INSTITUTO;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS INSTITUTO");
        settings.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        settings.put("hibernate.hbm2ddl.auto", "create-drop");
        settings.put("hibernate.show_sql", "false");

        registry = new StandardServiceRegistryBuilder().applySettings(settings).build();

        sessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(Profesor.class)
                .buildMetadata()
                .buildSessionFactory();

        profesorDAO = new ProfesorDAOHibernateImpl(sessionFactory);
    }

    @AfterAll
    public static void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
        if (registry != null) {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    @Test
    public void testCrudLifecycle() {
        // CREATE
        Profesor p = new Profesor();
        p.setNombre("TestNombre");
        p.setApe1("Ap1");
        p.setApe2("Ap2");

        profesorDAO.save(p);
        assertNotNull(p.getId(), "El ID debe establecerse tras save");

        Integer id = p.getId();

        // READ
        Profesor fetched = profesorDAO.findById(id);
        assertNotNull(fetched, "Debe encontrarse el profesor creado");
        assertEquals("TestNombre", fetched.getNombre());
        assertEquals("Ap1", fetched.getApe1());
        assertEquals("Ap2", fetched.getApe2()); 

        // UPDATE
        fetched.setNombre("NombreModificado");
        fetched.setApe1("Ape1 modificado");
        fetched.setApe2("Ape2 modificado");
        profesorDAO.update(fetched);

        Profesor updated = profesorDAO.findById(id);
        assertNotNull(updated);
        assertEquals("NombreModificado", updated.getNombre());
        assertEquals("Ape1 modificado", updated.getApe1());
        assertEquals("Ape2 modificado", updated.getApe2());

        // FIND ALL
        Profesor otro= new Profesor("Otro", "Apellido1", "Apellido2");
        profesorDAO.save(otro);
        Integer segundoId = otro.getId();

        List<Profesor> allProfesores = profesorDAO.findAll();
        assertEquals(2, allProfesores.size());

        for (Profesor profesor : allProfesores) {
            assertEquals(profesor.getId() == id || profesor.getId() == segundoId, true);
        }

        // DELETE
        profesorDAO.delete(updated);
        Profesor deleted = profesorDAO.findById(id);
        assertNull(deleted, "Tras delete, findById debe devolver null");


    }
}
