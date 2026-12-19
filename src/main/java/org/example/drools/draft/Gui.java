package org.example.drools.draft;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public final class Gui {
    private static final String WINDOW_TITLE = "FIND THE RIGHT ONLINE GAME FOR YOU!";
    private static final String NEXT_BUTTON = "Next";
    private static final String RESTART_BUTTON = "Start again";
    private static final String RESULT_HEADING = "Your recommendation: ";
    private static final String SELECTION_REQUIRED = "Choose at least one answer";
    private final InferenceSession session;
    private final JFrame frame = new JFrame();
    private final JPanel body = new JPanel();
    private final JLabel status = new JLabel();
    private final Map<String, AbstractButton> choices = new LinkedHashMap<>();

    private Gui(InferenceSession session) {
        this.session = session;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Gui(new DroolsInferenceSession()).open());
    }

    private void open() {
        session.start();
        frame.setTitle(WINDOW_TITLE);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                session.close();
            }
        });
        frame.setMinimumSize(new Dimension(560, 440));
        frame.setSize(680, 500);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBorder(new EmptyBorder(28, 32, 24, 32));
        JPanel header = new JPanel(new GridLayout(1, 1));
        JLabel title = new JLabel(WINDOW_TITLE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
        header.add(title);
        root.add(header, BorderLayout.NORTH);

        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        root.add(body, BorderLayout.CENTER);
        status.setForeground(new Color(160, 35, 35));
        root.add(status, BorderLayout.SOUTH);
        frame.setContentPane(root);
        render();
        frame.setVisible(true);
    }

    private void render() {
        body.removeAll();
        choices.clear();
        status.setText(null);

        if (session.isComplete()) {
            addText(RESULT_HEADING, 19f, true);
            for (String result : session.resultIds()) {
                addText(result, 16f, false);
            }
            body.add(Box.createVerticalStrut(24));
            JButton restart = new JButton(RESTART_BUTTON);
            restart.addActionListener(event -> {
                session.start();
                frame.setTitle(WINDOW_TITLE);
                render();
            });
            body.add(restart);
        } else {
            Question question = session.currentQuestion();
            if (question == null) {
                throw new IllegalStateException("Brak aktywnego pytania i brak wyniku w sesji Drools.");
            }
            addText(question.text(), 19f, true);
            body.add(Box.createVerticalStrut(8));

            boolean single = "RadioButton".equals(question.type());
            if (!single && !"CheckBox".equals(question.type())) {
                throw new IllegalStateException("Typ kontrolki pytania nie jest obsługiwany przez GUI.");
            }
            ButtonGroup group = single ? new ButtonGroup() : null;
            for (Question.Option choice : question.options()) {
                AbstractButton option = single ? new JRadioButton(choice.text()) : new JCheckBox(choice.text());
                option.setFont(option.getFont().deriveFont(16f));
                if (single) {
                    group.add(option);
                }
                if (choice.code().equals(question.defaultOption())) {
                    option.setSelected(true);
                }
                choices.put(choice.code(), option);
                body.add(option);
                String note = question.optionNotes().get(choice.code());
                if (note != null && !note.isBlank()) {
                    addText(note, 13f, false);
                }
                body.add(Box.createVerticalStrut(8));
            }

            body.add(Box.createVerticalStrut(18));
            JButton next = new JButton(NEXT_BUTTON);
            next.addActionListener(event -> {
                List<String> selected = new ArrayList<>();
                choices.forEach((code, button) -> {
                    if (button.isSelected()) {
                        selected.add(code);
                    }
                });
                if (selected.isEmpty()) {
                    status.setText(SELECTION_REQUIRED);
                    return;
                }
                session.submitAnswer(question.id(), selected);
                render();
            });
            body.add(next);
        }
        body.revalidate();
        body.repaint();
    }

    private void addText(String text, float size, boolean bold) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        Font font = area.getFont().deriveFont(bold ? Font.BOLD : Font.PLAIN, size);
        area.setFont(font);
        area.setAlignmentX(0f);
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        body.add(area);
        body.add(Box.createVerticalStrut(12));
    }
}
