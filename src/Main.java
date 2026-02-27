import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class Main {

    // --------- КРАСИВАЯ СКРУГЛЁННАЯ КНОПКА ----------
    static class RoundButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color pressed;
        private boolean isHover = false;
        private boolean isPressed = false;
        private final int arc;

        RoundButton(String text, Color normal, Color hover, Color pressed, int arc) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.pressed = pressed;
            this.arc = arc;

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { isHover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { isHover = false; isPressed = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { isPressed = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e){ isPressed = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = normal;
            if (isPressed) bg = pressed;
            else if (isHover) bg = hover;

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

            FontMetrics fm = g2.getFontMetrics(getFont());
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

            g2.setColor(getForeground());
            g2.setFont(getFont());
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }

    // --------- ЛОГИКА КАЛЬКУЛЯТОРА ----------
    private static final DecimalFormat DF = new DecimalFormat("0.##########");

    private double storedValue = 0.0;
    private String pendingOp = null;   // "+", "-", "*", "/"
    private boolean startNewNumber = true;

    private final JLabel expressionLabel = new JLabel(" ");
    private final JTextField display = new JTextField("0");

    private double parseDisplay() {
        String s = display.getText().trim();
        if (s.isEmpty() || s.equals("-")) return 0.0;
        return Double.parseDouble(s.replace(',', '.'));
    }

    private void setDisplay(double v) {
        display.setText(DF.format(v));
    }

    private void appendDigit(String d) {
        if (startNewNumber) {
            display.setText(d.equals(".") ? "0." : d);
            startNewNumber = false;
            return;
        }

        String cur = display.getText();
        if (d.equals(".") && cur.contains(".")) return;
        if (cur.equals("0") && !d.equals(".")) display.setText(d);
        else display.setText(cur + d);
    }

    private void clearAll() {
        storedValue = 0.0;
        pendingOp = null;
        startNewNumber = true;
        expressionLabel.setText(" ");
        display.setText("0");
    }

    private void backspace() {
        if (startNewNumber) return;
        String cur = display.getText();
        if (cur.length() <= 1 || (cur.length() == 2 && cur.startsWith("-"))) {
            display.setText("0");
            startNewNumber = true;
        } else {
            display.setText(cur.substring(0, cur.length() - 1));
        }
    }

    private void toggleSign() {
        String cur = display.getText();
        if (cur.equals("0")) return;
        if (cur.startsWith("-")) display.setText(cur.substring(1));
        else display.setText("-" + cur);
        startNewNumber = false;
    }

    private double apply(double a, double b, String op) {
        if ("+".equals(op)) return a + b;
        if ("-".equals(op)) return a - b;
        if ("*".equals(op)) return a * b;
        if ("/".equals(op)) {
            if (b == 0.0) throw new ArithmeticException("Деление на ноль");
            return a / b;
        }
        return b;
    }

    private void operator(String opSymbol, String internalOp) {
        try {
            double current = parseDisplay();

            if (pendingOp == null) {
                storedValue = current;
            } else if (!startNewNumber) {
                storedValue = apply(storedValue, current, pendingOp);
                setDisplay(storedValue);
            }

            pendingOp = internalOp;
            startNewNumber = true;
            expressionLabel.setText(DF.format(storedValue) + " " + opSymbol);

        } catch (ArithmeticException ex) {
            display.setText("Ошибка");
            startNewNumber = true;
            pendingOp = null;
            expressionLabel.setText(" ");
        }
    }

    // ВАЖНО: НЕ называем метод equals(), чтобы не конфликтовать с Object.equals(Object)
    private void doEquals() {
        if (pendingOp == null) return;

        try {
            double current = parseDisplay();
            double result = apply(storedValue, current, pendingOp);
            setDisplay(result);

            storedValue = result;
            pendingOp = null;
            startNewNumber = true;
            expressionLabel.setText(" ");

        } catch (ArithmeticException ex) {
            display.setText("Ошибка");
            startNewNumber = true;
            pendingOp = null;
            expressionLabel.setText(" ");
        }
    }

    // --------- UI ----------
    private JPanel rootPanel() {
        Color bg = new Color(18, 18, 22);
        Color panelBg = new Color(24, 24, 30);

        Color digitN = new Color(55, 55, 70);
        Color digitH = new Color(70, 70, 90);
        Color digitP = new Color(40, 40, 55);

        Color opN = new Color(255, 140, 0);
        Color opH = new Color(255, 165, 60);
        Color opP = new Color(205, 110, 0);

        Color utilN = new Color(90, 90, 110);
        Color utilH = new Color(110, 110, 135);
        Color utilP = new Color(70, 70, 90);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(bg);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setBackground(bg);

        expressionLabel.setForeground(new Color(180, 180, 200));
        expressionLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        display.setEditable(false);
        display.setBackground(panelBg);
        display.setForeground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 36));
        display.setCaretColor(Color.WHITE);

        top.add(expressionLabel, BorderLayout.NORTH);
        top.add(display, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(5, 4, 10, 10));
        grid.setBackground(bg);

        Font fDigit = new Font("SansSerif", Font.BOLD, 22);
        Font fOp = new Font("SansSerif", Font.BOLD, 22);

        addBtn(grid, new RoundButton("C", utilN, utilH, utilP, 18), fOp, e -> clearAll());
        addBtn(grid, new RoundButton("⌫", utilN, utilH, utilP, 18), fOp, e -> backspace());
        addBtn(grid, new RoundButton("±", utilN, utilH, utilP, 18), fOp, e -> toggleSign());
        addBtn(grid, new RoundButton("÷", opN, opH, opP, 18), fOp, e -> operator("÷", "/"));

        addBtn(grid, new RoundButton("7", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("7"));
        addBtn(grid, new RoundButton("8", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("8"));
        addBtn(grid, new RoundButton("9", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("9"));
        addBtn(grid, new RoundButton("×", opN, opH, opP, 18), fOp, e -> operator("×", "*"));

        addBtn(grid, new RoundButton("4", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("4"));
        addBtn(grid, new RoundButton("5", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("5"));
        addBtn(grid, new RoundButton("6", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("6"));
        addBtn(grid, new RoundButton("−", opN, opH, opP, 18), fOp, e -> operator("−", "-"));

        addBtn(grid, new RoundButton("1", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("1"));
        addBtn(grid, new RoundButton("2", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("2"));
        addBtn(grid, new RoundButton("3", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("3"));
        addBtn(grid, new RoundButton("+", opN, opH, opP, 18), fOp, e -> operator("+", "+"));

        addBtn(grid, new RoundButton("0", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("0"));
        addBtn(grid, new RoundButton(".", digitN, digitH, digitP, 18), fDigit, e -> appendDigit("."));

        addBtn(grid,
                new RoundButton("=", new Color(0, 170, 120), new Color(40, 200, 150), new Color(0, 130, 90), 18),
                fOp,
                e -> doEquals()
        );

        addBtn(grid, new RoundButton("%", utilN, utilH, utilP, 18), fOp, e -> {
            try { setDisplay(parseDisplay() / 100.0); startNewNumber = true; }
            catch (Exception ignored) {}
        });

        root.add(top, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);

        // Горячие клавиши
        root.setFocusable(true);
        root.addKeyListener(new KeyAdapter() {
            @Override public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isDigit(c)) appendDigit(String.valueOf(c));
                else if (c == '.' || c == ',') appendDigit(".");
                else if (c == '+') operator("+", "+");
                else if (c == '-') operator("−", "-");
                else if (c == '*') operator("×", "*");
                else if (c == '/') operator("÷", "/");
                else if (c == '\n' || c == '=') doEquals();
                else if (c == 8) backspace(); // backspace
            }
        });

        return root;
    }

    private void addBtn(JPanel grid, RoundButton btn, Font font, ActionListener al) {
        btn.setFont(font);
        btn.addActionListener(al);
        btn.setPreferredSize(new Dimension(80, 64));
        grid.add(btn);
    }

    private void showUI() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        JFrame f = new JFrame("Calculator");
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setContentPane(rootPanel());
        f.setSize(380, 520);
        f.setMinimumSize(new Dimension(340, 480));
        f.setLocationRelativeTo(null);
        f.setVisible(true);

        f.getContentPane().requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().showUI());
    }
}