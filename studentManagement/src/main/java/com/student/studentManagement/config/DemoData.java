package com.student.studentManagement.config;

import com.student.studentManagement.model.Student;
import com.student.studentManagement.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.ArrayList;
import java.util.List;

// Runs only when app.demo-mode=true. All students here are made up.
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.demo-mode", havingValue = "true")
public class DemoData implements CommandLineRunner {

    private static final String[][] SAMPLE = {
            // name, department, year
            {"Aarav Mehta", "CSE", "4"}, {"Ananya Iyer", "CSE", "3"}, {"Rohan Gupta", "CSE", "2"},
            {"Ishita Verma", "CSE", "1"}, {"Kabir Khan", "CSE", "3"}, {"Meera Nair", "CSE", "4"},
            {"Dev Malhotra", "CSE", "2"}, {"Sara Thomas", "CSE", "1"}, {"Vivaan Rao", "CSE", "4"},
            {"Tara Bose", "IT", "3"}, {"Arjun Pillai", "IT", "2"}, {"Nisha Kapoor", "IT", "4"},
            {"Farhan Ali", "IT", "1"}, {"Pooja Desai", "IT", "3"}, {"Yash Joshi", "IT", "2"},
            {"Diya Menon", "ECE", "4"}, {"Harsh Tiwari", "ECE", "2"}, {"Simran Kaur", "ECE", "1"},
            {"Aditya Sen", "ECE", "3"}, {"Leela Das", "ECE", "4"},
            {"Manav Reddy", "Mechanical", "2"}, {"Zoya Sheikh", "Mechanical", "3"},
            {"Karan Bhatt", "Mechanical", "1"}, {"Gauri Patil", "Mechanical", "4"},
            {"Neel Chatterjee", "Civil", "3"}, {"Asha Kulkarni", "Civil", "1"},
            {"Imran Qureshi", "Civil", "2"}, {"Ritu Saxena", "Civil", "4"}
    };

    private final StudentRepository studentRepository;

    public DemoData(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() == 0) {
            resetStudents();
        }
    }

    // Every night at 3:00 AM, India time
    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Kolkata")
    public void resetStudents() {
        List<Student> students = new ArrayList<>();
        for (int i = 0; i < SAMPLE.length; i++) {
            String name = SAMPLE[i][0];
            String email = name.toLowerCase().replace(" ", ".") + "@example.com";
            String admissionNo = "GU" + (1001 + i);
            students.add(new Student(null, name, admissionNo, email,
                    SAMPLE[i][1], Integer.valueOf(SAMPLE[i][2])));
        }
        studentRepository.deleteAllInBatch();
        studentRepository.saveAll(students);
    }
}
