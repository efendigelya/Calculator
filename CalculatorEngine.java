import java.util.ArrayList;
import java.util.List;

public class CalculatorEngine {
    public enum Operation {
        ADD("+"),
        SUBTRACT("-"),
        MULTIPLY("×", "*"),
        DIVIDE("÷", "/"),
        EQUALS("="),
        NONE("");

        private final String displaySymbol;
        private final String internalSymbol;

        Operation(String displaySymbol) {
            this.displaySymbol = displaySymbol;
            this.internalSymbol = displaySymbol;
        }

        Operation(String displaySymbol, String internalSymbol) {
            this.displaySymbol = displaySymbol;
            this.internalSymbol = internalSymbol;
        }

        public String getDisplaySymbol() { return displaySymbol; }
        public String getInternalSymbol() { return internalSymbol; }

        public static Operation fromDisplaySymbol(String symbol) {
            for (Operation op : values()) {
                if (op.displaySymbol.equals(symbol)) {
                    return op;
                }
            }
            return NONE;
        }
    }

    private double currentValue;
    private Operation pendingOperation;
    private boolean startNewNumber;
    private boolean equalsPressed;
    private Operation lastOperation;
    private double lastOperand;

    // Список сохраненных значений через MS (последний добавленный - первый в списке)
    private final List<Double> memorySlots;

    public CalculatorEngine() {
        memorySlots = new ArrayList<>();
        reset();
    }

    public void reset() {
        currentValue = 0;
        pendingOperation = Operation.NONE;
        startNewNumber = true;
        equalsPressed = false;
        lastOperation = Operation.NONE;
        lastOperand = 0;
    }

    // Методы для работы с памятью
    public void memorySave(double value) {
        // Новые значения добавляются в начало списка (сверху)
        memorySlots.addFirst(value);
    }

    public double memoryRead() {
        if (memorySlots.isEmpty()) {
            return 0;
        }
        // Всегда читаем ПЕРВЫЙ элемент (последний добавленный)
        return memorySlots.getFirst();
    }

    public void memoryClear() {
        memorySlots.clear();
    }

    public void memoryAdd(double value) {
        if (!memorySlots.isEmpty()) {
            // Прибавляем к ПЕРВОМУ элементу (последнему добавленному)
            double newValue = memorySlots.getFirst() + value;
            memorySlots.set(0, newValue);
        }
    }

    public void memorySubtract(double value) {
        if (!memorySlots.isEmpty()) {
            // Вычитаем из ПЕРВОГО элемента (последнего добавленного)
            double newValue = memorySlots.getFirst() - value;
            memorySlots.set(0, newValue);
        }
    }

    // Удаление конкретной ячейки по индексу
    public void memoryRemove(int index) {
        if (index >= 0 && index < memorySlots.size()) {
            memorySlots.remove(index);
        }
    }

    // Получение списка ячеек (последний добавленный - первый)
    public List<Double> getMemorySlots() {
        return new ArrayList<>(memorySlots);
    }

    public int getMemorySlotsCount() {
        return memorySlots.size();
    }

    public boolean isMemoryHasValue() {
        return !memorySlots.isEmpty();
    }

    public double performCalculation(double a, double b, Operation op) {
        return switch (op) {
            case ADD -> a + b;
            case SUBTRACT -> a - b;
            case MULTIPLY -> a * b;
            case DIVIDE -> b != 0 ? a / b : Double.NaN;
            default -> b;
        };
    }

    public double performOperation(double displayValue) {
        if (pendingOperation == Operation.NONE) return displayValue;

        double result = currentValue;

        switch (pendingOperation) {
            case ADD: result += displayValue; break;
            case SUBTRACT: result -= displayValue; break;
            case MULTIPLY: result *= displayValue; break;
            case DIVIDE:
                if (displayValue != 0) result /= displayValue;
                else return Double.NaN;
                break;
            default: break;
        }

        lastOperation = pendingOperation;
        lastOperand = displayValue;
        pendingOperation = Operation.NONE;

        return result;
    }

    // Геттеры и сеттеры
    public Operation getPendingOperation() { return pendingOperation; }
    public void setPendingOperation(Operation op) { this.pendingOperation = op; }

    public double getCurrentValue() { return currentValue; }
    public void setCurrentValue(double value) { this.currentValue = value; }

    public boolean isStartNewNumber() { return startNewNumber; }
    public void setStartNewNumber(boolean start) { this.startNewNumber = start; }

    public boolean isEqualsPressed() { return equalsPressed; }
    public void setEqualsPressed(boolean pressed) { this.equalsPressed = pressed; }

    public Operation getLastOperation() { return lastOperation; }
    public double getLastOperand() { return lastOperand; }
}