package com.demo.harel_interview.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * Simplified RAG (Retrieval Augmented Generation)
 *
 * Real RAG: documents → convert to vectors → store in vector DB → search by similarity
 * This version: documents → search by keyword matching → inject into AI prompt
 *
 * The concept is identical — find relevant documents before calling the AI
 * so the AI answers based on YOUR data, not just its training.
 */
@Service
public class PolicyDocuments {

    // Simulated policy document chunks
    // In real RAG: these would be stored in a vector database (e.g. Pinecone, Weaviate)
    private final List<String> documents = List.of(
        "Water damage coverage: Harel insurance covers water damage from burst pipes and leaking roofs. Basic plan covers burst pipes only. Premium plan covers all water damage.",
        "Fire damage coverage: All Harel plans cover fire damage including smoke damage. Maximum claim is 200,000 NIS.",
        "Theft coverage: Theft and burglary are covered under Premium plan only. Maximum claim is 30,000 NIS.",
        "Premium calculation: Base rate for Basic plan is 300 NIS/month. Premium plan is 500 NIS/month. Age surcharge applies for customers over 40.",
        "Claims process: Claims must be submitted within 30 days of incident. Required documents: photos, police report for theft, plumber report for water damage.",
        "Deductibles: Basic plan deductible is 2,000 NIS per claim. Premium plan deductible is 1,000 NIS per claim.",
        "Policy renewal: Policies renew annually. No-claims discount of 10% after 3 claim-free years."
    );

    // Find relevant documents by keyword matching
    // In real RAG: convert question to vector, find closest documents by similarity score
    public String findRelevantDocuments(String question) {
        String questionLower = question.toLowerCase();
        List<String> relevant = new ArrayList<>();

        for (String doc : documents) {
            String[] words = questionLower.split(" ");
            for (String word : words) {
                if (word.length() > 3 && doc.toLowerCase().contains(word)) {
                    if (!relevant.contains(doc)) {
                        relevant.add(doc);
                    }
                    break;
                }
            }
        }

        if (relevant.isEmpty()) {
            return "No specific policy documents found.";
        }

        return String.join("\n", relevant);
    }
}
