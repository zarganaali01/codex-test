# Ekran Display

Android telefonlarda ekran kapanma süresini tek dokunuşla değiştirmek için hazırlanmış sade bir uygulama.

## Süre seçenekleri
- 15 sn
- 30 sn
- 1 dk
- 2 dk
- 5 dk
- 10 dk
- 30 dk
- **Asla**

## İzin
Uygulama, `Settings.System.SCREEN_OFF_TIMEOUT` değerini değiştirebilmek için Android'in `WRITE_SETTINGS` özel iznini kullanır. İlk kullanımda kullanıcı sistem ekranından bu izni bir kez verir.

## Asla
`Asla`, ekran zaman aşımını `Int.MAX_VALUE` milisaniyeye ayarlar. Bu pratikte otomatik kapanmayı devre dışı bırakır; bazı üreticiler kendi sistem sınırlarını uygulayabilir.

## Tasarım
Launcher ikonu gece/gündüz temasını temsil eden ay-güneş motifidir.
