package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class StockJsonTest {
    @Test
    fun `parses daily trading json`() {
        // Given：API 回傳的 JSON 長這樣
        val json = """
              [
                {
                  "Date": "1151212",
                  "Code": "2330",
                  "Name": "台積電",
                  "TradeVolume": "75500000",
                  "TradeValue": "80230835936",
                  "OpeningPrice": "1055.00",
                  "HighestPrice": "1065.00",
                  "LowestPrice": "1050.00",
                  "ClosingPrice": "1060.00",
                  "Change": "5.0000",
                  "Transaction": "100000"
                }
              ]
          """.trimIndent()

        // When：把 JSON 字串解析成 DTO
        val result = Json.decodeFromString<List<StockDayDto>>(json)

        // Then：解析出來的跟 dayDto() 一模一樣
        assertEquals(listOf(dayDto()), result)
    }

    @Test
    fun `unknown fields are ignored`() {
        val json = """
          [
            {
              "Date": "1151212",
              "Code": "2330",
              "Name": "台積電",
              "TradeVolume": "75500000",
              "TradeValue": "80230835936",
              "OpeningPrice": "1055.00",
              "HighestPrice": "1065.00",
              "LowestPrice": "1050.00",
              "ClosingPrice": "1060.00",
              "Change": "5.0000",
              "Transaction": "100000",
              "Extra": "x"
            }
          ]
      """.trimIndent()
        val result = stockJson.decodeFromString<List<StockDayDto>>(json)

        assertEquals(listOf(dayDto()), result)
    }
}