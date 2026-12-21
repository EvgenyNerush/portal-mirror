package portal

object Routing:
  case class Rule(
      proxy: Set[String], // списки доменов без повторов
      direct: Set[String],
      block: Set[String]
  )

  // сборник всех правил (для сервера и клиента)
  case class Rules(
      blockOnDns: Set[String], // домены, для которых DNS не будет возвращать IP
      clientProcessDirect: Set[
        String
      ],                       // имёна процессов в Windows и Linux, для направления их трафика напрямую
      clientRules: List[Rule],
      serverRules: List[Rule]
  )

  // преобразует названия сетов в список доменных имён или имён процессов
  def extract(map: Map[String, Set[String]], keys: String*): Set[String] =
    keys.toSet.flatMap { name => map.getOrElse(name, Set()) }

  val domainSets = Map(
    "all"              -> Set( // специальный случай
      "all"
    ),
    "observatory"      -> Set( // для использования в балансировщике
      "www.google.com"
    ),
    "cloudflare"       -> Set( // для исключения из whatismyip
      "cloudflare.com"
    ),
    "dns"              -> Set(
      "cloudflare-dns.com",
      "cloudflare-ech.com",
      "one.one.one.one",
      "dns.google",
      "quad9.net",
      "opendns.com"
    ),
    "media"            -> Set(
      "grani.ru",
      "ej.ru",
      "kasparov.ru",
      "newtimes.ru",
      "tvrain.ru",
      "echo.msk.ru",
      "the-village.ru",
      "arsvest.ru",
      "zasekin.ru",
      "trv-science.ru",
      "lentachel.ru",
      "snob.ru",
      "republic.ru",
      "colta.ru",
      "paperpaper.ru",
      "tjournal.ru",
      "newizv.ru",
      "itsmycity.ru",
      "zahav.ru",
      "theins.ru",
      "novayagazeta.ru",
      "riafan.ru",
      "polit.ru",
      "fn-volga.ru",
      "4pda.ru",
      "imgsrc.ru",
      "te-st.ru"
    ),
    "ru"               -> Set(
      "ru",
      "xn--p1ai",               // .рф
      "by",
      "xn--90ais",              // .бел
      "xn--d1acpjx3f.xn--p1ai", // яндекс.рф
      "yandex.net",
      "yandex.org",
      "yastatic.net",
      "yandexcloud.net",
      "yandex-bank.net",
      "yandex.md",
      "ymetrica1.com",
      "naydex.net",
      "ozonusercontent.com",
      "sberbank.com",
      "giga.chat",
      "upravel.com",
      "afp.ai",
      "flocktory.com",
      "wbstatic.net",
      "vk.com",
      "vk-portal.net",
      "vk.cc",
      "mvk.com",
      "userapi.com",
      "vk-cdn.me",
      "vk-cdn.net",
      "vk.cc",
      "vk.design",
      "vk.link",
      "vk.me",
      "vkcache.com",
      "vkgo.app",
      "vklive.app",
      "vkmessenger.com",
      "vkmessenger.app",
      "vkuseraudio.com",
      "vkuseraudio.net",
      "vkuserlive.net",
      "vkuservideo.com",
      "vkuservideo.net",
      "vkuser.net",
      "mytrk.ru",
      "vktrk.com",
      "mycdn.me",
      "2gis.com",
      "lenta.com",
      "gldn.net",
      "avito.st",
      "gismeteo.st",
      "gismeteo.net",
      "mradx.net",
      "aestatic.net",
      "pushwoosh.com",
      "otm-r.com",
      "championat.com",
      "rus-tv.su",
      "kpcdn.net",
      "kp.house",
      "kp.kg",
      "kaspersky-labs.com",
      "eaglecdn.com",
      "livejournal.com",
      "livejournal.net",
      "d-cd.net",
      "mayak.help",
      "payselection.com",
      "edc.sale",
      "stellarlabs.ai",
      "myminsk.com",
      "sputniknews.com",
      "sputnikglobe.com",
      "telega.info",
      "chizhik.club",
      "magnit.com"
    ),
    "rublacklist"      -> Set( // им приказали выявлять VPN; блокировки этих доменов
      // должно быть достатачно, чтобы соответствующие приложения не работали
      "sberbank.ru",
      "sberbank.com",
      "sbermarket.ru",
      "giga.chat",
      "kuper.ru",
      "megamarket.ru",
      "yandex.ru",
      "yandex.com",
      "yandex.net",
      "ya.ru",
      "dzen.ru",
      "kinopoisk.ru",
      "ozon.ru",
      "samokat.ru",
      "mail.ru",
      "ok.ru",
      "vk.ru",
      "vk.com",
      "vkvideo.ru",
      "gosuslugi.ru",
      "gu-st.ru",
      "vamprivet.ru",
      "nspk.ru",
      "alfabank.ru",
      "tbank.ru",
      "vtb.com",
      "vtb.ru",
      "wildberries.ru",
      "avito.ru",
      "mts.ru",
      "mtsbank.ru",
      "megafon.ru",
      "x5.ru",
      "x5club.ru",
      "perekrestok.ru",
      "chizhik.club",
      "5ka.ru",
      "magnit.com",
      "mm.ru",
      "2gis.ru",
      "ivi.ru",
      "wink.ru",
      "rutube.ru",
      "rustore.ru",
      "hh.ru",
      "litres.ru",
      "cian.ru",
      "lamoda.ru",
      "vseinstrumenti.ru",
      "gismeteo.ru",
      "rambler.ru",
      "lemanapro.ru",
      "tutu.ru",
      "vkusvill.ru",
      "lenta.com",
      "max.ru",
      "oneme.ru",
      "okcdn.ru"
    ),
    "whatismyip"       -> Set(
      "cloudflare.com",
      "whatismyip.com",
      "whatismyipaddress.com",
      "showmyip.com",
      "myip.com",
      "ipv4-internet.yandex.net",
      "ipv6-internet.yandex.net",
      "ifconfig.me",
      "ipconfig.com",
      "api.ipify.org",
      "checkip.amazonaws.com",
      "ip.mail.ru",
      "2ip.ru",
      "2ip.io",
      "radar.cloudflare.com",
      "ip-api.com",
      "ipapi.co",
      "api.iplocation.net",
      "getmyip.dev",
      "ipinfo.io",
      "ip.sb",
      "ipwho.is",
      "get.geojs.io",
      "api.country.is",
      "api.ipquery.io",
      "ident.me",
      "ifconfig.co",
      "dnsleaktest.com"
    ),
    "torrent_sites"    -> Set(
      "rutracker.org",
      "rutracker.nl",
      "rutracker.net",
      "thepiratebay.org",
      "1337x.to",
      "eztv.re",
      "yts.mx",
      "zamunda.net"
    ),
    "torrent_announce" -> Set(
      "tracker.opentrackr.org",
      "open.stealth.si",
      "open.demonii.com",
      "exodus.desync.com",
      "explodie.org",
      "tracker.qu.ax",
      "tracker.theoks.net",
      "tracker.corpscorp.online",
      "tracker.bittor.pw",
      "tracker-udp.gbitt.info",
      "tracker.dler.org",
      "tracker.tryhackx.org",
      "tracker.torrent.eu.org",
      "open.tracker.cl",
      "tracker.ducks.party",
      "tracker.nyaa.vc",
      "tracker.t-rb.org"
    )
  )

  val processSets = Map(
    "ruexe"        -> Set(
      "MAX.exe",
      "MAX-service.exe",
      "browser.exe",     // Яндекс браузер
      "YandexDisk2.exe",
      "yabro_alice.exe", // Алиса
      "DiskO.exe",       // Cloud Mail Ru
      "avp.exe",         // Kaspersky
      "avpui.exe",
      "dwservice.exe",   // Dr.Web
      "spideragent.exe", // Dr.Web
      "1cv8.exe",        // 1C
      "1cv8c.exe",
      "1cv8s.exe"
    ),
    "torrents_exe" -> Set(
      "BitTorrent.exe",
      "btweb.exe",
      "uTorrent.exe",
      "utweb.exe",
      "qbittorrent.exe",
      "transmission-qt.exe",
      "deluge.exe",
      "deluged.exe",
      "tixati.exe"
    ),
    "torrents"     -> Set(
      "btserver", // bittorrent
      "utserver", // utorrent
      "qbittorrent",
      "qbittorrent-nox",
      "transmission-gtk",
      "transmission-qt",
      "transmission-daemon",
      "deluge",
      "deluged",
      "deluge-gtk",
      "deluge-web",
      "ktorrent",
      "tixati"
    )
  )
end Routing
