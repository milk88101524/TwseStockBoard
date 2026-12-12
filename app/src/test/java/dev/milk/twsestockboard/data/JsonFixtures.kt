package dev.milk.twsestockboard.data

val DAILY_TRADING_JSON = """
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
val MONTHLY_AVERAGE_JSON = """
      [
        {
          "Date": "1151212",
          "Code": "2330",
          "Name": "台積電",
          "ClosingPrice": "1060.00",
          "MonthlyAveragePrice": "1040.50"
        }
      ]
  """.trimIndent()

val VALUATIONS_JSON = """
    [
    {
      "Date": "1151212",
      "Code": "2330",
      "Name": "台積電",
      "PEratio": "25.30",
      "DividendYield": "1.70",
      "PBratio": "7.20"
    }
  ]
""".trimIndent()