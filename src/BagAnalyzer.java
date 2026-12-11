import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class BagAnalyzer {
    public List<String> findHeavyTags(List<Bag> bags) {
        return bags.stream()
                .filter(bag -> bag.getWeight() > 20.0) // Оставляем багаж тяжелее 20 кг.
                .map(Bag::getTag)                      // Из каждого Bag берём только бирку.
                .sorted()                             // Сортируем получившиеся строки.
                .toList();
    }

    public double averageWeight(List<Bag> bags) {
        // mapToDouble даёт поток чисел, у которого можно вызвать average().
        // Если список пуст, среднее отсутствует. Для вывода используем 0.
        return bags.stream()
                .mapToDouble(Bag::getWeight)
                .average()
                .orElse(0.0);
    }

    public boolean hasBagOver30Kg(List<Bag> bags) {
        // anyMatch вернёт true, как только найдёт первый подходящий багаж.
        return bags.stream().anyMatch(bag -> bag.getWeight() > 30.0);
    }

    public Map<String, List<Bag>> groupByFlight(List<Bag> bags) {
        // Ключ карты — номер рейса, значение — весь багаж этого рейса.
        return bags.stream().collect(Collectors.groupingBy(Bag::getFlight));
    }

    public Optional<Bag> findBest(List<Bag> bags) {
        // Компаратор сравнивает багаж по весу. Из пустого потока max вернёт Optional.empty().
        return bags.stream().max(Comparator.comparingDouble(Bag::getWeight));
    }
}
