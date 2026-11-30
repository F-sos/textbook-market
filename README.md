# 鏍″洯浜屾墜鏁欐潗浜ゆ槗绯荤粺锛坱extbook-market锛?
鍩轰簬 Spring Boot 3 + Thymeleaf + MyBatis-Plus + MySQL 8 鐨勬牎鍥簩鎵嬫暀鏉愪氦鏄撳钩鍙帮紝瑕嗙洊
**鏁欐潗鍙戝竷 鈫?骞冲彴瀹℃牳 鈫?鎼滅储娴忚 鈫?涓嬪崟浜ゆ槗 鈫?浜や粯鏀惰揣 鈫?鍙屽悜璇勪环 鈫?涓炬姤澶勭悊 鈫?鍚庡彴娌荤悊** 鍏ㄦ祦绋嬨€?
## 鎶€鏈爤

| 灞傛 | 鎶€鏈?|
|---|---|
| 璇█ / 杩愯鏃?| Java 21 |
| 妗嗘灦 | Spring Boot 3.2.0锛圫pring MVC锛?|
| 妯℃澘寮曟搸 | Thymeleaf 3 |
| ORM | MyBatis-Plus 3.5.7 + XML Mapper |
| 鏁版嵁搴?| MySQL 8.0锛坲tf8mb4锛?|
| 杩炴帴姹?| HikariCP |
| 瀵嗙爜鍔犲瘑 | BCrypt锛坄spring-security-crypto`锛屾湭寮曞叆鏁村 Spring Security锛?|
| 鍙傛暟鏍￠獙 | Bean Validation |
| 鏋勫缓 | Maven |

## 鐜瑕佹眰

- JDK 21
- Maven 3.9+
- MySQL 8.0锛堥粯璁よ繛鎺?`localhost:3306`锛岀敤鎴峰悕 `root`锛屽瘑鐮?`6666`锛?
## 蹇€熷紑濮?
### 1. 鍒濆鍖栨暟鎹簱

```powershell
mysql -uroot -p6666 < sql\init.sql
```

涔熷彲浠ュ湪 Navicat / MySQL Workbench 涓墽琛?`sql/init.sql` 鍏ㄩ噺鑴氭湰銆?
### 2. 閰嶇疆鏁版嵁搴?
濡傛湰鏈?MySQL 瀵嗙爜涓嶅悓锛屼慨鏀?`src/main/resources/application.yml`锛?
```yaml
spring:
  datasource:
    username: root
    password: 浣犵殑MySQL瀵嗙爜
```

### 3. 鍚姩

```powershell
# 鏂瑰紡涓€锛氳剼鏈紙鏋勫缓骞跺悗鍙板惎鍔級
start.bat

# 鏂瑰紡浜岋細Maven
mvn clean package -DskipTests
java -jar target/textbook-market.jar

# 鏂瑰紡涓夛細寮€鍙戞ā寮?mvn spring-boot:run
```

璁块棶 <http://localhost:8080>锛屽仠姝㈣繍琛屼娇鐢?`stop.bat`銆?
## 婕旂ず璐﹀彿

| 瑙掕壊 | 璐﹀彿 | 瀵嗙爜 |
|---|---|---|
| 绠＄悊鍛?| `admin` | `admin123` |
| 绠＄悊鍛?| `admin2` | `admin123` |
| 瀛︾敓 | `2021001` ~ `2021010` | `123456` |

绉嶅瓙鏁版嵁鐢?`sql/init.sql` 鍒涘缓锛?2 鐢ㄦ埛銆?0 鏁欐潗銆?5 璁㈠崟銆?0 璇勪环銆? 涓炬姤銆?
## 鍔熻兘娓呭崟

### 鍓嶅彴

- 棣栭〉锛氭渶鏂颁笂鏋躲€佺儹闂ㄦ暀鏉愩€佺湡瀹炲垎绫诲叆鍙ｃ€?- 鏁欐潗骞垮満锛氬叧閿瘝銆佸垎绫汇€佸闄€佽绋嬨€佷环鏍笺€佹垚鑹层€佷氦鏄撴柟寮忕瓫閫変笌鎺掑簭銆?- 鏁欐潗璇︽儏锛氬浘鐗囥€佸崠瀹躲€佹垚鑹层€佸簱瀛樸€佽瘎鍒嗐€佹敹钘忋€佷妇鎶ャ€佺珛鍗充笅鍗曘€?- 鏁欐潗鍙戝竷 / 缂栬緫锛氬浘鐗囦笂浼犮€佷笂涓嬫灦銆佸垹闄わ紙鏈夋垚浜よ褰曠殑鏁欐潗闇€鍏堜笅鏋讹級銆?- 鏀惰棌锛氬垪琛ㄣ€佽鎯呴〉 AJAX 鏀惰棌/鍙栨秷銆佸吋瀹?GET 鏀惰棌鍏ュ彛銆?- 璁㈠崟锛氫笅鍗曠‘璁ゃ€佸簱瀛樺師瀛愭墸鍑忋€佷拱瀹?鍗栧璁㈠崟鍒楄〃涓庤鎯呫€佺姸鎬佹搷浣溿€?- 浜ゆ槗鐘舵€佹満锛氱‘璁ゃ€佹嫆缁濄€佷粯娆俱€佷氦浠樸€佺‘璁ゆ敹璐с€佸彇娑堛€侀€€娆剧敵璇枫€佸钩鍙颁徊瑁併€?- 璇勪环锛氫粎宸插畬鎴愯鍗曞彲璇勪环锛屼竴鍗曚竴璇勶紝涔板崠鍙屾柟浜掕瘎锛岃嚜鍔ㄩ噸绠椾俊鐢ㄥ垎銆?- 绔欏唴娑堟伅锛氳鍗曘€佽瘎浠枫€佸鏍搞€佷妇鎶ャ€佺郴缁熼€氱煡锛屾湭璇昏鏍囥€佸崟鏉?鍏ㄩ儴宸茶銆?- 涓炬姤锛氫妇鎶ユ暀鏉?/ 鐢ㄦ埛 / 璇勪环锛屾煡鐪嬪鐞嗚繘搴︺€?- 涓汉涓績锛氳祫鏂欍€佸瘑鐮併€佹垜鐨勫彂甯冦€佹垜鐨勮鍗曘€佹敹钘忋€佽瘎浠枫€佷妇鎶ュ叆鍙ｃ€?
### 绠＄悊鍚庡彴

- 鏁版嵁鐪嬫澘锛氱敤鎴枫€佹暀鏉愩€佸湪鍞€佸緟瀹℃牳銆佽鍗曘€佹垚浜ら銆佸緟澶勭悊涓炬姤銆佽瘎浠锋暟銆?- 鏁欐潗瀹℃牳锛氶€氳繃 / 椹冲洖骞堕€氱煡鍗栧銆?- 璁㈠崟浠茶锛氬悓鎰忛€€娆俱€侀┏鍥為€€娆俱€佸叧闂鍗曞苟鎭㈠搴撳瓨銆?- 鐢ㄦ埛绠＄悊锛氭悳绱㈢瓫閫夈€佸皝绂?/ 鎭㈠銆侀噸缃瘑鐮併€?- 璇勪环绠＄悊锛氬叧閿瘝妫€绱€佸垹闄よ繚瑙勮瘎浠峰苟閲嶇畻淇＄敤鍒嗐€?- 涓炬姤澶勭悊锛氭牳瀹炴垚绔嬪苟澶勭疆锛屾垨鏍囪涓嶆垚绔嬶紝閫氱煡涓炬姤浜恒€?- 鍒嗙被绠＄悊锛氭柊澧炪€佺紪杈戙€佸惎鍋溿€佸垹闄わ紙鍒嗙被涓嬫湁鏁欐潗鏃剁姝㈠垹闄わ級銆?- 鎿嶄綔鏃ュ織锛氳褰曠鐞嗗憳瀹℃牳銆佷徊瑁併€佺敤鎴枫€佷妇鎶ャ€佸垎绫荤瓑鎿嶄綔銆?
## 璁㈠崟鐘舵€佹満

```text
PENDING_CONFIRM 鈹€鈹€鍗栧纭鈹€鈹€鈻?PENDING_PAYMENT 鈹€鈹€涔板浠樻鈹€鈹€鈻?PENDING_DELIVER
       鈹?鎷掔粷/鍙栨秷                 鈹?鍙栨秷 / 閫€娆剧敵璇?             鈹?浜や粯
       鈻?                          鈻?                            鈻?   REJECTED / CANCELLED        REFUNDING                    PENDING_REVIEW
                                    鈹?骞冲彴鍚屾剰                    鈹?涔板纭鏀惰揣
                                    鈻?                            鈻?                                REFUNDED                      COMPLETED
```

閫€娆捐椹冲洖鏃跺洖鍒?`PENDING_PAYMENT`锛涘彇娑堛€佹嫆缁濄€侀€€娆炬垚鍔熴€佸钩鍙板叧闂潎鎭㈠搴撳瓨銆?
## 涓昏璺敱

| 妯″潡 | 璺敱 |
|---|---|
| 棣栭〉 / 鏁欐潗 | `/`銆乣/books`銆乣/books/{id}`銆乣/books/publish`銆乣/books/my` |
| 鏀惰棌 / 涓炬姤 | `/favorites`銆乣/reports`銆乣/reports/new` |
| 璁㈠崟 | `/orders`銆乣/orders/confirm?bookId=`銆乣/orders/{orderNo}` |
| 璇勪环 / 娑堟伅 | `/reviews`銆乣/reviews/new?orderId=`銆乣/messages` |
| 涓汉涓績 | `/user/profile`銆乣/user/password` |
| 绠＄悊鍚庡彴 | `/admin`銆乣/admin/books`銆乣/admin/orders`銆乣/admin/users`銆乣/admin/reviews`銆乣/admin/reports`銆乣/admin/categories`銆乣/admin/logs` |

## 椤圭洰缁撴瀯

```text
src/main/java/com/campus/textbook/
鈹溾攢鈹€ TextbookMarketApplication.java
鈹溾攢鈹€ common/        缁熶竴鍝嶅簲 / 鍒嗛〉 / 鍏ㄥ眬寮傚父 / 鏋氫妇
鈹溾攢鈹€ config/        MyBatis-Plus 鍒嗛〉 / MVC / 涓婁紶閰嶇疆
鈹溾攢鈹€ interceptor/   鐧诲綍涓庤鑹叉嫤鎴櫒
鈹溾攢鈹€ controller/    鍓嶅彴鎺у埗鍣?+ AdminController
鈹溾攢鈹€ service/       涓氬姟灞傦紙OrderService / ReviewService / AdminService 绛夛級
鈹溾攢鈹€ mapper/        MyBatis-Plus Mapper + XML
鈹溾攢鈹€ entity/        鏁版嵁搴撳疄浣?鈹溾攢鈹€ dto/           鍏ュ弬瀵硅薄
鈹溾攢鈹€ vo/            鍑哄弬瀵硅薄
鈹斺攢鈹€ util/          瀵嗙爜銆佽鍗曞彿銆佹枃浠跺伐鍏?```

## 娴嬭瘯涓庢墦鍖?
```powershell
mvn test
mvn clean package -DskipTests
```

浜х墿锛歚target/textbook-market.jar`銆?
## 甯歌闂

- **绔彛鍗犵敤**锛氭墽琛?`stop.bat`锛屾垨淇敼 `application.yml` 鐨?`server.port`銆?- **鏁版嵁搴撹繛鎺ュけ璐?*锛氱‘璁?MySQL80 宸插惎鍔ㄣ€乣textbook_market` 宸插垵濮嬪寲銆佽处鍙峰瘑鐮佹纭€?- **涓枃涔辩爜**锛氱‘淇濇暟鎹簱涓?`utf8mb4`锛屽懡浠よ鎵ц `chcp 65001`锛汮ava 婧愭枃浠朵繚鎸?UTF-8銆?- **涓婁紶鍥剧墖鏃犳硶璁块棶**锛氱‘璁ら」鐩牴鐩綍瀛樺湪 `uploads` 鐩綍涓斿簲鐢ㄦ湁鍐欐潈闄愩€?
## 寮€鍙戞枃妗?
| 鏂囨。 | 鍐呭 |
|---|---|
| [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md) | 闇€姹傚垎鏋愩€佽鑹叉潈闄愮煩闃点€佽鍗曠姸鎬佹満 |
| [docs/DATABASE.md](docs/DATABASE.md) | 琛ㄧ粨鏋勩€丒R 鍥俱€佸叧閿?SQL |
| [docs/FILE-MANIFEST.md](docs/FILE-MANIFEST.md) | 閫愭枃浠惰亴璐ｆ竻鍗?|
| [docs/DEVELOPMENT-PATH.md](docs/DEVELOPMENT-PATH.md) | 鍒嗛樁娈靛紑鍙戣矾寰勪笌楠屾敹娓呭崟 |


## 课程实验说明
- 本仓库为 JavaEE 课程项目，包含教材交易平台完整源码、SQL、部署文档与实验报告素材。
- 实际技术栈：Spring Boot 3.2.0 + Thymeleaf + MyBatis-Plus + MySQL 8.0（按实际实现如实记录）。

