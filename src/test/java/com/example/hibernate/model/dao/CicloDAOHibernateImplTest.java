package com.example.hibernate.model.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.hibernate.model.Ciclo;
import com.example.hibernate.util.HibernateUtil;

class CicloDAOHibernateImplTest {

    private static SessionFactory sessionFactory;
    private CicloDAOHibernateImpl cicloDAO;

    @BeforeAll
    static void setUpClass() {
        // Usa HibernateUtil (cargará hibernate.properties de test)
        sessionFactory = HibernateUtil.getInstance().getSessionFactory();

        // String url = sessionFactory.getProperties().get("hibernate.connection.url").toString();
        // System.out.println(">>> Base de datos usada en tests: " + url);
    }

    @AfterAll
    static void tearDownClass() {
        HibernateUtil.shutdown();
    }

    @BeforeEach
    void setUp() {
        cicloDAO = new CicloDAOHibernateImpl(sessionFactory);
    }

    @Test
    void testSaveAndFindById() {
        Ciclo ciclo = new Ciclo("DAW", 1500);

        cicloDAO.save(ciclo);

        assertNotNull(ciclo.getIdCiclo());

        Ciclo encontrado = cicloDAO.findById(ciclo.getIdCiclo());
        assertNotNull(encontrado);
        assertEquals("DAW", encontrado.getNombre());
        assertEquals(1500, encontrado.getHoras());
    }

    @Test
    void testFindAll() {
        cicloDAO.save(new Ciclo("ASIR", 1200));
        cicloDAO.save(new Ciclo("DAM", 1400));

        List<Ciclo> ciclos = cicloDAO.findAll();
        assertEquals(2, ciclos.size());
    }

    @Test
    void testUpdate() {
        Ciclo ciclo = new Ciclo("SMR", 1000);
        cicloDAO.save(ciclo);

        ciclo.setNombre("SMR Actualizado");
        cicloDAO.update(ciclo);

        Ciclo actualizado = cicloDAO.findById(ciclo.getIdCiclo());
        assertEquals("SMR Actualizado", actualizado.getNombre());
        // No cambiamos las horas, pero comprobamos que siguen siendo las mismas
        assertEquals(1000, actualizado.getHoras());

    }

    @Test
    void testDelete() {
        Ciclo ciclo = new Ciclo("Peluquería", 1000);
        // Cuando guardamos, Hibernate se le asigna un id
        cicloDAO.save(ciclo);

        Integer id = ciclo.getIdCiclo();
        assertNotNull(cicloDAO.findById(id));

        cicloDAO.delete(ciclo);

        Ciclo borrado = cicloDAO.findById(id);
        assertNull(borrado);
    }

    @Test
    public void testDeleteNonExistingCiclo() {
        Ciclo ciclo = new Ciclo("NoExiste", 500);
        ciclo.setIdCiclo(999); // ID que no existe

        try {
            cicloDAO.delete(ciclo);
            // Si llegamos aquí, NO se lanzó la excepción y debería lanzarla, por lo tanto
            // forzamos el fallo
            fail("Se esperaba IllegalArgumentException al borrar un ciclo inexistente");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("No existe ningún Ciclo con id 999"),
                    "El mensaje de la excepción debe indicar que el ciclo no existe");
        }
    }

}
