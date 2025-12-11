package com.example;

public class Main {
    public static void main(String[] args) {
        testLinearProbing();
        testQuadraticProbing();
        testDoubleHashing();
    }

    private static void testLinearProbing() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ЛИНЕЙНОЕ ПРОБИРОВАНИЕ (Linear Probing)");
        System.out.println("=".repeat(50));
        MyHashMap<String, Student> map = new MyHashMap<>(8, CollisionMethod.LINEAR_PROBING);
        map.put("Bob", new Student("Bob", 2, 4.5)); // hash % 8 = 5
        map.put("Homer", new Student("Homer", 1, 4.8));
        map.put("Carl", new Student("Carl", 3, 3.9));
        map.put("Marry", new Student("Marry", 2, 4.7)); // hash % 8 = 5 (коллизия с Bob!)
        map.put("Tom", new Student("Tom", 4, 4.2));
        map.put("Rob", new Student("Rob", 4, 4.2)); // hash % 8 = 5 (еще одна коллизия!)
        System.out.println("\nДобавлено 6 студентов");
        map.printTable();
        map.printStatistics();
        System.out.println("\nПоиск студента Carl:");
        Student found = map.get("Carl");
        System.out.println("Найден: " + found);

        System.out.println("\nУдаление студента Homer:");
        map.remove("Homer");
        map.printTable();
        map.printStatistics();
    }

    private static void testQuadraticProbing() {
        System.out.println("\n\n" + "=".repeat(50));
        System.out.println("КВАДРАТИЧНОЕ ПРОБИРОВАНИЕ (Quadratic Probing)");
        System.out.println("=".repeat(50));
        MyHashMap<String, Student> map = new MyHashMap<>(8, CollisionMethod.QUADRATIC_PROBING);
        map.put("Bob", new Student("Bob", 1, 4.0)); // hash % 8 = 5
        map.put("Marry", new Student("Marry", 2, 4.2)); // hash % 8 = 5 (коллизия с Bob!)
        map.put("Tom", new Student("Tom", 3, 4.5));
        map.put("Jo", new Student("Jo", 2, 4.8));

        System.out.println("\nДобавлено 4 студента");
        map.printTable();
        map.printStatistics();
    }

    private static void testDoubleHashing() {
        System.out.println("\n\n" + "=".repeat(50));
        System.out.println("ДВОЙНОЕ ХЕШИРОВАНИЕ (Double Hashing)");
        System.out.println("=".repeat(50));
        MyHashMap<String, Student> map = new MyHashMap<>(8, CollisionMethod.DOUBLE_HASHING);
        map.put("Bob", new Student("Bob", 2, 3.9)); // hash % 8 = 5
        map.put("Marry", new Student("Marry", 1, 4.3)); // hash % 8 = 5 (коллизия с Bob!)
        map.put("Mike", new Student("Mike", 3, 4.6));
        map.put("Tom", new Student("Tom", 2, 4.1));

        System.out.println("\nДобавлено 4 студента");
        map.printTable();
        map.printStatistics();
    }
}