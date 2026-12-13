# TwseStockBoard

用臺灣證券交易所 OpenAPI 做的上市股票看板：列出所有上市個股當日的成交資訊，依股票代號排序，點卡片可以看本益比、殖利率、股價淨值比。

- 操作影片：https://youtu.be/w0Ilkhe4O30
- 資料來源：[臺灣證券交易所 OpenAPI](https://openapi.twse.com.tw/)

## 截圖

（待補：淺色、深色、排序 bottom sheet、本益比 alert）

## 功能

| 需求 | 做法 |
|---|---|
| 串接三支 API | `STOCK_DAY_ALL`（每日成交）、`STOCK_DAY_AVG_ALL`（月平均價）、`BWIBBU_ALL`（本益比等），用股票代號合併成一張卡片 |
| 收盤價高於月平均價紅字、低於綠字 | `PriceTrend.of(收盤價, 月平均價)` |
| 漲跌價差正紅、負綠 | `PriceTrend.ofChange(漲跌價差)`，上漲另外加 `+` 號 |
| 右上 filter icon 開 bottom sheet 排序，預設降序 | `SortBottomSheet`，依股票代號升序或降序，換排序後捲回最上面 |
| 點卡片跳 alert 顯示本益比、殖利率(%)、股價淨值比 | 由 UI state 的 `selectedStock` 控制，轉向後 alert 還在 |

加分項：

- **深淺色**：Material 3 主題，淺色和深色各一套顏色；Toolbar 可以切換「跟隨系統、淺色、深色」，設定會保存
- **螢幕轉向**：ViewModel 保留資料，不重抓 API；排序存在 `SavedStateHandle`；bottom sheet 和 alert 轉向後都還在
- **單元測試**：TDD 開發，62 個單元測試（見[測試](#測試)）
- **動畫**：`ListAdapter` + `DiffUtil`，換排序時卡片有移動的動畫

其他細節：讀取中的進度圈、讀取失敗的錯誤畫面加重試、成交筆數／股數／金額加千分位、缺值顯示 `-`。

## 技術

- Kotlin、XML + ViewBinding、Material 3
- MVVM：androidx `ViewModel`、Coroutines、`StateFlow`
- 網路：Ktor 3.3.3（CIO engine）和 Retrofit 3.0.0（OkHttp 4.12.0）兩套實作，App 預設用 Ktor
- JSON：kotlinx.serialization
- 測試：JUnit 4、kotlinx-coroutines-test、Ktor `MockEngine`、OkHttp `MockWebServer`
- 依賴注入：手動 DI（`AppContainer`）

## 架構

分成 domain、data、presentation 三層，依賴只往 domain 指：

```
presentation ──▶ domain ◀── data
(Fragment、ViewModel)   (Stock、規則、Repository 介面)   (API、DTO、合併)
```

```
app/src/main/java/dev/milk/twsestockboard/
├── domain/        Stock、PriceParser、PriceTrend、StockSorter、StockRepository（介面）
├── data/          三支 API 的 DTO、StockMerger、StockRepositoryImpl、
│                  StockRemoteDataSource（介面）與 Ktor／Retrofit 兩個實作
├── presentation/  StockListFragment、StockListViewModel、UI state 與事件、
│                  StockAdapter、SortBottomSheet、數字格式
├── theme/         深淺色設定（ThemeMode、ThemeStore）
├── AppContainer.kt               建立所有依賴
└── TwseStockBoardApplication.kt  持有 AppContainer，啟動時套用主題
```

資料流：

```
三支 API ─▶ StockRemoteDataSource ─▶ StockMerger 合併 ─▶ StockRepository（Result）
        ─▶ StockListViewModel（排序、UI state）─▶ StockListFragment
畫面操作 ─▶ StockListEvent ─▶ ViewModel（單一入口 onEvent）
```

- **UI state** 是 sealed interface：`Loading`、`Success(stocks, sortOrder, selectedStock)`、`Error`，三種狀態互斥。
- **畫面的操作**（重試、選排序、點卡片、關 alert）都是 `StockListEvent`，送進 ViewModel 的 `onEvent`，資料單向流動。
- **DTO 不離開 data 層**，ViewModel 和畫面只認得 domain 的 `Stock`。

## 資料處理

- **以每日成交為主體合併**：`STOCK_DAY_ALL` 的每一檔股票，用代號到另外兩份資料查月平均價和估值。另外兩份先轉成 Map 再查表，因為 `STOCK_DAY_AVG_ALL` 有兩萬多筆（大部分是權證）。查不到的欄位是 `null`；只出現在月平均價資料裡的權證不會進列表。
- **數值用 `BigDecimal`，不用 `Double`**：API 的數值都是字串，用 `BigDecimal` 解析才不會有浮點誤差。比較大小一律用 `compareTo`，所以 `10.28` 和 `10.2800` 視為相等；判斷 0 用 `signum()`，不用 `==`（`BigDecimal` 的 `equals` 會比較小數位數）。
- **缺值不是 0**：API 的缺值是空字串，解析成 `null`，畫面顯示 `-`，顏色用預設色。
- **代號用字串排序**：代號有英數混合（例如 `00400A`），轉成數字會失敗。
- **錯誤處理**：HTTP 非 2xx 和 JSON 格式錯誤，在 data source 裡統一轉成 `IOException`；Repository 只 catch `IOException` 並回傳 `Result.failure`，coroutine 的取消照樣往外丟，不會被當成錯誤吞掉。三支 API 任何一支失敗，畫面就顯示錯誤加重試。
- **兩套網路實作可以互換**：Ktor 和 Retrofit 都實作 `StockRemoteDataSource`，共用同一組合約測試，正常回應、伺服器錯誤、JSON 格式錯誤，兩邊的行為都一樣。換成 Retrofit 只要改 `AppContainer` 的一行。

## 測試

用 TDD 開發：先寫會失敗的測試，再寫剛好讓它通過的程式，最後整理。每個行為都是「紅燈 commit → 綠燈 commit」，在 git log 裡看得到過程。測試寫完就通過的，用變異測試（暫時把實作改壞）確認測試真的會失敗。

```bash
./gradlew testDebugUnitTest
```

| 範圍 | 測試 |
|---|---|
| 數值解析、顏色規則、排序 | `PriceParserTest`、`ClosingPriceColorTest`、`ChangeColorTest`、`StockSortTest` |
| JSON 解析、三份資料合併 | `StockJsonTest`、`StockMergeTest` |
| Repository（成功、失敗、取消） | `StockRepositoryTest` |
| 網路層合約（Ktor、Retrofit 各跑一次） | `StockRemoteDataSourceContract`、`KtorStockRemoteDataSourceTest`、`RetrofitStockRemoteDataSourceTest` |
| ViewModel（載入、錯誤、重試、排序、alert、排序還原） | `StockListViewModelTest` |
| 顯示格式、深淺色設定 | `ValuationTextTest`、`StockNumberFormatTest`、`ThemeModeTest` |

每一項測試對應的行為和 commit 記在 [`docs/test-list.md`](docs/test-list.md)。

畫面沒有寫自動化 UI 測試：判斷邏輯都在 domain 和 ViewModel，已經有單元測試；畫面在錄製操作影片時逐項手動確認。

## 設計決策

每個決定的理由和放棄的選項都記在 [`docs/decisions.md`](docs/decisions.md)，以下是幾個重點：

- **手動 DI，不用 Hilt**：只有一條依賴鏈、一個畫面，`AppContainer` 十幾行就能看完全部依賴；換網路實作也只改一行。
- **不用 Paging**：實際測過，三支 API 都一次回傳全部資料，沒有分頁參數；排序也要拿到完整列表才排得出來。RecyclerView 本來就只建立看得到的卡片，1,399 筆不會有效能問題。
- **alert 放在 UI state，不用一次性事件**：轉向後 alert 還在，不會跳兩次，測試也只要檢查 state。
- **主題色用藍色系，避開紅綠**：紅綠代表漲跌，主題色如果也是紅或綠，使用者分不清哪些是資訊、哪些是裝飾。
- **開盤價不上色**：考題只規定收盤價和漲跌價差的顏色規則；設計稿上開盤價的顏色看不出是跟什麼比較。

## 執行方式

- Android Studio（AGP 9.5.3、Gradle 9.6.0）
- minSdk 26、targetSdk 37
- 需要網路連線（直接呼叫 TWSE OpenAPI，不需要 API key）

用 Android Studio 開啟專案後執行 `app` 即可。

## 已知限制

- 沒有離線快取：沒網路時只會顯示錯誤和重試（三支 API 都是每日一份的快照，考題也沒要求離線）。
- 三支 API 任何一支失敗就整個顯示錯誤，不會只顯示拿得到的部分。
- `STOCK_DAY_AVG_ALL` 每次約 3.2 MB，大部分是用不到的權證，但 API 沒有篩選參數。
- 沒有自動化 UI 測試。
- 加分項「Compose 客製化元件」還沒做，專案裡 `ui/theme/` 是建立專案時產生的 Compose 範本，目前沒有用到。
