package com.sample;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Consumer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

final class SwingView extends JPanel implements DialogView {
    private static final ResourceBundle UI = ResourceBundle.getBundle("ui");

    private final JLabel heading = new JLabel("", SwingConstants.CENTER);
    private final JTextArea content = new JTextArea(5, 35);
    private final JPanel actions = new JPanel();
    private final JButton restart = new JButton(UI.getString("restart"));
    private Consumer<Object> answer;
    private Runnable start;
    private int questionNumber;

    SwingView() {
        super(new BorderLayout(5, 5));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        content.setEditable(false);
        content.setLineWrap(true);
        content.setWrapStyleWord(true);
        restart.addActionListener(event -> restart());
        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(content), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    void bind(Consumer<Object> answer, Runnable start) {
        this.answer = answer;
        this.start = start;
    }

    void open(Runnable close) {
        JFrame frame = new JFrame(UI.getString("title"));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                close.run();
            }
        });
        frame.setContentPane(this);
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void restart() {
        questionNumber = 0;
        start.run();
    }

    private void reset(String caption) {
        heading.setText(caption);
        actions.removeAll();
        revalidate();
        repaint();
    }

    @Override
    public void question(String text, Map<String, Object> options) {
        reset(String.format("%s %d", UI.getString("question"), ++questionNumber));
        content.setText(text);
        options.forEach((caption, value) -> {
            JButton choice = new JButton(caption);
            choice.addActionListener(event -> answer.accept(value));
            actions.add(choice);
        });
        restart.setText(UI.getString("restart"));
        actions.add(restart);
    }

    @Override
    public void result(List<String> items) {
        reset(UI.getString("result"));
        content.setText(String.join("\n", items));
        showRetry();
    }

    @Override
    public void message(String text) {
        reset(UI.getString("demo"));
        content.setText(text);
        showRetry();
    }

    private void showRetry() {
        restart.setText(UI.getString("again"));
        actions.add(restart);
    }
}
