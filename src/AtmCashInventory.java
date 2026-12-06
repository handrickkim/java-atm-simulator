import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class AtmCashInventory {
    private final LinkedHashMap<Integer, Integer> bills = new LinkedHashMap<Integer, Integer>();

    public AtmCashInventory() {
        bills.put(50000, 20);
        bills.put(10000, 50);
        bills.put(5000, 40);
        bills.put(1000, 100);
    }

    public Map<Integer, Integer> calculateDispensePlan(int amount) {
        if (amount <= 0 || amount % 1000 != 0) return Collections.emptyMap();
        int remaining = amount;
        LinkedHashMap<Integer, Integer> plan = new LinkedHashMap<Integer, Integer>();

        for (Map.Entry<Integer, Integer> entry : bills.entrySet()) {
            int denomination = entry.getKey();
            int availableCount = entry.getValue();
            int useCount = Math.min(remaining / denomination, availableCount);
            if (useCount > 0) {
                plan.put(denomination, useCount);
                remaining -= denomination * useCount;
            }
        }

        if (remaining != 0) {
            return Collections.emptyMap();
        }

        return plan;
    }

    public Map<Integer, Integer> dispense(int amount) {
        Map<Integer, Integer> plan = calculateDispensePlan(amount);
        if (plan.isEmpty()) {
            throw new IllegalArgumentException("ATM cannot dispense the requested amount.");
        }

        for (Map.Entry<Integer, Integer> entry : plan.entrySet()) {
            int denomination = entry.getKey();
            bills.put(denomination, bills.get(denomination) - entry.getValue());
        }

        return plan;
    }

    public void deposit(Map<Integer, Integer> notes) {
        if (notes == null) throw new IllegalArgumentException("Missing banknotes.");
        long total = 0;
        for (Map.Entry<Integer, Integer> entry : notes.entrySet()) {
            if (!bills.containsKey(entry.getKey()) || entry.getValue() == null || entry.getValue() < 0) {
                throw new IllegalArgumentException("Invalid banknote denomination or count.");
            }
            total += (long) entry.getKey() * entry.getValue();
        }
        if (total <= 0 || total > Integer.MAX_VALUE - getTotalCash()) {
            throw new IllegalArgumentException("Invalid ATM deposit total.");
        }
        for (Map.Entry<Integer, Integer> entry : notes.entrySet()) {
            bills.put(entry.getKey(), bills.get(entry.getKey()) + entry.getValue());
        }
    }

    public int getTotalCash() {
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : bills.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }
}
