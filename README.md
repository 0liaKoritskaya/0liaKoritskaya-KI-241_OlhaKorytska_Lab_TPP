# Mercedes Team Hub · Лабораторна робота №3

Вебзастосунок на Java 21 і Spring Boot для таблиць `drivers` та `seasons` у PostgreSQL. Схема створюється під час запуску. Вебформи й команди термінала використовують спільний JDBC-код із параметризованими запитами для запису даних.

## Запуск

У папці `lab3` виконай:

```powershell
docker compose up -d
mvn spring-boot:run
```

Відкрий [вебінтерфейс](http://127.0.0.1:8083). Для кожної таблиці можна додати запис, переглянути список, відредагувати або видалити запис.

## Команди термінала

У другому терміналі в папці `lab3` збери JAR командою `mvn package`. Якщо сайт запущено через `java -jar`, перед збіркою зупини його через `Ctrl+C`. У Windows запущений JAR може бути заблокований під час перейменування.

Для команд оновлення та видалення підстав ID, який повернула команда додавання.

```powershell
java -jar target/lab3-0.1.0-SNAPSHOT.jar "insert drivers(full_name='George Russell', nationality='British', car_number=63)"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "insert seasons(year=2026, description='Сезон команди Mercedes')"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "read drivers()"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "read seasons()"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "update drivers(id=1, full_name='George Russell', nationality='British', car_number=63)"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "delete drivers(id=1)"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "delete seasons(id=1)"
```

PostgreSQL слухає лише на локальному інтерфейсі (порт `5433`). Щоб зупинити контейнер зі збереженням даних, виконай `docker compose stop`.
