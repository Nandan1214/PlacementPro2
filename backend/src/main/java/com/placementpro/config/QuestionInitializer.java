package com.placementpro.config;

import com.placementpro.entity.Question;
import com.placementpro.repository.QuestionRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Configuration
public class QuestionInitializer {

    @Bean
    public CommandLineRunner initializeQuestions(
            QuestionRepository repository,
            @Value("${app.seed-demo-data:false}") boolean seed) {

        return args -> {

            if (!seed || repository.count() > 0) {
                return;
            }

            repository.saveAll(List.of(

                    // APTITUDE

                    question("APTITUDE",
                            "What is 20% of 250?",
                            "25", "50", "75", "100", "B"),

                    question("APTITUDE",
                            "Average of 4, 8 and 12?",
                            "4", "6", "8", "12", "C"),

                    question("APTITUDE",
                            "A train covers 120 km in 2 hours. Speed?",
                            "60 km/h", "40 km/h",
                            "80 km/h", "120 km/h", "A"),

                    question("APTITUDE",
                            "What is the square root of 144?",
                            "10", "11", "12", "14", "C"),

                    question("APTITUDE",
                            "What is 15 multiplied by 6?",
                            "60", "75", "90", "100", "C"),

                    // JAVA

                    question("JAVA",
                            "Which keyword creates a subclass?",
                            "implements", "extends",
                            "import", "static", "B"),

                    question("JAVA",
                            "Array indexing starts at?",
                            "0", "1", "-1", "2", "A"),

                    question("JAVA",
                            "Which type stores true or false?",
                            "int", "char", "boolean", "String", "C"),

                    question("JAVA",
                            "Which keyword prevents inheritance?",
                            "static", "final",
                            "public", "void", "B"),

                    question("JAVA",
                            "Which method is the entry point?",
                            "start()", "run()",
                            "main()", "init()", "C"),

                    // SQL

                    question("SQL",
                            "Which clause filters rows?",
                            "WHERE", "ORDER BY",
                            "SELECT", "JOIN", "A"),

                    question("SQL",
                            "Which function counts rows?",
                            "SUM", "COUNT", "AVG", "MAX", "B"),

                    question("SQL",
                            "Which constraint uniquely identifies a row?",
                            "DEFAULT", "CHECK",
                            "PRIMARY KEY", "NULL", "C"),

                    question("SQL",
                            "Which command retrieves records?",
                            "DELETE", "UPDATE",
                            "INSERT", "SELECT", "D"),

                    question("SQL",
                            "Which clause sorts records?",
                            "GROUP BY", "ORDER BY",
                            "WHERE", "HAVING", "B"),

                    // TECHNICAL INTERVIEW

                    question("TECHNICAL",
                            "What does OOP stand for?",
                            "Object Oriented Programming",
                            "Online Operating Process",
                            "Object Output Program",
                            "Open Operating Program", "A"),

                    question("TECHNICAL",
                            "Which data structure follows FIFO?",
                            "Stack", "Queue",
                            "Tree", "Graph", "B"),

                    question("TECHNICAL",
                            "Which protocol securely transfers web data?",
                            "FTP", "HTTP", "HTTPS", "SMTP", "C"),

                    question("TECHNICAL",
                            "What does JVM stand for?",
                            "Java Virtual Machine",
                            "Java Variable Method",
                            "Joint Virtual Memory",
                            "Java Visual Mode", "A"),

                    question("TECHNICAL",
                            "Which data structure follows LIFO?",
                            "Queue", "Graph",
                            "Stack", "Array", "C"),

                    // HR INTERVIEW

                    question("HR",
                            "What is a good approach to teamwork?",
                            "Avoid communication",
                            "Communicate and cooperate",
                            "Ignore feedback",
                            "Blame others", "B"),

                    question("HR",
                            "How should you handle constructive feedback?",
                            "Ignore it",
                            "Argue immediately",
                            "Learn and improve",
                            "Avoid responsibility", "C"),

                    question("HR",
                            "What should you do before an interview?",
                            "Research the company",
                            "Avoid preparation",
                            "Arrive late",
                            "Ignore the job description", "A"),

                    question("HR",
                            "How should you answer interview questions?",
                            "Provide false information",
                            "Speak clearly and honestly",
                            "Interrupt the interviewer",
                            "Avoid every question", "B"),

                    question("HR",
                            "How should you manage deadlines?",
                            "Ignore deadlines",
                            "Delay all tasks",
                            "Plan and prioritize tasks",
                            "Avoid communication", "C")
            ));
        };
    }

    private Question question(
            String topic,
            String text,
            String a,
            String b,
            String c,
            String d,
            String answer) {

        Question question = new Question();

        question.setTopic(topic);
        question.setQuestion(text);
        question.setOptionA(a);
        question.setOptionB(b);
        question.setOptionC(c);
        question.setOptionD(d);
        question.setCorrectAnswer(answer);

        return question;
    }
}