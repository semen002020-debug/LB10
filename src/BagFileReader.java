import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class BagFileReader {
    public List<Bag> readBags(Path file) throws IOException {
        // Files.lines читает строки по мере обработки. try закрывает файл после чтения.
        try (Stream<String> lines = Files.lines(file)) {
            return lines
                    .map(this::parseBag)       // Из строки получаем Optional с багажом.
                    .flatMap(Optional::stream) // Из пустого Optional в список ничего не попадёт.
                    .toList();
        }
    }

    private Optional<Bag> parseBag(String line) {
        // Формат из восьмой лабы: бирка;рейс;вес;хрупкость.
        // -1 сохраняет пустые поля в конце, чтобы проверить точное количество полей.
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            return Optional.empty();
        }

        String tag = parts[0].strip();
        String flight = parts[1].strip();
        String fragile = parts[3].strip();
        if (tag.isEmpty() || flight.isEmpty()) {
            return Optional.empty();
        }
        // Для анализа нужны три поля. Хрупкость проверяем, чтобы отсеять битые строки из файла.
        if (!fragile.equals("0") && !fragile.equals("1")) {
            return Optional.empty();
        }

        try {
            double weight = Double.parseDouble(parts[2].strip());
            // Вес подходит, если это конечное положительное число.
            if (Double.isFinite(weight) && weight > 0) {
                return Optional.of(new Bag(tag, flight, weight));
            }
        } catch (NumberFormatException e) {
            // В поле веса попался текст. Для этой строки объекта Bag не будет.
            return Optional.empty();
        }

        return Optional.empty();
    }
}
