
import javax.swing.*;
import java.awt.*;

public class Calculator extends JFrame {
    private JTextField display;
    private final CalculatorEngine engine;

    public Calculator() {
        engine = new CalculatorEngine();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Калькулятор");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(45, 45, 48));

        initializeComponents();
        setVisible(true);
    }

    private void initializeComponents() {
        createDisplayPanel();
        createButtonPanel();
    }

    private void createDisplayPanel() {
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBackground(new Color(30, 30, 30));
        displayPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        display = new JTextField();
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 28));
        display.setEditable(false);
        display.setText("0");
        display.setBackground(new Color(30, 30, 30));
        display.setForeground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        displayPanel.add(display, BorderLayout.CENTER);

        add(displayPanel, BorderLayout.NORTH);
    }

    private void createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(6, 5, 6, 6));
        buttonPanel.setBackground(new Color(45, 45, 48));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] buttons = {
                "1/x", "x²", "√x", "<<", "MC",
                "%", "CE", "C", "÷", "MR",
                "7", "8", "9", "×", "M+",
                "4", "5", "6", "-", "M-",
                "1", "2", "3", "+", "MS",
                "±", "0", ",", "=", "Mv"
        };

        for (String text : buttons) {
            addButton(buttonPanel, text);
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    public double getDisplayValue() {
        if (display == null) {
            return 0;
        }
        double value = DisplayFormatter.parseDisplayValue(display.getText());
        if (Double.isNaN(value)) {
            setDisplayValue(Double.NaN);
            return 0;
        }
        return value;
    }

    public void setDisplayValue(double value) {
        if (display != null) {
            display.setText(DisplayFormatter.formatDisplayValue(value));
        }
    }

    public void setStartNewNumber(boolean start) {
        engine.setStartNewNumber(start);
    }

    private void handleOperation(CalculatorEngine.Operation op) {
        if (engine.getPendingOperation() != CalculatorEngine.Operation.NONE && !engine.isEqualsPressed()) {
            double result = engine.performOperation(getDisplayValue());
            setDisplayValue(result);
            engine.setCurrentValue(result);
        } else {
            engine.setCurrentValue(getDisplayValue());
        }

        engine.setPendingOperation(op);
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(false);
    }

    private void handleEquals() {
        if (engine.getPendingOperation() != CalculatorEngine.Operation.NONE) {
            double result = engine.performOperation(getDisplayValue());
            setDisplayValue(result);
            engine.setCurrentValue(result);
            engine.setPendingOperation(CalculatorEngine.Operation.NONE);
        } else if (engine.getLastOperation() != CalculatorEngine.Operation.NONE) {
            double currentDisplayValue = getDisplayValue();
            double result = engine.performCalculation(currentDisplayValue,
                    engine.getLastOperand(),
                    engine.getLastOperation());
            setDisplayValue(result);
            engine.setCurrentValue(result);
        }
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(true);
    }

    private void addButton(JPanel panel, final String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        if (text.equals("=")) {
            button.setBackground(new Color(38, 76, 76));
            button.setForeground(Color.WHITE);
        } else if (text.matches("[÷×+\\-]")) {
            button.setBackground(new Color(38, 76, 76));
            button.setForeground(Color.WHITE);
        } else if (text.equals("C") || text.equals("CE")) {
            button.setBackground(new Color(80, 80, 80));
            button.setForeground(new Color(200, 80, 80));
        } else if (text.matches("M[C+RS\\-v]")) {
            button.setBackground(new Color(80, 160, 139));
            button.setForeground(Color.WHITE);
        } else if (text.equals("%") || text.equals("±") || text.equals("√x") ||
                text.equals("1/x") || text.equals("x²") || text.equals("<<")) {
            button.setBackground(new Color(80, 80, 80));
            button.setForeground(new Color(80, 160, 139));
        } else {
            button.setBackground(new Color(60, 60, 60));
            button.setForeground(Color.WHITE);
        }

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().darker());
            }
        });

        button.addActionListener(_ -> buttonClicked(text));
        panel.add(button);
    }

    public void buttonClicked(String text) {
        try {
            if (display == null) {
                return;
            }

            if (text.equals("MC")) {
                handleMemoryClear();
            } else if (text.equals("MR")) {
                handleMemoryRead();
            } else if (text.equals("M+")) {
                handleMemoryPlus();
            } else if (text.equals("M-")) {
                handleMemoryMinus();
            } else if (text.equals("MS")) {
                handleMemorySave();
            } else if (text.equals("Mv")) {
                handleMemoryView();
            }
            else if (text.matches("[0-9]")) {
                if (engine.isEqualsPressed()) {
                    handleClear();
                }
                handleDigitInput(text);
            } else if (text.equals(",")) {
                handleDecimalPoint();
            } else if (text.equals("C")) {
                handleClear();
            } else if (text.equals("CE")) {
                handleClearEntry();
            } else if (text.equals("<<")) {
                handleBackspace();
            } else if (text.equals("±")) {
                handleSignChange();
            } else if (text.equals("%")) {
                handlePercentage();
            } else if (text.matches("[÷×+\\-]")) {
                CalculatorEngine.Operation op = CalculatorEngine.Operation.fromDisplaySymbol(text);
                handleOperation(op);
            } else if (text.equals("=")) {
                handleEquals();
            } else if (text.equals("1/x")) {
                handleReciprocal();
            } else if (text.equals("x²")) {
                handleSquare();
            } else if (text.equals("√x")) {
                handleSquareRoot();
            }
        } catch (Exception e) {
            if (display != null) {
                display.setText("Ошибка");
            }
            engine.setStartNewNumber(true);
            engine.setEqualsPressed(false);
        }
    }

    private void handleDigitInput(String digit) {
        if (display == null) return;

        if (engine.isStartNewNumber() || display.getText().equals("0")) {
            display.setText(digit);
            engine.setStartNewNumber(false);
        } else {
            display.setText(display.getText() + digit);
        }
        engine.setEqualsPressed(false);
    }

    private void handleDecimalPoint() {
        if (display == null) return;

        if (engine.isStartNewNumber()) {
            display.setText("0,");
            engine.setStartNewNumber(false);
        } else if (!display.getText().contains(",")) {
            display.setText(display.getText() + ",");
        }
        engine.setEqualsPressed(false);
    }

    private void handleClear() {
        if (display != null) {
            display.setText("0");
        }
        engine.reset();
    }

    private void handleClearEntry() {
        if (display != null) {
            display.setText("0");
        }
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(false);
    }

    private void handleBackspace() {
        if (display == null) return;

        String currentText = display.getText();
        if (currentText.length() > 1) {
            display.setText(currentText.substring(0, currentText.length() - 1));
        } else {
            display.setText("0");
            engine.setStartNewNumber(true);
        }
        engine.setEqualsPressed(false);
    }

    private void handleSignChange() {
        double value = getDisplayValue();
        value = -value;
        setDisplayValue(value);
        engine.setEqualsPressed(false);
    }

    private void handlePercentage() {
        double value = getDisplayValue();
        value = value / 100;
        setDisplayValue(value);
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(false);
    }

    private void handleReciprocal() {
        double value = getDisplayValue();
        if (value != 0) {
            value = 1 / value;
            setDisplayValue(value);
        } else {
            if (display != null) {
                display.setText("Ошибка");
            }
        }
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(false);
    }

    private void handleSquare() {
        double value = getDisplayValue();
        value = value * value;
        setDisplayValue(value);
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(false);
    }

    private void handleSquareRoot() {
        double value = getDisplayValue();
        if (value >= 0) {
            value = Math.sqrt(value);
            setDisplayValue(value);
        } else {
            if (display != null) {
                display.setText("Ошибка");
            }
        }
        engine.setStartNewNumber(true);
        engine.setEqualsPressed(false);
    }

    private void handleMemorySave() {
        double currentValue = getDisplayValue();
        engine.memorySave(currentValue);
        showMemoryToast("Значение сохранено");
    }

    private void handleMemoryRead() {
        if (engine.getMemorySlotsCount() > 0) {
            double memoryValue = engine.memoryRead();
            setDisplayValue(memoryValue);
            engine.setStartNewNumber(true);
            showMemoryToast("Загружено из последней ячейки");
        } else {
            showMemoryToast("Память пуста");
        }
    }

    private void handleMemoryClear() {
        engine.memoryClear();
        showMemoryToast("Все ячейки памяти очищены");
    }

    private void handleMemoryPlus() {
        if (engine.getMemorySlotsCount() > 0) {
            double current = getDisplayValue();
            engine.memoryAdd(current);
            showMemoryToast("Добавлено к последней ячейке");
        } else {
            showMemoryToast("Нет сохраненных ячеек");
        }
    }

    private void handleMemoryMinus() {
        if (engine.getMemorySlotsCount() > 0) {
            double current = getDisplayValue();
            engine.memorySubtract(current);
            showMemoryToast("Вычтено из последней ячейки");
        } else {
            showMemoryToast("Нет сохраненных ячеек");
        }
    }

    private void handleMemoryView() {
        if (engine.getMemorySlotsCount() == 0) {

            JOptionPane.showMessageDialog(this,
                    """
                            Память калькулятора пуста
                            
                            Используйте MS для сохранения чисел в память
                            Каждое нажатие MS создает новую ячейку памяти""",
                    "Список памяти", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Только если есть данные - создаем диалог
        new MemoryDialog(this, engine).setVisible(true);
    }

    public void showMemoryToast(String message) {
        JWindow toast = new JWindow(this);
        toast.setBackground(new Color(0, 0, 0, 200));

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        toast.getContentPane().add(label);
        toast.pack();

        Point buttonLocation = getLocationOnScreen();
        toast.setLocation(buttonLocation.x + getWidth() - 150, buttonLocation.y + getHeight() - 100);
        toast.setVisible(true);

        Timer timer = new Timer(2000, _ -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    public JTextField getDisplay() {
        return display;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}