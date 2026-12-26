package com.ar.first_ai_app.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.List;

@Configuration
public class RagConfig {

    @Value("classpath:knowledge.txt")
    private Resource knowledgeFile;

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel){
        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();

        File storeFile = new File("vector-store.json");
        if(storeFile.exists()){
            vectorStore.load(storeFile);
            return vectorStore;
        }

        // 1. Read document
        TextReader textReader = new TextReader(knowledgeFile);
        textReader.getCustomMetadata().put("source", "knowledge.txt");
        List<Document> rawDocuments = textReader.get();

        // 2. Split into chunks
        TokenTextSplitter textSplitter = TokenTextSplitter.builder().build();
        List<Document> splitDocuments = textSplitter.apply(rawDocuments);

        // 3. Store embeddings
        vectorStore.add(splitDocuments);
        vectorStore.save(storeFile);
        return vectorStore;

    }
}
