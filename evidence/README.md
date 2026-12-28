# Подтверждение фактического прогона

Контрольный запуск 28.12.2026 в Linux с JDK 21.0.6, Maven 3.9.9, Selenium 4.27.0, Chrome 131.0.6778.204 и JUnit 5.11.4. Браузер был запущен в headless-режиме в подготовленной среде с сетевым прокси.

- maven.log — неизменённый вывод Maven.
- TEST-ru.mospolytech.buggycars.BuggyCarsTest.xml — машинный отчёт Surefire.
- ru.mospolytech.buggycars.BuggyCarsTest.txt — текстовый отчёт Surefire.
- screenshots/ — снимки фактического состояния сайта Selenium после тестов.

Для повторного запуска в обычной Windows используется команда mvn test. Прогон на компьютере студента ещё не выполнен.
