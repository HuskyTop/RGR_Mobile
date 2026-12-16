# Промислова електроустановка (РГР, варіант 12)

Kotlin 1.9.24, Jetpack Compose, MVVM, Room, Retrofit, Flow. minSdk 24, targetSdk 34.

## Як запустити
1. Розпакувати архів у шлях без кирилиці, наприклад `C:\Projects\IndustrialPower`.
2. Android Studio -> File -> Open -> папка `IndustrialPower`.
3. Дочекатися Gradle Sync (перший раз 5-10 хв, потрібен інтернет).
   Якщо Studio пропонує оновити AGP або Gradle, НЕ оновлювати.
   Якщо свариться на JDK: Settings -> Build Tools -> Gradle -> Gradle JDK -> 17.
4. Створити емулятор (Device Manager, API 34) і натиснути Run.

## Тести
- Unit та інтеграційні: ПКМ на `app/src/test/java` -> Run 'Tests in java'
- UI (потрібен емулятор): ПКМ на `app/src/androidTest/java` -> Run 'Tests in java'

## Структура
- `data/local`      Room: Entity, DAO, Database
- `data/remote`     Retrofit + mock-сервер (симулятор лічильника)
- `data/repository` Repository
- `domain`          розрахунки: навантаження, компенсація, аварії, аналітика
- `ui`              Compose-екрани, ViewModel, навігація, тема
