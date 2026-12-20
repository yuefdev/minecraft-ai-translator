# V1.6.1-beta.1

- Modonomicon sayfalarının içeriği artık bağlantıları, biçimi ve boşlukları korunarak çevriliyor. Çeviri gelince açık sayfa güncelleniyor.
- Forge 1.20.1 üzerinde Ice and Fire: New Dragons, genel çeviri açıkken Minecraft'ın dilini kullanıyor. Kaynak paketleri öncelikli. İngilizce için internet gerekmiyor.
- Kitap sayfaları okundukça çevriliyor. Aynı sayfada tekrarlanan metinler bir kez gönderiliyor ve değişmeyen sayfalar önbellekten gösteriliyor.

# V1.6.0 (Öncelikli çoklu iş parçacığı, tüm diller için dil algılama ve modpaketi kararlılığı)

- NeoForge 26.1.2 / erken yüklenen ortamlar: mod kurulumu `Minecraft` nesnesinden önce çalıştığında hedef dilin `"en_us"` olarak kalıp önbelleğe `"l": "en_us"` yazması ve FTB Quests çevirilerinin başlamaması düzeltildi (`ensureLanguageSynced` + `"en_us"` koruması).
- Çok dilli metin analizi ve dil dosyası indeksleme: Türkçe dışındaki dillerde (`fr_fr`, `de_de`, `es_es`, `pt_br`, `it_it`, Kiril, CJK, Arapça vb.) varsayılan Türkçe ipucu devre dışı bırakıldı; `1.16.5`–`26.1.2` sürümlerinde oyunun ve modların halihazırda çevrilmiş dil anahtarları elenerek `GameLanguageIndex` sözlük ipuçları arka planda indeksleniyor.
- Modpaketi açılış kararlılığı (1.21.1 NeoForge vb.): `LoadingOverlay` etkinken genel çeviri kancaları tamamen pasif tutularak paralel kaynak yükleme iş parçacıklarındaki takılmalar önlendi; `1.20.1` dil yükleme taraması $O(N^2)$'den $O(1)$'e indirildi.
- Printf `%` koruması: çevirilerde oluşan `"%50 daha..."` veya `"50 % de..."` gibi ifadelerin `I18n.get` / `String.format` içinde `IllegalFormatException` fırlatması `TextSupport.sanitizePrintf` ile engellendi.
- 3 şeritli öncelik kuyruğu ve paralel çeviri (`workerThreads = 4`): FTB Quests, Patchouli ve açık ekran metinleri (`HIGH`) dil dosyası anahtarlarının (`NORMAL`) ve arka plan ön-çevirisinin (`LOW`) önüne geçer; kuyruk doluyken düşük öncelikli işleri tahliye eder.
- Asenkron toplu önbellek yazımı (`AutoTranslation-Cache`) ve `TranslatableContentsMixin` ile çeviri geldiğinde açık bileşenlerin anında yenilenmesi eklendi; NeoForge 26.1.2 (FML 11.x) için `FMLLoader.getCurrent()` desteği eklendi.

# V1.5.0 (Fabric desteği)

- Fabric sürümleri: 1.16.5, 1.18.2, 1.19.2, 1.20.1, 1.21.1 ve 26.1.2. Kod aynı sürümün Forge/NeoForge koduyla ortaktır; FTB Quests ve Patchouli (26.1.2'de yalnızca FTB Quests) entegrasyonları dahildir.
- 1.20.1 dışındaki Fabric sürümleri Fabric API ister (Fabric Loader tek başına modun dil dosyalarını yüklemez). 1.20.1 Fabric; Fabric API, Architectury API ve Cloth Config ister, ayar ekranı Mod Menu'den açılır.
- 1.20.1 Fabric: Mod Menu derleme bağımlılığı 1.20.2 için olan 8.0.0'dan 1.20.1'e uyan 7.2.2'ye çekildi (8.0.0 ile geliştirme ortamında oyun açılmıyordu).
- Patchouli: sayfa metni kancası `BookTextRenderer` kurucusundan `BookTextParser.parse` yöntemine taşındı. Gerçek bir Fabric kurulumunda eski kanca sessizce devre dışı kalıyordu; açılış, kategori ve sayfa metinleri çevrilmiyordu (yalnızca adlar çevriliyordu). Smoke testi artık kancanın gerçekten çalıştığını denetliyor.
- 1.20.1 Fabric: ekran simgesi kancası `@ModifyArgs` yerine `@ModifyArg` kullanıyor. `@ModifyArgs`, Fabric API'nin aynı yöntemdeki enjeksiyonunun yerel değişken çözümlemesini bozuyor ve günlüğe mixin hatası yazdırıyordu.
- Forge/NeoForge modüllerinde `ClientInit` yükleyiciden bağımsız hale getirildi; davranış değişmedi.

# V1.4.0 (FTB Quests metin ayrıştırma koruması)

- Minecraft 26.1.2 / NeoForge: önbellekteki veya kişisel düzeltmelerdeki bozuk görev çevirileri ayrıştırılamadığında, görev kitabını çökerten hata yerine özgün başlık, alt başlık veya açıklama gösterilir.
- Açıklama ayrıştırılamadığında özgün açıklamanın tamamına dönülür; boş satırlar ve sayfa indeksleri korunur.
- Bozuk Rusça Unicode kaçışları, geçerli Kiril çevirileri ve açıklama sayfa ayrımları için regresyon kontrolleri eklendi.

# V1.3.0 (Türkçe çeviri hattı)

- Minecraft 1.20.1 / Forge 47 hedeflendi (bağımlılık sürümleri CI'da gerçek derlemeyle doğrulandı).
- OpenAI uyumlu çeviri sağlayıcısı: uç nokta, model, API anahtarı ayarlanabilir; anahtar yapılandırma dosyasına ve günlüğe yazılmaz.
- FTB Quests: görev/bölüm başlıkları, alt başlıklar, açıklamalar, hedef ve ödül başlıkları gösterim anında çevrilir; oyun verisi değişmez.
- Patchouli: kitap/kategori/giriş başlıkları, sayfa metinleri ve sayfa başlıkları, yerleşim hesaplanmadan önce çevrilir.
- Yer tutucular, renk kodları, URL'ler, kimlikler ve Patchouli komutları çeviri öncesi maskelenir, sonrasında doğrulanır; doğrulama başarısızsa özgün metin gösterilir.
- Düzenlenebilir sözlük, yerel düzeltmeler, kalıcı çevrimdışı önbellek, kuyruk/hız sınırı/zaman aşımı/sınırlı yeniden deneme.
- Türkçe ayarlar ekranı (Genel, Sağlayıcı, Sözlük, Düzeltmeler, Durum).
- Türkçe/İngilizce algılama artık yalnızca özel karakterlere bakmaz.
- 1.12.2: tüm modların dil dosyaları arka planda toplu çevrilir (`pretranslateLanguageFiles`); çoğu metin ilk görüldüğünde zaten Türkçe olur. Kuyruk kısa tutulur, ekrandaki metin uzun beklemez.
- 1.12.2: uzun metinlerin satırları (araç ipuçları) artık tek tek çeviriye gönderilmez; metin bütün olarak çevrilir.
- Ortak çeviri paketi (`sharedPacks`, `sharedPackUrl`): bir oyuncunun çevirdiği mod metinleri statik dosyalar olarak paylaşılabilir; oyun sağlayıcıya sormadan önce paketi kullanır. Yalnızca indirir, hiçbir şey göndermez; parçalar SHA-256 ile, çeviriler orijinalle karşılaştırılarak doğrulanır. Bkz. `docs/ORTAK_PAKET.md`.

# V1.2.1

2023-12-30

## 修复

1. 修复自动选择 DNS 后仍然无法翻译的问题。

# V1.2.0

2023-11-19

## 变更

1. 重构资源包翻译，现在翻译应该不会轻易报错了。

# V1.1.1

2023-10-26

## 变更

1. HttpClientUtil 忽略 SSL 证书，理论上没有敏感信息传输，应该不会有安全问题；
2. 添加 4 个国内可用（应该吧）的 GoogleTranslate IP：
3. 优化资源包打包逻辑，默认 AutoTranslation 的资源包会放在最底部。

## 修复

1. 修复部分 key 已有本地化仍然进行翻译的 bug。

# V1.1.0

2023-10-12

## 变更

1. 设置 license；
2. 添加打包资源包的指令：

```
/auto_translation confirm                   确认执行指令
/auto_translation pack_resource full        全量打包资源包
/auto_translation pack_resource increment   增量打包资源包
```

## 修复

1. 修复因为使用 `@Redirect` 导致的模组冲突；
2. 修复因代码不规范导致的 forge 循环调用；
3. 修正代码逻辑错误。

# V1.0.5

2023-10-09

## 修复

1. 修复 1.0.4 版本代码导致无法屏幕翻译的 BUG (很抱歉未经严格测试就发布)。

# V1.0.4

2023-10-09

## 变更

1. 忽略翻译全大写英文单词；
2. 将 Forge ModListScreen 添加进屏幕翻译黑名单；
3. 修正屏幕翻译警告描述，屏幕翻译可能会导致游戏崩溃，尽量不要开启。

## 修复

1. 修复图标隐藏后仍可点击的 BUG。

# V1.0.3

2023-10-09

## 新增

1. 添加图标是否常显配置项；
2. 原版输入框内容加入黑名单，不再翻译；
3. 将 ClothConfigScreen 加进黑名单，不再翻译。

## 修复

1. 修复 1.0.2 代码错误导致的屏幕不渲染 tooltip。

# V1.0.2

2023-10-07

## 新增

1. 重构图标渲染部分代码以支持 1.20.2。

# V1.0.1

2023-10-06

## 修复

1. 修复多人游戏时屏幕翻译时错误翻译聊天内容；
2. 修复 ping Google 时获取到错误延迟导致错误判断服务可用。

# V1.0.0-beta.8

2023-10-04

## 新增

1. 兼容 Adaptive Tooltips 等工具提示修复的 Mod；
2. 修复由于 Mixin 失败导致 Forge 启动崩溃；
3. 修复由于在 Minecraft.instance 尚未赋值前就调用 getInstance() 导致的空指针异常。

   forge 也不知道哪里出的问题，竟然 instance 赋值那么晚。

# V1.0.0-beta.7

2023-10-04

## 新增

1. FTB 兼容；
2. 优化屏幕翻译渲染性能。

# V1.0.0-beta.6

2023-10-04

## 修复

1. 修复由于 Mixin 早于 Minecraft 加载 options.txt 导致的空指针问题；
2. 修复忽略原版屏幕不生效的问题。

# V1.0.0-beta.4

2023-10-03

## 新增

1. 添加重载 AutoTranslation 资源命令 `/auto_translation reload`；
2. 添加屏幕翻译图标配置项；
3. 补充 Patchouli 翻译；
4. 添加英语特征配置项，不符合特征的不翻译；
5. 优化代码逻辑。

## 修复

1. 修复一个可能导致游戏启动失败的 mixin。

# V1.0.0-alpha.3

2023-09-27

## 新增

1. 游戏世界内渲染的文字关闭翻译（如 title，F3，聊天栏）；
2. 添加屏幕翻译忽略原版屏幕开关；
3. 添加屏幕翻译图标。

## 修复

1. 与其他 mixin 了资源加载，或调用了 ClientLanguage.loadFrom 的 Mod 的兼容性；
2. 翻译语言文件时错误的替换掉了内容里格式为 `(.*):` 的 `(.*)` 部分；
3. 添加原文时 String.format 占位符格式化异常。

# V1.0.0-alpha.2

2023-09-07

## 新增

1. 资源加载时翻译所有未翻译文本；
2. 指定屏幕按下快捷键翻译。
