/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Converter;

/**
 *
 * @author pc
 */
import entity.StudentClass;
import util.JPAUtil;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import javax.persistence.EntityManager;
import java.io.Serializable;

@FacesConverter(forClass = StudentClass.class)
public class ClassConverter implements Converter, Serializable { 
    
    @Override
    public Object getAsObject(FacesContext ctx, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long id = Long.parseLong(value); 
            return em.find(StudentClass.class, id);
        } catch (NumberFormatException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public String getAsString(FacesContext ctx, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof StudentClass) {
            return String.valueOf(((StudentClass) value).getId());
        }
        return "";
    }
}