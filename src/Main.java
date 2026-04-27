import java.util.ArrayList;
import java.util.List;

class BankAccount {
    private final String accountNumber;
    private String ownerName;
    private double balance;
    private final List<String> transactionHistory;

    public BankAccount(String accountNumber, String ownerName, double initialBalance) {
        // 🔴 Желательно также проверить accountNumber и ownerName на null и пустые строки.
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        // 🔴 Лучше использовать внутренний метод addTransaction(), чтобы история всегда форматировалась единообразно.
        this.transactionHistory.add("Счет создан. Начальный баланс: " + initialBalance);
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            // 🔴 Вывод в консоль снижает переиспользуемость класса. Лучше бросать исключение или возвращать boolean.
            System.out.println("Сумма пополнения должна быть больше нуля");
            return;
        }
        balance += amount;
        addTransaction("Пополнение: +" + amount);
        // 🔴 Полезно добавить в сообщение итоговый баланс: "Пополнение: +X, Баланс: Y".
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            // 🔴 Аналогично deposit – заменить System.out на исключение.
            System.out.println("Сумма снятия должна быть больше нуля");
            return false;
        }
        if (amount > balance) {
            System.out.println("Недостаточно средств для снятия: " + amount);
            return false;
        }
        balance -= amount;
        addTransaction("Снятие: -" + amount);
        return true;
    }

    public void transfer(BankAccount targetAccount, double amount) {
        if (targetAccount == null) {
            System.out.println("Счет получателя не найден");
            return;
        }
        // 🔴 Не хватает проверки на перевод самому себе (this == targetAccount), иначе возможны дублирующие записи.
        // 🔴 Операция не атомарна: при многопоточном доступе баланс может уйти в минус. Нужна синхронизация.
        if (this.withdraw(amount)) {
            targetAccount.deposit(amount);
            addTransaction("Перевод пользователю " + targetAccount.getOwnerName() + ": -" + amount);
            // 🔴 Здесь возникает дублирование: withdraw() уже добавил запись «Снятие: -X».
            // Правильнее: withdraw() без логирования, либо здесь писать только «Перевод на счёт …», а вызов withdraw() заменить внутренним списанием без истории.
        }
    }

    private void addTransaction(String message) {
        // 🔴 Для аудита стоит добавить временную метку (LocalDateTime.now()) к каждой записи.
        transactionHistory.add(message);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }

    public List<String> getTransactionHistory() {
        // Возврат копии защищает внутренний список от изменений извне.
        return new ArrayList<>(transactionHistory);
    }

    public static void main(String[] args) {
        BankAccount myAcc = new BankAccount("RU123", "Иван Иванов", 1000.0);
        BankAccount friendAcc = new BankAccount("RU456", "Мария Петрова", 500.0);

        myAcc.deposit(500);
        myAcc.transfer(friendAcc, 300);
        myAcc.withdraw(2000); // Попытка снять больше баланса

        System.out.println("Владелец: " + myAcc.getOwnerName());
        // 🔴 При выводе денежных сумм лучше использовать форматирование, например String.format("%.2f", balance).
        System.out.println("Текущий баланс: " + myAcc.getBalance());
        System.out.println("История операций:");
        for (String record : myAcc.getTransactionHistory()) {
            System.out.println("- " + record);
        }

        System.out.println("\nБаланс Марии: " + friendAcc.getBalance());
    }
}