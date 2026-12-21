package portal

import Routing.*

object Custom:

    given rules: Rules = Rules(
       blockOnDns = extract(domainSets, "torrent_announce"),
       clientProcessDirect = extract(processSets, "ruexe", "torrents_exe", "torrents"),
       clientRules = List(
         Rule( proxy = extract(domainSets, "observatory", "dns", "cloudflare", "media"),
           direct = extract(domainSets, "whatismyip", "ru"),
           block = extract(domainSets, "torrent_announce"),
         ),
         Rule(
           proxy = Set("all"), // для направления всего остального трафика на прокси
           direct = Set(),
           block = Set(),
         )
       ),
       serverRules = List(
         Rule( proxy = extract(domainSets, "cloudflare"),
           direct = extract(domainSets, "observatory", "dns", "media"),
           block = extract(domainSets, "whatismyip", "ru"),
         ),
         Rule( proxy = Set(),
           direct = Set("all"),
           block = Set(),
         )
       )
    )

    given xhttpMisc: Xhttp.Misc = Xhttp.Misc(
        flow = "xtls-rprx-vision-udp443",
        alpn = List("h3", "h2"),
        fingerprint = "chrome",
        xPaddingBytes = "200-800",
        // maxConcurrency конфликтует с maxConnections; нужно выбрать только одно, другое выставив в "0"
        maxConcurrency = "0",
        maxConnections = "1-2",
    )

    given mieruMisc: Mieru.Misc = Mieru.Misc(
      ipv6 = true,
      protocol = Mieru.Protocol.UDP,
      multiplexing = Mieru.Multiplexing.MULTIPLEXING_MIDDLE,
      handshakeMode = Mieru.HandshakeMode.HANDSHAKE_STANDARD,
      lowEntropyMode = Mieru.LowEntropyMode.LOW_ENTROPY_MODE_56,
      lowEntropyMaskRotation = Mieru.LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_11,
    )
end Custom
