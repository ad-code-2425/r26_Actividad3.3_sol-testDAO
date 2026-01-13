package com.example.hibernate;

import java.util.List;
import java.util.Scanner;

import org.hibernate.SessionFactory;

import com.example.hibernate.model.Profesor;
import com.example.hibernate.model.dao.IProfesorDAO;
import com.example.hibernate.model.dao.ProfesorDAOHibernateImpl;
import com.example.hibernate.util.HibernateUtil;

public class MainProfeApp {

    private static Scanner scanner = new Scanner(System.in);
    private static IProfesorDAO profesorDAO;

    public static void main(String[] args) {

        SessionFactory sessionFactory = HibernateUtil.getInstance().getSessionFactory();
        profesorDAO = new ProfesorDAOHibernateImpl(sessionFactory);

        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            int opcion = leerEntero("Elige una opción: ");

            switch (opcion) {
                case 1:
                    listarProfesores();
                    break;
                case 2:
                    crearProfesor();
                    break;
                case 3:
                    actualizarProfesor();
                    break;
                case 4:
                    eliminarProfesor();
                    break;
                case 5:
                    consultarProfesorPorId();
                    break;
                case 0:
                    salir = true;
                    System.out.println("Saliendo de la aplicación...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }

        scanner.close();
        sessionFactory.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n==============================");
        System.out.println(" GESTIÓN DE PROFESORES (Hibernate)");
        System.out.println("==============================");
        System.out.println("1. Listar profesores");
        System.out.println("2. Crear profesor");
        System.out.println("3. Actualizar profesor por ID");
        System.out.println("4. Eliminar profesor por ID");
        System.out.println("5. Consultar profesor por ID");
        System.out.println("0. Salir");
        System.out.println("==============================");
    }

    private static void listarProfesores() {
        System.out.println("\n--- LISTADO DE PROFESORES ---");
        List<Profesor> profesores = profesorDAO.findAll();
        if (profesores.isEmpty()) {
            System.out.println("No hay profesores registrados.");
        } else {
            for (Profesor p : profesores) {
                mostrarProfesor(p);
            }
        }
    }

    private static void crearProfesor() {
        System.out.println("\n--- CREAR PROFESOR ---");
        String nombre = leerTexto("Nombre: ");
        String ape1 = leerTexto("Apellido 1: ");
        String ape2 = leerTexto("Apellido 2: ");

        Profesor profesor = new Profesor();
        profesor.setNombre(nombre);
        profesor.setApe1(ape1);
        profesor.setApe2(ape2);

        profesorDAO.save(profesor);
        System.out.println("Profesor creado correctamente con ID: " + profesor.getId());
    }

    private static void actualizarProfesor() {
        System.out.println("\n--- ACTUALIZAR PROFESOR ---");
        int id = leerEntero("Introduce el ID del profesor a actualizar: ");

        Profesor profesor = profesorDAO.findById(id);
        if (profesor == null) {
            System.out.println("No existe un profesor con ID " + id);
            return;
        }

        System.out.println("Profesor actual:");
        mostrarProfesor(profesor);

        String nuevoNombre = leerTexto("Nuevo nombre (dejar vacío para no cambiar): ");
        if (!nuevoNombre.isEmpty()) {
            profesor.setNombre(nuevoNombre);
        }

        String nuevoApe1 = leerTexto("Nuevo apellido 1 (dejar vacío para no cambiar): ");
        if (!nuevoApe1.isEmpty()) {
            profesor.setApe1(nuevoApe1);
        }

        String nuevoApe2 = leerTexto("Nuevo apellido 2 (dejar vacío para no cambiar): ");
        if (!nuevoApe2.isEmpty()) {
            profesor.setApe2(nuevoApe2);
        }

        profesorDAO.update(profesor);
        System.out.println("Profesor actualizado correctamente.");
    }

    private static void eliminarProfesor() {
        System.out.println("\n--- ELIMINAR PROFESOR ---");
        int id = leerEntero("Introduce el ID del profesor a eliminar: ");

        Profesor profesor = profesorDAO.findById(id);
        if (profesor == null) {
            System.out.println("No existe un profesor con ID " + id);
            return;
        }

        mostrarProfesor(profesor);
        String confirmacion = leerTexto("¿Seguro que deseas eliminarlo? (s/n): ");
        if (confirmacion.equalsIgnoreCase("s")) {
            profesorDAO.delete(profesor);
            System.out.println("Profesor eliminado correctamente.");
        } else {
            System.out.println("Eliminación cancelada.");
        }
    }

    private static void consultarProfesorPorId() {
        System.out.println("\n--- CONSULTAR PROFESOR POR ID ---");
        int id = leerEntero("Introduce el ID del profesor: ");

        Profesor profesor = profesorDAO.findById(id);
        if (profesor == null) {
            System.out.println("No existe un profesor con ID " + id);
        } else {
            mostrarProfesor(profesor);
        }
    }

    private static void mostrarProfesor(Profesor p) {
        System.out.println("ID: " + p.getId() +
                " | Nombre: " + p.getNombre() +
                " | Ape1: " + p.getApe1() +
                " | Ape2: " + p.getApe2());
    }

    private static int leerEntero(String mensaje) {
        int valor = -1;
        boolean valido = false;
        while (!valido) {
            try {
                System.out.print(mensaje);
                valor = Integer.parseInt(scanner.nextLine());
                valido = true;
            } catch (NumberFormatException e) {
                System.out.println("Por favor, introduce un número válido.");
            }
        }
        return valor;
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }
}
