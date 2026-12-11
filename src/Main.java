import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        Path file = Path.of("data", "v16", "bags.txt");
        BagFileReader reader = new BagFileReader();
        BagAnalyzer analyzer = new BagAnalyzer();

        try {
            List<Bag> bags = reader.readBags(file);
            System.out.println("Загружено корректных записей: " + bags.size());

            System.out.println("Бирки багажа тяжелее 20 кг: " + analyzer.findHeavyTags(bags));
            System.out.printf("Средний вес: %.2f кг%n", analyzer.averageWeight(bags));
            System.out.println("Есть багаж тяжелее 30 кг: " + (analyzer.hasBagOver30Kg(bags) ? "да" : "нет"));

            System.out.println("\nКоличество багажа по рейсам");
            analyzer.groupByFlight(bags).forEach((flight, bagsOnFlight) ->
                    System.out.println(flight + " — " + bagsOnFlight.size()));

            showBest("Исходный список", analyzer.findBest(bags));
            showBest("Пустой список", analyzer.findBest(List.of()));

            // getEpochSecond возвращает количество секунд с начала 1 января 1970 года по UTC.
            long epochSeconds = Instant.now().getEpochSecond();
            System.out.println("\nТекущее время в секундах Unix: " + epochSeconds);
        } catch (IOException | UncheckedIOException e) {
            // Ошибка может возникнуть при открытии файла или при чтении строк потоком.
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
    }

    private static void showBest(String title, Optional<Bag> best) {
        System.out.println("\n" + title);

        // map превращает найденный Bag в строку. Для пустого Optional берём текст из orElse.
        String description = best
                .map(bag -> bag.getTag() + " — " + bag.getWeight() + " кг")
                .orElse("Нет данных");
        System.out.println("Отчёт через map и orElse: " + description);

        try {
            // Для этого действия объект обязателен. Если его нет, создаём исключение.
            Bag bag = best.orElseThrow(() -> new NoSuchElementException("Нет данных для выбора самого тяжёлого багажа"));
            System.out.println("Объект через orElseThrow: " + bag.getTag() + " — " + bag.getWeight() + " кг");
        } catch (NoSuchElementException e) {
            // Печатаем тип и сообщение исключения, после чего программа продолжает работу.
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
