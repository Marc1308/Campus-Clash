package campusclash.data.impl

import campusclash.data.WorldDataPort
import campusclash.model.*
import scala.util.{Try, Failure, Using}
import scala.io.Source
import scala.xml.XML

object WorldDataXmlLoader extends WorldDataPort:

  def load(): Try[WorldData] =
    loadResource("/data/buildings.xml")

  private[data] def loadResource(resourcePath: String): Try[WorldData] =
    Option(getClass.getResourceAsStream(resourcePath)) match
      case None =>
        Failure(
          new IllegalArgumentException(
            s"Resource $resourcePath not found"
          )
        )

      case Some(inputStream) =>
        Using(Source.fromInputStream(inputStream)) { source =>
          source.mkString
        }.flatMap(parse)

  def parse(data: String): Try[WorldData] =
    Try {
      val root = XML.loadString(data)

      val buildings = (root \ "buildings" \ "building").map { building =>
        Building(
          id = (building \ "@id").text,
          name = (building \ "name").text,
          description = (building \ "description").text,
          entryRoomId = (building \ "entryRoomId").text,
          rooms = (building \ "rooms" \ "room").map { room =>
            Room(
              id = (room \ "@id").text,
              name = (room \ "name").text,
              description = (room \ "description").text,
              quests = (room \ "quests" \ "quest").map { quest =>
                Quest(
                  id = (quest \ "@id").text,
                  title = (quest \ "title").text,
                  description = (quest \ "description").text,
                  condition = parseCondition(
                    (quest \ "condition").head
                  )
                )
              }
            )
          }
        )
      }

      WorldData(buildings)
    }

  private def parseCondition(node: scala.xml.Node): QuestCondition =
    (node \ "@type").text match

      case "enterRoom" =>
        QuestCondition.EnterRoom((node \ "@roomId").text)

      case "playerLevelAtLeast" =>
        QuestCondition.PlayerLevelAtLeast(
          (node \ "@level").text.toInt
        )

      case "enemyDefeated" =>
        QuestCondition.EnemyDefeated((node \ "@enemyId").text)

      case "itemCollected" =>
        QuestCondition.ItemCollected(
          (node \ "@itemId").text,
          (node \ "@amount").text.toInt
        )

      case "questCompleted" =>
        QuestCondition.QuestCompleted((node \ "@questId").text)

      case conditionType =>
        throw new IllegalArgumentException(
          s"Unknown quest condition type: $conditionType"
        )