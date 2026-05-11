package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import modelo.Gimnasio;
import modelo.Socio;

import java.util.List;

public class SocioDAO {

    EntityManagerFactory emf;

    public SocioDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void insertarSocio(Socio socio) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(socio);
        em.getTransaction().commit();
        em.close();
    }

    public void actualizarSocio(int id, String nombreCompleto, int edad, boolean vip) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Socio socio = em.find(Socio.class, id);
        if (socio != null) {
            socio.setNombreCompleto(nombreCompleto);
            socio.setEdad(edad);
            socio.setVip(vip);
        }
        em.getTransaction().commit();
        em.close();
    }

    public void borrarSocio(int id) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Socio socio = em.find(Socio.class, id);
        if (socio != null) {
            for (Gimnasio gimnasio : socio.getGimnasios()) {
                gimnasio.getSocios().remove(socio);
            }
            socio.getGimnasios().clear();
            em.remove(socio);
        }
        em.getTransaction().commit();
        em.close();
    }

    public void asignarSocio(int idSocio, int idGimnasio) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Socio socio = em.find(Socio.class, idSocio);
        Gimnasio gimnasio = em.find(Gimnasio.class, idGimnasio);
        if (socio != null && gimnasio != null) {
            if (!socio.getGimnasios().contains(gimnasio)) {
                socio.getGimnasios().add(gimnasio);
                gimnasio.getSocios().add(socio);
            }
        }
        em.getTransaction().commit();
        em.close();
    }

    public void borrarSocioDeGimnasio(int idSocio, int idGimnasio) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Socio socio = em.find(Socio.class, idSocio);
        Gimnasio gimnasio = em.find(Gimnasio.class, idGimnasio);
        if (socio != null && gimnasio != null) {
            socio.getGimnasios().remove(gimnasio);
            gimnasio.getSocios().remove(socio);
        }
        em.getTransaction().commit();
        em.close();
    }

    public List<Gimnasio> obtenerGimnasiosDeSocio(int idSocio) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Gimnasio> query = em.createQuery(
                "select g from Gimnasio g join g.socios s where s.id = :idSocio", Gimnasio.class);
        query.setParameter("idSocio", idSocio);
        List<Gimnasio> gimnasios = query.getResultList();
        em.close();
        return gimnasios;
    }

    public double obtenerMediaEdad() {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Double> query = em.createQuery("select avg(s.edad) from Socio s", Double.class);
        double media = query.getSingleResult();
        em.close();
        return media;
    }

    public List<Socio> obtenerSociosSinGimnasio() {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Socio> query = em.createQuery(
                "select s from Socio s where s.gimnasios is empty", Socio.class);
        List<Socio> socios = query.getResultList();
        em.close();
        return socios;
    }
}