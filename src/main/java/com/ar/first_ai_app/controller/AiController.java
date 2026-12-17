package com.ar.first_ai_app.controller;

import com.ar.first_ai_app.dto.InterviewQuestion;
import com.ar.first_ai_app.service.PolicyRagService;
import com.ar.first_ai_app.tools.OrderTools;
import com.ar.first_ai_app.tools.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {


    private final ChatClient chatClient;
    private final OrderTools orderTools;
    private final SessionService sessionService;
    private final PolicyRagService policyRagService;
    private final WeatherTools weatherTools;

    public AiController(ChatClient.Builder builder, SessionService sessionService, OrderTools orderTools, PolicyRagService policyRagService, WeatherTools weatherTools) {
        this.orderTools = orderTools;
        this.sessionService = sessionService;
        this.chatClient = builder
//                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
//                .defaultSystem("""
//                        You are an experienced Java Backend mentor.
//                        Explain technical concepts concisely using simple real-world analogies.
//                        If the user asks about anything unrelated to programming, politely decline.
//                        """)
                .build();
        this.policyRagService = policyRagService;
        this.weatherTools = weatherTools;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam(defaultValue = "Say hello in Bengali!") String q){
        return chatClient.prompt()
                .user(q)
                .call()
                .content();
    }

    @GetMapping("/explain")
    public String explain(
            @RequestParam String topic,
            @RequestParam(defaultValue = "Bengali") String lang) {

        return chatClient.prompt()
                .system("""
                        You are a strict Java Backend mentor.
                        RULE 1: Only answer topics related to Java, Spring Boot, Databases, or Software Engineering.
                        RULE 2: If the topic is unrelated to programming (like cooking, sports, movies), DO NOT explain it or make analogies. Simply say in the requested language: "দুঃখিত, আমি শুধুমাত্র প্রোগ্রামিং ও সফটওয়্যার ডেভেলপমেন্ট সম্পর্কিত প্রশ্নের উত্তর দিই।"
                        RULE 3: If valid, explain what it is and its real-world project use within 4 lines in the requested language.
                        """)
                .user(u -> u.text("Topic: {topic}, Language: {lang}")
                        .param("topic", topic)
                        .param("lang", lang))
                .call()
                .content();
    }

    @GetMapping("/interview")
    public InterviewQuestion getInterviewQuestion(
            @RequestParam(defaultValue = "Spring Boot") String skill,
            @RequestParam(defaultValue = "Intermediate") String level
    ) {
        return chatClient.prompt()
                .user(u ->u.text("Generate 1 backend interview question for {skill} at {level} level. Provide the answer and keyPoints in simple Bengali.")
                        .param("skill", skill)
                        .param("level", level))
                .call()
                .entity(InterviewQuestion.class);
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(defaultValue = "user-1") String userId, @RequestParam String message){
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.builder(sessionService).build())
                .advisors(SessionAdvisors.session(userId))
                .call()
                .content();
    }

    @GetMapping("/support")
    public String customerSupport(@RequestParam String query){
        return chatClient.prompt()
//                .system("You are a helpful e-commerce customer support assistant. Reply politely in Bengali.")
                .system("You are a smart personal assistant. Reply politely in simple Bengali.")
                .user(query)
                .tools(orderTools,weatherTools)
                .call()
                .content();


    }

    @GetMapping("/policy")
    public String askCompanyPolicy(@RequestParam String question){

        String context = policyRagService.getPolicyContext();
        return chatClient.prompt()
                .system("""
                        Answer the question strictly based on the provided context in simple Bengali.
                        If the answer is not in the context, say "দুঃখিত, এই তথ্যটি আমাদের কোম্পানি পলিসিতে নেই।"
                        """)
                .user(u -> u.text("""
                        Context:
                        {context}

                        Question: {question}
                        """)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();
    }

}
