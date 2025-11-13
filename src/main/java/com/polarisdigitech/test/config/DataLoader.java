package com.polarisdigitech.test.config;

import com.polarisdigitech.test.model.Box;
import com.polarisdigitech.test.model.BoxState;
import com.polarisdigitech.test.repository.BoxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataLoader implements CommandLineRunner {

    private final BoxRepository boxRepository;

    @Override
    public void run(String... args) {
        if (boxRepository.count() == 0) {
            boxRepository.save(new Box("BOX001", 500, 100, BoxState.IDLE));
            boxRepository.save(new Box("BOX002", 300, 80, BoxState.IDLE));
            boxRepository.save(new Box("BOX003", 400, 20, BoxState.IDLE));
            boxRepository.save(new Box("BOX004", 350, 90, BoxState.LOADED));
            boxRepository.save(new Box("BOX005", 450, 30, BoxState.IDLE));

            System.out.println("Preloaded sample boxes data");
        }
    }
}
