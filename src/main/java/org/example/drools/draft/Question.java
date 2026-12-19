package org.example.drools.draft;

import java.util.List;
import java.util.Map;

/** GUI snapshot populated exclusively from the DRL Question fact. */
public record Question(
        String id,
        String text,
        String type,
        String defaultOption,
        List<Option> options,
        Map<String, String> optionNotes) {

    public Question {
        options = List.copyOf(options);
        optionNotes = Map.copyOf(optionNotes);
    }

    public record Option(String code, String text) { }
}
