package com.example.repository;

import com.example.JpaUtil;
import com.example.entity.MessageEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.UUID;

public class MessageRepository {
    private final EntityManagerFactory emf;

    public MessageRepository() {
        this.emf = JpaUtil.buildEntityManagerFactory();
    }

    public void save(UUID uuid, String text) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(MessageEntity.builder()
                    .uuid(uuid)
                    .text(text)
                    .build());
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void close() {
        emf.close();
    }
}
