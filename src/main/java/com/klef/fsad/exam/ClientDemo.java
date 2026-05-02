package com.klef.fsad.exam;

import java.time.LocalDate;
import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class ClientDemo {

    private static final SessionFactory SESSION_FACTORY = new Configuration().configure().buildSessionFactory();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("===== Department Hibernate Demo =====");
            System.out.println("1. Insert Department");
            System.out.println("2. Delete Department by ID");
            System.out.print("Enter your choice: ");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    Department department = readDepartmentInput(scanner);
                    Long generatedId = insertDepartment(department);
                    if (generatedId != null) {
                        System.out.println("Department inserted successfully. Generated ID: " + generatedId);
                    }
                    break;

                case 2:
                    System.out.print("Enter Department ID to delete: ");
                    Long id = Long.parseLong(scanner.nextLine());
                    deleteDepartmentById(id);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } finally {
            scanner.close();
            SESSION_FACTORY.close();
        }
    }

    private static Department readDepartmentInput(Scanner scanner) {
        System.out.print("Enter Department Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter Established Date (yyyy-mm-dd): ");
        LocalDate establishedDate = LocalDate.parse(scanner.nextLine());

        System.out.print("Enter Status (ACTIVE/INACTIVE): ");
        String status = scanner.nextLine();

        return new Department(name, description, establishedDate, status);
    }

    private static Long insertDepartment(Department department) {
        Transaction transaction = null;

        try (Session session = SESSION_FACTORY.openSession()) {
            transaction = session.beginTransaction();
            Long generatedId = (Long) session.save(department);
            transaction.commit();
            return generatedId;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println("Insert failed: " + e.getMessage());
            return null;
        }
    }

    private static void deleteDepartmentById(Long id) {
        Transaction transaction = null;

        try (Session session = SESSION_FACTORY.openSession()) {
            transaction = session.beginTransaction();

            Department department = session.get(Department.class, id);
            if (department == null) {
                System.out.println("No Department found with ID: " + id);
                transaction.commit();
                return;
            }

            session.delete(department);
            transaction.commit();
            System.out.println("Department deleted successfully for ID: " + id);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println("Delete failed: " + e.getMessage());
        }
    }
}
