//package org.example.drools.draft;
//
//import java.util.List;
//
///** Fixed demonstration flow; no recommendation or rule evaluation is performed. */
//public final class MockInferenceSession implements InferenceSession {
//    private static final List<Question> QUESTIONS = List.of(
//            new Question("question1", "Jak chcesz grać?", true, List.of(
//                    new Question.Option("solo", "Samodzielnie"), new Question.Option("team", "Z innymi graczami"))),
//            new Question("question2", "Co najbardziej lubisz w grach?", false, List.of(
//                    new Question.Option("exploration", "Odkrywanie świata"),
//                    new Question.Option("competition", "Rywalizację"), new Question.Option("story", "Fabułę i przygodę"))));
//    private int step = -1;
//    private boolean closed;
//
//    @Override public void start() { ensureOpen(); step = 0; }
//    @Override public Question currentQuestion() { ensureStarted(); return isComplete() ? null : QUESTIONS.get(step); }
//    @Override public void submitAnswer(String questionId, List<String> optionIds) {
//        ensureStarted();
//        if (isComplete() || !currentQuestion().id().equals(questionId) || optionIds == null || optionIds.isEmpty()) {
//            throw new IllegalArgumentException("Select at least one answer for the current question.");
//        }
//        step++;
//    }
//    @Override public boolean isComplete() { ensureStarted(); return step == QUESTIONS.size(); }
//    @Override public List<String> resultIds() { ensureStarted(); return isComplete() ? List.of("demoResult") : List.of(); }
//    @Override public void close() { closed = true; }
//    private void ensureOpen() { if (closed) throw new IllegalStateException("Session is closed."); }
//    private void ensureStarted() { ensureOpen(); if (step < 0) throw new IllegalStateException("Start the session first."); }
//}