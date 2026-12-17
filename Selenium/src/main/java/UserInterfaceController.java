import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.InsecureCertificateException;
import org.openqa.selenium.remote.NoSuchDriverException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;
import java.util.concurrent.ExecutionException;

public class UserInterfaceController {
    private static final Color MUTED = new Color(0xAED9DF);
    private static final String HINT = "Se ometti il protocollo, Watchdog usa HTTPS.";

    private final DriverService service;
    private final JTextField address = new JTextField();
    private final JLabel status = label("■  IN ATTESA", 13, MUTED);
    private final JLabel message = label(HINT, 14, MUTED);
    private final JButton action = new HudPanel.Command();
    private final RecentUrls history = new RecentUrls(java.util.prefs.Preferences.userRoot().node("watchdog"));
    private final HudPanel.RecentButton recent = new HudPanel.RecentButton();
    private boolean running;
    private boolean closing;

    public UserInterfaceController(DriverService service) {
        this.service = service;
    }

    public void createAndShowUI() {
        JFrame frame = new JFrame("WATCHDOG CONTROL");
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JPanel root = new HudPanel();
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        JLabel title = label("WATCHDOG", 48, HudPanel.CYAN);
        title.setFont(HudPanel.displayFont());
        title.setBorder(BorderFactory.createEmptyBorder(0, 72, 0, 0));
        header.add(title, BorderLayout.WEST);
        status.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        status.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        header.add(status, BorderLayout.EAST);
        header.add(label("Mantieni aperta la pagina e chiudi automaticamente i popup.", 15, MUTED),
                BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.setOpaque(false);
        JLabel caption = label("01   /   INDIRIZZO WEB", 15, HudPanel.CORAL);
        caption.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        caption.setLabelFor(address);
        form.add(caption, BorderLayout.NORTH);
        address.setBackground(HudPanel.INK);
        address.setForeground(Color.WHITE);
        address.setCaretColor(HudPanel.CYAN);
        address.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        address.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HudPanel.CYAN),
                BorderFactory.createEmptyBorder(13, 14, 13, 14)));
        JPanel input = new JPanel(new BorderLayout(8, 0));
        input.setOpaque(false);
        input.add(address, BorderLayout.CENTER);
        recent.setEmpty(history.entries().isEmpty());
        recent.addActionListener(e -> showHistory());
        input.add(recent, BorderLayout.EAST);
        form.add(input, BorderLayout.CENTER);
        form.add(message, BorderLayout.SOUTH);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(form, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);

        action.addActionListener(e -> changeSession(frame, !running));
        root.add(action, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.getRootPane().setDefaultButton(action);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                closing = true;
                if (action.isEnabled()) changeSession(frame, false);
            }
        });
        Timer monitor = new Timer(500, e -> {
            if (running && action.isEnabled() && service.getFailure() != null)
                changeSession(frame, false);
        });
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                monitor.stop();
            }
        });
        monitor.start();
        frame.pack();
        frame.setMinimumSize(new Dimension(Math.max(760, frame.getWidth()), frame.getHeight()));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        address.requestFocusInWindow();
    }

    private void showHistory() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(HudPanel.INK);
        for (String url : history.entries()) {
            JMenuItem item = menu.add(url);
            item.setPreferredSize(new Dimension(address.getWidth(), 30));
            item.setBackground(HudPanel.INK);
            item.setForeground(Color.WHITE);
            item.setToolTipText(url);
            item.addActionListener(e -> {
                address.setText(url);
                address.requestFocusInWindow();
            });
        }
        menu.addSeparator();
        JMenuItem clear = menu.add("Cancella cronologia");
        clear.setBackground(HudPanel.INK);
        clear.setForeground(HudPanel.CORAL);
        clear.addActionListener(e -> {
            history.clear();
            recent.setEmpty(true);
        });
        menu.show(address, 0, address.getHeight());
    }

    private static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, size));
        return label;
    }

    static String normalize(String input) {
        String url = input.strip();
        if (url.isEmpty()) throw new IllegalArgumentException("Inserisci l’indirizzo della pagina da monitorare.");
        if (!url.contains("://")) url = "https://" + url;
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Controlla l’indirizzo ed elimina eventuali spazi.");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) && !"http".equalsIgnoreCase(uri.getScheme()))
            throw new IllegalArgumentException("Usa un indirizzo HTTP o HTTPS.");
        if (uri.getHost() == null || uri.getUserInfo() != null || uri.getPort() > 65535
                || uri.getPort() == 0 || uri.getRawAuthority().endsWith(":"))
            throw new IllegalArgumentException("Controlla il dominio e la porta. Esempio: esempio.it");
        return url;
    }

    private void changeSession(JFrame frame, boolean start) {
        String url;
        try {
            url = start ? normalize(address.getText()) : "";
        } catch (IllegalArgumentException error) {
            showState("Da correggere", error.getMessage(), HudPanel.CORAL);
            address.requestFocusInWindow();
            return;
        }
        if (start) {
            address.setText(url);
            history.remember(url);
            recent.setEmpty(false);
        }
        recent.setEnabled(false);
        action.setEnabled(false);
        address.setEditable(false);
        showState(start ? "Avvio…" : "Arresto…", start ? "Apertura della pagina…" : "Chiusura di Chrome…", MUTED);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                if (start) service.startAutomation(url);
                else service.stopAutomation();
                return null;
            }

            @Override protected void done() {
                running = false;
                try {
                    get();
                    running = start;
                    if (running) showState("Attivo", "Watchdog chiude le nuove finestre e schede.", HudPanel.CYAN);
                    else if (service.getFailure() != null)
                        showState("Interrotto", "Connessione a Chrome persa. Riavvia il monitoraggio.", HudPanel.CORAL);
                    else showState("In attesa", HINT, MUTED);
                } catch (ExecutionException ex) {
                    showState("Errore", start ? explain(ex.getCause())
                            : "Chiusura non riuscita. Chiudi Chrome manualmente.", HudPanel.CORAL);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showState("Interrotto", "Operazione interrotta. Riprova.", HudPanel.CORAL);
                }
                action.setEnabled(true);
                action.setText(running ? "FERMA MONITORAGGIO" : "AVVIA MONITORAGGIO");
                action.setBackground(running ? HudPanel.CORAL : HudPanel.CYAN);
                address.setEditable(!running);
                recent.setEnabled(!running && !history.entries().isEmpty());
                if (closing) {
                    if (running) changeSession(frame, false);
                    else frame.dispose();
                } else if (!running) address.requestFocusInWindow();
            }
        }.execute();
    }

    private void showState(String state, String detail, Color color) {
        status.setText("■  " + state.toUpperCase(java.util.Locale.ITALIAN));
        status.setForeground(color);
        message.setText(detail);
        message.setForeground(color);
    }

    static String explain(Throwable cause) {
        if (cause instanceof NoSuchDriverException || cause instanceof SessionNotCreatedException)
            return "Avvio fallito. Verifica che Chrome e ChromeDriver siano compatibili.";
        if (cause instanceof TimeoutException)
            return "La pagina non risponde. Controlla la connessione e riprova.";
        if (cause instanceof InsecureCertificateException)
            return "Certificato del sito non valido. Verifica l’indirizzo.";
        if (cause instanceof NoSuchWindowException || cause instanceof NoSuchSessionException)
            return "Chrome è stato chiuso. Riavvia il monitoraggio.";
        if (String.valueOf(cause.getMessage()).contains("net::ERR_"))
            return "Sito irraggiungibile. Controlla l’indirizzo e la connessione.";
        return "Impossibile avviare il monitoraggio. Verifica Chrome e riprova.";
    }
}
