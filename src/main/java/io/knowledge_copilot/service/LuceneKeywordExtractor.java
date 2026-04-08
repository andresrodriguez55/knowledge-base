package io.knowledge_copilot.service;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.en.EnglishAnalyzer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

@Service
public class LuceneKeywordExtractor {
    private static final String FIELD = "field";

    private final Analyzer analyzer = new EnglishAnalyzer();

    public Set<String> extract(String text) {
        Set<String> keywords = new HashSet<>();
        try (TokenStream tokenStream = analyzer.tokenStream(FIELD, text)) {
            CharTermAttribute charTermAttribute = tokenStream.addAttribute(CharTermAttribute.class);

            tokenStream.reset();
            while (tokenStream.incrementToken()) {
                keywords.add(charTermAttribute.toString());
            }
            tokenStream.end();
        } catch (IOException e) {
            throw new RuntimeException("Keyword extraction failed", e);
        }
        return keywords;
    }
}