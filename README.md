# Widget Studio

Android-приложение для создания собственных виджетов на HTML, CSS и JavaScript.

## Что уже есть в первой версии
- Редактор HTML, CSS и JavaScript.
- Предпросмотр на базе Android WebView.
- Локальное сохранение кода.
- Экспорт визуального результата в Android AppWidget.
- Добавление виджета на главный экран через системное окно Android.
- GitHub Actions для автоматической сборки debug APK.

## Техническое ограничение Android
Стандартный Android AppWidget не может напрямую отображать полноценный WebView. Поэтому текущая версия выводит на рабочий стол изображение отрендеренной страницы. Нажатие на виджет открывает приложение. Живая интерактивность, несколько независимых проектов и автоматическое обновление будут развиваться дальше.

## Сборка
Нужны JDK 17, Android SDK 35 и Gradle 8.9.

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Автоматическая сборка
Workflow `.github/workflows/android.yml` собирает APK при push в `main`. Готовый файл публикуется в разделе Artifacts соответствующего запуска GitHub Actions.
