package kitchen.model;

public final class Model {
    private Model() {
    }

    public static class ItemUnavailableException extends Exception {
        public ItemUnavailableException(String item) {
            super(item + " is not on the menu.");
        }
    }

    public static final class Menu {
        private Menu() {
        }

        public static int price(String item) throws ItemUnavailableException {
            switch (item) {
                case "Pizza":
                    return 300;
                case "Pasta":
                    return 250;
                case "Soup":
                    return 150;
                default:
                    throw new ItemUnavailableException(item);
            }
        }
    }

    public static class DaySales {
        private int billCount;
        private int total;

        public synchronized int issueBill(int amount) {
            billCount++;
            total += amount;
            return billCount;
        }

        public synchronized int getBillCount() {
            return billCount;
        }

        public synchronized int getTotal() {
            return total;
        }
    }

    public static abstract class Counter implements Runnable {
        private final String name;
        private final String[] items;
        private final DaySales daySales;
        private int bills;
        private int rejected;
        private int amount;

        public Counter(String name, String[] items, DaySales daySales) {
            this.name = name;
            this.items = items;
            this.daySales = daySales;
        }

        protected abstract int extraCharge();

        @Override
        public void run() {
            for (String item : items) {
                final int price;
                try {
                    price = Menu.price(item) + extraCharge();
                } catch (ItemUnavailableException e) {
                    rejected++;
                    System.out.println(name + " rejected: " + e.getMessage());
                    continue;
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                int billNumber = daySales.issueBill(price);
                bills++;
                amount += price;
                System.out.println(String.format("B%02d", billNumber) + " "
                        + name + " " + item + " Rs. " + price);
            }
        }

        public String getName() {
            return name;
        }

        public int getBills() {
            return bills;
        }

        public int getRejected() {
            return rejected;
        }

        public int getAmount() {
            return amount;
        }
    }

    public static class DineInCounter extends Counter {
        public DineInCounter(String[] items, DaySales daySales) {
            super("Dine-in", items, daySales);
        }

        @Override
        protected int extraCharge() {
            return 20;
        }
    }

    public static class OnlineCounter extends Counter {
        public OnlineCounter(String[] items, DaySales daySales) {
            super("Online", items, daySales);
        }

        @Override
        protected int extraCharge() {
            return 40;
        }
    }
}
