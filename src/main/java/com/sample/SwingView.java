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
    private static final Color INK = new Color(0x153D32);
    private static final Color GREEN = new Color(0x176449);
    private static final Color MINT = new Color(0xE2F2E6);
    private static final ResourceBundle UI = ResourceBundle.getBundle("ui");

    private final JLabel heading = new JLabel("", SwingConstants.CENTER);
    private final JPanel content = new JPanel(new GridBagLayout());
    private final JPanel actions = new JPanel(new GridLayout(1, 0, 14, 0));
    private final JButton restart = button(UI.getString("restart"), false);
    private Consumer<Object> answer;
    private Runnable start;
    private int questionNumber;

    SwingView() {
        super(new BorderLayout(0, 22));
        setPreferredSize(new Dimension(620, 410));
        setBorder(new EmptyBorder(22, 32, 32, 32));
        setBackground(new Color(0xF2F7F1));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = label(UI.getString("title"), 23, INK);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setIcon(new LeafIcon());
        title.setIconTextGap(10);
        header.add(title, BorderLayout.CENTER);
        header.add(restart, BorderLayout.EAST);
        restart.addActionListener(event -> restart());
        add(header, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(32, 38, 34, 38));
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setForeground(GREEN);
        content.setOpaque(false);
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(0, 54));
        card.add(heading, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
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
        content.removeAll();
        actions.removeAll();
        revalidate();
        repaint();
    }

    @Override
    public void question(String text, Map<String, Object> options) {
        reset(String.format("%s %02d", UI.getString("question"), ++questionNumber));
        restart.setVisible(true);
        content.add(prompt(text));
        options.forEach((caption, value) -> {
            JButton choice = button(caption, actions.getComponentCount() == 0);
            choice.addActionListener(event -> answer.accept(value));
            actions.add(choice);
        });
    }

    @Override
    public void result(List<String> items) {
        reset(UI.getString("result"));
        JPanel list = new JPanel(new GridLayout(0, 1, 0, 5));
        list.setOpaque(false);
        for (String item : items) {
            list.add(label(item, 25, INK));
        }
        content.add(list);
        showRetry();
    }

    @Override
    public void message(String text) {
        reset(UI.getString("demo"));
        content.add(prompt(text));
        showRetry();
    }

    private void showRetry() {
        restart.setVisible(false);
        JButton retry = button(UI.getString("again"), true);
        retry.addActionListener(event -> restart());
        actions.add(retry);
    }

    private static JLabel prompt(String text) {
        return label("<html><div style='width: 320px; text-align: center'>" + text + "</div></html>", 26, INK);
    }

    private static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    private static JButton button(String text, boolean primary) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground();
                pen.setColor(getModel().isRollover() ? base.darker() : base);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                pen.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setForeground(primary ? Color.WHITE : INK);
        button.setBackground(primary ? GREEN : MINT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static final class LeafIcon implements Icon {
        public int getIconWidth() { return 38; }
        public int getIconHeight() { return 38; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D pen = (Graphics2D) g.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.translate(x, y);
            pen.setColor(GREEN);
            pen.fillOval(0, 0, 38, 38);
            pen.setColor(MINT);
            pen.rotate(Math.PI / 4, 19, 19);
            pen.fillOval(12, 6, 14, 25);
            pen.setColor(GREEN);
            pen.setStroke(new BasicStroke(2));
            pen.drawLine(19, 18, 19, 32);
            pen.dispose();
        }
    }
}
