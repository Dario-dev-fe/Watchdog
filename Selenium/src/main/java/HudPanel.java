import javax.swing.*;
import java.awt.*;
import java.io.IOException;

final class HudPanel extends JPanel {
    static final Color CYAN = new Color(0x84F5FA);
    static final Color CORAL = new Color(0xFF6866);
    static final Color INK = new Color(0x100F19);
    private static final Color LINE = new Color(0xA04449);

    HudPanel() {
        super(new BorderLayout(0, 30));
        setBorder(BorderFactory.createEmptyBorder(60, 62, 62, 50));
    }

    static Font displayFont() {
        try (var stream = HudPanel.class.getResourceAsStream("/fonts/HACKED.ttf")) {
            if (stream != null) return Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(55f);
        } catch (IOException | FontFormatException ignored) {
            // Keep the title legible even without the bundled display font.
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, 44);
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        int w = getWidth(), h = getHeight(), right = w - 50;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(0x39191E), 0, h, new Color(0x080D16)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(0x12000000, true));
        for (int y = 0; y < h; y += 4) g.drawLine(0, y, w, y);

        // Side rails and registration marks.
        g.setColor(LINE);
        g.drawPolyline(new int[]{20,20,34,34,20,20}, new int[]{20,98,112,h-90,h-76,h-20},6);
        for (int y = 120; y < h-96; y += 8) g.drawLine(25,y,29,y);
        g.drawLine(w-21, 20, w-21, h-20);
        for (int y = 42; y < 130; y += 9) g.drawLine(w-29,y,w-21,y-8);
        g.setColor(CORAL);
        g.fillRect(18,20,5,50);
        g.fillRect(w-23,h-70,5,50);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        g.drawString("WD  //  01    +    CONTROLLO POPUP", 62, 32);
        g.drawLine(62,41,right,41);
        g.setColor(CYAN);
        g.fillPolygon(new int[]{right-158,right,right,right-149},new int[]{41,41,49,49},4);
        for (int x = right-143; x < right-5; x += 5)
            g.fillRect(x,20,1+(x*7%4),15);

        // Angular canine emblem.
        g.translate(62,66);
        g.fillPolygon(new int[]{0,22,45,38,19,15,28,21,6},new int[]{0,15,15,22,22,25,32,36,26},9);
        g.fillPolygon(new int[]{56,35,48,34,27,34,24,16,29,52},new int[]{0,12,12,29,36,36,44,40,53,29},10);
        g.translate(-62,-66);

        g.setColor(LINE);
        g.drawLine(62,h-36,right,h-36);
        g.setColor(CYAN);
        for (int x=62; x<156; x+=6) g.fillRect(x,h-31,3,10);
        g.drawString("WD_SYS   /   01010111 01000100",right-210,h-21);
        g.dispose();
    }

    static final class RecentButton extends JButton {
        private static final Color RED = new Color(0xFF425F);
        private boolean empty;

        RecentButton() {
            super("RECENTI ▾");
            setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
            setBackground(INK);
            setForeground(CYAN);
            setPreferredSize(new Dimension(122, 42));
        }

        void setEmpty(boolean empty) {
            this.empty = empty;
            setEnabled(!empty);
            setToolTipText(empty ? "Nessun indirizzo recente" : "Ultimi indirizzi salvati su questo dispositivo");
            setBorderPainted(!empty);
            repaint();
        }

        @Override protected void paintComponent(Graphics graphics) {
            if (!empty) {
                super.paintComponent(graphics);
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), y = h / 2;
            g.setColor(INK);
            g.fillRect(0, 0, w, h);
            Polygon frame = new Polygon(new int[]{1, w-10, w-2, w-2, 10, 1},
                    new int[]{1, 1, 9, h-2, h-2, h-11}, 6);
            g.setColor(new Color(0x320F20));
            g.fillPolygon(frame);
            g.setColor(RED);
            g.drawPolygon(frame);
            g.setStroke(new BasicStroke(2));
            g.drawOval(14, y-9, 18, 18);
            g.drawLine(17, y-6, 29, y+6);
            g.drawString("RECENTI", 43, y + (g.getFontMetrics().getAscent()
                    - g.getFontMetrics().getDescent()) / 2);
            for (int x = w-26; x < w-8; x += 6)
                g.drawLine(x, h-5, x+3, h-9);
            g.dispose();
        }
    }

    static class Command extends JButton {
        Command() {
            super("AVVIA MONITORAGGIO");
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(18, 60, 18, 60));
            setFont(new Font(Font.MONOSPACED, Font.BOLD, 19));
            setForeground(INK);
            setBackground(CYAN);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected void paintComponent(Graphics graphics) {
            int w = getWidth(), h = getHeight();
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(getModel().isPressed() ? getBackground().darker()
                    : getModel().isRollover() && isEnabled() ? getBackground().brighter() : getBackground());
            g.fillPolygon(new int[]{0,w-16,w,w,86,76,0},new int[]{0,0,16,h,h,h-10,h-10},7);
            g.setColor(INK);
            g.fillPolygon(new int[]{21,21,35},new int[]{15,35,25},3);
            for (int x=w-50; x<w-16; x+=9)
                g.fillPolygon(new int[]{x,x+5,x-3,x-8},new int[]{h-23,h-23,h-9,h-9},4);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
