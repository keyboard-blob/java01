# 素材与输入文件

## 图片素材

Swing 示例用到的图片没有随代码提供（原始素材已丢失）。程序从本目录按文件名加载，
把同名图片放进本目录即可恢复画面；缺图时只打印提示，程序不会崩溃。

| 文件名 | 用在哪 |
| --- | --- |
| `BHIJJAHJHBICF-zPVz4NLfES (2).PNG` | ThreadGame 敌人 |
| `BHIJJAHJHBICF-zPVz4NLfESbbb.PNG` | ThreadGame 子弹 |
| `BHJAAHIAGIEIF-1yQDVQu87J.PNG` | ThreadGame 爆炸 |
| `BHIJJAJGCBJHA-hVfvRrQER1.PNG` | ThreadGame 背景 |
| `BHIJJAHJHBICF-zPVz4NLfES aaa.PNG` | ThreadGame 玩家 |
| `BHIEIIBJDEEHC-7pJ4msNy2X.png` | zd0724 / zd0725 登录界面 |

## 输入文件

`input.txt` 是 `HUFF.Huffman` 的默认压缩输入，用来演示哈夫曼编码。
也可以自己指定：`java -cp out HUFF.Huffman 你的文件.txt`