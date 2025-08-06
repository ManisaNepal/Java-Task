/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Controller;

import entity.StudentClass;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.persistence.EntityManagerFactory;
import javax.persistence.*;
import entity.Subject;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import util.JPAUtil;

/**
 *
 * @author pc
 */
@ManagedBean(name="subjectBean")
@ViewScoped
public class SubjectBean implements Serializable {
    private EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();
    
    private Subject subject = new Subject();
    private List<Subject> subjects;
    private List<StudentClass> classes;

    @PostConstruct
    public void init() {
        
        EntityManager em = emf.createEntityManager();
        subjects = em.createQuery("SELECT s FROM Subject s", Subject.class).getResultList();
        classes = em.createQuery("SELECT c FROM StudentClass c", StudentClass.class).getResultList();
        em.close();
    }

    public void saveSubject() {
    EntityManager em = emf.createEntityManager();
    EntityTransaction tx = em.getTransaction();
    try {
        tx.begin();

        if (subject.getClassEntity() != null && subject.getClassEntity().getId() != 0) {
            StudentClass managedClass = em.find(StudentClass.class, subject.getClassEntity().getId());
            subject.setClassEntity(managedClass);
        } else {
            throw new IllegalArgumentException("Class must be selected");
        }

        em.persist(subject);
        tx.commit();
        subject = new Subject(); // reset
        init(); // reload list
    } catch (Exception e) {
        if (tx.isActive()) tx.rollback();
        e.printStackTrace();
    } finally {
        em.close();
    }
}



    // Getters and setters
    public Subject getSubject() { 
        return subject; 
    }
    public void setSubject(Subject subject) { 
        this.subject = subject; 
    }

    public List<Subject> getSubjects() { 
        return subjects; 
    }

    public List<StudentClass> getClasses() { 
        return classes; 
    }
}
