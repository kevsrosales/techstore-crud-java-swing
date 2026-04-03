package com.techstore.logica;

import com.techstore.logica.Marca;
import javax.annotation.processing.Generated;
import javax.persistence.metamodel.SingularAttribute;
import javax.persistence.metamodel.StaticMetamodel;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-03-29T16:24:59", comments="EclipseLink-2.7.10.v20211216-rNA")
@StaticMetamodel(Dispositivo.class)
public abstract class Dispositivo_ { 

    public static volatile SingularAttribute<Dispositivo, Double> precio;
    public static volatile SingularAttribute<Dispositivo, Marca> unaMarca;
    public static volatile SingularAttribute<Dispositivo, Integer> idDispositivo;
    public static volatile SingularAttribute<Dispositivo, String> modelo;

}