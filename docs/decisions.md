# Decisions

做決定的當下寫下來：決定了什麼、為什麼、放棄了什麼。

## 2026-12-12 UI 用 XML + ViewBinding，一個 Fragment；Compose 只用在客製化元件

考題規範要求 XML 刻 UI，所以畫面用 XML + ViewBinding，`MainActivity` 只放一個 `FragmentContainerView`，畫面放在 `StockListFragment`。Compose 的設定保留，之後用 `ComposeView` 嵌入客製化元件拿加分。不用 Data Binding：狀態用 StateFlow 在 Kotlin 裡收集就夠了，邏輯留在 Kotlin 比較好測。放棄：Data Binding 在 XML 裡直接綁資料的寫法。

## 2026-12-12 數值解析成 BigDecimal，保留原本的小數位數，比較一律用 compareTo

API 的數值都是字串，缺值是 `""`。`PriceParser` 用 `toBigDecimalOrNull()` 解析，缺值或格式錯誤回傳 `null`，不是 0。保留原本的小數位數（`"-0.9300"` 不會變成 `-0.93`），比大小用 `compareTo`（Kotlin 的 `>`、`<`），所以 `10.28` 和 `10.2800` 判定相等。顯示的格式另外處理。放棄：`Double` 寫起來比較簡單，但有浮點誤差。

## 2026-12-12 顏色規則回傳漲跌平，不回傳顏色；相等或缺值是預設色

`PriceTrend` 只有 `UP`、`DOWN`、`FLAT`，紅綠的對應交給 UI。這樣規則可以在 JVM 上測，也不綁死「漲是紅色」這個台灣的慣例。收盤價與月平均價、漲跌價差與 0，兩個規則共用 `PriceTrend.of`。相等或任一邊缺值都是 `FLAT`（考題沒規定）。放棄：直接回傳顏色資源，少一層對應。

## 2026-12-12 不做 local first

三支 API 都是每日一份的快照，只讀不寫，一天更新一次。考題也沒有要求離線。螢幕轉向不重抓靠 ViewModel，沒網路時顯示錯誤和重試。放棄：離線時還能看到上次的資料。

## 2026-12-12 合併放在 data 層，直接從 DTO 合併；以 STOCK_DAY_ALL 為主體

`StockMerger` 把三個 DTO 的 list 合併成 `List<Stock>`：以 STOCK_DAY_ALL 為主體，AVG 和 BWIBBU 先用 `associateBy` 轉成 Map 再用代號查表（AVG 有兩萬多筆，不用 `find` 逐筆找）。收盤價用 STOCK_DAY_ALL 的；只在 AVG 出現的代號（權證）丟掉；找不到月平均價或估值時，那幾個欄位是 `null`。DTO 不會離開 data 層。放棄：先把三個 DTO 各自轉成 domain model 再合併，層次更純，但要多三個 model 和 mapper。

## 2026-12-12 代號用字串排序

代號有英數混合（`00400A`），轉數字會失敗。用字串比較，順序固定：`00400A` < `0050` < `2330`。排序只做代號的升序和降序，照考題的範例圖，預設降序。放棄：依數值排序。

## 2026-12-12 不寫自動化 UI 測試

判斷邏輯都放在 domain 和 ViewModel，用單元測試涵蓋；畫面改成在錄製操作影片時逐項手動確認。放棄：用 Espresso 自動驗證畫面，成本高，能多抓到的錯誤少。

## 2026-12-12 Repository 回傳 Result；任何一支 API 失敗就整個失敗

`StockRepository.getStocks()` 回傳 `Result<List<Stock>>`，從型別就看得出可能失敗，ViewModel 不會忘了處理。只 catch 預期的錯誤（例如 `IOException`），不用 `runCatching` 包整段，以免把 coroutine 的取消也當成失敗。三支 API 任何一支失敗就回傳失敗，使用者看到的資料要嘛完整，要嘛是錯誤加重試。Repository 依賴 data 層的 `StockRemoteDataSource` 介面，測試用 Fake。放棄：AVG 或 BWIBBU 失敗時照樣顯示列表、缺的欄位顯示 `-`，體驗較好但要多寫測試，之後有時間再考慮。

## 2026-12-12 ViewModel 繼承 androidx `ViewModel`，測試用 `MainDispatcherRule`

`StockListViewModel` 繼承 `androidx.lifecycle.ViewModel`，用 `viewModelScope` 發起載入。螢幕轉向時 `ViewModel` 會保留，不用重抓 API；排序要在程序被系統回收後還原，需要 `SavedStateHandle`，也只有 androidx 的 `ViewModel` 拿得到；題目指定 MVVM，Android 上一般也預期用 Jetpack 的 `ViewModel`。`viewModelScope` 用的是 `Dispatchers.Main`，單元測試沒有主執行緒，所以測試用 `MainDispatcherRule` 把 Main 換成測試用的 dispatcher。ViewModel 測試用 `FakeStockRepository`（實作 domain 的 `StockRepository`），不是真的 Repository 加 Fake data source：測試資料直接用 `stock()`，也不會因為合併邏輯改了而壞掉。放棄：Basket 的一般 class 加上傳入 `CoroutineScope`，測試比較單純，但轉向時資料會跟著 Fragment 一起消失。

## 2026-12-12 本益比 alert 放在 state，不用一次性事件

點卡片時把 state 的 `selectedStock` 設成那檔股票，Fragment 看到不是 null 就跳 alert；alert 關掉時送出 `StockListEvent.ValuationDismissed` 設回 null（後來改用單一事件入口，見「ViewModel 用單一事件入口接收操作」）。跟 Basket 的 `changed` 加 `NoticeDismissed` 同一個做法，也是 Android 官方建議的「UI 事件也是 state」。轉向後 alert 會照樣顯示、不會跳兩次，測試也只要檢查 state。放棄：`Channel` 或 `SharedFlow` 的一次性事件，轉向時可能漏掉或重複，測試也比較麻煩。

## 2026-12-12 UI state 用 sealed interface，不用單一 data class

`StockListUiState` 是 sealed interface，底下有 `Loading`、`Success(stocks, sortOrder)`，之後再加 `Error`。三種狀態互斥，用型別表示就寫不出「載入中又同時是錯誤」這種不合理的組合，Fragment 用 `when` 分別處理。`Success` 只負責裝資料，`stocks` 由 ViewModel 先排好，`sortOrder` 讓畫面知道目前選的是哪一種排序。目前的排序由 ViewModel 自己記住，不放在 `Loading` 裡，所以重試時不會跳回預設排序。放棄：Basket 的單一 data class，一律用 `copy` 更新、寫法比較統一，但欄位之間可能互相矛盾。

## 2026-12-12 ViewModel 用單一事件入口接收操作（同 Basket）

畫面的操作（重試、選排序、點卡片、關掉 alert）都定義在 `sealed interface StockListEvent`，Fragment 透過 ViewModel 的單一入口函式送進來，ViewModel 再用 `when` 分派；畫面只讀 `uiState`。事件是 input、state 是 output，資料單向流動（UDF），跟 Basket 的 `add(ShoppingEvent)` 加 `state` 同一套寫法。所有操作列在同一個地方，一看就知道這個畫面能做哪些事。放棄：直接公開 `retry()`、`onSortSelected()` 這類函式，寫法最簡單，但操作分散在各個函式；Kickstarter 式的 `Inputs`/`Outputs` 介面，在這個規模是過度設計。

## 2026-12-13 Ktor 和 Retrofit 都實作 `StockRemoteDataSource`，用合約測試證明可以互換

`KtorStockRemoteDataSource` 和 `RetrofitStockRemoteDataSource` 都實作 `StockRemoteDataSource`，App 預設用 Ktor，換成 Retrofit 只要改建立依賴的那一行，Repository 以上都不用動。兩個實作共用一組合約測試（abstract class），Ktor 用 `MockEngine`、Retrofit 用 OkHttp 的 `MockWebServer` 提供假回應，同一組測試都要通過，以此證明行為一致、可以互換。預設選 Ktor：原生支援 coroutines 和 kotlinx.serialization，可以直接用現有的 `stockJson`。版本：Ktor 3.3.3（3.4 以後需要 Kotlin 2.3，專案是 2.2.10；3.3.3 用的 kotlinx.serialization 是 1.9.0，跟專案一致），Retrofit 3.0.0。網路底層：Retrofit 用 OkHttp 4.12.0（Retrofit 3.0.0 本身依賴的版本），Ktor 用自己的 CIO engine，兩個實作連底層都不同；Ktor 如果用 OkHttp engine，會把 OkHttp 拉到 5.2.1，Retrofit 也被迫跟著升級，CIO 不依賴 OkHttp，各用各的版本、沒有衝突，TWSE 的 API 用 CIO 支援的 HTTP/1.1 就夠。放棄：只選一個，比較少程式碼，但看不出抽換的效果；用 build flavor 或設定畫面切換，屬於過度設計。

## 2026-12-13 HTTP 錯誤和 JSON 格式錯誤在 data source 轉成 `IOException`

查過原始碼：Ktor 的逾時 `HttpRequestTimeoutException` 是 `IOException`，但 HTTP 錯誤 `ResponseException` 繼承 `IllegalStateException`（而且預設 `expectSuccess = false` 根本不會丟），JSON 錯誤 `JsonConvertException` 繼承 `Exception`；Retrofit 的 `HttpException` 繼承 `RuntimeException`，kotlinx.serialization 解析失敗丟的是 `SerializationException`。這些都不是 `IOException`，Repository 接不到，App 會直接 crash。所以由 data source 把「非 2xx」和「JSON 解析失敗」轉成 `IOException`，Repository 維持只 catch `IOException`，`CancellationException` 照樣往外丟。放棄：Repository 改成 catch `Exception`，比較省事，但會把取消和程式錯誤一起吃掉，也違反第 29 項的測試。


## 2026-12-13 手動 DI，不用 Hilt 或 Koin

依賴由一個 `AppContainer` 建立（data source → `StockRepositoryImpl`），由 `Application` 的子類別持有一份、整個 App 共用；ViewModel 用 lifecycle 內建的 `viewModelFactory { initializer { } }` 建立，`SavedStateHandle` 由 `createSavedStateHandle()` 取得。為什麼：整個 App 只有一條依賴鏈、一個 ViewModel、一個畫面，手動組裝大約十幾行，打開一個檔案就看得到全部；Ktor 換成 Retrofit 只改 `AppContainer` 的一行，抽換的效果最清楚；依賴缺了會在編譯時發現；測試本來就是直接建立物件、傳入 Fake，不經過 DI 框架。Basket 也沒有用 DI 框架。放棄：Hilt（要加 KSP 或 kapt 和 Gradle plugin，Application、Activity、Fragment 都要加註解，build 變慢，在一個畫面的 App 是過度設計；但它是業界常見的做法，畫面和依賴變多時再換）；Koin（依賴缺了要到執行時才會 crash）。

## 2026-12-13 開盤價不上色

卡片上只有兩個數字會上色：收盤價（跟月平均價比，高於紅、低於綠）和漲跌價差（正紅、負綠），其他數字包括開盤價都用預設色。為什麼：考題的文字只規定這兩條；設計稿上的開盤價雖然是綠色，但稿上的字都是「(開盤價)」這類佔位文字，顏色比較像示意，看不出是跟什麼比較的規則。放棄：跟收盤價用同一個顏色（照抄設計稿的外觀，但沒有判斷依據）；跟昨收比（昨收可以用「收盤價 − 漲跌價差」算出來，也是看盤軟體的慣例，但會多一條考題沒要求的規則和它的測試）。

## 2026-12-13 主題色用中性的藍色系，紅綠只留給漲跌

主題色（Toolbar、按鈕、強調色）用藍色或靛藍這類中性冷色，不用國泰的品牌色；紅色和綠色只用在價格上，各自準備淺色和深色模式兩組（深色模式調亮，維持可讀）。為什麼：考題規定紅、綠代表漲、跌，國泰的品牌色是綠色，當主題色的話畫面上到處都是綠色，使用者分不清哪些是「跌」、哪些只是裝飾；股票 App 的顏色本身帶有資訊，主題色要避開紅綠。考題要的是自己的 UI/UX 判斷和 Material Design 的掌握，不是像不像某家公司的 App。公開的 repo 和影片也不放國泰的 logo、名稱或品牌識別，避免看起來像官方 App。放棄：用國泰配色討好出題單位。

## 2026-12-13 漲跌價差上漲時加 `+` 號

漲跌價差大於 0 時前面加 `+`（例如 `+5.00`），小於 0 維持原本的 `-`，等於 0 和缺值不加。為什麼：台股看盤軟體普遍這樣顯示，搭配紅綠色，色弱或灰階螢幕的使用者也能從符號分辨漲跌，不只靠顏色。放棄：只靠顏色區分。

## 2026-12-13 不用 Paging，一次載入全部資料

實際打過三支 API（2026-12-13）：`STOCK_DAY_ALL` 1,399 筆、約 324 KB；`BWIBBU_ALL` 1,085 筆、約 117 KB；`STOCK_DAY_AVG_ALL` 28,571 筆、約 3.2 MB（其中 27,340 筆是 6 碼的權證，合併時以 `STOCK_DAY_ALL` 為主，權證不會出現在列表）。三支都是一次回傳全部，沒有分頁參數（加上 `page`、`limit` 回傳的內容完全一樣）。所以 Paging 沒有可以「分批向伺服器要」的來源，資料下載完就全部在記憶體裡；排序要看完整的列表才排得出來；畫面上 RecyclerView 本來就只建立看得到的那幾張卡片，1,399 筆不會有效能問題。放棄：Paging 3（要把記憶體裡的 list 包成 `PagingSource`，換排序時還要 invalidate，多了一層複雜度卻沒有好處）。如果之後 API 改成分頁回傳，或改成本地資料庫加分頁讀取，才需要重新考慮。

## 2026-12-13 App 內可以切換深淺色：跟隨系統、淺色、深色三選一

Toolbar 多一個 icon，點了跳出單選 dialog，三個選項：跟隨系統（預設）、淺色、深色。選了之後用 `AppCompatDelegate.setDefaultNightMode` 套用，並存進 `SharedPreferences`，App 啟動時在 `Application.onCreate` 讀出來再套用一次（`setDefaultNightMode` 只在這次執行期間有效）。設定存成 enum 的名稱，讀的時候遇到沒存過或不認得的值（例如舊版本留下的、被改壞的）一律當成跟隨系統，這段有單元測試。為什麼：題目的加分項是 dark mode，跟著系統切換已經支援，但 App 內切換讓使用者不用離開 App，錄影示範也直接；做成三選一而不是深淺開關，使用者才回得到「跟隨系統」。`ThemeMode` 和 `ThemeStore` 放在獨立的 `theme` package：它們是 App 的設定，用到 Android 的 `AppCompatDelegate` 和 `SharedPreferences`，不屬於 domain，也跟股票資料無關。放棄：DataStore（非同步，App 啟動時要在第一個畫面出現前就決定主題，`SharedPreferences` 同步讀取比較單純，只存一個值也用不到 DataStore 的好處）；選擇 dialog 放進 ViewModel 的 state（選完 Activity 就會重建，dialog 本來就會關，不需要撐過轉向）。
