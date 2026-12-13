# Test list

先寫好行為，再寫 code。一次挑一項：寫會失敗的測試 → 讓它通過 → 整理。過程中發現新的 case 就補在這裡，完成的打勾並附上 commit。

資料來源：臺灣證券交易所 OpenAPI（`https://openapi.twse.com.tw/v1`）
- `/exchangeReport/STOCK_DAY_ALL`：上市個股日成交資訊（列表的主體）
- `/exchangeReport/STOCK_DAY_AVG_ALL`：日收盤價及月平均價（併入月平均價）
- `/exchangeReport/BWIBBU_ALL`：本益比、殖利率、股價淨值比（點卡片的 alert）

實測資料的特性（2025-12-11 的資料）：所有欄位都是 String，缺值給 `""`；Change 漲為 `"4.0000"`（沒有 `+`）、跌為 `"-0.9300"`、平盤為 `"0.0000"`；代號有英數混合（`00400A`）；STOCK_DAY_ALL 有 3 檔在 AVG 找不到、314 檔在 BWIBBU 找不到；AVG 含權證，筆數遠多於 STOCK_DAY_ALL。

## 數值解析 — `PriceParserTest`

- [x] 1. 一般小數字串解析成數字 — `parses a decimal string` (`4f5014e`, `f7646bc`)
- [x] 2. 負數字串解析成負數 — `parses a negative decimal string`：原本的實作就通過，這個測試把行為固定下來 (`a55b7dd`)
- [x] 3. 空字串回傳 null，不是 0 — `empty string returns null` (`9c44be5`, `22d20cb`)
- [x] 4. 不是數字的字串回傳 null — `non numeric string returns null`：改用 `toBigDecimalOrNull()`，第 3 項的 `isEmpty()` 判斷一併拿掉 (`a70b9d4`, `99b4757`)
- [x] 5. 成交股數、成交金額這種大數字不會 overflow — `parses a large integer string without overflow`：用台積電成交金額 `80230835936`（超過 Int 上限）；原本的實作就通過，變異測試（先轉 Int）確認會失敗 (`198f8a5`)

## 顏色規則：收盤價 vs 月平均價 — `ClosingPriceColorTest`

- [x] 6. 收盤價高於月平均價是紅色 — `closing above monthly average is red` (`52ac211`, `5db934e`)
- [x] 7. 收盤價低於月平均價是綠色 — `closing below monthly average is green` (`e7c4b2c`, `0c5763f`)
- [x] 8. 兩者相等是預設色 — `closing equal to monthly average is default`：原本的實作就通過，變異測試（相等時改回傳 UP）確認會失敗 (`b159408`)
- [x] 8b. 數值相等但小數位數不同（`10.28` vs `10.2800`）也是預設色，確保比較用 compareTo 不是 equals — `closing equal with different scale is default`：原本的實作就通過，變異測試（先用 `==` 判斷相等）確認只有 8b 失敗 (`6c34d4b`)
- [x] 9. 收盤價為空是預設色 — `missing closing price is default` (`8b60765`, `89f6ddf`)
- [x] 10. 沒有月平均價是預設色 — `missing monthly average is default` (`515203a`, `1166d5a`)

## 顏色規則：漲跌價差 — `ChangeColorTest`

- [x] 11. 正值是紅色 — `positive change is red`：新增 `PriceTrend.ofChange`，跟 0 比 (`5ce6a25`, `ac43fc3`)
- [x] 12. 負值是綠色 — `negative change is green`：原本的實作就通過，變異測試（漏掉跌的分支）確認會失敗 (`01161d6`)
- [x] 13. `"0.0000"` 是預設色 — `zero change is default`：原本的實作就通過，變異測試（平盤當成漲）確認只有這項失敗 (`b679a5a`)
- [x] 14. 缺值（null）是預設色 — `missing change is default`：紅燈是編譯失敗（null 不能傳給 non-null 參數），參數改成 `BigDecimal?` 就通過，所以測試和實作合在同一個 commit (`d0fdef2`)

## 三份資料合併 — `StockMergeTest`

- [x] 15. 三份都有同一代號：合併成一筆，欄位正確 — `same code in all three sources merges into one stock`：AVG 和 BWIBBU 先用 `associateBy` 轉成 Map，再對 DAY_ALL 查表 (`734d2ca`, `6e90c1e`)
- [x] 16. AVG 沒有這個代號：照樣保留，月平均價為空 — `stock without monthly average is kept`：原本的實作就通過，兩個變異測試（缺值改成 0、沒有月平均就丟掉）都確認會失敗 (`b535c98`)
- [x] 17. BWIBBU 沒有這個代號：照樣保留，估值欄位為空 — `stock without valuation is kept`：原本的實作就通過，兩個變異測試（缺值改成 0、沒有估值就丟掉）都確認會失敗 (`226330c`)
- [x] 18. 只有 AVG 有的代號（權證）不會出現 — `code only in average source is dropped`：AVG 放 2330 和一檔權證；原本的實作就通過，變異測試（把 AVG 的代號也加進結果）確認只有這項失敗 (`ed3151f`)
- [x] 19. 合併後筆數等於 STOCK_DAY_ALL 的筆數 — `merged size equals daily trading size`：兩檔股票、AVG 順序與 DAY_ALL 相反，同時驗證筆數、順序，以及每一檔用代號拿到自己的月平均價；原本的實作就通過，變異測試（改用索引對應）確認只有這項失敗 (`87c4033`)

## 排序 — `StockSortTest`

- [x] 20. 依代號降序 — `sorts by code descending`：`sortedByDescending { it.code }`，代號用字串比較 (`3f21e4f`, `7442407`)
- [x] 21. 依代號升序 — `sorts by code ascending`：`when (order)` 分成降序與升序 (`009736e`, `7bcd844`)
- [x] 22. 英數混合代號的順序固定（規則見 decisions）— `alphanumeric codes sort in a stable order`：已由第 20、21 項涵蓋（測試資料包含 `00400A`，代號用字串比較），不另外寫測試
- [x] 23. 排序不改動原本的 list — `sorting does not mutate the original list`：原本的實作就通過，變異測試（轉成 MutableList 後直接 sortByDescending）確認只有這項失敗 (`e524e76`)

## Alert 顯示文字 — `ValuationTextTest`

- [x] 24. 數值照原本的小數位數顯示，不用科學記號 — `formats a value as plain text`：用 `toPlainString()`；測試值 `25.30` 分辨不出 `toString()`，但 API 的估值不會出現科學記號 (`2f9df9e`, `0f96d83`)
- [x] 25. 缺值（null）顯示 `-` — `missing value shows a dash` (`7286406`, `38c98f1`)
- [x] 26. 殖利率帶 `%` — `dividend yield has a percent sign`：新增 `formatPercent` (`a63079d`, `50f0cac`)
- [x] 26b. 殖利率缺值顯示 `-`，不是 `-%` — `missing percent value shows a dash`：紅燈是 `null%`（`?.` 只跳過 `toPlainString()`，`+ "%"` 照樣執行），改用 `?.let { } ?: "-"` (`5d685c3`, `0b2b4c1`)

## Repository — `StockRepositoryTest`（fake API）

- [x] 27. 三支 API 都成功：回傳合併好的清單 — `all three calls succeed returns merged stocks` (`accfd93`, `65d922d`)
- [x] 28. 其中一支丟出 `IOException`（含沒網路、timeout）：回傳 `Result.failure` — `one call fails returns failure` (`cd0264d`, `a8c0a47`)
- [x] 29. coroutine 被取消：`CancellationException` 往外丟，不變成 `Result.failure` — `cancellation is not turned into failure`（原本的「沒網路或 timeout」已由第 28 項涵蓋，因為它們都是 `IOException`）：實作本來就只 catch `IOException`，一寫就綠，變異測試（改成 `catch (e: Exception)`）確認會失敗 (`602844a`)
- [x] 30. 三支都回空陣列：回傳空清單 — `empty responses return an empty list`：一寫就綠，變異測試（合併結果是空的就丟 `IOException`）確認會失敗 (`62972c3`)

## JSON 解析 — `StockJsonTest`

- [x] 31. 範例 JSON 解析成 model，欄位對應正確 — `parses daily trading json`：加了 serialization plugin 後就通過，變異測試（`@SerialName("TradeVolume")` 改成小寫 v）確認會失敗 (`d5aac5e`)
- [x] 32. 多出沒定義的欄位不會 crash — `unknown fields are ignored`：測試用 `"Extra"` 欄位；App 共用的 `stockJson` 設定 `ignoreUnknownKeys = true` (`5ee027d`, `394fe4c`)

## ViewModel / Presenter — `StockListViewModelTest`

- [x] 33. 初始狀態是 Loading — `initial state is loading`：建好空殼就綠（初始值只能是 `Loading`），變異測試（`init` 裡改成別的狀態）確認會失敗 (`2cbd65a`)
- [x] 34. 載入成功：Success，且預設依代號降序 — `load success emits stocks sorted by code descending` (`be2fcc9`, `cde742e`)
- [x] 35. 載入失敗：Error — `load failure emits error` (`5a1a9cb`, `bb1c93b`)
- [x] 36. 重試：回到 Loading 再重抓 — `retry reloads` (`1f72c2d`, `18792de`)
- [x] 37. 切換排序：重新排序，不重抓 API — `changing sort reorders without reloading` (`b6899b3`, `9e326c7`)
- [x] 37b. 錯誤時先選排序再重試：載入結果照選的排序，`sortOrder` 也一致 — `retry keeps the selected sort order`：第 37 項綠燈時已一併修好，一寫就綠；兩個變異測試（`load()` 的排序、標籤改回寫死的 `DESCENDING`）都確認會失敗 (`60add04`)
- [x] 38. 點卡片：state 的 `selectedStock` 變成該檔，Fragment 據此跳 alert — `clicking a stock selects it for the valuation dialog` (`cbb022f`, `9dee974`)
- [x] 39. 關掉 alert：`ValuationDismissed` 事件把 `selectedStock` 清成 null，其餘 state 不變 — `dismissing the valuation clears it`（原本是「事件只消費一次」，改成放在 state，見 decisions） (`e358a36`, `6e51bdc`)
- [x] 40. 程序被回收後排序保留（SavedStateHandle）— `sort order survives process recreation`（單純轉向由 `ViewModel` 本身保留，不用另外測） (`a136dbc`, `36b81e9`)

## Remote data source — 合約測試 `StockRemoteDataSourceContract`

同一組測試由 `KtorStockRemoteDataSourceTest`（`MockEngine`）和 `RetrofitStockRemoteDataSourceTest`（`MockWebServer`）各跑一次，兩個實作都要通過。

- [x] 48. 每日成交回應解析成 DTO — `daily trading response is parsed`：Ktor 版 (`4304ad4`, `d94afdb`)，Retrofit 版 (`5517a9a`, `80047be`)
- [x] 49. 月平均回應解析成 DTO — `monthly average response is parsed`：Ktor 版 (`3c9140d`, `4134322`)，Retrofit 版 (`5517a9a`, `80047be`)
- [x] 50. 本益比回應解析成 DTO — `valuations response is parsed`：Ktor 版 (`c6d4f2a`, `bdd30a3`)，Retrofit 版 (`5517a9a`, `80047be`)
- [x] 51. 伺服器回非 2xx（例如 500）：丟出 `IOException` — `server error throws io exception`：Ktor 版 (`665f195`, `755a348`)，Retrofit 版 (`5517a9a`, `63f4c62`)
- [x] 52. 回應不是合法 JSON：丟出 `IOException` — `malformed json throws io exception`：Ktor 版 (`22beed4`, `142d848`)，Retrofit 版 (`5517a9a`, `a4db9c5`)

## 卡片數字格式 — `StockNumberFormatTest`

- [x] 53. 成交筆數、股數、金額加千分位 — `formats a count with thousands separators`：`7549218` → `7,549,218`：`DecimalFormat("#,##0")` 加上 `Locale.US`，不受手機語系影響 (`45641d7`, `75cf0ff`)
- [x] 54. 數量缺值（null）顯示 `-` — `missing count shows a dash` (`45f2ea8`, `5daa318`)
- [x] 55. 漲跌價差顯示到小數 2 位 — `formats change with two decimals`：`-0.8500` → `-0.85` (`f63c568`, `5085800`)
- [x] 56. 上漲加 `+` 號（見 decisions）— `positive change has a plus sign`：`5.0000` → `+5.00`：格式字串 `"+0.00;-0.00"` (`4904f11`, `dc93df7`)
- [x] 57. 平盤不加符號 — `zero change has no sign`：`0.0000` → `0.00`：用 `signum()` 判斷 0，不用 `==`（BigDecimal 的 equals 會比較小數位數）(`bbe8e49`, `ccd7ed8`)
- [x] 58. 漲跌缺值（null）顯示 `-` — `missing change shows a dash` (`4fb2969`, `ffe56af`)

## 深淺色設定 — `ThemeModeTest`

- [x] 59. 沒存過設定（null）：跟隨系統 — `missing theme falls back to system`：`entries.find { it.name == key } ?: SYSTEM` (`a6ce839`, `ca97164`)
- [x] 60. 存過的設定讀得回來 — `stored theme is restored`：`"DARK"` → `DARK`：第 59 項的實作就通過，變異測試（`find { false }`，永遠找不到）確認只有這項失敗 (`af2e160`)
- [x] 61. 不認得的值：跟隨系統 — `unknown theme falls back to system`：第 59 項的實作就通過，變異測試（`?: LIGHT`）確認這項和第 59 項失敗 (`af2e160`)

## UI 測試（不做）

原本規劃的第 41–47 項（列表顯示、紅綠字、bottom sheet、alert、loading、錯誤畫面）不寫自動化 UI 測試。判斷邏輯都放在 domain 和 ViewModel，已由單元測試涵蓋；畫面改用手動驗證（錄製操作影片時逐項確認）。

## 待決定（決定後寫進 decisions.md，再回來改對應的測試）

（目前沒有）

已決定（見 `docs/decisions.md`）：相等或缺值用預設色、排序只做代號升序／降序、任何一支 API 失敗就整個失敗、代號用字串排序、HTTP 錯誤和 JSON 格式錯誤在 data source 轉成 `IOException`、開盤價不上色。
