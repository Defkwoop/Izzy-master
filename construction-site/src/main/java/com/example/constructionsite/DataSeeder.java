package com.example.constructionsite;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local & !railway")
public class DataSeeder {

    @Bean
    CommandLineRunner seedProjects(ProjectRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Project("Riverside Office Complex",
                        "6-story commercial build, completed 2024.", true, true));
                repository.save(new Project("Maple Street Housing",
                        "42-unit residential development.", true, true));
                repository.save(new Project("Downtown Bridge Retrofit",
                        "Structural reinforcement and seismic upgrade.", true, true));
                repository.save(new Project("Lakeside Community Center",
                        "Public gathering space with a full-size gym.", true, false));
                repository.save(new Project("Harbor View Apartments",
                        "28-unit waterfront residential complex.", true, false));
                repository.save(new Project("Industrial Park Expansion",
                        "New warehouse and logistics facility.", true, false));
            }
        };
    }
}
