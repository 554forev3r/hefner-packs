# Hefner packs — обновление мода

Что внутри архива:
- `src/main/resources/fabric.mod.json` — переименованный манифест (`hefnerpacks`, `Hefner packs`).
- `src/main/java/hefnerpacks/HefnerPacksMod.java` — точка входа, загрузка конфига.
- `src/main/java/hefnerpacks/HefnerConfig.java` — конфиг, все настройки и 4 темы (Фиолетовая, Синяя, Красная, Белая).
- `src/main/java/hefnerpacks/SnowOverlay.java` — эффект падающего снега.
- `src/main/java/hefnerpacks/HefnerSettingsScreen.java` — экран настроек со всеми 10 пунктами.
- `.github/workflows/build.yml` — автосборка `.jar` в GitHub Actions.

Как встроить в свой репозиторий `nova-visuals`:
1. Распакуй содержимое архива поверх своего проекта.
2. Переименуй папку `src/main/resources/assets/texturemenu/` в `src/main/resources/assets/hefnerpacks/`.
3. В своих старых классах `MenuScreen.java` и `Skins.java`:
   - Поменяй `package texmenu;` на `package hefnerpacks;`
   - Замени `"texturemenu"` на `"hefnerpacks"` в путях к текстурам.
   - На кнопку шестерёнки повесь `this.client.setScreen(new HefnerSettingsScreen(this));`
   - В `render(...)` добавь вызов `snowOverlay.render(context, panelX, panelY, panelW, panelH, HefnerConfig.INSTANCE.snowIntensity, delta);`
4. Запушь на GitHub — в разделе Actions появится готовый `.jar`.
