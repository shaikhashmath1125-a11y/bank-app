import java.util.Scanner;

class BankAccount {
    private String owner;
    private String pin;
    private double balance;

    public BankAccount(String owner, String pin, double initialBalance) {
        this.owner = owner;
        this.pin = pin;
        this.balance = initialBalance;
    }

    public String getOwner() { return owner; }
    public double getBalance() { return balance; }

    // Returns true if the entered PIN is correct
    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    // Changes the PIN only if the old PIN is correct
    public boolean changePin(String oldPin, String newPin) {
        if (!checkPin(oldPin)) return false;
        pin = newPin;
        return true;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Amount must be greater than 0.");
            return;
        }
        balance += amount;
        System.out.println("Deposited " + amount + ". New balance: " + balance);
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Amount must be greater than 0.");
        } else if (amount > balance) {
            System.out.println("Insufficient balance.");
        } else {
            balance -= amount;
            System.out.println("Withdrew " + amount + ". New balance: " + balance);
        }
    }
}

public class BankApp {
    static Scanner sc = new Scanner(System.in);

    // A PIN is valid if it is exactly 4 digits
    static boolean isValidPin(String pin) {
        return pin.matches("\\d{4}");
    }

    // Reads a number safely so typing letters doesn't crash the program
    static double readAmount() {
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static BankAccount createAccount() {
        System.out.println("=== Create Your Account ===");
        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();

        String pin;
        while (true) {
            System.out.print("Set a 4-digit PIN: ");
            pin = sc.nextLine().trim();
            if (!isValidPin(pin)) {
                System.out.println("PIN must be exactly 4 digits.");
                continue;
            }
            System.out.print("Confirm PIN: ");
            if (pin.equals(sc.nextLine().trim())) break;
            System.out.println("PINs did not match. Try again.");
        }
        System.out.println("Account created! Welcome, " + name + ".");
        return new BankAccount(name, pin, 0);
    }

    // Gives the user 3 attempts to enter the correct PIN
    static boolean login(BankAccount account) {
        final int MAX_ATTEMPTS = 3;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.print("Enter PIN: ");
            if (account.checkPin(sc.nextLine().trim())) {
                System.out.println("Login successful. Hello, " + account.getOwner() + "!");
                return true;
            }
            System.out.println("Wrong PIN. Attempts left: " + (MAX_ATTEMPTS - attempt));
        }
        System.out.println("Too many wrong attempts. Account locked.");
        return false;
    }

    static void showMenu(BankAccount account) {
        String choice;
        do {
            System.out.println("\n--- Bank Menu ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Check balance");
            System.out.println("4. Change PIN");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");
            choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter amount to deposit: ");
                    account.deposit(readAmount());
                    break;
                case "2":
                    System.out.print("Enter amount to withdraw: ");
                    account.withdraw(readAmount());
                    break;
                case "3":
                    System.out.println(account.getOwner() + "'s balance: " + account.getBalance());
                    break;
                case "4":
                    System.out.print("Enter current PIN: ");
                    String oldPin = sc.nextLine().trim();
                    System.out.print("Enter new 4-digit PIN: ");
                    String newPin = sc.nextLine().trim();
                    if (!isValidPin(newPin)) {
                        System.out.println("New PIN must be exactly 4 digits.");
                    } else if (account.changePin(oldPin, newPin)) {
                        System.out.println("PIN changed successfully.");
                    } else {
                        System.out.println("Current PIN is incorrect.");
                    }
                    break;
                case "5":
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        } while (!choice.equals("5"));
    }

    public static void main(String[] args) {
        BankAccount account = createAccount();

        // Log in again after account creation; repeat until the user exits
        while (true) {
            System.out.println("\n=== Login ===");
            if (!login(account)) break;   // locked out -> end program
            showMenu(account);

            System.out.print("\nLogin again? (y/n): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("y")) break;
        }

        System.out.println("Thank you. Goodbye!");
        sc.close();
    }
}
