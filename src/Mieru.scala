package portal

import java.util.Base64
import scala.collection.mutable.ListBuffer
import Routing.{clientRules, clientProcessDirect, clientLastRule, serverRules}

object Mieru:

  case class Mieru(
      address: String,
      portRange: String
  )

  case class User(
      name: String,
      password: String
  )

  enum Protocol:
    case TCP, UDP

  enum Multiplexing:
    case MULTIPLEXING_OFF, MULTIPLEXING_LOW, MULTIPLEXING_MIDDLE, MULTIPLEXING_HIGH

  enum HandshakeMode:
    case HANDSHAKE_STANDARD, HANDSHAKE_NO_WAIT

  enum LowEntropyMode:
    case LOW_ENTROPY_MODE_OFF, LOW_ENTROPY_MODE_32, LOW_ENTROPY_MODE_40, LOW_ENTROPY_MODE_48, LOW_ENTROPY_MODE_56

  enum LowEntropyMaskRotation:
    case LOW_ENTROPY_MASK_NO_ROTATION,
    LOW_ENTROPY_MASK_ROTATE_RIGHT_1, LOW_ENTROPY_MASK_ROTATE_RIGHT_2, LOW_ENTROPY_MASK_ROTATE_RIGHT_3, LOW_ENTROPY_MASK_ROTATE_RIGHT_4, LOW_ENTROPY_MASK_ROTATE_RIGHT_5, LOW_ENTROPY_MASK_ROTATE_RIGHT_6, LOW_ENTROPY_MASK_ROTATE_RIGHT_7, LOW_ENTROPY_MASK_ROTATE_RIGHT_8, LOW_ENTROPY_MASK_ROTATE_RIGHT_9, LOW_ENTROPY_MASK_ROTATE_RIGHT_10, LOW_ENTROPY_MASK_ROTATE_RIGHT_11, LOW_ENTROPY_MASK_ROTATE_RIGHT_12, LOW_ENTROPY_MASK_ROTATE_RIGHT_13, LOW_ENTROPY_MASK_ROTATE_RIGHT_14, LOW_ENTROPY_MASK_ROTATE_RIGHT_15,
    LOW_ENTROPY_MASK_ROTATE_LEFT_1, LOW_ENTROPY_MASK_ROTATE_LEFT_2, LOW_ENTROPY_MASK_ROTATE_LEFT_3, LOW_ENTROPY_MASK_ROTATE_LEFT_4, LOW_ENTROPY_MASK_ROTATE_LEFT_5, LOW_ENTROPY_MASK_ROTATE_LEFT_6, LOW_ENTROPY_MASK_ROTATE_LEFT_7, LOW_ENTROPY_MASK_ROTATE_LEFT_8, LOW_ENTROPY_MASK_ROTATE_LEFT_9, LOW_ENTROPY_MASK_ROTATE_LEFT_10, LOW_ENTROPY_MASK_ROTATE_LEFT_11, LOW_ENTROPY_MASK_ROTATE_LEFT_12, LOW_ENTROPY_MASK_ROTATE_LEFT_13, LOW_ENTROPY_MASK_ROTATE_LEFT_14, LOW_ENTROPY_MASK_ROTATE_LEFT_15

  object Misc:
      val ipv6 = true
      // https://wiki.metacubex.one/en/config/proxies/mieru/
      val protocol = Protocol.UDP
      val mtu: Int = 1400
      val multiplexing = Multiplexing.MULTIPLEXING_MIDDLE
      val handshakeMode = HandshakeMode.HANDSHAKE_STANDARD
      // https://github.com/enfein/mieru/blob/main/docs/traffic-pattern.md
      val lowEntropyMode = LowEntropyMode.LOW_ENTROPY_MODE_56
      val lowEntropyMaskRotation = LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_11

  enum MihomoRule:
    case REJECT, DIRECT, PORTAL, WARP

  // https://github.com/enfein/mieru/blob/main/pkg/appctl/proto/base.proto
  object Protobuf {
    def modeCode(mode: LowEntropyMode): Long = mode match {
      case LowEntropyMode.LOW_ENTROPY_MODE_OFF => 0
      case LowEntropyMode.LOW_ENTROPY_MODE_32 => 1
      case LowEntropyMode.LOW_ENTROPY_MODE_40 => 2
      case LowEntropyMode.LOW_ENTROPY_MODE_48 => 3
      case LowEntropyMode.LOW_ENTROPY_MODE_56 => 4
    }

    def rotationCode(rotation: LowEntropyMaskRotation): Long = rotation match {
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_NO_ROTATION => 0
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_1 => 1
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_2 => 2
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_3 => 3
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_4 => 4
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_5 => 5
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_6 => 6
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_7 => 7
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_8 => 8
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_9 => 9
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_10 => 10
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_11 => 11
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_12 => 12
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_13 => 13
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_14 => 14
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_RIGHT_15 => 15
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_1 => 16
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_2 => 32
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_3 => 48
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_4 => 64
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_5 => 80
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_6 => 96
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_7 => 112
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_8 => 128
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_9 => 144
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_10 => 160
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_11 => 176
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_12 => 192
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_13 => 208
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_14 => 224
      case LowEntropyMaskRotation.LOW_ENTROPY_MASK_ROTATE_LEFT_15 => 240
    }

    // Encode a number the way protobuf does for any-length ints (varints): 7 bits per byte,
    // least significant first, high bit set on all but the last byte.
    def encodeNum(value: Long): Seq[Byte] =
      var v = value
      val out = ListBuffer[Byte]()
      while (v != 0 && (v & ~0x7FL) != 0) do
        out += ((v & 0x7FL) | 0x80L).toByte
        v = v >>> 7
      out += v.toByte
      out.toList

    // A field holding a plain number, e.g. "mode = 4".
    def numField(fieldNumber: Int, value: Long): Seq[Byte] =
      encodeNum((fieldNumber.toLong << 3) | 0) ++ encodeNum(value)

    // A field holding a nested message, e.g. "lowEntropy = <bytes>".
    def messageField(fieldNumber: Int, payload: Seq[Byte]): Seq[Byte] =
      encodeNum((fieldNumber.toLong << 3) | 2) ++ encodeNum(payload.length) ++ payload

    // https://github.com/enfein/mieru/blob/main/docs/traffic-pattern.md
    val trafficPatternString =
      val lowEntropy =
        numField(1, modeCode(Misc.lowEntropyMode)) ++
        numField(2, rotationCode(Misc.lowEntropyMaskRotation))
      val trafficPattern = messageField(6, lowEntropy)
      Base64.getEncoder.encodeToString(trafficPattern.toArray)

  }


  case class Config(
      remarks: String,
      mieru: Mieru,
      users: List[User]
  ) {

    def domainRuleString(domains: Set[String], rule: MihomoRule): String =
      if domains.contains("all") then
        s"  - MATCH,${rule}"
      else
        domains
          .map { domain => s"  - DOMAIN-SUFFIX,${domain},${rule}" }
          .mkString("\n")

    val clientRuleString: String =
      clientRules.flatMap { rule =>
        List(domainRuleString(rule.proxy, MihomoRule.PORTAL),
          domainRuleString(rule.direct, MihomoRule.DIRECT),
          domainRuleString(rule.block, MihomoRule.REJECT))
      }.filter(_.nonEmpty).mkString("\n")

    val clientProcessRuleString: String =
      clientProcessDirect
        .map { process => s"  - PROCESS-NAME,${process},${MihomoRule.DIRECT}" }
        .filter(_.nonEmpty)
        .mkString("\n")

    val clientLastRuleString: String =
      List(domainRuleString(clientLastRule.proxy, MihomoRule.PORTAL),
          domainRuleString(clientLastRule.direct, MihomoRule.DIRECT),
          domainRuleString(clientLastRule.block, MihomoRule.REJECT))
        .filter(_.nonEmpty).mkString("\n")

    val serverRuleString: String =
      serverRules.flatMap { rule =>
        List(domainRuleString(rule.proxy, MihomoRule.WARP),
          domainRuleString(rule.direct, MihomoRule.DIRECT),
          domainRuleString(rule.block, MihomoRule.REJECT))
      }.filter(_.nonEmpty).mkString("\n")


    def toYamlClient(name: String): String =
      val clientString = users.filter(_.name == name).map { user =>
          s"""|    username: ${user.name}
              |    password: ${user.password}""".stripMargin
      }.mkString("\n")
      s"""allow-lan: false
      |mode: rule
      |log-level: warning
      |ipv6: ${Misc.ipv6}
      |
      |dns:
      |  enable: true
      |  respect-rules: true
      |  ipv6: ${Misc.ipv6}
      |  default-nameserver:
      |    - 208.67.222.222
      |    - 8.8.8.8
      |    - 77.88.8.1
      |  enhanced-mode: fake-ip
      |  fake-ip-range: 198.18.0.1/16
      |  nameserver:
      |    - https://dns.quad9.net/dns-query
      |    - https://cloudflare-dns.com/dns-query
      |    - https://doh.opendns.com/dns-query
      |  proxy-server-nameserver:
      |    - https://dns.quad9.net/dns-query
      |    - https://cloudflare-dns.com/dns-query
      |    - https://doh.opendns.com/dns-query
      |
      |tun:
      |  enable: true
      |  stack: mips
      |  auto-route: true
      |  auto-redirect: true
      |  dns-mode: hijack
      |  dns-hijack:
      |    - any:53
      |    - tcp://any:53
      |  strict-route: true
      |
      |sniffer:
      |  enable: true
      |  override-destination: false
      |  sniff:
      |      HTTP:
      |        ports: [80, 8080-8880]
      |      TLS:
      |        ports: [443, 8443]
      |      QUIC:
      |        ports: [443, 8443]
      |
      |listeners:
      |  - name: local-socks
      |    type: socks
      |    port: 10808
      |    listen: 127.0.0.1
      |    udp: true
      |    users:
      |      - username: lol
      |        password: lol
      |
      |proxies:
      |  - name: ${MihomoRule.PORTAL}
      |    type: mieru
      |    server: ${mieru.address}
      |    port-range: ${mieru.portRange}
      |    transport: ${Misc.protocol}
      |    udp: true
${clientString}
      |    multiplexing: ${Misc.multiplexing}
      |    handshake-mode: ${Misc.handshakeMode}
      |    traffic-pattern: "${Protobuf.trafficPatternString}"
      |
      |rules:
${List(clientRuleString, clientProcessRuleString, clientLastRuleString).mkString("\n")}
      |""".stripMargin


    def toYamlServer(): String =
        val clients = users.map { user =>
            s"""|      ${user.name}: ${user.password}""".stripMargin
        }.mkString("\n")
        s"""allow-lan: false
        |mode: rule
        |log-level: warning
        |ipv6: ${Misc.ipv6}
        |
        |dns:
        |  enable: true
        |  ipv6: ${Misc.ipv6}
        |  default-nameserver:
        |    - 9.9.9.9
        |    - 1.1.1.1
        |  nameserver:
        |    - https://dns.quad9.net/dns-query
        |    - https://cloudflare-dns.com/dns-query
        |
        |listeners:
        |  - name: mieru-in
        |    type: mieru
        |    listen: 0.0.0.0
        |    port: ${mieru.portRange}
        |    transport: ${Misc.protocol}
        |    users:
${clients}
        |    traffic-pattern: "${Protobuf.trafficPatternString}"
        |
        |rules:
${serverRuleString}
        |""".stripMargin

  }
