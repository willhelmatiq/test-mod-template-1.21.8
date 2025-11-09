package com.example;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.Configuration;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

public class JpaUtil {

    public static EntityManagerFactory buildEntityManagerFactory() {
        try (InputStream in = JpaUtil.class.getResourceAsStream("/hibernate.yml")) {
            if (in == null) {
                throw new RuntimeException("Не найден файл hibernate.yml в resources/");
            }

            Yaml yaml = new Yaml();
            Map<String, Object> yamlData = yaml.load(in);
            Map<String, Object> hibernateSection = (Map<String, Object>) yamlData.get("hibernate");
            Map<String, Object> jdbcSection = (Map<String, Object>) hibernateSection.get("jdbc");

            Configuration cfg = new Configuration();

            cfg.setProperty("hibernate.connection.driver_class", (String) jdbcSection.get("driver"));
            cfg.setProperty("hibernate.connection.url", (String) jdbcSection.get("url"));
            cfg.setProperty("hibernate.connection.username", (String) jdbcSection.get("user"));
            cfg.setProperty("hibernate.connection.password", (String) jdbcSection.get("password"));
            cfg.setProperty("hibernate.dialect", (String) hibernateSection.get("dialect"));
            cfg.setProperty("hibernate.hbm2ddl.auto", (String) hibernateSection.get("hbm2ddl"));
            cfg.setProperty("hibernate.show_sql", String.valueOf(hibernateSection.get("show_sql")));
            cfg.addAnnotatedClass(com.example.entity.MessageEntity.class);

            return cfg.buildSessionFactory();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки hibernate.yml", e);
        }
    }
}
