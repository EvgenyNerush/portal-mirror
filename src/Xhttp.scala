package portal

object Xhttp:

  case class Xhttp(
      address: String,
      port: Int,
      downloadAddress: String,
      downloadPort: Int,
      sni: String,
      path: String
  )

  case class Vless(
      decryption: String,
      encryption: String
  )

  case class User(
      id: String
  )

  case class Misc(
      flow: String,
      alpn: List[String],
      fingerprint: String,
      xPaddingBytes: String,
      // maxConcurrency конфликтует с maxConnections; нужно выбрать только одно, другое выставив в "0"
      maxConcurrency: String,
      maxConnections: String
  )

  case class Config(
      remarks: String,
      xhttp: Xhttp,
      vless: Vless,
      rproxyUsers: List[User] = Nil,
      users: List[User]
  ) {

    def outboundString(id: String, misc: Misc): String =
      (s"""|    {
    |      "tag": "to_server",
    |      "protocol": "vless",
    |      "settings": {
    |        "vnext": [
    |          {
    |            "address": "${xhttp.address}",
    |            "port": ${xhttp.port},
    |            "users": [
    |              {
    |                "id": "${id}",
    |                "email": "${id.take(5)}",
    |                "encryption": "${vless.encryption}",
    |                "flow": "${misc.flow}"
    |              }
    |            ]
    |          }
    |        ]
    |      },
    |      "streamSettings": {
    |        "network": "xhttp",
    |        "security": "tls",
    |        "tlsSettings": {
    |          "serverName": "${xhttp.sni}",
    |          "alpn": [ ${misc.alpn.map(x => s"\"${x}\"").mkString(", ")} ],
    |          "fingerprint": "${misc.fingerprint}"
    |        },
    |        "xhttpSettings": {
    |          "path": "${xhttp.path}",
    |          "mode": "auto",
    |          "extra": {
    |            "xPaddingBytes": "${misc.xPaddingBytes}",
    |            "noGRPCHeader": true,
    |            "xmux": {
    |              ${
          if (misc.maxConnections == "0") then s"\"maxConcurrency\": \"${misc.maxConcurrency}\""
          else s"\"maxConnections\": \"${misc.maxConnections}\""
        }
    |            }""" ++
        (if xhttp.downloadAddress.isEmpty then ""
         else
           s""",
    |            "downloadSettings": {
    |              "address": "${xhttp.downloadAddress}",
    |              "port": ${xhttp.downloadPort},
    |              "network": "xhttp",
    |              "security": "tls",
    |              "tlsSettings": {
    |                "serverName": "${xhttp.sni}",
    |                "alpn": [ ${misc.alpn.map(x => s"\"${x}\"").mkString(", ")} ],
    |                "fingerprint": "${misc.fingerprint}"
    |              },
    |              "xhttpSettings": {
    |                "path": "${xhttp.path}",
    |                "mode": "auto",
    |                "extra": {
    |                  "xPaddingBytes": "${misc.xPaddingBytes}",
    |                  "noGRPCHeader": true,
    |                  "xmux": {
    |                    ${
               if (misc.maxConnections == "0") then
                 s"\"maxConcurrency\": \"${misc.maxConcurrency}\""
               else s"\"maxConnections\": \"${misc.maxConnections}\""
             }
    |                  }
    |                }
    |              }
    |            }""") ++
        s"""
    |          }
    |        }
    |      }
    |    }""").stripMargin

    def rproxyOutboundString(id: String, misc: Misc): String =
      (s"""|    {
    |      "tag": "to_server",
    |      "protocol": "vless",
    |      "settings": {
    |        "address": "${xhttp.address}",
    |        "port": ${xhttp.port},
    |        "id": "${id}",
    |        "email": "${id.take(5)}",
    |        "encryption": "${vless.encryption}",
    |        "flow": "${misc.flow}",
    |        "reverse": {
    |          "tag": "r-inbound",
    |          "sniffing" : {
    |            "enabled": true,
    |            "destOverride": [
    |              "http",
    |              "tls"
    |            ],
    |            "routeOnly": true
    |          }
    |        }
    |      },
    |      "streamSettings": {
    |        "network": "xhttp",
    |        "security": "tls",
    |        "tlsSettings": {
    |          "serverName": "${xhttp.sni}",
    |          "alpn": [ ${misc.alpn.map(x => s"\"${x}\"").mkString(", ")} ],
    |          "fingerprint": "${misc.fingerprint}"
    |        },
    |        "xhttpSettings": {
    |          "path": "${xhttp.path}",
    |          "mode": "auto",
    |          "extra": {
    |            "xPaddingBytes": "${misc.xPaddingBytes}",
    |            "noGRPCHeader": true,
    |            "xmux": {
    |              ${
          if (misc.maxConnections == "0") then s"\"maxConcurrency\": \"${misc.maxConcurrency}\""
          else s"\"maxConnections\": \"${misc.maxConnections}\""
        }
    |            }""" ++
        (if xhttp.downloadAddress.isEmpty then ""
         else
           s""",
    |            "downloadSettings": {
    |              "address": "${xhttp.downloadAddress}",
    |              "port": ${xhttp.downloadPort},
    |              "network": "xhttp",
    |              "security": "tls",
    |              "tlsSettings": {
    |                "serverName": "${xhttp.sni}",
    |                "alpn": [ ${misc.alpn.map(x => s"\"${x}\"").mkString(", ")} ],
    |                "fingerprint": "${misc.fingerprint}"
    |              },
    |              "xhttpSettings": {
    |                "path": "${xhttp.path}",
    |                "mode": "auto",
    |                "extra": {
    |                  "xPaddingBytes": "${misc.xPaddingBytes}",
    |                  "noGRPCHeader": true,
    |                  "xmux": {
    |                    ${
               if (misc.maxConnections == "0") then
                 s"\"maxConcurrency\": \"${misc.maxConcurrency}\""
               else s"\"maxConnections\": \"${misc.maxConnections}\""
             }
    |                  }
    |                }
    |              }
    |            }""") ++
        s"""
    |          }
    |        }
    |      }
    |    }""").stripMargin

    def domainString(domains: Set[String]): String = {
      if domains.isEmpty then "\"foo.example\"" // правила не должны быть пустыми
      else
        domains
          .map(a => s"\"domain:${a}\"")
          .mkString(", ")
    }

    def domainRuleString(domains: Set[String], outboundTag: String): String =
      if domains.contains("all") then s"""|      {
      |        "type": "field",
      |        "network": "tcp,udp",
      |        "outboundTag": "${outboundTag}"
      |      }""".stripMargin
      else s"""|      {
      |        "type": "field",
      |        "domain": [
      |          ${domainString(domains)}
      |        ],
      |        "network": "tcp,udp",
      |        "outboundTag": "${outboundTag}"
      |      }""".stripMargin

    def clientRulesString(fullRules: Routing.Rules): String =
      fullRules.clientRules
        .map { rule =>
          s"""
${domainRuleString(rule.proxy, "to_server")},
${domainRuleString(rule.direct, "direct")},
${domainRuleString(rule.block, "block")}
          |""".stripMargin
        }
        .mkString(",\n")

    def serverRulesString(fullRules: Routing.Rules, misc: Misc): String =
      fullRules.serverRules
        .map { rule =>
          s"""
${domainRuleString(rule.direct, if rproxyUsers.isEmpty then "direct" else "r-outbound")},
${domainRuleString(rule.block, "block")}
          |""".stripMargin
        }
        .mkString(",\n")

    def toJsonClient(id: String)(using rules: Routing.Rules, misc: Misc): String =
      s"""|{
    |  "remarks": "${remarks}",
    |  "log": {
    |    "access": "none",
    |    "error": "",
    |    "loglevel": "warning",
    |    "dnsLog": false
    |  },
    |  "dns": {
    |    "servers": [
    |      "https://cloudflare-dns.com/dns-query",
    |      "https://dns.quad9.net/dns-query",
    |      "https+local://dns.google/dns-query",
    |      "https+local://doh.opendns.com/dns-query"
    |    ],
    |    "queryStrategy": "UseIPv4",
    |    "disableCache": false
    |  },
    |  "inbounds": [
    |    {
    |      "tag": "local_socks",
    |      "port": 10808,
    |      "listen": "127.0.0.1",
    |      "protocol": "socks",
    |      "sniffing": {
    |        "enabled": true,
    |        "destOverride": [
    |          "http",
    |          "tls"
    |        ],
    |        "routeOnly": true
    |      },
    |      "settings": {
    |        "auth": "noauth",
    |        "udp": true
    |      }
    |    }
    |  ],
    |  "outbounds": [
${outboundString(id, misc)},
    |    {
    |      "tag": "direct",
    |      "protocol": "freedom"
    |    },
    |    {
    |      "tag": "block",
    |      "protocol": "blackhole"
    |    }
    |  ],
    |  "routing": {
    |    "domainStrategy": "AsIs",
    |    "rules": [
    |      {
    |        "type": "field",
    |        "ip": [ "geoip:private" ],
    |        "network": "tcp,udp",
    |        "outboundTag": "block"
    |      },
${clientRulesString(rules)}
    |    ]
    |  }
    |}
  """.stripMargin

    def toJsonServer()(using rules: Routing.Rules, misc: Misc): String =
      val rproxyClients = rproxyUsers
        .map { user =>
          s"""|          {
              |            "email": "${user.id.take(5)}",
              |            "id": "${user.id}",
              |            "flow": "${
               if (misc.flow == "xtls-rprx-vision-udp443") then "xtls-rprx-vision" else misc.flow
             }",
              |            "reverse": {
              |              "tag": "r-outbound"
              |            }
              |          }""".stripMargin
        }
        .mkString(",\n")
      val clients       = users
        .map { user =>
          s"""|          {
              |            "email": "${user.id.take(5)}",
              |            "id": "${user.id}",
              |            "flow": "${
               if (misc.flow == "xtls-rprx-vision-udp443") then "xtls-rprx-vision" else misc.flow
             }"
              |          }""".stripMargin
        }
        .mkString(",\n")
      s"""
    |{
    |  "remarks": "${remarks}",
    |  "log": {
    |    "access": "none",
    |    "error": "",
    |    "loglevel": "warning",
    |    "dnsLog": false
    |  },
    |  "dns": {
    |    "servers": [
    |      "https://cloudflare-dns.com/dns-query",
    |      "https://dns.quad9.net/dns-query",
    |      "https+local://dns.google/dns-query",
    |      "https+local://doh.opendns.com/dns-query"
    |    ],
    |    "queryStrategy": "UseIPv4",
    |    "disableCache": false
    |  },
    |  "inbounds": [
    |    {
    |      "tag": "from_clients",
    |      "listen": "127.0.0.1",
    |      "port": 9443,
    |      "protocol": "vless",
    |      "settings": {
    |        "clients": [
${if rproxyUsers.isEmpty then clients else rproxyClients ++ ",\n" ++ clients}
    |        ],
    |        "decryption": "${vless.decryption}"
    |      },
    |      "streamSettings": {
    |        "network": "xhttp",
    |        "security": "none",
    |        "xhttpSettings": {
    |          "path": "${xhttp.path}",
    |          "mode": "auto",
    |          "extra": {
    |            "xPaddingBytes": "${misc.xPaddingBytes}"
    |          }
    |        },
    |        "sockopt": {
    |          "tcpFastOpen": true
    |        }
    |      },
    |      "sniffing": {
    |        "enabled": true,
    |        "destOverride": [
    |          "http",
    |          "tls"
    |        ],
    |        "routeOnly": true
    |      }
    |    }
    |  ],
    |  "outbounds": [
    |    {
    |      "tag": "direct",
    |      "protocol": "freedom"
    |    },
    |    {
    |      "tag": "block",
    |      "protocol": "blackhole"
    |    }
    |  ],
    |  "routing": {
    |    "domainStrategy": "AsIs",
    |    "rules": [
    |      {
    |        "type": "field",
    |        "ip": [
    |          "geoip:private"
    |        ],
    |        "outboundTag": "block"
    |      },
    |      {
    |        "type": "field",
    |        "protocol": [
    |          "bittorrent"
    |        ],
    |        "outboundTag": "block"
    |      },
${serverRulesString(rules, misc)}
    |    ]
    |  }
    |}
  """.stripMargin

    def toJsonRproxy(id: String)(using misc: Misc): String =
      s"""|{
    |  "remarks": "${remarks}",
    |  "log": {
    |    "access": "none",
    |    "error": "",
    |    "loglevel": "warning",
    |    "dnsLog": false
    |  },
    |  "dns": {
    |    "servers": [
    |      "https+local://cloudflare-dns.com/dns-query",
    |      "https+local://dns.quad9.net/dns-query",
    |      "https+local://dns.google/dns-query",
    |      "https+local://doh.opendns.com/dns-query"
    |    ],
    |    "queryStrategy": "UseIPv4",
    |    "disableCache": false
    |  },
    |  "inbounds": [ ],
    |  "outbounds": [
    |    {
    |      "tag": "direct",
    |      "protocol": "freedom"
    |    },
    |    {
    |      "tag": "block",
    |      "protocol": "blackhole"
    |    },
${rproxyOutboundString(id, misc)}
    |  ],
    |  "routing": {
    |    "domainStrategy": "AsIs",
    |    "rules": [
    |      {
    |        "type": "field",
    |        "network": "tcp,udp",
    |        "outboundTag": "direct"
    |      }
    |    ]
    |  }
    |}
  """.stripMargin
  }
end Xhttp
