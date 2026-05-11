package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import modelo.Gimnasio;
import modelo.Socio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GimnasioDAO {

    EntityManagerFactory emf;

    public GimnasioDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void insertarGimnasio(Gimnasio gimnasio) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(gimnasio);
        em.getTransaction().commit();
        em.close();
    }

    public void actualizarGimnasio(int id, String nombre, String ciudad, double cuotaMensual) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Gimnasio gimnasio = em.find(Gimnasio.class, id);
        if (gimnasio != null) {
            gimnasio.setNombre(nombre);
            gimnasio.setCiudad(ciudad);
            gimnasio.setCuotaMensual(cuotaMensual);
        }
        em.getTransaction().commit();
        em.close();
    }

    public void borrarGimnasio(int id) {
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        Gimnasio gimnasio = em.find(Gimnasio.class, id);
        if (gimnasio != null) {
            for (Socio socio : gimnasio.getSocios()) {
                socio.getGimnasios().remove(gimnasio);
            }
            em.remove(gimnasio);
        }
        em.getTransaction().commit();
        em.close();
    }

    public List<Socio> obtenerSociosDeGimnasio(int idGimnasio) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Socio> query = em.createQuery(
                "select s from Socio s join s.gimnasios g where g.id = :idGimnasio", Socio.class);
        query.setParameter("idGimnasio", idGimnasio);
        List<Socio> socios = query.getResultList();
        em.close();
        return socios;
    }

    public Map<String, Long> obtenerNumSociosPorGimnasio() {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Object[]> query = em.createQuery(
                "select g.nombre, count(s) from Gimnasio g left join g.socios s group by g.id, g.nombre", Object[].class);
        List<Object[]> resultados = query.getResultList();
        Map<String, Long> res = new HashMap<>();
        for (Object[] fila : resultados) {
            String nombre = (String) fila[0];
            Long num = (Long) fila[1];
            res.put(nombre, num);
        }
        em.close();
        return res;
    }

    public List<Gimnasio> obtenerGimnasiosMenos10Socios() {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Gimnasio> query = em.createQuery(
                "select g from Gimnasio g left join g.socios s group by g having count(s) < 10", Gimnasio.class);
        List<Gimnasio> gimnasios = query.getResultList();
        em.close();
        return gimnasios;
    }

    public List<Gimnasio> obtenerTop5CuotaMasAlta() {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Gimnasio> query = em.createQuery(
                "select g from Gimnasio g order by g.cuotaMensual desc", Gimnasio.class);
        query.setMaxResults(5);
        List<Gimnasio> gimnasios = query.getResultList();
        em.close();
        return gimnasios;
    }

    public Gimnasio obtenerGimnasioCuotaBarataPorCiudad(String ciudad) {
        EntityManager em = emf.createEntityManager();
        TypedQuery<Gimnasio> query = em.createQuery(
                "select g from Gimnasio g where g.ciudad = :ciudad order by g.cuotaMensual asc", Gimnasio.class);
        query.setParameter("ciudad", ciudad);
        query.setMaxResults(1);
        Gimnasio gimnasio = query.getSingleResult();
        em.close();
        return gimnasio;
    }
}