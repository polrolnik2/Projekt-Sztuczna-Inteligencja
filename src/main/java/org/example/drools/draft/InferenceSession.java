package org.example.drools.draft;

import java.util.List;

/** GUI boundary for one consultation backed by a Drools session. */
public interface InferenceSession extends AutoCloseable {
    void start();
    Question currentQuestion();
    void submitAnswer(String questionId, List<String> optionIds);
    boolean isComplete();
    List<String> resultIds();
    @Override void close();
}
