package com.sample;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public final class App implements AutoCloseable {
    private final KieContainer container;
    private final DialogView view;
    private KieSession session;

    App(KieContainer container, DialogView view) {
        this.container = container;
        this.view = view;
    }

    void start() {
        close();
        session = container.newKieSession("ksession-rules");
        session.setGlobal("widok", view);
        session.fireAllRules();
    }

    void answer(Object choice) {
        session.insert(choice);
        session.fireAllRules();
    }

    @Override
    public void close() {
        if (session != null) {
            session.dispose();
            session = null;
        }
    }

    public static void main(String[] args) {
        try {
            KieContainer container = KieServices.Factory.get().getKieClasspathContainer();
            container.getKieBase("rules"); // Compile the rules before starting Swing.
            SwingUtilities.invokeLater(() -> {
                SwingView view = new SwingView();
                App app = new App(container, view);
                view.bind(app::answer, app::start);
                app.start();
                view.open(app::close);
            });
        } catch (RuntimeException e) {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Nie udało się wczytać reguł. Sprawdź komunikaty w konsoli.",
                    "Błąd uruchamiania", JOptionPane.ERROR_MESSAGE));
        }
    }
}
