// MemoryDialog.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MemoryDialog extends JDialog {
    private final Calculator calculator;
    private final CalculatorEngine engine;

    public MemoryDialog(Calculator parent, CalculatorEngine engine) {
        super(parent, "Список сохраненных значений", true);
        this.calculator = parent;
        this.engine = engine;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout());
        setSize(450, 350);
        setLocationRelativeTo(calculator);
        getContentPane().setBackground(new Color(45, 45, 48));

        List<Double> memorySlots = engine.getMemorySlots();

//        if (memorySlots.isEmpty()) {
//            showEmptyMessage();
//            return;
//        }

        createMemoryList(memorySlots);
        createControlPanel();
    }

//    private void showEmptyMessage() {
//        JOptionPane.showMessageDialog(this,
//                """
//                        Память калькулятора пуста
//
//                        Используйте MS для сохранения чисел в память
//                        Каждое нажатие MS создает новую ячейку памяти""",
//                "Список памяти", JOptionPane.INFORMATION_MESSAGE);
//        dispose();
//
//    }



    private void createMemoryList(List<Double> memorySlots) {
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(new Color(45, 45, 48));
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        for (int i = 0; i < memorySlots.size(); i++) {
            listPanel.add(createMemoryItem(i, memorySlots.get(i)));
            if (i < memorySlots.size() - 1) {
                listPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(45, 45, 48));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(45, 45, 48));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        JButton clearButton = new JButton("\uD83D\uDEAE");
        clearButton.addActionListener(_ -> {
            engine.memoryClear();
            calculator.showMemoryToast("Все ячейки очищены");
            dispose();
        });


        controlPanel.add(clearButton);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private JPanel createMemoryItem(int index, double value) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBackground(new Color(60, 60, 60));
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        itemPanel.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Курсор руки при наведении

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(60, 60, 60));
        mainPanel.setOpaque(false);
        mainPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));


        // Значение - теперь кликабельное
        JLabel valueLabel = new JLabel(DisplayFormatter.formatDisplayValue(value));
        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Добавляем обработчик клика на значение
        valueLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleNumberClick(index, value);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                valueLabel.setForeground(new Color(156, 61, 61)); // Подсветка при наведении
            }

            @Override
            public void mouseExited(MouseEvent e) {
                valueLabel.setForeground(Color.WHITE);
            }
        });


        // И саму панель тоже делаем кликабельной
        itemPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleNumberClick(index, value);
            }
        });

        mainPanel.add(valueLabel, BorderLayout.CENTER);

        // Панель с кнопками (теперь только M+, M-, MC)
        JPanel buttonPanel = createButtonPanel(index, value, itemPanel);
        mainPanel.add(buttonPanel, BorderLayout.EAST);
        itemPanel.add(mainPanel, BorderLayout.CENTER);

        setupHoverEffects(itemPanel, buttonPanel);

        return itemPanel;
    }

    // Обработчик клика на число
    private void handleNumberClick(int index, double value) {
        calculator.setDisplayValue(value);
        calculator.setStartNewNumber(true);
        calculator.showMemoryToast("Загружено из ячейки ");
        dispose(); // Закрываем диалог после выбора
    }

    private JPanel createButtonPanel(int index, double value, JPanel itemPanel) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setBackground(new Color(60, 60, 60));
        buttonPanel.setOpaque(false);
        buttonPanel.setVisible(false);
        buttonPanel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

        // Кнопка M+ - прибавить текущее значение к ЭТОЙ ячейке
        JButton memoryPlusButton = createSmallButton("M+", "Прибавить текущее значение к этой ячейке");
        memoryPlusButton.addActionListener(_ -> {
            double currentValue = calculator.getDisplayValue();
            // Прибавляем к конкретной ячейке по индексу
            List<Double> slots = engine.getMemorySlots();
            double newValue = slots.get(index) + currentValue;
            slots.set(index, newValue);
            calculator.showMemoryToast("Добавлено к ячейке " + (index + 1));
            dispose();
            new MemoryDialog(calculator, engine).setVisible(true);
        });

        // Кнопка M- - вычесть текущее значение из ЭТОЙ ячейки
        JButton memoryMinusButton = createSmallButton("M-", "Вычесть текущее значение из этой ячейки");
        memoryMinusButton.addActionListener(_ -> {
            double currentValue = calculator.getDisplayValue();
            // Вычитаем из конкретной ячейки по индексу
            List<Double> slots = engine.getMemorySlots();
            double newValue = slots.get(index) - currentValue;
            slots.set(index, newValue);
            calculator.showMemoryToast("Вычтено из ячейки " + (index + 1));
            dispose();
            new MemoryDialog(calculator, engine).setVisible(true);
        });

        // Кнопка MC - очистить ЭТУ ячейку
        JButton memoryClearButton = createSmallButton("MC", "Очистить эту ячейку");
        memoryClearButton.addActionListener(_ -> {
            engine.memoryRemove(index);
            calculator.showMemoryToast("Ячейка " + (index + 1) + " очищена");
            dispose();
            new MemoryDialog(calculator, engine).setVisible(true);
        });

        // Добавляем только M+, M-, MC
        buttonPanel.add(memoryPlusButton);
        buttonPanel.add(memoryMinusButton);
        buttonPanel.add(memoryClearButton);

        return buttonPanel;
    }

    private void setupHoverEffects(JPanel itemPanel, JPanel buttonPanel) {
        itemPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                itemPanel.setBackground(new Color(70, 70, 70));
                buttonPanel.setVisible(true);
                itemPanel.revalidate();
                itemPanel.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Проверяем, действительно ли мышь покинула всю панель
                if (!itemPanel.getBounds().contains(e.getPoint()) &&
                        !buttonPanel.getBounds().contains(e.getPoint())) {
                    itemPanel.setBackground(new Color(60, 60, 60));
                    buttonPanel.setVisible(false);
                    itemPanel.revalidate();
                    itemPanel.repaint();
                }
            }
        });

        // Для панели кнопок тоже добавляем обработчик
        buttonPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                itemPanel.setBackground(new Color(70, 70, 70));
                buttonPanel.setVisible(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!itemPanel.getBounds().contains(e.getPoint())) {
                    itemPanel.setBackground(new Color(60, 60, 60));
                    buttonPanel.setVisible(false);
                    itemPanel.revalidate();
                    itemPanel.repaint();
                }
            }
        });
    }

    private JButton createSmallButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 10));
        button.setPreferredSize(new Dimension(35, 25));
        button.setBackground(new Color(80, 160, 139));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        button.setToolTipText(tooltip);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(button.getBackground().brighter());
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(new Color(80, 160, 139));
            }
        });

        return button;
    }
}