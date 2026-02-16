package org.example;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import org.example.model.Polaznik;
import org.example.model.ProgramObrazovanja;
import org.example.model.Upis;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);


    public static void main(String[] args) {

        while (true) {
            System.out.println("\nMolimo odaberite opciju: ");
            System.out.println("1. Unesi polaznika");
            System.out.println("2. Unesi program");
            System.out.println("3. Upiši polaznika");
            System.out.println("4. Prebaci polaznika");
            System.out.println("5. Ispiši polaznike po programu");
            System.out.println("0. Izlaz");
            System.out.print("Izbor: ");

            int izbor = Integer.parseInt(sc.nextLine());

            switch (izbor) {
                case 1:
                    unesiPolaznika();
                    break;
                case 2:
                    unesiProgram();
                    break;
                case 3:
                    upisiPolaznika();
                    break;
                case 4:
                    prebaciPolaznika();
                    break;
                case 5:
                    ispisiPolaznike();
                    break;
                case 0:
                    System.out.println("Doviđenja!");
                    HibernateUtil.shutdown();
                    System.exit(0);
                default:
                    System.out.println("Neispravan odabir! Pokušajte ponovno!");

            }
        }
    }


    public static void unesiPolaznika() {
        System.out.print("Ime: ");
        String ime = sc.nextLine();
        System.out.print("Prezime: ");
        String prezime = sc.nextLine();

        Transaction transaction = null;
        try (Session ss = HibernateUtil.getSessionFactory().openSession()) {
            transaction = ss.beginTransaction();

            Polaznik polaznik = new Polaznik(ime, prezime);
            ss.persist(polaznik);

            transaction.commit();
            System.out.println("Polaznik dodan! ID: " + polaznik.getId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Greška pri dodavanju polaznika: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public static void unesiProgram() {
        System.out.print("Naziv: ");
        String naziv = sc.nextLine();
        System.out.print("CSVET: ");
        int csvet = Integer.parseInt(sc.nextLine());

        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            ProgramObrazovanja program = new ProgramObrazovanja(naziv, csvet);
            session.persist(program);

            transaction.commit();
            System.out.println("Program dodan! ID: " + program.getId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Greška pri dodavanju programa: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void upisiPolaznika() {
        System.out.print("ID polaznika: ");
        int poid = Integer.parseInt(sc.nextLine());
        System.out.print("ID programa: ");
        int prid = Integer.parseInt(sc.nextLine());

        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {


            Polaznik polaznik = session.get(Polaznik.class, poid);
            ProgramObrazovanja program = session.get(ProgramObrazovanja.class, prid);

            if (polaznik == null) {
                System.out.println("Polaznik s ID " + poid + " ne postoji!");
                return;
            }
            if (program == null) {
                System.out.println("Program s ID " + prid + " ne postoji!");
                return;
            }

            transaction = session.beginTransaction();

            Upis upis = new Upis(polaznik, program);
            session.persist(upis);
            transaction.commit();

            System.out.println("Polaznik upisan! ID upisa: " + upis.getId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Greška pri upisu polaznika: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void prebaciPolaznika() {
        System.out.print("ID polaznika: ");
        int poid = Integer.parseInt(sc.nextLine());
        System.out.print("ID starog programa: ");
        int stari = Integer.parseInt(sc.nextLine());
        System.out.print("ID novog programa: ");
        int novi = Integer.parseInt(sc.nextLine());


        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Polaznik polaznik = session.get(Polaznik.class, poid);
            ProgramObrazovanja stariProgram = session.get(ProgramObrazovanja.class, stari);
            ProgramObrazovanja noviProgram = session.get(ProgramObrazovanja.class, novi);


            transaction = session.beginTransaction();


            Query<Upis> upitStariUpis = session.createQuery(
                    "from Upis u where u.polaznik.id = :polaznikId and u.program.id = :programId",
                    Upis.class);
            upitStariUpis.setParameter("polaznikId", poid);
            upitStariUpis.setParameter("programId", stari);

            Upis stariUpis = upitStariUpis.uniqueResult();
            if (stariUpis != null) {
                session.remove(stariUpis);
            }

            Upis noviUpis = new Upis(polaznik, noviProgram);
            session.persist(noviUpis);

            transaction.commit();
            System.out.println("Polaznik prebačen! ID : " + noviUpis.getId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Greška pri prebacivanju polaznika: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public static void ispisiPolaznike() {
        System.out.print("ID programa: ");
        int prid = Integer.parseInt(sc.nextLine());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            ProgramObrazovanja program = session.get(ProgramObrazovanja.class, prid);

            if (program == null) {
                System.out.println("Program s ID " + prid + " ne postoji!");
                return;
            }

            Query<Upis> query = session.createQuery("from Upis u where u.program.id = :programId", Upis.class);
            query.setParameter("programId", prid);

            List<Upis> upisi = query.list();

            System.out.println("\nPOLAZNICI:");

            if (upisi.isEmpty()) {
                System.out.println("Nema polaznika na ovom programu.");
            } else {
                for (Upis upis : upisi) {
                    Polaznik p = upis.getPolaznik();
                    ProgramObrazovanja prog = upis.getProgram();
                    System.out.println(p.getIme() + " " + p.getPrezime() + " : " +
                            prog.getNaziv() + " | " + prog.getCsvet() + " CSVET");
                }
            }

        } catch (Exception e) {
            System.err.println("Greška pri ispisu polaznika: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
