## Portal

Portal — это набор инструментов для обхода интернет-цензуры.
Позволяет установить и настроить [Xray](https://xtls.github.io/ru/), Mihomo, Zapret2 и Nginx.
Цель проекта — сразу дать пользователю надёжные конфиги, работающие в России, не лишая, однако, контроля над процессом.

### Отдельные мануалы скриптов:

Многие скрипты рассчитаны на Rocky Linux (Alma, Centos,..), но некоторые работают и на Debian (Ubuntu,..).

- [install-server-rocky.sh](Readme-server.md) — общая настройка сервера,
от установки xray-core до создания своего сайта с сертификатом Let's Encrypt.

- [install-mirror.sh](Readme-mirror.md) — создать «зеркало» — промежуточный узел
для перенаправления HTTPS/TLS трафика, а такжа трафика, который маскируется под таковой.

- [install-mirror-udp.sh](Readme-mirror.md) — создать «зеркало»
для перенаправления UDP трафика.

- [install-zapret2-rocky.sh](Readme-zapret2.md) — помогает установить
Zapret2 — инструмент манипулирования пакетами для обмана DPI/ТСПУ между российским и заграничным серверами.

- [install-misc-rocky.sh](Readme-misc.md) —  настройка BBR,
установка wgcf для настройки WARP.

### Конфигурации

Portal в узком смысле — это инструмент для создания простых TOML-конфигов, из которых получаются конфиги для серверов и клиентов Xray и Mihomo.
Поддержаваются следующие конфигурации:

- `--xhttp` Xray «прячется» за ваш собственный сайт на Nginx. Есть поддержка «зеркала» (когда адрес и SNI не совпадают),
раздельной загрузки и выгрузки, поддержка цепочки из двух серверов с подключением выходного узла
по схеме реверс-прокси.

- `--mieru` Mieru конфигурация для ядра Mihomo. TUN, перехват DNS, правила для российских сайтов,
раздельное туннелирование по приложениям (Windows, Linux). Может работать через UDP-«зеркало».

### Установка scala-cli

Для генерации и преобразования файлов конфигурации нужно установить `scala-cli`,
так как модули Portal написаны на языке Scala. [One-liner](https://scala-cli.virtuslab.org/install)
для установки (для обычного пользователя, не root):

```
    curl -sSLf https://scala-cli.virtuslab.org/get | sh
```

### Установка Portal

Склонируйте директорию проекта и перейдите в неё.
Для работы понадобятся файлы в директориях `apps` и `src`.

```
    git clone https://git.sr.ht/~atom4peace/portal
    cd portal
```

### Работа с конфигами

Промпт-генерация конфиг-файла `portal.toml` для XHTTP или Mieru (--xhttp или --mieru):

```
    scala-cli run apps/init.scala -- --xhttp portal.toml
```

TOML-файл удобно читать и легко редактировать. Он содержит необходимый минимум параметров Xray.
Для работы без подключения к интернету используйте `scala-cli run --power --offline`.

Конвертация TOML файла в файл конфигурации config.json для xray-core (сервер --server, клиент --client):
```
    scala-cli run apps/convert.scala -- --server portal.toml config.json
```

Серверный JSON-конфиг можно сразу скопировать на VPS и запустить с ним Xray:

```
    sudo cp config.json /usr/local/etc/xray/
    sudo systemctl restart xray
```

Конвертация TOML файла в клиентский файл конфигурации xray-core для конкретного пользователя,
id которого начинается на `E3Fbb`:
```
    scala-cli run apps/convert.scala -- --user e3fbb portal.toml config.json
```

Без указания пользователя (--client) генерируется конфиг для первого полязователя в списке. Если
указать id пользователя из списка `rproxyUsers`, будет сгенерирован JSON конфиг для выходнго
узла в схеме с обратным прокси (reverse proxy).

Преобразование TOML-конфига в список URI для всех пользователей (ссылки-ключи `vless://`), для использования в приложениях:

```
scala-cli run ./apps/convert2uri.scala -- --xhttp config.toml links.txt
```

URI для пользователя с id, который начинается на `E3Fbb`:

```
scala-cli run ./apps/convert2uri.scala -- --xhttp --user e3fbb config.toml links.txt
```

Для тонкой настройки внесите изменения в `src/Custom.md`.

### Поддержать

[Поддерюать, предложить, задать вопрос](Donations.md)
