package fr.epf.restaurant;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import fr.epf.restaurant.config.AppConfig;

/**
 * Configuration Spring pour les tests.
 * Réutilise AppConfig : même base H2 en mémoire, réinitialisée à chaque démarrage du contexte.
 */
@Configuration
@Import(AppConfig.class)
public class TestConfig {
}
