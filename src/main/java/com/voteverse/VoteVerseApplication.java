package com.voteverse;

import com.voteverse.model.Candidate;
import com.voteverse.model.User;
import com.voteverse.repository.CandidateRepository;
import com.voteverse.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class VoteVerseApplication {

    public static void main(String[] args) {
        SpringApplication.run(VoteVerseApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UserRepository userRepository,
                           CandidateRepository candidateRepository,
                           PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmail("admin@voteverse.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@voteverse.com");
                admin.setName("Admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setPhone("1234567890");
                admin.setVotingStatus("admin");
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
            }

            String[] candidates = {"Alice Johnson", "Bob Smith", "Carol White", "David Brown"};
            for (String name : candidates) {
                if (candidateRepository.findByName(name).isEmpty()) {
                    candidateRepository.save(new Candidate(name));
                }
            }
        };
    }
}
