package com.placement.portal.seed;

import com.placement.portal.model.Question;
import com.placement.portal.model.User;
import com.placement.portal.repository.QuestionRepository;
import com.placement.portal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs once at startup. If the database is empty, it creates:
 * - 1 demo admin and 1 demo student account
 * - 10 aptitude + 10 technical questions
 * On later restarts it does nothing (data already exists).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataSeeder(UserRepository userRepository, QuestionRepository questionRepository) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User("Admin", "admin@portal.com",
                    passwordEncoder.encode("admin123"), "ADMIN"));
            userRepository.save(new User("Demo Student", "demo@student.com",
                    passwordEncoder.encode("demo123"), "STUDENT"));
        }

        if (questionRepository.count() == 0) {
            questionRepository.saveAll(List.of(
                    // ---------- Aptitude ----------
                    new Question("APTITUDE",
                            "A 240 metre long train crosses a pole in 12 seconds. What is the speed of the train in km/h?",
                            "60 km/h", "72 km/h", "80 km/h", "90 km/h", "B"),
                    new Question("APTITUDE",
                            "If 15 workers can complete a job in 12 days, in how many days can 20 workers complete the same job?",
                            "8 days", "9 days", "10 days", "12 days", "B"),
                    new Question("APTITUDE",
                            "What is the simple interest on Rs. 5000 at 8% per annum for 3 years?",
                            "Rs. 1000", "Rs. 1200", "Rs. 1500", "Rs. 1800", "B"),
                    new Question("APTITUDE",
                            "What is the average of the first 10 natural numbers?",
                            "5", "5.5", "6", "10", "B"),
                    new Question("APTITUDE",
                            "If A:B = 3:4 and B:C = 8:9, what is A:C?",
                            "2:3", "3:4", "1:2", "4:3", "A"),
                    new Question("APTITUDE",
                            "Find the odd one out: 2, 3, 5, 7, 9, 11",
                            "3", "5", "9", "11", "C"),
                    new Question("APTITUDE",
                            "What is the next number in the series: 2, 6, 12, 20, 30, ?",
                            "36", "40", "42", "48", "C"),
                    new Question("APTITUDE",
                            "What is 40% of 250?",
                            "80", "90", "100", "120", "C"),
                    new Question("APTITUDE",
                            "A shopkeeper sells an item for Rs. 960 at a profit of 20%. What is the cost price?",
                            "Rs. 700", "Rs. 750", "Rs. 800", "Rs. 850", "C"),
                    new Question("APTITUDE",
                            "What is the HCF of 24 and 36?",
                            "6", "12", "18", "24", "B"),

                    // ---------- Technical ----------
                    new Question("TECHNICAL",
                            "Which keyword is used in Java to inherit a class?",
                            "implements", "extends", "inherits", "super", "B"),
                    new Question("TECHNICAL",
                            "What is the size of an int in Java?",
                            "2 bytes", "4 bytes", "8 bytes", "16 bytes", "B"),
                    new Question("TECHNICAL",
                            "Which SQL command is used to remove a table from a database?",
                            "DELETE TABLE", "DROP TABLE", "REMOVE TABLE", "TRUNCATE TABLE", "B"),
                    new Question("TECHNICAL",
                            "Which CPU scheduling algorithm can cause starvation of long processes?",
                            "FCFS", "SJF", "Round Robin", "Multilevel Queue", "B"),
                    new Question("TECHNICAL",
                            "Which OOP concept hides the internal details of an object and shows only what is necessary?",
                            "Inheritance", "Encapsulation", "Polymorphism", "Abstraction", "B"),
                    new Question("TECHNICAL",
                            "What is the default port number of HTTP?",
                            "21", "80", "443", "8080", "B"),
                    new Question("TECHNICAL",
                            "Which data structure works on the LIFO (Last In First Out) principle?",
                            "Queue", "Stack", "Linked List", "Tree", "B"),
                    new Question("TECHNICAL",
                            "Which Java collection does NOT allow duplicate elements?",
                            "List", "Set", "Map", "Queue", "B"),
                    new Question("TECHNICAL",
                            "A primary key in a database table must be:",
                            "Unique only", "Not null only", "Unique and not null", "Allowed to repeat", "C"),
                    new Question("TECHNICAL",
                            "Which of the following is NOT a programming language?",
                            "Java", "Python", "HTML", "C++", "C")
            ));
        }
    }
}
