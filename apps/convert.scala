//> using scala 3.lts
//> using dep "com.indoorvivants::toml:0.3.0"
//> using file "../src/Custom.scala"
//> using file "../src/Mieru.scala"
//> using file "../src/Routing.scala"
//> using file "../src/Warp.scala"
//> using file "../src/Xhttp.scala"

import scala.util.{Try, Success, Failure}
import scala.io.Source
import java.io.FileWriter
import toml.Toml.parseAs
import toml.derivation.auto._
import portal.{Xhttp, Mieru}
import portal.Custom.given

def readFile(filename: String): Try[String] =
  Try(Source.fromFile(filename).getLines().mkString("\n"))

def writeFile(filename: String, content: String): Try[Unit] =
  Try {
      val writer = new FileWriter(filename)
      try {
        writer.write(content)
      } finally {
        writer.close()
      }
  }

@main def run(args: String*): Unit = {
  if ((args.contains("--client") || args.contains("--server") || args.contains("--user"))
    && args.length == 3 + (if (args.contains("--user")) then 1 else 0)) then {
    val isClient = args.contains("--client") || args.contains("--user")
    val filenameFrom       = args(args.length - 2)
    val filenameTo       = args(args.length - 1)

    readFile(filenameFrom) match {
      case Failure(e) =>
        println(s"Не могу прочитать $filenameFrom: ${e.getMessage}")

      case Success(content) =>
        if (parseAs[Xhttp.Config](content).isRight) then
          parseAs[Xhttp.Config](content) match {
            case Left(e) =>
              println(s"Ошибка, прочитать TOML XHTTP конфиг не получилось: ${e}")
              sys.exit(1)

            case Right(config) =>
              val rproxyIds = config.rproxyUsers.map(_.id)
              val ids = config.users.map(_.id)
              if (ids.isEmpty) then
                println("Ошибка: пользователи в конфиге не заданы.")
                sys.exit(1)
              else
                if (isClient) then
                  if (args.contains("--user")) then
                    val id_starting_symbols = args(args.indexWhere(_ == "--user") + 1).toLowerCase()
                    val rproxyIdsFiltered = rproxyIds.filter(_.toLowerCase().startsWith(id_starting_symbols))
                    val idsFiltered = ids.filter(_.toLowerCase().startsWith(id_starting_symbols))
                    if (rproxyIdsFiltered ++ idsFiltered).isEmpty then
                      println(s"Ошибка: не найден пользаватель с идентификатором, начинающимся на ${id_starting_symbols}")
                      sys.exit(1)
                    else if (rproxyIdsFiltered.isEmpty)
                      val id = idsFiltered.head
                      writeFile(filenameTo, config.toJsonClient(id)) match
                        case Success(_) => println("Ok, JSON конфигурация записана.")
                        case Failure(e) =>
                          println(s"Ошибка записи файла: ${e}")
                          sys.exit(1)
                    else
                      val id = rproxyIdsFiltered.head
                      writeFile(filenameTo, config.toJsonRproxy(id)) match
                        case Success(_) => println("Ok, JSON конфигурация записана.")
                        case Failure(e) =>
                          println(s"Ошибка записи файла: ${e}")
                          sys.exit(1)
                  else
                    val id = ids.head
                    writeFile(filenameTo, config.toJsonClient(id)) match
                      case Success(_) => println("Ok, JSON конфигурация записана.")
                      case Failure(e) =>
                        println(s"Ошибка записи файла: ${e}")
                        sys.exit(1)
                else
                  writeFile(filenameTo, config.toJsonServer()) match
                    case Success(_) => println("Ok, JSON конфигурация записана.")
                    case Failure(e) =>
                      println(s"Ошибка записи файла: ${e}")
                      sys.exit(1)

          }
        else if (parseAs[Mieru.Config](content).isRight) then
            parseAs[Mieru.Config](content) match {
              case Left(e) =>
                println(s"Ошибка, прочитать TOML MIERU конфиг не получилось: ${e}")
                sys.exit(1)

              case Right(config) =>
                if (config.users.isEmpty) then
                  println("Ошибка: пользователи в конфиге не заданы.")
                  sys.exit(1)
                else
                  if (isClient) then
                    if (args.contains("--user")) then
                      val nameStartingSymbols = args(args.indexWhere(_ == "--user") + 1).toLowerCase()
                      val namesFiltered = config.users.map(_.name).filter(_.toLowerCase().startsWith(nameStartingSymbols))
                      if namesFiltered.isEmpty then
                        println(s"Ошибка: не найден пользаватель с именем, начинающимся на ${nameStartingSymbols}")
                        sys.exit(1)
                      else
                        val name = namesFiltered.head
                        writeFile(filenameTo, config.clientMihomoConfig(name)) match
                          case Success(_) => println("Ok, YAML конфигурация записана.")
                          case Failure(e) =>
                            println(s"Ошибка записи файла: ${e}")
                            sys.exit(1)
                    else
                      val name = config.users.map(_.name).head
                      writeFile(filenameTo, config.clientMihomoConfig(name)) match
                        case Success(_) => println("Ok, YAML конфигурация записана.")
                        case Failure(e) =>
                          println(s"Ошибка записи файла: ${e}")
                          sys.exit(1)
                  else
                    writeFile(filenameTo, config.serverMihomoConfig()) match
                      case Success(_) => println("Ok, YAML конфигурация записана.")
                      case Failure(e) =>
                        println(s"Ошибка записи файла: ${e}")
                        sys.exit(1)

            }
        else
          println(s"ERROR: ошибка при чтении TOML - неизвестный тип протокола!")
          sys.exit(1)
    }
  } else {
    println("""Примеры:
      |  scala-cli run ./apps/toml2json.scala -- --client portal-config.toml mihomo-config.yaml
      |  scala-cli run ./apps/toml2json.scala -- --server config.toml config.yaml
      |  scala-cli run ./apps/toml2json.scala -- --user e3fbb config.toml config.json
      |Протокол (xhttp, mieru) определяется автоматически.
      |Флаги:
      |  --client
      |  --server
      |  --user id_starting_symbols""".stripMargin)
  }
}
