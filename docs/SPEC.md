# TreasureBag 規格

背包、礦物倉庫、副本素材倉庫的架構與既有規則寫在 repo 根目錄的 CLAUDE.md；這份只記新版本的規格，新的寫在最上面。

## 1.5 礦物倉庫：挖到就收、取出成方塊（2026/11/29，客服單 2119）

玩家建議：「背包沒滿也自動收集礦物」「原礦自動合成方塊」。使用者定：挖到就收預設關、玩家在倉庫裡自己開；壓縮不做成存進去自動壓（容量算件數，壓了等於容量 ×9），改成取出時選成方塊。

### 名詞

- **收集時機**：礦物倉庫自動收集什麼時候收。「滿了才收」＝身上放不下的才收（原本的行為、預設）；「挖到就收」＝身上有空位也收。
- **取出成方塊**：從倉庫取出時，9 件原物品換 1 個方塊交出來。

### 規則

1. 挖到就收是每人自己的設定，預設關。開著時，挖方塊掉的東西只要是清單裡有開自動收集的種類，身上有空位也直接收進倉庫；容量照算，倉庫滿了照原版掉在地上。
2. 自動收集總開關關著時都不收，跟收集時機無關；總開關開關不會改到收集時機。
3. Config.yml `ORE.ONLY_WHEN_FULL: false` 時全服本來就是挖到就收，個人設定沒有差別。
4. 取出成方塊：倉庫格上按 F（副手鍵），照 Config.yml `ORE.COMPRESS`（原物品 → 方塊）9 件換 1 個，一次最多一組方塊（64 個＝576 件），也不超過身上放得下的方塊數；不到 9 件不能換。
5. 倉庫照原物品扣：容量、存取紀錄（`/bag log`）都記原物品的件數，只有交出來的是方塊。取出流程跟一般取出一樣「先扣、扣成功才給」；身上放不下的方塊換回原物品退回倉庫（來源 `ore_return`），人下線就整筆退回。
6. 只有礦物倉庫有這兩個功能，副本素材倉庫不變。

### 介面

- 控制列 46 自動收集按鈕：左鍵開關自動收集（原本），右鍵切換收集時機；說明多一行「收集時機：滿了才收／挖到就收」。圖示不變（不動材質包）。
- 倉庫格說明：`ORE.COMPRESS` 有的種類多一行「F 取出成方塊（9 個換 1 個）」。
- 目前這一頁的分頁說明：「自動收集 開／關」下面加一行收集時機。

### 資料表

- `player_ore_setting`、`player_material_setting` 加欄 `collect_all INT NOT NULL DEFAULT 0`（1＝挖到就收）。素材倉庫用不到，但 `VaultRepository` 的 SQL 兩張表共用，所以一起加。
- 新庫照 sql/*.sql 建表就有這欄；舊庫在開機建表後由 `DataBase` 用 `DatabaseMetaData` 查欄位，沒有才 `ALTER TABLE … ADD COLUMN`（MySQL、SQLite 同一句）。幾台同時開機撞到「欄位已存在」就再查一次，有了就算成功。

### 設定（Config.yml）

```yaml
ORE:
  # 取出成方塊（F 鍵）：原物品 → 方塊，一律 9 個換 1 個；沒寫的種類不能取出成方塊
  COMPRESS:
    COAL: COAL_BLOCK
    RAW_IRON: RAW_IRON_BLOCK
    RAW_COPPER: RAW_COPPER_BLOCK
    RAW_GOLD: RAW_GOLD_BLOCK
    IRON_NUGGET: IRON_INGOT
    GOLD_NUGGET: GOLD_INGOT
    IRON_INGOT: IRON_BLOCK
    COPPER_INGOT: COPPER_BLOCK
    GOLD_INGOT: GOLD_BLOCK
    REDSTONE: REDSTONE_BLOCK
    LAPIS_LAZULI: LAPIS_BLOCK
    DIAMOND: DIAMOND_BLOCK
    EMERALD: EMERALD_BLOCK
    NETHERITE_INGOT: NETHERITE_BLOCK
```

Config.yml 只在檔案不存在時寫出，已經有設定檔的分流部署時要手動補這段；沒寫就沒有取出成方塊（其他照常）。

### 訊息（Message.yml）

`ORE_COLLECT_ALL_ON`、`ORE_COLLECT_ALL_OFF`（切換收集時機）、`ORE_WITHDRAWN_BLOCKS`（取出幾個方塊、用掉幾件）、`ORE_COMPRESS_NOT_ENOUGH`（不到 9 件）。

### 測試

- JUnit：取出成方塊的數量計算（存量、身上放得下幾個、一組上限、不到 9 件）。
- 測試分流：挖到就收開／關各挖一次（身上有空位時收不收）、總開關關著不收、F 取出（夠／不夠 9 件、身上快滿時退回）、`/bag log` 記的是原物品件數、重開後設定還在。

### 不做

- 存進去時自動壓成方塊（容量算件數，壓了等於容量放大 9 倍，VIP 容量分級就沒意義）。
- 方塊存回去自動拆成原物品（方塊照一般物品存，要放進清單才收）。
