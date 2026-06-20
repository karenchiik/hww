import java.util.Scanner;

// 1. НАШІ КЛАСИ ВИКЛЮЧЕНЬ (Ловимо тільки їх, ніяких загальних Exception)
class RegistrationException extends Exception {
    public RegistrationException(String message) { super(message); }
}

class AuthException extends Exception {
    public AuthException(String message) { super(message); }
}

class InvalidMenuChoiceException extends Exception {
    public InvalidMenuChoiceException(String message) { super(message); }
}

// 2. КЛАС КОРИСТУВАЧА
class User {
    String username;
    String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }
}

// 3. ГОЛОВНИЙ КЛАС ПРОГРАМИ
public class Main {
    // Масив на 15 елементів (за умовою)
    static User[] users = new User[15];
    static int userCount = 0;

    // Масив заборонених слів
    static String[] forbiddenWords = {"admin", "pass", "password", "qwerty", "ytrewq"};

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Головний цикл програми, який ніколи не переривається аварійно
        while (true) {
            try {
                showMenu();
                String choice = scanner.nextLine().trim();

                // Перевірка: чи користувач взагалі щось ввів
                if (choice.isEmpty()) {
                    throw new InvalidMenuChoiceException("Ви нічого не ввели. Оберіть пункт від 1 до 5.");
                }

                if (choice.equals("1")) {
                    // Ловимо помилки реєстрації
                    try {
                        register(scanner);
                    } catch (RegistrationException e) {
                        System.out.println("[ПОМИЛКА РЕЄСТРАЦІЇ]: " + e.getMessage());
                    }
                } else if (choice.equals("2")) {
                    // Ловимо помилки видалення
                    try {
                        delete(scanner);
                    } catch (AuthException e) {
                        System.out.println("[ПОМИЛКА ВИДАЛЕННЯ]: " + e.getMessage());
                    }
                } else if (choice.equals("3")) {
                    // Ловимо помилки входу / дії
                    try {
                        performAction(scanner);
                    } catch (AuthException e) {
                        System.out.println("[ПОМИЛКА АУТЕНТИФІКАЦІЇ]: " + e.getMessage());
                    }
                } else if (choice.equals("4")) {
                    addForbidden(scanner);
                } else if (choice.equals("5")) {
                    System.out.println("Програма завершила роботу. Бувай!");
                    break; // Єдиний правильний вихід з програми
                } else {
                    // Якщо ввели літери або інші цифри (наприклад "0" чи "abc")
                    throw new InvalidMenuChoiceException("Невірна команда '" + choice + "'. Будь ласка, введіть число від 1 до 5.");
                }

            } catch (InvalidMenuChoiceException e) {
                // Обробка помилки неправильного вводу в меню
                System.out.println("[ПОМИЛКА МЕНЮ]: " + e.getMessage());
            }

            System.out.println("----------------------------------------");
        }
    }

    public static void showMenu() {
        System.out.println("\n=== СИСТЕМА АУТЕНТИФІКАЦІЇ ===");
        System.out.println("1 - Зареєструвати нового користувача");
        System.out.println("2 - Видалити користувача за ім'ям");
        System.out.println("3 - Виконати дію від імені користувача");
        System.out.println("4 - Додати заборонене слово для паролів");
        System.out.println("5 - Вийти з програми");
        System.out.print("Ваш вибір: ");
    }

    // МЕТОД РЕЄСТРАЦІЇ
    public static void register(Scanner scanner) throws RegistrationException {
        // Перевірка ліміту масиву
        if (userCount >= 15) {
            throw new RegistrationException("Неможливо додати користувача! Досягнуто ліміту системи (макс. 15 користувачів).");
        }

        System.out.print("Введіть логін (мін. 5 символів, без пробілів): ");
        String username = scanner.nextLine().trim();
        System.out.print("Введіть пароль (мін. 10 символів, латиниця, 3 цифри, 1 спецсимвол): ");
        String password = scanner.nextLine(); // пробіли перевіримо всередині валідатора

        // Валідація імені
        if (username.length() < 5) {
            throw new RegistrationException("Ім'я користувача занадто коротке (мінімум 5 символів).");
        }
        if (username.contains(" ")) {
            throw new RegistrationException("Ім'я користувача не повинно містити пробілів.");
        }

        // Перевірка унікальності імені в масиві
        for (int i = 0; i < 15; i++) {
            if (users[i] != null && users[i].username.equalsIgnoreCase(username)) {
                throw new RegistrationException("Користувач з ім'ям '" + username + "' вже зареєстрований.");
            }
        }

        // Валідація пароля
        validatePassword(password);

        // Додавання в масив на перше вільне (null) місце
        for (int i = 0; i < 15; i++) {
            if (users[i] == null) {
                users[i] = new User(username, password);
                userCount++;
                System.out.println("[УСПІХ]: Користувача '" + username + "' успішно створено!");
                return;
            }
        }
    }

    // МЕТОД ВИДАЛЕННЯ
    public static void delete(Scanner scanner) throws AuthException {
        System.out.print("Введіть ім'я користувача, якого потрібно видалити: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            throw new AuthException("Ім'я для видалення не може бути порожнім.");
        }

        // Шукаємо користувача
        for (int i = 0; i < 15; i++) {
            if (users[i] != null && users[i].username.equalsIgnoreCase(username)) {
                users[i] = null; // Звільняємо комірку масиву
                userCount--;
                System.out.println("[УСПІХ]: Користувача '" + username + "' успішно видалено. З'явилося вільне місце.");
                return;
            }
        }
        // Якщо цикл пройшов і нікого не знайшов
        throw new AuthException("Користувача з ім'ям '" + username + "' не знайдено в системі.");
    }

    // МЕТОД ВИКОНАННЯ ДІЇ
    public static void performAction(Scanner scanner) throws AuthException {
        System.out.print("Введіть ім'я користувача: ");
        String username = scanner.nextLine().trim();
        System.out.print("Введіть пароль: ");
        String password = scanner.nextLine();
        System.out.print("Введіть дію, яку бажаєте виконати: ");
        String action = scanner.nextLine().trim();

        if (action.isEmpty()) {
            throw new AuthException("Дія не може бути порожньою.");
        }

        // Шукаємо користувача і пере