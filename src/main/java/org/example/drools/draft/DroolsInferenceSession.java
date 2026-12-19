package org.example.drools.draft;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.definition.type.FactType;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.QueryResults;
import org.kie.api.runtime.rule.QueryResultsRow;


public final class DroolsInferenceSession implements InferenceSession {
    private static final String NAMESPACE = "org.example.drools";
    private static final String SESSION_NAME = "rulesSession";
    private static final String PENDING_QUERY = "pendingQuestion";
    private static final String RESULTS_QUERY = "gameResults";

    private final KieContainer container;
    private final FactType questionType;
    private final FactType answerType;
    private KieSession session;
    private boolean closed;


    public DroolsInferenceSession() {
        KieServices services = KieServices.Factory.get();
        container = services.getKieClasspathContainer();
        KieBase kieBase = container.getKieBase();
        questionType = requireFactType(kieBase, "Question");
        answerType = requireFactType(kieBase, "Answer");
    }


    @Override
    public void start() {
        if (closed) {
            throw new IllegalStateException("Sesja została zamknięta.");
        }
        if (session != null) {
            session.dispose();
        }
        session = container.newKieSession(SESSION_NAME);
        session.fireAllRules();
    }



    @Override
    public Question currentQuestion() {
        QueryResults pending = session.getQueryResults(PENDING_QUERY);

        Object fact = pending.iterator().next().get("$pending");
        String id = (String) questionType.get(fact, "id");
        String text = (String) questionType.get(fact, "text");
        String type = (String) questionType.get(fact, "type");
        String defaultOption = (String) questionType.get(fact, "defaultOption");
        List<Question.Option> options = readOptions(fact);
        Map<String, String> optionNotes = readOptionNotes(fact);

        return new Question(id, text, type, defaultOption, options, optionNotes);
    }


    @Override
    public void submitAnswer(String questionId, List<String> optionCodes) {
        Question question = currentQuestion();

        Set<String> validCodes = new HashSet<>();
        for (Question.Option option : question.options()) {
            validCodes.add(option.code());
        }

        Set<String> uniqueCodes = new LinkedHashSet<>(optionCodes);
        for (String code : uniqueCodes) {
            Object answer;
            try {
                answer = answerType.newInstance();
                answerType.set(answer, "question", question.id());
                answerType.set(answer, "value", code);
            } catch (InstantiationException | IllegalAccessException e) {
                throw new IllegalStateException("Nie można utworzyć faktu Answer zadeklarowanego w DRL.", e);
            }
            session.insert(answer);
        }

        session.fireAllRules();
    }


    @Override
    public boolean isComplete() {
        return session.getQueryResults(PENDING_QUERY).size() == 0 && !resultIds().isEmpty();
    }


    @Override
    public List<String> resultIds() {
        List<String> results = new ArrayList<>();
        for (QueryResultsRow row : session.getQueryResults(RESULTS_QUERY)) {
            results.add((String) row.get("$game"));
        }

        return List.copyOf(results);
    }


    @Override
    public void close() {
        if (session != null) {
            session.dispose();
            session = null;
        }
        closed = true;
    }


    private List<Question.Option> readOptions(Object fact) {
        List<?> rawOptions = (List<?>) questionType.get(fact, "options");
        List<Question.Option> options = new ArrayList<>();
        if (rawOptions == null) {
            return options;
        }

        for (Object rawOption : rawOptions) {
            List<?> option = (List<?>) rawOption;
            options.add(new Question.Option((String) option.get(0), (String) option.get(1)));
        }

        return List.copyOf(options);
    }


    private Map<String, String> readOptionNotes(Object fact) {
        Map<?, ?> rawNotes = (Map<?, ?>) questionType.get(fact, "optionNotes");
        Map<String, String> notes = new LinkedHashMap<>();

        if (rawNotes != null) {
            for (Map.Entry<?, ?> entry : rawNotes.entrySet()) {
                notes.put((String) entry.getKey(), (String) entry.getValue());
            }
        }

        return Map.copyOf(notes);
    }



    private FactType requireFactType(KieBase kieBase, String name) {
        FactType type = kieBase.getFactType(NAMESPACE, name);
        if (type == null) {
            throw new IllegalStateException("Nie znaleziono typu DRL: " + name);
        }
        return type;
    }
}
