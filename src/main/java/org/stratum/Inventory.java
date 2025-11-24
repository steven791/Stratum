package org.stratum;

public class Inventory {
    public static final int HOTBAR_SIZE = 9;
    private final byte[] items = new byte[HOTBAR_SIZE];
    private final int[] counts = new int[HOTBAR_SIZE];
    private int selectedSlot = 0;

    public Inventory() {
        // Start with empty inventory
    }

    public boolean add(byte blockId, int count) {
        // First try to stack with existing items
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            if (items[i] == blockId && counts[i] < 64) {
                int space = 64 - counts[i];
                int toAdd = Math.min(space, count);
                counts[i] += toAdd;
                count -= toAdd;
                if (count == 0)
                    return true;
            }
        }

        // Then try to fill empty slots
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            if (items[i] == BlockRegistry.AIR) {
                items[i] = blockId;
                counts[i] = count;
                return true;
            }
        }
        return false; // Inventory full
    }

    public void removeSelected(int count) {
        if (items[selectedSlot] != BlockRegistry.AIR) {
            counts[selectedSlot] -= count;
            if (counts[selectedSlot] <= 0) {
                items[selectedSlot] = BlockRegistry.AIR;
                counts[selectedSlot] = 0;
            }
        }
    }

    public byte getSelectedBlock() {
        return items[selectedSlot];
    }

    public int getSelectedCount() {
        return counts[selectedSlot];
    }

    public void select(int slot) {
        if (slot >= 0 && slot < HOTBAR_SIZE) {
            selectedSlot = slot;
        }
    }

    public void scroll(int direction) {
        selectedSlot -= direction;
        if (selectedSlot < 0)
            selectedSlot = HOTBAR_SIZE - 1;
        if (selectedSlot >= HOTBAR_SIZE)
            selectedSlot = 0;
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public byte getItem(int slot) {
        return items[slot];
    }

    public int getCount(int slot) {
        return counts[slot];
    }
}
