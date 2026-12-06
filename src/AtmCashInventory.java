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
        for (Map.Entry<Integer, Integer> entry : notes.entrySet()) {
            int denomination = entry.getKey();
            int count = entry.getValue();
            if (count > 0 && bills.containsKey(denomination)) {
                bills.put(denomination, bills.get(denomination) + count);
            }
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
