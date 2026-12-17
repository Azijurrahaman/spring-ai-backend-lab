package com.ar.first_ai_app.dto;
import java.util.List;

public record InterviewQuestion(
        String topic,
        String difficulty,
        String question,
        String shortAnswer,
        List<String> keyPoints

//#      We can use this @JsonPropertyDescription to tell Gemini in that field what we want
//
//        @JsonPropertyDescription("Explain the answer in 3-4 lines in simple Bengali")
//                String shortAnswer,
//        @JsonPropertyDescription("Provide 3 to 4 crisp bullet points for quick revision")
//        List<String> keyPoints

) {}
