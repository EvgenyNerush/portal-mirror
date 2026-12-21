package portal

object Warp:
    case class Config(
      privateKey: String,
      server: String, // адрес сервера WARP
      port: Int,
      ip: String, // IPv4-адрес, используемый локальной машиной в сети Wireguard
      publicKey: String,
    )
end Warp
