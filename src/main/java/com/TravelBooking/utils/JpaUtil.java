package com.TravelBooking.utils;

import java.nio.ByteOrder;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JpaUtil {

    private static volatile EntityManagerFactory emf;

    private static EntityManagerFactory getFactory() {
        if (emf == null) {
            synchronized (JpaUtil.class) {
                if (emf == null) {
                    // Load this JDK class with the bootstrap class loader before the SQL
                    // Server driver starts its TLS handshake inside Tomcat.
                    ByteOrder.nativeOrder();
                    emf = Persistence.createEntityManagerFactory("TravelBookingDB");
                }
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
