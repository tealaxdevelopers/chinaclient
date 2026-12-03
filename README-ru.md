# China Client (cnclient)

[English](README.md) · [Türkçe](README-tr.md)

Клиентский Fabric-мод для **Minecraft 26.1.2**, **Minecraft 1.21.11** и **Minecraft 1.21.8** — настраиваемые игровые модули, рендеринг, HUD-виджеты и полностью конфигурируемый Click GUI.

![China Client preview](https://github.com/user-attachments/assets/fc46b90d-b2dc-462e-8c18-2e6140380eb3)

## Поддерживаемые версии

| | Minecraft 26.1.2 | Minecraft 1.21.11 | Minecraft 1.21.8 |
| --- | --- | --- | --- |
| Версия клиента | `2.4.5` | `2.4.5-1.21.11` | `2.4.5-1.21.8` |
| Java | 25 или новее | 21 или новее | 21 или новее |
| Fabric Loader | **0.18.6** | **0.18.6** | **0.18.6** |
| Fabric API | `0.155.3+26.1.2` | `0.141.6+1.21.11` | `0.136.1+1.21.8` |
| Окружение | Только клиент | Только клиент | Только клиент |

> **Примечание:** Поддержка Minecraft 1.21.11 и Minecraft 1.21.8 всё ещё находится в активной разработке. Для лучшего опыта рекомендуем **Minecraft 26.1.2**.
>
> **Minecraft 1.21.8 (`cnclient-fabric-2.4.5-1.21.8.jar`) — это ранняя сборка в разработке. Из-за несовпадения сигнатур методов mixin (например, несовпадение дескриптора `FogRendererMixin.setupFog`) он может не запуститься, и его работа **не гарантируется**. Используйте **Minecraft 26.1.2** или **1.21.11** для рабочего клиента.

Все цели собираются из **одного общего дерева `src/`**. Различия API версий изолированы встроенными защищёнными блоками; код не восстанавливается из старого дерева исходников. Подробнее: [tools/multiversion/README.md](tools/multiversion/README.md) и [список файлов, зависящих от версии](tools/multiversion/VERSION-SPECIFIC.md).

## Возможности

- **Настраиваемый Click GUI** — стиль, масштаб, скорость анимации, цвета, звуки и язык интерфейса.
- **Игровые модули** — категории Combat, Movement, Player, Exploit, Render, Misc, Client и HUD.
- **HUD и визуальные настройки** — элементы HUD, параметры рендеринга, шрифты, цвета и эффекты.
- **Пресеты и конфигурация** — сохранение, загрузка, копирование, переименование и восстановление пресетов; импорт и экспорт настроек отдельных модулей.
- **Привязки клавиш и команды** — настройка клавиш модулей и управление параметрами через внутриигровую систему команд.
- **Интеграции с протоколами** — поддержка ViaFabricPlus и интеграция с API Baritone.

Click GUI по умолчанию открывается по **Right Shift**. Привязку можно изменить в настройках клавиш клиента.

## Требования

1. **Minecraft Java Edition** — 26.1.2, 1.21.11 или 1.21.8.
2. **Java** — 25+ для 26.1.2, 21+ для 1.21.11 и 1.21.8.
3. **Fabric Loader 0.18.6 или новее** — все версии используют одну линейку 0.18.x.
4. **Fabric API** — соответствующая версия из таблицы выше.

Дополнительные интеграции, которые рекомендует мод: Baritone, Baritone-Meteor, ViaFabricPlus, Sodium, Lithium, ImmediatelyFast, EntityCulling и Xaero's Minimap. Ни одна из них не требуется для запуска.

> cnclient — только клиентский мод. Не устанавливайте его на выделенный сервер.

## Установка

1. Создайте Fabric-профиль для своей версии Minecraft с Fabric Loader **0.18.6**.
2. Установите соответствующий Fabric API.
3. Скачайте нужный JAR из [последнего релиза](../../releases/latest).
4. Поместите JAR в папку `mods` вашего Minecraft.
5. Запустите Fabric-профиль.

| Minecraft | JAR |
| --- | --- |
| 26.1.2 | `cnclient-fabric-2.4.5.jar` |
| 1.21.11 | `cnclient-fabric-2.4.5-1.21.11.jar` |
| 1.21.8 | `cnclient-fabric-2.4.5-1.21.8.jar` |

Дополнительные моды-интеграции помещаются в ту же папку `mods`. Библиотеки, встроенные в JAR cnclient, обрабатываются Fabric Loader — извлекайте их вручную не нужно.

## Сборка из исходников

Убедитесь, что Git установлен. Gradle wrapper сам скачает нужную версию Gradle и зависимости проекта.

**Windows**

```powershell
git clone https://github.com/tealaxdevelopers/chinaclient.git
cd chinaclient
.\gradlew.bat build
```

**Linux / macOS**

```bash
git clone https://github.com/tealaxdevelopers/chinaclient.git
cd chinaclient
./gradlew build
```

Готовый JAR мода будет находиться здесь:

```
build/libs/
```

Используйте toolchain **Java 25**. Gradle может скачать его автоматически, если он ещё не установлен.

### Сборка всех версий Minecraft

Обычная задача `build` выше собирает Minecraft 26.1.2. Чтобы собрать все релизные JAR из одного дерева исходников, используйте скрипт multiversion. Он требует **Git**, **Node.js**, Java 21 и Java 25:

```bash
./tools/multiversion/build.sh all
```

В Windows запустите его через Git Bash:

```bash
bash tools/multiversion/build.sh all
```

Все JAR будут записаны в `release/`.

### Запуск клиента для разработки

Необязательная задача `runClient` поддерживает локальный экземпляр Prism Launcher. Задайте Gradle-свойства `prismMinecraftDir` и, при необходимости, `prismAccountsPath`. Обычная `build` не требует Prism Launcher.

```powershell
.\gradlew.bat runClient -PprismMinecraftDir="D:/Path/To/Prism/instance/minecraft" -PprismAccountsPath="D:/Path/To/Prism/accounts.json"
```

## Лицензия

Проект распространяется по [лицензии MIT](LICENSE). Встроенные сторонние библиотеки сохраняют свои лицензии.

## Примечания

- `src/` — единственный источник для всех версий; второе дерево исходников не поддерживается.
- Дополнительные интеграции не нужны для запуска клиента.
- Репозиторий активно разрабатывается, поэтому поведение и совместимость могут меняться между коммитами.
