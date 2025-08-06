package Controller;
import entity.Student;

import entity.StudentClass;
import entity.Subject;
import util.JPAUtil;
import org.primefaces.context.RequestContext; 

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

@ManagedBean(name = "studentBean")
@ViewScoped
public class StudentBean implements Serializable {

    private Student student = new Student();
    private StudentClass selectedClass;
    private List<Subject> selectedSubjects = new ArrayList<>();
    private List<StudentClass> availableClasses = new ArrayList<>();
    private List<Subject> availableSubjects = new ArrayList<>();
    private List<Student> students = new ArrayList<>();

    @PostConstruct
    public void init() {
        loadAllStudents();
        loadClasses();
        resetForm();
    }

    public void loadAllStudents() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
//            students = em.createQuery("SELECT s FROM Student", Student.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void loadClasses() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            availableClasses = em.createQuery("SELECT c FROM StudentClass c", StudentClass.class).getResultList();
            System.out.println("Loaded " + availableClasses.size() + " classes.");
        } finally {
            em.close();
        }
    }

    public void onClassChange() {
        System.out.println("Loaded Subjects");
        if (selectedClass != null) {
            EntityManager em = JPAUtil.getEntityManager();
            try {
                availableSubjects = em.createQuery("SELECT s FROM Subject s WHERE s.studentClass.id = :classId", Subject.class)
                                      .setParameter("classId", selectedClass.getId())
                                      .getResultList();
                System.out.println("Loaded Subjects: " + availableSubjects.size());
            } finally {
                em.close();
            }
        } else {
            availableSubjects = new ArrayList<>();
        }
    }

    public void saveStudent() {
        System.out.println("Saving student with class: " + selectedClass.getName());
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            student.setStudentClass(selectedClass);
            student.setSubjects(selectedSubjects);
            if (student.getId() == null) {
                em.persist(student);
            } else {
                em.merge(student);
            }
            transaction.commit();
            loadAllStudents();
            resetForm();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Student saved successfully."));
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to save student."));
        } finally {
            em.close();
            // Changed from PrimeFaces.current() to RequestContext.getCurrentInstance()
            RequestContext.getCurrentInstance().execute("PF('editDialog').hide()");
        }
    }

    public void deleteStudent(Student s) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Student toDelete = em.find(Student.class, s.getId());
            if (toDelete != null) {
                em.remove(toDelete);
            }
            transaction.commit();
            loadAllStudents();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Student deleted successfully."));
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Failed to delete student."));
        } finally {
            em.close();
        }
    }

    public void openEditDialog(Student s) {
        this.student = s;
        this.selectedClass = s.getStudentClass();
        onClassChange();
        if (s.getSubjects() != null) {
            this.selectedSubjects = new ArrayList<>(s.getSubjects());
        } else {
            this.selectedSubjects = new ArrayList<>();
        }
        RequestContext.getCurrentInstance().update("editDialogForm");
    }

    public void resetForm() {
        this.student = new Student();
        this.selectedClass = null;
        this.selectedSubjects = new ArrayList<>();
        this.availableSubjects = new ArrayList<>();
    }

    // Getters and Setters (no changes needed)
    public Student getStudent() {
        return student;
    }
    public void setStudent(Student student) {
        this.student = student;
    }
    public StudentClass getSelectedClass() {
        return selectedClass;
    }
    public void setSelectedClass(StudentClass selectedClass) {
        this.selectedClass = selectedClass;
    }
    public List<Subject> getSelectedSubjects() {
        return selectedSubjects;
    }
    public void setSelectedSubjects(List<Subject> selectedSubjects) {
        this.selectedSubjects = selectedSubjects;
    }
    public List<StudentClass> getAvailableClasses() {
        return availableClasses;
    }
    public void setAvailableClasses(List<StudentClass> availableClasses) {
        this.availableClasses = availableClasses;
    }
    public List<Subject> getAvailableSubjects() {
        return availableSubjects;
    }
    public void setAvailableSubjects(List<Subject> availableSubjects) {
        this.availableSubjects = availableSubjects;
    }
    public List<Student> getStudents() {
        return students;
    }
    public void setStudents(List<Student> students) {
        this.students = students;
    }
}