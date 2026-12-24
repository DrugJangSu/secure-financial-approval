package io.github.drugjangsu.sfas.user;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class LocalSeedRunner implements ApplicationRunner {
    private final SeedAccountLoader seedAccountLoader;

    public LocalSeedRunner(SeedAccountLoader seedAccountLoader) {
        this.seedAccountLoader = seedAccountLoader;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedAccountLoader.load();
    }
}
