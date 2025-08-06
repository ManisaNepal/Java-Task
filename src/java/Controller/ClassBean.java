/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Controller;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.persistence.*;
import java.io.Serializable;
import java.util.List;
import entity.StudentClass;
/**
 *
 * @author pc
 */
@ManagedBean(name="classBean")
@ViewScoped
public class ClassBean implements Serializable {
    
    private StudentClass classEntity = new StudentClass();
    private List<StudentClass> classList;
    
    private EntityManagerFactory emf;
    private EntityManager em;

    @PostConstruct
    public void init() {
        try {
            emf = Persistence.createEntityManagerFactory("studentPU"); 
            em = emf.createEntityManager(); 
            loadClasses();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadClasses() {
        classList = em.createQuery("SELECT c FROM StudentClass c", StudentClass.class).getResultList();
    }

    public void save() {
    EntityTransaction transaction = em.getTransaction();
    try {
        if (!transaction.isActive()) {
            transaction.begin();
        }

        if (classEntity.getId() == 0) {
            em.persist(classEntity);
        } else {
            em.merge(classEntity);
        }

        transaction.commit();
        classEntity = new StudentClass();
        loadClasses();

    } catch (Exception e) {
        if (transaction.isActive()) {
            transaction.rollback();
        }
        e.printStackTrace();
    }
}


    public void edit(StudentClass c) {
        this.classEntity = c;
    }

    public void delete(StudentClass c) {
    EntityTransaction transaction = em.getTransaction();
    try {
        if (!transaction.isActive()) {
            transaction.begin();
        }

        StudentClass toRemove = em.find(StudentClass.class, c.getId());
        em.remove(toRemove);
        transaction.commit();
        loadClasses();
    } catch (Exception e) {
        if (transaction.isActive()) {
            transaction.rollback();
        }
        e.printStackTrace();
    }
}


    // Getters and Setters
    public StudentClass getClassEntity() {
        return classEntity;
    }

    public void setClassEntity(StudentClass classEntity) {
        this.classEntity = classEntity;
    }

    public List<StudentClass> getClassList() {
        return classList;
    }

    public void setClassList(List<StudentClass> classList) {
        this.classList = classList;
    }

}
